from datetime import datetime, timezone, timedelta
import hashlib
import tempfile
import unittest
from pathlib import Path
import zipfile

from export_release_evidence import digest, verify_inputs


class EvidenceBoundaryTest(unittest.TestCase):
    def setUp(self):
        self.directory = tempfile.TemporaryDirectory()
        self.addCleanup(self.directory.cleanup)
        self.apk = Path(self.directory.name) / "fixture.apk"
        self.bundle = Path(self.directory.name) / "fixture.aab"
        self.bundle.write_bytes(b"synthetic bundle")
        with zipfile.ZipFile(self.apk, "w") as archive:
            archive.writestr("assets/runtime-dependencies.json", b"synthetic inventory")
        self.report = {"apk": {"signature_verified": True, "sha256": digest(self.apk), "version_code": 2, "version_name": "1.0.0"}, "bundle": {"sha256": digest(self.bundle)}}
        self.advisory = {"status": "no-known-advisories", "findings": [], "checked_at": datetime.now(timezone.utc).isoformat(), "inventory_sha256": hashlib.sha256(b"synthetic inventory").hexdigest()}

    def verify(self, code=2, name="1.0.0"):
        verify_inputs(self.apk, self.bundle, self.report, self.advisory, version_code=code, version_name=name)

    def test_matching_verified_inputs_are_accepted(self):
        self.verify()

    def test_unsigned_and_changed_artifacts_are_rejected(self):
        self.report["apk"]["signature_verified"] = False
        with self.assertRaisesRegex(ValueError, "Signed"):
            self.verify()
        self.report["apk"]["signature_verified"] = True
        self.bundle.write_bytes(b"different bundle")
        with self.assertRaisesRegex(ValueError, "identity"):
            self.verify()

    def test_advisory_for_another_inventory_is_rejected(self):
        self.advisory["inventory_sha256"] = "0" * 64
        with self.assertRaisesRegex(ValueError, "inventory"):
            self.verify()

    def test_incorrect_version_cannot_be_mislabeled_as_final(self):
        self.report["apk"]["version_name"] = "0.1.0-foundation"
        with self.assertRaisesRegex(ValueError, "artifact"):
            self.verify()

    def test_next_release_requires_both_exact_version_fields(self):
        self.report["apk"].update(version_code=3, version_name="1.0.1")
        self.verify(code=3, name="1.0.1")
        for code, name in ((2, "1.0.1"), (3, "1.0.0")):
            with self.subTest(code=code, name=name), self.assertRaisesRegex(ValueError, "artifact"):
                self.verify(code=code, name=name)

    def test_invalid_versions_cannot_become_export_paths(self):
        for code, name in ((0, "1.0.0"), (True, "1.0.0"), (2, "../escape"), (2, ""), (2, "v" * 65)):
            with self.subTest(code=code, name=name), self.assertRaisesRegex(ValueError, "Invalid"):
                self.verify(code=code, name=name)

    def test_stale_or_incomplete_advisory_is_rejected(self):
        self.advisory["checked_at"] = (datetime.now(timezone.utc) - timedelta(days=2)).isoformat()
        with self.assertRaisesRegex(ValueError, "stale"):
            self.verify()
        self.advisory["status"] = "incomplete"
        with self.assertRaisesRegex(ValueError, "complete"):
            self.verify()


if __name__ == "__main__":
    unittest.main()
