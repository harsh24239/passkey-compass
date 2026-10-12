# Passkey Compass

The workspace folder is `passkey-compass/`. The production Android project is
[`passkey-compass-android/`](passkey-compass-android/README.md); the remaining folders are
retained design/reference material or development tooling.

**Develop the native Android app in [`passkey-compass-android/`](passkey-compass-android/README.md).**
Read [`docs/PROJECT_CONTEXT.md`](docs/PROJECT_CONTEXT.md) for completed work and current
verification scope. The owner-signed **1.0.2** app is installed on Samsung; the installable
APK/AAB and signing instructions are in [`docs/RELEASE_HANDOFF.md`](docs/RELEASE_HANDOFF.md).
Independent security review and public-distribution gates remain explicit in the checklist.

For professor/GitHub submission, use [`docs/EVALUATION_SUBMISSION.md`](docs/EVALUATION_SUBMISSION.md)
and attach `PasskeyCompass-1.0.2.apk` from the local `releases/` folder to a GitHub Release.
Keep the source in one GitHub repository; use the separate `PasskeyCompass-Professor-Submission-1.0.2`
folder on the Desktop only as a small APK/document delivery package.

Track phase status, executed checks, blockers and the next resume action in
[`docs/WORK_PROGRESS.md`](docs/WORK_PROGRESS.md). Update that log immediately when
a phase starts, is implemented, or is verified/blocked.

## Folder guide

### Native application

- `passkey-compass-android/app/` — Android integration, navigation, Compose screens, resources.
- `passkey-compass-android/core/` — shared security primitives and tests.
- `passkey-compass-android/domain/` — vault models, validation, generator policy, and tests.
- `passkey-compass-android/data/` — session-bound encrypted persistence, portable backup/restore, checked-kit metadata, and explicit retained-storage cleanup.
- `passkey-compass-android/gradle/` — version catalog and required Gradle wrapper files.

### Design and prototype references — not production storage

- `passkey-compass-ui-reference/` — extracted screens, copy, components, tokens, and offline previews.
- `passkey-compass-figma-original/` — original archived export; preserve files and provenance checksums.
- `passkey-compass-prototype-demo/` — isolated fake browser simulator.
- `src/` and the root Vite/package files — existing Figma Make preview, kept at their current paths so the preview and extraction tools continue to work.

Use only synthetic credentials in all prototypes and fixtures. These folders are retained for unfinished Android flows and visual fidelity, not used as the production security architecture.

### Documentation and tooling

- `docs/` — progress, architecture decisions, and earlier design audits.
- `tools/` — reference extraction/rendering scripts with existing relative paths.
- `passkey-compass-android/tools/verify_release.py` — native packaged release artifact checks.
- `passkey-compass-android/tools/verify_dependencies.py` — fail-closed exact-version Android dependency advisory lookup.
- `passkey-compass-android/tools/verify_device_journeys.py` — isolated testOnly real SAF/process-death controller with manual physical authentication.
- `passkey-compass-android/tools/release_signing.py` — owner-authorized Keychain-backed signing.
- `passkey-compass-android/tools/export_release_evidence.py` — fail-closed signed artifact/evidence export.
- `releases/` — ignored delivery packages retained outside Android build-clean paths.
- `docs/EVALUATION_SUBMISSION.md` — clean GitHub/professor handoff and upload checklist.
- `.figma/`, `.cursor/`, `AGENTS.md`, `CLAUDE.md` — local workspace integration/development instructions;
  excluded from the GitHub evaluation source by `.gitignore`.

## Build and test

Open `passkey-compass-android/` in Android Studio, or use its Gradle wrapper. See the [Android README](passkey-compass-android/README.md) for SDK configuration.

On this Mac, select the installed JDK for the current shell:

```sh
export JAVA_HOME="/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"
cd passkey-compass-android
./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:assembleDebugAndroidTest :app:assembleDebug :app:assembleRelease :app:lintDebug --no-daemon
```

## Keep the workspace clean

- `build/`, `.gradle/`, `.kotlin/`, and `.DS_Store` are generated and ignored. Build/cache folders reappear normally when Gradle runs.
- APKs and test reports are generated under Android module `build/` directories, not permanent source artifacts. Regenerate them with the command above after cleanup.
- Keep `passkey-compass-android/local.properties`: it locates this machine's SDK and is ignored. Keep `local.properties.example` for other machines.
- Keep `node_modules/` while using the web preview/reference tooling; it is ignored and is not Android application code.
- Preserve the Gradle wrapper JAR, dependency lockfiles, fonts/assets and their licenses, test sources, and original reference files.
- To remove ordinary Android build outputs, run `./gradlew clean` inside `passkey-compass-android/`. Do not remove caches while a build is running.

## Latest continuation checkpoint

**P27 signed1.0.2 update installed:** cancellable backup creation, installed-version display
and accurate privacy notice. App JVM68/68, tooling30/30, lint0/0 and seven focused API35
cases pass; signed artifact/advisory and same-UID Samsung update checks pass. Listing/support
copy is prepared in [`docs/PUBLISHING_PACKAGE.md`](docs/PUBLISHING_PACKAGE.md). Context section59
and the [release handoff](docs/RELEASE_HANDOFF.md) give exact scope and current artifacts.

**Earlier P26 signed1.0.1 update:** truthful clipboard feedback and failed-copy cleanup,
66 passing app JVM tests,30 Python tests, lint0/0 and signed artifact/advisory checks.
Eight distinct targeted UI/platform cases pass across Samsung/API35. Same-key in-place
Samsung update and API35 bundletool smoke launch pass. See context section58 and the
[release handoff](docs/RELEASE_HANDOFF.md) for the current artifact paths and exact scope.

