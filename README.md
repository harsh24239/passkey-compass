# Passkey Compass

**An offline-first Android password manager with user-controlled recovery.**

[Evaluation guide](docs/COLLEGE_PROJECT_HANDOFF.md) ·
[Android setup](passkey-compass-android/README.md) ·
[Architecture](docs/PROJECT_CONTEXT.md#6-native-source-map) ·
[Verification evidence](docs/SECURITY_EVIDENCE.md)

Passkey Compass is a privacy-focused, offline-first Android password manager project.
It keeps the active vault on the device, protects access with Android authentication, and
supports encrypted portable recovery without a company account or server-held vault.

> [!NOTE]
> **Current evaluation build:** Passkey Compass **1.0.2** (version code **4**). The
> owner-signed APK is prepared for academic evaluation and Android 11/API 30 or newer.
> Public distribution and independent security review remain pending. See the
> [release handoff](docs/RELEASE_HANDOFF.md) for the verified scope and artifact details.

## Start here

- **Evaluate the project:** start with the [academic overview and demonstration](docs/COLLEGE_PROJECT_HANDOFF.md).
- **Build and run the Android app:** follow the [Android project README](passkey-compass-android/README.md).
- **Prepare a classroom demonstration:** follow the [college project handoff](docs/COLLEGE_PROJECT_HANDOFF.md).
- **Review the current checkpoint:** read [project context](docs/PROJECT_CONTEXT.md) and
  [work progress](docs/WORK_PROGRESS.md).
- **Understand release scope:** read the [release handoff](docs/RELEASE_HANDOFF.md) and
  [completion checklist](docs/COMPLETION_CHECKLIST.md).

## Project objective

The project explores how a native Android application can separate everyday device authentication
from portable vault recovery without relying on a developer-operated account or synchronization
service. Its engineering focus is authenticated local storage, explicit backup/key handling,
failure-aware restore and clear explanations of what recovery can—and cannot—provide.

The submission includes the native application, retained design prototypes, architecture
decisions and a dated verification record. It is an academic engineering project, not a claim of
independently certified security or universal device compatibility.

## At a glance

- Native Kotlin and Jetpack Compose Android application.
- Local encrypted vault for account creation, editing, search, deletion and password generation.
- Android Keystore and system authentication for device-bound unlock.
- Encrypted `.pcbak` recovery files with a separately stored recovery key.
- Authenticated backup preview and staged restore onto a new device.
- Configurable foreground auto-lock, secure-window behavior and ownership-aware clipboard handling.
- Offline privacy and open-source notices with no app-owned account, advertising, analytics or
  automatic cloud synchronization.
- Passkey education and links to official guidance; the app does not create, store or manage
  passkeys.

## Security boundary

Passkey Compass separates local unlock from cross-device recovery:

```text
Android screen lock or supported strong biometric
                 │
                 ▼
       Authentication-bound device key
                 │
                 ▼
           Encrypted local vault

Encrypted .pcbak file + separately stored recovery key
                 │
                 ▼
       Authenticated restore on a new device
```

The project does not provide a reset email, developer-held recovery service, server-side vault
or automatic synchronization. The encrypted backup and its matching recovery key are both
required for recovery. A phone PIN is not a recovery key, and the app does not retain the
plaintext recovery key in the backup.

Security-sensitive implementation and verification details are documented in
[`docs/PROJECT_CONTEXT.md`](docs/PROJECT_CONTEXT.md),
[`docs/SECURITY_EVIDENCE.md`](docs/SECURITY_EVIDENCE.md) and the architecture decisions under
[`docs/architecture/`](docs/architecture/).

## Repository structure

```text
passkey-compass/
├── passkey-compass-android/         # Native Kotlin/Compose Android application
├── docs/                            # Architecture, verification and handoff documentation
├── src/                             # Retained React/Vite interaction prototype
├── passkey-compass-ui-reference/    # Static visual and copy reference
├── passkey-compass-figma-original/  # Archived original Figma export
├── passkey-compass-prototype-demo/  # Isolated browser demonstration
├── tools/                           # UI extraction and rendering utilities
└── releases/                        # Local artifacts; excluded from source history
```

### Production application

All production Android work belongs in [`passkey-compass-android/`](passkey-compass-android/).
Its modules are organized as follows:

- `app/` — Activity, authentication, navigation, Compose UI and Android resources.
- `core/` — shared cryptography, session and security primitives.
- `domain/` — vault models, validation and password-generator policy.
- `data/` — encrypted persistence, backup/restore, metadata and retained-storage cleanup.

See the [Android project README](passkey-compass-android/README.md) for complete SDK
configuration, device verification journeys and recovery-flow details.

### Design and prototype material

The root web app and the three reference folders are retained for design history, visual
comparison and safe demonstrations. They are not the Android security architecture and do not
provide production vault storage. Use only synthetic credentials in their fixtures.

## Build the Android application

### Requirements

- Android Studio or the included Gradle wrapper.
- Android SDK Platform 37.2 and Build-Tools 36.0.0.
- Android 11 (API 30) or newer emulator or device.
- JDK 17 for project compilation.
- Java 25 for the current Gradle daemon criteria.
- Python 3.11+ for release-verification tooling.

The project-local `passkey-compass-android/local.properties` file points to the Android SDK and
is intentionally ignored. Create or update it for the current machine; do not commit it.

From the Android project directory:

```sh
cd passkey-compass-android
./gradlew :app:assembleDebug --no-daemon
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

To install and launch it on a connected disposable device or emulator:

```sh
./gradlew :app:installDebug --no-daemon
adb shell am start -n com.passkeycompass.debug/com.passkeycompass.MainActivity
```

Configure a device PIN, pattern or password before testing phone screen-lock authentication.
Use synthetic accounts, passwords and recovery material throughout development and evaluation.

## Run the verification checks

The focused local verification command is:

```sh
cd passkey-compass-android
./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest \
  :app:assembleDebugAndroidTest :app:assembleDebug :app:assembleRelease \
  :app:bundleRelease :app:lintDebug --max-workers=2 --no-daemon
```

Run the packaged release verifier after producing the bundle:

```sh
python3 tools/verify_release.py \
  --build-tools "$ANDROID_HOME/build-tools/36.0.0" \
  --bundle app/build/outputs/bundle/release/app-release.aab
python3 -m unittest discover -s tools -p 'test_*.py'
```

The latest recorded evaluation scope includes 68 app JVM tests, 30 Python tooling tests,
seven focused API 35 cases, zero lint issues, signed artifact checks and an exact-version scan
covering 131 runtime components. These results are scoped evidence, not a claim that every
Android device, provider or interruption state has been tested. Exact commands, device scopes,
artifacts and unsuccessful attempts are retained in
[`docs/WORK_PROGRESS.md`](docs/WORK_PROGRESS.md).

## Install the signed evaluation build

The installable delivery package is retained locally at:

```text
releases/PasskeyCompass-1.0.2/
├── PasskeyCompass-1.0.2.apk
├── PasskeyCompass-1.0.2.aab
├── MANIFEST.json
└── release-verification.json
```

The APK is the appropriate artifact for classroom evaluation. Upload it as a GitHub Release
asset rather than committing it to the source repository. Follow
[`docs/EVALUATION_SUBMISSION.md`](docs/EVALUATION_SUBMISSION.md) for the one-source-of-truth
repository layout, release upload procedure and professor quick start.

## Preview the retained web prototype

The root React/Vite project is an interactive design preview. With the web dependencies
installed, run it from the workspace root:

```sh
pnpm install --frozen-lockfile
pnpm dev
```

Open the URL printed by Vite, normally `http://localhost:8443/`. The preview uses simulated or
in-memory behavior and must never receive real passwords, recovery keys or backup files.

The extracted static UI reference can be opened directly at
[`passkey-compass-ui-reference/index.html`](passkey-compass-ui-reference/index.html). The
isolated runnable demo has its own setup and safety notes in
[`passkey-compass-prototype-demo/README.md`](passkey-compass-prototype-demo/README.md).

## Documentation guide

- [College project handoff](docs/COLLEGE_PROJECT_HANDOFF.md) — fastest build and classroom demo path.
- [Evaluation submission](docs/EVALUATION_SUBMISSION.md) — GitHub structure, APK delivery and upload guidance.
- [Release handoff](docs/RELEASE_HANDOFF.md) — signed 1.0.2 artifacts, verification scope and release gates.
- [Publishing package](docs/PUBLISHING_PACKAGE.md) — prepared listing copy, support answers and publisher inputs.
- [Project context](docs/PROJECT_CONTEXT.md) — architecture map, security boundaries and continuation notes.
- [Work progress](docs/WORK_PROGRESS.md) — phase history, exact checks, blockers and next actions.
- [Completion checklist](docs/COMPLETION_CHECKLIST.md) — verified scope and remaining external gates.
- [Security evidence](docs/SECURITY_EVIDENCE.md) — security-focused evidence and limitations.
- [Architecture decisions](docs/architecture/) — accepted decisions and their trade-offs.
- [Documentation guide](docs/DOCUMENTATION_GUIDE.md) — Markdown tools, preview and review conventions.

The [original design audit](docs/FIGMA_AUDIT_AND_ANDROID_PLAN.md) and
[UI extraction record](docs/UI_EXTRACTION_COMPLETION.md) are historical documents, not current
implementation specifications. Dated development entries preserve earlier failures and results.

## Current release status

The signed 1.0.2 update is installed and verified on the selected Samsung test device. The
current build includes cancellable backup creation with late-key suppression, installed-version
display and updated privacy/publishing copy. The project has not been submitted to Google Play,
and no independent security audit is claimed.

Remaining release work includes capable-device biometric invalidation testing, broader OEM and
document-provider coverage, natural low-memory and power-loss scenarios, real transfer/backup
validation, full real-backup accessibility coverage, independent security review and publisher
inputs such as hosted privacy/support pages. See the
[completion checklist](docs/COMPLETION_CHECKLIST.md) before making release claims.

## Safe handling rules

- Use synthetic data in prototypes, fixtures, automated tests and classroom demonstrations.
- Never commit real passwords, recovery keys, backup files, signing keys or local SDK settings.
- Keep each encrypted recovery file paired with its own separately stored recovery key.
- Do not treat the web preview or static reference as a secure password manager.
- Review the release and security documentation before changing cryptography, authentication,
  backup, restore or sensitive-storage behavior.

## Licensing and attribution

Third-party notices are packaged with the Android app and described in the
[release preparation guide](docs/RELEASE_PREPARATION.md#dependencies-and-notices).
An application-source license has not yet been selected. Repository availability does not
itself grant an open-source license; resolve license and asset-provenance requirements before
redistribution.
