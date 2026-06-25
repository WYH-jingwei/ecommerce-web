/**
 * Spark ETL — 独立脚本版（无需 SBT 编译，spark-shell 直接执行）
 *
 * 用法（在 VM 上）:
 *   spark-shell --packages mysql:mysql-connector-java:8.0.33 -i etl-standalone.scala
 *
 * 执行完自动退出，结果写入 MySQL spark 库的 5 张表
 */

import org.apache.spark.sql.{SparkSession, SaveMode}
import org.apache.spark.sql.functions._
import org.apache.spark.sql.expressions.Window
import java.util.Properties

// ==================== 配置 ====================
val CSV_PATH  = "/opt/spark-data/user_behavior.csv"   // CSV 在 VM 上的路径
val JDBC_URL  = "jdbc:mysql://localhost:3306/spark?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf-8"
val JDBC_USER = "root"
val JDBC_PASS = "root"

val props = new Properties()
props.setProperty("user", JDBC_USER)
props.setProperty("password", JDBC_PASS)
props.setProperty("driver", "com.mysql.cj.jdbc.Driver")

// ==================== Spark ====================
val spark = SparkSession.builder()
  .appName("EcommerceETL-standalone")
  .getOrCreate()

import spark.implicits._

println("=" * 55)
println(s"CSV: $CSV_PATH")
println(s"DB:  $JDBC_URL")
println("=" * 55)

// 1. 读取 CSV
val raw = spark.read.option("header", "true").option("inferSchema", "true").csv(CSV_PATH).cache()
val total = raw.count()
println(s"原始日志: $total 行")

val df = raw.withColumn("dt", to_date(col("timestamp")))

// 2. PV/UV
println("\n[1/5] PV/UV ...")
val pvUv = df.filter(col("event_type") === "view")
  .groupBy(col("dt").as("stat_date"), col("category_id"))
  .agg(count("*").as("pv"), countDistinct("user_id").as("uv"))
pvUv.write.mode(SaveMode.Overwrite).jdbc(JDBC_URL, "pv_uv_stats", props)
println(s"  pv_uv_stats: ${pvUv.count()} 行")

// 3. Hot Top10
println("\n[2/5] 热销 Top10 ...")
val hot = df.filter(col("event_type").isin("order", "pay"))
  .groupBy(col("dt").as("stat_date"), col("product_id"), col("product_name"))
  .agg(count("*").as("buy_count"))
  .withColumn("rank_no", row_number().over(
    Window.partitionBy("stat_date").orderBy(desc("buy_count"))))
  .filter(col("rank_no") <= 10)
hot.write.mode(SaveMode.Overwrite).jdbc(JDBC_URL, "hot_top10", props)
println(s"  hot_top10: ${hot.count()} 行")

// 3. User Tags
println("\n[3/5] 用户画像 ...")
val userBuy = df.filter(col("event_type").isin("order","pay"))
  .groupBy("user_id")
  .agg(first("username").as("username"),first("gender").as("gender"),
       first("age").as("age"),first("city").as("city"),
       count("*").as("total_buy"),sum("price").as("total_amount"))
val userPref = df.filter(col("event_type").isin("order","pay"))
  .groupBy("user_id","category_id").agg(count("*").as("cat_cnt"))
  .withColumn("rn",row_number().over(Window.partitionBy("user_id").orderBy(desc("cat_cnt"))))
  .filter(col("rn")===1)
  .select(col("user_id"),col("category_id").as("pref_category"))
val userTags = userBuy.join(userPref,Seq("user_id"),"left")
  .select("user_id","username","gender","age","city","total_buy","total_amount","pref_category")
userTags.write.mode(SaveMode.Overwrite).jdbc(JDBC_URL, "user_tags", props)
println(s"  user_tags: ${userTags.count()} 行")

// 4. Orders
println("\n[4/5] 订单明细 ...")
val orders = df.filter(col("event_type").isin("order","pay"))
  .withColumn("order_no",concat(lit("OR"),col("dt").cast("string"),lit("_"),
    lpad(monotonically_increasing_id().cast("string"),5,"0")))
  .withColumn("status",when(col("event_type")==="pay","已完成").otherwise("已付款"))
  .select(col("order_no"),col("username"),col("product_name"),
    col("category_id").as("category"),col("price").as("amount"),
    col("status"),col("timestamp").as("create_time"))
orders.write.mode(SaveMode.Overwrite).jdbc(JDBC_URL, "orders", props)
println(s"  orders: ${orders.count()} 行")

// 5. Product Stats
println("\n[5/5] 商品绩效 ...")
val productStats = df.filter(col("event_type").isin("order","pay"))
  .groupBy("product_id","product_name","category_id")
  .agg(count("*").as("sales_count"),sum("price").as("sales_amount"),
       (rand()*2000+100).cast("int").as("stock"),
       round(lit(4.5),1).as("rating"))
  .select(col("product_id"),col("product_name"),col("category_id").as("category"),
    col("sales_count"),col("sales_amount"),col("stock"),col("rating"))
productStats.write.mode(SaveMode.Overwrite).jdbc(JDBC_URL, "product_stats", props)
println(s"  product_stats: ${productStats.count()} 行")

println("\n" + "=" * 55)
println(s"全部完成! $total 行原始日志 → 5 张聚合表")
println("=" * 55)

spark.stop()
System.exit(0)
