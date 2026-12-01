# Hadoop vs Spark

## Introduction

- Both are open source frameworks for processing large amounts of data in parallel across a cluster of machines.
- The main difference: Hadoop MapReduce writes data to disk between steps, while Spark can keep it in memory.
- This page covers what each one is, how they differ, why you might choose Spark, and how to deploy each.

## Hadoop

- Modules ([Hadoop home](https://hadoop.apache.org/)):
  - **Hadoop Common**: "The common utilities that support the other Hadoop modules."
  - **HDFS**: "A distributed file system that provides high-throughput access to application data."
  - **YARN**: "A framework for job scheduling and cluster resource management."
  - **MapReduce**: "A YARN-based system for parallel processing of large data sets."

### HDFS - Hadoop Distributed File System (storage)

- It has a master/worker architecture.
- One **NameNode** (the master) keeps the list of files and controls who can access them.
- Many **DataNodes** store the actual data, on the disks of the machines they run on.
- Each file is split into **blocks**, and each block is copied to several machines, so data survives if a machine fails. Block size and number of copies are configurable.
- `Key design idea`: move the computation to the machine where the data is, instead of moving the data to the computation.

### YARN - Yet Another Resource Negotiator (resources)

- Separates two jobs: managing the cluster's resources, and scheduling/monitoring each application.
- One **ResourceManager** manages the resources of the whole cluster, and each application has its own **ApplicationMaster**.
- A **NodeManager** runs on every machine. It starts the containers where tasks run and tracks their CPU, memory, disk and network use.

## Spark

- Does the same kind of job as Hadoop MapReduce running computation in parallel across a cluster of machines. Splitting data into pieces, processing the pieces in parallel and shuffling data between machines to group it.
- It can read data from many storage systems, not only HDFS: local files, Amazon S3 and others.

## So what is the difference?

- Both split the data across machines, process the pieces in parallel and shuffle data over the network to group it. The difference is **where the data is kept between steps**: MapReduce writes it to disk, and Spark can keep it in memory.
- Example: count accesses per IP, then take the top 10.

```
MapReduce job 1: HDFS -> map -> local disk -> shuffle -> reduce -> HDFS
MapReduce job 2: HDFS -> map -> local disk -> shuffle -> reduce -> HDFS
Spark:           HDFS -> count -> shuffle -> count + top 10 -> HDFS
```

- **MapReduce**: each job is one map + one reduce. Map output goes to local disk, and each job's result goes to HDFS. Code: map and reduce functions (Java, or Python via Hadoop Streaming).
- **Spark**: one program with all the steps. Data reused between steps can stay in memory, but the shuffle still uses disk. Code: Python, Scala, Java, R or SQL.

### In short

| | MapReduce | Spark |
| --- | --- | --- |
| Steps per job | 1 map + 1 reduce | Any number |
| Between steps | Local disk, and HDFS between jobs | Memory when cached (the shuffle uses disk) |
| Reading the same data again | Reads from disk again | Can reuse it from memory (`cache()`) |
| HDFS writes in the example | 2 (one per job) | 1 (only the final result) |

## Why choose Spark over MapReduce

- **Speed**: data reused across steps can stay in memory. According to the [Spark RDD Programming Guide (RDD Persistence)](https://spark.apache.org/docs/latest/rdd-programming-guide.html#rdd-persistence), caching a dataset "allows future actions to be much faster (often by more than 10x)".
- **Simpler code**: high-level APIs in Python, Scala, Java and R, plus SQL, instead of writing map and reduce functions.
- **One engine**: the same engine also has libraries for SQL, streaming and machine learning.
- **It replaces MapReduce, not all of Hadoop**: Hadoop has 3 main parts: HDFS (storage), YARN (machines/resources) and MapReduce (computing). Spark only does the computing, so a common setup keeps HDFS and YARN and swaps MapReduce for Spark.

## How to configure and deploy each

- **Hadoop**: takes work, because you set up storage (HDFS) and resources (YARN) yourself.
  - A cluster has 1 master machine (runs the NameNode and the ResourceManager) and several workers (each stores data and runs tasks).
  - What you need to set, on every machine:
    1. Install Java and Hadoop.
    2. Where the master is, so HDFS and YARN can find it.
    3. Which machines are the workers.
    4. That MapReduce runs on YARN.
  - Then format HDFS once, start HDFS and YARN, and submit jobs with `hadoop jar job.jar ...`.
- **Spark**: easier, because you don't set up storage for Spark. It uses storage you already have (local files, HDFS, S3...).
  - What you need to set:
    1. Install Java and Spark.
    2. Where your program runs. You choose it when you start the program:
       - Only your computer: `spark-submit --master "local[*]" app.py`. No cluster needed.
       - A Hadoop cluster you already have: `spark-submit --master yarn app.py`. Hadoop (YARN) gives Spark the machines.
       - Spark's own cluster (standalone mode): `spark-submit --master spark://<master-ip>:7077 app.py`.
    3. Where your data is, inside your code (e.g. `hdfs://...`, `s3a://...` or a local file path).
- **Cloud option**: managed services such as Amazon EMR create and manage the cluster for you.

### Does it make sense on one computer? NO!

- **To learn and test: yes.** Hadoop can run every part on one machine (pseudo-distributed mode), and Spark runs with `local[*]`.
- **Limits**: on one machine, the only parallelism comes from the CPU cores, and you still pay the setup cost of each task (the MapReduce Tutorial notes that "task setup takes a while").
- For more read [Scalability! But at what COST?](./scalability-but-at-what-cost.md)

## References

- [Apache Hadoop - Overview](https://hadoop.apache.org/)
- [Apache Hadoop - HDFS Architecture](https://hadoop.apache.org/docs/stable/hadoop-project-dist/hadoop-hdfs/HdfsDesign.html)
- [Apache Hadoop - YARN](https://hadoop.apache.org/docs/stable/hadoop-yarn/hadoop-yarn-site/YARN.html)
- [Apache Hadoop - MapReduce Tutorial](https://hadoop.apache.org/docs/stable/hadoop-mapreduce-client/hadoop-mapreduce-client-core/MapReduceTutorial.html)
- [Apache Hadoop - Hadoop Streaming](https://hadoop.apache.org/docs/stable/hadoop-streaming/HadoopStreaming.html)
- [Apache Hadoop - Single Node Setup](https://hadoop.apache.org/docs/stable/hadoop-project-dist/hadoop-common/SingleCluster.html)
- [Apache Hadoop - Cluster Setup](https://hadoop.apache.org/docs/stable/hadoop-project-dist/hadoop-common/ClusterSetup.html)
- [Apache Spark - Overview](https://spark.apache.org/docs/latest/)
- [Apache Spark - Submitting Applications](https://spark.apache.org/docs/latest/submitting-applications.html)
- [AWS - What’s the Difference Between Hadoop and Spark?](https://aws.amazon.com/compare/the-difference-between-hadoop-vs-spark/)
