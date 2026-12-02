# One container: HDFS (pseudo-distributed) + Hadoop MapReduce (local mode) + PySpark
FROM eclipse-temurin:11-jdk-jammy

RUN apt-get update && apt-get install -y --no-install-recommends python3-pip curl \
 && rm -rf /var/lib/apt/lists/* \
 && pip3 install --no-cache-dir pyspark==3.5.3 matplotlib==3.9.2

ENV HADOOP_HOME=/opt/hadoop HADOOP_CONF_DIR=/opt/hadoop/etc/hadoop
RUN curl -fsSL https://archive.apache.org/dist/hadoop/common/hadoop-3.3.6/hadoop-3.3.6.tar.gz | tar xz -C /opt \
 && mv /opt/hadoop-3.3.6 $HADOOP_HOME \
 && echo '<configuration><property><name>fs.defaultFS</name><value>hdfs://localhost:9000</value></property></configuration>' > $HADOOP_CONF_DIR/core-site.xml \
 && echo '<configuration><property><name>dfs.replication</name><value>1</value></property></configuration>' > $HADOOP_CONF_DIR/hdfs-site.xml

ENV PATH=$PATH:/opt/hadoop/bin HDFS_NAMENODE_USER=root HDFS_DATANODE_USER=root PYSPARK_PYTHON=python3
WORKDIR /work

# format HDFS on first start, start NameNode + DataNode, keep the container alive
CMD rm -f /tmp/*.pid; [ -d /tmp/hadoop-root/dfs/name ] || hdfs namenode -format -nonInteractive; \
    hdfs --daemon start namenode && hdfs --daemon start datanode && tail -f /dev/null
