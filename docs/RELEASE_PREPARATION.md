# Passkey Compass — local release preparation

> [!NOTE]
> **Status:** Owner-signed 1.0.2 app update verified and installed on 2026-10-12. External
> public-release gates remain open.

This document covers engineering preparation. It is not an independent security assessment or
Play approval.
See [WORK_PROGRESS.md](WORK_PROGRESS.md) for exact executions and current blockers.

**Latest P27:** Signed 1.0.2 (version code 4) adds cancellable backup creation, accurate privacy text and
installed-version display. App JVM 68/68, tooling 30/30, lint 0/0, seven focused API35 cases and
current signed artifact/advisory checks pass. Minified split release opens About; same-UID
Samsung update/launch passes. `PUBLISHING_PACKAGE.md` contains prepared listing/support copy
and the real owner inputs needed for publication. `RELEASE_HANDOFF.md` is the current delivery map.

**Earlier P25:** [`RELEASE_HANDOFF.md`](RELEASE_HANDOFF.md) records the signed version 2 baseline,
protected permanent signing identity, API30/API35 same-key split-update passes, Samsung
manual-authenticated/SAF/Copy/process/2x/TalkBack scope and artifact hashes. Current suites:
27 default cases and 5 authenticated graph cases on each of API30/API35/Samsung; Python 28/28,
156 existing JVM cases, lint 0/0 and required-signature/advisory checks pass. The owner-signed
APK is installed on Samsung; session QA packages and emulator credentials are cleaned.
The paragraphs below labelled older checkpoints retain their historical signing/test status.

**Earlier P25 checkpoint (section 56):** target SDK 37, Gradle 9.8.1/Kotlin 2.4.21/Tink 1.23.0;
156 JVM tests and 18 Python tests pass, lint 0/0 and unsigned APK/AAB checks pass. Current
default suites pass 27/27 on API37 and Samsung API33; the API37 authenticated graph passes 5/5.
Exact 640×288dp/2x generator/IME, real SAF/Copy and controlled process-restart cases also pass.
OSV exact-version lookup reports no known advisories for 131 resolved components. See
`COMPLETION_CHECKLIST.md` for remaining signed-runtime/delivery, other-device, physical
accessibility/provider, independent-review and owner-input gates. Publication is deferred.

**2026-10-12 local rerun:** the documented Gradle build/test/lint/artifact command passed in
42s with 221 actionable tasks (26 executed, 195 up-to-date). Packaged verification and the
18 Python tooling tests passed; the dependency scan passed after setting
`SSL_CERT_FILE=/etc/ssl/cert.pem`. Root TypeScript/Vite checks and `pnpm audit --prod` passed
after restoring ignored web dependencies. No device is attached and bundletool is unavailable,
so runtime API30/API35 and delivery-APK validation remain pending.

**Historical P19 physical checkpoint (PROJECT_CONTEXT.md section 49):** Samsung API33
completed the full 25-case default suite (**498.388s**, no failures/skips) and one
additional real recovery-screen Copy journey (**36.65s**) with manual authentication,
actual kit creation, external paste and locked return. QA was isolated in `.releaseqa`
and `.verification`; temporary packages were removed afterward. Builds/lint/artifact
checks pass. Broader device/manual/review/signing/publishing gates remain.

**P18 local checkpoint (section 48):** all 221 tasks in a fresh
native Mac build executed; **156 JVM tests**, debug/test APK, minified unsigned APK/AAB,
lint **0 errors/8 warnings**, 131-component packaged verifier and 6 Python tests passed.
The current API35 default suite executes **25 cases, zero failures/errors/skips**, including
separate-UID recovery-key paste, five-minute focused key expiry, password expiry and
timer replacement preservation. The final connected/lint/release run passed in 8m56s.
Samsung was USB-unauthorized during P18; P19 now supplies the selected physical
clipboard/full-Copy evidence. Background expiry and other OEMs remain separate.
The following older counts describe historical evidence, not the current totals.

**P20 accessibility checkpoint (PROJECT_CONTEXT.md section 50):** public double-text
tablet portrait/landscape and constrained phone portrait/landscape checks pass. Manual
TalkBack acceptance passed for Welcome, unlock choices/selected states and bottom tabs.
Authenticated tablet portrait/landscape and phone portrait layout/IME checks pass; the
constrained phone-landscape generator fixture remains a narrow test-harness limitation.
Final local checks pass. After USB reauthorization, TalkBack/accessibility was disabled,
original settings were read back and temporary QA packages/logs were removed. The
constrained phone-landscape generator fixture remains a narrow test-harness limitation.

