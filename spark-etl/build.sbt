name         := "ecommerce-spark-etl"
version      := "1.0"
scalaVersion := "2.12.18"

// Spark 3.5.x (适配 Scala 2.12)
libraryDependencies ++= Seq(
  "org.apache.spark" %% "spark-core"   % "3.5.1" % "provided",
  "org.apache.spark" %% "spark-sql"    % "3.5.1" % "provided",
  "mysql"            %  "mysql-connector-java" % "8.0.33"
)

// 打包时不用包含 provided 依赖（Spark 集群自带）
assembly / assemblyOption := (assembly / assemblyOption).value
  .withIncludeScala(false)
  .withIncludeDependency(true)
