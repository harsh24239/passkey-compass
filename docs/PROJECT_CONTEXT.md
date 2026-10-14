# Passkey Compass — Project Context

> **Read this file first when continuing development.** It is a compact, maintained map of the repository so a future developer or coding model does not need to rediscover the entire workspace before making a focused change.
>
> This document describes the current repository as inspected. It is not a replacement for reading the source files affected by a change, the security design for cryptographic work, or `AGENTS.md`.

Read [`WORK_PROGRESS.md`](WORK_PROGRESS.md) for the maintained phase-by-phase
execution log. Update it immediately at phase start, after implementation, and
after verification or a blocker. Keep architecture/security context in this file
aligned with material changes; preserve historical checkpoint evidence.

> **Latest verified product checkpoint: section 59 (2026-10-12, signed 1.0.2 update).** Backup creation cancellation,
> installed-version display and privacy/publishing materials are complete. App JVM 68/68,
> tooling 30/30, seven targeted API 35 cases and signed artifact checks pass. Samsung code 4
> update retains original UID/install identity. See the work log and current release handoff.
>
> **Prior checkpoint: section 58 (2026-10-12, signed 1.0.1 update).** Clipboard success/failure
> feedback and failed-write cleanup are fixed. 66 app JVM tests and eight distinct targeted
> UI/platform cases across Samsung/API 35 pass; Python 30/30, lint and signed artifact/advisory
> checks pass. Same-key code 3 is installed on Samsung with its original UID/install identity.
> See `WORK_PROGRESS.md` for exact scope and the interrupted Samsung expiry attempt.
>
> **Prior checkpoint: section 57 (2026-10-12, signed 1.0.0 handoff).** The owner-signed,
> minified version 2 app is installed on Samsung. API 30/API 35/Samsung default 27-case and
> authenticated five-case suites pass, as do owner-signed install/update checks on API30/API35.
> Physical SAF/Copy/key-loss/process restart, 2x layouts and owner-reported TalkBack acceptance
> are recorded. Python tooling 28/28, lint 0/0, signature/artifact and 131-component advisory
> checks pass. `RELEASE_HANDOFF.md` contains artifact/signing paths; external review and
> public-distribution gates remain in `COMPLETION_CHECKLIST.md`.
>
> **Earlier section 56 checkpoint:** target SDK 37,
> Gradle 9.8.1/Kotlin 2.4.21/Tink 1.23.0, current 156-JVM evidence, lint 0/0 and unsigned
> artifact/advisory checks pass. Explicit Lock now clears app-owned clipboard content.
> Keyboard-aware shell layout and a scrolling generator heading pass the exact
> 640×288dp/2x emulator fixture; the complete authenticated five-case API37 graph passes.
> Final default suites pass 27/27 on both API37 and Samsung API33; current real SAF,
> recovery Copy and controlled foreground/background restart journeys pass on API37.
> Python tooling passes 18/18, and the 2026-10-12 local Android/web rerun passes the current
> Gradle pipeline, packaged verifier, exact-version advisory scan and root typecheck/build.
> See `COMPLETION_CHECKLIST.md`
> and the P25 execution log for current evidence and open gates. Future release
> preparation is active; Play submission and GitHub upload remain deferred.
>
> **P24 checkpoint (section 55):** P24 completes the production-oriented
> workspace naming and cleanup pass. The workspace is now named `passkey-compass/`.
> Generated build/cache/IDE state was removed, design/reference folders were retained,
> generic preview/project labels were renamed, and the duplicate Android font-license
> file plus agent state were removed. Clean rebuild, release-artifact verification and
> root dependency audit pass. P23 completes the in-place
> GitHub/development/testing/distribution readiness audit. The workspace still has no
> `.git` directory or remote, so repository initialization and GitHub tracking remain
> user-controlled follow-up. Root ignore coverage now includes Android Studio/native
> metadata. Locked root preview install/build and current native test/build/lint/artifact
> checks pass; the root web build was repaired by reinstalling ignored dependencies with
> pnpm 10.34.3. P20 adds passed Samsung public/double-text
> portrait/landscape checks and manual TalkBack acceptance for Welcome, unlock choices and
> bottom navigation. Authenticated tablet portrait/landscape and phone portrait layout/IME
> checks pass. One constrained phone-landscape generator fixture remains a test-harness
> limitation at 640×288dp/2x text. Local final tests/build/lint/artifact checks pass.
> Cleanup completed after reauthorization: TalkBack/accessibility is off, size is reset,
> original font/rotation values are restored and temporary QA packages/logs are removed.
>
> **P19 checkpoint (section 49):** P19 adds a complete Samsung API33
> 25-case physical default-suite pass and one actual recovery-screen Copy journey:
> manual authentication, real SAF kit creation, key authentication, UI Copy, external
> paste, locked return and saved-state audit. Temporary QA packages were cleaned up.
> Broader device/accessibility, independent review and signed-publication gates remain.
>
> **P18 checkpoint (section 48):** P18's native Mac build and API35
> clipboard/default instrumentation scope is completed: 156 freshly executed JVM tests,
> 25 executed Android cases with zero failures/errors/skips, fresh unsigned minified
> APK/AAB, lint 0 errors/8 warnings and packaged verification. Actual separate-UID
> recovery-key paste and focused five-minute expiry pass on the emulator. Samsung
> was USB-unauthorized at that checkpoint; section 49 completes the selected physical
> clipboard scope after authorization. Broader public-release gates remain.
> The earlier Linux toolchain blocker is superseded for this native Mac execution path.
>
> **Historical checkpoint summary through section 47:** Section 27 remains the historical
> completed physical SAF/process-death verification, and section 32 now adds the
> completed Samsung→vivo isolated two-device recovery scope. Sections 28–30 add
> isolated cross-device source/receiver fixtures, bounded encrypted-backup-only
> transfer, source-key removal checks, hardware-authentication/key-loss fixtures,
> real-time ActivityScenario staging and a bounded SAF writer input check. Section 31
> adds shared accessibility semantics, no-op lifecycle cleanup, localized manifest
> labeling and a verified local release/artifact baseline. Section 32 diagnoses and
> fixes test-only legacy-alias cleanup, Android `run-as` receipt/write boundaries
> and the matching source-alias validator. Samsung source and vivo receiver JUnit
> cases pass with real manual authentication/key entry; the host transferred only
> encrypted bytes/public receipt metadata, and final source/receiver cleanup passed.
> Normal app behavior, formats and key policy remain unchanged. Sections 24–31 retain
> prior AAD/native/vault/UI/local evidence. Section 33 adds Samsung synthetic key-loss
> evidence; Samsung reports no enrolled strong-biometric hardware, so no biometric
> pass is claimed. Broader invalidation/provider/interruption/OEM/power-loss work
> remains. Synthetic key-loss has passed, while biometric fallback is unavailable
> on the Samsung tablet. Broader provider/OEM/interruption tests, manual TalkBack,
> independent review and publisher/signing/Play work remain. P14's historical study
> wording is superseded by the verified modern product-copy scope in section 34.
> Section 35 adds Samsung provider/storage/security boundary execution and a fresh
> local release artifact baseline after the copy changes. Section 36 re-verifies the
> current Samsung real SAF cancellation/export/restore scope. Sections 37–39 record
> the available durability review, Samsung process/lifecycle recheck and Android
> backup eligibility result. Section 40 adds a restored host-ADB-server path from
> the Linux sandbox, current Samsung/vivo SAF/process/key-loss/default instrumentation
> execution, vivo strong-biometric/fallback evidence, and a completed isolated
> Samsung→vivo recovery rerun. One vivo default-suite lifecycle case still times out
> while closing ActivityScenario after its assertions; clean reboot/focused rerun passes,
> but the full suite rerun retains that failure. Fresh debug preview packaging now passes
> through the temporary QEMU/AAPT2 compatibility wrapper; normal compatible-host release
> packaging remains a separate check. Section 41 adds persistent
> bottom-navigation labels/accessibility descriptions, an explicit recovery-key copy
> action through the sensitive clipboard owner, and provider-neutral wording for Drive,
> OneDrive, USB and other Android document providers. Section 42 moves the bottom bar
> outside destination transitions, adds persistent hover/press/focus feedback, and adds
> a pre-picker backup destination panel while retaining Android's system document picker.
> Section 43 fixes recovery-key clipboard lifetime/confirmation: the key remains pasteable
> while switching apps, is verified after the platform accepts it, and is cleared only by
> ownership-aware timeout or Activity destruction. No vendor SDK, account, network or
> backup-format change was added. Section 44 adds the explicit fresh-auth local-vault erase
> boundary and reduces the most text-heavy lock, recovery, onboarding and settings surfaces
> while retaining accessibility and fail-closed behavior. Section 45 records the current
> Samsung ADB reconnection, focused real SAF restore pass, and physical P17 erase/UI result:
> fresh authentication returned the preview to first-run, app-private vault files were removed,
> and a synthetic external backup marker remained until cleanup. A real cross-app recovery-key
> paste pass and current release build remain pending. Section 46 records a fresh synthetic
> preview-kit clipboard attempt that did not produce a reliable external text-field result;
> no cross-app paste pass is claimed, and the synthetic vault/backup was cleaned. Section 47
> records the earlier release-verification attempt: the Python tool checks pass,
> but current Android execution is blocked by the sandbox's missing Java/ADB/AAPT2 and an
> incomplete host-copied Gradle distribution; existing release artifacts are historical.
>
> **Current status:** Core implementation and available local/device verification are
> substantially complete. Remaining work is primarily external evidence and release
> gating: a controlled second-device durability/OEM matrix, strong-biometric
> invalidation, manual accessibility/device QA, independent review and production
> publishing inputs. The 2026-10-10 Samsung scope additionally verifies the focused SAF
> restore and P17 fresh-auth local erase/UI boundary; recovery-key cross-app paste is now
> verified on hardware in section 49, including the actual recovery-screen Copy action;
> section 48 retains API 35 clipboard evidence. No numeric completion percentage is maintained
> because these are evidence gates
> rather than equivalent implementation tasks.

## Quick navigation