**Earlier P25 signed1.0.0 delivery baseline:**156 JVM evidence,28 Python tests, lint0/0 and
owner-signed APK/AAB checks pass. Current default27/27 and authenticated5/5 suites pass on
API30/API35/Samsung; prior API37 P25 evidence remains. Physical SAF/Copy/key-loss/process restart,
2x layouts and owner-reported TalkBack sample walkthrough pass. Signed split updates preserve
vault data on API30/API35. Fresh OSV lookup reports no known advisories for131 components.
See [`docs/RELEASE_HANDOFF.md`](docs/RELEASE_HANDOFF.md),
[`docs/COMPLETION_CHECKLIST.md`](docs/COMPLETION_CHECKLIST.md) and context section57 for
artifacts/signing and remaining independent-review, broader external-matrix and publisher gates.

### Earlier P18–P20 evidence

**P20 completed for physical accessibility/responsive scope on 2026-10-11:** Samsung
public/double-text portrait/landscape and manual TalkBack checks pass for Welcome,
unlock choices and bottom navigation. Authenticated tablet portrait/landscape and phone
portrait layout/IME checks pass; one constrained phone-landscape generator fixture remains
a narrow test-harness limitation. Cleanup was completed after USB reauthorization. See
`docs/PROJECT_CONTEXT.md` section 50 and `docs/RELEASE_PREPARATION.md`.

**P18 completed for local build and API35 emulator scope on 2026-10-11:** 156 freshly
executed JVM tests, 25 executed Android tests with zero failures/errors/skips, fresh
unsigned minified release APK/AAB, lint 0 errors/8 warnings and packaged artifact checks.
Cross-app recovery-key paste into a separate UID and real-time focused expiry/replacement
checks pass. Java 25 is required by the Gradle daemon criteria; modules target Java 17.
Samsung was unauthorized at P18; P19 now verifies its selected physical scope. Independent review, remaining
physical QA and publisher/signing/Play gates remain. See `PROJECT_CONTEXT.md` section 48
and `RELEASE_PREPARATION.md` for current commands (device tests need a 420000ms timeout).

**P20 accessibility scope:** Samsung public/double-text portrait/landscape and manual
TalkBack checks pass for Welcome, unlock choices and bottom navigation. Authenticated
tablet portrait/landscape and phone portrait IME/layout checks pass; one constrained
phone-landscape generator fixture remains a narrow test-harness limitation. Final QA
cleanup was completed after Samsung USB reauthorization.

For the classroom build, demo flow, verification commands, artifact paths and academic
limitations, use [`docs/COLLEGE_PROJECT_HANDOFF.md`](docs/COLLEGE_PROJECT_HANDOFF.md).

### Historical device/build checkpoints

P11's early-AAD authentication defect is fixed and verified without changing key policy
or v1 formats. Earlier `docs/PROJECT_CONTEXT.md` section 24 records **154 JVM tests**, **24 distinct
Android cases on API35** (20 default selected + 4 interactive); the same four interactive
cases pass on API37 with optional Google background services disabled in that disposable
AVD. Debug/test/minified-resource-shrunk unsigned release APKs, unsigned AAB and lint
(**0 errors, 7 warnings**) pass. Packaged policies/notices/inventory/16KB native alignment
checks pass with 131 resolved runtime components. P13/P15 code-only refinement, P14
modern app-specific wording, P11/release baseline, Samsung process/SAF re-verification
and Android backup eligibility are recorded in PROJECT_CONTEXT.md sections 36–39.

Earlier **section 25** adds three real-authentication vault UI/lifecycle cases on
physical API36 and real one-minute foreground auto-lock on controlled API35. The
20-case default API35 suite reran; native/test/release/lint/artifact checks passed.
**Section 26** verifies all four isolated vault cases on physical Samsung
API33 across recorded runs, including real one-minute foreground auto-lock. Test-only
lazy-result scrolling corrected search visibility; test APK/lint passed. The earlier
vivo device's unexpected idle touchscreen input remains its separate unresolved issue.

Latest **sections 36–39** record current Samsung SAF/process-lifecycle checks and the
non-destructive Android backup eligibility result after the P14 modern product-copy
scope. Samsung real SAF recovery/cancellation, artificial foreground/background abrupt
process death, same OS-saved task/Bundle restoration, fresh authenticated cold reopening
and package exclusion from Android backup all pass. Killed preparations are not JUnit
passes; the picker uses an isolated synthetic DocumentsProvider. Final normal checks
passed in **3m 19s**: 154 JVM baseline
(app 53 reran/others up-to-date), 20 reexecuted default API35 cases, debug/test/verification
APKs, rebuilt unsigned minified APK/AAB, lint **0 errors/7 warnings** and packaged
verifier. Normal debug/release exclude verification components/coroutine-test handler.

Broader biometric/invalidation/OEM/provider/other sensitive interruption states, natural
LMK/power-loss, full Android transfer/restore runtime behavior, manual TalkBack/layout/
IME, independent review and publisher/signing/Play inputs remain pending. Android
backup eligibility is verified, but it is not a full transfer pass.
The historical P14 study material is not being reproduced; modern app-specific copy
is the adopted product scope. Exact results/resume steps are in
`docs/WORK_PROGRESS.md`; release/evidence handoff is in
[`docs/RELEASE_PREPARATION.md`](docs/RELEASE_PREPARATION.md) and
[`docs/SECURITY_EVIDENCE.md`](docs/SECURITY_EVIDENCE.md). The app is not public-release ready.