**P21 publisher-versioned artifact checkpoint (PROJECT_CONTEXT.md section 52):** version
code 1/name 1.0.0 minified release APK/AAB built successfully with all 221 tasks executed;
packaged verifier passes with 131 runtime components, lint is 0 errors/8 warnings and
Python tooling tests pass 6/6. APK SHA-256 is
`5b4f61adb8c7efe89fc48ceeeb6ec68a205631927307abb0c9189ae745c78290`; AAB SHA-256 is
`33cac0a325a98a88a8eee0732b7f82f7ddff29e6e4d2dcbba0e98c1324d83dec`. All four signing
environment variables are absent, so these remain unsigned engineering artifacts.

Earlier corrected native/device checkpoint passed in 7m 28s: 154 JVM tests, 20 default
API35 Android cases plus four directly executed interactive credential regressions
(24 distinct cases), debug/test/minified APKs, unsigned AAB and lint (0 errors/7
warnings). The same four interactive cases pass on constrained API37 with optional
Google services disabled only in that disposable target. Early-AAD authorization
ordering is corrected. Earlier section-25 native rebuild passed in 6m 54s, cleaned
test APK/lint passed, 20 default API35 cases reran, three physical API36 vault
journeys and one controlled API35 real foreground-timeout case passed. Physical
inactivity subsequently passed on Samsung API33 in section 26, together with the
other three vault UI/lifecycle cases across runs. Test-only result scrolling and
APK/lint checks passed; production/JVM/release source unchanged. The earlier vivo
idle interval remains input-contaminated; wider hardware/recovery UI remains. Packaged verifier
  passed with 131 resolved runtime components and 16 KB
native alignment. Required-signature and partial-signing negative checks correctly
rejected unsigned/incomplete inputs. Production signing remains unexecuted.

Historical sections 36–39: P11 Samsung real SAF/process-lifecycle re-verification and
Android backup eligibility after the provider/security boundaries, local release
baseline, Samsung→vivo recovery and P14 modern wording. Section 27 remains the
historical physical SAF/process-death checkpoint; the interrupted verification-only
coroutine fix was verified; Samsung real SAF recovery/cancellation passed together,
abrupt foreground/background process
death/same OS-saved task/Bundle restoration/fresh authenticated cold reopening passed.
Intentionally killed preparations are not JUnit passes; provider is isolated synthetic
  ciphertext through the real Android picker; section 32 also passes key-separated
cross-device source/receiver recovery. Final native/default-device checks passed
in **3m 19s**: 154 JVM baseline (app 53 reran/others up-to-date), 20 reexecuted default
API35 cases, debug/test/verification APKs, rebuilt unsigned minified APK/AAB, lint
**0 errors/7 warnings** and packaged verifier. Normal debug/release exclude the
verification components/coroutine-test handler; artifact hashes are in section 27
and `app/build/reports/release-verification.json`. Adaptive icon is packaged.

## Build and inspect

From `passkey-compass-android/`, with Java 25 available for the declared Gradle daemon,
JDK 17 module toolchains, native Android SDK tools and Python 3.11+:

```sh
./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest \
  :app:assembleDebugAndroidTest :app:assembleDebug :app:assembleRelease \
  :app:bundleRelease :app:lintDebug --max-workers=2 --no-daemon
python3 tools/verify_release.py \
  --build-tools "$ANDROID_HOME/build-tools/36.0.0" \
  --bundle app/build/outputs/bundle/release/app-release.aab
python3 -m unittest discover -s tools -p 'test_*.py'
python3 tools/verify_dependencies.py
```

The verifier checks the **packaged APK**, not just the source manifest: application
ID, non-debug/test-only mode, explicit offline/cleartext policy, reviewed exported
components, modern/legacy backup exclusions, orientation/IME policy, notice assets,
runtime inventory, zip alignment and 64-bit ELF 16 KB load alignment. It writes
artifact sizes/SHA-256/evidence to `app/build/reports/release-verification.json` and
fails on contract changes. `allowBackup=false`/XML checks do not prove every OEM's
transfer behavior. The optional AAB check covers structure/assets/ELF; delivery APKs
must additionally be generated/validated with bundletool and Play tooling.

