"""Q1-Q5 with PySpark DataFrames.
Usage: spark-submit spark/queries.py <input> <output> [Q1,Q2,...]
Each result is written as CSV (no header) to <output>/Qn."""
import sys
from pyspark.sql import SparkSession, functions as F

inp, out = sys.argv[1], sys.argv[2]
wanted = sys.argv[3].split(",") if len(sys.argv) > 3 else ["Q1", "Q2", "Q3", "Q4", "Q5"]

spark = SparkSession.builder.appName("logs").getOrCreate()
# header=True skips the header. Explicit schema: inferSchema would read the whole file one extra time.
df = spark.read.csv(inp, header=True, schema="timestamp STRING, ip STRING, recurso STRING, status STRING, bytes LONG")

queries = {
    "Q1": lambda: spark.createDataFrame([(df.count(),)], ["total"]),
    "Q2": lambda: df.groupBy("ip").count(),
    "Q3": lambda: df.groupBy("status").count(),
    "Q4": lambda: df.groupBy("recurso").agg(F.sum("bytes")),
    "Q5": lambda: df.groupBy("recurso").count()
                    .orderBy(F.desc("count"), F.asc("recurso")).limit(10).coalesce(1),
}
for q in wanted:
    queries[q]().write.mode("overwrite").csv(f"{out}/{q}")

spark.stop()
