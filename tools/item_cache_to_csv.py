#!/usr/bin/env python3
"""Convert item_cache_data.json into a condensed CSV of item names and linked ids.

Items that are linked together (via linked_id_item, linked_id_noted,
linked_id_placeholder) are grouped into a single row, with all their ids
combined into one "ids" column.

Usage:
    python tools/item_cache_to_csv.py [input_json] [output_csv]

Defaults:
    input_json  = src/main/resources/item_cache_data.json
    output_csv  = src/main/resources/item_cache_data.csv
"""
import csv
import json
import sys
from pathlib import Path

LINK_FIELDS = ("linked_id_item", "linked_id_noted", "linked_id_placeholder")


def build_groups(items: dict) -> list[dict]:
    """Union-find grouping of item ids connected via any linked_id_* field."""
    parent: dict[int, int] = {}

    def find(x: int) -> int:
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x

    def union(a: int, b: int) -> None:
        ra, rb = find(a), find(b)
        if ra != rb:
            parent[ra] = rb

    for id_str, item in items.items():
        item_id = item["id"]
        parent.setdefault(item_id, item_id)
        for field in LINK_FIELDS:
            linked = item.get(field)
            if linked is not None:
                parent.setdefault(linked, linked)
                union(item_id, linked)

    groups: dict[int, list[int]] = {}
    names: dict[int, str] = {}
    for id_str, item in items.items():
        item_id = item["id"]
        root = find(item_id)
        groups.setdefault(root, []).append(item_id)
        # Prefer the name of the non-noted, non-placeholder item when available.
        if root not in names or (not item.get("noted") and not item.get("placeholder")):
            names[root] = item["name"]

    rows = []
    for root, ids in groups.items():
        rows.append({"name": names[root], "ids": sorted(ids)})
    rows.sort(key=lambda r: r["ids"][0])
    return rows


def main() -> None:
    repo_root = Path(__file__).resolve().parent.parent
    input_path = Path(sys.argv[1]) if len(sys.argv) > 1 else repo_root / "src/main/resources/item_cache_data.json"
    output_path = Path(sys.argv[2]) if len(sys.argv) > 2 else repo_root / "src/main/resources/item_cache_data.csv"

    with input_path.open(encoding="utf-8") as f:
        items = json.load(f)

    rows = build_groups(items)

    with output_path.open("w", newline="", encoding="utf-8") as f:
        writer = csv.writer(f)
        writer.writerow(["name", "ids"])
        for row in rows:
            ids_str = "[" + ",".join(str(i) for i in row["ids"]) + "]"
            writer.writerow([row["name"], ids_str])

    print(f"Wrote {len(rows)} rows to {output_path}")


if __name__ == "__main__":
    main()