No signer is configured by default: minified/resource-shrunk APK and AAB outputs
are **unsigned engineering artifacts**. Signature absence is reported. With a
publisher-built signed APK, supply `--apk <signed-apk> --require-signed`; this
verifies a signature, not publisher identity or Play signing continuity.

### Current device and clipboard verification

Use an isolated API30+ test target with a secure screen lock. Confirm the app/test
APK package and signatures match before installing on hardware; do not uninstall
an existing user vault to resolve a signature mismatch. Physical authentication is
manual; synthetic credentials belong only to disposable emulators.

For a separate hardware QA package, build app and tests together:

```sh
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest \
  -PcompassDebugSuffix=.releaseqa --max-workers=2 --no-daemon
```

This produces `com.passkeycompass.releaseqa` and `.releaseqa.test` in the usual debug
output paths. Install both with `adb -s "<test-device>" install --user 0 -r -t <apk>`.
Use the `.releaseqa.test` runner instead of `.debug.test` in direct commands below.
The property accepts only `.debug` (default), `.preview` and `.releaseqa`; all variants
retain their real application behavior. Build without the property to restore normal
debug artifacts. Release and `deviceVerification` identities are fixed.

```sh
ANDROID_SERIAL="<test-device>" ./gradlew :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.timeout_msec=420000 \
  --max-workers=2 --no-daemon
```

The default suite now includes the real five-minute clipboard check; allow roughly
eight minutes and read the XML for failures/skips rather than relying only on exit
status. Four interactive credential cases retain their separately selected scope.

On P19's Samsung, the final direct default run used
`-e notAnnotation com.passkeycompass.security.RequiresDisposableCredential -e timeout_msec 420000`
and a device-local detached `am instrument` process. This kept the automation connection
alive across host USB interruptions. Treat an incomplete host stream as interrupted;
inspect the device-local result and every case status before claiming success. Keep
such logs synthetic-only and remove them afterward.

After installing matching debug/test APKs, focused cross-app paste is reproducible with:

```sh
adb -s "<test-device>" shell am instrument -w -r \
  -e class 'com.passkeycompass.security.PlatformSecurityInstrumentedTest#sensitiveClipboardRemainsPasteableAfterActivityStops' \
  -e timeout_msec 90000 \
  com.passkeycompass.debug.test/androidx.test.runner.AndroidJUnitRunner
```

For just the real-time timer cases, replace `-e class ...` with
`-e annotation com.passkeycompass.security.RequiresExtendedClipboardWait` and use
`-e timeout_msec 420000`. These use synthetic values and the actual application
clipboard owner. Paste occurs in a separate foreground UID with the source stopped;
expiry checks run with the source focused. They do not establish reliable background
cleanup, process-kill behavior, OEM results or the entire key-ceremony UI flow.

The separate testOnly verification journey
`VerificationRecoveryJourneyTest#realRecoveryScreenCopyPastesIntoAnotherAppAndLocksTheVault`
now covers that actual UI flow. Build with `-PcompassTestBuildType=deviceVerification`
and `:app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest`;
select the test on the `.verification.test` runner with `-e manualAuthentication true`
and `-e timeout_msec 600000`. Three Android approvals are manual. Redact key-shaped
output, use only the owned synthetic verification fixture, and remove both testOnly
packages afterward. P19 passed this exact scope on Samsung API33.

## Publisher signing and version inputs

Keep the keystore outside this workspace; inject all four environment variables
from the publisher's protected credential manager/build system:

- `PC_RELEASE_STORE_FILE` — existing keystore path.
- `PC_RELEASE_STORE_PASSWORD`.
- `PC_RELEASE_KEY_ALIAS`.
- `PC_RELEASE_KEY_PASSWORD`.

Partial configuration fails with a value-free error. No production key is generated,
no password is printed and no debug signing fallback exists for release. Ignore
rules exclude ordinary keystore files, not an assurance against arbitrary secrets.
Follow Play App Signing/upload-key separation, recovery and rotation requirements.
Never pass passwords as Gradle CLI properties or store them in project files.
Gradle tasks here have not been designed for configuration-cache secret persistence;
do not enable configuration cache with these credentials without reviewing its storage.

