# Passkey Compass — academic evaluation guide

- **Scope:** classroom demonstration, source review and local engineering evaluation.
- **Native application:** [`passkey-compass-android/`](../passkey-compass-android/).
- **Evaluation version:** 1.0.2 (version code 4).
- **Public distribution:** deferred; independent security review remains pending.

> [!NOTE]
> The signed evaluation build is **Passkey Compass 1.0.2, version code 4**. Use synthetic
> credentials and a disposable Android target throughout the demonstration.

The GitHub/source and APK upload procedure is in
[`EVALUATION_SUBMISSION.md`](EVALUATION_SUBMISSION.md). This classroom guide is the fastest demo
path; `COMPLETION_CHECKLIST.md` defines the remaining external publication and independent-review
gates.

No publisher signing credentials or Play Console access are required to install the supplied
evaluation APK or build a debug demonstration.

## Evaluation overview

**Problem addressed:** local device unlock and recovery after device loss are different security
problems. Users need a clear way to preserve an encrypted snapshot and its matching key without
assuming that a phone PIN, a tutorial or a developer support request can recover missing data.

**Project objective:** implement that distinction in a native Android application with encrypted
account storage, user-controlled recovery and explicit failure handling.

Suggested review areas are:

1. **Functionality:** account creation, editing, search, password generation and locking.
2. **Architecture:** separation of Compose presentation, domain policy, cryptography and storage.
3. **Recovery design:** separate file/key handling, authenticated preview and explicit replacement.
4. **Verification quality:** traceable tests, documented failures and clear device-scope limits.
5. **Usability:** concise recovery explanations, accessible controls and responsive layouts.

These are suggested review areas, not an institution-approved marking rubric or a claim of
research-study results.

## Reading order

- [Project overview](../README.md) — motivation, scope and repository layout.
- [Native source map](PROJECT_CONTEXT.md#6-native-source-map) — implementation entry points.
- [Architecture decisions](architecture/) — rationale and trade-offs.
- [Release handoff](RELEASE_HANDOFF.md) — signed artifact identity and recorded verification.
- [Completion checklist](COMPLETION_CHECKLIST.md) — remaining work and limitations.

## What the project demonstrates

- Native Kotlin + Jetpack Compose Android application.
- Offline-first local vault protected by Android device authentication and Keystore.
- Encrypted account storage, account CRUD/search and password generation.
- Encrypted portable backup with a separately held recovery key.
- Authenticated backup preview and staged restore flow.
- Explicit local-vault erase boundary that preserves external backup files.
- Sensitive clipboard ownership, expiry and replacement protection.
- Accessibility semantics, large-text responsive layouts and stated TalkBack acceptance scope.

## Requirements

- Android Studio or the included Gradle wrapper.
- JDK 17 for module compilation and Java 25 for the declared Gradle daemon criteria.
- Android SDK Platform 37.2 and Build-Tools 36.0.0.
- Android 11 (API 30) or newer emulator/device.
- Python 3.11+ for the release verifier.

The project-local SDK path is in the ignored `passkey-compass-android/local.properties`.
Do not commit that machine-specific file.

## Build the debug demo

From `passkey-compass-android/`:

```sh
./gradlew :app:assembleDebug --no-daemon
```

Debug APK:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Install on a disposable demo target:

```sh
./gradlew :app:installDebug --no-daemon
adb shell am start -n com.passkeycompass.debug/com.passkeycompass.MainActivity
```

Use synthetic accounts, passwords and recovery material for the presentation.

## Recommended demo flow

1. Welcome screen: explain local vault, no account and no automatic sync.
2. Choose phone screen lock and complete the Android authentication prompt.
3. Add a synthetic account and use **Generate secure password**.
4. Show search, password reveal and explicit copy behavior.
5. Lock and unlock the vault again.
6. Open Recovery and explain the distinction between encrypted backup and separate key.
7. Use the sample recovery walkthrough if a safe classroom-only restore explanation is needed.
8. Open Settings and show auto-lock, retained-storage review and the local-vault erase boundary.
9. Open Privacy and open-source notices.

Do not use real passwords, personal recovery keys or personal backup files in the demo.

## Install the signed evaluation APK

Once the evaluation release is published, download `PasskeyCompass-1.0.2.apk` from its GitHub
Release assets. Alternatively, use the supplied evaluation APK. Install it on a disposable
Android 11 (API 30) or newer target. For a USB-connected device:

```sh
adb install --user 0 PasskeyCompass-1.0.2.apk
adb shell am start -n com.passkeycompass/com.passkeycompass.MainActivity
```

The app uses Android's normal security prompt. Physical authentication is completed by the
person operating the device; do not share a PIN, pattern, password or biometric data.

## Build from source

Example local engineering verification:

```sh
./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest \
  :app:assembleDebugAndroidTest :app:assembleDebug :app:assembleRelease :app:bundleRelease :app:lintDebug \
  --max-workers=2 --no-daemon

python3 tools/verify_release.py \
  --build-tools "$ANDROID_HOME/build-tools/36.0.0" \
  --bundle app/build/outputs/bundle/release/app-release.aab

python3 -m unittest discover -s tools -p 'test_*.py'
```

Current recorded result for the signed evaluation build:

- App JVM suite: 68 tests, zero failures/errors/skips; unchanged module suites remain recorded
  in the progress log.
- Focused API35 device checks: 7/7 passed, including delayed backup cancellation and provider
  boundaries.
- Packaged verifier: 131 runtime components, manifest/backup/notice/alignment checks passed.
- Python tooling tests: 30/30 passed.
- Lint: 0 issues.
- Exact-version Android OSV lookup: no known advisories for 131 components.

The earlier P21 code 1/name 1.0.0 build is historical. The signed evaluation artifact is
version 1.0.2/code 4; its current hashes and verification report are included in
`releases/PasskeyCompass-1.0.2/` locally and should be attached as the GitHub Release asset.

## Recorded device evidence

- Current API37 and Samsung API33: 27 default cases on each passed together.
- Current API37: authenticated five-case graph, real SAF pair, actual recovery-screen
  Copy/key-loss cases and controlled foreground/background restart journeys pass.
- P19 Samsung: actual recovery-screen Copy journey passed with manual authentication,
  encrypted kit creation, external paste, locked return and saved-state checks.
- Samsung: public large-text portrait/landscape and constrained phone viewport checks passed.
- Samsung: manual TalkBack acceptance passed for Welcome, unlock choices/states and bottom tabs.
- Authenticated responsive/IME checks passed for tablet portrait/landscape and phone portrait.
- P25 closes the constrained generator/keyboard fixture on API37 at exact 640×288dp/2x;
  current physical authenticated/large-text and full TalkBack coverage remain pending.

Detailed evidence is maintained in:

- `docs/WORK_PROGRESS.md`
- `docs/PROJECT_CONTEXT.md`
- `docs/SECURITY_EVIDENCE.md`
- `docs/RELEASE_PREPARATION.md`
- `passkey-compass-android/app/build/reports/release-verification.json`

## Academic-scope limitations

- The submitted APK is owner-signed version 1.0.2 and is intended for academic evaluation.
- No Play upload, publisher identity, hosted privacy policy or Data Safety submission has occurred.
- Independent security review is not claimed.
- Broader cloud-provider, Android transfer, power-loss, device-loss, OEM and strong-biometric
  invalidation coverage remains outside the recorded college-project scope.
- The app should not be presented as a publicly distributed password manager until the remaining
  external release and security gates are completed.
