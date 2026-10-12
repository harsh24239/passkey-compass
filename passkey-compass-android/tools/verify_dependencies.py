#!/usr/bin/env python3
"""Query OSV for exact resolved Maven coordinates; not an independent security audit.

Only public dependency coordinates are sent. No source, credentials or vault data.
Exit 0: complete response with no advisories; 1: advisories; 2: incomplete/error.
"""

import argparse
import hashlib
import json
import sys
import urllib.request
from datetime import datetime, timezone
from pathlib import Path


API = "https://api.osv.dev/v1/querybatch"


def queries_for(inventory):
    if inventory.get("scope") != "releaseRuntimeClasspath":
        raise ValueError("Expected resolved releaseRuntimeClasspath inventory")
    components = inventory.get("components")
    if not isinstance(components, list) or not components:
        raise ValueError("Empty or missing dependency inventory")
    queries = []
    seen = set()
    for row in components:
        coordinate = tuple(row.get(key) for key in ("group", "name", "version"))
        if any(not isinstance(value, str) or not value.strip() for value in coordinate):
            raise ValueError("Malformed dependency coordinate")
        if coordinate in seen:
            raise ValueError("Duplicate dependency coordinate")
        seen.add(coordinate)
        group, name, version = coordinate
        queries.append({"package": {"ecosystem": "Maven", "name": f"{group}:{name}"}, "version": version})
    return queries


def query_batch(queries):
    request = urllib.request.Request(API, data=json.dumps({"queries": queries}).encode(),
                                     headers={"Content-Type": "application/json", "User-Agent": "PasskeyCompassVerification/1"})
    with urllib.request.urlopen(request, timeout=60) as response:
        data = response.read(8 * 1024 * 1024 + 1)
    if len(data) > 8 * 1024 * 1024:
        raise ValueError("OSV response exceeds size bound")
    return json.loads(data)


def scan(queries, fetch=query_batch):
    findings = []
    # Batch responses align by input index. A truncated response must never be a pass.
    for start in range(0, len(queries), 100):
        batch = queries[start:start + 100]
        result = fetch(batch)
        rows = result.get("results") if isinstance(result, dict) else None
        if not isinstance(rows, list) or len(rows) != len(batch):
            raise ValueError("Incomplete OSV batch response")
        for query, row in zip(batch, rows):
            if not isinstance(row, dict) or row.get("error") or row.get("next_page_token"):
                raise ValueError("OSV error or paginated/incomplete result; manual review required")
            vulns = row.get("vulns", [])
            if not isinstance(vulns, list) or any(not isinstance(v, dict) or not isinstance(v.get("id"), str) or not v["id"] for v in vulns):
                raise ValueError("Malformed OSV advisory response")
            if vulns:
                findings.append({"package": query["package"]["name"], "version": query["version"],
                                 "advisories": sorted({v["id"] for v in vulns})})
    return findings


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--inventory", type=Path, default=Path("app/build/generated/release-notices/runtime-dependencies.json"))
    parser.add_argument("--report", type=Path, default=Path("app/build/reports/dependency-advisories.json"))
    args = parser.parse_args(argv)
    if not args.report.parent.is_dir():
        parser.error("Report parent must exist; build/export the inventory first")
    report = {"checked_at": datetime.now(timezone.utc).isoformat(), "status": "incomplete", "service": API,
              "scope": "Exact Maven-version OSV lookup; database coverage is not exhaustive; no reachability or independent audit"}
    # Invalidate old success before any input/network operation that can fail.
    args.report.write_text(json.dumps(report, indent=2) + "\n")
    try:
        raw = args.inventory.read_bytes()
        report["inventory_sha256"] = hashlib.sha256(raw).hexdigest()
        queries = queries_for(json.loads(raw))
        report["queried_components"] = len(queries)
        report["findings"] = scan(queries)
        report["status"] = "advisories-found" if report["findings"] else "no-known-advisories"
        code = 1 if report["findings"] else 0
    except (OSError, ValueError, KeyError, TypeError) as error:
        report["error"] = str(error)
        code = 2
    args.report.write_text(json.dumps(report, indent=2) + "\n")
    print(f"{report['status']}: {args.report}")
    return code


if __name__ == "__main__":
    sys.exit(main())
