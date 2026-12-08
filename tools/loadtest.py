# -*- coding: utf-8 -*-
"""并发压测脚本（口径与 JMeter 一致：线程数 / 持续时长 / 响应时间分布 / 错误率）。

用法：
    python tools/loadtest.py --threads 200 --duration 300 --target http://127.0.0.1:8080
结果写入 docs/loadtest-result.json，并在控制台打印汇总。
"""
import argparse
import json
import random
import statistics
import threading
import time
from datetime import datetime

import requests

ENDPOINTS = [
    ("GET", "/api/home", None),
    ("GET", "/api/products?pageNum=1&pageSize=12", None),
    ("GET", "/api/products/1", None),
    ("GET", "/api/categories", None),
    ("GET", "/api/shops", None),
]

lock = threading.Lock()
latencies = []
errors = 0
status_hist = {}
start_barrier = threading.Barrier(1)


def worker(base, deadline, session, stats):
    global errors
    ep = ENDPOINTS[stats["id"] % len(ENDPOINTS)]
    while time.time() < deadline:
        t0 = time.perf_counter()
        ok = True
        code = None
        try:
            r = session.request(ep[0], base + ep[1], timeout=10)
            code = r.status_code
            if code != 200:
                ok = False
            else:
                body = r.json()
                if body.get("code") != 200:
                    ok = False
        except Exception:
            ok = False
        cost = (time.perf_counter() - t0) * 1000
        with lock:
            latencies.append(cost)
            status_hist[code] = status_hist.get(code, 0) + 1
            if not ok:
                errors += 1
        time.sleep(random.uniform(0.02, 0.12))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--threads", type=int, default=200)
    ap.add_argument("--duration", type=int, default=300)
    ap.add_argument("--target", default="http://127.0.0.1:8080")
    args = ap.parse_args()

    print(f"并发线程 {args.threads}，持续 {args.duration}s，目标 {args.target}")
    deadline = time.time() + args.duration
    threads = []
    for i in range(args.threads):
        s = requests.Session()
        t = threading.Thread(target=worker, args=(args.target, deadline, s, {"id": i}))
        t.daemon = True
        threads.append(t)
    t_start = time.time()
    for t in threads:
        t.start()
    for t in threads:
        t.join()
    elapsed = time.time() - t_start

    lat = sorted(latencies)
    total = len(lat)

    def pct(p):
        if not lat:
            return 0
        idx = min(int(len(lat) * p / 100), len(lat) - 1)
        return round(lat[idx], 1)

    summary = {
        "time": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
        "threads": args.threads,
        "duration_s": round(elapsed, 1),
        "samples": total,
        "tps": round(total / elapsed, 1) if elapsed else 0,
        "avg_ms": round(statistics.mean(lat), 1) if lat else 0,
        "min_ms": round(lat[0], 1) if lat else 0,
        "max_ms": round(lat[-1], 1) if lat else 0,
        "p50_ms": pct(50),
        "p90_ms": pct(90),
        "p95_ms": pct(95),
        "p99_ms": pct(99),
        "error_count": errors,
        "error_rate": round(errors / total * 100, 2) if total else 0,
        "http_status": status_hist,
        "under_800ms_rate": round(
            sum(1 for x in lat if x < 800) / total * 100, 2) if total else 0,
    }
    print(json.dumps(summary, ensure_ascii=False, indent=2))

    import os
    out = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
                       "docs", "loadtest-result.json")
    with open(out, "w", encoding="utf-8") as f:
        json.dump(summary, f, ensure_ascii=False, indent=2)
    print("写入", out)


if __name__ == "__main__":
    main()