- [Product identity and security model](#1-product-identity-and-non-negotiable-security-model)
- [Repository map](#2-repository-map)
- [Native Android stack and build configuration](#5-native-android-stack-and-build-configuration)
- [Native source map](#6-native-source-map)
- [Required production architecture](#8-required-production-architecture-direction)
- [Security design](#9-security-design-to-preserve)
- [Verification history](#11-verification-history)
- [Safe continuation instructions](#12-safe-continuation-instructions-for-future-models)
- [Latest implementation and verification sections](#59-p27--recovery-cancellation-and-102-completion-delivery-2026-10-12)

## 1. Product identity and non-negotiable security model

Passkey Compass is intended to be a privacy-focused, offline-first Android password manager.

The central product distinction is:

```text
Phone fingerprint / face / screen lock
        -> unlocks the vault on THIS phone

Encrypted backup file + separately stored recovery key
        -> recovers the vault on a NEW phone
```

Product constraints:

- No user account.
- No company-controlled vault.
- No server-side password storage.
- No automatic cloud synchronization.
- No reset email or company recovery path.
- The vault is local to the device.
- Portable backups are encrypted before leaving the device.
- The backup file and recovery key are separate.
- The recovery key is never stored inside the backup.
- The app must not retain a recoverable plaintext copy of the recovery key.
- User-selected Drive/OneDrive/USB/computer destinations are storage destinations, not Passkey Compass synchronization.
- Passkeys are educational guidance only. Passkey Compass does not create, store, or manage passkeys.

Do not call the application secure or production-ready merely because Android Keystore or encryption APIs are present. Security claims require implementation evidence and testing.

## 2. Repository map

The workspace root is:

```text
passkey-compass/
```

Important top-level paths:

```text
README.md                         Workspace entry point, folder roles, build and cleanup instructions
AGENTS.md                         Repository instructions for the Figma Make/web root
docs/                             Project audits, architecture decisions, and this context file
docs/WORK_PROGRESS.md             Immediate phase status, execution evidence, blockers and resume actions
src/                              Original Figma Make React prototype
passkey-compass-android/          Native Kotlin/Compose application under development
passkey-compass-figma-original/   Archived original prototype export
passkey-compass-ui-reference/    Static UI/UX reference and extracted presentation modules
passkey-compass-prototype-demo/  Isolated fake browser prototype/demo
package.json                      Web/Figma prototype manifest
pnpm-lock.yaml                    Web/Figma dependency lockfile
vite.config.ts                    Web/Figma Vite/Figma Make configuration
tools/                            Web/reference extraction and rendering scripts
  .cursor/                          Development rules; not application data
node_modules/                     Installed web dependencies; generated, not source
```

The workspace is tracked in Git and has a local commit history. Use `git status`, `git log` and
`git remote -v` to inspect the current working state and publication destination; do not treat a
local commit or configured remote as proof that the source or release has been published.

### Workspace cleanup

The cleanup removes only regenerable Android outputs/caches (`build/` at the Android root and in `app`, `core`, `data`, `domain`, plus `.gradle/` and `.kotlin/`) and the root/source `.DS_Store` files. The root `.gitignore` now excludes Gradle/Kotlin caches and macOS metadata as well as build outputs. See the root `README.md` for folder roles and regeneration commands.

All source, tests, configuration, documentation, reference folders, licenses, installed web dependencies, and harness state are retained. `local.properties` remains available and ignored because it is required for this machine's SDK configuration. The original Figma archive is unchanged, including metadata covered by its provenance manifest.

APKs and generated test reports are removed with build outputs; paths in the verification history describe where successful builds produce them, not files guaranteed to remain after cleanup. Gradle recreates these directories on the next build.

Cleanup verification:

- From `passkey-compass-android/`, using the installed Homebrew JDK 17: `./gradlew :domain:test :core:test :app:assembleDebug :app:assembleRelease --no-daemon` passed after removing project-local outputs/caches (145 tasks executed). This verifies rebuilding from source with the installed dependencies, not a fresh-machine or offline install. A non-fatal native-symbol stripping warning for `libandroidx.graphics.path.so` remains.
- From the workspace root: `./node_modules/.bin/tsc --noEmit` passed.
- All 46 archive files listed in `passkey-compass-ui-reference/provenance/archive-manifest.json` still match their SHA-256 checksums.
- Regenerated Android outputs/caches were removed at that cleanup checkpoint.
  Subsequent native continuation builds regenerated outputs and test reports;
    the latest artifacts are recorded in section 27.

## 3. Which project is production work?

**Production Android work belongs in `passkey-compass-android/`.**

The root `src/` project and the three reference/demo folders are not the production password manager:

- `src/` is the original interactive Figma/React prototype. It contains simulated security behavior and must not be ported as the security architecture.
- `passkey-compass-figma-original/` is an archive and should remain unchanged.
- `passkey-compass-ui-reference/` is a static visual/interaction reference. Its fixtures intentionally contain synthetic values and are not protected.
- `passkey-compass-prototype-demo/` is a fake browser simulator. It explicitly warns that its passwords, recovery keys, and backups are plaintext in JavaScript memory.

Use the reference projects for visual language, copy, flow states, and missing-state discovery only.

## 4. Repository instructions

Read `AGENTS.md` before web/reference work. Its main instructions are:

- The web root is React + Vite + Tailwind CSS v4.
- A Vite server may already be running on `$PORT` (normally 8443).
- Use double quotes for strings containing apostrophes in JSX/TypeScript.
- Keep JSX balanced and export components as default exports.
- Use the existing stack; do not replace working architecture without a reason.

For native Android work, use the conventions already present in `passkey-compass-android/` and keep the app native Kotlin/Compose. Do not turn the Android app into a WebView wrapper. The decision and rationale are recorded in `docs/architecture/ADR-001-native-stack.md`.

## 5. Native Android stack and build configuration

Project root:

```text
passkey-compass-android/
```

Modules:

```text
:app       Activity, application, navigation, security integration, Compose UI, resources
:core      Small platform-independent/common foundation types
:data      Encrypted private-file repository, snapshot codec, portable backup and SAF adapters
domain     Domain enums/state, vault models/validation, session-facing contracts, and password-generator policy
```

Key configuration files:

```text
passkey-compass-android/settings.gradle.kts
passkey-compass-android/build.gradle.kts
passkey-compass-android/gradle/libs.versions.toml
passkey-compass-android/app/build.gradle.kts
passkey-compass-android/gradle.properties
```

Current declared platform configuration:

- Application ID: `com.passkeycompass`
- Namespace: `com.passkeycompass`
- `minSdk = 30`
- `compileSdk = 37`
- `targetSdk = 37`
- Java/Kotlin target: 17
- Version: `1.0.2`, version code 4 (explicit Gradle overrides supported)
- Release minification: enabled
- Release resource shrinking: enabled; unsigned by default, optional external signing
- Debug application suffix: `.debug`
- Separate `deviceVerification` testOnly application suffix: `.verification`; default
  instrumentation targets debug, explicitly selected verification instrumentation
  uses `-PcompassTestBuildType=deviceVerification`.
- Optional `-PcompassDebugSuffix=.preview` or `.releaseqa` selects an isolated debug
  package and matching instrumentation target; default remains `.debug`. Values are
  allowlisted and do not change the release or `deviceVerification` IDs.
- Compose enabled
- AndroidX enabled

Declared major dependency versions are in the version catalog. Do not blindly upgrade them during feature work; first establish a reproducible Gradle toolchain and verify compatibility.

### Android build environment status

A project-local Gradle wrapper has now been added:

```text
passkey-compass-android/gradlew
passkey-compass-android/gradlew.bat
passkey-compass-android/gradle/wrapper/gradle-wrapper.jar
passkey-compass-android/gradle/wrapper/gradle-wrapper.properties
```

The wrapper uses Gradle 9.8.1 with a pinned distribution SHA-256. `./gradlew --version`
and the AGP 9.4.1 build pass; Gradle 10 deprecation migration remains future maintenance.

Current daemon criteria in `gradle/gradle-daemon-jvm.properties` require **Java 25**;
module compilation/toolchain targets retain **Java 17**. Both are installed on the
native Mac and were used successfully in section 48. The earlier JDK-17-only setup
instructions describe a historical configuration.

The required local toolchain is now installed:

- JDK 17 at `/opt/homebrew/opt/openjdk@17`
- Android SDK command-line tools
- Android SDK Platform 36, 37.0, and 37.2
- Android SDK Build-Tools 36.0.0
- Android Platform-Tools / `adb`

The project uses a machine-specific `passkey-compass-android/local.properties` pointing to the SDK. That file is ignored and must not be committed. The first build after installation exposed a dependency/configuration mismatch: the declared AndroidX versions require compile SDK 37, so the app/data modules were minimally updated from `compileSdk = 36` to `compileSdk = 37`; min/target SDK remain unchanged.

AGP9 uses built-in Kotlin support. Android modules use built-in Kotlin plus
`compilerOptions`. The current Kotlin catalog version is2.4.21; the earlier2.4.20
resolution fallback is historical.

`app/build.gradle.kts` references `app/proguard-rules.pro`. The minified release
build passes with the existing rules and the Tink HKDF dependency. Build success
does not replace runtime/device verification or independent security review.

Do not claim an Android build passes until the wrapper/toolchain is available and the real Gradle command has been run.

## 6. Native source map

### Application and composition root

```text
passkey-compass-android/app/src/main/java/com/passkeycompass/MainActivity.kt
passkey-compass-android/app/src/main/java/com/passkeycompass/application/PasskeyCompassApplication.kt
```

`MainActivity` is a `FragmentActivity`, installs the Compose content, applies the
theme and secure-window flag, and owns `AuthenticationViewModel`, the non-secret
`RecoveryDocumentsViewModel`, and independent `RestoreViewModel`. Activity stop
revokes local authorization and clears restore key/summary state.

`PasskeyCompassApplication` composes private local storage, auto-lock preferences,
owned clipboard handling, and SAF reader/writer adapters. It creates a repository
only for an authorized `VaultSession`; it does not retain a vault key or unlocked
repository between sessions.

Both production classes allow narrow subclass composition hooks. The explicitly
selected test-only `VaultUiJourneyRunner` substitutes isolated storage/preferences/
owned-key cleanup and an audited Activity; release composition remains unchanged.
The test window stays awake and counts interaction callbacks for a valid idle interval.

`app/src/deviceVerification/` adds a separately installed testOnly package/UID with
the actual base Application and a MainActivity subclass. Its DUMP-protected probe
exposes scalar lifecycle/saved-Bundle observations, adaptive-icon rendering and
validated abrupt self-SIGKILL; its MANAGE_DOCUMENTS-protected DocumentsProvider
stores only synthetic ciphertext. These components are absent from normal debug/
release manifests. `app/src/androidTestDeviceVerification/` drives real Compose/SAF/
authentication journeys; `tools/verify_device_journeys.py` survives target death.
The coroutine-test handler is available at initial launch only in this verification
variant to support no-restart attachment; normal debug/release runtime exclusion is
verified. Section27 defines the physical execution and remaining limits.

### Navigation

```text
passkey-compass-android/app/src/main/java/com/passkeycompass/navigation/AppDestination.kt
passkey-compass-android/app/src/main/java/com/passkeycompass/ui/PasskeyCompassApp.kt
```

Current destinations:

- `welcome`
- `unlock-setup`
- `locked`
- `vault`
- `recovery`
- `practice-recovery`
- `passkeys`
- `settings`
- `recovery-required`

`PasskeyCompassApp` renders public authentication screens separately from a keyed authenticated navigation graph. `AuthenticationViewModel` owns authentication state, one-at-a-time attempts, cancellation, late-callback rejection, the navigation-session identity, and the active in-memory `VaultSession`. The graph and session are removed/revoked when locked or backgrounded, so a restored route is not treated as authorization. The encrypted repository is created only inside the authenticated graph and is scoped to the current session.

The optional practice route is inside that graph for Recovery navigation but has
its own ViewModel and sample source. Neither receives the repository/session,
SAF adapters, readiness tracker or restorer. Its navigation-entry saveable registry
is masked, and leaving/stopping the screen aborts the sample ceremony.

Public offline privacy/third-party notices are available from Welcome and Settings
outside the authenticated graph, with only packaged asset access and an ephemeral
open flag. They receive no repository, recovery or authorization capability. Opening
from Settings disposes the graph's sensitive ViewModels; Activity-stop revocation
continues. The layout is centered/max-840dp, scroll/IME-aware and supports orientation.

### Security

```text
passkey-compass-android/app/src/main/java/com/passkeycompass/security/authentication/DeviceAuthenticator.kt
passkey-compass-android/app/src/main/java/com/passkeycompass/security/keystore/DeviceUnlockManager.kt
passkey-compass-android/app/src/main/java/com/passkeycompass/ui/authentication/AuthenticationViewModel.kt
passkey-compass-android/core/src/main/java/com/passkeycompass/core/crypto/AuthenticatedPayload.kt
passkey-compass-android/core/src/main/java/com/passkeycompass/core/crypto/VaultKeyEnvelope.kt
passkey-compass-android/core/src/main/java/com/passkeycompass/core/security/session/VaultSession.kt
```

Current behavior:

- Uses Android Keystore.
- Uses AES/GCM/NoPadding.
- Creates or reads alias `passkey_compass_device_unlock_v1`.
- Requires authenticated Keystore operations.
- Uses `BiometricPrompt.CryptoObject`.
- Initializes before prompting but supplies envelope AAD only to the Cipher returned
  after successful authentication. Early AAD poisons Keystore2 operations; corrected
  ordering and existing-data compatibility are documented in ADR-007.
- Supports `BIOMETRIC_STRONG` and `DEVICE_CREDENTIAL` prompt modes.
- Writes a Keystore-authenticated envelope containing a fresh random local vault key to `noBackupFilesDir`.
- Initializes a new encrypted empty local snapshot before setup is committed.
- Treats a missing envelope, Keystore key, or local snapshot as `RecoveryRequired` once any part of a configured generation exists; a complete absent generation is `NotConfigured`.
- Converts invalidated/missing-key cases into a recovery-required error instead of silently creating an empty vault.
- Refuses setup when local unlock is already configured or in a mismatched recovery state.
- Validates the complete encrypted local snapshot before exposing an unlocked session.
- Exposes a cancellable `DeviceAuthenticator` boundary. Pending prompts are cancelled on Activity stop/destroy, and late successful sessions are closed or ignored.

The marker payload is defined in:

```text
passkey-compass-android/core/src/main/java/com/passkeycompass/core/common/VaultMarker.kt
```

A bounded AES-GCM payload wrapper and strict local vault-key envelope codec now exist:

```text
passkey-compass-android/core/src/main/java/com/passkeycompass/core/crypto/AuthenticatedPayload.kt
passkey-compass-android/core/src/test/java/com/passkeycompass/core/crypto/AuthenticatedPayloadTest.kt
passkey-compass-android/core/src/main/java/com/passkeycompass/core/crypto/VaultKeyEnvelope.kt
passkey-compass-android/core/src/test/java/com/passkeycompass/core/crypto/VaultKeyEnvelopeTest.kt
```

These provide versioned framing, random 96-bit nonces, authenticated associated data, key/size bounds, strict envelope encoding, and tamper rejection for the local-vault boundary. They are deliberately not the portable `.pcbak` format and do not derive or retain keys. The old `VaultMarker` remains only as a legacy foundation type; new setup uses the vault-key envelope and encrypted snapshot.

Current security limitations:

- The encrypted local snapshot is used by account CRUD through a real key/session
  boundary. Portable export/readback, backup verification and generation-based
  restore activation exist. AEAD-protected checked-kit metadata and explicit
   retained-generation/key cleanup are integrated. Selected synthetic storage/platform
    Android tests and actual manager positive credential fixtures pass on API35/the
    constrained API37 comparison. Three real-authentication vault UI/lifecycle cases
     pass on API36 hardware and all four on Samsung API33. Section27 adds Samsung
     real-picker recovery/restore and abrupt foreground/background process-death cases;
     broader recovery interruption/provider/biometric evidence remains.
- The app unwraps a random vault key only through the authenticated Keystore operation, validates the complete local snapshot, and gives the UI a short-lived `VaultSession`.
- Manual lock/Activity stop/recreation/foreground inactivity have stated device
  evidence. Abrupt foreground/background process death and same OS-saved task/Bundle
  restoration pass in the isolated Samsung verification variant; natural LMK and
  broader lifecycle/recovery interruption checks remain.
- The preferred unlock prompt is durable per-generation non-secret metadata, gated
  by authenticated envelope/session proof on publication. It is not key-policy migration;
  the underlying Keystore key still accepts both supported authenticator classes.
- `FLAG_SECURE` is enabled. Password reveal is explicit, and password copy uses
  sensitive clipboard metadata plus ownership-aware best-effort clearing.
  Sensitive ViewModels avoid `SavedStateHandle`; Compose saved-state registration
  is disabled above protected navigation, inside its sensitive destinations, and
   around independent backup verification. Actual editor saved-Bundle canary checks
     pass on API36/API33. Section27 adds recovery-key display/entry and incoming OS
     saved-Bundle audits plus actual process death; canary evidence is not exhaustive
     leak proof or coverage of all restore/ceremony interruption states.
- Configurable foreground inactivity auto-lock uses a persisted non-sensitive policy;
  its real one-minute monitor passed on controlled API35 and physical Samsung API33.
    The vivo API 36 interval remains input-contaminated; section 27 records process death.

### Domain

```text
passkey-compass-android/domain/src/main/java/com/passkeycompass/domain/UnlockMethod.kt
passkey-compass-android/domain/src/main/java/com/passkeycompass/domain/VaultAccessState.kt
```

`UnlockMethod` contains `BIOMETRIC` and `DEVICE_CREDENTIAL`.

`VaultAccessState` contains `NotConfigured`, `Locked`, `Unlocked`, and `RecoveryRequired`.

The first domain security slice now also exists at:

```text
passkey-compass-android/domain/src/main/java/com/passkeycompass/domain/passwordgenerator/PasswordGenerator.kt
```

It uses `SecureRandom` through an injectable bounded random source, enforces the
prototype's 8–32 character range, requires every enabled group to contribute a
character, and uses a Fisher-Yates shuffle. The Android editor generator dialog
and explicit reveal/copy are integrated. Domain tests pass under JDK 17; device
validation remains.

These types are otherwise simple and do not represent a complete authorization/session model.

### Data

```text
passkey-compass-android/data/src/main/java/com/passkeycompass/data/VaultRepository.kt
passkey-compass-android/data/src/main/java/com/passkeycompass/data/vault/EncryptedVaultRepository.kt
passkey-compass-android/data/src/main/java/com/passkeycompass/data/vault/VaultSnapshotCodec.kt
passkey-compass-android/data/src/main/java/com/passkeycompass/data/vault/LocalVaultStorage.kt
passkey-compass-android/data/src/main/java/com/passkeycompass/data/vault/VaultGenerationStorage.kt
passkey-compass-android/data/src/main/java/com/passkeycompass/data/vault/VaultCleanup.kt
passkey-compass-android/data/src/main/java/com/passkeycompass/data/backup/RecoveryMetadataStore.kt
passkey-compass-android/data/src/main/java/com/passkeycompass/data/backup/practice/SamplePracticeBackup.kt
passkey-compass-android/data/src/test/java/com/passkeycompass/data/vault/EncryptedVaultRepositoryTest.kt
```

The encrypted private-file repository uses `VaultSession`, bounded AES-GCM,
authenticated purpose data, a strict versioned snapshot codec and bounded
fields/records/file size. Writes fsync encrypted temporary files, atomically replace
the snapshot, and fsync its directory before returning success. No non-atomic
replacement fallback remains. Post-publication failures preserve the candidate and
report uncertainty. Tests cover CRUD/search, ciphertext privacy, tamper/truncation,
write interruption and session revocation. Snapshot decoding clears its supplied
mutable plaintext buffer; account strings still have managed-runtime limitations.

This is local vault persistence only, not the portable `.pcbak` format. `LocalVaultStorage` creates a new empty generation only during first-run setup, opens it only with an authorized `VaultSession`, and rejects missing/corrupt configured storage instead of creating a replacement. The authenticated graph reads summaries through a session-scoped `VaultViewModel`; account CRUD uses a separate session-scoped editor ViewModel. Do not pass raw key material from Compose.

### Compose UI

```text
passkey-compass-android/app/src/main/java/com/passkeycompass/ui/
```

Implemented UI files:

```text
PasskeyCompassApp.kt
components/CompassComponents.kt
authentication/LockedScreen.kt
authentication/RecoveryRequiredScreen.kt
authentication/UnlockSetupScreen.kt
onboarding/WelcomeScreen.kt
passkeys/PasskeysScreen.kt
recovery/RecoveryScreen.kt
recovery/RecoveryViewModel.kt
recovery/RecoveryDocumentsViewModel.kt
recovery/BackupVerificationScreen.kt
recovery/RestoreViewModel.kt
recovery/practice/PracticeRecoveryScreen.kt
recovery/practice/PracticeRecoveryViewModel.kt
settings/SettingsScreen.kt
settings/AboutScreen.kt
settings/VaultMaintenanceViewModel.kt
vault/VaultScreen.kt
theme/Color.kt
theme/Theme.kt
theme/Type.kt
```

Current screen status:

- Welcome: setup and independent backup-verification entry points.
- Unlock setup/locked: real system prompt integration; export URI handoff requires
  fresh unlock before kit generation.
- Vault list: encrypted repository summaries, search, and add-account entry.
- Account detail/add/edit: encrypted CRUD, explicit reveal/copy, delete
  confirmation, and CSPRNG generator dialog.
- Recovery hub: persisted current/stale/not-checked/unavailable kit coverage,
  create/update-kit and verify-saved-backup actions. Every new kit rotates its key
  and public epoch; old pairs remain usable for their own snapshots.
- Create kit: choose SAF destination, unlock again, encrypt/write/read back, show
  the key once, then authenticate the backup using the separately recorded key.
- Backup import/key/errors/preview: bounded SAF selection and typed failures;
  complete authentication and validation precede a summary of at most 20 titles.
- Practice recovery: supplied in-memory sample kit/key, complete authenticated
  preview of two fake account titles, explicit practice-only completion. No vault
  mutation or real readiness update; stop/disposal clears the walkthrough.
- Restore activation/replacement: re-enter recovery key, select phone
  authentication, explicitly confirm replacement if configured/corrupt state
  exists, then stage and atomically select a fresh device-protected generation.
  After success the vault stays locked until fresh local authentication.
- Passkeys: neutral guidance and explicit official Google/Apple/Microsoft guide links;
  no passkey creation/storage/management or automatic web fetch.
- Settings: unlock/lock, persisted foreground auto-lock, and explicit inventory/
  confirmation/removal of inactive vault copies and obsolete device keys.
- Recovery-required state: fail-closed explanation plus backup verification.
- Public offline privacy/open-source notices: packaged local-data explanation, complete
  Geist/Apache/Protocol Buffers licenses and generated release dependency notices.

Reusable UI components are in `CompassComponents.kt`. They include primary/outline/text buttons, cards, icon tiles, notes, section headings, and radio options.

### Resources and backup policy

```text
passkey-compass-android/app/src/main/AndroidManifest.xml
passkey-compass-android/app/src/main/res/xml/backup_rules.xml
passkey-compass-android/app/src/main/res/xml/backup_rules_legacy.xml
passkey-compass-android/app/src/main/res/values/styles.xml
passkey-compass-android/app/src/main/res/values/strings.xml
passkey-compass-android/app/src/main/res/font/geist_variable.ttf
passkey-compass-android/app/src/main/res/font/geist_mono_variable.ttf
passkey-compass-android/app/src/main/res/drawable-nodpi/passkey_compass_logo.png
passkey-compass-android/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml
passkey-compass-android/app/src/main/res/mipmap-anydpi-v33/ic_launcher.xml
```

The manifest disables Android backup and points at modern and legacy exclusion rules. The rules exclude app files, databases, preferences, external storage, and root data.

Launcher icon/roundIcon now use full-bleed adaptive vector background/foreground
and an API33 monochrome variant; original branding bitmap remains. Samsung's actual
PackageManager drawable rendering was checked in the section 27 scope. Lint retains
two resource warnings for the v26 fallback; no artwork redesign is pending.

Release artifact checks decode the actual packaged exclusion resources and manifest,
including no INTERNET permission and explicit cleartext denial. Actual Android/OEM
cloud-backup/device-transfer execution remains pending. Release preparation/evidence
are in `docs/RELEASE_PREPARATION.md` and `docs/SECURITY_EVIDENCE.md`; verifier source is
`passkey-compass-android/tools/verify_release.py`. Packaged privacy/license assets live
under `app/src/main/assets/`; inventory/notices are generated with the Variant Sources API.

## 7. Prototype and UI reference details

The original prototype is a detailed React simulator with a large monolithic controller in:

```text
src/app/App.tsx
```

It includes the visual and interaction reference for:

- First run and capability explanation
- Unlock setup
- Vault list, empty state, and search
- Account detail
- Add/edit account
- Password generator
- Recovery readiness
- Backup creation
- Recovery-key display and confirmation
- Practice restore
- Restore on a new phone
- Wrong-key/damaged-file/version errors
- Passkey guidance
- Settings
- Locked state

The prototype intentionally simulates operations in JavaScript memory. It contains deterministic demo password/recovery-key generation and simulated backup/restore behavior. It must never receive real credentials or recovery material.

The clean UI reference is the best source for screen/state coverage:

```text
passkey-compass-ui-reference/README.md
passkey-compass-ui-reference/screens/
passkey-compass-ui-reference/dialogs/
passkey-compass-ui-reference/components/
passkey-compass-ui-reference/copy/
passkey-compass-ui-reference/design-tokens/
passkey-compass-ui-reference/fixtures/
```

Important reference design tokens:

- Background: `#f8faf8`
- Foreground: `#24352c`
- Surface: `#ffffff`
- Primary: `#30664a`
- Muted text: `#65736a`
- Border: `#e2e4e3`
- Input border: `#d2d6d4`
- Warning surface/text/border: `#faf5e8` / `#76591e` / `#e6d9b8`
- Error surface/text/border: `#fbf0ee` / `#953f35` / `#e4c8c5`

The Android theme already ports these values approximately.

The historical baseline/refined wording study mode is not present in the supplied
prototype or reference export. Section 34 supersedes that study requirement with a
modern app-specific production copy set; do not claim the historical study or its
results are preserved.

## 8. Required production architecture direction

Keep the existing four-module structure unless there is a clear reason to change it. The intended direction is:

```text
UI/ViewModel
    -> domain use cases and repository contracts
        -> data implementations
            -> core crypto/security/storage adapters
```

The UI must not call Room, Keystore, or SAF directly once real sensitive data exists.

Recommended security boundaries:

- `core/security`: Keystore, authentication, session, clipboard, secure-window, sensitive-buffer policies.
- `core/crypto`: reviewed primitive/library wrappers, key derivation, encoding, backup format primitives.
- `core/storage`: private files and Storage Access Framework abstractions.
- `domain/vault`: account models/use cases/repository contracts.
- `domain/recovery`: recovery setup/restore use cases and typed failures.
- `domain/passwordgenerator`: secure generator policy.
- `data/database`: encrypted Room/SQLCipher database, DAOs, migrations.
- `data/backup`: versioned authenticated backup encoder/parser and staging.
- `data/repository`: concrete vault/recovery repositories.
- `app/ui`: Compose screens, ViewModels, navigation, and presentation state.

Avoid creating duplicate competing owners for Keystore/security code. The current `app/security/keystore` code can move behind a core security boundary when the vault session is introduced, but do not refactor it merely for naming.

## 9. Security design to preserve

The planned key hierarchy is conceptually:

```text
Device credential/biometric
    -> authentication-bound device Keystore key
        -> unwrap local vault key
        -> authorize snapshot export (fresh random backup key per kit)

Recovery key + public backup context
    -> derive recovery wrapping key
        -> authenticate/decrypt encrypted backup-key capsule
            -> decrypt/authenticate portable vault snapshot
```

Important rules:

- Never put the raw recovery key in the backup.
- Never put the local Android Keystore key in the backup.
- Never put plaintext accounts, passwords, notes, or recovery material in a temporary file.
- Do not use browser localStorage or an in-memory fake for production storage.
- Do not invent cryptography.
- Use established authenticated encryption and a reviewed KDF/encoding approach.
- Bind backup metadata and context to authenticated data.
- Enforce bounded file sizes, field sizes, record counts, nesting, and processing time.
- Reject malformed, truncated, modified, unsupported, or appended data safely.
- Do not display restore records until the complete authenticated snapshot has been verified.
- Never silently overwrite an existing vault.
- Restore into a staged new generation and activate it only after validation and a crash-safe commit.
- Keep the old vault active until replacement is durably complete.
- Recovery-key confirmation must not depend on retaining the original plaintext key for later comparison.
- Passwords, keys, recovery input, and decrypted records must not be placed in logs, notifications, saved state, navigation arguments, crash payloads, or screenshots.

The implemented storage/portable choices and v1 compatibility boundary are
recorded in section 18. Google Tink supplies HKDF and JCE supplies AES-GCM;
the custom container, key hierarchy, lifecycle behavior, and eventual staged
activation still require independent security review before release claims.

## 10. Recommended implementation order

### Phase A — toolchain and build foundation

1. Add or restore the Gradle wrapper.
2. Use JDK 17 and an installed Android SDK.
3. Verify dependency/version compatibility.
4. Add the missing `app/proguard-rules.pro`.
5. Run real debug and release builds.
6. Add Android unit/instrumentation test scaffolding.

### Phase B — local vault security foundation

1. Finalize and document the reviewed crypto/database choices.
2. Add vault models and schema.
3. Generate a random local vault key.
4. Wrap the vault key with an authentication-bound Keystore key.
5. Implement an authorized, lifecycle-bound vault session.
6. Implement encrypted database/repository CRUD.
7. Add lock, auto-lock, process-death, and key-invalidation behavior.
8. Add secure reveal/copy handling.
9. Add CSPRNG password generation.
10. Add tests before connecting all UI flows.

### Phase C — recovery kit and backup

1. Implement recovery-key generation and one-time ceremony.
2. Define and test backup format version 1.
3. Encrypt the snapshot before SAF export.
4. Implement `ACTION_CREATE_DOCUMENT`.
5. Handle cancellation, provider errors, partial writes, and readback where possible.
6. Track exported revision and recovery epoch without storing the plaintext recovery key.

### Phase D — restore

1. Add restore entry from first run and recovery-required state.
2. Implement `ACTION_OPEN_DOCUMENT`.
3. Validate the untrusted input with bounded parsing.
4. Derive/authenticate with the entered recovery key.
5. Verify the complete backup before preview.
6. Add explicit existing-vault replacement confirmation.
7. Stage and validate a new local vault.
8. Generate new device-bound keys and activate crash-safely.
9. Add failure-injection and interrupted-restore tests.

### Phase E — UI completion and release hardening

1. Port account CRUD/detail/generator screens using real repositories.
2. Port recovery readiness, key, backup, practice, restore, and error states.
3. Add auto-lock/settings controls.
4. Complete passkey guidance without implying passkey storage.
5. Add accessibility, large-text, TalkBack, and secure-window validation.
6. Complete functional, security, backup/restore, device-loss, Android-backup, and release tests.
7. Perform a documented OWASP MASVS/MASTG review and independent security review before release claims.

## 11. Verification history

Checks performed during the initial inspection, build-foundation continuation, and current re-inspection (2026-10-03):

```text
./node_modules/.bin/tsc --noEmit
# Passed for the root web/reference TypeScript project.

./node_modules/.bin/vite build --outDir /tmp/passkey-compass-current-inspection-build
# Passed for the root web/reference project.

cd passkey-compass-android && /tmp/gradle-9.6.0/bin/gradle wrapper --gradle-version 9.6.0 --distribution-type bin --no-daemon
# Passed; generated the project-local Gradle wrapper.

cd passkey-compass-android && ./gradlew --version
# Passed; Gradle 9.6.0 wrapper runs.

cd passkey-compass-android && ./gradlew :domain:test :core:test --no-daemon
# Passed under Homebrew JDK 17; 8 actionable test tasks completed successfully.

cd passkey-compass-android && ./gradlew :app:assembleDebug --no-daemon
# Passed after installing SDK Platform 37 and aligning compileSdk. APK: app/build/outputs/apk/debug/app-debug.apk.

cd passkey-compass-android && ./gradlew :app:assembleRelease --no-daemon
# Passed with R8/minification and lint. APK: app/build/outputs/apk/release/app-release-unsigned.apk.

cd passkey-compass-android && ./gradlew :domain:test :core:test :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease --no-daemon
# Passed after the lifecycle/authentication continuation. Domain/core tests and 3 app ViewModel tests passed; debug and minified release APKs were rebuilt.

cd passkey-compass-android && ./gradlew --version
# Passed; Gradle 9.6.0 wrapper runs under Homebrew JDK 17.

Temporary Kotlin/JVM compile plus JUnit 4 execution of the core source and tests
# Passed 8 tests (VaultSessionTest plus AuthenticatedPayloadTest) using the compiler bundled in the Gradle distribution. This was an earlier source/behavior smoke check; the proper Gradle test task now also passes under JDK 17.

Continuation changes in this inspection:
# Added the explicit marker-shell authentication gate, activity-stop revocation, resume-time protected-route lock, full authenticated-stack clearing, stale-attempt/activity guards, and `FLAG_SECURE`. These changes now compile in both debug and release builds.

Build-foundation repair:
# Installed Homebrew JDK 17 and Android SDK components. The first SDK-enabled build exposed that the existing AndroidX versions require compileSdk 37; app/data were minimally aligned from compileSdk 36 to 37. The build then exposed and fixed an existing Kotlin `ColumnScope` declaration issue, a byte-to-Byte marker framing issue, and a Material 3 opt-in warning.

Lifecycle/authentication continuation:
# Added `DeviceAuthenticator`, `AuthenticationViewModel`, a keyed authenticated navigation graph, Activity start/stop revocation, prompt cancellation, late-callback rejection, explicit setup-state protection, alternate unlock selection, and 3 app unit tests. The cryptographic marker format was not changed.

java -cp '/tmp/gradle-9.6.0/lib/*' \\
  org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \\
  -no-stdlib -no-reflect \\
  -classpath /tmp/gradle-9.6.0/lib/kotlin-stdlib-2.3.21.jar \\
  -jvm-target 17 -d /tmp/passkey-domain-classes \\
  domain/src/main/java/com/passkeycompass/domain/passwordgenerator/PasswordGenerator.kt
# Passed as a source/bytecode sanity check only; not the project Gradle test.

java -cp /tmp/passkey-password-smoke/classes:/tmp/gradle-9.6.0/lib/kotlin-stdlib-2.3.21.jar PasswordGeneratorSmokeKt
# Passed a temporary 100-iteration property smoke check; the smoke source lives in /tmp only.
```

The web checks do not validate the Android application's security. The Android JVM tests, debug build, and minified release build now pass with the installed local toolchain.

A first domain unit test file now exists at:

```text
passkey-compass-android/domain/src/test/java/com/passkeycompass/domain/passwordgenerator/PasswordGeneratorTest.kt
```

That initial checkpoint had no backup/restore or encrypted-vault integration
coverage. The latest checkpoint includes those JVM boundaries and a compiled
storage instrumentation target plus two compiled/packaged practice Compose UI
tests. Android execution remains pending; see section 21 for current evidence.

## 12. Safe continuation instructions for future models

When continuing work:

1. Read this file and `AGENTS.md`.
2. Identify whether the change belongs in `passkey-compass-android/` or one of the reference projects.
3. Inspect only the affected source files and their callers; do not replace the Android architecture wholesale.
4. Preserve the distinction between local unlock and cross-device recovery.
5. Keep demo/reference fixtures separate from production data paths.
6. Do not introduce real credential values into fixtures, logs, tests, or documentation.
7. For crypto, key management, backup, restore, or sensitive storage changes, review the relevant security design first and add boundary tests before UI polish.
8. Run the actual available checks. Clearly report checks that cannot run because the Android toolchain is missing.
9. Update this file when the architecture, build commands, security status, or implementation status materially changes.
10. Never state that a security property exists unless the implementation and tests demonstrate it.
11. Maintain `docs/WORK_PROGRESS.md` immediately at each phase transition; record
    actual work, exact verification results, blockers and the resume action before
    proceeding. Do not mark implemented-but-unverified work complete.

## 13. Historical status summary (superseded)

At the previous stopping point (re-inspected 2026-10-03; superseded by the
2026-10-04 continuation record below):

- **Native Android project:** created and remains the production target.
- **Compose visual foundation:** substantially started; onboarding, unlock, locked, shell, recovery ceremony, passkey guidance, settings, and account vault screens exist.
- **Real local authentication prompt:** implemented with Android Keystore and BiometricPrompt; the 2026-10-04 continuation adds an authenticated local vault-key envelope and session.
- **Domain foundation:** vault entry models, bounded validation, redacted diagnostics, repository contract, `VaultSession` scaffolding, and CSPRNG password generation exist.
- **Core crypto foundation:** bounded versioned AES-GCM payload wrapper, strict vault-key envelope codec, HKDF-SHA-256, recovery-key codec, and portable container tamper/context/bounds tests exist; restore activation and independent review remain.
- **Local encrypted vault:** encrypted private-file snapshot and session-bound repository foundation exist; the app currently initializes it empty.
- **Database/repository:** strict encrypted file repository exists and is app-composed through `LocalVaultStorage`; account UI and production schema expansion remain.
- **Password generator:** secure domain slice, Gradle tests, Android editor integration, and secure clipboard path pass; device validation remains.
- **Backup encryption:** versioned authenticated `.pcbak` creation is implemented and tested; restore/import remains.
- **Recovery key:** CSPRNG 256-bit human-readable encoding, one-time display, and backup-authentication confirmation are implemented.
- **SAF export/import:** encrypted backup save-to-document picker is implemented; open/import remains.
- **Restore flow:** missing.
- **Authentication/session boundary:** authenticated Keystore operations now unwrap the local vault key, validate the full local snapshot, and transfer a `VaultSession` to the lifecycle-scoped ViewModel; protected navigation is removed from the UI tree while locked/backgrounded, and a new keyed graph is created after each successful prompt.
- **Auto-lock/session lifecycle:** Activity-stop revocation, prompt cancellation, late-callback/session closure, full auth-state clearing, alternative unlock selection, persisted timeout policy, and foreground inactivity locking are implemented; device/process lifecycle instrumentation remains missing.
- **Android unit/instrumentation/UI tests:** domain/core/data/app JVM tests pass; account ID, repository CRUD, authentication, and missing-vault tests pass; the Android instrumentation target compiles but has not run because no emulator/device is attached; backup/restore and Compose UI coverage remain missing.
- **Android Gradle wrapper:** present and verified with Gradle 9.6.0.
- **Android build verification:** debug and minified release builds pass with JDK 17 and SDK Platform 37 after this continuation.
- **AGP/Kotlin build migration:** applied for AGP 9 built-in Kotlin; the real Gradle build now completes.
- **Release ProGuard file:** narrow placeholder exists; minified release/R8 build passes, but security keep rules still require review once reflection/database libraries are introduced.
- **Web prototype/reference:** available and separately documented; not a production security boundary.

### Current progress estimate (updated 2026-10-06; scope only)

This progress block reflects the latest verified checkpoint in section 39 and
supersedes the earlier phase percentages. The overall percentage is a qualitative
implementation-scope estimate, not a security or release-readiness score.

- **Phase A — build foundation:** Completed for the toolchain/build scope. Sections27 and 31 verify the 154 JVM baseline (app53 reran/others up-to-date), 20 reexecuted default API35 cases, debug/test/verification APKs, rebuilt minified/resource-shrunk unsigned release APK/AAB, lint 0 errors/7 warnings and packaged artifact checks. Verification-only components/test handler are excluded from normal variants. Earlier interactive scopes remain separate evidence; release outputs unsigned.
- **Phase B — local vault security:** Encrypted CRUD/search, generator, authenticated key envelope, lifecycle revocation, clipboard and auto-lock are implemented. Corrected credential boundaries, actual vault UI/lifecycle and controlled/Samsung foreground timeout pass in sections24–26; vivo idle input remains device-specific. Section27 adds actual abrupt foreground/background death, locked new process, same OS-saved task/Bundle restoration, fresh authentication and draft exclusion. Broader hardware/lifecycle/interruption states and independent review remain.
- **Phase C — recovery kit/backup:** Export/readback, one-time key ceremony, full confirmation, checked-kit metadata, rotation and bounded import/preview are implemented. Synthetic-provider failure boundaries and Samsung real Android create/open picker, key confirmation/readiness/import/errors/saved-Bundle audit/cancellation pass. The physical Samsung source ceremony and encrypted-backup-only transfer also pass; broader cloud/USB/provider matrix and independent review remain.
- **Phase D — restore:** Staged fresh generations, explicit replacement, durable/uncertain activation, retention/cleanup and staged prompt metadata are implemented. Manager/filesystem cases and Samsung full real-picker authenticated preview/explicit replacement/fresh-key generation/locked restore/fresh reopen/readiness reset pass. The physical vivo receiver now passes unrelated-key rejection, authenticated preview, fresh target key/restore, authenticated reopen and readiness reset against the Samsung source snapshot. Other restore interruption stages, power-loss/device-loss/Android transfer and broader device/provider execution remain.
- **Phase E — UI/release hardening:** Native account/recovery/settings/practice UI, modern app-specific wording, fuller neutral passkey guidance, scrolling/IME/bounded responsive layouts and accessible control semantics are implemented. Three practice and four large-text/short-screen guidance Compose cases pass, plus contrast and public portrait/landscape/privacy smoke. Offline privacy/notices, optional signing/version inputs, resolved license inventory, unsigned APK/AAB checks and evidence/handoff docs are verified. Manual TalkBack/full authenticated layouts/IME, independent assessment/advisory review and signed-runtime/Play/publisher inputs remain.
- **Current status:** Core implementation and available local/device verification are substantially complete. Remaining scope is primarily external evidence and release gating: controlled second-device durability/OEM coverage, strong-biometric invalidation, manual accessibility/device QA, independent review and production publishing inputs. No numeric completion percentage is maintained because these are evidence gates rather than equivalent implementation tasks. The app is not ready for public release. Current evidence/resume actions are in sections 36–39 and `WORK_PROGRESS.md`.

### Historical next steps from that checkpoint (superseded)

1. Execute the Android instrumentation target on API 30+ and expand it to
   setup, unlock, lock, background, auto-lock, key invalidation, and process
   death.
2. Perform an independent review of the selected recovery KDF/container and
   implement SAF open/import with complete authenticated restore.
3. Implement staged vault replacement, generation activation, and
   failure-injection coverage.
4. Finish error/accessibility/release testing and perform the documented
   MASVS/MASTG review.

At that earlier checkpoint, the next target was restore/import and crash-safe
replacement. Those flows are now implemented. The current next target is
broader P11 biometric/invalidation/provider/interruption/OEM evidence (in `WORK_PROGRESS.md`).
P12 preference, P13 implementation/automated guidance, P14 modern copy and P15 local
engineering preparation are verified for stated scope. See sections 36–39 and their
external/manual blockers.

Continuation completed at that earlier checkpoint:

- Added `DeviceAuthenticator` as a cancellable platform boundary.
- Added `AuthenticationViewModel` with single-flight attempts, lifecycle revocation, stale-callback rejection, explicit navigation-session identity, and recovery failure state handling.
- Reworked `PasskeyCompassApp` so authenticated navigation is keyed and removed from the UI tree while locked.
- Added alternate unlock selection from the locked screen.
- Prevented setup from rewriting an already configured or mismatched local marker/key state.
- Added 3 app unit tests covering background cancellation/late success, successful unlock/lock revocation, and recovery failure.
- Verified domain/core tests, app unit tests, debug build, and minified release build.

## 14. Re-inspection and continuation starting point (2026-10-04)

This section records the state found before the next implementation slice. It
does not restart or replace the native project. The production target remains
`passkey-compass-android/`; the React/Figma projects remain reference/demo
material only.

### Historical state report after the continuation

This checkpoint predates sections 15–18. Its missing-feature list is retained as
history; use section 18 for the current implementation and remaining work.

#### Completed

- Native Kotlin + Jetpack Compose Android project with `app`, `core`, `data`,
  and `domain` modules.
- Gradle 9.6.0 wrapper, AGP 9.4.1, Kotlin 2.4.20, Java 17, min SDK 30,
  compile SDK 37, and target SDK 36 are present.
- Welcome, unlock setup, locked, empty vault, recovery placeholder, passkey
  guidance, and settings screens are present and retain the soft-green visual
  language from the reference.
- Android Keystore AES-GCM plus real `BiometricPrompt`/device-credential
  authentication protect a fresh random local vault key in an authenticated
  envelope, with a new encrypted empty local snapshot created during setup.
- Authentication lifecycle safeguards are present: Activity-stop revocation,
  prompt cancellation, stale callback rejection, keyed protected navigation,
  and `FLAG_SECURE`.
- Domain vault models, bounded field validation, redacted diagnostics, and a
  CSPRNG-backed password-generator policy are present.
- `VaultSession`, a bounded versioned AES-GCM payload wrapper, a strict
  vault-key envelope codec, and a strict local snapshot codec are present and
  tested.
- `EncryptedVaultRepository` performs session-bound CRUD/search against a
  private encrypted file with atomic replacement and tamper/truncation/
  trailing-data tests. `LocalVaultStorage` composes it only after successful
  authentication, and unlock validates the complete local snapshot first.
- Android cloud/device-transfer backup exclusions are present.

#### Partially completed

- Account add/edit/detail/delete and generator UI now use the encrypted
  repository through a session-scoped editor ViewModel. Passwords and notes are
  not passed through navigation or saved state.
- The authentication ViewModel owns the session, closes it on lock/background,
  rejects/closes stale successful results, and applies the persisted foreground
  inactivity timeout. Device instrumentation remains.
- The vault list, search, account CRUD/detail, delete confirmation, generator,
  and sensitive password clipboard path are connected. Compose UI tests remain.
- Settings exposes unlock-method changes, manual lock, and persisted foreground
  auto-lock controls; durable key-policy migration and process-death vault
  session tests remain.
- JVM tests pass in the recorded verification history, but there are no
  meaningful Android instrumentation, Compose UI, or device lifecycle tests.

#### Missing

- Android lifecycle/process-death tests and recovery implementation.
- Recovery-key ceremony, one-time display/confirmation, recovery metadata, and
  separate user-held recovery material.
- Versioned authenticated `.pcbak` container, independent backup encryption,
  Storage Access Framework export/import, and provider failure handling.
- Bounded restore validation, complete-authentication-before-preview, explicit
  existing-vault replacement, staged activation, and interrupted-restore
  recovery.
- Secure password reveal/copy lifecycle, clipboard clearing policy, and
  sensitive saved-state/input policy.
- Account/recovery/error/accessibility/release/device-loss test coverage and
  the planned MASVS/MASTG review.

#### Incorrect or unsafe if treated as production

- The current local vault is still empty because account UI is not implemented.
  The old marker is not a vault and marker-only development installs fail
  closed; they are not silently converted into an empty vault.
- The tested local AES-GCM payload wrapper is not a portable backup protocol.
  It must not be reused as an undocumented `.pcbak` format.
- The data repository is safe only when supplied a real authorized session. It
  must not receive a raw or hardcoded key from Compose, a fake in-memory
  repository, or saved state.
- The web prototype's plaintext simulated accounts, backup objects, and
  deterministic demo keys remain reference-only and must never be ported.

### Security findings and migration impact

The immediate local-vault authorization boundary is now implemented as a
foundation slice. The previous marker-only implementation intentionally stored
no user passwords, and the Android UI had no account-write path. Introducing
the vault-key envelope therefore did not migrate or expose existing vault
records. Existing marker-only foundation installs fail closed if they do not
contain the new envelope; they are not silently converted into an empty vault.
A future production migration must be versioned and tested before real user
data is introduced.

The existing Keystore key is authentication-bound and uses randomized AES-GCM.
The continuation uses a strict encrypted envelope containing a fresh random
vault key and a non-sensitive format marker, validates the complete encrypted
snapshot before returning success, and rejects malformed/trailing envelope
data. The raw vault key remains out of files, logs, navigation arguments, and
saved state; `VaultSession` owns its short-lived working copy and closes on
lock/background/process teardown.

### Verification at re-inspection

- Source inspection confirmed the four-module structure and the status above.
- `./gradlew :domain:test :core:test :data:testDebugUnitTest
  :app:testDebugUnitTest --no-daemon` — passed after the envelope/session and
  bounded-storage continuation, including the new envelope, session-revocation,
  and missing-vault tests.
- `./gradlew :app:assembleDebug --no-daemon` — passed after the continuation.
- `./gradlew :app:assembleRelease --no-daemon` — passed with R8/minification
  and lint after the continuation. The known non-fatal native-symbol warning
  for `libandroidx.graphics.path.so` remains.
- A clean combined build was initially interrupted by a harness timeout and
  then completed in separate incremental test/debug and release invocations;
  the successful commands above are the precise current verification record.

### Prioritized next steps

1. Execute the Android instrumentation target on API 30+ and expand it to
   setup, unlock, lock, background, key invalidation, and process death.
2. Add secure reveal/copy, clipboard policy, sensitive input/saved-state rules,
   and configurable auto-lock.
3. Select the reviewed recovery KDF and portable container design, then
   implement the separate recovery-key ceremony and `.pcbak` flow.
4. Implement SAF restore, complete authenticated preview, staged replacement,
   failure-injection tests, and release/accessibility/MASVS validation.

## 15. Account CRUD continuation (2026-10-04)

The next phase was implemented without changing the native architecture.

### Implemented

- Added CSPRNG-generated opaque `VaultEntryId` values.
- Added a session-scoped `VaultEditorViewModel` for add, edit, detail, save,
  and delete operations. It does not use `SavedStateHandle` and does not put
  passwords in navigation arguments.
- Added account detail UI with explicit password reveal and delete confirmation.
- Added account add/edit UI with bounded domain validation and generic error
  messages that do not echo secrets.
- Integrated the existing `PasswordGenerator` through a length/character-group
  Compose dialog.
- Added list-row navigation, account search, add-account action, and encrypted
  repository refresh after save/delete.
- Sensitive editor/detail state is cleared when leaving the vault workspace or
  when the authenticated navigation graph is disposed.
- Added Android instrumentation scaffolding and a private-storage encrypted
  CRUD test. The instrumentation test compiles but was not executed because
  `adb devices` reported no attached emulator or device.

### Deliberately still pending

- Device lifecycle instrumentation for clipboard clearing, auto-lock, key
  invalidation, and process death.
- SAF open/import, restore, staged replacement, and generation activation.
- Compose UI tests and actual Android instrumentation execution.

### Verification

- `./gradlew :domain:test :core:test :data:testDebugUnitTest
  :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin
  :app:assembleDebug :app:assembleRelease --no-daemon` — passed. Debug and
  minified release APKs were rebuilt; the known non-fatal native-symbol warning
  for `libandroidx.graphics.path.so` remains.
- `./gradlew :domain:test :app:compileDebugAndroidTestKotlin
  :app:testDebugUnitTest --no-daemon` — passed.
- `adb devices` — no emulator or device attached; instrumentation execution is
  therefore pending.

## 16. Clipboard and auto-lock continuation (2026-10-04)

The lifecycle/security hardening slice was continued without replacing the
existing authentication architecture.

### Implemented

- Added persisted non-sensitive auto-lock policy with 1-minute, 5-minute, and
  15-minute options. The default is 5 minutes.
- Added foreground inactivity monitoring using monotonic elapsed time. Leaving
  the Activity still locks immediately regardless of the selected timeout.
- Added `SensitiveClipboard`, which marks password clips sensitive on supported
  Android versions, retains only a random non-secret ownership label, clears
  its own clip after a timeout, and clears it on Activity stop/destroy without
  deleting a newer clipboard value.
- Added explicit password copy feedback and platform-risk wording in account
  detail UI.
- Added an authentication ViewModel test for inactivity locking and session
  closure.

### Security boundaries

- The app does not retain the copied password for delayed clearing.
- Clipboard clearing is best effort; another app or keyboard may read content
  before the app clears it, and clearing cannot recall that access.
- Auto-lock is only foreground inactivity policy. Backgrounding, Activity stop,
  and process teardown remain immediate lock boundaries.

### Verification

- `./gradlew :domain:test :core:test :data:testDebugUnitTest
  :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin
  :app:assembleDebug :app:assembleRelease --no-daemon` — passed after the
  clipboard and auto-lock continuation. The known non-fatal native-symbol
  warning for `libandroidx.graphics.path.so` remains.
- JVM/domain/core/data/app tests and Android instrumentation compilation passed
  after this continuation.
- `adb devices` still reports no attached emulator/device, so device execution
  of clipboard, auto-lock, biometric, and process-lifecycle tests remains
  pending.

## 17. Portable recovery-kit continuation (2026-10-04)

The recovery cryptographic boundary and first kit-creation ceremony are now
implemented. Restore activation remains deliberately separate.

### Implemented

- Added RFC 5869 HKDF-SHA-256 with bounded inputs and context separation.
- Added a 256-bit CSPRNG recovery key encoded as grouped RFC 4648 base32 with
  a two-byte checksum. The checksum detects typing errors but is not treated as
  authentication.
- Added a versioned `PCBK` portable backup container using AES-256-GCM for:
  - an encrypted backup-key capsule wrapped by the recovery-derived key;
  - an independently encrypted logical vault snapshot.
- The `.pcbak` container contains no raw recovery key, recovery-key display
  string, or local Android Keystore key.
- Added strict bounds, suite/version allowlisting, exact-length parsing, AAD
  binding, wrong-key rejection, tamper rejection, trailing-data rejection, and
  snapshot export tests.
- Added recovery-kit UI that prepares the encrypted backup, uses Android's
  `ACTION_CREATE_DOCUMENT` flow, shows the recovery key once, requires the user
  to confirm the separately stored key, and authenticates the encrypted backup
  before marking the kit complete.
- Added `BackupDocumentWriter` for user-selected SAF destinations. The app does
  not upload, synchronize, or choose a cloud provider.

### Deliberately still pending

- SAF open/import and restore preview.
- Existing-vault replacement confirmation and crash-safe generation activation.
- Recovery metadata for repeat/update kits and provider readback verification.
- Android device execution, Compose UI tests, failure injection, and an
  independent cryptographic/security review before release claims.

### Verification

- Core and data backup tests pass, including recovery-key round trips, HKDF
  context separation, full backup round trips, wrong-key/tamper/version/
  trailing-data rejection, and repository-to-backup integration.
- The first kit UI build verification did not establish SAF lifecycle correctness.
  Section 18 records the discovered picker/session issue, correction, and the
  subsequent passing app/debug/release verification. Device execution is pending.

## 18. Bounded backup import and authenticated preview (2026-10-04)

### Implemented continuation

- Added `BoundedBackupInput` and `BackupDocumentReader`: content-URI access,
  actual stream cap of 8,388,738 bytes, short/zero-read handling and cancellation
  callbacks. Filenames, MIME types and provider length metadata do not authorize
  a backup or determine allocation sizes.
- Added public framing inspection and typed unsupported-version/suite errors.
  The parser allowlists v1/suite 1 and requires the exact declared size.
- Added `BackupRestoreService`/`BackupVerifier`, independent of local Keystore
  and storage. Backup plus entered recovery key authenticate both capsule and
  complete snapshot; all records are validated before a count/at-most-20-title
  preview is returned. No passwords, usernames or notes are returned to the UI.
- Added `RestoreViewModel` and `BackupVerificationScreen`, reachable from first
  run, recovery-required state and authenticated Recovery. No local unlock or
  existing vault is required to verify a backup. There is no restore, replacement
  or activation action yet, and the UI says that explicitly.
- Wrong key and authenticated-encryption failure share one key-or-file-mismatch
  error. Unsupported framing, oversized input, malformed key encoding, provider
  read failures and authenticated-but-invalid account records have distinct
  presentation states. Errors do not include provider exception text or secrets.
- Activity stop cancels verification and clears entered key/preview immediately.
  Only selected encrypted bytes survive for re-entry; cancel/close clears those
  too. Generation checks reject late completions. Mutable key/plaintext buffers
  are cleared in `finally`; immutable JVM strings and provider/library copies
  cannot be reliably erased. A blocked provider read or synchronous crypto call
  may finish before cleanup runs; cancellation is not forced thread termination.
- Authenticated navigation now has an explicitly owned ViewModel store, cleared
  on graph disposal. Clipboard ownership cleanup also runs there. Compose saved
  state is masked above the graph AND inside sensitive NavHost destinations,
  because each navigation entry installs a child registry. The independent
  verification screen also has saving disabled. Runtime bundle/process-death
  tests are still pending.

### Picker lifecycle correction

The earlier export launcher was inside the authenticated graph. Android's file
picker stops the Activity; immediate background locking then removes that graph
and its launcher, preventing a reliable result handoff. Relaxing the lock rule
would leave the vault authorized while another Activity owns the screen.

The corrected flow is:

1. Register import/export launchers outside authenticated navigation.
2. Choose the export destination before generating a recovery key.
3. Retain only picker URI/request state in Activity-scoped
   `RecoveryDocumentsViewModel` while the local session is revoked.
4. After the picker returns, require fresh device authentication.
5. Encrypt, write using truncating `wt`, close, bounded-read back and compare the
   ciphertext; only then display the key once.
6. Confirm the separately recorded key by authenticating/validating that backup.

Cancellation reserves an outstanding picker until its late result is discarded;
launch failures release it for retry. URI handoff is one-shot and is not persisted
in `SavedStateHandle`; process death aborts the ceremony. A partial selected file
can remain after cancellation/provider failure and is never marked complete.
Successful readback does not prove that a provider finished cloud upload or that
an external copy will remain durable.

### Primitive/format compatibility and migration

- Replaced the in-house RFC 5869 implementation with a bounded Google Tink
  `1.18.0` HKDF-SHA-256 wrapper. Tink adoption is an implementation choice,
  not an independent audit of the app or its custom container.
- Preserved `.pcbak` magic `PCBK`, version `1`, suite `1`, AES-256-GCM keys/tags,
  header layout, salt/info/nonces and associated-data labels. HKDF info remains
  `PasskeyCompass.recovery-wrap.v1` plus the 16-byte epoch. No re-encryption or
  automatic migration is performed.
- Added RFC 5869 cases 1/3 and a frozen v1 empty-vault fixture generated
  independently with Node/OpenSSL. The fixture opens with the Tink-backed KDF,
  providing a cross-implementation compatibility regression boundary.
- Recovery-key entropy, checksum and base32 display are unchanged: 256 random
  bits, two-byte SHA-256 typing checksum, 11 groups of 5 characters. Input is
  capped at 128 characters; invalid symbols, checksum and non-zero base32 padding
  are rejected. Closed key material drops its display reference and clears its
  mutable secret, including failed decoder output.
- Snapshot UTF-8 now rejects malformed input and unpaired-surrogate encoding
  instead of silently replacing credential characters. Valid local-vault and v1
  backup snapshots remain compatible. Previously accepted malformed snapshots
  fail closed; earlier replacement-character data cannot be reconstructed by
  this change. No existing file is rewritten automatically.
- Snapshot output is capped during encoding, not after building an unbounded
  byte array. Mutable encoder buffers and snapshots rejected after session
  revocation are cleared.

### Verification

Run from `passkey-compass-android/` with the installed Homebrew JDK 17:

```sh
export JAVA_HOME="/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"
./gradlew :domain:test :core:test :data:testDebugUnitTest \
  :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin \
  :app:assembleDebug :app:assembleRelease --no-daemon
```

- Passed: `BUILD SUCCESSFUL in 4m 16s` (163 actionable tasks). An earlier combined
  invocation hit the harness's 120-second limit during dexing; this rerun used a
  longer timeout and completed. R8/minification and release lint-vital passed.
- Current XML reports: **70 JVM tests, zero failures/errors/skips** — domain 9,
  core 18, data 24, app 19. Unchanged tasks may be Gradle-up-to-date; the targeted
  core/data/app runs executed after implementation/test changes.
- Coverage includes cross-implementation v1 compatibility, RFC KDF vectors,
  context/capsule/snapshot tampering, stream caps/cancellation, invalid UTF-8,
  duplicate IDs, invalid records beyond the 20-title limit, Unicode fidelity,
  encoder limits, typed errors, one-shot key display, failed destination readback,
  wrong-key/no-preview behavior, buffer cleanup and stale picker/worker results.
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.
- Minified unsigned release APK:
  `app/build/outputs/apk/release/app-release-unsigned.apk`.
- Storage instrumentation fixture now creates its isolated private directory
  before initialization. Compilation passed; no device execution was performed.
- `adb devices` — no attached emulator/device. SAF provider behavior, biometric
  prompts, clipboard, Compose saved state and process-death behavior remain
  unverified on Android. No Compose UI tests have been added yet.
- The existing non-fatal `libandroidx.graphics.path.so` symbol-stripping warning
  remains. No production/security readiness claim is made by these checks.

### Exact next implementation slice

1. Design and test a staged new-generation restore with a fresh device-bound key
   envelope. Keep the existing vault active until validated durable activation;
   add explicit replacement confirmation and interruption/failure injection.
2. Add recovery epoch/exported revision/readiness metadata without retaining
   recoverable plaintext recovery keys. Define repeat/update-kit behavior.
3. Execute API 30+ device tests for picker stop/resume, provider failures, secure
   window/saved-state exclusion, biometric invalidation and process death; add
   meaningful Compose UI tests.
4. Complete independent crypto/security review, accessibility and the documented
   MASVS/MASTG work before release claims.

## 19. Staged restore activation and explicit replacement (2026-10-04)

The next phase continues the existing encrypted-file/Keystore architecture.
Protocol rationale is in `docs/architecture/ADR-002-staged-restore.md`. No portable
backup format or valid legacy vault file was rewritten as a migration.

### Restoring a verified backup

1. Verify the entire selected backup with its separately held key. Preview
   still returns only an account count and up to 20 titles, without mutation.
2. Select **Restore accounts on this phone**. The app captures the current local
   selection/configuration and asks for a phone authenticator.
3. Re-enter the recovery key: the previous preview did not retain it. Any existing
   vault, key-only setup, legacy marker or corrupt selector requires an explicit
   replacement acknowledgement. Accounts are replaced as a complete snapshot,
   not merged. The captured target is checked again before authorization/commit.
4. Authenticate a fresh Keystore wrapping operation via `BiometricPrompt`.
   `DeviceUnlockManager` generates a unique alias and a separate fresh random
   256-bit local vault key. The key is wrapped before disk access.
5. Stage encrypted snapshot/envelope files, validate/read back them and perform
   required durability syncs before switching the active generation.
6. Completion records no unlocked session: **Go to unlock** requires a fresh
   device prompt. Resume/close re-inspects durable selection, including when a
   backgrounded commit finished but its UI callback was discarded.

`RestoreViewModel` re-authenticates/validates the full backup again before handing
owned plaintext bytes to `DeviceVaultRestorer`. The platform boundary owns those
bytes until its worker finishes and clears them in `finally`; the ViewModel never
receives the new local key. Wrong recovery input cannot start the phone-restore
operation. Double taps and stale callbacks cannot publish another completion.

### Storage and commit boundary

- Legacy selection remains the root `vault.snapshot.v1` and
  `device-vault-key-envelope.v1`, using `passkey_compass_device_unlock_v1`.
- Each restore allocates `vault-generations/<32-lowercase-hex-id>/` with its own
  encrypted snapshot/envelope. Its Keystore alias is
  `passkey_compass_restore_<id>_v1`; no old alias is reused or overwritten.
- `active-vault-generation.v1` contains exactly 37 bytes: `PCGP`, version `1`,
  and the ASCII identifier. IDs originate inside the app, never from backup
  records or navigation input. The selector is private metadata, not an
  authenticated portable format or an anti-rollback guarantee.
- Invalid/appended/traversal/symlink selectors fail closed. Missing selected
  generation files/keys are recovery-required; there is no fallback scan or
  silent selection of an old vault. Unreferenced stages are ignored at startup.
- Staging writes/fsyncs encrypted files, reads back the envelope, fully validates
  the encrypted snapshot, then fsyncs the generation and its parent directory.
  A stage capability records the envelope digest; activation rechecks it and
  validates the snapshot again so changed staging cannot be published.
- Commit writes/fsyncs a selector temporary file, uses `ATOMIC_MOVE` with no
  non-atomic fallback, then fsyncs the root. Android directory descriptors use
  public `Os.open`/`fstat`/`fsync`; bounded small-file reads support API 30 without
  Java-9 `readNBytes`/`readAllBytes` calls or extra desugaring dependencies.
- Session revocation is ordered against the publication block. Before commit,
  cancellation leaves old selection intact. A commit that already started may
  finish as backgrounding/cancel begins. Rename/fsync uncertainty has its own
  error; both candidate and old files/keys are retained and the UI asks for
  restart/unlock verification rather than promising unchanged selection.
- Old generations/root files and their Keystore aliases are retained after
  success. There is no automatic rollback UI or cleanup policy. This prevents
  deletion before a durable new generation exists but needs explicit future
  storage-retention/privacy policy and failure-tested cleanup.

### Lifecycle and compatibility

- Backgrounding cancels recovery decryption and phone authorization, clears
  entered key, preview, replacement acknowledgement and target, and revokes the
  attempt session. Worker-owned plaintext is cleared when the operation returns;
  synchronous provider/crypto work cannot be forcibly interrupted safely.
- A retained Activity ViewModel drops its platform restorer on stop and rebinds
  the current Activity manager on start. Rotation does not reuse a destroyed
  Activity for a new authentication prompt or carry replacement authorization.
- `AuthenticationViewModel.refreshAccess` reconciles selected storage on resume;
  it never grants access. `onVaultRestored` records a configured but locked vault.
- Valid legacy storage remains usable without a restore. A restored generation
  transparently supplies the repository path, key alias and envelope path.
- `.pcbak` v1, recovery-key entropy/encoding and local snapshot/envelope formats
  are unchanged. Snapshot IDs, passwords, notes and timestamps are preserved.
- The chosen phone method controls the restore prompt and in-memory preferred
  method. Like the existing key policy, the new Keystore key allows both strong
  biometric and device credential authentication. Durable method preference/
  key-policy migration remains pending; do not claim biometric-only enforcement.
- Process death discards the ceremony and mutable key state. Staged files/aliases
  may remain orphaned; they are neither selected nor automatically deleted.
  Real filesystem/hardware corruption can still require a user-held backup.

### Verification

From `passkey-compass-android/`, using Homebrew JDK 17:

```sh
export JAVA_HOME="/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"
./gradlew :domain:test :core:test :data:testDebugUnitTest \
  :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin \
  :app:assembleDebug :app:assembleRelease :app:lintDebug --no-daemon
```

- Passed: `BUILD SUCCESSFUL in 6m 49s`, 188 actionable tasks. The earlier full
  restore build also passed in 4m 43s before final API-30 read/close reconciliation
  refinements. Final debug/minified unsigned release APKs include those changes.
- **93 JVM tests, zero failures/errors/skips**: domain 9, core 18, data 37,
  app 29. Unchanged module tests were Gradle-up-to-date; changed data/app tests
  executed in the final combined run.
- Added 12 generation-storage tests: fresh-key separation, legacy retention,
  first restore, abandoned-stage exclusion, explicit replacement, changed target,
  interruption at all six checkpoints, directory-fsync failure/uncertainty,
  revocation, corrupt/traversal/appended/dangling selectors, staged tampering and
  sync order. Tests use real temporary files/atomic moves and an injected sync
  boundary; they do not emulate an Android power loss or Keystore persistence.
- Added 8 activation ViewModel tests and 2 auth reconciliation tests, plus
  authenticated restore-snapshot coverage. They verify key re-entry, acknowledgement,
  no device invocation on wrong key, cancelled/stale/duplicate callbacks,
  foreground-only restore, Activity rebinding, late plaintext cleanup and uncertain
  activation presentation. Platform authorization is faked only in unit tests.
- Added `RestoreGenerationInstrumentedTest` using Android directory fsync and
  generation selection with synthetic envelope framing. Both instrumentation
  targets compile; actual Keystore prompts are not tested by that storage fixture.
- Debug lint: **0 errors, 17 warnings**. Report:
  `app/build/reports/lint-results-debug.html`. Warnings concern existing empty
  super calls, target/tool/dependency versions, orientation, resource/Compose
  conventions and similar hygiene; none were suppressed to pass this phase.
- Artifacts: `app/build/outputs/apk/debug/app-debug.apk` and
  `app/build/outputs/apk/release/app-release-unsigned.apk`.
- `adb devices` reports no attached emulator/device. API-30+ phone auth,
  directory-fsync behavior, restore interruption/process death/power loss, SAF,
  secure saved state and accessibility remain device verification work. An
  independently reviewed production/security readiness claim has not been made.

### Exact next implementation slice

1. Add exported revision, recovery epoch/readiness and repeat/update-kit metadata
   without retaining recoverable plaintext recovery keys.
2. Specify and failure-test retained/orphan generation and Keystore-key cleanup;
   define any deliberate rollback/recovery path instead of scanning directories.
3. Execute the compiled storage tests and full restore/unlock/cancel/process-death
   flows on API 30+ devices. Add Compose UI and real Keystore/prompt tests.
4. Complete accessibility/release hardening, durable unlock-policy decisions,
   independent security review and MASVS/MASTG validation.

## 20. Interrupted readiness/retention phase resumed (2026-10-04)

### Exact stopping point found

Source inspection found more work than section 19 documented: `RecoveryMetadataStore`,
revision-bound export receipts, Recovery coverage UI, `VaultCleanupController`,
`AndroidVaultKeyAliases`, Settings maintenance UI and their tests were already
implemented, matching ADR-003. The initial build passed 117 JVM tests, debug and
minified release builds, instrumentation compilation and lint (0 errors, 18 warnings).
There was no current compiler/build break to repair. The interruption left the
readiness/retention checkpoint undocumented, with further correctness work needed.

The production architecture remains native Kotlin/Compose with `app`, `core`,
`data` and `domain`. Persistence is an encrypted private snapshot, not Room or a
browser database. Existing Keystore, authentication, crypto formats and UI remain
the basis for continuation.

### Checked-kit readiness and repeat-kit behavior

- The opaque revision is SHA-256 of the authenticated encrypted local snapshot,
  captured together with its logical export under the repository lock. It is not
  a credential hash or monotonically increasing edit counter.
- After successful SAF write/readback and separately entered key authentication,
  `recovery-check.v1` records the exported revision, public recovery epoch,
  encrypted-backup digest, timestamp, kit sequence and account count under local
  AEAD protection. It stores no provider URI or recovery secret.
- Missing metadata means not checked; a changed encrypted revision means stale;
  unreadable metadata means unavailable. A new authenticated kit can repair it.
  A restored generation starts without a local check record.
- Every kit generates a new random recovery key, backup key and epoch. Earlier
  backup/key pairs remain valid for their earlier snapshots. Same-key incremental
  export is not implemented; “update kit” creates a complete new pair.
- Metadata persistence failure does not invalidate the already verified exported
  kit. UI warns and does not publish a successful readiness result for that attempt.
  A renamed record may be readable after an uncertain fsync; this is not evidence
  of power-loss durability. Reconfirmation retries directory sync, including the
  idempotent same-receipt path, and cleanup settles directory durability first.

### Explicit retained-storage removal

- Settings presents a reviewed inventory and requires explicit confirmation from
  an authorized session with a checked kit covering the current vault.
- Cleanup validates the selected snapshot, authenticated-envelope proof, metadata,
  selector and inventory. Selection/revision/inventory changes abort removal.
- Only recognized inactive generation files, matching obsolete restore aliases,
  inactive legacy files/alias and recognized unselected selector temporaries are
  eligible. Active storage/key, unknown contents, symlinks and unrelated aliases
  are preserved. No directory scan chooses a generation and no automatic rollback
  or startup cleanup is added.
- Each removal group is ordered against session revocation. Obsolete keys are
  removed first; a key deletion failure preserves files. Checked one-level file
  deletion and directory sync report partial progress for fresh review/retry.
  Started groups may finish during cancellation. Physical flash erasure and
  deletion of user-held backups are not claimed.

### Correctness fixes completed in this continuation

1. **Vault write durability:** previously, account writes fsynced their temporary
   file but omitted directory fsync and permitted a non-atomic fallback. They now
   require atomic replacement plus directory sync before success. Initialization
   preserves complete uncertain candidates; the first-run key-envelope move also
   requires atomic publication and directory sync. Account failure messages no
   longer promise unchanged data after an uncertain write.
2. **Cancellation before readiness publication:** a regression test proved that
   cancelling during synchronous verification still recorded a checked kit. The
   ViewModel, tracker and metadata commit now recheck cancellation after crypto
   and immediately before publication. Cancellation propagates instead of being
   converted into a metadata warning. An already-started publication may finish.
3. **Metadata fsync retry:** reconfirmation of the same receipt now syncs the
   directory before returning success, without incrementing the kit sequence.
4. Corrected obsolete account-detail copy that still said clipboard support was
   pending, and marked the old extraction/audit reports as historical.

These changes do not change AES-GCM/HKDF behavior, key encodings, valid `.pcbak` v1,
snapshot/envelope formats, aliases or generation selector formats. No existing
credential data is rewritten automatically and no migration is required. A
previously lost unsynced write cannot be reconstructed by this fix; recovery still
uses the user's last usable exported snapshot. Non-atomic filesystems now fail
the write instead of weakening the publication requirement. See ADR-004.

### Verification

With the installed Homebrew JDK 17, from `passkey-compass-android/`:

```sh
./gradlew :domain:test :core:test :data:testDebugUnitTest \
  :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin \
  :app:assembleDebug :app:assembleRelease :app:lintDebug --no-daemon
```

- Final combined build: **BUILD SUCCESSFUL in 4m 43s**, 188 actionable tasks.
- **129 JVM tests, zero failures/errors/skips**: domain 9, core 18, data 64,
  app 38. Unchanged tests were Gradle-up-to-date; changed suites ran after edits.
- Twelve additional JVM tests cover all three local-write checkpoints, directory
  sync failure, revoked publication, uncertain initialization, truthful editor
  save/delete errors, cancelled synchronous confirmation, cancellation immediately
  before metadata rename, idempotent fsync retry, every cleanup checkpoint and
  changed selection after inventory review.
- Added `RecoveryReadinessInstrumentedTest` covering restore → checked kit →
  reopen → explicit cleanup → stale-on-edit using Android files/atomic moves/
  directory sync. All three storage instrumentation fixtures compile. Their
  envelopes/aliases are synthetic; they do not test real phone/Keystore prompts.
- Debug lint: **0 errors, 18 warnings**. Existing hygiene/dependency/version/
  orientation/resource warnings remain; none were suppressed for this phase.
- APKs: `app/build/outputs/apk/debug/app-debug.apk` and
  `app/build/outputs/apk/release/app-release-unsigned.apk`.
- `adb devices` reports no attached emulator/device. Instrumentation execution,
  hardware/Keystore durability and real power-loss behavior are still unverified.

### Completion estimate at the section 20 checkpoint (historical)

**Approximately 65–70% of the planned application implementation is complete,
with 30–35% remaining**, based on the inspected source, implemented flows and
verification recorded above. This qualitative planning estimate supersedes the
historical completion estimates in section 13; it is not a measured percentage
of accepted requirements, code coverage, security assurance or release readiness.

The implemented scope includes the native foundation/navigation, encrypted vault
CRUD/search, password generator, reveal/copy, lock/auto-lock, Keystore-backed
authentication, encrypted backup/key ceremony, authenticated preview/staged
restore, recovery-readiness tracking and explicit retained-storage cleanup.

The remaining scope includes sample-only practice recovery, fuller passkey
guidance, durable unlock-method preference/policy, device and Compose UI tests,
accessibility/responsive-layout validation, independent security review and Play
Store preparation. Baseline/refined study mode also remains incomplete because
the original wording/export is missing. The prioritized actions are listed below.

**The app is not ready for public release.** Passing 129 JVM tests and building
debug/minified release APKs does not replace real-device recovery/authentication
testing or independent cryptographic/security review. Much of the remaining work
has high correctness/security impact; revise this estimate as acceptance evidence
and missing study material become available.

### Next steps at the section 20 checkpoint (superseded by section 21)

1. Implement the native **sample-only practice recovery** flow. Isolate synthetic
   accounts and its kit from local vault storage, checked-kit metadata and restore
   activation; tutorial completion must never mark the user's real kit ready.
2. Run the compiled tests on API 30+ and add meaningful Compose UI and real
   Keystore/prompt coverage for setup/unlock, picker stop/resume, cancel, secure
   saved-state exclusion, clipboard, key invalidation and process death. Test real
   provider failures and storage/durability behavior.
3. Complete durable unlock-method preference/key-policy decisions: current keys
   still accept both strong biometric and device credentials, and the chosen
   method is a prompt preference, not biometric-only enforcement.
4. Expand passkey educational guidance and finish large-text/TalkBack/IME/insets/
   responsive layout validation while preserving the Figma visual language.
5. Baseline/refined study mode still requires the absent source wording/export.
   Do not invent or label the existing companion as this study mode.
6. Complete independent review of the custom container/key hierarchy and storage
   protocols, MASVS/MASTG evidence, Android-backup/device-loss tests, release
   signing/manifest/dependency/license/Play preparation. The APK remains an unsigned
    release verification artifact, not a production-ready release.

## 21. P10 — Isolated sample-only practice recovery (2026-10-04)

**Status: Completed for implementation/JVM/build scope. Android UI/device execution remains pending in P11.**

### Implemented flow

Open **Recovery → Try sample recovery** from an unlocked vault:

1. Read the distinction between phone authentication and cross-phone recovery.
2. Prepare `Practice-backup.pcbak`, containing two fixed fake tutorial accounts.
   This is supplied in memory: no file is saved, imported or selected through SAF.
3. Note the fresh sample key, shown once for the choose-file step. It uses the
   existing native encoding: 11 groups of 5 base32 characters, not the old demo's
   12-word phrase. Selecting the supplied sample drops the generated display.
4. Enter the separately noted sample key. The real v1 container/KDF/AEAD and
   snapshot validator authenticate the entire sample before displaying two titles.
5. Review the fake account titles and finish the walkthrough. Completion explicitly
   does not create, update, verify, restore or replace the user's actual kit/vault.

Wrong-format key, key-or-file mismatch, malformed sample framing and preparation/
verification failures produce bounded generic messages without partial preview.
Only sample material should be entered; there is no clipboard-copy action.
The reference's choose-file → enter-key → check-accounts hierarchy and existing
soft-green components are preserved. Its simulated computer destination is replaced
by an honest in-memory-sample label, and review is a read-only title summary.

### Isolation and lifetime

- `data/backup/practice/SamplePracticeBackup.kt` accepts no records, repository,
  path, provider, session or context. It encodes only its two fixed synthetic
  accounts, encrypts them with a fresh key/epoch, and clears mutable working data.
- `SamplePracticeKit` owns only encrypted sample bytes and a one-shot display;
  `PracticeRecoveryViewModel` receives a sample source and read-only `BackupVerifier`.
  Its production factory never receives a document adapter, `RecoveryKitTracker`,
  local repository/session or `DeviceVaultRestorer`.
- Generated key display is transferred once and not retained for comparison.
  Input leaves observable state before verification; decoded key/working buffers
  are cleared in `finally`. Sample ciphertext is cleared after successful preview
  and on close. Managed-runtime strings/copies cannot be guaranteed erased.
- Single-flight steps prevent skipped authorization/double taps. Generation checks
  and coroutine cancellation reject late source/verifier results and release
  returned ownership after cancellation. A started synchronous crypto operation
  may return before its owned buffers can be cleared.
- The hosting Activity already uses `FLAG_SECURE`; the practice NavHost entry
  also has saved-state registration disabled. Screen stop/destroy, disposal and
  ViewModel-store clearing reset the entire walkthrough. Recreation starts at Intro.
- No practice-completion flag is persisted and no practice action updates real
  checked-kit metadata. Production backup/vault/Keystore formats and policy are
  unchanged; no migration is required. See ADR-005.

### Verification and execution history

From `passkey-compass-android/`, with Homebrew JDK 17:

```sh
./gradlew :domain:test :core:test :data:testDebugUnitTest \
  :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin \
  :app:assembleDebugAndroidTest :app:assembleDebug \
  :app:assembleRelease :app:lintDebug --no-daemon
```

- Passed: **BUILD SUCCESSFUL in 5m 6s**, 212 actionable tasks.
- **142 JVM tests**, zero failures/errors/skips: domain 9, core 18, data 68,
  app 47. The 13 new practice tests executed in focused checks; unchanged tasks
  were Gradle-up-to-date in the final combined verification.
- Four data tests exercise real v1 sample encryption, fixed synthetic content,
  independent keys/epochs, wrong-key/tamper/truncation rejection and ownership cleanup.
- Nine app tests cover step gating/double taps, invalid/wrong keys, bad framing,
  cancelled/late work, input/key cleanup, navigation-store clearing and fresh models.
  An integration test authenticates an existing synthetic vault's real-kit record,
  runs successful/failed/cancelled practice, and checks unchanged vault ciphertext,
  records, directory inventory and readiness bytes/status.
- Added two `PracticeRecoveryScreenTest` cases using the installed Compose v2 test
  host: full sample wizard/error/preview/completion messaging, and leave/input/buffer
  cleanup. These and the three storage fixtures compile; the Android test APK packages.
  They have **not run** because no emulator/device is attached.
- The initial focused command failed at UI-test Kotlin compilation (invalid member
  assertion imports/missing semantics extension); fixed imports and AutoMirrored
  icons, then repeated focused verification successfully in 38s. The final build
  includes the subsequent v2 test-host migration. See `WORK_PROGRESS.md` for exact
  commands and the preserved failure record.
- Debug/minified unsigned release APKs pass. Debug lint: **0 errors, 18 warnings**;
  no new practice-code warnings. The known non-fatal native-symbol stripping warning
  for `libandroidx.graphics.path.so` remains.
- Readback of the merged release manifest confirms no Compose test-host activity
  or INTERNET permission. Test dependencies are BOM-aligned test/debug dependencies;
  runtime dependencies and backup exclusions are unchanged.
- Artifacts: `app/build/outputs/apk/debug/app-debug.apk`,
  `app/build/outputs/apk/release/app-release-unsigned.apk`, and
  `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`.

### Remaining work at the section 21 checkpoint (superseded by section 22)

The qualitative implementation-scope estimate remains approximately **65–70%
complete / 30–35% remaining**; it is not a release/security score or an automatic
percentage increment per phase. Practice recovery is now implemented; the main
remaining scope is platform/UI validation, durable unlock policy, fuller guidance,
accessibility and independent security/release work. Original study wording is
still missing. The app is not ready for public release.

1. **P11:** Attach/start an API-30+ emulator/device, check `adb devices`, and execute
   `./gradlew :app:connectedDebugAndroidTest --no-daemon`. Exercise the practice
   UI/stop/back/lock/large-text/IME behavior and extend real Keystore, SAF,
   clipboard, saved-state, key-invalidation and process-death coverage. Test
   storage/device-loss/durability behavior; compilation is not device execution.
2. **P12:** Decide/implement durable unlock preference and any authorized key-policy
   migration. Current prompt preference still does not enforce biometric-only keys.
3. **P13:** Expand neutral passkey guidance and finish TalkBack/large-text/touch-target/
   responsive/insets validation while preserving the Figma visual language.
4. **P14:** Obtain the missing original baseline/refined wording/export before study mode.
5. **P15:** Complete independent crypto/storage review, MASVS/MASTG and recovery/
    Android-backup evidence, signing, manifest/dependency/license and Play preparation.

## 22. P11/P12 — Executed Android coverage and durable preferred prompt (2026-10-05)

**P12: Completed for implementation/JVM/build/Android metadata and compatible
key-policy verification scope. P11: selected 16-case emulator scope Completed;
positive real credential journey and wider hardware scope remain Blocked/pending.**

### Durable preference and security behavior

- Added `data/vault/UnlockPreferenceStore.kt`: exactly six private non-secret bytes
  (`PCUP`, version 1, method byte), alongside each generation's snapshot/envelope.
  Reads are bounded; absent/unreadable/symlinked/invalid/trailing metadata uses the
  existing biometric-prompt default. Metadata never authorizes a vault session.
- `LocalVaultStorage.rememberUnlockMethod` requires active current-binding envelope
  proof and orders publication against selection change/session revocation. Writes
  fsync a unique temporary file, atomically replace with no fallback and sync the
  containing directory. Post-rename failure may expose a value, so it is not
  acknowledged as remembered; valid unlock continues with a Settings notice.
- `CHANGE_PREFERENCE` performs fresh platform authentication, existing-envelope
  unwrapping and full snapshot validation. Setup/change remembers a choice; a
  one-off alternative unlock does not silently replace it. Startup/resume reloads
  prompt metadata while authorization remains locked/in-memory only.
- Restore writes/fsyncs chosen preference before syncing the unselected generation
  and publishing its pointer. Lost/cancelled UI callbacks reconcile whichever
  complete generation is actually selected. Recognized inactive preference files
  and generation temporary files participate in explicit eligible cleanup.
- Setup, Settings and restore explain strong-biometric/device-credential fallback.
  `DeviceUnlockKeyPolicy` centralizes the unchanged randomized AES-256-GCM,
  per-operation authentication parameters accepting strong biometric OR device
  credential. Enrollment invalidation is not claimed as guaranteed for dual-auth
  keys. No aliases, existing envelope/snapshot/backup formats or keys are migrated.
- Decision/limitations: `architecture/ADR-006-durable-unlock-preference.md`.

### What actually executed on Android

On isolated `PasskeyCompass_P11`, API 37 / Android 17, ARM64:

- 3 existing storage cases: encrypted CRUD, durable generation activation/legacy
  retention, checked-kit reopening and eligible cleanup (synthetic envelopes).
- 4 new ContentResolver/descriptor cases: truncating write/readback, denied provider
  and non-content URI rejection, changed readback and cancellation before access.
  The provider is in-process synthetic; this is not external SAF-picker/OEM proof.
- 3 real Activity/platform cases: FLAG_SECURE, stop/session revocation, cancelled
  late authorization closure and sensitive clipboard/ownership/replacement handling.
  Authorization is fake in lifecycle tests; those tests never open/write a vault.
- 3 practice Compose cases: authentication-before-preview/completion wording,
  leave/input/sample-byte cleanup and recreation without saved input. The third
  uses composition saved-state recreation, not an OS process kill or real NavHost
  credential-bundle audit.
- 1 durable prompt metadata/generation-selection case with Android directory sync.
- 2 key-policy cases: Android parameter contract and an actual non-exportable
  Keystore key rejecting an unauthenticated operation. A test screen lock was
  configured only on the isolated emulator; no credential value is documented.

Initial Espresso 3.5.0 input injection failed on removed API-37 methods; pinning
test-only Espresso 3.7.0 resolved it. Launcher/System UI ANR dialogs caused early
clipboard focus failures; lowering emulator rendering to 540×1200/210dpi and
rebooting resolved that focus blocker. These failures and a harness timeout remain
recorded in WORK_PROGRESS.md.

### Demonstrated P11 blocker — positive credential authorization

`DeviceUnlockInstrumentedTest.realCredentialPromptRestoresUnlocksAndRemembersWithoutReplacingItsKey`
is an explicitly selected disposable-emulator-only journey with a supplied synthetic
credential, unique aliases and an isolated private vault containing sample accounts.
It attempts real restore wrapping, unlock, authorized preference change and missing-
key recovery behavior; those later stages have **not** passed.

The system prompt is present but excluded from accessibility on this image; the
fixture now checks focused shell window metadata and input readiness. After system
PIN authentication succeeds, wrapping `Cipher.doFinal` throws IllegalBlockSizeException
caused by KeyStoreException with numeric code 2 (`ERROR_USER_AUTHENTICATION_REQUIRED`).
Restore fails closed with AUTHENTICATION; no usable session/selected restored vault
is claimed. The cause has not been attributed to the OS, AndroidX or app: compare a
stable API-30–36 emulator and a physical test phone. Authentication requirements
must not be weakened to turn this into a passing test.

Temporary error-code/type diagnostics were removed before final verification.
The opt-in regression is annotated `RequiresDisposableCredential` and excluded
from default Gradle runner selection; direct adb selection still runs/fails it.
It is not counted among the 16 passing cases. An earlier default assumption was
serialized as a failure by AGP despite Gradle success; explicit selection now gives
an unambiguous 16-test report without erasing the separate real failure.

### Verification

Using Homebrew JDK 17, from `passkey-compass-android/`:

```sh
./gradlew :domain:test :core:test :data:testDebugUnitTest \
  :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin \
  :app:assembleDebugAndroidTest :app:assembleDebug :app:assembleRelease \
  :app:lintDebug :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.timeout_msec=120000 \
  --max-workers=2 --no-daemon
```

- Combined build: `BUILD SUCCESSFUL in 10m 22s`, 213 actionable tasks. New JVM
  suites ran in focused checks; unchanged tasks were up-to-date in the combined run.
- Actual suite-header readback: **153 JVM tests**, zero failures/errors/skips —
  domain 9, core 18, data 74, app 52. Ten new regressions cover metadata, byte
  preservation, invalid/bounded defaults, unauthorized/revoked/stale selection,
  restore selection, fsync uncertainty/retry and preferred/fallback auth state.
  The earlier app total was one low; current counts supersede that historical count.
- After explicit runner filtering, repeated
  `./gradlew :data:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:connectedDebugAndroidTest :app:lintDebug -Pandroid.testInstrumentationRunnerArguments.timeout_msec=120000 --max-workers=2 --no-daemon`
  passed in **3m 58s**, 124 actionable tasks: **16 executed Android tests, zero
  failures/errors/skips**. The opt-in credential failure is separate, as above.
- Debug/minified unsigned release/test APKs packaged. Debug lint: **0 errors,
  19 warnings**; added warning concerns test-only UI Automator version. Release
  manifest readback retains backup exclusions and excludes test hosts/INTERNET.
- Artifacts remain `app/build/outputs/apk/debug/app-debug.apk`,
  `app/build/outputs/apk/release/app-release-unsigned.apk`,
  `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`.

### Exact resume actions

1. **P11 blocker:** provision a stable API-30–36 disposable emulator with synthetic
   screen lock, compile/install and run the opt-in journey directly:
   `adb -s <test-emulator> shell am instrument -w -r -e class com.passkeycompass.security.DeviceUnlockInstrumentedTest#realCredentialPromptRestoresUnlocksAndRemembersWithoutReplacingItsKey -e syntheticCredentialPin <synthetic-test-pin> -e timeout_msec 120000 com.passkeycompass.debug.test/androidx.test.runner.AndroidJUnitRunner`.
   Compare returned crypto-operation authorization/provider behavior and fix the
   demonstrated cause. Manually exercise the same flow on a physical test phone;
   the automatic credential-input fixture intentionally rejects physical devices.
2. Extend P11 to real setup/biometric enrollment/invalidation, external SAF picker
   stop/resume/provider failures, complete sensitive NavHost/bundle/process-death
   checks, device loss/power loss and API/OEM coverage. Existing selected tests do
   not establish these properties.
3. **P13:** fuller neutral passkey guidance, TalkBack/large text/IME/insets/touch
   targets/responsive validation, preserving the Figma visual language.
4. **P14:** obtain original baseline/refined study wording/export.
5. **P15:** independent crypto/storage review, MASVS/MASTG/recovery/Android-backup
   evidence and signing/manifest/dependency/license/Play preparation.

Implementation scope estimate remains approximately 65–70% / 30–35%; it is not a
coverage/security/release score. The observed authentication blocker remains part
of the release-blocking platform work.

## 23. P13/P15 — Guidance, accessible layouts and local release preparation (2026-10-05)

**Historical checkpoint:** authentication failure/cause/resume actions are superseded
by section 24. The build/public-layout/release preparation evidence below remains
historical evidence for its stated source/artifacts; preserve prior failures and hashes.

**Completed for stated implementation/automated/public-smoke and local engineering
preparation scope. P11 positive credential, P14 source and external P15 requirements
remain Blocked; manual TalkBack/full sensitive graph/IME/device evidence remains pending.**

### Stable/native comparison retains the real authentication blocker

- Provisioned isolated API35 AOSP ARM64 r02 comparison with repository-checksum
  verification; current device `emulator-5556`, 540×1200/210dpi, 2048MB/2 cores.
  Existing user AVDs were not changed; earlier isolated API37 was stopped for resources.
- Corrected the optional fixture's emulator model-name assumption to hardware
  `ranchu`/`goldfish`; physical phones remain excluded from automatic credential input.
- Real credential restore still returned AUTHENTICATION on API35. A combined prompt-
  flag experiment also failed and was reverted. Production policy stays per-operation
  randomized AES-256-GCM with strong biometric OR device credential.
- Added annotated `frameworkCredentialCryptoBindingComparison`: unique synthetic key,
  native framework prompt, no AndroidX/vault/storage/restore dependency. Prompt success
  was followed by IllegalBlockSizeException/KeyStoreException on API35. This places
  the reproduction below restore/storage but does **not** establish the precise cause.
- Both optional positive cases are excluded from the selected default suite and remain
  failing when opted in. No successful real restore/unlock/change/missing-key journey
  or authentication-policy weakening is claimed. Physical comparison is the next step.

### P13 implementation and executed scope

- Expanded provider-neutral Passkeys content on service/provider ownership, key pairs,
  another-device planning and distinct passkey/local-unlock/backup-recovery roles.
  Official Google/Apple/Microsoft Learn pages open only explicitly; launch failure is
  visible and browser departure locks the vault. No app network permission was added.
- Centered max-840dp layout, adaptive/scrollable Welcome, locked/recovery-required
  screens, orientation support, single-scroll vault list, generator scroll, IME padding
  and removed duplicate shell insets preserve the soft-green/Geist reference language.
- Heading/live-region, selected radio/group and single ≥48dp checkbox targets improve
  semantic accessibility; slider announces password length and notes wrap with weighted
  content. Four actual Compose cases pass at double text size/320×300dp constraints.
- WCAG AA text/button/error/warning palette contrast JVM case passes. This is palette
  evidence, not complete accessibility certification.
- Real public MainActivity/notice entry cold-launched successfully. UIAutomator smoke
  readback confirmed public actions and offline notices in portrait at default text
  and landscape with system font scale 2.0; original 1.0/free rotation restored. No real
  credentials/vault used. This does not establish TalkBack, tablet/full authenticated
  graph/editor/IME behavior or physical-device rendering.

### P15 local preparation and security behavior

- Public **Privacy and open-source notices** from Welcome/Settings displays packaged
  local storage/provider/recovery/clipboard/deletion explanation, Geist OFL, Apache
  2.0, pinned Protocol Buffers BSD and generated runtime notices. Lazy paragraphs
  bound active layout work. Publisher identity/contact/hosted policy are unsupplied.
- `:app:exportReleaseInventory` generates 131 resolved runtime component records,
  excluding local/test/debug modules, with direct/inherited POM-license provenance.
  At most five parents are followed; zero missing metadata at this checkpoint.
  Archive NOTICE/LICENSE text is retained/deduplicated with original attribution paths.
  This is not a vulnerability scan, certified SBOM or complete legal determination.
- Release R8 and resource shrinking enabled. Default outputs remain unsigned; optional
  `PC_RELEASE_STORE_FILE`, `PC_RELEASE_STORE_PASSWORD`, `PC_RELEASE_KEY_ALIAS`,
  `PC_RELEASE_KEY_PASSWORD` must all be provided externally. Partial configuration
  fails without exposing values; no production key/debug signing fallback was created.
  Optional `compassVersionCode`/`compassVersionName` preserve foundation defaults.
- Manifest denies cleartext explicitly, excludes Android backup/transfer data and has
  only expected biometric/signature-self permission usage; no INTERNET/test host.
- `tools/verify_release.py` decodes packaged manifest/resources, verifies notice and
  inventory assets, reviewed exports, IME/orientation, 16 KB native zip/ELF alignment,
  artifact hashes and optional APK signature requirement. AAB check is structural/
  assets/ELF only; delivery APK/bundletool/signing/runtime evidence is still required.
- Preparation/handoff: `RELEASE_PREPARATION.md`, `SECURITY_EVIDENCE.md`. They map
  existing boundaries to MASVS-oriented evidence and explicitly list missing reviewer,
  device/recovery/publisher/Play requirements. No independent human assessment occurred.

### Exact checks and results

Using installed JDK 17 from `passkey-compass-android/`:

```sh
./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest \
  :app:compileDebugAndroidTestKotlin :app:assembleDebugAndroidTest :app:assembleDebug \
  :app:assembleRelease :app:bundleRelease :app:lintDebug :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.timeout_msec=120000 \
  --max-workers=2 --no-daemon
python3 tools/verify_release.py \
  --build-tools "/Users/harshkumar/Library/Android/sdk/build-tools/36.0.0" \
  --bundle app/build/outputs/bundle/release/app-release.aab
```

- `BUILD SUCCESSFUL in 7m 38s`, 222 actionable tasks (61 executed/161 up-to-date).
  Changed app tests reran; unchanged domain/core/data tests were up-to-date.
- **154 JVM cases**, zero failures/errors/skips: domain 9/core 18/data 74/app 53.
- **20 executed selected Android cases**, zero failures/errors/skips on API35:
  previous 16 adapter/storage/platform/practice/key-policy cases plus four guidance
  cases. Report: `app/build/outputs/androidTest-results/connected/debug/TEST-PasskeyCompass_API35(AVD) - 15.xml`.
- Debug/test APK, minified/resource-shrunk unsigned APK and unsigned AAB passed.
  Debug lint **0 errors / 16 warnings**; no warning suppression or dependency upgrades.
- Packaged verifier PASS: all expected policies/assets, 131 licensed-metadata runtime
  components and four ABI native libraries (load alignment 16384); APK signature
  verified **false**, matching unsigned default. Evidence:
  `app/build/reports/release-verification.json`.
- Expected negative checks: `--require-signed` rejected the unsigned APK with exit 1
  using separate `unsigned-rejection.json` report target; partial signing environment
  failed configuration in 13s with value-free all-four-variables error. No signing
  credentials were supplied. Full exact commands/failure history are in WORK_PROGRESS.
- Earlier inventory API/configuration failures were corrected: Variant Sources API
  replaced disallowed SourceSet Provider; external ArtifactView replaced ambiguous
  local-module legacy resolution. They are retained in WORK_PROGRESS, not current blockers.

Artifacts at this checkpoint (generated and removed by `clean`):

- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`
- `app/build/outputs/apk/release/app-release-unsigned.apk` — 4,872,189 bytes;
  SHA-256 `47a2a6bc590052456150e077847a607d7365a9402a981b00c47e377e1ef15ad6`.
- `app/build/outputs/bundle/release/app-release.aab` — 6,125,121 bytes;
  SHA-256 `31f0771f7b569966581867a345ff69167e1a0b83cb895afc0ff4455787fa9cff`.
- Runtime inventory/notices: `app/build/generated/release-notices/`; reports/mapping
  in module build outputs. No application source changed after combined checks;
  subsequent checkpoint edits are Markdown only.

### Exact next resume work

1. **P11:** Manually reproduce native and app credential crypto on a physical API30+
   synthetic test phone, identify the actual cause and remediate without weakening
   authorization. Both API35/API37 emulator reproductions fail; later journey stages
   have not passed. Default suites must retain explicit qualified scope.
2. Execute hardware biometric/enrollment/invalidation, real external SAF provider/
   picker lifecycle, full sensitive saved-state/OS process death, power-loss/device-loss
   recovery and Android/OEM backup-transfer matrix. Test with synthetic material only.
3. **P13:** Manual TalkBack, tablet/full authenticated navigation/editors/IME, responsive
   orientation with lifecycle lock, and physical rendering. Public/semantics smoke
   results are available but do not replace these checks.
4. **P14:** Keep blocked, as explicitly directed by the user, until original approved
   baseline/refined wording/export arrives. Do not invent study content.
5. **P15:** Obtain independent assessment and current vulnerability/attribution review,
   publisher/privacy/Play/signing inputs; validate delivery/signed minified artifacts
   on devices before Play testing/submission. Local preparation is complete, public
    release is not. Scope estimate remains qualitative 65–70% / 30–35%.

## 24. P11 — Authenticated Keystore AAD timing correction (2026-10-05)

**Completed for correction/native-build/API35 and constrained API37 interactive
verification scope. Broader P11 hardware/full sensitive UI/provider/lifecycle/recovery
matrix, manual P13 and external P14/P15 requirements remain pending.**

### Demonstrated cause and compatible correction

`DeviceUnlockManager` previously called `Cipher.updateAAD` during preparation before
the system prompt. Keystore2 sends that AAD to the pending operation; denial is
cached by `AndroidKeyStoreCipherSpiBase` and thrown from a later `doFinal`, even
after authentication. The native-only fixture duplicated this same early input,
so its failure did not exclude an application-ordering error.

- Reproduced the old native failure on a fresh API35 image: one case/one failure
  in 11.571s after prompt success. Inspected AOSP Android 15 provider sources.
- Setup/unlock/change/restore now only initialize before prompting. Existing AAD
  reaches the returned authenticated Cipher once before `doFinal`; no operation
  is recreated/reinitialized after authorization. Stale/cancelled callback gates remain.
- Per-operation AES-256-GCM strong biometric OR credential policy, IV/tag/AAD bytes,
  aliases, envelope/snapshot and portable v1 formats remain identical. Existing
  valid user files are not rewritten; no key migration/rewrap is needed. Incomplete
  or missing-key configurations continue to fail closed rather than reset a vault.
- Decision/data impact: [`architecture/ADR-007-authenticated-keystore-aad.md`](architecture/ADR-007-authenticated-keystore-aad.md).

### Executed credential tests

Four explicitly selected cases in `DeviceUnlockInstrumentedTest`:

1. Actual setup → save fake account/password/notes → revoke session → authenticated
   reopen with identical encrypted snapshot and persisted prompt preference. Setup
   refuses an existing legacy alias; it never deletes a pre-existing key.
2. Actual fresh restore → authenticate/open sample content → authorized preferred
   prompt change using the same key → delete only fixture key → RecoveryRequired.
3. Native authenticated encrypt/decrypt using after-prompt AAD, fresh unauthenticated
   operation rejection and authenticated wrong-AAD/tag rejection.
4. Deliberately early-AAD control reproducing cached authorization denial on Keystore2.

Results: **OK (4 tests), 60.158s on API35**; **OK (4 tests), 59.961s on API37**.
All fixtures use synthetic records/test input, private attempt directories and
owned keys. These are real system credential/Keystore operations, not fake auth;
they are manager/native integration tests, not complete Compose/SAF user journeys.

API35: fresh AOSP ARM64 `PasskeyCompass_AAD35`, 2GB/2 cores, 540×1200/210dpi.
API37: fresh Google Play ARM64 `PasskeyCompass_AAD37`, 3GB/4 cores, same display;
optional GMS/Play Store/System Intelligence/assistant background packages disabled
only in that disposable target to stop startup ANRs. SystemUI/Gatekeeper/Keystore and
app authorization requirements were retained. This constrained comparison does
not establish stock Google Play image, physical/OEM or biometric behavior.

Earlier host environment-variable/provisioning/keyguard/adb transport/startup/focus/
callback failures are preserved in WORK_PROGRESS. No failed attempts are counted
among passing cases. The same main/test sources passed the final comparisons.

### Safe interactive/manual continuation

The four interactive cases retain the explicit `RequiresDisposableCredential`
default-suite exclusion. Automated input requires emulator hardware and a supplied
synthetic PIN. New `manualAuthentication=true` allows a person to approve Android's
own system prompts without any credential argument/injection; physical devices
still reject automation. Each manual prompt waits up to 120s. This mode compiles
but has not executed on physical hardware.

Install debug/test APKs on a securely locked synthetic test device and select, for example:

```sh
adb -s <test-device> shell am instrument -w -r \
  -e class 'com.passkeycompass.security.DeviceUnlockInstrumentedTest#frameworkCredentialCryptoBindingComparison' \
  -e manualAuthentication true -e timeout_msec 600000 \
  com.passkeycompass.debug.test/androidx.test.runner.AndroidJUnitRunner
```

Expect three system approvals for native encrypt/decrypt/wrong-AAD testing. No
personal credential should be entered into an app field, CLI argument or project log.
The standard selected suite continues to run without interactive input.

### Exact native checks/artifacts

With installed JDK 17, from `passkey-compass-android/`:

```sh
./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest \
  :app:assembleDebugAndroidTest :app:assembleDebug :app:assembleRelease :app:bundleRelease \
  :app:lintDebug :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.timeout_msec=120000 --max-workers=2 --no-daemon
python3 tools/verify_release.py \
  --build-tools "/Users/harshkumar/Library/Android/sdk/build-tools/36.0.0" \
  --bundle app/build/outputs/bundle/release/app-release.aab
```

- **BUILD SUCCESSFUL in 7m 28s**, 222 tasks (27 executed/195 up-to-date).
  App's 53 JVM cases reran; unchanged 9 domain/18 core/74 data cases up-to-date:
  **154 JVM tests, zero failures/errors/skips** at the current checkpoint.
- Default connected XML `TEST-PasskeyCompass_AAD35(AVD) - 15.xml`:
  **20 executed tests, zero failures/errors/skips**. Together with four direct
  interactive cases, **24 distinct Android cases verified on API35**; the four
  API37 comparison cases are the same subset, not four additional unique tests.
- Debug/test APK, updated minified/resource-shrunk unsigned release APK and unsigned
  AAB built; lint **0 errors/16 warnings**. Packaged verifier **PASS**, 131 runtime
  components, reviewed policies/assets/native alignment; APK signature false as expected.
- Release APK: 4,872,189 bytes, SHA-256
  `4dfe23171c4a3298d69e3dc21801a2d1e9364694271b15ce781c33addee8dcbb`.
- AAB: 6,125,274 bytes, SHA-256
  `c1aa1e301c06a88d6f5eb84c641d3d1d82692aab029dfa5a8da82f47b3157e38`.
- Evidence remains in `app/build/reports/release-verification.json`, JVM/connected
  reports and exact direct-run history in WORK_PROGRESS. No application/test source
  changed after these checks; subsequent changes are checkpoint documentation only.

### Next resume work

1. Extend P11 to full authenticated Compose/navigation saved-state/bundle and real
   OS process-death tests; test actual SAF picker stop/resume and provider behavior.
2. Validate physical strong biometrics/enrollment/credential invalidation and API/OEM
   coverage when hardware is available; manual fixture mode is ready. Complete
   cross-device loss/recovery, power-loss and Android/OEM backup/transfer evidence.
3. Manual TalkBack/full editor/generator/restore/IME/tablet/orientation validation.
4. Independent crypto/storage/MASVS-oriented assessment and current vulnerability/
   attribution review, signed delivery/runtime tests and publisher/privacy/Play inputs.
5. P14 remains blocked by user direction until approved original wording arrives.

Keep the qualitative **65–70% implementation / 30–35% remaining** estimate rather
than incrementing it for tests. The diagnosed authentication defect is fixed;
the app remains a development build, not public-release ready.

## 25. P11 — Isolated vault UI/lifecycle and real foreground timeout (2026-10-05)

**Completed for stated vault UI/lifecycle/native regression scope. Physical idle
verification is blocked by unexpected input; broader P11 remains in progress.**

### Implementation and isolation

- `app/src/androidTest/java/com/passkeycompass/ui/vault/VaultUiJourneyRunner.kt`
  provides an explicitly selected runner, test-only Application and audited Activity.
  Narrow `open` production-class/storage/preferences/cleanup hooks preserve normal
  release composition; no runtime fixture flag or additional release permission/component.
- Fresh `p11-ui-<UUID>` private storage/settings and generation-specific restore keys;
  cleanup owns only keys derived from that exact fixture. Existing vaults/keys and
  phone screen-lock configuration are preserved. Manual mode takes no credential
  argument; automatic input requires emulator hardware and disposable test input.
- Actual saved Activity Bundles are marshalled and scanned for synthetic editor
  canaries in UTF-8/UTF-16LE/UTF-16BE. Only counters/booleans survive the audit;
  temporary bytes are cleared. This is canary evidence, not exhaustive leak proof.
- `VaultUiJourneyTest.kt` drives the actual Compose/navigation/repository graph.
  Asynchronous saves await the list transition; clipboard check waits for foreground
  focus and exact generated-password equality. The default suite excludes all four
  interactive cases via `RequiresDisposableCredential`.
- Test manifest explicitly registers AndroidJUnitRunner before VaultUiJourneyRunner
  so AGP's generated runner override preserves both. Keep this ordering.

### Physical and controlled execution

Physical vivo V2545 / Android 16 API36 / patch 2026-08-01, manual system approvals:

- `vaultCrudSearchGeneratorRevealCopyAndManualLock`: generated options persisted,
  search, explicit reveal/exact clipboard, edit, cancelled delete, manual revocation,
  fresh unlock/reveal reset and confirmed deletion passed.
- `backgroundAndRecreationDiscardDraftAndExcludeCanariesFromSavedBundle`: real
  stop/recreate closes sessions, locks the graph, excludes editor canaries from the
  actual saved Bundle and discards drafts on reopening. Two persisted samples remain.
- `navigationDisposesTheUnsavedEditor`: leaving the editor for Passkeys and returning
  discards unsaved account fields; saved-Bundle audit passed.
- Initial four-case execution: 183.394s, three passes/one foreground-timeout failure.
  Focused retries revealed active monitoring but only 5–6s since last interaction
  after 80s. The paused-Compose-clock retry still received nine touch callbacks from
  built-in touchscreen input; user reported no touching or automation. Origin remains
  unresolved. This is an input-contaminated interval, not passing physical idle evidence.

Controlled fresh AOSP API35 `PasskeyCompass_AAD35`:

- Default direct runner: **OK (20 tests), 83.166s**, every result successful, no skips.
- Focused full-graph timeout: **OK (1 test), 86.692s**, actual restore/unlock,
  persisted ONE_MINUTE policy, at least 60s monotonic time, continuously resumed
  lifecycle, zero additional interaction callbacks, session closure/graph removal
  and authenticated encrypted-vault reopening passed.
- Only the synthetic AVD was reinitialized; credential stayed random/in-process.
  Production timeout/input/authentication policy unchanged. Temporary private-field
  reflection/caller/touch metadata diagnostics were removed; the fixture keeps a
  non-secret idle-input counter and fails promptly if extra input invalidates idle.
- Prior section-24 manager/native credential regressions were not rerun in this slice.
  The older API35 emulator's 600s interrupted default run is preserved in WORK_PROGRESS;
  the fresh controlled run above establishes the current default regression result.

Manual isolated UI selection on a securely locked synthetic test device:

```sh
adb -s <test-device> shell am instrument -w -r \
  -e class com.passkeycompass.ui.vault.VaultUiJourneyTest \
  -e manualAuthentication true -e timeout_msec 600000 \
  com.passkeycompass.debug.test/com.passkeycompass.ui.vault.VaultUiJourneyRunner
```

### Native and artifact checks

JDK17, from `passkey-compass-android/`:

```sh
./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest \
  :app:assembleDebug :app:assembleRelease :app:bundleRelease :app:lintDebug \
  --max-workers=2 --no-daemon
./gradlew :app:assembleDebugAndroidTest --max-workers=2 --no-daemon
./gradlew :app:lintDebug --max-workers=2 --no-daemon
python3 tools/verify_release.py \
  --build-tools "/Users/harshkumar/Library/Android/sdk/build-tools/36.0.0" \
  --bundle app/build/outputs/bundle/release/app-release.aab
```

- Combined native command passed in 6m 54s; app's 53 JVM cases reran and unchanged
  domain 9/core 18/data 74 up-to-date: 154 passing baseline cases.
- Final cleaned test APK compiled/packaged in 38s; cleaned-test lint passed in 48s,
  **0 errors/16 warnings**. Debug/minified/resource-shrunk release APK/AAB pass.
- Packaged verifier **PASS**, 131 runtime components; signature false for unsigned output.
- APK: 4,872,189 bytes / SHA-256
  `9f9a38b92604df2b9b1480398eb1651f48ecc57d10f56f2e2007cf220ff1bc88`.
- AAB: 6,125,273 bytes / SHA-256
  `c9c8549f01ae065fadd9d519561a494d291c809cc3a3d6a83b63738b5e424c2c`.

### Resume and remaining scope

The phone disconnected before a final cleaned test-APK installation; that optional
install failed with device-not-found. Compiled artifacts and prior physical evidence
remain valid; reconnect before a physical retry.

Next: actual OS process-death and real SAF picker/provider handoff; recreation
above is not process death. Retry physical inactivity once extra touchscreen input
is resolved. Recovery-key/restore sensitive-state coverage, hardware biometrics/
enrollment/invalidation, broader API/OEM/device-loss/power-loss/Android transfer,
manual TalkBack/layout/IME/tablet and independent/publisher/signing/Play requirements
remain. P14 stays blocked by approved-wording requirement. Estimate stays 65–70%
implementation, not a security/release score.

## 26. P11 — Samsung physical vault UI/lifecycle/inactivity verification (2026-10-05)

**Completed for four isolated physical vault cases across recorded runs. Broader
P11 process-death/recovery/SAF and wider device requirements remain incomplete.**

### Target, execution and corrected fixture

Samsung SM-P615, Android 13/API33, security patch 2025-04-01. Both current debug and
test APKs installed with `install -r`. Explicit physical target and manual system
approval; no credential argument/input injection, screen-lock change or existing
vault reset. The section-25 isolated runner/storage/settings/owned-key cleanup remain.

- Initial four-case run: **171.551s, three passes/one failure**. Foreground one-minute
  timeout, background/recreation/saved-Bundle audit and navigation draft disposal
  passed. CRUD failed waiting 15s for the no-match result after saving/searching.
- Exact query assertion passed on retry; IME dismissal alone did not fix the
  virtualized result's visibility (**30.421s, one failed case**).
- Test-only `searchThroughUi` asserts EditableText and dismisses the IME without
  navigation. The journey now separately verifies stored zero/single-account
  results, visible matching-count headers and explicitly scrolls the LazyColumn
  to its no-match message/matching row. The focused complete CRUD journey passed:
  **OK (1 test), 65.66s**. App search/storage/authentication code unchanged.
- Interim helper compilation failed because `performTextReplacement` returns Unit;
  replacement/assertion are now separate calls. Failed build/run
  attempts remain in WORK_PROGRESS; none is counted as passed.

### Verified physical scope

All four methods in `VaultUiJourneyTest` have passing Samsung executions across
the initial three-pass run and focused corrected CRUD retry. This is not a claim
that the original full invocation passed all four.

1. CRUD/search/generator/reveal/exact clipboard/edit/cancelled delete/manual session
   revocation/authenticated reopen/confirmed deletion and preserved sample accounts.
2. Activity stop and recreation close sessions, lock the graph, discard editor drafts
   and exclude synthetic canaries from actual marshalled Activity saved Bundles.
3. Navigation away disposes unsaved editor state; returning starts blank.
4. Persisted ONE_MINUTE setting, at least 60s actual monotonic time, continuously
   resumed lifecycle, zero additional interaction callbacks, real session closure/
   search exclusion and authenticated encrypted-vault reopen.

The earlier vivo API36 touchscreen events remain unresolved device-specific history;
Samsung establishes positive physical idle evidence without ignoring touches or
weakening the timeout. Saved-state canaries do not prove exhaustive leak exclusion;
Activity recreation is not OS process death. No biometric/invalidation claim added.

### Exact checks and evidence continuity

From `passkey-compass-android/`, JDK17:

```sh
./gradlew :app:assembleDebugAndroidTest :app:lintDebug --max-workers=2 --no-daemon
adb -s <samsung-device> shell am instrument -w -r \
  -e class com.passkeycompass.ui.vault.VaultUiJourneyTest \
  -e manualAuthentication true -e timeout_msec 600000 \
  com.passkeycompass.debug.test/com.passkeycompass.ui.vault.VaultUiJourneyRunner
adb -s <samsung-device> shell am instrument -w -r \
  -e class 'com.passkeycompass.ui.vault.VaultUiJourneyTest#vaultCrudSearchGeneratorRevealCopyAndManualLock' \
  -e manualAuthentication true -e timeout_msec 600000 \
  com.passkeycompass.debug.test/com.passkeycompass.ui.vault.VaultUiJourneyRunner
```

Final changed-test compilation/packaging/lint: **BUILD SUCCESSFUL in 52s**, 101 tasks
(7 executed/94 up-to-date); lint **0 errors/16 warnings**. Updated test APK installed
successfully on Samsung. No production/JVM source changed: section 25's 154 JVM,
20 default API35 cases, native/debug/minified APK/AAB and packaged artifact evidence
remain valid prior baseline and were not redundantly rerun in this slice. Production
release hashes remain the section 25 values; section 24 retains credential comparisons.

Next: actual OS process-death, recovery-key/restore sensitive-state and real SAF
picker/provider handoff; broader biometrics/enrollment/invalidation/OEM/recovery/
durability/Android transfer, manual accessibility and independent/publisher/signing
requirements remain. P14 approved wording remains blocked. Implementation estimate
stays 65–70%, not a security/release-readiness percentage.

## 27. P11 — Resumed Samsung SAF and actual process-death checkpoint (2026-10-05)

**Completed for the stated physical recovery/abrupt-death and normal regression/
artifact scope. Broader P11 and release requirements remain open.**

### Exact interruption and existing implementation

The previous session stopped after adding `kotlinx-coroutines-test` exclusively to
`deviceVerificationImplementation`. Samsung supported no-restart instrumentation,
but app-first ServiceLoader initialization omitted the later Compose test handler.
The resumed incremental verification APK build passed in 8s (1 task executed/89
up-to-date); the former session had already produced these outputs. No production
application/crypto/data-format correction was needed in this continuation.

Existing harness paths:

- `app/src/deviceVerification/AndroidManifest.xml` and `java/com/passkeycompass/verification/`:
  separate testOnly `.verification` package/UID, actual base Application/Activity
  behavior, protected scalar/bundle probe, abrupt self-death and synthetic provider.
- `app/src/androidTestDeviceVerification/java/com/passkeycompass/verification/VerificationRecoveryJourneyTest.kt`:
  real recovery picker/UI/authorization and asserted pre-death/cold-reopen cases.
- `tools/verify_device_journeys.py`: guarded installs/manual authentication, survival
  outside the killed process, independent old-PID loss/new locked process assertions.

Samsung SM-P615 / Android 13 API33 / patch 2025-04-01. Physical authentication was
manual in Android prompts; no host credential source or phone lock changes.
Automatic credential input remains restricted to disposable emulator hardware.
The fixtures own only the dedicated verification-package vault/generations/keys.

### Physical outcomes

```sh
./gradlew :app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest \
  -PcompassTestBuildType=deviceVerification --max-workers=2 --no-daemon
python3 tools/verify_device_journeys.py --serial <samsung-device> \
  --manual-authentication --only all
```

- **SAF: OK (2 tests), 50.806s**, all success statuses/no failures/skips. Real create/
  open-document picker and owned-provider URI handoff, immediate session revocation/
  fresh unlock, encrypted descriptor write/readback, one-time key display/separate
  confirmation/current coverage, invalid-key error, full authenticated preview,
  explicit replacement/fresh system authorization/new generation, locked restore/
  authenticated reopen/readiness reset passed. Key-display/input saved-Bundle audits
  and cancellation/null destination/no created kit passed in the same invocation.
- **Foreground death:** asserted live UNLOCKED editor/session and audit; abrupt
  self-SIGKILL, independently observed old-PID disappearance, new locked/secure
  process with no restored authorization/sensitive saved-state leak. Fresh physical
  authentication/two retained accounts/blank editor: **OK (1 test), 9.096s**.
- **Background death:** no-restart instrumentation attaches to the existing app
  process without normal instrumentation's task-destroying finish force-stop.
  Entered restore key, actual Home/onStop clears input/preview and captures an OS
  Bundle; abrupt death, old-PID disappearance, restored **same task ID** with actual
  incoming audited Bundle/new locked process/secure window/no active authorization
  all pass. Fresh physical authentication/retained records/blank editor:
  **OK (1 test), 7.152s**. The coroutine handler fix resolves the earlier blocker.
- The two killed preparation probes intentionally report Process crashed; these
  are **not** counted as passing JUnit cases. The same cold-reopen method executes
  twice in different scenarios, not two distinct test definitions.
- Existing full-bleed adaptive icon/monochrome resource was rendered via Samsung's
  actual PackageManager drawable in the earlier execution entry; final release
  builds include the artwork. Original bitmap remains; application screen design intact.

### Normal regression/build/artifact evidence

With recorded Homebrew JDK 17, from `passkey-compass-android/`:

```sh
env JAVA_HOME="/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home" \
  PATH="/opt/homebrew/opt/openjdk@17/bin:$PATH" ANDROID_SERIAL=emulator-5556 \
  ./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest \
  :app:assembleDebugAndroidTest :app:assembleDebug :app:assembleRelease \
  :app:bundleRelease :app:lintDebug :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.timeout_msec=120000 \
  --max-workers=2 --no-daemon
python3 tools/verify_release.py \
  --build-tools "/Users/harshkumar/Library/Android/sdk/build-tools/36.0.0" \
  --bundle app/build/outputs/bundle/release/app-release.aab
```

- **BUILD SUCCESSFUL in 3m 19s**, 222 tasks (49 executed/173 up-to-date). App 53 JVM
  tests reran; unchanged domain 9/core 18/data 74 up-to-date. XML baseline **154 tests**,
  zero failures/errors/skips. Normal test sources compiled; debug/test APKs
  up-to-date; minified/resource-shrunk unsigned release APK/AAB rebuilt.
- Connected XML `TEST-PasskeyCompass_AAD35(AVD) - 15.xml`: **20 executed default
  API35 cases**, zero failures/errors/skips. Samsung and earlier interactive cases
  remain separate evidence; no interactive default-suite pass inferred.
- Debug lint **0 errors/16 warnings**; no suppressions. Includes obsolete v26
  qualifier and fallback-resource monochrome warning despite the API33 variant.
- Packaged verifier **PASS**: reviewed permissions/components/offline/backup rules,
  notices/inventory 131 components, APK zip/native 16 KB and AAB structure/assets/ELF.
  Signature false as expected for unsigned engineering output.
- Normal debug packaged manifest and merged/release checks exclude verification
  Activity/probe/DocumentsProvider/testOnly. `:app:dependencyInsight --configuration
  releaseRuntimeClasspath --dependency kotlinx-coroutines-test --max-workers=2 --no-daemon`
  passed in 6s with no match; debugRuntimeClasspath equivalent passed in 5s with none.
- APK: **4,875,837 bytes**, SHA-256
  `3653347b924bf745c3494f5d3c385f0c40fb5b4ec1a529e20cc15cbcbe4b8426`.
- Unsigned AAB: **6,128,907 bytes**, SHA-256
  `c7f2d1c562d849f05edca949a059ad0c30e34c7a4e30cbbd6029269ad1299c0c`.
- Prior failed signal/relaunch/task-focus/instrumentation/coroutine attempts remain
  in WORK_PROGRESS.md; none is silently converted into successful evidence.

### Remaining limits and precise next action

Evidence uses a dedicated testOnly package and synthetic DocumentsProvider with
actual production base behavior. It demonstrates abrupt process death and real
OS-saved task/Bundle restoration, **not** natural LMK, power loss, exhaustive heap/
saved-state leak proof, production-package signed runtime, or every provider/OEM.
Selected recovery-entry/display/confirmation states pass; other ceremony/preview/
restore-authorization/commit interruption stages remain separate coverage.

Next: execute hardware strong biometrics/enrollment/credential invalidation and
cross-device fake-vault recovery using a separately held backup/key on a second
device. Extend external USB/local/cloud provider failure/delay coverage and other
sensitive interruption states. Complete Android/OEM backup/transfer/power-loss,
manual TalkBack/IME/layout and signed/minified delivery tests. Independent protocol/
MASVS-oriented/advisory review, publisher/signing/Play inputs and approved P14
wording remain. Keep the 65–70% planning estimate; this is not release approval.

## 29. P11 — Offline cross-device harness and SAF writer hardening (2026-10-05)

**Completed for code-only/local verification scope. Physical execution is deferred.**

### Changes

- `BackupDocumentWriter` now rejects empty or oversized encrypted payloads before
  opening a user-selected content provider. The bound is the portable container's
  `MAX_FILE_BYTES`; provider write/readback behavior remains unchanged.
- Android instrumentation adds a provider-access assertion for empty/oversized inputs.
- Added `ManualCrossDeviceRecoveryTest`, a real-time `ActivityScenario` fixture with
  scalar stage reporting. It does not use a Compose test clock, which is necessary
  when a human must operate the recovery-key ceremony.
- Reworked `verify_cross_device_recovery.py` into short stages:
  `prepare-source`, `source-screen`, `transfer-target`, `target-screen`, and
  `finish-target`. It no longer reads UI hierarchy XML or taps the recovery-key
  screen. It only reads bounded scalar state from the protected test probe and
  transfers encrypted bytes/public receipt metadata.

### Verification

```sh
./gradlew :app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest \
  :app:lintDeviceVerification -PcompassTestBuildType=deviceVerification \
  --max-workers=2 --no-daemon
```

Passed in **34s**, 119 tasks (9 executed/110 up-to-date).

```sh
./gradlew :data:testDebugUnitTest :app:testDebugUnitTest \
  :app:compileDebugAndroidTestKotlin :app:lintDebug \
  --max-workers=2 --no-daemon
python3 -m py_compile tools/verify_cross_device_recovery.py tools/verify_device_journeys.py
python3 -m unittest discover -s tools -p 'test_*.py' -v
```

Gradle passed in **41s**, 83 tasks (24 executed/59 up-to-date). Six transfer tests
passed in 0.003s; controller syntax/help passed. No device execution followed the
code-only changes. The only verification test warning remains the deprecated
test-only `KeyInfo.isInsideSecureHardware` read.

### Tomorrow's resume

With both phones connected, run:

```sh
python3 tools/verify_cross_device_recovery.py \
  --source R52N918J83P --target 10BG3917JB00250 --phase prepare-source
```

Then approve Samsung's system authentication and run `--phase source-screen`.
When it reports the scalar source key-display stage, record the displayed fake key,
complete the public confirmation/key-entry steps on Samsung, and run
`--phase transfer-target`. Only then operate vivo; run `--phase target-screen`, enter
the separately recorded key, complete restore/authentication, and finally run
`--phase finish-target`. If a scalar stage fails, stop before transferring anything.

## 28. P11 — Cross-device recovery and hardware-authentication fixture implementation (2026-10-05)

**Implemented — verification pending.** This section records the next-phase test
implementation and the attempted physical execution. It does not claim a two-device
recovery or biometric pass.

### Isolated fixture design

The testOnly verification variant now contains:

- `VerificationRecoveryJourneyTest.createCrossDeviceRecoveryKit`: creates three
  synthetic accounts on an isolated source vault, performs the real destination picker
  and one-time key ceremony, records only bounded public receipt metadata, and leaves
  encrypted `.pcbak` bytes for the controller. Test cleanup removes source generations/
  keys and marks source key removal in the public receipt; the recovery key is not
  placed in that receipt or sent to the host.
- `restoreCrossDeviceRecoveryKit`: runs on a fresh isolated receiver. It requires the
  source-key-removal receipt, rejects an unrelated recovery key before preview, then
  requires the operator's separately recorded key, full authenticated preview, explicit
  new-device restore authorization, fresh target key/generation and authenticated
  snapshot/count comparison. A restored vault begins without a local readiness record.
- `strongBiometricUnlockAndCredentialFallbackPreserveTheVaultKey`: requires an
  enrolled `BIOMETRIC_STRONG`, checks non-exportable/per-operation key properties,
  manually approves preferred-biometric change and unlock, then manually exercises
  one-off credential fallback without changing the saved preference or active key.
- `missingDeviceKeyFailsClosedWithoutReplacingTheVault`: deletes only the synthetic
  generation's Keystore alias, verifies RecoveryRequired, preserves the encrypted
  snapshot/pointer and makes no empty replacement. This is synthetic key-loss evidence,
  not a biometric-enrollment invalidation claim.
- `VerificationProbeProvider.capabilities` reports only numeric biometric/credential
  availability and secure-lock state to the host. No credential, key or recovery value
  is returned.

`tools/verify_cross_device_recovery.py` installs and clears only the exact testOnly
package on source/receiver, validates a bounded public receipt and encrypted backup
digest/size/ID, transfers only ciphertext and receipt bytes in memory, and removes
source fixture artifacts after transfer. It rejects duplicate/extra receipt fields,
path traversal, invalid source aliases, modified/truncated backup bytes and any
receipt without confirmed source-key removal. `tools/test_verify_cross_device_recovery.py`
has six passing transfer-boundary tests.

### Build/local verification

```sh
./gradlew :app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest \
  -PcompassTestBuildType=deviceVerification --max-workers=2 --no-daemon
python3 -m py_compile tools/verify_cross_device_recovery.py tools/verify_device_journeys.py
python3 -m unittest discover -s tools -p 'test_*.py' -v
./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest \
  :app:lintDebug :app:lintDeviceVerification --max-workers=2 --no-daemon
```

The final verification-variant build passed in 15s, 90 tasks (5 executed/85 up-to-date).
The local boundary suite passed all six tests. JVM suites were up-to-date in the later
40s command; debug and deviceVerification lint passed. The test-only compiler reports
one existing/newly exercised deprecation warning for `KeyInfo.isInsideSecureHardware`;
no production warning or security policy was changed.

### Physical attempt and blocker

The selected roles are Samsung SM-P615 `R52N918J83P` as source and vivo V2545
`10BG3917JB00250` as receiver. Both devices appeared in `adb devices -l` alongside
the API35 emulator. The controller setup-order error was corrected so APK install
precedes clearing the dedicated testOnly package.

Two attempts reached the source's manual `record-source-key-and-confirm-kit` stage.
The first waited 433.664s and failed with Espresso `AppNotIdleException` during the
manual pause. Manual waits were then changed to bounded UiAutomator text polling.
The second waited 267.923s and failed because “Recovery kit checked” was not reached
within 240s. No source ciphertext/key transfer occurred and the receiver journey did
not start. Probe state after failure contained no active verification Activity/process
and `state_leak=false`; no credential or recovery-key content was logged.

The next execution must be coordinated while the operator is watching the Samsung
screen: record the displayed fake key separately, tap “I've stored my recovery key,”
enter that key into the app, and tap “Confirm recovery key.” The controller then
transfers ciphertext only and prints the vivo steps for separate key entry and fresh
system authorization. Do not count the failed waits as recovery evidence.

## 30. P11 — Real-time fixture completion checks (2026-10-05)

**Implemented — verification pending; physical run deferred.**

`ManualCrossDeviceRecoveryTest` is now the dedicated source/receiver implementation.
It uses `ActivityScenario` and real UiAutomator frames, not a Compose test clock. Source
completion requires a current authenticated readiness record and checks exact synthetic
account count, encrypted snapshot/backup digests, provider write/read counters and
saved-state audit. Receiver completion validates public receipt schema, source-key
absence, unrelated-key rejection before preview, complete authenticated preview,
fresh target alias, restored snapshot digest/count and `NOT_CHECKED` readiness.

The fixture publishes only `cross_role`, `cross_stage`, `cross_result` and a backup
digest through the protected probe. It does not export UI hierarchy or key contents.
Owned cleanup is guarded; target cleanup does not remove source artifacts. The staged
controller uses `prepare-source`, `source-screen`, `transfer-target`, `target-screen`
and `finish-target`, and starts the real-time test without a hidden `-w` wait.

Verification after these changes:

```sh
./gradlew :app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest \
  -PcompassTestBuildType=deviceVerification --max-workers=2 --no-daemon
```

Passed in **15s**, 90 tasks (12 executed/78 up-to-date). No device execution followed;
both phones disconnected before cleanup, so package cleanup is not claimed. Tomorrow,
reconnect both phones and begin with `--phase prepare-source`; clear/reinstall is
owned by that command and affects only the verification package.

## 31. P13/P15 — Code-only accessibility and release-baseline refinement (2026-10-05)

**Completed for local implementation/verification scope.** This checkpoint does not
claim P11 physical execution, TalkBack/device layout execution, signed release,
independent security review or approved P14 wording.

### Source changes

- `app/src/main/java/com/passkeycompass/ui/components/CompassComponents.kt` now
  merges warning/error note content into one polite live region for a coherent
  accessibility announcement. Radio choices expose one merged `Role.RadioButton`
  control with selection state. The section-heading modifier parameter follows the
  Compose modifier convention.
- Removed six no-op `ViewModel.onCleared()` calls to reduce misleading lifecycle
  noise without changing the actual cleanup performed by those ViewModels.
- `AutoLockPreferences` uses the AndroidX KTX `SharedPreferences.edit` transaction.
- `AndroidManifest.xml` references the existing `@string/app_name` resource instead
  of duplicating the label literal.
- No cryptographic format, key policy, backup boundary, package isolation or normal
  runtime behavior was changed.

### Local verification

```sh
./gradlew :data:testDebugUnitTest :app:testDebugUnitTest \
  :app:compileDebugAndroidTestKotlin :app:lintDebug \
  --max-workers=2 --no-daemon
```

Passed in **8s**. JVM test tasks were up-to-date; Android-test Kotlin compilation
and lint passed.

```sh
./gradlew :app:lintDebug --rerun-tasks --max-workers=2 --no-daemon
```

Passed in **50s**, **0 errors / 7 warnings**. Remaining warnings are target SDK,
Gradle/dependency freshness and the intentional API-26 adaptive-icon/monochrome
resource split; no source or security warning remains from this slice.

```sh
./gradlew :app:bundleRelease --max-workers=2 --no-daemon
ANDROID_HOME="$HOME/Library/Android/sdk" python3 tools/verify_release.py \
  --build-tools "$ANDROID_HOME/build-tools/36.0.0" \
  --bundle app/build/outputs/bundle/release/app-release.aab
```

Bundle packaging passed in **10s**. The artifact verifier passed with **131 runtime
components**, packaged privacy/license/backup checks and native alignment. The APK
is intentionally unsigned; this is local artifact evidence, not publisher approval.

```sh
python3 -m unittest discover -s tools -p 'test_*.py'
python3 -m py_compile tools/verify_release.py \
  tools/verify_cross_device_recovery.py tools/verify_device_journeys.py
python3 tools/verify_cross_device_recovery.py --help
python3 tools/verify_release.py --help
```

All six Python transfer-boundary tests passed, and syntax/help checks passed. A first
direct `python3 -m unittest tools/test_verify_cross_device_recovery.py` invocation
failed because that form omitted `tools/` from the import path; the discovery command
above is the corrected passing invocation.

### Remaining limits and resume action

No device, emulator, recovery key, credential, provider or normal-app data was
accessed during this phase. Tomorrow rebuild the current verification APKs, reconnect
both phones and resume P11 with `prepare-source`; keep the operator ceremony manual
and stop before involving the receiver if the source scalar stage does not advance.
P14 remains blocked on approved original wording. Physical hardware/provider/
interruption coverage, manual TalkBack/IME/layout validation, independent review,
production signing and Play inputs remain open.

## 32. P11 — Samsung→vivo cross-device recovery verified (2026-10-06)

**Completed for the stated isolated physical two-device recovery scope.** This does
not close broader P11 hardware/provider/interruption/OEM work, natural LMK/power-loss
testing, manual accessibility, independent review or release preparation.

### Diagnosis and test-only corrections

- The repeated source failure was diagnosed from direct JUnit output. The source
  body reached `source-key-display` and created the encrypted backup, then cleanup
  failed because the simplified source setup used the fixed legacy alias
  `passkey_compass_device_unlock_v1` while cleanup only deleted generation-derived
  aliases. Cleanup therefore overwrote a successful source result.
- Test-only cleanup now deletes and verifies the owned recorded source alias before
  publishing `sourceKeysRemoved=true`.
- The controller/test boundary was corrected for physical Android shell behavior:
  direct `run-as test -s` replaces the broken `run-as sh -c` receipt check, and
  direct app-UID `tee` plus mode `600` replaces the broken private-byte shell write.
  The validator accepts only the owned legacy alias or the existing generation alias.
- These changes do not alter production authentication, Keystore policy, backup
  format, key hierarchy or normal app data.

### Physical verification

- Samsung SM-P615 source:
  `ManualCrossDeviceRecoveryTest#createCrossDeviceRecoveryKit` returned **OK (1
  test) in 144.97s** with real setup/export authentication. Source cleanup removed
  the source alias and published the bounded public receipt/encrypted backup.
- Vivo V2545 receiver:
  `ManualCrossDeviceRecoveryTest#restoreCrossDeviceRecoveryKit` returned **OK (1
  test) in 398.507s** after encrypted-backup-only transfer, private manual key entry
  and manual Android restore authentication.
- Receiver assertions covered unrelated-key rejection before preview, complete
  authenticated preview, fresh target generation/key, explicit restore authorization,
  restored three-record content/count, authenticated reopen and readiness reset.
- `finish-target` returned:
  `PASS: two-device key-separated recovery, fresh target key and authenticated reopen`.
- Final scalar readback showed `cross_result=passed` and `cross_stage=complete` on
  both roles. Source and receiver test artifacts were cleaned. The host did not
  receive a recovery key or phone credential; only encrypted backup bytes and
  bounded public receipt metadata crossed the host.

### Local/build evidence and remaining work

- Verification APK/test APK and deviceVerification lint passed after the final test
  correction. Python transfer-boundary tests remained **6/6 passed**.
- Independent Samsung production setup/reopen control passed **OK (1 test) in
  8.747s**, separating the original fixture cleanup defect from production auth.
- Next P11 scope: enrolled strong biometric/fallback and synthetic key-loss checks,
  broader local/USB/cloud provider and recovery-interruption states, natural LMK/
  power-loss/Android transfer, and wider API/OEM coverage.

## 33. P11 — Samsung synthetic key-loss and biometric capability check (2026-10-06)

**Completed for Samsung synthetic key-loss scope; strong-biometric scope unavailable
on this device.** This does not claim biometric enrollment invalidation or fallback
behavior without enrolled `BIOMETRIC_STRONG` hardware.

- Samsung-only `tools/verify_device_journeys.py --serial <samsung>
  --manual-authentication --only key-loss` returned **OK (1 test) in 9.467s**.
  The test removed only the owned synthetic generation Keystore alias, preserved the
  encrypted snapshot/pointer and verified `RecoveryRequired` rather than creating an
  empty replacement.
- The Samsung capability probe returned `device_secure=true`,
  `credential_status=0`, `strong_biometric_status=12`. The hardware runner correctly
  stopped with `Enrolled strong biometric unavailable; no hardware pass claimed`.
  No biometric test was counted as passed.
- No normal app data or device security setting changed. Synthetic key loss is not a
  substitute for biometric enrollment invalidation; that and broader provider/
  interruption/OEM/power-loss work remain.

## 34. P14 — Modern app-specific product wording verified (2026-10-06)

**Completed for the revised product-copy scope.** The missing historical baseline/
refined study material is not reproduced, and no A/B study result is claimed.

- User approved modern wording that follows current app UX while matching Passkey
  Compass's actual behavior. The historical P14 study-mode requirement is superseded
  rather than left as a product blocker.
- Updated native onboarding, unlock setup, locked, recovery and backup verification/
  restore helper copy. The wording consistently explains phone-only unlock, separate
  backup/key recovery, encrypted-file checking, preview versus restore, explicit
  replacement, retained copies and uncertain completion.
- Native verification passed in 47s with JVM tests, debug/test APK compilation,
  debug APK packaging and lint. Existing API35 `GuidanceAccessibilityTest` returned
  **OK (4 tests) in 4.017s**.
- This is one modern production copy set. It is not a historical study preservation,
  baseline/refined toggle or user-research claim.

## 35. P11/P15 — Samsung boundaries and local release baseline (2026-10-06)

**Completed for the stated Samsung provider/security and local artifact scope.**

- Samsung non-prompt instrumentation returned **OK (12 tests) in 51.631s** across
  provider denial/non-content URI, truncation/readback mismatch, cancellation before
  access, invalid-size pre-open rejection, encrypted CRUD/generation/readiness/
  preference persistence, secure-window/session revocation and clipboard ownership.
- The post-wording native command passed in **1m46s** with JVM suites, debug/test/
  release APKs, unsigned AAB and debug lint. The packaged release verifier passed
  with **131 runtime components**, manifest/offline/backup/notices/license/native
  alignment checks.
- The required-signature negative check correctly rejected the unsigned release APK.
  No production signing or public-release claim is made.
- Remaining release/P11 blockers: strong biometric fallback on a capable device,
  provider/interruption/OEM/power-loss/Android-transfer coverage, manual TalkBack and
  full-device layout checks, independent security review, publisher keystore/signing,
  Play account/listing/data-safety inputs and final production release decisions.

## 36. P11 — Current Samsung SAF interruption/recovery re-verification (2026-10-06)

**Completed for the current Samsung testOnly SAF scope.**

- Rebuilt the current verification APKs and ran `tools/verify_device_journeys.py
  --serial R52N918J83P --manual-authentication --only saf`.
- **OK (2 tests) in 59.548s**: real Android picker export cancellation, session
  revocation/no-created-kit behavior, encrypted write/readback, recovery-key
  confirmation, authenticated preview, explicit restore/new generation, fresh
  authentication/reopen and readiness reset.
- This confirms the current checkpoint after the modern wording changes. It does not
  establish natural LMK, power loss, cloud-provider behavior, Android transfer or a
  broad OEM matrix; those remain the next P11 durability scope.

## 37. P11 — Available durability/device-loss scope reviewed (2026-10-06)

**Completed for deterministic/local and available Samsung evidence; external durability
targets remain.**

- Existing JVM failure-injection coverage already exercises local-write, generation
  activation, cleanup, readiness metadata, restore cancellation and uncertain
  activation boundaries. It asserts a readable old or new selection, retryable cleanup
  and truthful state after interruption.
- Existing Restore ViewModel coverage exercises background before decryption, prompt
  cancellation, late activation rejection, recreation/rebinding and wiping of late
  decrypted snapshots. Samsung process-death and current real SAF evidence remain
  passing; no duplicate tests were added.
- The manifest and backup policy explicitly disable Android backup and exclude private
  vault/prefs/file/database/root/external domains from cloud backup and device transfer.
  This is configuration evidence, not a runtime Android-transfer pass.
- Natural LMK, reboot/power-loss-style interruption, Android transfer and broad
  OEM/provider behavior remain unverified until a controlled target is available.

## 38. P11 — Samsung artificial process-death/lifecycle recheck (2026-10-06)

**Completed for the selected Samsung testOnly process scope.**

- Ran `tools/verify_device_journeys.py --serial R52N918J83P
  --manual-authentication --only process`.
- Both selected journeys passed after intentionally terminated preparation probes:
  cold restart required authentication, discarded drafts, preserved only allowed
  scalar/saved state and restored the selected restore-entry task state.
- This confirms artificial abrupt process death with Android OS-saved task/Bundle
  handling. It does not establish natural LMK, true power loss, Android transfer or
  broad OEM/provider behavior.

## 39. P11 — Android backup eligibility check (2026-10-06)

**Completed for non-destructive package-policy runtime evidence.**

- Samsung `R52N918J83P` and emulator `emulator-5556` were connected. Samsung Backup
  Manager was enabled with local and D2D transports; the emulator Backup Manager was
  disabled.
- Ran `adb -s R52N918J83P shell bmgr backupnow --monitor com.passkeycompass.debug`.
- Android returned `Package com.passkeycompass.debug with result: Backup is not
  allowed` and completed successfully without clearing or restoring app data.
- This agrees with the manifest's `android:allowBackup="false"` and cloud/device
  transfer exclusions. It is package eligibility evidence, not a full Android
  backup/restore or cross-device transfer pass.

## 40. P11 — restored host-ADB physical matrix (2026-10-09)

**Completed for the selected physical/testOnly scopes; remaining limits are explicit.**

- The sandbox reached the Mac's ADB server at `host.docker.internal:5037`; a temporary
  Linux-side proxy supplied transport selection, shell exit status, APK sync/install and
  stdin writes. Samsung SM-P615 and vivo V2545 both reported authorized `device`.
  No USB mount or macOS binary execution was required inside the sandbox.
- Samsung testOnly verification: real SAF cancellation passed; focused export/verify/restore
  passed **OK (1 test), 49.65s**; foreground/background abrupt process death, locked cold
  restart, saved-state exclusion, same-task restore and fresh authentication passed; synthetic
  key-loss passed **OK (1 test), 9.378s**. Samsung strong-biometric capability was unavailable
  (`strong_biometric_status=12`), so no biometric pass is claimed.
- Vivo testOnly verification: SAF passed **OK (2 tests), 68.575s**; abrupt process/lifecycle
  and same-task saved-Bundle restoration passed with cold-authenticated reopen; hardware scope
  passed **OK (2 tests), 32.428s** for strong-biometric preference/unlock, one-off credential
  fallback and owned-key loss. The probe reported `key_inside_secure_hardware=true`.
- Cross-device source JUnit passed **OK (1 test), 138.686s** on Samsung; encrypted backup
  bytes/public receipt only were transferred to vivo. Receiver JUnit passed **OK (1 test),
  340.53s** with unrelated-key rejection, authenticated preview, fresh target key/restore,
  authenticated reopen, three-record comparison and readiness reset. Final `finish-target`
  returned the key-separated recovery pass; source/receiver cleanup completed.
- Current normal debug default instrumentation passed **OK (21 tests), 65.666s** on Samsung.
  Vivo first ran 19/21 because two ActivityScenario lifecycle cases were affected by device
  state. After a clean vivo reboot, the focused stopped-Activity case passed **OK (1 test),
  33.019s**, but the subsequent full 21-case rerun retained one timeout in
  `stoppedActivityCancelsPromptAndClosesLateSuccess` during `ActivityScenario.close()`.
  This is an unresolved OEM/test-lifecycle result, not a successful full vivo suite.
- No fresh app/release/lint/verifier build is claimed from this Linux ARM64 sandbox: the
  available AAPT2 is Linux x86_64 and fails to launch. Natural LMK/power-loss/device-transfer,
  Samsung biometric enrollment/invalidation, manual TalkBack/full IME/layout review,
  independent security review and signed/Play release inputs remain open.

## 41. P16 — navigation, recovery-key and provider UX fixes (2026-10-09)

**Implemented; source/JVM verification passed; Android packaging verification remains
AAPT2-blocked in the sandbox.**

- `NavigationBarItem` now explicitly uses `alwaysShowLabel = true`, and its icons expose
  the tab label as content description. Vault, Recovery, Passkeys and Settings labels remain
  visible after selection.
- Recovery key display offers an explicit copy action through the existing
  ownership-aware `SensitiveClipboard`. The copied key is marked sensitive where supported,
  clears after the existing approximately 60-second best-effort window, and the UI warns
  about clipboard history/sync exposure. The key remains one-time display state and is not
  persisted in the vault or backup.
- Recovery copy explains the Android Storage Access Framework provider boundary. Google Drive,
  OneDrive, USB/storage providers and other installed document providers can appear in the
  system picker; the app does not add vendor SDKs, accounts or network sync. Only encrypted
  `.pcbak` bytes are sent to the provider selected by the user.
- Root formatting/type checks, Python checks, six transfer-boundary tests and
  `:app:compileDebugKotlin` pass. `:app:compileDebugAndroidTestKotlin` reaches resource
  processing but cannot launch the cached Linux x86_64 AAPT2 on the ARM64 sandbox. No fresh
  APK/release/lint pass is claimed from this change.

## 42. P16 follow-up — persistent bottom bar and destination panel (2026-10-09)

**Implemented; source/test compilation, debug packaging and Samsung touch UI inspection
passed; pointer-specific hover inspection remains optional.**

- Replaced the per-screen `NavigationBar` with one shared `CompassBottomBar` rendered outside
  the `NavHost` destination transition. Labels are always composed and remain readable while
  selected, hovered, focused or pressed. The bar adds rounded selection/hover surfaces,
  ripple feedback, a pointer hand cursor and a restrained icon lift/scale effect.
- Added a Recovery `ModalBottomSheet` before `ACTION_CREATE_DOCUMENT` that explains device,
  cloud-provider, USB and other document locations. It tells users how to switch providers
  when Android initially opens phone storage; provider selection and encrypted-file-only
  handoff remain in the system picker.
- Updated device-verification recovery journeys for the new **Open Android picker** step.
- `:app:compileDebugKotlin`, `:app:compileDebugAndroidTestKotlin` and
  `:app:compileDeviceVerificationAndroidTestKotlin -PcompassTestBuildType=deviceVerification`
  passed with the temporary compatible AAPT2 setup. `:app:assembleDebug
  -PcompassDebugSuffix=.preview` passed; the build configuration was restored to `.debug`.
- The resulting preview APK installed and launched on Samsung as `com.passkeycompass.preview`.
  The normal production package/data and old Secure Folder `.debug` package were untouched.
- Samsung UI readback confirmed all four bottom labels remain present together and confirmed
  the destination sheet opens and dismisses without launching the picker. A pointer-specific
  hover pass was not available through the touch-only ADB bridge; the source implements hover,
  focus and press states independently of the touch verification.

## 43. P16 follow-up — recovery-key clipboard reliability (2026-10-09)

**Implemented; source/unit/instrumentation compilation and preview packaging passed; latest
Samsung installation is pending device reconnection.**

- Fixed the paste failure: `MainActivity.onStop()` and authenticated-graph disposal no longer
  clear the owned clipboard immediately when the user leaves the app. That was preventing a
  copied recovery key from being pasted into another app. The app still clears its owned clip
  after the approximately 5-minute recovery-key timer (password clips retain the approximately
  60-second timer) and on Activity destruction.
- `SensitiveClipboard.copySensitive()` now confirms that the platform accepted exactly one
  matching text item and returns success/failure without logging the value. Recovery UI shows
  **Recovery key copied** only after confirmation, or **Copy failed — try again** with a manual
  fallback note when the clipboard service rejects the write.
- Added an instrumentation regression for pasteability after Activity stop and retained the
  replacement-clipboard ownership test. Recovery keys can be copied again while displayed,
  cleared immediately with **Clear copied key now**, or pasted into another app within five
  minutes.
- `:app:testDebugUnitTest` and `:app:compileDebugAndroidTestKotlin` passed together in 41s.
  The updated `:app:assembleDebug -PcompassDebugSuffix=.preview` passed in 37s and the
  build configuration was restored to `.debug` afterward.
- The latest install attempt was blocked because Samsung `R52N918J83P` disappeared from the
  host ADB server. The prior preview UI readback passed; the latest clipboard build still needs
  installation and a real cross-app paste check after the device reconnects.

## 44. P17 — secure local-vault erase and modern UI reduction (2026-10-09)

**Implemented; data/app tests, Android test compilation, device-verification compilation and
preview packaging passed; Samsung installation remains pending device reconnection.**

- `VaultEraseController` owns the destructive local boundary. It validates the generation tree,
  deletes Passkey Compass device-key aliases before local vault files, removes active/retained
  generations, known selector temporaries, legacy markers and local unlock settings, and leaves
  external `.pcbak` documents/unrelated root files untouched.
- `DeviceAuthenticator.Operation.ERASE` performs a fresh authenticated local-key operation.
  `AuthenticationViewModel.authenticateForErase()` closes both the fresh proof session and the
  active UI session before running the erase on `Dispatchers.IO`. Successful erase resets the
  app to first-run setup; errors or key invalidation fail closed into recovery-required.
- Settings has a confirmed **Erase local vault** danger-zone action explaining that external
  backups/recovery keys are not deleted and physical flash erasure is not guaranteed.
- Welcome, unlock setup, locked, recovery-required, Recovery and Settings copy was shortened
  into concise hierarchy/cards. The lock screen uses an 88dp tile with a 44dp lock icon; add,
  recovery and danger actions use more specific icons while existing accessibility semantics,
  scrolling and touch-target bounds remain.
- `VaultEraseTest` covers local generation/key removal while preserving unrelated files, and the
  authentication ViewModel regression covers fresh-auth erase returning to first run.
- Debug/unit/Android-test/device-verification compilation and preview packaging passed with the
  temporary compatible AAPT2 setup. The latest preview APK is now installed and launched on
  Samsung as `com.passkeycompass.preview`; erase/paste/UI assertions remain manual.
- Final post-correction reruns passed: app unit tests plus debug Android-test compilation in 21s,
  device-verification Android-test compilation in 35s with the existing deprecation warning, and
  the complete preview package in 23s. The persistent build configuration is restored to `.debug`.

## 45. P17/P11 — Samsung physical erase and focused recovery continuation (2026-10-10)

**Completed for the available Samsung physical scope; clipboard and current release gates remain.**

- The host ADB server at `host.docker.internal:5037` was reachable through the session proxy.
  `host:devices-l` returned Samsung SM-P615 as authorized `device`; vivo was not present in
  that response. The installed `com.passkeycompass.preview` APK SHA-256 matched the current
  workspace P17 preview artifact. Current device-verification APKs were installed only in
  their testOnly package.
- The first current two-case SAF invocation ran in **168.257s**: cancellation passed, while
  export/verify/restore timed out at the final `Vault restored` assertion after the manual
  authentication boundary. The tablet was on the launcher after cleanup with no observed
  crash. A focused rerun of
  `VerificationRecoveryJourneyTest#realSafExportVerifyAndRestore` passed **OK (1 test,
  34.4s)**. The earlier timeout is retained as an execution result and does not invalidate
  the focused pass.
- The P17 preview was manually opened at its configured empty vault. On-device UI inspection
  confirmed all four persistent bottom labels, a scrollable concise Settings hierarchy and
  the separate erase danger card. The confirmation dialog kept Continue disabled until the
  irreversible-action checkbox was selected and explicitly stated that external `.pcbak`
  files and separately stored recovery keys are not deleted.
- After fresh Android authentication and confirmation, the preview returned to first-run
  Welcome. `run-as` found no remaining preview `no_backup` files. A synthetic external backup
  marker remained present after erase and was removed as test cleanup. The normal production
  package/data was not touched.
- The focused recovery-key clipboard class was not packaged in the separately installed
  verification APK and returned **OK (0 tests)**. No real cross-app recovery-key paste pass
  is claimed. The next evidence action is a fresh-kit cross-app paste check, followed by a
  current compatible-host release build/bundle and packaged verifier.

## 46. P16 — recovery-key clipboard physical attempt (2026-10-10)

**Verification pending; no cross-app paste pass established.**

- A fresh synthetic preview account and recovery kit were created through the actual app and
  Android DocumentsUI picker. The provider destination panel and current **Copy recovery key**
  action were reached. No recovery key value was recorded in project output or documentation.
- The preview was backgrounded to Samsung Notes and Google Search text fields. A bounded
  external UI-hierarchy check did not find a recovery-key-shaped value after the paste attempt.
  This is not evidence that the clipboard implementation failed because the external editor
  interaction did not expose a reliable visible result through the ADB path. No clipboard pass
  or expiry result is claimed.
- The preview was force-stopped and cleared, the synthetic generated backup was removed, and
  test packages were cleaned. Normal production app/data and unrelated user applications were
  not touched.
- Resume with a reliable external editable field or the focused instrumentation test on a
  matching debug target. Then run the current release build/bundle and packaged verifier on a
  compatible host.

## 47. P18 — current release verification phase (2026-10-10)

**Historical sandbox blocker; superseded by native Mac verification in section 48.**

- The phase began for a current Android JVM/app/release verification pass and matching
  clipboard instrumentation target. No application source changed.
- The sandbox has no `java` or `adb` executable. A temporary Linux ARM64 JDK 17 was
  reconstructed under `/tmp/omnirush/jdk17` and reports `17.0.20.1`, but the Gradle wrapper
  could not establish a test result: the host-copied Gradle distribution is missing
  credential-named JARs, including `gradle-credentials-api`, and fails with
  `UnknownModuleException` before the build.
- No compatible AAPT2 wrapper, Android platform-tools or executable host SDK is available
  for resource packaging/device execution. The Android transfer-boundary tests passed **6/6**;
  verifier Python syntax/help checks passed. Existing release APK/AAB outputs are historical
  artifacts and were not treated as fresh P18 builds.
- The next action is on the compatible user host: run the exact release command from
  `RELEASE_PREPARATION.md`, refresh APK/AAB/verifier evidence, then build/install a matching
  debug app/test APK and execute the focused clipboard paste/expiry case.

## 48. P18 — native release and cross-app clipboard verification (2026-10-11)

**Completed for current local engineering and isolated API35 execution scope.**

- The native Darwin ARM64 host runs Gradle 9.6.0, Java 25 daemon, Java 17 module
  toolchains and SDK AAPT2 directly. The Linux loader/distribution blockers no longer
  apply to this execution path; no compatibility wrapper or production source fix was needed.
- Fresh `--rerun-tasks` build passed in **2m49s, all 221 tasks executed**: domain/core/
  data/app JVM suites, debug/test APK, minified/resource-shrunk unsigned release APK,
  unsigned AAB and lint. XML: **156 JVM tests**, zero failures/errors/skips (9/18/75/54).
- Packaged manifest/backup exclusions/notices/runtime inventory and 16 KB alignment
  verification passed with **131 runtime components**. Python transfer-boundary tests
  passed **6/6**. Lint: **0 errors, 8 warnings**; remaining KTX warning is on the
  checked synchronous preferences erase, alongside prior freshness/icon warnings.
- Replaced the invalid stopped-UID clipboard read in `PlatformSecurityInstrumentedTest`
  with an actual foreground editable-field paste in `ClipboardReceiverActivity`, which
  exists only in the separate instrumentation APK/UID. The source Activity must be stopped,
  UID separation is asserted, and only synthetic text is used. Normal debug/release
  manifests exclude the receiver; packaged release exported-component checks pass.
- Added real-time expiry/replacement tests. Current default per-test timeout is
  **420000ms**; full device runs include these cases and take approximately eight minutes.
  `RequiresExtendedClipboardWait` can select just the two timers for direct adb runs.
  Interactive credential cases remain explicitly selected separately.
- Final combined connected/lint/release invocation passed in **8m56s**. Fresh connected
  XML verifies **25 tests, zero failures/errors/skips** on isolated AOSP API35 ARM64:
  actual cross-UID recovery-key paste (4.515s), extended recovery-key window/focused
  five-minute expiry (301.292s), password expiry/replacement preservation (126.293s),
  and all current storage/provider/Keystore/lifecycle/accessibility/practice cases.
- Earlier failed executions are retained in `WORK_PROGRESS.md`: invalid background
  clipboard read; receiver compile/layout corrections; missing emulator secure-lock
  prerequisite; and 120s timeouts on real five-minute tests. All are resolved in the
  stated final scope. A synthetic lock was configured only on the temporary emulator.
- Production clipboard behavior, key policy, local/portable formats and UI did not change.
  These tests exercise the real app clipboard owner with synthetic text, not the entire
  one-time recovery-kit UI. Expiry is verified while focused; background access restrictions,
  process death and OEM behavior still limit best-effort clipboard cleanup.
- Samsung is attached but **unauthorized**. No physical package/data was modified in
  this continuation. Hardware paste/full-flow QA, biometric invalidation, broader
  provider/interruption/Android transfer/durability tests, manual TalkBack, independent
  security/advisory review and signed-delivery/publisher/Play requirements remain.
- Fresh unsigned APK SHA-256:
  `15baadc74db61d2418590ebbfd3f2df7cac3231e0dfa64bec248b95436458e79`.
  AAB SHA-256: `82ef40676c81783877c3ea716dbae05f111d4179618cddcfe6eb78fa714e24d4`.
  Full artifact evidence is in `app/build/reports/release-verification.json`.
- **Next:** authorize Samsung USB debugging, check package/signature compatibility,
  rerun matching clipboard fixtures on hardware and continue P11/P15 physical and
  publisher/reviewer gates. The unsigned engineering artifacts are not a public release.

## 49. P19 — Samsung physical clipboard and recovery-screen Copy (2026-10-11)

**Completed for stated Samsung API33/default/actual-Copy and local packaging scope.**

- Samsung SM-P615 was authorized. Existing `.debug` and `.preview` installations had
  different signing records, so QA used a fresh `.releaseqa` package/UID. The new
  validated debug-suffix property keeps default debug/release/verification IDs intact
  and consistently selects the instrumentation target.
- Focused physical cross-UID recovery-key paste passed (8.155s). The first full run
  lost USB and later its UiAutomation connection; a detached device-local controller
  avoided that long-lived host connection. A later password test lost window focus;
  bounded focus waits now gate clipboard writes/reads, with the acceptance/content
  assertions retained. Historical failed invocations remain in WORK_PROGRESS.md.
- Final complete physical default run: **OK (25 tests), 498.388s**, all 25 individual
  success statuses and no failure/skip status. This is direct `am instrument` output,
  not a Gradle-connected XML report. It includes five-minute focused recovery-key expiry,
  password expiry and timer replacement preservation, actual cross-UID paste, storage,
  provider, Keystore metadata/rejection, lifecycle, accessibility and practice tests.
- New testOnly `realRecoveryScreenCopyPastesIntoAnotherAppAndLocksTheVault` passed
  separately: **OK (1 test), 36.65s**, with three manual Android approvals. It used the
  real app/SAF picker to generate a kit containing two synthetic records, authenticated
  the displayed key against that kit, clicked the actual Recovery Copy button and
  checked its success state, pasted the same key into a separate foreground UID,
  confirmed source stop/session closure and locked return, and audited saved state.
- Generated synthetic key material stays inside the device fixture; assertions/selectors
  do not expose it and the host output wrapper redacts key-shaped text. The receiver has
  no persistence. Cleanup removes fixture-owned vault keys/documents. These **26 distinct
  physical cases** close the prior inconclusive Samsung whole-screen clipboard scope.
- Final normal debug/test APK, minified unsigned release APK/AAB, debug lint and testOnly
  verification app/test packaging pass. Lint remains **0 errors/8 warnings**; packaged
  verifier passes with 131 runtime components and default debug ID reads back `.debug`.
  P18's 156 freshly executed JVM tests remain the unchanged production-source baseline;
  P19 does not claim a new JVM execution. Production clipboard/crypto behavior is unchanged.
- Evidence: `app/build/reports/p19-samsung-default-instrumentation.txt` and
  `p19-samsung-password-instrumentation.txt`, plus `release-verification.json` and this
  phase's execution entries. Generated reports can be removed by clean builds.
- Removed only newly installed QA/verification package pairs and their temporary remote
  logs. Package metadata confirms those targets are absent and existing debug/preview
  signatures, versions and user-0 data-inode metadata match the pre-test observation.
- **Remaining:** background/process-death/OEM clipboard cleanup, wider providers and
  recovery interruption/durability/Android transfer matrix, strong-biometric invalidation
  on capable hardware, manual TalkBack/full-layout/IME QA, independent security/advisory
  review, signed delivery/runtime validation and publisher/privacy/Play inputs. The
  available engineering artifacts remain unsigned; P19 is not public-release approval.

## 50. P20 — physical accessibility and responsive layout acceptance (2026-10-11)

**Implemented/verified for stated scope; final device cleanup readback is blocked by USB authorization.**

- Original Samsung user-0 settings were captured: font scale 1.1, automatic rotation 1,
  user rotation 1, physical display 1200×2000 at 240dpi, no size override, accessibility
  disabled and no enabled service. Samsung TalkBack is installed but was initially disabled.
- Added public layout instrumentation that reports actual font scale/orientation/window dp
  and checks Welcome/notices/unlock-choice actions and touch targets. At font scale 2.0:
  tablet portrait 800×1261dp and landscape 1333×728dp and constrained phone portrait
  360×568dp and landscape 640×288dp each pass 7/7. The latter are viewport checks on
  Samsung, not a second physical phone.
- The first constrained check exposed that Settings erase confirmation content had no
  scroll parent at double text. Settings now vertically scrolls both erase and retained-
  storage confirmation content; no destructive boundary changed. Local unit/build/lint/
  packaged verifier checks pass.
- Added authenticated layout/IME fixture coverage with the isolated Vault UI runner.
  Manual prompts were approved. Tablet portrait/landscape and constrained phone portrait
  pass 1/1, including erase cancellation, recovery-panel/generator reachability and
  actual keyboard-visible Save geometry. Phone landscape reaches the editor but the
  generator dialog does not settle in the 640×288dp/2x test harness after test-only
  IME/list synchronization; no product failure is claimed. This narrow fixture remains
  open for a future harness/device pass.
- User manually enabled Samsung TalkBack and reported all Welcome controls, unlock
  choice labels/selected states and bottom navigation announcements correct, with no
  skipped/unlabeled/clipped control. This is manual user evidence, separate from Compose
  semantics automation. TalkBack was scheduled for disable/cleanup.
- Final local command passed: `:app:testDebugUnitTest :app:assembleDebug
  :app:assembleDebugAndroidTest :app:assembleRelease :app:bundleRelease :app:lintDebug`;
  packaged verifier passed with 131 components. Unsigned output is not public-release output.
- Cleanup initially blocked on USB authorization, then completed after reauthorization:
  accessibility was disabled/empty, size reset, font 1.1, user rotation 1 and automatic
  rotation 1 were read back; only `.releaseqa`/`.releaseqa.test` and remote P20 logs were
  removed. Existing debug/preview installations/data remained untouched.
- **Next:** complete cleanup readback, then continue broader provider/interruption/
  biometric/durability tests, independent review, signed delivery and publisher/Play inputs.

## 51. P21 — broader release-hardening and publication-gate preparation (2026-10-11)

**In progress; P20 cleanup is complete.**

- Final Samsung readback passed: accessibility disabled with no enabled service, no display
  size override, font scale 1.1, user rotation 1 and automatic rotation 1. Temporary QA
  package/log cleanup completed; pre-existing debug/preview package records remain outside
  that scope.
- P21 intentionally avoids repeating P18/P19/P20 evidence. Remaining work is broader
  provider/interruption/Android transfer/durability execution where supported, capable-device
  biometric invalidation, independent security/advisory review, current dependency review,
  signed delivery validation and publisher/privacy/Play inputs.
- The available unsigned engineering APK/AAB remain unsuitable for public distribution.
- **Next:** inspect remaining isolated verification selections and release-preparation inputs;
  run the first non-duplicative resilience check or record the external capability blocker.

## 52. P21 — publisher-versioned release artifact verification (2026-10-11)

**Completed for local artifact/version scope; signed Play release remains blocked on publisher inputs.**

- Fresh Gradle command with `-PcompassVersionCode=1 -PcompassVersionName=1.0.0` passed
  all 221 tasks in 2m56s, including domain/core/data/app JVM tests, debug/test APK,
  minified release APK, AAB and lint. Lint is 0 errors/8 warnings; Python verifier tests
  pass 6/6.
- Packaged verifier passes for application ID `com.passkeycompass`, version code 1,
  version name 1.0.0, 131 runtime components, explicit backup/cleartext policy, allowed
  permissions/components and 16 KB native alignment. Unsigned artifact hashes are recorded
  in `WORK_PROGRESS.md` and `app/build/reports/release-verification.json`.
- No `PC_RELEASE_*` signing environment variables are present. No production keystore or
  signing secret was generated/read/stored. The unsigned APK/AAB cannot be uploaded to
  Play as the final release.
- Privacy asset, notices and dependency inventory are packaged, but the legal publisher,
  privacy/support URLs, Data Safety answers, Play app ownership, signing enrollment,
  vulnerability review and independent security assessment remain external gates.
- **Next:** receive protected publisher signing/version inputs and approved Play metadata;
  produce a signed AAB, validate its signature/delivery artifacts and complete the final
  publisher review. Broader capable-device/interruption/provider evidence remains separate.

## 53. P22 — college-project demo and handoff scope (2026-10-11)

**Completed for the college-project handoff scope; Play Store publication is deferred by project direction.**

- The current deliverable is a reproducible native Android college project, not a Play
  submission. Unsigned debug/release engineering artifacts are acceptable for local demo,
  classroom review and source handoff; no production signing secret is required now.
- Play Console ownership, publisher identity, hosted privacy/support URLs, Data Safety
  submission, store listing, signed delivery and Play upload remain future work only if
  the project later becomes a public release.
- The engineering evidence remains valuable: encrypted local vault, recovery flow,
  Samsung physical validation, accessibility checks, JVM/device tests, packaged manifest
  and backup-policy verification.
- **Next:** use `docs/COLLEGE_PROJECT_HANDOFF.md` for setup, demo and evidence instructions.

## 54. P23 — GitHub/development/testing/distribution readiness audit (2026-10-11)

**Completed for the in-place audit scope; repository creation and remote setup remain blocked on the absent `.git` directory.**

- No Git repository, commit history, tracked-file set or remote is present in the workspace.
  No repository was initialized during this audit.
- The root `.gitignore` now also excludes `.idea/`, `*.iml`, `.cxx/` and
  `externalNativeBuild/`; existing `build/`, Gradle/Kotlin cache, `node_modules/`,
  `local.properties`, keystore and environment-file coverage remains in place.
- No signing keys, keystore properties, PEM/P12 files or other production key material
  were found. Synthetic credentials remain in reference/demo fixtures as documented.
- The narrow Vite security update changed `vite` to `^8.0.16` and refreshed the lockfile's
  patched PostCSS/source-map-js resolutions. `corepack pnpm@10.34.3 install --frozen-lockfile`,
  `corepack pnpm@10.34.3 build` and `corepack pnpm@10.34.3 exec tsc --noEmit` passed;
  `corepack pnpm@10.34.3 audit --audit-level=high` reports no known vulnerabilities. The
  configured `.mise.toml` requires Node 22, but `mise` is not installed on this machine;
  the successful local build used the available Node 26.
- `./gradlew --version` passed with Gradle 9.6.0, launcher JDK 17 and Java 25 daemon
  criteria. `./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease
  bundleRelease --no-daemon` passed in 1m46s. Lint remains 0 errors/8 warnings.
- `python3 -m unittest discover -s tools -p 'test_*.py'` passed 6/6. The packaged
  verifier passed with 131 runtime components, explicit backup/cleartext policy and 16 KB
  native alignment. The current unversioned unsigned artifact hashes are recorded in
  `app/build/reports/release-verification.json`.
- No top-level project `LICENSE`, `.github/` workflow directory or `CONTRIBUTING.md` was
  inferred/added. The existing `.gitattributes` contains Git LFS rules; decide whether to
  retain those rules before the first GitHub commit. A project license is also a repository
  ownership decision and was intentionally not invented during this audit.
- **Next:** initialize/attach the intended Git repository only when the owner is ready,
  review the first staged file list for generated/synthetic content, and use the college
  handoff for APK distribution. Public-release signing, vulnerability review and broader
  security/device gates remain deferred.

## 55. P24 — production-oriented workspace naming and cleanup (2026-10-11)

**Completed for naming, cleanup and post-change verification scope.**

- The outer workspace is now `passkey-compass/`. The native Android project remains
  `passkey-compass-android/` with standard `app`, `core`, `data` and `domain` modules.
- The root preview package is now `passkey-compass-preview`, the Vite fallback title is
  `Passkey Compass Preview`, and the Gradle project name is `passkey-compass`.
  The archived Figma export remains unchanged so its provenance and historical source are
  preserved.
- Removed generated/local outputs and metadata: build directories, `dist/`, Gradle/Kotlin
  caches, Android Studio `.idea/`, Python bytecode, non-archive `.DS_Store` files and the
  empty agent-state directory. `local.properties` and `node_modules/` remain ignored local
  development state. Archived Figma `.DS_Store` files remain under the checksum-covered
  archive.
- Removed the duplicate root Android font-license copy. The packaged canonical license is
  `passkey-compass-android/app/src/main/assets/geist-ofl.txt`.
- After the rename and cleanup, the locked root install/build/typecheck, root dependency
  audit, Android Gradle build, six Python tooling tests and packaged release verifier passed.
  Generated outputs were removed again after verification.
- **Next:** initialize/attach Git only when ready, inspect the first staged file list, and
  decide repository ownership/license metadata before the first GitHub commit.

## 56. P25 — comprehensive completion and release-readiness verification (2026-10-11)

**In progress.** The user requests completion of known engineering/testing gates and future
release preparation. P22's narrow college-only deferral is historical; actual Play submission
and GitHub upload still await the owner's decision. Use `COMPLETION_CHECKLIST.md` as the work
queue and `WORK_PROGRESS.md` for failed attempts, commands and precise verification scope.

- Current toolchain: minSdk30/compileSdk37/targetSdk37, Gradle9.8.1 (distribution SHA pinned),
  AGP9.4.1, Kotlin2.4.21, Compose BOM2026.09.00, Tink1.23.0/protobuf-java4.33.6,
  UI Automator2.4.0 and test-coroutines1.11.0. The production resolved-coroutines version
  remains1.9.0. Protobuf notice provenance was updated against upstream license text.
- Local evidence: 156 JVM tests (domain9/core18/data75/app54), zero failures/errors/skips;
  changed app suite reran after UI fixes, unchanged suites retain their earlier P25 clean
  run. Debug/test and unsigned minified APK/AAB build; lint reports 0 errors/0 warnings.
  Packaged verifier passes with 131 runtime components and 16KB native alignment.
- `tools/verify_dependencies.py` performs a fail-closed exact-Maven OSV lookup against
  the generated release inventory. Trusted-CA invocation uses `SSL_CERT_FILE=/etc/ssl/cert.pem`
  on this Mac. Current result: no known advisories for131 components. Python tooling tests
  pass 18/18, including eight negative artifact-policy checks. Neither check is independent
  review or release approval.
- Explicit user's Lock calls `SensitiveClipboard.clearIfOwned()` before closing the session.
  Background lock still permits bounded cross-app paste. Clipboard erasure remains subject
  to Android focus/process restrictions; no unconditional OS-level erasure is promised.
- `CompassShell` consumes Scaffold/IME insets and hides fixed bars while the keyboard is
  visible, leaving editing space on short screens. Dismissing the keyboard restores tabs.
  Generator title now scrolls with its options, retaining heading and pane-title semantics.
- API37 real-authenticated five-case graph passes together (245.357s): inactivity, keyboard
  and dialogs, CRUD/generator/reveal/copy/delete/manual lock, background/recreation saved-state
  audit, and navigation draft disposal. Explicit Lock's clipboard regression is covered.
- Exact **640×288dp landscape/2x** and **360×640dp portrait/2x** fixtures pass including Save
  above a real visible IME. Test checks dimensions and waits for platform IME insets to settle.
  This closes the emulator generator fixture, not all physical accessibility/IME coverage.
- Final current default runs pass 27/27 on API37 (572.785s) and Samsung API33 (508.509s).
  Four explicit emulator credential cases also passed in P25 before the subsequent UI
  changes. Earlier focus/practice failures remain in the execution log.
- Isolated real SAF export/verification/restore/cancellation passes 2/2 (98.541s). Controlled
  foreground/background process kills verify new locked processes, saved-state exclusions,
  same OS-saved task restoration and fresh-authenticated reopen (15.253s/13.664s). Killed
  preparation probes are not JUnit passes. Actual recovery-screen Copy into another UID and
  synthetic device-key loss pass 2/2 (58.056s). Provider fixture is isolated, not a cloud service.
- API37 test automation now waits for the observed SystemUI Compose PIN pad and taps its
  controls; physical authentication stays manual. SAF return polling tolerates an absent
  Compose root only within its bounded deadline. No production authorization was relaxed.
- Session-created QA packages and emulator credential are removed. Native size/density/font/
  rotation are restored; test stay-awake disabled. Emulator screen timeout remains 600000ms
  because its pre-session value was not recorded. Existing Samsung preview remains installed.
- Remaining gates include minimum-SDK/other-device regressions, physical authenticated/2x/
  TalkBack coverage, real-provider/durability/current cross-device recovery, signed delivery
  rehearsal, independent assessment and owner-supplied release inputs. Preserve original
  reference archives and existing device vaults; use isolated QA packages and synthetic data.

## 57. P25 — signed 1.0.0 app delivery (2026-10-12)

**Signed installation candidate verified and installed.** P25's broader external/public-release
matrix remains open. Exact failures, fixture corrections and executions are in `WORK_PROGRESS.md`.

- App defaults are versionCode2/versionName1.0.0. Production crypto, vault formats, authentication
  and clipboard policy are unchanged in this continuation. QA now guards focus/keyguard before
  treating clipboard reads as expiry, scrolls virtualized rows, compares query characters rather
  than IME styling, and waits for actual IME dismissal and stable picker geometry.
- Newly established API30/API35 emulators each passed27 default cases (520.91s/556.369s);
  Samsung current whole default run passed27/27 (514.79s). Authenticated whole graphs pass5/5
  on API30 (204.361s), API35 (241.228s) and Samsung (153.843s). API30 applicable real-credential
  cases pass3/3; API35 passes4/4. Historical API37 evidence remains in section56.
- Samsung real SAF pair passes2/2 (74.526s), real recovery Copy/key-loss2/2 (30.276s), and
  controlled foreground/background death/same-task restore plus fresh-auth reopen pass in one
  process controller run (7.72s/7.753s cold checks). Test provider is isolated, not cloud evidence.
- Samsung authenticated2x portrait/landscape IME/layout checks pass23.553s/21.586s. Owner reports
  signed-app TalkBack acceptance for setup/account/detail/show-hide/Recovery sample/Settings;
  broader real-backup TalkBack remains a separate gate. Original display/accessibility settings restored.
- User authorized a permanent RSA4096 signing identity stored outside source and protected by the
  owner's credential manager. Exact paths, credential-manager identifiers and certificate
  fingerprints are intentionally omitted from tracked documentation. `tools/release_signing.py`
  refuses replacement and supplies secrets via env/stdin, disables Gradle configuration cache and
  never creates an on-disk password file.
- `ReleaseDeliveryJourneyTest` drives the separate non-debuggable release through public
  accessibility, with allowlisted disposable emulators and expected version/certificate checks.
  It uses no release-side test hooks. Owner-signed v1→v2 split updates preserve the exact password
  and require fresh auth on API30/API35 (23.091s/24.227s). Debug-only package visibility enables
  the QA UID to inspect release metadata; it is not in the release manifest.
- Final signed APK/AAB build passes2m13s; APK and AAB JAR signatures, bundletool and packaged
  checks pass. Final JVM/lint command passes51s, JVM tasks up-to-date (156 existing tests), lint0/0.
  Python tooling28/28; fresh exact-Maven OSV scan131 components has no known advisories.
- `tools/export_release_evidence.py` checks exact signed/versioned identities, current inventory
  advisory coverage and required evidence before atomically exporting the app and source hashes.
  `releases/` is ignored generated delivery output outside Gradle-clean directories.
- Signed main app installed on Samsung; existing preview retained. Temporary hardware QA apps
  removed after USB reconnection. Owned emulator test apps/credentials removed and emulators stopped.
- Strong biometric unavailable on Samsung (status12). Capable hardware, broader provider/device-loss/
  transfer/current two-device evidence, independent review and publisher/Play inputs remain external
   gates. No public submission, independent assessment or GitHub upload is claimed.

## 58. P26 — truthful clipboard actions and signed 1.0.1 update (2026-10-12)

- `SensitiveClipboard.copyPassword` now returns confirmed acceptance through `VaultWorkspace`
  to account details. Rejected/unconfirmed copies show a retryable message, never “Password copied”.
  Recovery's explicit Clear also checks its Boolean result and retains retry on failure.
- The main-thread `ClipboardOwnership` controller holds bounded random labels, monotonic deadlines
  and cancellable callbacks, never secret values. A failed/unconfirmed replacement cannot cancel
  the earlier clip's timeout; a possibly accepted replacement also retains its own cleanup.
  Confirmed ownership includes label and contents from one platform readback.
- Runtime clipboard failures are contained. Clearing preserves foreign entries and retains
  ownership if the clear is unconfirmed. Expired cleanup denied in the background is retried by
  `MainActivity.onWindowFocusChanged`; this does not shorten active one-/five-minute paste windows.
  OS restrictions, clipboard history/sync and process death still prevent guaranteed erasure.
- 66/66 app JVM tests pass, including 12 deterministic platform-failure/deadline cases. Two
  synthetic isolated Compose feedback tests pass on Samsung, plus five real platform cases.
  The physical password-expiry test was interrupted by foreground loss; its unchanged strict
  test passed on API35 (130.742s). Eight distinct targeted cases pass across targets; prior full
  authenticated/device matrices remain P25 evidence, not fresh P26 execution.
- Lint reports no issues. Python tooling30/30 includes parameterized release-export version/path
  boundaries. App/signing defaults are code3/name1.0.1; exports now require explicit version
  arguments matching the verified artifact and refuse an existing destination.
- Permanent-key signed APK/AAB build, APK certificate, JAR verification, bundletool validation/
  manifest metadata and signed split install/launch pass. Fresh OSV lookup covers131 exact runtime
  components with no known advisories. JAR verifier warnings and exact commands are retained in
  `WORK_PROGRESS.md`; the handoff distinguishes smoke checks from authenticated graph execution.
- Samsung update uses `adb install -r --user 0`; code3/name1.0.1, UID10829 and original first-install
  time are verified. Launch passes; user vault contents were not read. Main and existing preview
  remain; temporary QA/disposable emulator app are removed and the owned emulator stopped.
- Versioned delivery is `releases/PasskeyCompass-1.0.1/`, exported with160 source identities;
  the prior1.0.0 snapshot is retained.
  Current signing paths/hashes are in `RELEASE_HANDOFF.md`. External publication/review gates are
  still tracked by `COMPLETION_CHECKLIST.md`.

## 59. P27 — recovery cancellation and 1.0.2 completion delivery (2026-10-12)

- Added an explicit Cancel backup creation action during PREPARING. It revokes the ceremony
  generation and returns to Recovery with a partial-encrypted-file notice. A provider may
  finish its blocking I/O later, but cannot publish its key or declare a successful kit.
  The app does not automatically delete a provider-owned document. Stale Cancel is ignored
  after SHOW_KEY so it cannot discard a completed one-time key display.
- Current app JVM68/68 includes cancellation/no-late-key/buffer cleanup, retry and stale-action
  tests. Seven API35 instrumented cases pass12.399s: one delayed non-cooperating provider UI
  cancellation, public About/navigation and five ContentResolver adapter cases. Lint0/0.
  Unchanged core/domain/data tests remain up-to-date (combined JVM evidence170).
- Debug/default test and current deviceVerification app/test packaging pass; physical
  real-authentication matrices were not repeated. Python tooling30/30 passes after expanding
  evidence export to include prepared publishing copy and the exact privacy asset.
- About reads installed package metadata and shows1.0.2/code4. Privacy text describes both
  secret-copy windows, background/process limits, local erasure and cancelled-file handling.
  `PUBLISHING_PACKAGE.md` includes store description/support FAQ/source-derived form facts;
  actual publisher/contact/license/hosting/Play inputs remain owner-controlled.
- Signed APK/AAB build2m14s, signature/certificate checks, bundletool validation/version metadata
  and signed split installation pass. The actual minified release opens About and shows the
  installed version. Fresh131-component advisory scan reports no known advisories. Existing
  JAR manifest-order/self-signed/time-stamp notices are recorded, not hidden.
- Samsung same-key `install -r --user 0` updates code3→4, retains UID10829 and original first-install
  time, and cold launch succeeds. No physical credential or user-vault inspection occurred.
  Versioned delivery is `releases/PasskeyCompass-1.0.2/`; prior snapshots remain intact.
