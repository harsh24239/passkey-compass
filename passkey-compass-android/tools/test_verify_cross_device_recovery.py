"""Meaningful transfer-boundary checks; no Android or secret input required."""
import hashlib
import json
import unittest
from verify_cross_device_recovery import MAX_BACKUP_BYTES, validate_receipt


class TransferBoundaryTest(unittest.TestCase):
    def setUp(self):
        self.backup = b"PCBK" + b"synthetic-encrypted-fixture"
        self.receipt = {"format": 1, "fileId": "a" * 32 + ".pcbak", "accountCount": 3,
                        "snapshotDigest": "b" * 64, "sourceCiphertextDigest": "c" * 64,
                        "backupDigest": hashlib.sha256(self.backup).hexdigest(), "backupBytes": len(self.backup),
                        "sourceAlias": "passkey_compass_restore_" + "d" * 32 + "_v1", "sourceKeysRemoved": True}

    def validate(self, backup=None):
        return validate_receipt(json.dumps(self.receipt).encode(), self.backup if backup is None else backup)

    def test_accepts_only_the_public_receipt_and_matching_ciphertext(self):
        self.assertEqual(self.receipt, self.validate())

    def test_refuses_added_recovery_material(self):
        self.receipt["recoveryKey"] = "synthetic-forbidden-field"
        with self.assertRaises(ValueError): self.validate()

    def test_rejects_ciphertext_change_or_length_mismatch(self):
        for backup in (self.backup[:-1], self.backup[:-1] + b"x"):
            with self.assertRaises(ValueError): self.validate(backup)

    def test_requires_source_keys_to_be_removed(self):
        for value in (False, "true", 1):
            self.receipt["sourceKeysRemoved"] = value
            with self.assertRaises(ValueError): self.validate()

    def test_rejects_path_escape_and_non_fixture_alias(self):
        self.receipt["fileId"] = "../../vault.snapshot.v1"
        with self.assertRaises(ValueError): self.validate()
        self.receipt["fileId"] = "a" * 32 + ".pcbak"
        self.receipt["sourceAlias"] = "passkey_compass_device_unlock_v1"
        self.assertEqual(self.receipt, self.validate())
        self.receipt["sourceAlias"] = "unrelated_alias"
        with self.assertRaises(ValueError): self.validate()

    def test_rejects_duplicate_metadata_and_oversize_transfer(self):
        duplicate = json.dumps(self.receipt)[:-1] + ', "format": 1}'
        with self.assertRaises(ValueError): validate_receipt(duplicate.encode(), self.backup)
        with self.assertRaises(ValueError): self.validate(b"PCBK" + bytes(MAX_BACKUP_BYTES))


if __name__ == "__main__":
    unittest.main()
