#!/usr/bin/env python3
"""Transfer only synthetic encrypted backup bytes between two verification devices.

Recovery-key recording/confirmation/entry and Android authentication are manual.
No recovery key, credential, vault envelope or plaintext snapshot reaches this host.
Run from the Android project root after building both deviceVerification APKs.
The controller supports staged execution so manual device actions happen between
short commands instead of during a hidden long-running host command:

  --phase prepare-source  install/clear and start the source test, then return
  --phase source-screen   wait until source authentication/key screen is ready
  --phase transfer-target transfer after source confirmation and start receiver test
  --phase target-screen   wait until receiver key entry is ready
  --phase finish-target   verify the receiver completed restore
"""
import argparse
import hashlib
import json
import os
import re
import subprocess
import sys
import time
import subprocess

PACKAGE = "com.passkeycompass.verification"
CLASS = "com.passkeycompass.verification.VerificationRecoveryJourneyTest"
MANUAL_CLASS = "com.passkeycompass.verification.ManualCrossDeviceRecoveryTest"
MAX_BACKUP_BYTES = 8 * 1024 * 1024 + 130  # Exact production v1 container bound.
RECEIPT_FIELDS = {"format", "fileId", "accountCount", "snapshotDigest", "sourceCiphertextDigest",
                  "backupDigest", "backupBytes", "sourceAlias", "sourceKeysRemoved"}
RECOVERY_KEY = re.compile(r"[A-Z2-7]{5}(?:[- ]?[A-Z2-7]{5}){10}", re.IGNORECASE)
SOURCE_ALIAS = re.compile(r"(?:passkey_compass_restore_[0-9a-f]{32}_v1|passkey_compass_device_unlock_v1)")


