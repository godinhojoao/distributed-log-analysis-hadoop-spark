"""Reads results/times_volume.csv and results/times_parallelism.csv (framework,x,run,seconds),
prints the table (3 runs + median) and saves the two graphs in results/."""
import csv, statistics
from collections import defaultdict
from pathlib import Path
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

R = Path(__file__).resolve().parent / "results"
RECORDS = {"10k": 10_000, "1m": 1_000_000, "10m": 10_000_000}

def load(file):
    runs = defaultdict(list)  # (framework, x) -> [seconds]
    for fw, x, _run, secs in csv.reader(open(R / file)):
        runs[fw, x].append(float(secs))
    return runs

def table(title, runs):
    print(f"\n{title}\nframework,x,run1,run2,run3,median")
    for (fw, x), v in runs.items():
        print(fw, x, *v, statistics.median(v), sep=",")

def graph(runs, to_x, xlabel, file, logx=False):
    plt.figure(figsize=(6, 4))
    for fw in ("hadoop", "spark"):
        pts = sorted((to_x(x), statistics.median(v)) for (f, x), v in runs.items() if f == fw)
        plt.plot(*zip(*pts), marker="o", label=fw)
    if logx: plt.xscale("log")
    else: plt.xticks(sorted({to_x(x) for _, x in runs}))
    plt.xlabel(xlabel); plt.ylabel("median time (s)"); plt.title("Q2")
    plt.legend(); plt.grid(alpha=.3); plt.tight_layout(); plt.savefig(R / file, dpi=150)

volume, par = load("times_volume.csv"), load("times_parallelism.csv")
table("Q2 - volume", volume)
table("Q2 - parallelism (10m)", par)
graph(volume, RECORDS.get, "records (log scale)", "graph1_time_vs_records.png", logx=True)
graph(par, int, "tasks", "graph2_time_vs_parallelism.png")
