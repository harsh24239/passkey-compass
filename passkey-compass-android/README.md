# Passkey Compass Android application

This directory contains the production-target native Kotlin + Jetpack Compose application. It is
separate from the React/Figma prototype and static references at the repository root.

> [!NOTE]
> **Current evaluation build:** Passkey Compass **1.0.2** (version code **4**). The owner-signed
> build is prepared for academic evaluation on Android 11 (API 30) or newer. Public distribution
> and independent security review remain pending.

## Project boundary

This is the only directory used for production Android implementation. The root web project,
`passkey-compass-ui-reference/` and `passkey-compass-prototype-demo/` are retained for visual
comparison, copy review and safe demonstrations. They do not provide the native vault's security
boundary and must contain synthetic data only.

For the classroom demo, setup commands, demo flow and verification evidence, see
[`../docs/COLLEGE_PROJECT_HANDOFF.md`](../docs/COLLEGE_PROJECT_HANDOFF.md). Broader
production/release preparation is tracked in
[`../docs/COMPLETION_CHECKLIST.md`](../docs/COMPLETION_CHECKLIST.md); publication is deferred.

## Contents

- [Current scope](#current-verified-scope)
- [Required local tools](#required-local-tools)
- [Configure the SDK](#configure-the-sdk)
- [Build the native app](#build-the-native-app)
- [Run on an emulator or connected phone](#run-on-an-emulator-or-connected-phone)
- [First-run behavior](#first-run-behavior)
- [Recovery kit and backup verification](#recovery-kit-and-backup-verification)
- [Recovery readiness and retained storage](#recovery-readiness-and-retained-storage)
- [Sample-only practice recovery](#sample-only-practice-recovery)
- [Verification checkpoint](#verification-checkpoint-2026-10-06)
- [Preview the retained web prototype](#what-can-be-previewed-immediately-in-this-workspace)

## Current verified scope

**2026-10-12 — P27:** Owner-signed **1.0.2 (version code 4)** is installed in place on Samsung.
Backup creation has explicit cancellation with late-key suppression and partial-file guidance.
About shows the installed version; privacy and publishing/support copy are updated. App JVM
68/68, tooling 30/30, lint 0/0, seven focused API 35 cases and signed artifact/advisory checks
pass.
See the [handoff](../docs/RELEASE_HANDOFF.md) and [publishing package](../docs/PUBLISHING_PACKAGE.md).

**Earlier P26 — 1.0.1 baseline:**
Password Copy/recovery Clear feedback is truthful, failed writes preserve cleanup, and expired
ownership retries on focus. App JVM 66/66, Python 30/30, lint and signed artifact/advisory checks
pass. Eight distinct targeted UI/platform cases pass across Samsung/API 35; see section 58 and
[`RELEASE_HANDOFF.md`](../docs/RELEASE_HANDOFF.md) for current delivery and precise scope.

**Earlier P25 — 1.0.0 baseline:** Default 27-case and authenticated 5-case suites pass on
API 30/API 35/Samsung; owner-signed split updates preserve
vault data on API 30/API 35. Physical recovery/process/Copy/2x layout and owner-reported TalkBack
acceptance are recorded. Python 28/28, lint 0/0, signatures and artifact/advisory checks pass;
156 JVM evidence remains green. See [`RELEASE_HANDOFF.md`](../docs/RELEASE_HANDOFF.md) for the
APK/AAB, protected signing helper and precise remaining public-distribution gates.

Earlier P25 checks pass: 156 JVM tests, 18 Python tests, lint 0/0, 27 default cases on
each of API 37/Samsung API 33, five authenticated API 37 graph cases, and selected real SAF/
Copy/process-restart cases. Exact 640×288dp/2x generator and keyboard actions now pass.
The detailed checklist distinguishes these scopes from remaining release gates.

The native implementation includes:

- Compose UI and navigation are present.
- Android Keystore and `BiometricPrompt` protect a fresh random local vault key in an encrypted envelope.
- The envelope is the key-at-rest boundary; the encrypted private-file repository is the local vault persistence slice. Account CRUD/search and CSPRNG password generation use the session-scoped repository. Writes require atomic replacement and directory sync before success.
- A lifecycle-scoped authentication ViewModel owns and revokes the session on Activity stop, cancels pending prompts, closes stale successful sessions, ignores late callbacks, and removes authenticated navigation from the UI tree. `FLAG_SECURE` and configurable foreground inactivity auto-lock are enabled.
- Password copying uses Android sensitive-clipboard metadata on supported versions and ownership-aware best-effort clearing.
- Versioned encrypted `.pcbak` creation, SAF ciphertext readback, one-time recovery-key display/confirmation, backup preview and explicitly authorized staged restore are implemented. A fresh device key protects each restored generation; existing files/keys are retained until explicit eligible cleanup.
- Recovery shows persisted checked-kit coverage. Every new kit rotates the recovery key and public epoch. Settings can review/remove recognized inactive copies and obsolete keys after a current kit check and explicit confirmation.
- Recovery also offers an optional sample-only practice walkthrough using a fresh in-memory encrypted kit. It cannot import a real document, activate a vault or update the user's actual readiness.
- Preferred unlock prompt is remembered per vault generation after authorized setup/change; one-off alternate unlock does not replace it. Both strong biometrics and device credentials remain allowed by the key policy; preference is not biometric-only enforcement.
- The secure password-generator domain slice, editor integration, and focused Gradle tests pass under JDK 17.
- App unit tests cover authentication/preference, picker handoff, recovery/readiness/maintenance/restore, uncertain writes, practice isolation/cancellation and palette contrast. Twenty default Android cases reran on API35; prior manager/native credential regressions pass on API35/constrained API37. Three vault UI/lifecycle cases pass on physical API36 and all four on Samsung API33 across runs. Real foreground timeout passes on API35/Samsung; vivo input remains device-specific. Samsung real SAF recovery/cancellation, artificial foreground/background abrupt death with same OS-saved task/Bundle restoration, fresh authenticated cold reopening and Android backup exclusion now pass in the separate testOnly/package-policy scopes. Samsung→vivo isolated two-device recovery also passes through source ceremony, encrypted-backup-only transfer, separate key entry, wrong-key rejection, authenticated preview, fresh target restore/key and authenticated reopen. Natural LMK/power-loss, full Android transfer runtime behavior, strong-biometric invalidation and wider OEM/provider states remain.
- Fuller neutral passkey education opens official guides only explicitly. Scrollable/IME-aware max-840dp layouts support orientation, large text and accessible radio/checkbox/heading semantics; manual TalkBack/full sensitive layouts remain pending.
- Public offline privacy/notices, generated release-runtime license inventory, optional external signing/version configuration, resource-shrunk unsigned APK/AAB and reproducible packaged-artifact checks are implemented. Independent assessment and publisher/Play inputs remain required.
- A bounded, tested AES-GCM payload wrapper and strict vault-key envelope codec exist in `core`. Neither is the portable backup format. The key envelope is used only inside the authentication-bound local key flow.

Do not enter real passwords or recovery keys into the current web prototype or any test fixture.

Current implementation/security details and the next implementation slice are maintained
in [`../docs/PROJECT_CONTEXT.md`](../docs/PROJECT_CONTEXT.md), section 59. Phase status
and exact check results are in [`../docs/WORK_PROGRESS.md`](../docs/WORK_PROGRESS.md). The
generation protocol is recorded in
[`../docs/architecture/ADR-002-staged-restore.md`](../docs/architecture/ADR-002-staged-restore.md).

## Required local tools

Install/configure:

- Android Studio with a compatible Android SDK
- Android SDK Platform 37.2 (the current dependencies require compile SDK 37)
- Android SDK Build-Tools 36.0.0
- Android SDK Platform-Tools (`adb`)
- An Android 11 (API 30) or newer emulator/device
- JDK 17
- Java 25 for the Gradle daemon criteria in `gradle/gradle-daemon-jvm.properties`

The project includes its Gradle wrapper and uses Gradle 9.8.1 with a pinned distribution
checksum, AGP 9.4.1 and Kotlin 2.4.21. Compile/target SDK are 37; minimum SDK is 30:

```sh
./gradlew --version
```

The required local JDK 17 and Android SDK are now installed on the current machine. The
project-local `local.properties` points at the SDK and is ignored; do not commit it.

## Configure the SDK

On macOS, the default SDK path is commonly:

```text
$HOME/Library/Android/sdk
```

Set the environment for the current shell, using the actual installed paths:

```sh
export ANDROID_HOME="$HOME/Library/Android/sdk"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export JAVA_HOME="/path/to/jdk-17"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
```

Then create the project-local SDK pointer. Do not commit a machine-specific `local.properties` file:

```sh
cd passkey-compass-android
printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties
```

## Build the native app

From `passkey-compass-android/`:

```sh
./gradlew :app:assembleDebug
```

The debug APK should be produced under:

```text
app/build/outputs/apk/debug/app-debug.apk
```

The release build should only be treated as a verification step after the Android SDK is configured:

```sh
./gradlew :app:assembleRelease
```

For a minified/resource-shrunk unsigned app bundle and packaged evidence:

```sh
./gradlew :app:bundleRelease
python3 tools/verify_release.py --build-tools "$ANDROID_HOME/build-tools/36.0.0" \
  --bundle app/build/outputs/bundle/release/app-release.aab
```

Python 3.11+ is required for this verifier. Reports are in
`app/build/reports/release-verification.json`; runtime dependency/notices assets
are generated by `:app:exportReleaseInventory`. This is local artifact verification,
not runtime authentication, independent review or Play approval. Optional publisher
signing and version inputs are documented in
[`RELEASE_PREPARATION.md`](../docs/RELEASE_PREPARATION.md). No production key is included.

## Run on an emulator or connected phone

**P19 physical checkpoint, 2026-10-11:** Samsung API33 passed all 25 default cases
together and one additional actual recovery-screen Copy journey with manual
authentication. The latter verifies real kit generation, UI copy, separate-UID paste,
session revocation/locked return and saved-state exclusion. A validated
`-PcompassDebugSuffix=.releaseqa` selects an isolated app/test package pair; `.preview`
is also supported, and the default remains `.debug`. Release IDs are unaffected.

**P20 accessibility checkpoint:** Samsung public/double-text portrait/landscape and
manual TalkBack checks pass for Welcome, unlock choices and bottom navigation.
Authenticated tablet portrait/landscape and phone portrait IME/layout checks pass;
one constrained phone-landscape generator fixture remains a narrow test-harness limitation.
Final QA cleanup completed after USB reauthorization; existing debug/preview installs
remain separate.

**P18 checkpoint, 2026-10-11:** 156 fresh JVM tests and 25 executed API35 default
instrumentation cases pass. Real separate-UID recovery-key paste and focused timer
expiry/replacement checks are included. The default per-test timeout is 420000ms;
allow approximately eight minutes for a full connected run on an isolated securely
locked test target. P19 adds the selected physical Samsung evidence. See
[`../docs/RELEASE_PREPARATION.md`](../docs/RELEASE_PREPARATION.md#current-device-and-clipboard-verification)
for exact focused/default commands and remaining release gates.

Start an emulator from Android Studio's Device Manager, or connect a device with USB debugging enabled. Confirm that Android sees it:

```sh
adb devices
```

Install the debug build:

```sh
./gradlew :app:installDebug
```

Launch it:

```sh
adb shell am start -n com.passkeycompass.debug/com.passkeycompass.MainActivity
```

Alternatively, open `passkey-compass-android/` in Android Studio, select the `app` configuration, choose the emulator/device, and press **Run**.

## First-run behavior

The current native flow is:

1. Welcome screen
2. Choose biometric or phone screen lock
3. Android authentication prompt
4. Empty vault with encrypted account CRUD and password generation

For emulator testing, configure a PIN/pattern/password in the emulator before choosing phone screen lock. Strong biometric behavior depends on emulator/device support and enrollment.

Account add/edit/detail/delete and generation use session-scoped ViewModels.
Password reveal is explicit; copy uses sensitive clipboard metadata where
supported and ownership-aware best-effort clearing. Protected ViewModel stores
are cleared on lock and sensitive Compose text fields have saved-state
registration disabled, including inside navigation entries. Activity-stop and
practice recreation tests passed. Actual vault editor saved-Bundle canary exclusion,
background/recreation and navigation cleanup pass on physical API36/API33. Section 27 adds
recovery key display/entry audits and actual foreground/background abrupt process death
with same OS-saved task/Bundle restoration on Samsung. Other interruption states,
natural LMK and exhaustive memory/leak assessment remain separate requirements.

## Recovery kit and backup verification

### Make a kit

1. Unlock the vault and open **Recovery → Make your recovery kit**.
2. Choose a `.pcbak` destination in Android's document picker. The app locks
   immediately when leaving its Activity; no recovery key is generated yet.
3. Unlock again after returning. The app encrypts the current snapshot, writes
   the selected file and reads it back to verify the ciphertext.
4. Store the displayed key separately. It has **11 groups of 5 characters** and
   is displayed only once in that ceremony.
5. Enter your recorded copy to authenticate/validate the backup and finish.

Cancelling the picker or leaving the app during generation/key display/
confirmation aborts the ceremony, as does a failed write/readback. The normal
destination-picker handoff survives with URI state only. A selected file may
remain incomplete; start a fresh kit if the key was not recorded. Readback does
not prove a cloud upload completed.

### Verify and restore a saved backup

Use **Verify an existing backup** from Welcome, **Verify a backup** from Recovery,
or the same action in the recovery-required screen. Local vault unlock is not
required for preview: the selected encrypted backup and separately stored key
authorize read-only verification. Import from Recovery locks the local vault first.

The app caps actual provider bytes, checks v1 framing, then authenticates the
complete backup and validates every record before showing a count and at most
20 account titles. It never previews passwords, usernames or notes. Wrong-key,
damaged-file, unsupported-format and provider errors have explicit UI states.
Backgrounding clears key entry and preview; only encrypted selected bytes remain
for another attempt. Closing clears them too. Verification alone does not
initialize, restore or replace a vault.

After preview, choose **Restore accounts on this phone**:

1. Choose phone screen lock or strong biometric for fresh device authentication.
2. Explicitly acknowledge replacement if any local vault/configuration exists.
   The backup's complete snapshot replaces the selected accounts; it is not merged.
3. Re-enter the recovery key. The app authenticates/validates the backup again.
4. Complete **Authorize vault restore**. A unique Keystore alias wraps a fresh
   random local vault key. The app writes and validates new encrypted files in an
   unreferenced generation, syncs them, then atomically changes the selector.
5. Use **Go to unlock** and authenticate again to open the restored vault.

Before publication, failure/cancellation preserves the old selection. A commit
already in progress may finish during cancellation/backgrounding. An uncertain
rename/fsync outcome is reported separately; restart/check unlock before retrying.
Old vault files and aliases are retained until eligible explicit Settings cleanup.
There is no automatic rollback or cleanup.
Abandoned stages are ignored at startup; invalid selectors fail closed.

Legacy root vaults remain compatible without automatic migration. After restore,
the selector `active-vault-generation.v1` points into `vault-generations/<id>/`.
The chosen method is durably staged with the new generation before activation.
The Keystore policy accepts both strong biometrics and device credentials. Settings
requires fresh authentication to remember another preferred prompt; alternate unlock
is one-off. This is prompt metadata, not biometric-only enforcement or a key migration.
See [`ADR-006`](../docs/architecture/ADR-006-durable-unlock-preference.md).

The KDF wrapper uses Google Tink 1.23.0 HKDF-SHA-256; AES-GCM uses JCE. RFC 5869
vectors and an independently generated fixed v1 fixture guard the unchanged
format. The custom container and staged activation protocol still need
independent security review.

## Recovery readiness and retained storage

Recovery distinguishes **not checked**, **current**, **stale**, and **unavailable**
coverage using AEAD-protected per-vault metadata. A kit is recorded only after
destination write/readback and full authentication with the user's separately
recorded key. Account changes make coverage stale; restoring starts without a
locally checked kit. Current coverage does not prove external-file availability
or completed cloud upload. No recovery key or provider URI is retained in metadata.

An updated kit is a new complete file/key pair with a fresh epoch. Keep each file
paired with its own separately stored key. Old pairs remain valid for their own
snapshots; same-key incremental backup updates are not implemented.

From **Settings → Review retained storage**, review the eligible inventory and
explicitly confirm removal. Cleanup requires a current checked kit, authenticated
snapshot/envelope and unchanged selection/revision/inventory. Active files/key,
unknown items, symlinks and unrelated aliases are preserved. Obsolete keys are
deleted before their files; directory sync persists removals. Partial failures
allow fresh review/retry. A started removal group may finish while leaving the app.
This does not erase external backups or guarantee physical flash erasure.

Vault saves/deletes now fsync the encrypted temporary file, atomically replace the
snapshot and fsync its directory. An uncertain move/fsync keeps the authenticated
candidate and asks you to lock/unlock/check before retrying. Cancellation checks
also prevent a cancelled kit ceremony from starting metadata publication; an
already-started publication may finish. These refinements preserve all v1 file
formats and require no credential-data migration.

## Sample-only practice recovery

From an unlocked vault, open **Recovery → Try sample recovery**:

1. Read why phone unlock and recovery on another phone are different.
2. Prepare the supplied `Practice-backup.pcbak` in memory, containing two fake accounts.
3. Note the sample recovery key shown for this step, then choose the supplied sample.
4. Enter the noted sample key. Full v1 authentication/validation precedes title preview.
5. Review **Sample mail** and **Sample shopping**, then finish the walkthrough.

No file is saved or selected from your storage. The source/ViewModel have no local
vault, SAF, real-readiness or activation dependency, and completion explicitly does
not test your actual kit. Enter only the supplied sample key. The key uses the
native 11-group encoding and cannot be shown again after selection; start a new
sample if it was not noted. There is no clipboard-copy action.

Leaving/locking/backgrounding clears the sample/input/preview; recreation starts
at the tutorial intro. Mutable working buffers are cleared best-effort and secret
saved-state registration is disabled. Three actual Compose cases passed, including
input cleanup on composition recreation. OS process death/full navigation bundles
remain separate checks.

## Verification checkpoint (2026-10-06)

Latest sections 36–39 cover current Samsung SAF interruption/recovery, artificial
process/lifecycle re-verification and Android backup eligibility after the provider/
security boundaries and local release baseline. Samsung real Android SAF recovery/
cancellation is **OK (2 tests) in 59.548s**; foreground and background abrupt
process-death controller checks passed, including same OS-saved task/Bundle restoration
for background. Fresh authenticated cold-reopen checks passed, and `bmgr backupnow`
returned `Backup is not allowed` for the installed debug package. Killed preparation
probes are not passing JUnit cases.
The interrupted no-restart coroutine handler fix is verified in the dedicated testOnly
variant; production authentication/storage behavior and v1 formats are unchanged.

Final normal command passed in **3m 19s**: 154 JVM baseline (app 53 reran, other suites
up-to-date), 20 reexecuted default API35 cases with zero failures/errors/skips,
debug/test/verification APKs, rebuilt unsigned minified/resource-shrunk APK/AAB,
debug lint **0 errors/7 warnings**, and packaged verifier (131 runtime components).
Normal debug/release manifest/dependency checks exclude the verification components
and coroutine-test handler. Exact commands, artifact hashes and scopes: section 32
and WORK_PROGRESS.md. Adaptive launcher artwork is included; original bitmap retained.

Earlier section-26 scope: **all four isolated vault cases passed on physical Samsung
API33 across runs**, including real one-minute foreground idle with zero extra input.
Initial full run: three passes/one search-visibility failure; corrected focused CRUD
retry passed in 65.66s. Exact repository results/matching-count headers and explicit
virtualized-item scrolling resolved test readiness. Test APK/lint passed in 52s
(0 errors/16 warnings); production/JVM/release source unchanged.

Earlier section-25 scope: **three physical API36 vault UI/lifecycle cases**, **one
controlled API35 real one-minute foreground-timeout case**, and **20 reexecuted
default API35 Android tests**. Native rebuild passed in 6m 54s; 154 JVM baseline
cases, debug/minified APK/AAB, cleaned test APK/lint and packaged artifact checks
passed (0 lint errors/16 warnings, 131 runtime components). That vivo device's idle
interval remains contaminated by unexpected built-in touchscreen callbacks.
Earlier credential comparison evidence below belongs to section 24 and was not
rerun in this slice. Sections 25/26 and WORK_PROGRESS record exact baseline/new physical scopes.

Earlier section-24 combined checkpoint, from this directory using JDK 17:

```sh
./gradlew :domain:test :core:test :data:testDebugUnitTest \
  :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin \
  :app:assembleDebugAndroidTest :app:assembleDebug \
  :app:assembleRelease :app:bundleRelease :app:lintDebug :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.timeout_msec=120000 \
  --max-workers=2 --no-daemon
```

Passed: **154 JVM tests** (domain 9/core 18/data 74/app 53), instrumentation/UI-test
compilation and packaging, debug/test/minified-resource-shrunk unsigned release APKs,
unsigned AAB and debug lint (**0 errors, 16 warnings**). Combined build completed
in **7m 28s** with **20 executed default Android tests, zero failures/errors/skips**
on API35. Four interactive credential cases also passed directly on API35 (60.158s),
making 24 distinct Android cases in this verified scope. The same four passed on
API37 (59.961s) with optional Google background services disabled only in that AVD.
Changed app suites reran; unchanged domain/core/data suites were up-to-date.
Packaged release verifier also passed (131 resolved runtime components with license
metadata, policies/notices and 16 KB native alignment). Partial-signing/required-signature
negative checks correctly rejected incomplete/unsigned inputs. Failure-injection
tests cover restore, local-write and cleanup checkpoints, uncertain publication,
revocation and metadata fsync retry. VM tests cover replacement/key re-entry,
cancelled confirmation, readiness, maintenance, truthful save/delete failures,
stale callbacks and Activity rebinding.

The 13 new practice tests cover real sample authentication, key/tamper/framing
failures, state/buffer ownership cleanup and unchanged synthetic vault/readiness
files. Three practice and four short-screen/large-text guidance Compose tests
executed successfully. Public notices opened in portrait at default text and landscape
at system font scale 2.0; manual TalkBack/full authenticated layout/IME remain. The
merged release manifest contains no Compose test host or INTERNET permission.

Artifacts:

- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release-unsigned.apk`
- `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`
- `app/build/outputs/bundle/release/app-release.aab` (unsigned)
- `app/build/reports/release-verification.json`

The isolated API35 ARM64 emulator executed storage, synthetic-provider Android
ContentResolver, secure Activity stop/cancellation, clipboard, preference and
Keystore-policy cases. Actual non-exportable keys reject unauthenticated crypto.
Hardware biometrics/invalidation, broader local/USB/cloud provider behavior,
other sensitive interruption states, natural LMK/power-loss/cross-device/Android
transfer work remain pending; section 27's selected physical scope is explicit.

**P11 ordering defect corrected:** early `updateAAD` sent input to an unauthenticated
Keystore operation, caching a denial thrown by later `doFinal`. The old native fixture
duplicated that ordering. Setup/unlock/change/restore now supply the unchanged AAD to
the returned CryptoObject only after prompt success. No key-policy/format change or
migration is required. Actual setup/account persistence/unlock and restore/content/
unlock/change/missing-key fixtures pass on API35/constrained API37, as do native
roundtrip/wrong-AAD/fresh-unauthenticated controls. See ADR-007 and section 24 of
`../docs/PROJECT_CONTEXT.md`; prior failures remain in `../docs/WORK_PROGRESS.md`.

On a securely locked test device, run the default selected suite:

```sh
./gradlew :app:connectedDebugAndroidTest --no-daemon
```

The four annotated interactive fixtures run separately on a securely locked synthetic
test device. Automatic PIN input is restricted to disposable emulator hardware. After
`:app:installDebug :app:installDebugAndroidTest`, select, for example:

```sh
adb -s <test-emulator> shell am instrument -w -r \
  -e class 'com.passkeycompass.security.DeviceUnlockInstrumentedTest#realCredentialPromptRestoresUnlocksAndRemembersWithoutReplacingItsKey' \
  -e syntheticCredentialPin <synthetic-test-pin> -e timeout_msec 120000 \
  com.passkeycompass.debug.test/androidx.test.runner.AndroidJUnitRunner
```

The four case names are `realCredentialPromptRestoresUnlocksAndRemembersWithoutReplacingItsKey`,
`realCredentialPromptSetsUpAndReopensAnEncryptedVault`, `frameworkCredentialCryptoBindingComparison`
and `frameworkPreAuthenticationAadPoisonsThePendingOperation`. The last is an intentional
old-order negative control for API31+; the first three require successful current-order
authentication. Setup refuses an existing legacy alias; other fixtures use unique keys
and private directories. None changes the system credential itself.

For manual approval on an emulator or future physical test phone, omit all credential
arguments and use `-e manualAuthentication true -e timeout_msec 600000`. Enter the
credential only into Android's own prompt (three approvals for native comparison).
The manual manager/native fixture path has executed on Samsung and the separate vault UI
runner has executed all four on Samsung and three on vivo. API37's constrained passing image is not
stock/OEM evidence; its earlier system/startup timeouts are retained in the log.

The isolated full vault UI class uses test-only storage/settings/owned-key cleanup.
Install debug/test APKs, then manually approve only Android's system prompts:

```sh
adb -s <test-device> shell am instrument -w -r \
  -e class com.passkeycompass.ui.vault.VaultUiJourneyTest \
  -e manualAuthentication true -e timeout_msec 600000 \
  com.passkeycompass.debug.test/com.passkeycompass.ui.vault.VaultUiJourneyRunner
```

All four UI cases are separately annotated interactive fixtures. The test window
stays awake; leave the phone untouched during the one-minute case. Extra interaction
callbacks invalidate its idle interval rather than being ignored or skipped.

### Isolated physical recovery/process-death verification

From this Android directory, using JDK 17:

```sh
./gradlew :app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest \
  -PcompassTestBuildType=deviceVerification --max-workers=2 --no-daemon
python3 tools/verify_device_journeys.py --serial <test-device> \
  --manual-authentication --only all
```

This installs the separate **Compass verification** testOnly application/UID and
its test APK. Approve Android system prompts manually. `--only saf` / `--only process`
select narrower scopes. The host observes old-PID disappearance/new locked process;
background uses no-restart attachment to preserve the actual saved task/Bundle.
SIGKILL preparations intentionally crash; successful cold verification is reported
separately. The DUMP probe and MANAGE_DOCUMENTS synthetic provider exist only in this
variant; neither is packaged in normal debug/release. No natural-LMK/cloud-provider
matrix claim follows from this test. Keep existing vaults in the normal app.

Next P11 scope: execute enrolled strong biometric/credential fallback and invalidation,
then natural LMK/power-loss, full Android transfer runtime behavior and broader API/OEM
provider/interruption checks. Samsung synthetic key-loss, Samsung→vivo recovery and
Android backup eligibility are complete isolated evidence; they are not a cloud/provider
or full transfer matrix.

### Cross-device recovery verification

Build the isolated verification variant, then use the controller with two physical
devices. The source creates only synthetic accounts; the host receives encrypted
backup bytes and bounded public receipt metadata, never a recovery key or phone
credential:

```sh
./gradlew :app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest \
  -PcompassTestBuildType=deviceVerification --max-workers=2 --no-daemon
python3 tools/verify_cross_device_recovery.py \
  --source <source-serial> --target <receiver-serial> --phase prepare-source
```

Run the controller in short phases so the source Activity is never held by a hidden
long-running host wait:

```sh
python3 tools/verify_cross_device_recovery.py --source <source-serial> --target <receiver-serial> --phase source-screen
python3 tools/verify_cross_device_recovery.py --source <source-serial> --target <receiver-serial> --phase transfer-target
python3 tools/verify_cross_device_recovery.py --source <source-serial> --target <receiver-serial> --phase target-screen
python3 tools/verify_cross_device_recovery.py --source <source-serial> --target <receiver-serial> --phase finish-target
```

After `source-screen` reports readiness, record the displayed fake key separately,
confirm the kit in the source app, then enter that key only into the receiver app
when `target-screen` reports readiness. Approve Android system authentication only
on the devices. The controller observes protected scalar stages rather than UI
hierarchy/key content. It clears only `com.passkeycompass.verification`; it does not
clear the normal app.
The controller clears only `com.passkeycompass.verification`; it does not clear the
normal app. `--only hardware` on `tools/verify_device_journeys.py` is available for
manual strong-biometric/fallback checks; it requires an enrolled strong biometric.
P12/P13/P14 and P15 local preparation remain verified for stated scope. Manual
accessibility, independent review and publisher/signed-release work remain. The
historical P14 study is not reproduced; modern app-specific wording is the adopted
product scope. See [`SECURITY_EVIDENCE.md`](../docs/SECURITY_EVIDENCE.md).

## What can be previewed immediately in this workspace

The repository root's Vite server is a **web prototype**, not the native Android app:

```text
http://localhost:8443/
```

It can be opened through the preview panel or a browser while the existing Vite server is running. That prototype has simulated/in-memory security behavior and must never receive real credentials.

The static UI reference can also be inspected from:

```text
passkey-compass-ui-reference/index.html
```

The native Android UI requires the Android SDK and an emulator/device; it cannot currently be rendered by the Vite preview panel.