def validate_receipt(encoded, backup):
    if not 1 <= len(encoded) <= 4096:
        raise ValueError("Public receipt size is invalid")
    def unique_object(pairs):
        result = {}
        for key, value in pairs:
            if key in result:
                raise ValueError("Duplicate public receipt field")
            result[key] = value
        return result
    receipt = json.loads(encoded, object_pairs_hook=unique_object)
    if not isinstance(receipt, dict) or set(receipt) != RECEIPT_FIELDS:
        raise ValueError("Unexpected public receipt fields; transfer refused")
    if type(receipt["format"]) is not int or receipt["format"] != 1 or receipt["sourceKeysRemoved"] is not True:
        raise ValueError("Source-vault/key removal was not confirmed")
    if type(receipt["accountCount"]) is not int or receipt["accountCount"] != 3:
        raise ValueError("Unexpected synthetic fixture count")
    if not isinstance(receipt["fileId"], str) or not re.fullmatch(r"[0-9a-f]{32}\.pcbak", receipt["fileId"]):
        raise ValueError("Invalid owned document ID")
    if not isinstance(receipt["sourceAlias"], str) or not SOURCE_ALIAS.fullmatch(receipt["sourceAlias"]):
        raise ValueError("Invalid source generation alias")
    for field in ("snapshotDigest", "sourceCiphertextDigest", "backupDigest"):
        if not isinstance(receipt[field], str) or not re.fullmatch(r"[0-9a-f]{64}", receipt[field]):
            raise ValueError("Invalid public digest")
    if type(receipt["backupBytes"]) is not int or not 1 <= len(backup) <= MAX_BACKUP_BYTES or len(backup) != receipt["backupBytes"]:
        raise ValueError("Encrypted backup size mismatch")
    if backup[:4] != b"PCBK" or hashlib.sha256(backup).hexdigest() != receipt["backupDigest"]:
        raise ValueError("Transferred ciphertext integrity mismatch")
    return receipt


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", required=True)
    parser.add_argument("--target", required=True)
    parser.add_argument("--adb", default=os.path.expanduser("~/Library/Android/sdk/platform-tools/adb"))
    parser.add_argument("--phase", choices=("prepare-source", "source-screen", "transfer-target", "target-screen", "finish-target"), default="prepare-source")
    args = parser.parse_args()
    if args.source == args.target:
        parser.error("Source and receiving device must be different")

    def run(serial, arguments, data=None, timeout=60):
        result = subprocess.run([args.adb, "-s", serial, *arguments], input=data,
                                capture_output=True, timeout=timeout)
        if result.returncode:
            raise RuntimeError("Device operation failed; output withheld to protect transient input")
        return result.stdout

    def install_and_clear(serial):
        run(serial, ["get-state"])
        for apk in ("app/build/outputs/apk/deviceVerification/app-deviceVerification.apk",
                    "app/build/outputs/apk/androidTest/deviceVerification/app-deviceVerification-androidTest.apk"):
            run(serial, ["install", "-r", "-t", apk], timeout=90)
        run(serial, ["shell", "pm", "clear", PACKAGE])

    def start_test(serial, method):
        # Do not use -w here. Android's asynchronous instrumentation mode keeps the
        # test process alive after this short stage command returns, allowing the
        # operator to interact with the real Activity between stages.
        output = run(serial, ["shell", "am", "instrument", "-r", "-e", "class", MANUAL_CLASS + "#" + method,
                   "-e", "manualAuthentication", "true", "-e", "timeout_msec", "600000",
                   PACKAGE + ".test/androidx.test.runner.AndroidJUnitRunner"], timeout=30)
        return output

    def state(serial):
        output = run(serial, ["shell", "content", "call", "--uri", f"content://{PACKAGE}.probe", "--method", "state"])
        return {key: value.strip() for key, value in re.findall(r"([a-z_]+)=([^,}\]]+)", output.decode(errors="replace"))}

    def wait_stage(serial, expected, timeout=600):
        deadline = time.monotonic() + timeout
        while time.monotonic() < deadline:
            current = state(serial)
            if current.get("cross_stage") == expected:
                return
            if current.get("cross_result") == "failed" or current.get("cross_stage") in ("failed", "cleanup-failed"):
                last_stage = current.get("cross_last_stage", "unknown")
                raise RuntimeError("Source fixture failed after stage: " + last_stage)
            time.sleep(1)
        raise RuntimeError("Timed out waiting for scalar stage: " + expected)

    def wait_receipt(timeout=300):
        deadline = time.monotonic() + timeout
        while time.monotonic() < deadline:
            result = subprocess.run([args.adb, "-s", args.source, "shell", "run-as", PACKAGE,
                                     "test", "-s", "no_backup/verification-cross-receipt.json"], capture_output=True)
            if result.returncode == 0:
                return
            time.sleep(2)
        raise RuntimeError("Timed out waiting for source kit confirmation")

    def receipt_and_backup():
        receipt_bytes = run(args.source, ["exec-out", "run-as", PACKAGE, "cat", "no_backup/verification-cross-receipt.json"])
        try:
            receipt = json.loads(receipt_bytes)
        except json.JSONDecodeError as error:
            raise ValueError("Source public receipt is not valid JSON") from error
        file_id = receipt.get("fileId") if isinstance(receipt, dict) else None
        if not isinstance(file_id, str) or not re.fullmatch(r"[0-9a-f]{32}\.pcbak", file_id):
            raise ValueError("Invalid owned source file ID")
        backup = run(args.source, ["exec-out", "run-as", PACKAGE, "cat", "no_backup/verification-documents/" + file_id])
        validate_receipt(receipt_bytes, backup)
        return receipt_bytes, receipt, file_id, backup

    def push_bytes(serial, path, data):
        # Do not invoke `run-as ... sh -c`: on some physical Android shells that
        # combination escapes the app working directory and cannot see no_backup.
        # Direct tee runs under the package UID and keeps the ciphertext private.
        command = [args.adb, "-s", serial, "shell", "-T", "run-as", PACKAGE, "tee", path]
        result = subprocess.run(command, input=data, capture_output=True, timeout=60)
        if result.returncode:
            raise RuntimeError("Could not transfer isolated test bytes")
        run(serial, ["shell", "run-as", PACKAGE, "chmod", "600", path])

    def passing(serial, method):
        # Stream only instrumentation status; no screenshots, key arguments or host input injection.
        command = [args.adb, "-s", serial, "shell", "am", "instrument", "-w", "-r", "-e", "class", CLASS + "#" + method,
                   "-e", "manualAuthentication", "true", "-e", "timeout_msec", "600000",
                   PACKAGE + ".test/androidx.test.runner.AndroidJUnitRunner"]
        process = subprocess.Popen(command, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, bufsize=1)
        output = []
        for line in process.stdout:
            safe = RECOVERY_KEY.sub("<synthetic-recovery-key-redacted>", line)
            output.append(safe)
            print(safe, end="", flush=True)
            if "cross_stage=record-source-key-and-confirm-kit" in line:
                print("SOURCE ACTION: record the displayed fake recovery key separately; tap 'I've stored my recovery key', enter it, then tap 'Confirm recovery key'.", flush=True)
            elif "cross_stage=enter-recorded-key-on-receiver-and-verify" in line:
                print("TARGET ACTION: enter the separately recorded source recovery key, then tap 'Verify backup'.", flush=True)
            elif "cross_stage=reenter-key-and-authorize-new-phone-restore" in line:
                print("TARGET ACTION: re-enter the recorded recovery key, tap the authorization button, and approve Android's phone authentication prompt.", flush=True)
        process.wait(timeout=600)
        output = "".join(output)
        if process.returncode or "OK (1 test)" not in output or any(value in output for value in ("FAILURES!!!", "Process crashed", "INSTRUMENTATION_STATUS_CODE: -4")):
            raise RuntimeError("Cross-device JUnit scope did not pass")

    if args.phase == "prepare-source":
        install_and_clear(args.source)
        install_and_clear(args.target)
        start_test(args.source, "createCrossDeviceRecoveryKit")
        print("SOURCE TEST STARTED: approve Android authentication on the source device when it appears. Then run --phase source-screen.", flush=True)
        return
    if args.phase == "source-screen":
        wait_stage(args.source, "source-key-display")
        print("SOURCE READY: record the displayed key, tap the public confirmation button, enter the key, and tap Confirm. Then run --phase transfer-target.", flush=True)
        return
    if args.phase == "transfer-target":
        wait_receipt()
        receipt_bytes, receipt, file_id, backup = receipt_and_backup()
        run(args.target, ["shell", "run-as", PACKAGE, "mkdir", "-p", "no_backup/verification-cross-import"])
        push_bytes(args.target, "no_backup/verification-cross-import/backup.pcbak", backup)
        push_bytes(args.target, "no_backup/verification-cross-import/receipt.json", receipt_bytes)
        start_test(args.target, "restoreCrossDeviceRecoveryKit")
        print("TARGET TEST STARTED: run --phase target-screen, then enter the recorded key on vivo and follow the restore prompts.", flush=True)
        return
    if args.phase == "target-screen":
        wait_stage(args.target, "target-enter-key")
        print("TARGET READY: enter the separately recorded key on vivo, tap Verify, re-enter it, authorize restore, and approve Android authentication. Then run --phase finish-target.", flush=True)
        return
    if args.phase == "finish-target":
        deadline = time.monotonic() + 300
        while time.monotonic() < deadline:
            state_output = state(args.target)
            if state_output.get("cross_result") == "passed":
                print("PASS: two-device key-separated recovery, fresh target key and authenticated reopen", flush=True)
                receipt_bytes, receipt, file_id, backup = receipt_and_backup()
                run(args.source, ["shell", "run-as", PACKAGE, "rm", "no_backup/verification-documents/" + file_id, "no_backup/verification-cross-receipt.json"])
                return
            time.sleep(2)
        raise RuntimeError("Timed out waiting for receiver restore completion")


if __name__ == "__main__":
    try:
        main()
    except (ValueError, RuntimeError, subprocess.TimeoutExpired) as error:
        print("FAIL: " + str(error), file=sys.stderr)
        sys.exit(1)
