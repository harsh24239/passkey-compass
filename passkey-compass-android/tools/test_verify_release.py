"""Negative boundaries for packaged release evidence; all artifacts are synthetic."""
import io
import json
import struct
import tempfile
import unittest
import zipfile
from pathlib import Path
from unittest.mock import patch

import verify_release as verifier


class ReleaseVerificationTest(unittest.TestCase):
    def setUp(self):
        self.temporary = tempfile.TemporaryDirectory()
        self.addCleanup(self.temporary.cleanup)
        self.root = Path(self.temporary.name)
        self.assets = self.root / "assets"
        self.assets.mkdir()
        self.texts = {
            name: ("Synthetic notice: " + name).encode()
            for name in ("privacy.txt", "geist-ofl.txt", "apache-2.0.txt", "protobuf-license.txt")
        }
        for name, text in self.texts.items():
            (self.assets / name).write_bytes(text)

    @staticmethod
    def archive(entries):
        buffer = io.BytesIO()
        with zipfile.ZipFile(buffer, "w") as archive:
            for name, data in entries.items():
                archive.writestr(name, data)
        return zipfile.ZipFile(io.BytesIO(buffer.getvalue()))

    def notices(self, *, components=None, scope="releaseRuntimeClasspath", prefix="assets/"):
        if components is None:
            components = [{"group": "com.google.protobuf", "name": "protobuf-java",
                           "version": "4.33.6", "licenses": [{"name": "BSD-3-Clause"}]}]
        return {prefix + name: data for name, data in {
            **self.texts,
            "runtime-notices.txt": b"Synthetic resolved notices",
            "runtime-dependencies.json": json.dumps({"scope": scope, "components": components}).encode(),
        }.items()}

    def test_notice_checks_accept_matching_apk_and_bundle_assets(self):
        for prefix in ("assets/", "base/assets/"):
            with self.subTest(prefix=prefix), self.archive(self.notices(prefix=prefix)) as archive:
                self.assertEqual(1, verifier.notices(archive, prefix, self.assets))

    def test_notice_checks_reject_missing_empty_and_changed_assets(self):
        for fault in ("missing", "empty", "changed"):
            entries = self.notices()
            if fault == "missing":
                del entries["assets/privacy.txt"]
            else:
                entries["assets/privacy.txt"] = b"" if fault == "empty" else b"Changed notice"
            with self.subTest(fault=fault), self.archive(entries) as archive:
                with self.assertRaises(verifier.CheckFailure):
                    verifier.notices(archive, "assets/", self.assets)

    def test_inventory_rejects_wrong_scope_empty_licenses_and_changed_protobuf(self):
        for fault in ("scope", "empty", "license", "protobuf"):
            component = {"group": "com.google.protobuf", "name": "protobuf-java",
                         "version": "4.33.6", "licenses": [{"name": "BSD-3-Clause"}]}
            if fault == "license":
                component["licenses"] = []
            if fault == "protobuf":
                component["version"] = "0.0.0-synthetic"
            entries = self.notices(components=[] if fault == "empty" else [component],
                                   scope="debugRuntimeClasspath" if fault == "scope" else "releaseRuntimeClasspath")
            with self.subTest(fault=fault), self.archive(entries) as archive:
                with self.assertRaises(verifier.CheckFailure):
                    verifier.notices(archive, "assets/", self.assets)

    def test_inventory_rejects_instrumentation_tooling_and_test_coroutines(self):
        for group, name in (("androidx.test", "runner"), ("androidx.compose.ui", "ui-test-junit4"),
                            ("androidx.compose.ui", "ui-tooling-android"),
                            ("org.jetbrains.kotlinx", "kotlinx-coroutines-test-jvm")):
            component = {"group": group, "name": name, "version": "1.0", "licenses": [{"name": "Apache-2.0"}]}
            with self.subTest(name=name), self.archive(self.notices(components=[component])) as archive:
                with self.assertRaisesRegex(verifier.CheckFailure, "Test/debug dependency"):
                    verifier.notices(archive, "assets/", self.assets)

    @staticmethod
    def elf(alignment=16384, file_offset=0):
        data = bytearray(120)
        data[:6] = b"\x7fELF\x02\x01"
        struct.pack_into("<Q", data, 32, 64)
        struct.pack_into("<HH", data, 54, 56, 1)
        struct.pack_into("<IIQQQQQQ", data, 64, 1, 5, file_offset, 0, 0, 0, 0, alignment)
        return data

    def test_native_alignment_accepts_16kb_and_rejects_small_or_incongruent_loads(self):
        name = "lib/arm64-v8a/libsynthetic.so"
        with self.archive({name: self.elf()}) as archive:
            self.assertEqual(16384, verifier.native_alignment(archive)[0]["minimum_load_alignment"])
        for data in (self.elf(alignment=4096), self.elf(file_offset=1), b"not-an-elf"):
            with self.subTest(data_length=len(data)), self.archive({name: data}) as archive:
                with self.assertRaises(verifier.CheckFailure):
                    verifier.native_alignment(archive)

    def test_manifest_rejects_security_policy_drift(self):
        baseline = '''E: manifest
  A: package="com.passkeycompass"
  E: application
    A: android:allowBackup="false"
    A: android:usesCleartextTraffic="false"
    E: activity
      A: android:name="com.passkeycompass.MainActivity"
      A: android:exported="true"
      A: android:windowSoftInputMode=0x00000010
'''
        variants = (
            baseline.replace('package="com.passkeycompass"', 'package="com.passkeycompass.debug"'),
            baseline.replace('allowBackup="false"', 'allowBackup="true"'),
            baseline.replace('usesCleartextTraffic="false"', 'usesCleartextTraffic="true"'),
            baseline.replace('E: application', 'E: application\n    A: android:debuggable="true"'),
            baseline.replace('E: application', 'E: application\n    A: android:testOnly="true"'),
            baseline.replace('E: application', 'E: uses-permission\n    A: android:name="android.permission.INTERNET"\n  E: application'),
            baseline.replace('      A: android:exported="true"\n', ''),
            baseline.replace('com.passkeycompass.MainActivity', 'com.example.UnexpectedExport'),
            baseline.replace('windowSoftInputMode=0x00000010', 'windowSoftInputMode=0x00000020'),
        )
        for index, manifest in enumerate(variants):
            with self.subTest(index=index), patch.object(verifier, "run", return_value=manifest):
                with self.assertRaises(verifier.CheckFailure):
                    verifier.verify_apk(self.root / "synthetic.apk", self.root, self.assets)

    def test_decoded_xml_rejects_empty_and_multiple_roots(self):
        for text in ("", "E: manifest\nE: application"):
            with self.subTest(text=text), self.assertRaises(verifier.CheckFailure):
                verifier.xml_tree(text)

    def test_failed_or_unsigned_required_check_removes_previous_success_report(self):
        report = self.root / "report.json"
        for fault in ("inspection", "unsigned"):
            report.write_text('{"previous": "success"}', encoding="utf-8")
            arguments = ["verify_release.py", "--build-tools", str(self.root), "--report", str(report), "--require-signed"]
            result = {"signature_verified": False}
            error = verifier.CheckFailure("Synthetic inspection failure") if fault == "inspection" else None
            with self.subTest(fault=fault), patch("sys.argv", arguments), \
                    patch.object(verifier, "verify_apk", return_value=result, side_effect=error):
                with self.assertRaises(verifier.CheckFailure):
                    verifier.main()
                self.assertFalse(report.exists(), "Failed inspection must not leave stale successful evidence")


if __name__ == "__main__":
    unittest.main()
