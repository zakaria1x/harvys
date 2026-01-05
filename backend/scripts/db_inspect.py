"""Inspect the SQLite DB used by the project and print tables + alembic version."""
import sqlite3
import os
import sys
import json

base = os.path.dirname(os.path.dirname(__file__))
db_path = os.path.join(base, "app.db")

if not os.path.exists(db_path):
    print(json.dumps({"error": "app.db not found", "path": db_path}, indent=2))
    sys.exit(1)

con = sqlite3.connect(db_path)
cur = con.cursor()
cur.execute("SELECT name FROM sqlite_master WHERE type='table';")
tables = [r[0] for r in cur.fetchall()]

alembic_version = None
try:
    cur.execute("SELECT version_num FROM alembic_version")
    row = cur.fetchone()
    alembic_version = row[0] if row else None
except Exception as e:
    alembic_version = f"error: {e}"

con.close()

print(json.dumps({"db_path": os.path.abspath(db_path), "tables": tables, "alembic_version": alembic_version}, indent=2))
