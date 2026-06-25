package com.ecommerce.spark

import org.apache.spark.sql.{SparkSession, SaveMode}
import org.apache.spark.sql.functions._
import org.apache.spark.sql.expressions.Window
import java.util.Properties

/**
 * 电商行为数据 ETL
 *
 * 输入:  CSV 原始日志 (user_behavior.csv)
 * 输出:  MySQL 聚合结果表 → Spring Boot 直接查询 → 大屏展示
 *
 * 运行:
 *   spark-submit --class com.ecommerce.spark.EcommerceETL \
 *     target/scala-2.12/ecommerce-spark-etl_2.12-1.0.jar \
 *     <csv路径> <jdbc_url> <user> <password>
 */
object EcommerceETL {

  // JDBC 配置（默认连虚拟机 192.168.13.128）
  val JDBC_URL      = "jdbc:mysql://192.168.13.128:3306/spark?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf-8"
  val JDBC_USER     = "root"
  val JDBC_PASS     = "root"
  val JDBC_DRIVER   = "com.mysql.cj.jdbc.Driver"

  def main(args: Array[String]): Unit = {

    // ----- 参数解析 -----
    val csvPath   = if (args.length > 0) args(0) else "data/user_behavior.csv"
    val jdbcUrl   = if (args.length > 1) args(1) else JDBC_URL
    val jdbcUser  = if (args.length > 2) args(2) else JDBC_USER
    val jdbcPass  = if (args.length > 3) args(3) else JDBC_PASS

    val props = new Properties()
    props.setProperty("user",     jdbcUser)
    props.setProperty("password", jdbcPass)
    props.setProperty("driver",   JDBC_DRIVER)

    // ----- Spark Session -----
    val spark = SparkSession.builder()
      .appName("EcommerceETL")
      .master("local[*]")               // 本地测试；集群部署时去掉
      .config("spark.sql.shuffle.partitions", "8")
      .getOrCreate()

    import spark.implicits._

    println("=" * 60)
    println(s"CSV 路径 : $csvPath")
    println(s"JDBC URL: $jdbcUrl")
    println("=" * 60)

    // =====================================================
    // 1. 读取 CSV 原始日志
    // =====================================================
    val raw = spark.read
      .option("header", "true")
      .option("inferSchema", "true")
      .csv(csvPath)
      .cache()

    val totalRows = raw.count()
    println(s"原始日志行数: $totalRows")

    // 添加日期列
    val df = raw.withColumn("dt", to_date(col("timestamp")))

    // =====================================================
    // 2. PV/UV 统计表 → pv_uv_stats
    //    PV = 浏览量合计, UV = 去重 user_id
    // =====================================================
    println("\n[1/5] 计算 PV/UV ...")

    val pvUv = df.filter(col("event_type") === "view")
      .groupBy(col("dt").as("stat_date"), col("category_id"))
      .agg(
        count("*").as("pv"),
        countDistinct("user_id").as("uv")
      )

    pvUv.write.mode(SaveMode.Overwrite).jdbc(jdbcUrl, "pv_uv_stats", props)
    println(s"  → pv_uv_stats 写入 ${pvUv.count()} 行")

    // =====================================================
    // 3. 热销 Top10 → hot_top10
    //    按购买量排名
    // =====================================================
    println("\n[2/5] 计算热销 Top10 ...")

    val hot = df.filter(col("event_type").isin("order", "pay"))
      .groupBy(col("dt").as("stat_date"), col("product_id"), col("product_name"))
      .agg(count("*").as("buy_count"))
      .withColumn("rank_no", row_number().over(
        Window.partitionBy("stat_date").orderBy(desc("buy_count"))
      ))
      .filter(col("rank_no") <= 10)

    hot.write.mode(SaveMode.Overwrite).jdbc(jdbcUrl, "hot_top10", props)
    println(s"  → hot_top10 写入 ${hot.count()} 行")

    // =====================================================
    // 3. 用户画像标签 → user_tags
    //    每个用户的：性别/年龄/城市/总购买次数/总消费/偏好品类
    // =====================================================
    println("\n[3/5] 计算用户画像 ...")

    // 用户购买行为聚合
    val userBuy = df.filter(col("event_type").isin("order", "pay"))
      .groupBy("user_id")
      .agg(
        first("username").as("username"),
        first("gender").as("gender"),
        first("age").as("age"),
        first("city").as("city"),
        count("*").as("total_buy"),
        sum("price").as("total_amount")
      )

    // 偏好品类 = 该用户购买最多的品类
    val userPref = df.filter(col("event_type").isin("order", "pay"))
      .groupBy("user_id", "category_id")
      .agg(count("*").as("cat_cnt"))
      .withColumn("rn", row_number().over(
        Window.partitionBy("user_id").orderBy(desc("cat_cnt"))
      ))
      .filter(col("rn") === 1)
      .select(col("user_id"), col("category_id").as("pref_category"))

    val userTags = userBuy.join(userPref, Seq("user_id"), "left")
      .select("user_id", "username", "gender", "age", "city",
              "total_buy", "total_amount", "pref_category")

    userTags.write.mode(SaveMode.Overwrite).jdbc(jdbcUrl, "user_tags", props)
    println(s"  → user_tags 写入 ${userTags.count()} 行")

    // =====================================================
    // 4. 订单表 → orders
    //    下单 + 支付事件
    // =====================================================
    println("\n[4/5] 导出订单明细 ...")

    val orders = df.filter(col("event_type").isin("order", "pay"))
      .withColumn("order_no",
        concat(lit("OR"), col("dt").cast("string"), lit("_"),
               lpad(monotonically_increasing_id().cast("string"), 5, "0")))
      .withColumn("status",
        when(col("event_type") === "pay", "已完成")
        .otherwise("已付款"))
      .select(col("order_no"), col("username"), col("product_name"),
              col("category_id").as("category"), col("price").as("amount"),
              col("status"), col("timestamp").as("create_time"))

    orders.write.mode(SaveMode.Overwrite).jdbc(jdbcUrl, "orders", props)
    println(s"  → orders 写入 ${orders.count()} 行")

    // =====================================================
    // 5. 商品绩效表 → product_stats
    // =====================================================
    println("\n[5/5] 计算商品绩效 ...")

    val prodSales = df.filter(col("event_type").isin("order", "pay"))
      .groupBy("product_id", "product_name", "category_id")
      .agg(
        count("*").as("sales_count"),
        sum("price").as("sales_amount"),
        round(avg(when(col("event_type") === "view", 4.5)
                  .when(col("event_type") === "cart", 4.2)
                  .otherwise(4.0)), 1).as("rating")
      )
      .withColumn("stock", (rand() * 2000 + 100).cast("int"))

    val productStats = prodSales.select(
      col("product_id"), col("product_name"), col("category_id").as("category"),
      col("sales_count"), col("sales_amount"), col("stock"), col("rating")
    )

    productStats.write.mode(SaveMode.Overwrite).jdbc(jdbcUrl, "product_stats", props)
    println(s"  → product_stats 写入 ${productStats.count()} 行")

    // =====================================================
    println("\n" + "=" * 60)
    println("ETL 全部完成！")
    println(s"原始日志 $totalRows 行 → 5 张 MySQL 聚合表")
    println("=" * 60)

    spark.stop()
  }
}
