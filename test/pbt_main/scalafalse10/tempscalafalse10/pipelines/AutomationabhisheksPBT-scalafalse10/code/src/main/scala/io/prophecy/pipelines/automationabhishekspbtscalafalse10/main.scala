package io.prophecy.pipelines.automationabhishekspbtscalafalse10

import io.prophecy.libs._
import io.prophecy.pipelines.automationabhishekspbtscalafalse10.config._
import io.prophecy.pipelines.automationabhishekspbtscalafalse10.functions.UDFs._
import io.prophecy.pipelines.automationabhishekspbtscalafalse10.functions.PipelineInitCode._
import io.prophecy.pipelines.automationabhishekspbtscalafalse10.graph._
import org.apache.spark._
import org.apache.spark.sql._
import org.apache.spark.sql.functions._
import org.apache.spark.sql.types._
import org.apache.spark.sql.expressions._
import java.time._

object Main {

  def apply(context: Context): Unit = {
    val df_s3_source_dataset = s3_source_dataset(context)
    register_customer_lookup(context, df_s3_source_dataset)
    val df_customer_info_with_config =
      customer_info_with_config(context, df_s3_source_dataset)
    val df_pass_through    = pass_through(context,    df_customer_info_with_config)
    val df_select_all_rows = select_all_rows(context, df_s3_source_dataset)
  }

  def main(args: Array[String]): Unit = {
    val config = ConfigurationFactoryImpl.getConfig(args)
    val spark: SparkSession = SparkSession
      .builder()
      .appName("AutomationabhisheksPBT-scalafalse10")
      .enableHiveSupport()
      .getOrCreate()
    val context = Context(spark, config)
    spark.conf.set("prophecy.metadata.pipeline.uri",
                   "pipelines/AutomationabhisheksPBT-scalafalse10"
    )
    spark.conf.set("spark.default.parallelism",             "4")
    spark.conf.set("spark.sql.legacy.allowUntypedScalaUDF", "true")
    registerUDFs(spark)
    MetricsCollector.instrument(spark,
                                "pipelines/AutomationabhisheksPBT-scalafalse10"
    ) {
      apply(context)
    }
  }

}
