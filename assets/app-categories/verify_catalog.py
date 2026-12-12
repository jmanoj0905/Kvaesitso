#!/usr/bin/env python3
"""Rebuild catalog.json.gz deterministically and validate the public payload."""
import gzip
import io
import json
import re
import sys
from pathlib import Path

root = Path(__file__).parent
raw = (root.parents[1] / "data/applications/src/main/assets/app-category-catalog.json").read_bytes()
obj = json.loads(raw)
assert obj["version"] == 1
assert isinstance(obj["categories"], dict) and len(obj["categories"]) <= 50_000
allowed = {
    "SOCIAL", "GAMES", "ENTERTAINMENT", "CREATIVITY", "PRODUCTIVITY", "FINANCE",
    "SHOPPING", "TRAVEL_MAPS", "NEWS", "UTILITIES", "HEALTH_FITNESS", "EDUCATION", "DEVELOPER_TOOLS",
}
pattern = re.compile(r"[A-Za-z][A-Za-z0-9_]*(?:\.[A-Za-z0-9_]+)+\Z")
for package, category in obj["categories"].items():
    assert pattern.fullmatch(package), package
    assert category in allowed, (package, category)
assert len(raw) <= 2 * 1024 * 1024
buffer = io.BytesIO()
with gzip.GzipFile(filename="", mode="wb", compresslevel=9, fileobj=buffer, mtime=0) as compressed:
    compressed.write(raw)
payload = buffer.getvalue()
assert len(payload) <= 512 * 1024
target = root / "catalog.json.gz"
if "--check" in sys.argv:
    assert target.exists() and target.read_bytes() == payload, "catalog.json.gz is stale; run without --check to regenerate"
else:
    target.write_bytes(payload)
print(f"validated {len(obj['categories'])} entries: {len(payload)} compressed / {len(raw)} decoded bytes")
