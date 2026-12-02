# Hadoop e Spark - análise de logs

João Godinho Jardim e Lucas Cavallin Caczmareki

- `hadoop/` - Q1, Q2 e Q3 em Java (MapReduce)
- `spark/queries.py` - Q1 a Q5 em PySpark (DataFrames)
- `results/` - tempos medidos e gráficos
- `report.pdf` - relatório

## Ambiente

```bash
docker compose up -d --build
docker exec -it hadoop bash
hdfs dfsadmin -safemode wait
```

## Gerar os dados e enviar ao HDFS

```bash
python3 gerar_logs.py --registros 10000    --saida data/logs_10k.csv
python3 gerar_logs.py --registros 1000000  --saida data/logs_1m.csv
python3 gerar_logs.py --registros 10000000 --saida data/logs_10m.csv

hdfs dfs -mkdir -p /dados/logs
hdfs dfs -put -f logs_exemplo.csv data/*.csv /dados/logs/
hdfs dfs -ls /dados/logs
```

## Hadoop

```bash
javac -cp "$(hadoop classpath)" -d hadoop/build hadoop/*.java && jar cf hadoop/logs.jar -C hadoop/build .
hdfs dfs -rm -r -f -skipTrash /saida
for q in Q1 Q2 Q3; do hadoop jar hadoop/logs.jar $q /dados/logs/logs_exemplo.csv /saida/hadoop/$q; done
```

## Spark

```bash
spark-submit --master "local[*]" spark/queries.py /dados/logs/logs_exemplo.csv /saida/spark
```

## Validação

Comparar com `resultados_esperados.txt`:

```bash
for q in Q1 Q2 Q3;    do echo "== hadoop $q"; hdfs dfs -cat /saida/hadoop/$q/part-* | LC_ALL=C sort; done
for q in Q1 Q2 Q3 Q4; do echo "== spark $q";  hdfs dfs -cat /saida/spark/$q/part-*  | LC_ALL=C sort; done
echo "== spark Q5"; hdfs dfs -cat /saida/spark/Q5/part-*
```

## Medição de tempo (Q2)

O tempo é o do comando inteiro (inicialização + leitura do HDFS + escrita no HDFS), igual para os dois.

```bash
mkdir -p results
export TIMEFORMAT=%R
hq2()   { hadoop jar hadoop/logs.jar Q2 -D mapreduce.job.reduces=$2 -D mapreduce.local.map.tasks.maximum=$2 \
            -D mapreduce.local.reduce.tasks.maximum=$2 /dados/logs/logs_$1.csv /saida/b; }
sq2()   { spark-submit --master "local[$2]" spark/queries.py /dados/logs/logs_$1.csv /saida/b Q2; }
bench() { hdfs dfs -rm -r -f -skipTrash /saida/b > /dev/null; { time $1 $2 $3 > /dev/null 2>&1; } 2>&1; }

# 10k, 1m e 10m com 4 tarefas
for n in 10k 1m 10m; do for i in 1 2 3; do
  echo "hadoop,$n,$i,$(bench hq2 $n 4)"; echo "spark,$n,$i,$(bench sq2 $n 4)"
done; done | tee results/times_volume.csv

# 10m com 1, 2 e 4 tarefas
for p in 1 2 4; do for i in 1 2 3; do
  echo "hadoop,$p,$i,$(bench hq2 10m $p)"; echo "spark,$p,$i,$(bench sq2 10m $p)"
done; done | tee results/times_parallelism.csv

python3 plot.py
```
