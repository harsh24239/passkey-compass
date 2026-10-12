#!/usr/bin/env python3
"""Drive isolated real SAF/JUnit flows and kill/relaunch the testOnly target process.

Run from the Android project root. Physical authentication is manual. Automatic
input requires emulator hardware and an in-memory synthetic-PIN environment value.
No production/debug package is killed, cleared, or used as fixture storage.
"""
import argparse
import os
import re
import subprocess
import threading
import queue
import time

PACKAGE = "com.passkeycompass.verification"
TEST_PACKAGE = PACKAGE + ".test"
ACTIVITY = PACKAGE + "/com.passkeycompass.verification.VerificationActivity"
CLASS = "com.passkeycompass.verification.VerificationRecoveryJourneyTest"
KEY = re.compile(r"[A-Z2-7]{5}(?:[- ]?[A-Z2-7]{5}){10}")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--serial", required=True)
    parser.add_argument("--adb", default=os.path.expanduser("~/Library/Android/sdk/platform-tools/adb"))
    parser.add_argument("--manual-authentication", action="store_true")
    parser.add_argument("--synthetic-emulator-pin-env")
    parser.add_argument("--only", choices=("saf", "process", "hardware", "key-loss", "all"), default="all")
    args = parser.parse_args()
    adb = [args.adb, "-s", args.serial]
    pin = None

    def clean(text):
        text = KEY.sub("<synthetic-recovery-key-redacted>", text)
        return text.replace(pin, "<synthetic-emulator-input-redacted>") if pin else text

    def run(arguments, timeout=30, check=True):
        result = subprocess.run(adb + arguments, capture_output=True, text=True, timeout=timeout)
        if check and result.returncode:
            raise RuntimeError(clean(result.stdout + result.stderr))
        return result

    if args.manual_authentication:
        if args.synthetic_emulator_pin_env:
            parser.error("Manual mode must not receive a credential source")
        auth_args = ["-e", "manualAuthentication", "true"]
    else:
        hardware = run(["shell", "getprop", "ro.hardware"]).stdout.strip()
        if hardware not in ("ranchu", "goldfish") or not args.synthetic_emulator_pin_env:
            parser.error("Physical devices require --manual-authentication; automatic input is emulator-only")
        pin = os.environ.get(args.synthetic_emulator_pin_env)
        if not pin or not re.fullmatch(r"[0-9]{4,16}", pin):
            parser.error("Synthetic emulator credential source is absent/invalid")
        auth_args = ["-e", "syntheticCredentialPin", pin]

    for apk in (
        "app/build/outputs/apk/deviceVerification/app-deviceVerification.apk",
        "app/build/outputs/apk/androidTest/deviceVerification/app-deviceVerification-androidTest.apk",
    ):
        run(["install", "-r", "-t", apk], timeout=90)
    print("Isolated testOnly APKs installed; physical input remains manual", flush=True)

    def instrument(methods, no_restart=False):
        selection = ",".join(CLASS + "#" + method for method in methods)
        return ["shell", "am", "instrument", "-w", "-r", *(["--no-restart"] if no_restart else []), "-e", "class", selection,
                *auth_args, "-e", "timeout_msec", "600000",
                TEST_PACKAGE + "/androidx.test.runner.AndroidJUnitRunner"]

    def passing(methods):
        result = run(instrument(methods), timeout=600, check=False)
        output = result.stdout + result.stderr
        print(clean(output), flush=True)
        if f"OK ({len(methods)} test" not in output or "FAILURES!!!" in output or "Process crashed" in output or "INSTRUMENTATION_STATUS_CODE: -4" in output:
            raise RuntimeError("Selected JUnit scope did not pass")

    def state():
        result = run(["shell", "content", "call", "--uri", f"content://{PACKAGE}.probe", "--method", "state"])
        return {key: value.strip() for key, value in re.findall(r"([a-z_]+)=([^,}\]]+)", result.stdout)}

    def wait_state(predicate, timeout=20):
        deadline = time.monotonic() + timeout
        last = {}
        while time.monotonic() < deadline:
            last = state()
            if predicate(last):
                return last
            time.sleep(0.2)
        raise RuntimeError("Scalar observation condition did not complete: " + str(last))

    def process_probe(method, stage, background):
        if background:
            # Attach without restart so AMS will not force-stop/remove the saved task on death.
            run(["shell", "am", "start", "-W", "-f", "0x10020000", "-n", ACTIVITY])
        process = subprocess.Popen(adb + instrument([method], no_restart=background), stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                                   text=True, bufsize=1)
        lines = queue.Queue()

        def reader():
            for line in process.stdout:
                lines.put(line)
            lines.put(None)

        threading.Thread(target=reader, daemon=True).start()
        deadline = time.monotonic() + 300
        ready = False
        try:
            while time.monotonic() < deadline:
                try:
                    line = lines.get(timeout=1)
                except queue.Empty:
                    continue
                if line is None:
                    break
                print(clean(line), end="", flush=True)
                if "probe_stage=" + stage in line:
                    ready = True
                    break
            if not ready:
                raise RuntimeError("Process-death preparation did not reach its asserted ready state")
            before = wait_state(lambda value: value.get("stage") == stage and value.get("lifecycle") == "RESUMED")
            if before.get("state_leak") != "false" or int(before.get("captures", "0")) < 1:
                raise RuntimeError("Saved-state audit failed before death")
            old_pid = before.get("pid", "")
            if not old_pid.isdigit() or int(old_pid) <= 1:
                raise RuntimeError("Refusing an invalid PID")
            if old_pid not in run(["shell", "pidof", PACKAGE]).stdout.split():
                raise RuntimeError("Observed PID does not belong to the isolated target")
            if not background:
                if before.get("authentication") != "UNLOCKED" or before.get("session_active") != "true":
                    raise RuntimeError("Foreground editor must have actual live authorization before death")
            else:
                run(["shell", "input", "keyevent", "3"])
                stopped = wait_state(lambda value: value.get("lifecycle") == "CREATED" and
                                     value.get("session_active") == "false" and
                                     int(value.get("captures", "0")) > int(before["captures"]))
                if stopped.get("restore_key_empty") != "true" or stopped.get("restore_preview_empty") != "true" or stopped.get("state_leak") != "false":
                    raise RuntimeError("Real background boundary did not discard restore input/preview")
            # Samsung SELinux blocks run-as signals; ask only this testOnly UID to SIGKILL itself.
            termination = run(["shell", "content", "call", "--uri", f"content://{PACKAGE}.probe",
                               "--method", "terminate", "--arg", old_pid]).stdout
            if "termination_scheduled=true" not in termination:
                raise RuntimeError("Isolated self-termination was not scheduled")
            deadline = time.monotonic() + 15
            while time.monotonic() < deadline:
                if old_pid not in run(["shell", "pidof", PACKAGE], check=False).stdout.split():
                    break
                time.sleep(0.2)
            else:
                raise RuntimeError("Original target process did not actually die")
            process.wait(timeout=20)
            while not lines.empty():
                line = lines.get_nowait()
                if line is not None:
                    print(clean(line), end="", flush=True)
            print("Preparation probe intentionally terminated; it is not counted as a passing JUnit case", flush=True)
            if background:
                # Resume the actual saved task directly, without adding/reordering an Activity.
                task_id = before.get("task_id", "")
                if not task_id.isdigit():
                    raise RuntimeError("Refusing an invalid saved task ID")
                run(["shell", "am", "task", "focus", task_id])
            else:
                # API33 does not expose --activity-new-task; numeric flags are portable.
                run(["shell", "am", "start", "-W", "-f", "0x10020000", "-n", ACTIVITY])
            cold = wait_state(lambda value: value.get("activity_present") == "true" and value.get("lifecycle") == "RESUMED")
            if cold.get("pid") == old_pid or cold.get("authentication") != "LOCKED" or cold.get("session_active") != "false" or cold.get("navigation_active") != "false":
                raise RuntimeError("New process restored authorization instead of a locked gate")
            if cold.get("secure_window") != "true" or cold.get("state_leak") != "false" or cold.get("restore_key_empty") != "true" or cold.get("restore_preview_empty") != "true":
                raise RuntimeError("Cold process security/sensitive-state checks failed")
            if background and (cold.get("task_id") != before.get("task_id") or cold.get("restored_bundle") != "true" or cold.get("incoming_audited") != "true"):
                raise RuntimeError("Background process case did not restore the same OS-saved task/bundle")
            print("PASS: actual process death, new locked process, scalar/saved-state checks" +
                  (", same OS-saved task restored" if background else ", killed while authorized in foreground"), flush=True)
            passing(["verifyColdRestartNeedsAuthenticationAndDiscardsDraft"])
        finally:
            if process.poll() is None:
                process.terminate()
                process.wait(timeout=10)

    if args.only in ("saf", "all"):
        passing(["realSafCancellationRevokesSessionWithoutCreatingAKit", "realSafExportVerifyAndRestore"])
    if args.only in ("process", "all"):
        process_probe("prepareEditorProcessDeath", "editor-ready", background=False)
        process_probe("prepareRestoreEntryProcessDeath", "restore-ready", background=True)
    if args.only == "hardware":
        if not args.manual_authentication:
            parser.error("Hardware biometric checks require manual authentication")
        capabilities = run(["shell", "content", "call", "--uri", f"content://{PACKAGE}.probe", "--method", "capabilities"]).stdout
        print(clean(capabilities), flush=True)
        if not re.search(r"strong_biometric_status=0(?:[,}])", capabilities):
            raise RuntimeError("Enrolled strong biometric unavailable; no hardware pass claimed")
        passing(["strongBiometricUnlockAndCredentialFallbackPreserveTheVaultKey", "missingDeviceKeyFailsClosedWithoutReplacingTheVault"])
    if args.only == "key-loss":
        passing(["missingDeviceKeyFailsClosedWithoutReplacingTheVault"])
    print("PASS: selected isolated device journeys; no broader device/provider claim", flush=True)


if __name__ == "__main__":
    main()
