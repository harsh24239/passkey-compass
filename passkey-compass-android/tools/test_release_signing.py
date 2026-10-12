import subprocess
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

import release_signing as signing


class SigningBoundaryTest(unittest.TestCase):
    def test_existing_keychain_identity_cannot_be_replaced(self):
        with patch.object(signing, "STORE") as store, patch.object(signing.subprocess, "run") as run:
            store.exists.return_value = False
            store.is_symlink.return_value = False
            run.return_value = subprocess.CompletedProcess([], 0)
            with self.assertRaisesRegex(RuntimeError, "refusing replacement"):
                signing.initialize()
            self.assertEqual(1, run.call_count)

    def test_build_credentials_are_environment_only_and_cache_is_disabled(self):
        with tempfile.TemporaryDirectory() as directory:
            store = Path(directory) / "fixture.p12"
            store.touch()
            with patch.object(signing, "STORE", store), patch.object(signing, "keychain_password", return_value="synthetic-private-value"), patch.object(signing.subprocess, "run") as run:
                run.return_value = subprocess.CompletedProcess([], 0)
                signing.build(2, "1.0.0")
                argv = run.call_args.args[0]
                self.assertNotIn("synthetic-private-value", " ".join(argv))
                self.assertIn("--no-configuration-cache", argv)
                self.assertEqual("synthetic-private-value", run.call_args.kwargs["env"]["PC_RELEASE_STORE_PASSWORD"])

    def test_keychain_failure_never_renders_child_output(self):
        with patch.object(signing.subprocess, "run", return_value=subprocess.CompletedProcess([], 1, "synthetic-private-value", "synthetic-private-value")):
            with self.assertRaises(RuntimeError) as error:
                signing.keychain_password()
            self.assertNotIn("synthetic-private-value", str(error.exception))

    def test_missing_keystore_prevents_password_lookup_and_build(self):
        with tempfile.TemporaryDirectory() as directory, patch.object(signing, "keychain_password") as password, patch.object(signing.subprocess, "run") as run:
            with patch.object(signing, "STORE", Path(directory) / "absent.p12"):
                with self.assertRaisesRegex(RuntimeError, "keystore"):
                    signing.build(2, "1.0.0")
            password.assert_not_called()
            run.assert_not_called()

    def test_bundletool_password_uses_pipe_without_password_file_or_argv(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            store = root / "fixture.p12"
            store.touch()
            bundle = root / "app/build/outputs/bundle/release/app-release.aab"
            bundle.parent.mkdir(parents=True)
            bundle.touch()
            with patch.object(signing, "ROOT", root), patch.object(signing, "STORE", store), patch.object(signing, "keychain_password", return_value="synthetic-private-value"), patch.object(signing.subprocess, "run") as run:
                run.return_value = subprocess.CompletedProcess([], 0, "", "")
                signing.apks(root / "delivery.apks", "default")
                self.assertIn("--ks-pass=file:/dev/stdin", run.call_args.args[0])
                self.assertNotIn("synthetic-private-value", " ".join(run.call_args.args[0]))
                self.assertEqual("synthetic-private-value\n", run.call_args.kwargs["input"])


if __name__ == "__main__":
    unittest.main()
