import json
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

import verify_dependencies as verifier


class DependencyVerificationTest(unittest.TestCase):
    def inventory(self):
        return {"scope": "releaseRuntimeClasspath", "components": [{"group": "example", "name": "library", "version": "1.0"}]}

    def test_rejects_empty_wrong_scope_duplicate_and_incomplete_inventory(self):
        valid = self.inventory()
        for inventory in ({}, {**valid, "scope": "debug"}, {**valid, "components": []},
                          {**valid, "components": valid["components"] * 2},
                          {**valid, "components": [{"group": "example", "name": "library"}]}):
            with self.subTest(inventory=inventory), self.assertRaises(ValueError):
                verifier.queries_for(inventory)

    def test_partial_paginated_or_error_response_cannot_pass(self):
        queries = verifier.queries_for(self.inventory())
        for response in ({}, {"results": []}, {"results": [{"next_page_token": "more"}]},
                         {"results": [{"error": "rate limited"}]}, {"results": [{"vulns": [{}]}]}):
            with self.subTest(response=response), self.assertRaises(ValueError):
                verifier.scan(queries, lambda _: response)

    def test_reports_findings_against_correct_batch_coordinates(self):
        queries = [{"package": {"ecosystem": "Maven", "name": f"example:lib{i}"}, "version": "1"} for i in range(101)]
        def fetch(batch):
            return {"results": [{"vulns": [{"id": "GHSA-fixture"}]} if q["package"]["name"] == "example:lib100" else {} for q in batch]}
        self.assertEqual([{"package": "example:lib100", "version": "1", "advisories": ["GHSA-fixture"]}], verifier.scan(queries, fetch))

    def test_network_failure_replaces_stale_pass_with_incomplete(self):
        with tempfile.TemporaryDirectory() as directory:
            inventory, report = Path(directory) / "inventory.json", Path(directory) / "report.json"
            inventory.write_text(json.dumps(self.inventory()))
            report.write_text('{"status":"no-known-advisories"}')
            with patch.object(verifier, "scan", side_effect=OSError("network unavailable")):
                self.assertEqual(2, verifier.main(["--inventory", str(inventory), "--report", str(report)]))
            self.assertEqual("incomplete", json.loads(report.read_text())["status"])


if __name__ == "__main__":
    unittest.main()
