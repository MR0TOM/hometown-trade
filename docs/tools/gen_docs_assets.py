# -*- coding: utf-8 -*-
"""从运行中的服务导出 OpenAPI YAML，并从 MySQL 导出数据字典 Markdown。"""
import json
import os
import subprocess
import sys

import yaml

BASE = r"D:\term_end\Prj01.2\hometown-trade"
DOCS = os.path.join(BASE, "docs")
MYSQL = r"D:\dev-tools\mysql-8.0.29-winx64\bin\mysql.exe"

# 1. OpenAPI JSON -> YAML
with open(os.path.join(DOCS, "api-docs.json"), encoding="utf-8") as f:
    spec = json.load(f)

os.makedirs(os.path.join(DOCS, "api"), exist_ok=True)
out_yaml = os.path.join(DOCS, "api", "hometown-trade-openapi.yaml")
with open(out_yaml, "w", encoding="utf-8") as f:
    yaml.safe_dump(spec, f, allow_unicode=True, sort_keys=False, width=200)

ops = sum(len([m for m in v if m in ("get", "post", "put", "delete", "patch")])
          for v in spec["paths"].values())
print("openapi written:", out_yaml, "paths=", len(spec["paths"]), "operations=", ops)

# 2. 数据字典
def query(sql):
    r = subprocess.run([MYSQL, "-uroot", "-p123456", "-D", "hometown_trade",
                        "--default-character-set=utf8mb4", "-B", "-N", "-e", sql],
                       capture_output=True, text=True, encoding="utf-8")
    if r.returncode != 0:
        print(r.stderr, file=sys.stderr)
        sys.exit(1)
    lines = r.stdout.strip().splitlines()
    return [line.split("\t") for line in lines]

tables = ["sys_user", "sys_role", "sys_user_role", "shop", "category", "product",
          "product_image", "cart", "address", "orders", "order_item", "payment",
          "review", "favorite"]
# 补一张表：若存在其它表一并列出
all_tables = [r[0] for r in query("show tables")]
for t in all_tables:
    if t not in tables:
        tables.append(t)

table_comments = {r[0]: (r[1] or "") for r in query(
    "select table_name, table_comment from information_schema.tables "
    "where table_schema='hometown_trade'")}

parts = []
for t in tables:
    rows = query(
        "select column_name, column_type, is_nullable, column_key, "
        "ifnull(column_default,''), column_comment, extra "
        "from information_schema.columns where table_schema='hometown_trade' "
        f"and table_name='{t}' order by ordinal_position")
    cnt = query(f"select count(*) from `{t}`")[0][0]
    parts.append(f"### {t}（{table_comments.get(t,'')}）\n")
    parts.append(f"记录数：{cnt}\n")
    parts.append("| 字段 | 类型 | 允许空 | 键 | 默认值 | 说明 | 附加 |")
    parts.append("| --- | --- | --- | --- | --- | --- | --- |")
    for c in rows:
        vals = [x if x != "" else "-" for x in c]
        parts.append("| " + " | ".join(vals) + " |")
    parts.append("")

with open(os.path.join(DOCS, "db-dictionary.md"), "w", encoding="utf-8") as f:
    f.write("\n".join(parts))
print("db dictionary written, tables=", len(tables))