Use `-PcompassVersionCode=<positive-integer> -PcompassVersionName=<version>` for a
publisher-approved build. Defaults are now `4` / `1.0.2`. On the owner's Mac,
`python3 tools/release_signing.py build --version-code 4 --version-name 1.0.2` retrieves the
authorized credential from Keychain and signs without exposing passwords in argv/files.
The explicit `initialize` action has already run and refuses replacement. Retain mapping,
artifact hashes, toolchain/dependency inventory and signing certificate fingerprints
outside source control as release evidence. Installing an unsigned APK is not a test.

## Dependencies and notices

`:app:exportReleaseInventory` resolves **releaseRuntimeClasspath**, excludes local
modules, follows at most five parent POMs for inherited license metadata, and records
metadata provenance. It packages `runtime-dependencies.json`/`runtime-notices.txt`
as generated assets using AGP's Variant Sources API. Identical archive license texts
are deduplicated with every original attribution path retained. Missing metadata is
visible; the artifact verifier fails while any component lacks it.

The public Welcome and authenticated Settings entry **Privacy and open-source
notices** displays offline text, complete Geist OFL/Apache/Protocol Buffers BSD
licenses and collected dependency notices. The font license is copied from retained
reference provenance; the protobuf notice is pinned to 4.33.6/v33.6. This licenses
third-party material; it does not assign an app-source license or declare publisher
copyright. Dependency changes require fresh attribution/notice review, including
nested/native/upstream NOTICE obligations not necessarily exposed by an artifact POM.
The inventory is not a vulnerability scan or a certified SBOM.

`tools/verify_dependencies.py` separately queries OSV with exact public Maven coordinates.
It fails on malformed/incomplete responses, refuses stale successful evidence and records
the inventory SHA/timestamp/findings in `app/build/reports/dependency-advisories.json`.
On this Mac's Python installation, use `SSL_CERT_FILE=/etc/ssl/cert.pem` if the default CA
configuration fails; never disable TLS verification. A clean database lookup is not an
exhaustive vulnerability/reachability analysis or an independent assessment.

## Privacy and Play preparation

Packaged `app/src/main/assets/privacy.txt` describes local encrypted storage, system
authentication, selected document-provider transfers, separately held recovery keys,
clipboard/display limits, explicit external links, retained copies and removal.
The privacy contact, legal publisher and hosted policy URL remain unsupplied.

Before submission the publisher must provide/approve:

- Legal identity/contact, a publicly accessible privacy-policy URL and support URL.
- Accurate Data safety answers for the final binary/selected-provider behavior;
  no account, analytics or app networking currently exists. Do not submit guessed answers.
- App content/rating, target audience, countries, screenshots/listing and truthful
  recovery/passkey capability claims; modern P14 product wording is implemented,
  while historical study results are not claimed.
- Play account/app ID/version ownership, signing enrollment and appropriate testing
  track requirements. No console submission has been performed.

## Remaining verification and resume order

P25 now completes the selected signed-app delivery, API30/API35/Samsung default/authenticated
and physical recovery/process/Copy scopes. `COMPLETION_CHECKLIST.md` is the current queue.
Continue with the broader requirements below; investigate background and
process-death clipboard cleanup separately from the focused expiry evidence.

1. Run hardware strong biometrics/enrollment/credential invalidation on a capable
   device. Samsung synthetic key-loss passed; section 32's Samsung→vivo source-key
   ceremony and receiver restore also pass. Retain vivo's earlier input issue and
   ADR-007 comparison constraints.
2. Execute broader local/USB/cloud provider failure/delay, other sensitive ceremony/
   preview/restore-authorization/commit interruption states, natural LMK, power-loss/
   device-loss and Android-backup/OEM transfer checks. Separately record each scope.
3. Run TalkBack, actual landscape/tablet/large-text/IME navigation and final signed,
   minified build/device checks; emulator semantics alone are not these checks.
4. Commission independent assessment of the key hierarchy/custom `.pcbak` and
   durability protocols. [SECURITY_EVIDENCE.md](SECURITY_EVIDENCE.md) maps existing
   tests and pending work; no MASVS certification is claimed.
5. Finish publisher/license/vulnerability/Play review against the final hashed artifacts.
