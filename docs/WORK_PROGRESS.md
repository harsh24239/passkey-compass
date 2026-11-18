# Passkey Compass — Work Progress

- **Last updated:** 2026-11-17
- **Production project:** `passkey-compass-android/`
- **Latest completed scope:** P33 version 1.0.2 task-based guide with annotated HD screenshots
- **Active phase:** P33 — Completed for the guide revision
- **Next action:** Submit the verified 16-page PDF with the signed APK. Keep the Word copy for future revisions.

This is the maintained phase-by-phase execution log. Read it together with
[`PROJECT_CONTEXT.md`](PROJECT_CONTEXT.md), which contains the architecture, security model and
detailed verification history. Continue from the checkpoint below rather than restarting
completed work.

## How to maintain this log

- At phase start, mark it **In progress** and name the active phase above.
- After implementation, record the changes immediately. If required checks have
  not passed, use **Implemented — verification pending**, not Completed.
- After checks finish, record the exact commands, results and any blockers before
  starting another phase. Mark **Completed** only for the stated, verified scope.
- If interrupted or blocked, record what is implemented, what remains, the last
  successful check and the exact resume action. Do not wait until session end.
- Update the date, current checkpoint, next phase and relevant roadmap entries.
  Keep previous execution entries; add corrections rather than erasing history.
- Update `PROJECT_CONTEXT.md` when architecture, security behavior or the overall
  implementation/verification checkpoint changes materially.
- Never include credentials, recovery keys, raw key material or sensitive provider
  identifiers in this log. Distinguish JVM tests, instrumentation compilation and
  actual device execution.

**Statuses:** Pending · In progress · Implemented — verification pending ·
Completed · Blocked. Completed implementation phases do not imply release approval;
device verification and security/release work have their own pending phases.

## Current checkpoint

- **P33 started (2026-11-17):** The owner requested a more polished and complete first-time guide, with research on user manuals and HD native screenshots with arrows. Reviewed P32 deliverables and their original 1080 × 1920 Android captures. Consulted the Microsoft Writing Style Guide, Google developer documentation guidance, and Apple's iPhone User Guide. The planned revision uses short task-based procedures, zoomed native UI crops, and numbered arrows tied to relevant steps.

- **P33 implemented, verification pending (2026-11-17):** Rebuilt the guide into a 16-page task sequence with a first-session route, annotated tab map, clickable contents and return links, separate backup creation and verification procedures, and symptom-based help. Composed cropped native screenshots from the original lossless 1080 × 1920 PNG captures, with numbered arrows positioned at actual controls. Reviewed the current vault maintenance and privacy implementation and added the checked-kit prerequisite for clearing retained storage. First DOCX render produced 16 pages. Applied crop and wording corrections after the visual review; final Word render, lossless PDF export, structural checks, and delivery remain pending.

- **P33 completed (2026-11-17):** `render_docx.py ... --output_dir /private/tmp/passkey-guide-hd/word-final --emit_pdf` and the bundled headless Writer export with `UseLosslessCompression=true` and `ReduceImageResolution=false` passed. `pdftoppm -r 145 -png` produced 16 visually reviewed final pages. `check.py` confirmed matching Word/PDF text and pagination, 15 contents targets, 15 back links, five external references, and 16 lossless graphics including 14 at 2280 px wide. `a11y_audit.py` found zero issues in the Word copy. Replaced the two P32 guides beside the APK and verified both by `cmp`. P33 reused P32 emulator captures; no new runtime, JVM, or instrumentation test was run. No application source or release artifact change was needed.

- **P32 started (2026-11-17):** The owner requested real app images in the guide. The supplied APK and P31 disposable emulator tooling are available. The signed release explicitly applies Android screenshot protection. Capture work will use a separately signed temporary copy of the exact submitted APK and limit the adjustment to the capture flag. The submitted APK and production source are the reference for the guide.

- **P32 implemented, verification pending (2026-11-17):** On the separate API 35 emulator `emulator-5578`, collected native screenshots through `adb exec-out screencap -p`. Compared the two APKs after signing: 383 non-signature entries are byte-identical; only one instruction byte changed outside the DEX integrity header, passing zero to the screenshot flag call in the temporary copy. `apksigner verify` and `zipalign -c -P 16 4` passed for the copy. The capture walkthrough exercised first-time setup, vault search, account creation and generator, locking, sample recovery, passkey guidance, settings, an encrypted synthetic backup and same-device restore. A first backup capture was rejected by key verification; a fresh fictional kit and bounded segmented key entry completed the capture. The revised authoring layout uses the real app captures and the existing Android installation captures. No screenshots show an exposed password or recovery key. Release hash is unchanged; render and delivery checks remain pending.

- **P32 completed (2026-11-17):** `render_docx.py ... --output_dir /private/tmp/passkey-guide-capture/delivery-render --emit_pdf` produced a visually reviewed 11-page A4 guide. The PDF structure check passed ten contents destinations and two external links. The DOCX contains 12 graphics with alternative text; `a11y_audit.py` reported zero findings. The revised Word and PDF files replaced the P31 copies beside the official APK, and `cmp` passed for both copies. `adb -s emulator-5578 uninstall com.passkeycompass` and `adb -s emulator-5578 emu kill` removed the capture-only install and stopped that emulator. The signed APK has the original SHA-256 digest; no production source or security behavior changed. No JVM or instrumentation suite was required for this documentation revision.

- **P31 started (2026-11-17):** User requested an illustrated first-time installation and feature guide for academic submission. Native project context and prior 1.0.2 release evidence have been reviewed. Existing Android SDK tools and emulator images were found. The sandboxed `adb devices -l` could not start the localhost listener (`Operation not permitted`); an approval request for `adb start-server` was issued.

- **P31 implemented, verification pending (2026-11-17):** Drafted an illustrated Word guide from the native Kotlin UI and supplied 1.0.2 APK. `aapt2 dump badging` confirmed `com.passkeycompass`, 1.0.2/code 4 and minSdk 30; `apksigner verify` passed. Existing emulator definitions were present but system image directories were empty. A disposable AVD could not boot before provisioning. Approved `sdkmanager --sdk_root=/private/tmp/passkey-guide/sdk 'system-images;android-35;google_apis;arm64-v8a'` is downloading the image. `MainActivity` applies `FLAG_SECURE`; the guide uses labeled illustrations for protected app views. PDF rendering and device execution remain pending.

- **P31 guide and initial emulator verification (2026-11-17):** The temporary SDK install finished. The isolated API 35 emulator (`emulator-5576`) booted with `-no-window -no-snapshot -gpu swiftshader_indirect`. Installed the supplied APK through Android Downloads and the system installer. `adb -s emulator-5576 shell dumpsys package com.passkeycompass` confirmed code 4/name 1.0.2. The UI probe opened the first vault via Android screen lock, generated and saved a fictional account, revealed and hid its password, confirmed clipboard copy, and locked and unlocked the vault. `practice_probe.py` verified two fictional sample accounts, Passkey guidance, the default auto-lock label, and the version in Privacy and open-source notices. `adb exec-out screencap -p` showed a black app content area, so the guide combines actual Android installer captures with labeled illustrations. An early pre-boot push, the first UI dump transport, an installer timing attempt and a density change during authentication interrupted their probes; later attempts passed. No JVM suite or instrumentation APK was run for this documentation scope.

- **P31 document checks (2026-11-17):** `render_docx.py ... --output_dir /private/tmp/passkey-guide/delivery-render --emit_pdf` produced 11 visually reviewed A4 pages. The final PDF structure check confirmed 10 working contents links and two Android reference links; the Word document has 11 images with alt text. `a11y_audit.py` reported zero high, medium or low findings. Both versions were placed beside the APK in `PasskeyCompass-Professor-Submission-1.0.2`; `cmp` passed for both copies. A synthetic full backup and restore probe is in progress.

- **P31 completed (2026-11-17):** `backup_probe.py` saved and confirmed a fictional `.pcbak` through Android's picker, reopened and authenticated it independently, then authorized replacement and showed the restored account after re-unlock. The first probe paused on the system picker's uppercase `SAVE` control; the resumed probe completed. Runtime evidence is from a disposable Android 15 emulator and covers the walkthroughs listed above, including same-device replacement. Biometric hardware, additional storage providers and cross-device restore were outside this document walkthrough. `adb -s emulator-5576 emu kill` stopped the temporary emulator; `pnpm lint:md` passed 28 files with zero errors and `git diff --check` passed. APK and application source were unchanged. The final PDF and Word guide are ready beside the APK.

- **P30 completed (2026-10-14):** audited all 28 project Markdown files for consistent structure,
  terminology, safety boundaries, links, code fences and publisher-facing readability. Added
  repository-local Markdown extension recommendations, a shared markdownlint-cli2 policy, a
  reproducible `pnpm lint:md` command and `docs/DOCUMENTATION_GUIDE.md`. The workspace is
  Git-tracked; this phase did not commit or push changes. No application or security behavior
  changed.

- **P29 completed (2026-10-12):** audited names, permissions and
  upload boundaries before GitHub setup. Root and source folder names are clear and consistent;
  no paths contain spaces/control characters, no symlinks or world-writable files were found,
  and no files exceed 100 MB. No `.DS_Store`, `.p12`, `.jks` or `.keystore` files remain in the
  workspace. Added `.cursor/`, `.figma/`, `AGENTS.md` and `CLAUDE.md` to the GitHub ignore
  boundary because they are local workspace/editor instructions, not application source.
  Kept them locally for the development environment. Added a clear one-source-of-truth
  recommendation to `EVALUATION_SUBMISSION.md` and prepared the external Desktop folder
  `PasskeyCompass-Professor-Submission-1.0.2/` containing only README, APK, professor handoff,
  evaluation guide, release handoff, manifest and release-verification report. The full source
  is not duplicated. At that checkpoint, no commit, remote or push had been created. Next: verify
  staging hashes/permissions and final ignored-file coverage.

- **P29 verified (2026-10-12):** professor staging package passes an exact seven-file allowlist,
  folder permission 0700, file permissions 0600 and APK SHA-256/size comparison against its
  release manifest. Workspace security checks pass: no control/double-space names, symlinks,
  world-writable files or files over 100 MB; no `.DS_Store` or keystore formats. Ignore-boundary
  assertions cover releases, APK/AAB files, Android local/build/cache output and workspace-only
  Figma/agent metadata. No tests were rerun because only packaging/docs/ignore boundaries changed.
  At that checkpoint, no Git repository, commit, remote or push was created.

- **P28 completed (2026-10-12):** arranged the repository for GitHub and professor evaluation
  without moving build-critical source paths. Added `docs/EVALUATION_SUBMISSION.md` with the
  exact source/APK handoff, recommended tree, safe Git/staging flow, GitHub Release
  asset command, professor quick start and no-secrets rules. Updated the root README and
  `COLLEGE_PROJECT_HANDOFF.md` to current signed 1.0.2 (version code 4) wording and removed stale unsigned
  evaluation instructions. Root `.gitignore` now explicitly keeps local `releases/` bundles
  out of source history while retaining its `.gitignore`; release APK/AAB remain available for
  GitHub Release upload. Removed only generated `.DS_Store` files. At that historical
  checkpoint, no `.git` repository, commit, remote, GitHub upload or release upload had been
  created; repository publication remained owner-controlled.

- **P28 verification (2026-10-12):** layout checks confirm the native project, evaluation guide,
  Gradle wrapper and local 1.0.2 APK/AAB are present. No `.DS_Store` files or keystore files
  remain under the workspace. `local.properties` remains only as the expected machine-local
  ignored SDK configuration. Root ignore rules cover delivery APK/AAB files, release bundles,
  Android build/cache output, Python caches, local SDK configuration and common keystore formats.
  Path and manifest checks confirm the evaluation files and release artifact identities. The
  the workspace did not yet have a `.git` repository, so Git's own ignore command was not run
  against the project; no repository was initialized just to verify packaging. No tests were
  rerun because this phase changed organization and documentation only.

- **P27 completed for stated scope (2026-10-12):** `python3 tools/export_release_evidence.py
  --version-code 4 --version-name 1.0.2 --output ../releases/PasskeyCompass-1.0.2` succeeded,
  atomically publishing signed artifacts and documentation with **161 source identities**.
  Delivery folder contains APK/AAB, mapping, verification/advisory reports, manifest, handoff,
  work/security history, publishing package and packaged privacy text. Samsung retains only the
  main 1.0.2 app and existing preview; QA packages/unowned emulator were cleaned. This closes
  all actionable implementation work found in this pass. Public publisher identity/hosting,
  independent review and device/provider matrix items are genuinely owner/external work and
  remain explicitly documented rather than presented as app defects.

- **P27 signed runtime/update passed (2026-10-12):** `python3 tools/release_signing.py apks
  --output app/build/outputs/owner-signed-1.0.2.apks` and `bundletool install-apks
  --apks=app/build/outputs/owner-signed-1.0.2.apks --device-id=emulator-5562` pass. Cold
  launch passes; public UI automation opens Privacy/About and observes **Version 1.0.2 (4)**
  in the actual minified split release. First host probe failed because non-TTY
  `uiautomator dump /dev/tty` returned only its status, not XML; using `adb shell -tt`
  supplied the hierarchy and the bounded probe passed. This was a probe transport failure,
  not an app test pass. `adb -s R52N918J83P install -r --user 0
  app/build/outputs/apk/release/app-release.apk` then passed; package readback confirms
  code 4/name 1.0.2, UID10829 and original first-install time. Samsung cold launch passes.
  No physical credential input or user-vault inspection occurred. Final export/cleanup pending.

- **P27 signed artifacts verified (2026-10-12):** `python3 tools/release_signing.py build
  --version-code 4 --version-name 1.0.2` passed (2m14s). `python3 tools/verify_release.py
  --build-tools "$HOME/Library/Android/sdk/build-tools/36.0.0" --apk app/build/outputs/apk/release/app-release.apk
  --bundle app/build/outputs/bundle/release/app-release.aab --require-signed
  --report app/build/reports/final-release-verification.json` passed. `apksigner verify --print-certs`
  matches the permanent certificate. `jarsigner -verify` reports a verified JAR with the same
  self-signed/no-timestamp/JarInputStream manifest-order notices recorded in P26. `bundletool
  validate` passes; manifest dump confirms code 4/name 1.0.2. Fresh `SSL_CERT_FILE=/etc/ssl/cert.pem
  python3 tools/verify_dependencies.py` reports no known advisories for 131 components.
  Next: minified delivery/About check, in-place Samsung update, versioned export and cleanup.

- **P27 implementation verified; delivery pending (2026-10-12):** app XML confirms 68/68
  freshly executed JVM tests. Final `python3 -m unittest discover -s tools -p 'test_*.py'`
  passes 30/30 after adding publishing copy and privacy text to evidence export. `./gradlew
  :domain:test :core:test :data:testDebugUnitTest :app:assembleDeviceVerification
  :app:assembleDeviceVerificationAndroidTest -PcompassTestBuildType=deviceVerification
  --max-workers=2 --no-daemon --console=plain` passed (34s). Unchanged domain/core/data tests
  were UP-TO-DATE, not newly executed. Current verification-variant app/test packaging passes;
  its existing test-only `isInsideSecureHardware` deprecation warning remains non-fatal. This
  is compilation, not another manual-authenticated device run. Proceed to signed 1.0.2 (version code 4).

- **P27 affected checks passed (2026-10-12):** `./gradlew :app:testDebugUnitTest
  :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug -PcompassDebugSuffix=.releaseqa
  --max-workers=2 --no-daemon --console=plain` passed (1m). RecoveryViewModel XML passes 5/5;
  app suite now contains 68 cases; lint reports no issues. Matching isolated app/test APKs
  were installed on owned API35 with `adb -s emulator-5562 install -r -t --user 0 <apk>`.
  `adb -s emulator-5562 shell am instrument -w -r -e class
  com.passkeycompass.ui.recovery.RecoveryCancellationInstrumentedTest,com.passkeycompass.ui.PublicLayoutInstrumentedTest,com.passkeycompass.data.BackupDocumentsInstrumentedTest
  -e timeout_msec 120000 com.passkeycompass.releaseqa.test/androidx.test.runner.AndroidJUnitRunner`
  passed **7/7 (12.399s)** with all per-case success statuses. This includes cancellation while
  a deliberately non-cooperating synthetic provider completes late, no late key, owned-byte
  cleanup, public About/navigation, and five real ContentResolver adapter checks. No hardware
  interaction or real cloud-provider execution is claimed. Python tooling passed30/30 before
  adding the publication/privacy files to the exporter; rerun that short suite with final tooling.
  Listing short description checked at 80/80 characters. Next: current verification-variant
  packaging, signed artifact checks and an in-place 1.0.2 update.

- **P27 implemented — verification pending (2026-10-12):** added Cancel backup creation
  during PREPARING, generation-safe cancellation feedback and an incomplete-file notice.
  A stale Cancel cannot discard an already displayed one-time key. Added two JVM cases and
  extended cancellation/buffer cleanup coverage, plus one bounded delayed-provider Compose
  case that must suppress late key display after cancellation. About now shows installed
  package version/code; offline privacy text includes recovery-key copying, lifecycle limits,
  explicit local erasure and partial-file cleanup. Defaults/signing helper target 1.0.2/code 4.
  `PUBLISHING_PACKAGE.md` supplies listing/support copy and factual store-form inputs without
  inventing a publisher/contact/domain or submitting anything. Next: affected tests/lint,
  current instrumented recovery/provider/public-screen checks, then signed delivery.

- **P27 started (2026-10-12):** user requests completion rather than another readiness
  summary. Inspect the remaining recovery/provider/interruption paths and shipping materials
  against the actual implementation/evidence, fix confirmed gaps, and verify affected paths.
  Do not repeat already-passing matrices without an unresolved reason or claim external
  review/publication approval. Current installed/delivered artifact remains 1.0.1/code 3.

- **P26 completed for stated scope (2026-10-12):** `python3 tools/export_release_evidence.py
  --version-code 3 --version-name 1.0.1 --output ../releases/PasskeyCompass-1.0.1` succeeded,
  verifying copied artifact/evidence hashes before atomic publication and recording **160 source
  identities**. The signed APK/AAB, minification mapping, verification/advisory reports, manifest
  and pre-export documentation snapshot are delivered outside Gradle-clean paths. Existing 1.0.0
  delivery is retained. Current APK SHA-256 is
  `a07c61fd7cd29d0416fa4bda65819dcf6454176efaf605f0a05df03ff2a18578`; AAB SHA-256 is
  `79788c3bcd7ad61391f42df605ca28f6465d6e74dddf10d0c6c05fe45b18a303`.
  Native behavior/regression checks, same-key physical in-place installation/launch and
  scoped cleanup are complete. The broader external queue and earlier failed attempts remain
  explicit; this phase does not claim a fresh full-matrix run or independent assessment.

- **P26 installed update verified (2026-10-12):** `bundletool install-apks
  --apks=app/build/outputs/owner-signed-1.0.1.apks --device-id=emulator-5562`, followed by
  `adb -s emulator-5562 shell am start -W --user 0 -n com.passkeycompass/com.passkeycompass.MainActivity`,
  passed. The minified split-delivered process remained running after launch (smoke check,
  not a new authenticated graph run). `adb -s R52N918J83P install -r --user 0
  app/build/outputs/apk/release/app-release.apk` passed. Package readback confirms code3/name1.0.1,
  the same UID10829 and original first-install time; Samsung launch reports `Status: ok`
  and the process remains running. User vault contents were not inspected. Isolated QA apps
  were auto-uninstalled; the disposable emulator release was uninstalled and emulator stopped.
  Samsung retains only main and preview. No device credentials or global display settings were
  changed in P26. Export the versioned delivery/evidence snapshot next.

- **P26 signed artifacts verified; installation/export pending (2026-10-12):**
  `python3 tools/release_signing.py build --version-code 3 --version-name 1.0.1` passed
  (2m8s); protected signing used the existing permanent identity. `python3 tools/verify_release.py
  --build-tools "$HOME/Library/Android/sdk/build-tools/36.0.0" --apk app/build/outputs/apk/release/app-release.apk
  --bundle app/build/outputs/bundle/release/app-release.aab --require-signed
  --report app/build/reports/final-release-verification.json` passed. `apksigner verify
  --print-certs` matches the prior certificate. `jarsigner -verify` reports `jar verified`
  (self-signed/no-timestamp and JarInputStream manifest-order warnings retained; bundletool
  validation and signed delivery generation pass). `bundletool dump manifest` confirms
  code3/name1.0.1. `SSL_CERT_FILE=/etc/ssl/cert.pem python3 tools/verify_dependencies.py`
  reports no known advisories for131 components. `python3 tools/release_signing.py apks
  --output app/build/outputs/owner-signed-1.0.1.apks` passed. Samsung pre-update metadata:
  code2/name1.0.0, UID10829, first install2026-10-12 20:07:32; no user vault was read or cleared.

- **P26 affected behavior verified; delivery pending (2026-10-12):** the unchanged strict
  password-expiry/replacement test now passes **1/1, 130.742s on API35** with
  `ANDROID_SERIAL=emulator-5562 ./gradlew :app:connectedDebugAndroidTest
  -PcompassDebugSuffix=.releaseqa '-Pandroid.testInstrumentationRunnerArguments.class=com.passkeycompass.security.PlatformSecurityInstrumentedTest#passwordTimerExpiresButPreservesReplacementContent'
  --max-workers=2 --no-daemon --console=plain` (2m45s overall). Together with the seven distinct
  physical passes, all eight targeted UI/platform cases have passing evidence across the two
  targets; Samsung's interrupted run remains recorded. App JVM XML totals **66/66**, including
  12 new ownership regressions; no fresh rerun of unchanged core/domain/data suites is claimed.
  Package readback confirms QA auto-cleanup: no Compass packages on the owned API35 emulator,
  and only main/preview on Samsung. Proceed to signed1.0.1/code3 delivery.

- **P26 physical check interruption (2026-10-12):** the separate Samsung platform command
  (`ANDROID_SERIAL=R52N918J83P ./gradlew :app:connectedDebugAndroidTest
  -PcompassDebugSuffix=.releaseqa -Pandroid.testInstrumentationRunnerArguments.class=com.passkeycompass.security.PlatformSecurityInstrumentedTest
  --max-workers=2 --no-daemon --console=plain`) executed six tests, **5 passed / 1 failed**
  (421.947s). Five-minute recovery-key expiry, explicit copy/clear/replacement, separate-UID
  paste, secure-window/session-stop and late-auth-result cancellation passed. The password
  expiry case failed at its strict RESUMED assertion after physical touch/navigation took
  the tablet out of the test foreground (STARTED); no expiry pass is claimed. Keep this
  failed run; finish that case on the owned API35 emulator without weakening assertions.
  `python3 -m unittest discover -s tools -p 'test_*.py' -v` passed **30/30**.

- **P26 initial checks (2026-10-12):** `./gradlew :app:testDebugUnitTest
  :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug
  -PcompassDebugSuffix=.releaseqa --max-workers=2 --no-daemon --console=plain` passed
  in 1m1s. Ownership regression XML confirms **12/12**, lint reports no issues. Samsung
  `ANDROID_SERIAL=R52N918J83P ./gradlew :app:connectedDebugAndroidTest
  -PcompassDebugSuffix=.releaseqa '-Pandroid.testInstrumentationRunnerArguments.class=com.passkeycompass.ui.ClipboardFeedbackInstrumentedTest,com.passkeycompass.security.PlatformSecurityInstrumentedTest'
  --max-workers=2 --no-daemon --console=plain` passed, but its XML contains **only the two
  Compose feedback tests (2/2, 7.904s)**. No platform/expiry execution is claimed from this
  multi-class invocation; run the platform class separately. Updated defaults to1.0.1/code3
  and parameterized evidence export with explicit matching versions; added exporter boundary
  tests. This preserves the existing1.0.0 delivery rather than overwriting it.

- **P26 implementation — verification pending (2026-10-12):** password copy now returns
  Android's confirmed acceptance to the screen, with retryable failure feedback. Recovery
  Clear checks its result instead of always claiming success. The clipboard owner keeps
  only random labels/deadlines/cancellation handles; unconfirmed replacements retain both
  possible cleanup deadlines. Platform exceptions are contained, foreign clips preserved,
  and expired ownership is retried when the Activity regains focus. Added 12 deterministic
  ownership tests, two isolated Compose feedback tests, and assertions for real Android copy/
  clear return values. Next: JVM/lint/test packaging and affected device cases before signing.

- **P26 started 2026-10-12:** user requests actual app completion rather than more readiness
  reporting. Main-source inspection found no unfinished click handlers; read-only field setters
  are intentionally empty. A concrete defect remains: password Copy unconditionally reports
  success although Android can reject it. The clipboard adapter also cancels previous cleanup
  before a replacement is confirmed, and recovery Clear reports success unconditionally.
  Fix these user-facing and ownership boundaries, with focused regression checks and an update
  signed by the existing permanent key. P25's signed 1.0.0 remains the prior verified artifact.

- **2026-10-12 final signed checkpoint:** Owner-signed 1.0.0 (version code 2) installed on Samsung;
  default27/27 and authenticated5/5 pass on API30/API35/Samsung. Physical SAF/Copy/key-loss,
  controlled foreground/background restart and2x layouts pass. Owner reports signed-app
  TalkBack walkthrough acceptance. Permanent signed v1→v2 updates preserve exact passwords
  on API30/API35 with fresh authentication. Final lint0/0;156 existing JVM tests green
  (final tasks up-to-date);28 Python tests pass; APK/AAB signatures, bundletool and fresh
  131-component advisory/artifact checks pass. Temporary QA apps/credentials removed and
  emulator/display/accessibility settings cleaned up. `RELEASE_HANDOFF.md` has signing paths
  and hashes; broader external/public-distribution gates are preserved in the checklist.

- **2026-10-11 P25 active:** SDK37/dependency/toolchain upgrades now build, lint reports
  0 errors/0 warnings, packaged verification passes and the current 131-component Android
  inventory has no known OSV advisories. Final current default runs pass 27/27 on API37
  (572.785s) and Samsung API33 (508.509s). Four explicit emulator credential cases passed
  earlier in P25 before the subsequent UI changes. JVM evidence is 156 tests and Python
  tooling now passes 18/18. Builds include current debug/test/deviceVerification/unsigned release.
- The authenticated graph exposed a real explicit-lock clipboard regression. Adding
  ownership-aware clearing to the user's Lock action passed the focused CRUD/lock journey
  and the complete final five-case graph (245.357s). Background locking still allows
  bounded cross-app paste. Exact 640×288dp landscape/2x and 360×640dp portrait/2x generator/
  real-IME Save pass after keyboard-aware shell and scrolling generator-heading fixes.
- Real SAF pair passes 2/2; controlled foreground/background process death, same-task restore
  and authenticated reopen pass in one final controller run. Actual recovery-screen Copy
  into another UID and synthetic key loss pass 2/2 on API37. Earlier failed attempts remain
  recorded below. `COMPLETION_CHECKLIST.md` retains other-device/provider/release/review gates.
- Session QA packages and emulator credential were removed; native display/font/rotation
  restored and test stay-awake disabled. Samsung preview remains. Emulator timeout remains
  600000ms because its original value was not recorded; no exact timeout restoration claimed.

- **2026-10-12 P25 local closure rerun:** the current Android Gradle pipeline passed in 42s:
  `:domain:test`, `:core:test`, `:data:testDebugUnitTest`, `:app:testDebugUnitTest`, Android
  test compilation/packaging, debug APK, minified unsigned release APK/AAB and debug lint;
  221 actionable tasks were reported, 26 executed and 195 up-to-date. The current 156-JVM
  evidence remains green. Packaged release verification passed for 131 runtime components,
  permissions/backup/offline policy and 16KB native alignment; the APK/AAB remain unsigned.
  Python tooling passed **18/18**. `SSL_CERT_FILE=/etc/ssl/cert.pem python3
  tools/verify_dependencies.py` reported no known advisories for the 131-component exact
  Maven inventory. Root preview `./node_modules/.bin/tsc --noEmit`, Vite production build,
  and `pnpm audit --prod` also passed after a frozen-lockfile reinstall of ignored modules.
  `adb devices -l` currently reports no attached device, and bundletool is not installed;
  device execution and delivery-APK validation are therefore not claimed in this rerun.

- **2026-10-11 P19 completed for Samsung API33 scope:** the current physical default
  suite passed **OK (25 tests), 498.388s** with all 25 per-case success statuses and
  no failure/skip status. A separate actual recovery-screen Copy journey passed
  **OK (1 test), 36.65s** with three manual authentication approvals. It created a
  real synthetic kit through Android's picker, authenticated the displayed key,
  copied via the UI, pasted into another UID, locked on stop and passed saved-state checks.
- Physical password/recovery-key focused expiry and replacement preservation now pass.
  QA used a separate `.releaseqa` package/UID; the full Copy journey used `.verification`.
  Earlier USB-loss/focus/selector failures are preserved in execution history and resolved
  for the final stated scope. Production clipboard/security behavior was unchanged.
- **2026-10-11 P18 completed for local build/emulator scope:** fresh **156 JVM tests**
  (domain 9/core 18/data 75/app 54), debug/test APK, unsigned minified APK/AAB and
  lint **0 errors/8 warnings**. All 221 initial build tasks executed. Packaged verifier
  passes with 131 runtime components; Python transfer-boundary tests pass 6/6.
- **25 default API35 device tests passed**, zero failures/errors/skips, including actual
  separate-UID recovery-key paste while the source Activity is stopped, recovery-key
  expiry after five minutes while focused, password expiry and timer preservation of
  replacement content. Final combined connected/lint/release check passed in 8m56s.
  The Android default per-test timeout is now 420000ms for these real-time checks.
- Samsung is now authorized and the selected hardware paste/full-Copy journey passes.
  Broader OEM background expiry/process-kill behavior remains unverified.
- **P20 accessibility:** public/double-text tablet and constrained-phone matrices pass;
  authenticated tablet portrait/landscape and phone portrait IME/layout pass; manual
  TalkBack acceptance passed for Welcome, unlock choices/states and bottom tabs. The
  constrained phone-landscape generator fixture remains a test-harness limitation.
  The earlier background-read test was invalid; its corrected external-field fixture
  and real-time checks pass on the isolated API35 emulator. No production clipboard
  behavior or cryptographic format changed during P18.
- The core implementation and available local/device verification are substantially
  complete. Remaining scope is primarily external evidence and release gating:
  controlled second-device durability/OEM coverage, strong-biometric invalidation,
  manual accessibility/device QA, independent review and production publishing inputs.
  No numeric completion percentage is maintained because the remaining items are
   evidence gates rather than equivalent implementation tasks.
- **2026-10-10 Samsung continuation:** host ADB discovery returned Samsung SM-P615 as
  authorized. The focused current SAF export/verify/restore test passed **OK (1 test,
  34.4s)** after a prior full two-case invocation timed out only at the final restore
  assertion; the cancellation case passed in that invocation. The P17 preview was
  manually opened, Settings/erase UI was inspected, fresh authentication completed,
  the app returned to first-run Welcome, app-private vault files were absent afterward,
  and a synthetic external `.pcbak` marker remained present until intentionally removed.
  No recovery key or credential was recorded in this log.
- A fresh synthetic preview account and recovery kit were created for a clipboard attempt.
  The current Recovery UI/picker panel and copy action were reached, but no recovery-key
  text became visible in the external Samsung Notes/Google text-field checks. The attempt
  is therefore **not** a physical clipboard pass; the synthetic preview vault, generated backup,
  and test-only packages were cleaned afterward.
- **Historical 154-JVM baseline:** domain 9, core 18, data 74, app 53. Changed app suite
  reran; unchanged suites were up-to-date. Earlier checkpoints remain below.
- Debug/test APK, minified/resource-shrunk unsigned release APK and unsigned AAB built.
- **24 distinct Android cases verified on API35:** 20 default selected
  instrumentation/Compose tests (XML zero failures/errors/skips) plus four directly
  executed interactive credential regressions. The same four interactive cases
  pass on API37 with optional Google background services disabled in that test AVD.
- Debug lint: **0 errors, 7 warnings**. The remaining warnings are target/toolchain/
  dependency freshness notices plus the intentional API-26 adaptive-icon/monochrome
  resource split; no source/security warning remains from this code-only slice.
- P12 preference persistence, authorized change gating, generation reconciliation
  and explicit compatible key policy are verified for JVM/build/Android metadata scope.
- **P11 authentication blocker resolved for stated emulator scope:** unchanged AAD
  now reaches the authenticated Cipher only after prompt success. Native and actual
  manager setup/restore/unlock/change/missing-key cases pass on API35 and the constrained
  API37 comparison. Authentication policy/v1 formats unchanged; no migration required.
  Earlier failures are preserved below. Physical/OEM/full UI coverage remains open.
- Three real-authentication full-graph cases passed on vivo V2545/API36: vault CRUD/
  search/generator/reveal/copy/manual lock, background/recreation with actual saved-
  Bundle canary exclusion, and navigation draft disposal. That vivo's inactivity
  interval remains contaminated by unexpected built-in touchscreen events.
- Four isolated real-authentication vault cases now pass on Samsung SM-P615/API33
  across recorded runs, including real one-minute foreground inactivity with zero
  extra input. A test-only explicit lazy-result scrolling correction resolved its
  search visibility failure; app query/storage/authentication behavior unchanged.
- Controlled API35 foreground inactivity passed with real one-minute time, zero
  extra input, continuously resumed lifecycle and authenticated reopen. The 20-case
  default suite reran successfully; JVM/build/release/lint/artifact checks passed.
- Samsung API33 real create/open SAF recovery/cancellation passed together (2 tests,
  59.548s on the current wording checkpoint). Abrupt foreground and background process
  death both passed old-PID loss/new locked process checks; background restored the
  actual same OS-saved task/Bundle. Fresh authenticated cold-reopen checks passed
  separately. Samsung backup eligibility also returned `Backup is not allowed` for
  the installed debug package.
  Intentionally killed preparations are not counted as passing JUnit cases; provider
  is the isolated testOnly DocumentsProvider, not a cloud-provider matrix.
- Normal final check passed in 3m19s: app JVM suite reran, unchanged suites up-to-date,
  20 default API35 cases reexecuted with zero failures/errors/skips, debug/test APKs,
  rebuilt minified unsigned APK/AAB and lint 0 errors/16 warnings. Packaged verifier
  passed; verification components absent from normal manifests and coroutine-test
  dependency absent from normal debug/release runtime configurations.
- P13 neutral guidance, accessibility/scroll/responsive implementation and automated
  large-text/short-screen checks passed. Public Welcome/notices smoke passed in portrait
  at default text and landscape at system font scale 2.0; full graph/IME/TalkBack remain.
- P15 local privacy/notices, optional signing and release tooling/evidence preparation
  verified: 131 resolved runtime components, packaged policies/notices and 16KB alignment.
- Public release remains blocked by natural/device-loss and broader OEM evidence,
  strong-biometric capability, manual accessibility/device QA, independent review
  and publisher/signing/Play inputs.
  Samsung→vivo key-separated cross-device recovery now passes in the isolated physical
  testOnly scope; broader P11 limits remain. Latest material checkpoint:
  PROJECT_CONTEXT.md section 39; sections 24–38 preserve the earlier AAD/native/vault
  UI and P11 fixture evidence.

### 2026-10-06 — P11 cross-device and hardware verification resumed

**Status:** In progress.

- Read the current P11 handoff in `PROJECT_CONTEXT.md`, `SECURITY_EVIDENCE.md`,
  `RELEASE_PREPARATION.md`, the Android README and the prior execution history.
- Current devices attached: Samsung SM-P615 as the planned source, vivo V2545 as
  the planned receiver, and the isolated API35 emulator. Device identifiers are
  intentionally not recorded here.
- Today’s first scope is the corrected real-time cross-device fixture. It uses the
  separate `deviceVerification` testOnly package, encrypted-backup-only host
  transfer and scalar-only observation. The host must not receive recovery keys,
  phone credentials, UI hierarchy dumps or normal-app data.
- Required sequence: rebuild the verification APKs, clear only the verification
  package, run `prepare-source`, complete the displayed source key ceremony by
  hand, then continue through the short staged controller phases. A source-stage
  timeout is recorded as a harness/device blocker; it is not a recovery or crypto
  result. Hardware capability/invalidation checks follow only after the cross-device
  scope is either completed or accurately blocked.
- Resume action: inspect the staged controller/test contract, build the current
  verification variant, execute `prepare-source` on Samsung and record its scalar
  result before involving the vivo receiver.

The source already contained readiness/retention implementation when development
resumed. P08 records that recovered work; P09 records the continuation fixes.

## Completed implementation phases

### P01 — Prototype preservation and UI extraction

**Status:** Completed — reference extraction scope.

- Preserved the original Figma export and separated static UI references and the
  fake browser demo.
- Extracted screens, states, components, design tokens, fonts and asset provenance.
- Historical evidence: [`UI_EXTRACTION_COMPLETION.md`](UI_EXTRACTION_COMPLETION.md).

### P02 — Native build and visual foundation

**Status:** Completed — build/initial-screen scope.

- Kotlin/Compose application with `app`, `core`, `data`, and `domain` modules.
- Gradle wrapper/JDK/SDK configuration, native navigation, theme and initial screens.
- Debug and minified release builds are verified at the current checkpoint.
- Evidence: `PROJECT_CONTEXT.md`, sections 5, 6 and 11.

### P03 — Local encryption and authentication/session foundation

**Status:** Completed — implemented local authorization/storage scope.

- Random local vault key, authenticated Keystore envelope and real BiometricPrompt.
- Session-bound encrypted persistence, full snapshot validation and lifecycle revocation.
- Secure window and fail-closed recovery-required handling.
- JVM boundaries/builds pass; hardware/authentication execution belongs to P11.
- Evidence: `PROJECT_CONTEXT.md`, sections 14 and 20.

### P04 — Account CRUD and password generator

**Status:** Completed — account-management scope.

- Add/edit/detail/delete, search and bounded field validation.
- CSPRNG password generation and explicit reveal/copy integration.
- Session-scoped sensitive ViewModels and protected navigation.
- Evidence: `PROJECT_CONTEXT.md`, sections 15, 16 and 20.

### P05 — Clipboard and auto-lock

**Status:** Completed — implemented clipboard/inactivity policy.

- Sensitive clipboard metadata, ownership-aware best-effort clearing and copy feedback.
- Persisted inactivity timeout and immediate Activity-stop locking.
- JVM authentication tests pass; platform lifecycle/clipboard validation belongs to P11.
- Evidence: `PROJECT_CONTEXT.md`, section 16.

### P06 — Portable backup, key ceremony and authenticated import preview

**Status:** Completed — export/verification scope.

- Encrypted `.pcbak` v1, random recovery key, one-time display and separately entered confirmation.
- SAF write/readback and bounded import; complete authentication before summary preview.
- Picker/session handoff, strict parsing, typed errors and v1 compatibility tests.
- Provider/phone execution remains part of P11.
- Evidence: `PROJECT_CONTEXT.md`, sections 17–18.

### P07 — Staged restore and explicit replacement

**Status:** Completed — staged-activation implementation/JVM scope.

- Fresh device key and local vault generation, explicit replacement acknowledgement.
- Validated staging and atomic durable generation selection; restored vault remains locked.
- Interruption, uncertain activation and stale/cancelled callback tests.
- Evidence: `PROJECT_CONTEXT.md`, section 19 and
  [`architecture/ADR-002-staged-restore.md`](architecture/ADR-002-staged-restore.md).

### P08 — Recovery readiness and explicit retained-storage cleanup

**Status:** Completed — implementation and JVM/build verification.

- AEAD-protected checked-kit revision/epoch metadata and current/stale/unavailable UI.
- Every new kit rotates its key/epoch; older pairs retain their own snapshot validity.
- Reviewed, explicitly confirmed inactive-storage/key cleanup with active/unknown
  items preserved and retryable partial failures.
- Verified current readiness/maintenance tests and all cleanup interruption checkpoints.
- Added Android storage integration coverage; compiled at this phase and executed
  later in P11's selected emulator scope.
- Evidence: `PROJECT_CONTEXT.md`, section 20 and
  [`architecture/ADR-003-recovery-readiness-and-retention.md`](architecture/ADR-003-recovery-readiness-and-retention.md).

### P09 — Vault-write durability and recovery-confirmation cancellation

**Status:** Completed — 2026-10-04.

- Required atomic snapshot replacement and directory sync; removed non-atomic fallback.
- Preserved uncertain encrypted candidates and corrected save/delete failure messages.
- Reproduced/fixed cancelled synchronous confirmation publishing checked-kit metadata.
- Retried metadata directory sync on idempotent reconfirmation.
- Added 12 JVM regression/failure-boundary tests and the readiness storage instrumentation fixture.
- Updated progress/context documentation and obsolete clipboard copy.
- Evidence: `PROJECT_CONTEXT.md`, section 20 and
  [`architecture/ADR-004-local-write-durability.md`](architecture/ADR-004-local-write-durability.md).

### P10 — Isolated sample-only practice recovery

**Status:** Completed — 2026-10-04, implementation/JVM/build scope.

- Implemented Recovery → Try sample recovery: supplied encrypted sample, one-shot
  sample key, key entry, complete authentication, two-title review and completion.
- Sample-only source and ViewModel have no local vault, document provider,
  readiness tracker or activation capability; practice completion is not a kit check.
- Key/input references and owned mutable working buffers/sample bytes are cleared
  on completion, cancellation, screen stop/disposal and ViewModel-store clearing.
  No saved state; managed-runtime strings cannot be guaranteed erased.
- Added 4 data and 9 app JVM tests; all pass. Two Compose UI tests compiled and
  packaged at P10; P11 added a third and executed all three successfully.
- Debug/minified release APKs and debug lint pass (0 errors, 18 warnings).
- Evidence: `PROJECT_CONTEXT.md`, section 21 and the final execution entry below.

## Continuation phases — current status and order

### P11 — Android device and Compose UI verification

**Status:** In progress — remaining external platform/UI/device matrix. **Completed** —
2026-10-05 AAD timing correction and prior credential comparisons; three isolated
physical API36 vault UI/lifecycle cases, controlled API35 foreground timeout,
all four Samsung API33 vault cases including one-minute inactivity, and Samsung
real SAF recovery/cancellation plus foreground/background abrupt process death,
actual same-task/OS-Bundle restoration and fresh-authenticated cold reopening.
Normal 154-JVM/20-default-API35/debug/test/release/lint/artifact scope reverified.
Samsung→vivo key-separated cross-device recovery now passes in the isolated physical
testOnly scope: source and receiver JUnit cases passed, the host transferred only
encrypted bytes/public receipt metadata, and final source/receiver cleanup passed.
The earlier vivo-specific idle input issue remains unresolved. Hardware biometrics/
invalidation, wider external/cloud/USB providers and recovery-sensitive interruption
  states, natural LMK/power-loss, full Android transfer/restore runtime behavior and
  broader API/OEM coverage remain. Package backup eligibility is verified separately;
  it is not a full transfer pass.

- Run the compiled storage tests on API 30+.
- Test real setup/unlock, Keystore prompts/invalidation, SAF provider failures,
  background/cancel, clipboard, saved-state exclusion and process death.
- Add/execute meaningful Compose UI tests; investigate durability/device-loss behavior.

### P12 — Durable unlock-method preference and key-policy decisions

**Status:** Completed — 2026-10-05, implementation/JVM/build/Android metadata and
compatible key-policy verification scope. Positive credential flow is now verified
in P11's emulator manager scope; hardware authentication validation remains pending.

- Define/test durable unlock preference and any necessary authorized policy migration.
- Current keys accept both strong biometrics and device credentials; prompt selection
  must not be represented as biometric-only enforcement.
- Implemented six-byte per-generation durable metadata, current-envelope/session
  authorization, explicit reauthentication for change, one-off fallback preservation,
  restore staging and cleanup recognition. No key-policy migration is required.
- Evidence: PROJECT_CONTEXT.md section 22 and ADR-006.

### P13 — Guidance, accessibility and responsive UI completion

**Status:** Completed — 2026-10-05, guidance/accessibility/responsive implementation
and stated automated/public-layout smoke scope. Manual TalkBack, full authenticated
graph/IME/tablet and physical-device layout validation remain pending.

- Expand neutral passkey education without implying passkey storage/management.
- Validate TalkBack, large text, touch targets, IME/insets and responsive layouts
  while preserving the Figma visual language.

### P14 — Modern, app-specific product wording

**Status:** Completed — 2026-10-06, modern product-copy scope.

- User chose modern wording that fits this app's actual behavior. This supersedes
  the historical baseline/refined study-mode requirement and its missing-source
  blocker; retain the earlier decision in execution history.
- Use one production copy set with concise actions, plain-language recovery steps,
  consistent backup/key terms and truthful local/offline/passkey explanations.
- Verify the affected screens with existing build/accessibility checks. No historical
  study preservation, A/B switch or user-research result is claimed.
- Verification is recorded in the P14 execution entries below. The historical
  baseline/refined study remains unavailable, but it is no longer a product blocker.

### P15 — Independent security review and Play Store preparation

**Status:** Blocked — 2026-10-05, independent assessment/publisher/device requirements.
Local release preparation scope Completed: offline privacy/notices, resolved runtime
license inventory, optional signing/version inputs, unsigned minified APK/AAB,
packaged artifact checks and evidence/handoff docs. No production signing, current
vulnerability scan, independent human assessment or Play submission is claimed.

- Review the container/key hierarchy and storage protocols; remediate findings.
- Complete MASVS/MASTG evidence, full Android/OEM backup-transfer and recovery tests,
  and release checks.
- Prepare signing, manifest/dependency/license review and Play Store requirements.

### P18 — Current release verification and clipboard evidence

**Status:** Completed — 2026-10-11, native Mac/local engineering and API35 emulator scope.

- Fresh 156 JVM tests, debug/test/minified unsigned release APK/AAB, lint 0 errors/8 warnings,
  131-component packaged verifier and 6 Python tests pass.
- All 25 current default API35 Android tests pass, including separate-UID recovery-key
  paste and real-time focused expiry/replacement checks. Default per-test timeout is
  420000ms; interactive credential tests remain outside this selected default scope.
- Physical/OEM/full-ceremony clipboard evidence remains in P11; Samsung authorization
  is pending. Public-release review, signing/delivery and publishing gates remain in P15.
- Evidence: `PROJECT_CONTEXT.md` section 48 and the 2026-10-11 execution entries.

### P19 — Samsung physical clipboard and release-device continuation

**Status:** Completed — 2026-10-11, stated Samsung API33 fixture/device scope.

- Added validated debug/preview/release-QA package selection with matching test targets;
  default debug and production release IDs remain unchanged.
- Physical selected default suite: 25 cases pass together, including actual cross-UID
  clipboard paste, real focused expiry/replacement, Keystore, storage/provider,
  lifecycle, accessibility and practice checks.
- One additional real recovery-screen Copy journey passes through manual authentication,
  actual SAF kit creation, generated-key authentication, UI copy and external-field paste,
  source session revocation/locked return and saved-Bundle audit.
- Corrected test-only success-label/focus assumptions; device-local instrumentation
  avoids a long-lived host USB connection. Production crypto/clipboard code unchanged.
- Broader P11/P15 gates remain; this does not establish background/process-kill clipboard
  cleanup, cloud-provider durability, independent review or production signing.
- Evidence: `PROJECT_CONTEXT.md` section 49 and the execution entries below.

## Execution entries

### 2026-10-14 — P30 started: Markdown documentation quality and tooling

**Status:** In progress.

- Auditing all repository Markdown files, including workspace guidance, Android instructions,
  historical reports, architecture decisions and reference/demo documentation.
- Added recommended VS Code Markdown extensions, editor settings and a repository-level
  markdownlint-cli2 configuration. No application source or security behavior changed.
- Resume action: finish the content/formatting pass, run Markdown lint and link checks, then
  record the exact results before marking P30 complete.

### 2026-10-14 — P30 completed: Markdown documentation quality and tooling

**Status:** Completed — documentation and tooling scope.

- Reviewed all 28 project Markdown files, including repository guidance, professor-facing
  instructions, Android build documentation, architecture decisions, historical evidence and
  reference/demo documentation. Generated dependency documentation and local release snapshots
  remain excluded by the repository lint policy.
- Added `docs/DOCUMENTATION_GUIDE.md`, repository-local VS Code recommendations/settings, the
  pinned `markdownlint-cli2` development dependency and the `pnpm lint:md` script.
- Corrected current-status contradictions, GitHub submission instructions, historical-scope
  labels, heading/link consistency, terminology, safety boundaries and public signing-material
  wording. No application, cryptographic, authentication or storage behavior changed.
- Verification passed:
  - `pnpm install --frozen-lockfile` — dependencies are up to date.
  - `pnpm lint:md` — 28 files, zero errors.
  - `pnpm build` — Vite production build passed.
  - Repository link check — 28 files and 124 local targets resolved; markdownlint link-fragment
    validation also passed.
  - `git diff --check` — no whitespace errors.
  - VS Code extensions `davidanson.vscode-markdownlint` and `yzhang.markdown-all-in-one` are installed.
- No Android tests were rerun because this phase changed documentation and Markdown tooling only.
- Next action: begin the next owner-authorized implementation or publication phase.

### 2026-10-04 — P08/P09 verified continuation checkpoint

**Result:** Completed for the implementation/JVM/build scope recorded above.

Executed from `passkey-compass-android/` with the installed Homebrew JDK 17:

```sh
./gradlew :domain:test :core:test :data:testDebugUnitTest \
  :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin \
  :app:assembleDebug :app:assembleRelease :app:lintDebug --no-daemon
```

- Result: `BUILD SUCCESSFUL in 4m 43s`; 129 JVM tests, zero failures/errors/skips.
  Unchanged tasks were Gradle-up-to-date; changed suites executed after edits.
- Earlier regression reproduction:
  `./gradlew :app:testDebugUnitTest --tests "com.passkeycompass.ui.recovery.RecoveryReadinessViewModelTest" --no-daemon`
  failed before the fix (4 tests, 1 failure), demonstrating cancelled confirmation
  still recording readiness. The fixed suite passed in the later verification;
  this historical failure is resolved, not a current build blocker.
- Instrumentation: compilation passed; no device execution.
- Lint: 0 errors, 18 warnings.
- APKs: `app/build/outputs/apk/debug/app-debug.apk` and
  `app/build/outputs/apk/release/app-release-unsigned.apk`.
- Device check: `adb devices` reported no attached emulator/device.
- Resume action: begin P10; maintain the existing native architecture and real/practice isolation.

### 2026-10-04 — Dedicated progress tracking established

**Result:** Completed — documentation/workflow scope.

- Created this log from existing checkpoint evidence and recorded the completion estimate.
- Added immediate-update guidance to `AGENTS.md` and `.cursor/rules/work-progress.mdc`,
  with log links in `README.md` and `docs/PROJECT_CONTEXT.md`.
- Verification: readback of the Markdown, links and guidance; no application code
  changed and no new Android build/test execution is claimed by this entry.
- Next implementation phase remains P10.

### 2026-10-04 — Correct outdated Phase A–E progress summary

**Status:** Completed — documentation correction.

- Changes: replaced the stale progress block in `PROJECT_CONTEXT.md` identified
  at lines 719–725 with current Phase A–E statuses and the 65–70% overall estimate.
  Corrected the nearby next-target wording and labeled earlier next steps as historical.
- Historical estimates being superseded: A ~90%, B ~55%, C ~45%, D 0%, E ~55%;
  overall 38% complete / 62% remaining. Retained here as earlier checkpoint history.
- Verification: read back the corrected Phase A–E block and confirmed alignment
  with the recorded section 20 checkpoint; earlier next steps are labeled historical.
  Documentation-only change; no new Android build/test execution is claimed.
- Next implementation phase remains P10.

### 2026-10-04 — P10 started: isolated sample-only practice recovery

**Status:** In progress.

- Inspecting existing Recovery navigation, verifier contracts and Figma practice copy.
- Planned scope: sample-only kit/key walkthrough and authenticated sample preview,
  without local vault access, real readiness changes, document providers or activation.
- Last verified checkpoint remains P09: 129 JVM tests and native build/lint checks.
- Required checks: sample isolation/lifecycle tests, native unit tests, instrumentation
  compilation, debug/minified release builds and debug lint. Device execution is
  reported separately according to actual availability.
- Resume action: implement the isolated sample source, ViewModel and Compose flow.

### 2026-10-04 — P10 implemented; verification pending

**Status:** Implemented — verification pending.

- Added `data/backup/practice/SamplePracticeBackup.kt`: a fresh encrypted sample
  kit containing two fixed fake accounts, with no storage/repository dependencies.
- Added `ui/recovery/practice/PracticeRecoveryViewModel.kt` and
  `PracticeRecoveryScreen.kt`: choose supplied sample, note/enter key, authenticate
  completely, review titles and finish. No real import, export or activation path.
- Added a Recovery entry/route using existing theme/cards/buttons; navigation-entry
  saved-state registration is disabled and stop/disposal aborts the walkthrough.
- Added 13 JVM tests for real format authentication, wrong-key/tamper rejection,
  key/input cleanup, cancellation/recreation and unchanged vault/readiness files.
- Added 2 Compose UI instrumentation tests and BOM-aligned test-only dependencies;
  device execution remains a separate check.
- Resume action: run focused native tests, instrumentation compilation and debug
  build, fix failures, then run release/lint verification before marking P10 completed.

### 2026-10-04 — P10 initial verification exposed Compose test compilation errors

**Status:** Implemented — verification pending.

- Command (JDK 17, from `passkey-compass-android/`):
  `./gradlew :data:testDebugUnitTest :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:assembleDebug --no-daemon`
- Result: failed in 5m 36s at `:app:compileDebugAndroidTestKotlin` because the new
  UI tests imported member assertions as extensions and omitted the semantics
  `getOrNull` extension import. These are test-source compilation errors.
- `:data:testDebugUnitTest` passed and main app Kotlin compiled. This invocation
  did not establish app JVM test execution or a final debug APK build.
- New MenuBook icon deprecation warnings are being corrected with AutoMirrored icons.
- Device check: `/Users/harshkumar/Library/Android/sdk/platform-tools/adb devices`
  reported no attached emulator/device; UI/device execution remains pending.
- Resume action: fix the test imports/icons and rerun the same verification command.

### 2026-10-04 — P10 focused checks passed; release/lint still pending

**Status:** Implemented — verification pending.

- Repeated command:
  `./gradlew :data:testDebugUnitTest :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:assembleDebug --no-daemon`
- Result: `BUILD SUCCESSFUL in 38s`. Data/app JVM suites passed, including all 13
  new practice tests. Debug APK and instrumentation Kotlin compilation passed.
- The initial test-import errors are resolved. Migrated the new Compose test host
  to the installed v2 API after this check reported the old host's deprecation;
  final instrumentation verification will include that migration.
- Remaining required checks: domain/core tests, updated UI-test compilation and
  test-APK packaging, minified release build and debug lint. Device execution is
  still unavailable; compiled tests are not reported as executed UI tests.
- Resume action: run the combined native verification and record final evidence.

### 2026-10-04 — P10 verified and completed for the stated implementation scope

**Status:** Completed — implementation/JVM/build verification. Device/UI execution pending in P11.

Exact command with JDK 17, executed from `passkey-compass-android/`:

```sh
./gradlew :domain:test :core:test :data:testDebugUnitTest \
  :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin \
  :app:assembleDebugAndroidTest :app:assembleDebug \
  :app:assembleRelease :app:lintDebug --no-daemon
```

- Result: `BUILD SUCCESSFUL in 5m 6s`, 212 actionable tasks.
- Current XML reports: **142 JVM tests**, zero failures/errors/skips (domain 9,
  core 18, data 68, app 47). New data/app suites ran in the focused checks;
  unchanged tasks were up-to-date in the final combined run.
- The initial Compose test-import failure is resolved; the final compilation
  includes the v2 test-host migration and AutoMirrored icon correction.
- All storage/practice instrumentation compiles; the test APK packages successfully.
  No Android device/UI test execution is claimed.
- Debug and minified unsigned release APKs pass. Debug lint: 0 errors, 18 warnings.
- Readback of the merged release manifest confirms no Compose test-host activity
  or INTERNET permission; backup exclusions remain configured.
- Artifacts: `app/build/outputs/apk/debug/app-debug.apk`,
  `app/build/outputs/apk/release/app-release-unsigned.apk`, and
  `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`.
- Remaining: runtime screen/lifecycle/saved-state/accessibility verification and
  broader real-device authentication/provider/recovery work. Last device check was empty.
- Next resume action: P11 — connect/start an API-30+ device, run
  `./gradlew :app:connectedDebugAndroidTest --no-daemon`, then extend real platform coverage.

### 2026-10-04 — P11/P12 requested together; P11 started

**Status:** In progress — P11; P12 queued for this continuation.

- Read the verified P10 checkpoint and existing authentication/session/platform tests.
- Device check: `/Users/harshkumar/Library/Android/sdk/platform-tools/adb devices -l`
  returned no attached device. Inspecting installed SDK/AVDs before determining
  whether an isolated emulator can execute the tests here.
- P11 scope: execute compiled tests and add meaningful Android storage, secure
  UI/state, clipboard, lifecycle, provider and Keystore/prompt coverage where feasible.
- P12 scope: durable preferred prompt selection and an explicit compatible key
  policy; inspect storage/lifecycle/restore ownership before implementation.
- Last verified checkpoint remains 142 JVM tests; new work is not yet verified.
- Resume action: establish a device/emulator test target and inspect P12 persistence seams.

### 2026-10-04 — P11 emulator booted; initial runtime compatibility failure

**Status:** In progress — device tests executed, UI verification pending.

- Started isolated `PasskeyCompass_P11` with the installed API-37 ARM64 image;
  `adb -s emulator-5554 shell getprop sys.boot_completed` returned `1`.
- Command (Homebrew JDK 17):
  `./gradlew :app:connectedDebugAndroidTest --no-daemon`.
- Result: `BUILD FAILED in 3m 53s`; 5 tests executed, 3 storage tests passed,
  2 practice Compose tests failed before screen interaction. Espresso's input
  injector calls removed `InputManager.getInstance` on API 37 (`NoSuchMethodException`).
- Storage execution now demonstrates encrypted CRUD, generation activation,
  checked-kit reopening and eligible cleanup with Android filesystem sync.
- Resume action: resolve the API-37/test-tool compatibility issue, execute the
  practice UI tests, and add platform security/lifecycle/provider coverage.

### 2026-10-04 — P11 practice UI executed after test dependency correction

**Status:** In progress — additional platform coverage pending.

- Dependency inspection found Compose resolving Espresso 3.5.0. Pinned test-only
  Espresso 3.7.0 (aligned with runner 1.7.0/ext JUnit 1.3.0) and added test-only
  UI Automator for platform interaction.
- `./gradlew :app:connectedDebugAndroidTest --no-daemon` rebuilt the app/test APKs
  but exceeded the harness's 600-second timeout during device execution. It is
  an interrupted invocation, not a successful Gradle test result. Stopped the
  synthetic test app before retrying; no vault files were removed.
- Direct command:
  `adb -s emulator-5554 shell am instrument -w -r -e class com.passkeycompass.ui.recovery.practice.PracticeRecoveryScreenTest -e timeout_msec 90000 com.passkeycompass.debug.test/androidx.test.runner.AndroidJUnitRunner`.
- Result: `OK (2 tests)`, 58.69 seconds; both real Compose practice cases passed.
  The removed-API failure is resolved. Storage passed in the earlier run.
- Resume action: add lifecycle/secure-window, clipboard and ContentResolver
  failure-boundary tests, execute them, then continue P12 in this session.

### 2026-10-04 — P11 platform coverage implemented; verification pending

**Status:** Implemented — verification pending for the added emulator scope.

- Added real MainActivity secure-window/stop/session revocation and late-callback
  tests; fake authorization never opens/writes a local vault.
- Added foreground platform clipboard sensitivity, owned clearing and replacement
  preservation coverage.
- Added Android ContentResolver/descriptor tests with an in-process synthetic
  provider: truncating write/readback, denial/non-content URI rejection, mismatched
  readback and cancellation-before-access.
- Added Compose saved-state recreation coverage for practice input/ceremony abort.
- Remaining wider P11 scope: hardware biometrics/invalidation, full external SAF
  picker/provider matrix, true process death, power loss and API/OEM coverage.
- Resume action: compile/install and execute these tests on the isolated emulator;
  record actual outcomes before beginning P12 implementation.

### 2026-10-04 — P11 added-test compilation correction

**Status:** Implemented — verification pending.

- `./gradlew :app:installDebug :app:installDebugAndroidTest --no-daemon` failed in
  40s at test compilation: the new restoration test imported the coroutine-native
  `StateRestorationTester`, incompatible with the JUnit rule. Debug app installation
  passed; the new test APK was not installed/executed.
- Corrected the import to the JUnit restoration tester; rerunning the command.

### 2026-10-04 — P11 expanded tests executed; clipboard host synchronization corrected

**Status:** Implemented — verification pending.

- Corrected JUnit restoration import; repeated install command passed in 47s.
- `adb -s emulator-5554 shell am instrument -w -r -e timeout_msec 90000 com.passkeycompass.debug.test/androidx.test.runner.AndroidJUnitRunner`
  executed 13 tests in 142.866s: 12 passed, clipboard test failed while waiting
  for a depth-zero accessibility node, before touching the clipboard.
- Replaced that test-only readiness assumption with an explicit bounded Activity
  window-focus check. Provider, lifecycle, storage and three Compose cases passed.
- Resume action: rerun the clipboard case and record the outcome; wider hardware,
  external provider and true process-death coverage remains pending.

### 2026-10-04 — P11 focus blocker; P12 started in the same continuation

**Status:** P11 verification pending; P12 In progress.

- `./gradlew :app:installDebugAndroidTest --no-daemon` passed in 36s. Direct
  `am instrument` for `PlatformSecurityInstrumentedTest` ran 3 tests in 98.488s:
  lifecycle cases passed, clipboard readiness failed because the Activity lacked focus.
- Targeted clipboard retries also failed before clipboard operations (27.738s,
  29.115s). `dumpsys window displays` identified ANR dialogs for Nexus Launcher
  and System UI as focused windows. Stopping the isolated launcher/disabling
  emulator animations did not fully resolve the environment issue.
- Reducing the isolated emulator's rendering resolution and rebooting; the wider
  P11 hardware/OEM/provider/process-death scope remains unfinished.
- P12 decision: persist a non-secret prompt preference per local generation after
  authorized setup/change, stage the restore preference before pointer publication,
  preserve the compatible strong-biometric OR device-credential Keystore policy.
  A one-off alternative unlock will not silently replace the saved preference.
- Resume action: implement bounded durable metadata, authenticated change handling,
  explicit fallback wording and regression tests while P11 runtime recovery proceeds.

### 2026-10-04 — P11 clipboard blocker resolved; P12 implemented

**Status:** P12 Implemented — verification pending.

- On the isolated emulator only, set `wm size 540x1200`, `wm density 210` and
  rebooted. The unchanged focused clipboard case then passed: direct instrumentation
  `-e class com.passkeycompass.security.PlatformSecurityInstrumentedTest#sensitiveClipboardClearsItsClipButPreservesAReplacement -e timeout_msec 90000`, `OK (1 test)`, 17.085s.
  Previous readiness failures are preserved above; final combined execution remains pending.
- Added bounded six-byte `unlock-preference.v1` metadata per generation, atomic
  replacement/fsync, compatible defaults, current-envelope/session proof gating and
  cleanup recognition. Restore stages/fsyncs its chosen preference before activation.
- Added `CHANGE_PREFERENCE`: fresh full key/snapshot authentication with the existing
  alias. Setup/change remembers the choice; one-off alternate unlock does not.
  Preference-write failure preserves valid unlock and opens Settings with a notice.
- Startup/resume reconciles durable preferred prompt, never an unlocked session.
  Extracted the unchanged dual-authenticator key parameters into DeviceUnlockKeyPolicy;
  setup/settings/restore now explicitly describe preference and credential fallback.
- Added 6 data and 4 app JVM regression cases; ADR-006 records policy/durability limits.
- Resume action: add Android persistence/Keystore-policy coverage, run focused JVM
  checks and final combined builds/lint/device execution. Wider P11 device scope remains pending.

### 2026-10-04 — P12 focused verification: test declaration correction

**Status:** Implemented — verification pending.

- Added Android durable preference and actual Keystore parameter/unauthenticated
  operation coverage, plus opt-in synthetic-emulator credential restore/unlock/change.
- Command: `./gradlew :data:testDebugUnitTest :app:testDebugUnitTest :app:installDebug :app:installDebugAndroidTest --no-daemon`.
- Result: failed in 55s at data tests. JUnit rejected one new expression-bodied
  test because its last assertion inferred an exception return type rather than
  `void`; fixed its explicit Unit result. All 68 existing data tests passed.
  Main Kotlin compilation passed; app tests/install/new device execution not established.
- Resume action: repeat focused checks, then execute real platform adapters on the
  disposable credential-configured emulator and run full build/lint verification.

### 2026-10-05 — P12 Android test compilation boundary correction

**Status:** Implemented — verification pending.

- Repeated focused command failed in 45s: app instrumentation attempted to use
  the data module's internal snapshot codec. Main Kotlin and app JVM-test Kotlin
  compiled, debug APK installed, but full test execution/test-APK installation
  was not established.
- Corrected fixtures to use public authenticated repository export/sample-backup
  restore APIs instead of widening the codec's visibility. Removed the unused
  expression in the JUnit return-type correction.
- Machine date crossed to 2026-10-05 during this continuation; prior entries keep
  their actual 2026-10-04 execution dates.
- Resume action: rerun focused JVM/install checks, execute platform tests, then
  complete combined native/release/lint verification and checkpoint documentation.

### 2026-10-05 — P12 JVM/install passed; real credential UI investigation

**Status:** Implemented — final verification pending.

- Repeated focused JVM/install command passed in 53s. New 6 data and 4 app
  regressions passed; app/test APKs installed. Test visibility/return errors resolved.
- Direct full instrumentation with `syntheticCredentialPin=<disposable-emulator-only value>`
  and `timeout_msec=120000` executed 17 tests in 138.149s: 16 passed, opt-in
  real credential flow failed waiting for a PIN accessibility label.
- Actual Keystore key policy/non-exportability/unauthenticated-operation rejection,
  preference persistence/generation selection, all lifecycle/clipboard/provider,
  storage and three Compose cases passed; no test was skipped in this run.
- A synthetic screen lock was configured only in the isolated emulator. Its value
  is omitted from project documentation. Investigating whether the credential
  prompt's presentation or the selector caused the remaining failure.
- Resume action: inspect the real system prompt, fix the appropriate boundary,
  rerun it, then finish combined checks and update the verified checkpoint.

### 2026-10-05 — P11 real credential automation boundary investigation

**Status:** Verification pending for opt-in real credential flow.

- Confirmed `dumpsys window displays` showed a focused `BiometricPrompt`; the
  PIN label and focused window were omitted from accessibility. Updated only the
  opt-in emulator fixture to inspect focused shell window metadata.
- Targeted install/device retries: install passed in 37s, device 3-test run in
  29.905s still failed accessibility focus; install passed in 38s, 3-test run in
  11.423s reached the prompt but restore returned AUTHENTICATION; install passed
  in 41s, 1-test run in 42.276s timed out waiting for completion after key injection.
- Added test-only idle readiness and key-injection result assertions. Temporary
  diagnostics record only error codes/types/source lines and must be removed
  before final verification; no credential/provider exception text is logged.
- Other 16 device cases and the 10 new JVM cases remain passing in prior checks.
- Resume action: finish investigating actual system input, then remove temporary
  diagnostics and run combined verification. No successful real credential flow
  is claimed until its authenticated callback/storage checks pass.

### 2026-10-05 — P11 authenticated operation failure identified; final checks started

**Status:** P11 Blocked for real credential success; P12 final verification pending.

- Test-only window-metadata readiness fixed secure-prompt discovery and idle/key
  injection assertions confirmed system input injection. The system returned
  authentication success, but the authenticated cipher's wrap `doFinal` threw
  `IllegalBlockSizeException`, caused by `KeyStoreException`, numeric provider code 2
  (user authentication required). Restore safely returned AUTHENTICATION.
- Additional exact runs: test APK install 36s; background targeted case failed in
  12.071s; debug install 40s and targeted case failed in 11.031s. Earlier typed
  cancellation (code 5) belonged to the timed-out attempt; it was not a success.
- The failure's scope is this API-37 ARM64 image/real prompt/key-provider path;
  hardware/API comparison is required before attributing it to an OS, library or
  application defect. Do not change to an authentication-free or weaker key policy.
- Removed all temporary DeviceUnlockTest diagnostics. The opt-in regression remains
  executable with a disposable emulator credential; its failure is not silently
  converted to an assumption skip when opted in. Default runs omit that optional
  credential parameter and report the unexecuted positive flow separately.
- Resume action: final JVM/build/lint/default connected suite verification; record
  passing scope and outstanding credential blocker. Then reproduce the opt-in flow
  on a stable API-30–36 emulator/physical test phone and compare prompt/Keystore behavior.

### 2026-10-05 — Combined build/JVM/lint passed; device report qualification

**Status:** P12 verified for implementation/JVM/Android metadata and key-policy scope;
P11 real credential success remains Blocked.

Exact command (JDK 17, from `passkey-compass-android/`):

```sh
./gradlew :domain:test :core:test :data:testDebugUnitTest \
  :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin \
  :app:assembleDebugAndroidTest :app:assembleDebug :app:assembleRelease \
  :app:lintDebug :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.timeout_msec=120000 \
  --max-workers=2 --no-daemon
```

- `BUILD SUCCESSFUL in 10m 22s`, 213 actionable tasks. Current JVM scope is
  152 tests (domain 9, core 18, data 74, app 51); the ten new data/app tests ran
  in focused checks, unchanged suites were up-to-date. No JVM failures/errors/skips.
- Debug/minified unsigned release APKs and test APK built; lint 0 errors,
  19 warnings (one added test-only UI Automator version warning). Merged release
  manifest has no test host or INTERNET permission; backup exclusions retained.
- Connected execution passed 16 cases. The opt-in positive credential case was
  not supplied a credential, so raised AssumptionViolatedException. AGP's XML
  serialized that omission as one failure despite Gradle success; this is not
  evidence that the credential case passed. Its separately opted-in failure remains
  recorded above. SDK constant readback confirms provider code 2 is
  ERROR_USER_AUTHENTICATION_REQUIRED.
- Added a runtime annotation and explicit default runner filter for the existing
  opt-in case. Default connected execution will select the 16 credential-independent
  cases and produce an unambiguous report; direct opt-in adb execution remains
  available and still fails on this image. No failure assertion was relaxed.
- Resume action: verify the runner filter/remaining report, then update section 22,
  Phase A–E progress, READMEs and P11/P12 phase statuses with the blocker intact.

### 2026-10-05 — Final selected device scope passed; P12 checkpoint verified

**Status:** P12 Completed for the stated scope; P11 broader real-auth scope Blocked.

```sh
./gradlew :data:testDebugUnitTest :app:compileDebugAndroidTestKotlin \
  :app:connectedDebugAndroidTest :app:lintDebug \
  -Pandroid.testInstrumentationRunnerArguments.timeout_msec=120000 \
  --max-workers=2 --no-daemon
```

- Result: `BUILD SUCCESSFUL in 3m 58s`, 124 actionable tasks. Default runner
  selection now executes **16 tests**, zero failures/errors/skips, verified in
  `app/build/outputs/androidTest-results/connected/debug/TEST-PasskeyCompass_P11(AVD) - 17.xml`.
  The annotated disposable-credential journey is outside this selected default
  scope; its opted-in failure remains unresolved and recorded above.
- XML suite-header audit corrects the earlier reported 152 to **153 JVM tests**:
  domain 9, core 18, data 74, app 52; zero failures/errors/skips. The older app
  count was one low. A shell counting helper was unavailable (`rg` missing);
  dedicated content reads verified the actual suite counts instead.
- Lint readback: 0 errors, 19 warnings. The preceding combined command verified
  debug/minified release/test APK builds. No production code changed afterward;
  only test selection metadata/annotation and test formatting were adjusted.
- All temporary diagnostics are absent from source. No credentials are logged.
  Metadata framing/durability and prompt-policy decisions are documented in ADR-006.
- Remaining: P11 positive credential `doFinal` rejection on this image and wider
  hardware/provider/process-death/power-loss evidence, plus P13–P15.
- Exact resume: provision a stable API-30–36 disposable emulator, execute the
  opted-in credential journey with synthetic material, compare the
  returned crypto operation/provider authorization, and remediate the demonstrated
  cause without bypassing authentication. Manually compare a physical test phone;
  the automatic fixture accepts emulator input only. P13 guidance/accessibility can proceed
  independently. Update PROJECT_CONTEXT.md/READMEs to section 22 now.

### 2026-10-05 — Continuation checkpoint documentation verified

**Status:** Completed — documentation scope; P11 credential blocker remains open.

- Updated PROJECT_CONTEXT.md section 22, its top checkpoint and existing Phase A–E
  progress block, plus both READMEs and current P11/P12 statuses/resume actions here.
- Read back all current summaries against source and actual XML/lint results:
  153 JVM tests, 16 selected executed Android tests, 0 lint errors/19 warnings;
  opted-in real credential failure is explicitly retained outside passing scope.
- Readback confirms no temporary diagnostics remain in Kotlin source and the
  release manifest excludes test hosts/INTERNET while retaining backup exclusions.
- No code changes follow the final native checks; subsequent edits are Markdown
  only. Artifacts/reports remain available in module build folders.
- Next: resolve the P11 provider authorization failure on a stable comparison
  target; P13 guidance/accessibility can proceed independently. P14/P15 unchanged.

### 2026-10-05 — All remaining phases requested; P11 resumed

**Status:** In progress.

- Read section 22 and current source rather than restarting completed phases.
- User requested all remaining phases (P11/P13/P14/P15). Existing isolated
  `emulator-5554` is attached. Investigating the positive credential operation
  before platform/UI hardening, guidance and release preparation.
- P14 original baseline/refined source and publisher/signing/review inputs for
  external release work are being checked; blocked requirements will retain their
  actual status rather than be replaced with invented wording or release claims.
- Last verified scope remains 153 JVM tests and 16 selected Android cases.
- Resume: reproduce/resolve real prompt authorization, implement P13, check P14
  source availability, prepare P15 artifacts/evidence and run actual available checks.

### 2026-10-05 — Stable comparison target provisioned; P14 source decision

**Status:** P11 In progress; P14 Blocked by user direction.

- User confirmed **Keep P14 blocked** until the original approved wording exists.
  No substitute baseline/refined wording will be invented.
- Downloaded Google's API-35 AOSP ARM64 r02 image into the approved temporary
  directory; SHA-1 matches repository metadata:
  `2026a06409db630b56711afdbffb457c1dbaed49`. Created isolated API35 AVD at
  540×1200/210dpi; original user AVDs were not edited.
- An initial repository-query helper failed due to local Python certificate setup;
  system curl fetched repository metadata successfully with TLS verification enabled.
- Resume: boot comparison AVD, configure synthetic screen lock and execute the
  opted-in real credential journey on stable Android before modifying key behavior.

### 2026-10-05 — API35 comparison booted; test hardware guard corrected

**Status:** In progress.

- API35 AVD booted (`sys.boot_completed=1`), synthetic emulator screen lock
  configured, existing debug/test APKs installed successfully with adb.
- Opt-in credential run failed at the test's emulator model-name guard before
  invoking authentication (0.046s). AOSP image hardware is `ranchu`; corrected
  the test guard to emulator hardware (`ranchu`/`goldfish`) instead of Google
  model naming. Physical devices remain outside automatic credential input scope.
- Resume: compile/install updated fixture and rerun actual credential operations.

### 2026-10-05 — Stable comparison reproduces credential failure

**Status:** In progress — P11.

- Updated test installation passed in 30s. API35 opted-in restore reached prompt
  but returned AUTHENTICATION (9.696s). A bounded comparison using strong-biometric
  OR credential prompt flags also failed (debug install 29s; opted-in 9.014s).
  Reverted that experimental flag change; key policy/production behavior unchanged.
- Added an explicitly opted-in framework-only crypto-binding comparison, using a
  fresh unique key and real native prompt without AndroidX or vault storage. This
  distinguishes library forwarding from emulator/platform token authorization.
- Resume: execute framework comparison, retain failing evidence, proceed with
  independent UI/release work while investigating the demonstrated cause.

### 2026-10-05 — Framework reproducer failed; P13 started

**Status:** P11 positive credential Blocked; P13 In progress.

- `./gradlew :app:installDebug :app:installDebugAndroidTest --max-workers=2 --no-daemon`
  passed in 35s. Native framework-only opt-in comparison failed in 9.327s:
  successful prompt result was followed by IllegalBlockSizeException/KeyStoreException.
  This reproducer has no AndroidX prompt, vault, restore or persistence dependency.
  The failure is therefore below the app's restore/storage layer on these images.
- The original application key policy is retained. Hardware validation and broader
  API/platform investigation remain P11 blockers; no authentication bypass added.
- P13 now starts: neutral official-provider guidance, responsive bounded layouts,
  scroll/IME/large-text behavior, accessible headings/selection/checkbox semantics
  and actual Compose tests. P14 remains blocked by confirmed user direction.
- Resume: implement/execute P13, then release artifact/evidence preparation (P15).

### 2026-10-05 — P13 implemented; verification pending

**Status:** Implemented — verification pending.

- Expanded Passkeys with neutral guidance on service/provider ownership, cross-device
  recovery, password/passkey/vault distinctions and explicitly opened official guides.
  Google/Apple/Microsoft Learn URLs fetched successfully; a draft Microsoft support
  shortcut returned 404 and was replaced before shipping.
- Added scrollable first-run/locked/recovery screens, large-text adaptive Welcome
  cards, bounded 840dp app content, orientation support, single-scroll vault list,
  editor/recovery IME padding and scrollable generator. Removed duplicate shell insets.
- Added heading/live-region semantics, selected radio state/groups, single accessible
  checkbox targets and password-length slider label. Theme/colors/fonts retained.
- Added four Android large-text/short-screen guidance/control tests and a real palette
  contrast JVM test. No hardware/TalkBack execution is inferred from semantics alone.
- Resume: compile/run P13 tests on API35, fix actual failures, then implement P15
  privacy/notices, release signing configuration and reproducible artifact checks.

### 2026-10-05 — P13 targeted checks passed; P15 started

**Status:** P13 implementation/targeted automated checks passed; P15 In progress.

- Command: `./gradlew :app:testDebugUnitTest :app:installDebug :app:installDebugAndroidTest --max-workers=2 --no-daemon`
  passed in 53s. Palette contrast JVM check and app regressions passed; no Kotlin errors.
- Direct `am instrument -e class com.passkeycompass.ui.GuidanceAccessibilityTest -e timeout_msec 120000`
  returned `OK (4 tests)` in 12.842s on API35. All double-text/short-screen,
  selection/control-height, guidance distinction and explicit link cases passed.
- Manual TalkBack, broader screen/IME/orientation and physical-device checks remain
  distinct from these executed tests. P13 final combined verification pending.
- P15 starts: privacy/notices UI, optional environment-backed signing, unsigned
  release bundle/artifact manifest/native-page checks, dependency/license inventory
  and evidence/resume documentation. Independent human security assessment, publisher
  identity/contact, Play console submission and actual production signing are external
  requirements and cannot be claimed from local build checks.
- Resume: implement preparation tooling/evidence and run checks with all remaining
  blockers explicitly maintained.

### 2026-10-05 — P15 resumed; generated-assets API correction

**Status:** In progress — release preparation; verification pending.

- Inspected existing privacy/notices UI and optional environment-backed signing changes.
  Finishing bundled license texts, dependency metadata and reproducible artifact checks.
- Command `./gradlew :app:exportReleaseInventory --max-workers=2 --no-daemon`
  failed at configuration in 19s: AGP 9 disallows Provider instances in the legacy
  Android SourceSet API. No inventory or application build is claimed from this run.
- Changed generated assets to the supported Variant Sources API with a typed
  task output DirectoryProperty; no compatibility flag or policy bypass added.
- Repeated inventory command reached execution but failed in 34s resolving the
  unfiltered legacy artifact API's ambiguous local `:data` variants. Switched to
  an external-module-filtered ArtifactView; local project modules are not third-party
  dependencies. Both preparation-tool failures are retained here for reproducibility.
- API35 `emulator-5556` remains attached. Positive credential failures on API35/API37
  and user-confirmed P14 source blocker are unchanged.
- Resume: rerun inventory, finish license assets/release verifier and evidence docs,
  then execute combined native and selected-device checks.

### 2026-10-05 — P15 preparation implemented; combined verification pending

**Status:** Implemented — verification pending for local preparation scope.

- Runtime inventory now passes: `:app:exportReleaseInventory` succeeded in 26s,
  initially showing two parent-inherited gaps; bounded parent-POM resolution then
  passed in 25s with **131 components / zero missing license metadata**. Preserves
  metadata provenance and bundled NOTICE/LICENSE texts; identical texts are deduplicated.
- Packaged Geist OFL, Apache 2.0 and pinned Protocol Buffers BSD notices, offline
  privacy text and public Welcome/Settings notices entry. Long notice content uses
  lazy paragraphs rather than one unbounded measured Text.
- Added optional all-or-nothing environment signing, version inputs, resource shrinking,
  explicit cleartext denial and ordinary keystore ignore patterns. Default release
  remains unsigned; no publisher credential or production key was created.
- Added packaged-manifest/backup/notices/inventory/zip/64-bit ELF verifier and release/
  MASVS-oriented evidence handoff docs. These are engineering tools/evidence, not
  independent audit, vulnerability scanning, signing validation or Play submission.
- Resume: run JVM/debug/minified APK/AAB/lint/selected Android checks, inspect actual
  artifact reports and address failures; retain hardware/credential/study/publisher blockers.

### 2026-10-05 — P13/P15 combined native/device/artifact checks passed

**Status:** P13 automated implementation scope Completed; P15 local preparation
verification passed. External/manual requirements remain open.

Using installed Homebrew JDK 17, from `passkey-compass-android/`:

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

- Gradle `BUILD SUCCESSFUL in 7m 38s`, 222 actionable tasks (61 executed/161 up-to-date).
  App JVM suite reran; domain/core/data unchanged suites were up-to-date. Current
  scope **154 JVM cases** (domain 9/core 18/data 74/app 53), including new contrast test.
- Connected XML: **20 executed Android cases, zero failures/errors/skips**, API35
  `emulator-5556`: previous 16 selected cases plus four large-text/short-screen guidance
  cases. Both annotated credential journeys remain outside this default passing scope.
- Debug/test APK, minified/resource-shrunk unsigned release APK and unsigned release
  AAB built. Lint readback **0 errors / 16 warnings**; warnings were not suppressed.
- Packaged release verifier PASS: reviewed permissions/exported components, explicit
  offline/cleartext and modern/legacy exclusion policies, orientation/IME, six notice/
  inventory assets, 131 runtime components with license provenance, 16KB native zip
  and ELF load alignment. APK signature verified **false**, as expected for unsigned
  default. AAB structure/assets/ELF pass; delivery-APK/signing/runtime checks are separate.
- Evidence: `app/build/reports/release-verification.json` includes artifact sizes and
  SHA-256. No credentials or device data were written to it.
- Resume: exercise unsigned-signature rejection/partial-signing configuration and
  public notices/layout smoke checks, then publish checkpoint section 23 and both READMEs.
  Physical/TalkBack, positive real authentication, independent review, publisher/Play
  inputs and approved P14 wording remain unfinished.

### 2026-10-05 — P15 negative configuration/artifact checks behaved as required

**Status:** Local signing/preparation boundaries verified; production signing remains external.

- `python3 tools/verify_release.py --build-tools "/Users/harshkumar/Library/Android/sdk/build-tools/36.0.0" --require-signed --report app/build/reports/unsigned-rejection.json`
  exited 1: unsigned default APK was correctly rejected. The main successful artifact
  report was preserved; no false successful signature evidence was created.
- `env -u PC_RELEASE_STORE_PASSWORD -u PC_RELEASE_KEY_ALIAS -u PC_RELEASE_KEY_PASSWORD PC_RELEASE_STORE_FILE=/nonexistent/disposable-release-check.jks JAVA_HOME="/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home" PATH="/opt/homebrew/opt/openjdk@17/bin:$PATH" ./gradlew help --max-workers=2 --no-daemon`
  intentionally failed in 13s with the value-free all-four-variables error. No signing
  secret or real keystore was supplied. These expected negative results are not
  unresolved application build failures.
- Connected tests uninstall the debug package on completion. Reinstalled current
  debug APK with `adb -s emulator-5556 install -r`; cold MainActivity launch succeeded
  (3315ms). UIAutomator readback confirms public Welcome privacy/notices entry.
- Resume: finish public notices/rotated large-text smoke check and checkpoint documentation.

### 2026-10-05 — Public notices/layout smoke passed; available implementation complete

**Status:** P13 stated implementation/automated scope and P15 local preparation Completed.
Remaining device/external scope is explicitly Blocked/pending, not release completion.

- `adb -s emulator-5556 install -r app/build/outputs/apk/debug/app-debug.apk` succeeded;
  `am start -W -n com.passkeycompass.debug/com.passkeycompass.MainActivity` cold launch
  returned Status ok. UIAutomator readback showed the public privacy entry and its
  packaged local-data/authentication/provider/clipboard explanation without unlocking.
- On this disposable emulator only, `wm user-rotation lock 1` plus
  `settings put system font_scale 2.0`, scrolling and UIAutomator readback confirmed
  Verify/Continue/privacy actions were reachable in landscape and privacy entry opened.
  This is an automated public-layout smoke check, not manual TalkBack/full-graph/IME proof.
- Restored original font scale **1.0** and rotation policy **free**; readback confirmed both.
  No real credential or vault was entered and no user AVD was altered.
- Source has not changed after combined native/device/artifact checks. Only checkpoint
  docs now change; no broad repeated test execution is necessary for those Markdown edits.
- Exact next work: manually reproduce real credential crypto on a physical API30+
  test phone and identify/remediate the demonstrated authorization failure without
  weakening policy; execute pending biometric/provider/process-death/power-loss/
  recovery/backup/TalkBack/signed-runtime matrix. Obtain independent assessment and
  publisher/Play/signing inputs. Keep P14 blocked until approved wording arrives.
- Updating PROJECT_CONTEXT.md section 23, the Phase A–E summary, both READMEs and
  release/evidence statuses against the actual reports/hashes before finishing.

### 2026-10-05 — Section 23 and continuation documentation verified

**Status:** Completed — documentation/checkpoint scope.

- Updated PROJECT_CONTEXT.md section 23, its top checkpoint/security/UI map and existing
  Phase A–E progress summary; both READMEs, phase statuses and local release/evidence
  handoff align with the actual reports. Historical commands/failures remain intact.
- Readback confirms 154 JVM cases (9/18/74/53), 20 selected executed API35 cases,
  lint 0 errors/16 warnings, unsigned release APK/AAB and packaged verifier scope.
  Artifact sizes/SHA-256 match `release-verification.json`; optional positive real
  credential tests remain separately failing/excluded from passing scope.
- Qualified public smoke scope accurately: portrait at default text, landscape at
  system font scale 2.0; four separate Compose cases used double text/short constraints.
  P11 real auth, manual device/accessibility evidence, P14 missing source and P15
  independent assessment/publisher/signing/Play requirements remain explicit.
- No new app source edits or native test claims follow the successful combined check;
  final changes were Markdown only. Resume from section 23, with a physical synthetic
  test-phone credential comparison as the first unresolved action.

### 2026-10-05 — Continuation inspection started

**Status:** In progress — inspection/report scope; no application implementation changes.

- User requested an existing-project status report and exact continuation point before
  further implementation. Read PROJECT_CONTEXT.md, WORK_PROGRESS.md, Android README,
  release preparation and security evidence; retain the existing four-module architecture.
- Latest documented checkpoint remains section 23: qualitative 65–70% implementation,
  154 JVM cases, 20 selected executed API35 cases, unsigned release artifacts and
  the separately failing positive credential operations on API35/API37.
- Scope: compare current source/features/security boundaries and test evidence with
  requirements; run available native baseline checks and check device availability.
- Resume action: finish source/build inspection and report confirmed completion,
  limitations and prioritized P11/manual/security/release work before coding.

### 2026-10-05 — Continuation source and baseline verification finished

**Status:** Completed — source/status inspection and available baseline checks only.

- Source matches section 23: native Kotlin/Compose, four modules, MVVM/session-scoped
  navigation, encrypted private-file snapshots (not Room), Keystore-authenticated
  envelopes, AES-GCM/Tink HKDF portable backups, separately held recovery keys,
  staged restore/replacement, readiness/cleanup, isolated practice, settings and
  neutral guidance/offline notices. The reference palette is present in Color.kt.
- Inspected authentication/key policy/session, repository/snapshot/generation/cleanup,
  recovery ceremony/import/activation, SAF, clipboard, account UI and tests. Production
  Kotlin search found no TODO/FIXME, logging calls, localStorage or rememberSaveable;
  SavedStateHandle matches were comments describing its exclusion. This focused
  inspection is not independent security assessment or proof of absence of flaws.
- With Homebrew JDK 17, from `passkey-compass-android/`:

  ```sh
  env JAVA_HOME="/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home" PATH="/opt/homebrew/opt/openjdk@17/bin:$PATH" ./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:assembleDebug :app:assembleRelease :app:bundleRelease :app:lintDebug --max-workers=2 --no-daemon
  python3 tools/verify_release.py --build-tools "/Users/harshkumar/Library/Android/sdk/build-tools/36.0.0" --bundle app/build/outputs/bundle/release/app-release.aab
  ```

- Gradle: **BUILD SUCCESSFUL in 25s**, 221 actionable tasks (4 executed,
  217 up-to-date). JVM suites, instrumentation packaging, main compilation and APK/AAB
  outputs were up-to-date; this was an incremental baseline check, not fresh test
  execution or a clean rebuild. Inventory regenerated: 131 components, no missing
  license metadata. Lint XML retains 0 errors/16 warnings.
- Existing JVM XML headers confirm 154 cases (domain 9/core 18/data 74/app 53), no
  failures/errors/skips. Existing API35 connected XML confirms 20 selected cases,
  no failures/errors/skips; Android tests were not re-executed in this inspection.
  Both positive credential tests remain explicitly excluded from that passing scope.
- Packaged verifier: **PASS**, unsigned APK signature false as expected; release APK
  and AAB hashes still match section 23. No new compiler/build problem was found.
- `/Users/harshkumar/Library/Android/sdk/platform-tools/adb devices -l` shows only
  `emulator-5556`; no physical test phone is attached. The prior API35/API37 positive
  credential failures, including framework-only reproduction, remain unresolved.
- No application code, key policies or file formats changed; no data migration occurred.
  Retain qualitative 65–70% implementation/30–35% remaining, not release readiness.
- Next: deliver the current-state report, then resume P11 with physical test-phone
  credential/crypto comparison and cause-specific remediation. Broader device/recovery/
  accessibility evidence, independent review and publisher/signing/Play inputs remain;
  P14 stays blocked until original approved wording is supplied.

### 2026-10-05 — P11 authentication continuation started

**Status:** In progress.

- User requested implementation of the next phase. Resumed section 23 and the
  existing app/native positive credential fixtures and ADR-006; no restart.
- Device check: only isolated API35 `emulator-5556` is attached; physical comparison
  is unavailable at phase start. Existing fixtures automatically inject credentials
  only on disposable emulators and have no physical manual-entry mode.
- Scope: diagnose prompt/Keystore operation authorization against platform behavior;
  preserve per-operation authentication, crypto formats and existing vault data.
  If hardware is required, add a physical-device-safe, explicitly opted-in comparison
  with manual system credential entry and isolated synthetic storage/keys.
- Required verification: focused authentication/ownership regressions, Android fixture
  compilation/execution where available, debug/minified release builds and lint;
  distinguish physical execution and passing versus blocked credential evidence.
- Resume action: inspect platform operation/token forwarding and reproduce on an
  isolated target, then implement the demonstrated correction or manual test seam.

### 2026-10-05 — P11 early-AAD cause identified; correction implemented

**Status:** Implemented — verification pending.

- AOSP Keystore2 source shows pre-authentication `updateAAD` performs an actual
  operation, caches its authorization error and makes later `doFinal` throw it.
  Both application and earlier native-only reproducer used this same ordering.
- Created fresh isolated `PasskeyCompass_AAD35` using the installed API35 image;
  stopped the earlier isolated comparison emulator for resources. User AVDs and
  existing vaults were not changed. Generated/configured only a synthetic screen lock.
- Old native fixture executed on this fresh image: 1 case, 1 failure in 11.571s,
  IllegalBlockSizeException/KeyStoreException after prompt success. `am instrument`
  returned shell exit 0 despite the JUnit failure; result text is the test verdict.
- Initial corrected-fixture installation passed in 37s, but the subsequent host
  invocation failed before test execution because the tool's shell did not retain
  the ephemeral PIN environment variable (KeyError). No corrected passing result
  is claimed from that attempt. The new temporary runner keeps random input in
  one process and checks JUnit outcomes, without retaining credentials in files.
- Changed DeviceUnlockManager to defer unchanged envelope AAD until successful
  CryptoObject callback for setup/unlock/change/restore; no Cipher reinitialization,
  weakened authentication, key rotation or format change. ADR-007 records rationale
  and existing-data compatibility; no migration is required.
- Added early-AAD negative control, native correct-AAD roundtrip/wrong-context/fresh-
  unauthenticated-operation checks, actual setup/account/unlock fixture and stronger
  restored-content assertions. Added physical manual prompt mode without credential
  arguments; automated input still rejects physical devices. Setup refuses existing
  legacy aliases; restore/native fixtures use unique test keys/storage.
- Resume: compile changed app/test APKs, boot the fresh disposable AVD with clean
  synthetic state and execute all four interactive cases; then full native/selected
  device checks and update checkpoint only after verification.

### 2026-10-05 — P11 corrected sources compile; disposable-target readiness corrected

**Status:** Implemented — verification pending.

- `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest --max-workers=2 --no-daemon`
  with JDK 17 passed in 56s; changed main/test Kotlin and both APKs rebuilt.
- First temporary provisioning helper stopped before instrumentation because it
  expected the word "success" in screen-lock setup output. Corrected it to verify
  the synthetic lock with Android's own value-free success check; no credential
  output was displayed or retained.
- `python3 <approved-temp>/p11-auth-run.py` then executed four opted-in cases in
  110.794s; all failed before authentication because the prompt never received focus.
  Window metadata showed NotificationShade/lockscreen, not a crypto failure. A fresh
  AVD can activate keyguard after setting a PIN. The host helper now keeps that
  disposable screen awake and unlocks keyguard with its generated synthetic input
  before executing instrumentation. Test assertions/authentication policy unchanged.
- Resume: repeat the fresh-target interactive run; distinguish readiness failures
  from actual authenticated operations before advancing the verified checkpoint.

### 2026-10-05 — P11 corrected positive credential operations passed on API35

**Status:** Implemented — final verification pending.

- From `passkey-compass-android/`, executed
  `python3 /var/folders/88/3ykq2r_d28b3zn5whd67_5nm0000gn/T/omnirush/p11-auth-run.py`.
  The temporary runner reinitializes only the newly created named synthetic AVD,
  generates a random in-process test PIN, unlocks keyguard and directly selects:
  `frameworkPreAuthenticationAadPoisonsThePendingOperation`,
  `frameworkCredentialCryptoBindingComparison`,
  `realCredentialPromptSetsUpAndReopensAnEncryptedVault`, and
  `realCredentialPromptRestoresUnlocksAndRemembersWithoutReplacingItsKey`.
- Result: **OK (4 tests)** in 60.158s, zero failures. Actual system credential
  prompts and authenticated Keystore wrapping/unwrapping now succeed on API35.
- Evidence includes setup/encrypted account persistence/reopen/session revocation;
  fresh restore/content/unlock/preference change/same-key preservation/missing-key
  recovery; native encrypt/decrypt, wrong-AAD rejection and fresh unauthenticated
  operation rejection. Deliberate old early-AAD ordering reproduces cached denial.
- The earlier supposed platform-only blocker was an application ordering flaw
  duplicated in the native fixture. Corrected ordering resolves it on this image
  while retaining the same per-operation authentication policy and v1 data formats.
- No physical/hardware/OEM execution is inferred from this emulator result.
- Resume: full JVM/debug/test/minified APK/AAB/lint/default selected Android checks,
  packaged verifier and API37 comparison if available, then checkpoint documentation.

### 2026-10-05 — P11 corrected API35 combined regression/release checks passed

**Status:** Completed — AAD correction/API35 authentication and combined baseline scope;
API37 comparison and broader hardware/P11 work remain pending.

With JDK 17, from `passkey-compass-android/`:

```sh
./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:assembleDebug :app:assembleRelease :app:bundleRelease :app:lintDebug :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.timeout_msec=120000 --max-workers=2 --no-daemon
python3 tools/verify_release.py --build-tools "/Users/harshkumar/Library/Android/sdk/build-tools/36.0.0" --bundle app/build/outputs/bundle/release/app-release.aab
```

- Gradle **BUILD SUCCESSFUL in 7m 28s**, 222 actionable tasks (27 executed/195
  up-to-date). Changed app JVM suite ran; unchanged domain/core/data suites up-to-date.
  Existing scope remains 154 passing JVM cases; no new JVM case was added.
- Connected report `TEST-PasskeyCompass_AAD35(AVD) - 15.xml` has **20 tests,
  zero failures/errors/skips**. These are default selected cases, separate from the
  four interactive cases passed in the preceding direct execution (24 distinct
  Android cases verified on API35 in this continuation).
- Debug/test APK, changed minified/resource-shrunk unsigned release APK and unsigned
  AAB built. Lint **0 errors/16 warnings**; no new warnings/suppressions.
- Packaged verifier **PASS**; 131 runtime components, manifest/backup/notices/native
  alignment checks pass; APK signature false as expected for unsigned output.
- Resume: compare the same four interactive regressions on a fresh isolated API37
  target, then update current security/context/README checkpoint with resolved
  ordering flaw, accurate passing scope and still-pending hardware/provider/release work.

### 2026-10-05 — P11 API37 comparison readiness interrupted

**Status:** API35 correction verified; API37 comparison pending.

- Created separate fresh `PasskeyCompass_AAD37` with the installed Google Play API37
  image and small test display. Switching serial initially raced adb transport closure;
  the temporary helper now waits for both expected AVD identity and boot completion.
  That failed host invocation did not execute Android cases.
- `python3 <approved-temp>/p11-auth-run.py PasskeyCompass_AAD37` configured synthetic
  lock/installed APKs but instrumentation returned **Process crashed** before any test
  status. No API37 positive pass is claimed. Scoped system diagnostics show multiple
  OS/Google process-start ANRs, including SystemUI/phone/GMS and debug process startup,
  rather than a reported application crypto callback failure.
- This Mac has 8GB RAM; the fresh Play image was using 2GB/2 cores. Retrying only the
  new disposable target with 3GB/4 cores and a post-boot settling interval. Neither
  application policy nor assertions are changed to accommodate the environment.
- Resume: complete the API37 comparison if stable; otherwise record the exact
  environment blocker while retaining the fully verified API35 correction scope.

### 2026-10-05 — P11 API37 resource retry still failed

**Status:** API35 verified; API37 comparison unresolved.

- Repeated temporary API37 runner with 3GB/4 cores/post-boot wait executed four
  cases in 199.740s, all failed: restore prompt-focus timeout, setup typed failure,
  native correct-order and early-AAD-control callback timeouts. This is not positive
  API37 crypto evidence, and the setup failure has not been attributed to a specific
  cause. Application/assertions unchanged since the passing API35 build.
- Scoped preceding system diagnostics show many Google Play/SystemUI/phone startup
  ANRs on this image. One final environment comparison will reduce optional GMS,
  Play Store and assistant background packages only in the new disposable AAD37
  target; Keystore/Gatekeeper/SystemUI, lock credential and app key policy remain.
- Resume: execute that comparison, record any constrained passing scope accurately
  or keep API37 blocked; then finish the verified API35 continuation handoff.

### 2026-10-05 — P11 API37 authenticated comparison passed after test-environment reduction

**Status:** Completed — four interactive comparison cases on the constrained API37 AVD.

- `python3 /var/folders/88/3ykq2r_d28b3zn5whd67_5nm0000gn/T/omnirush/p11-auth-run.py PasskeyCompass_AAD37`
  returned **OK (4 tests)** in 59.961s, no failures. Same application/test APKs as the
  preceding successful native/build/API35 checks; no further source edits.
- Only in newly created `PasskeyCompass_AAD37`, disabled optional GMS, Play Store,
  Android System Intelligence and Google assistant background packages after boot;
  Keystore/Gatekeeper/SystemUI/authentication policy were not changed. Target used
  3GB/4 cores, 540×1200/210dpi. This is a constrained test-image comparison, not
  evidence of a stock physical/OEM device or default Google Play image's stability.
- Actual setup/encrypted account/unlock and restore/content/unlock/authorized change/
  missing-key recovery pass with real system PIN prompts. Native after-authentication
  AAD encrypt/decrypt succeeds, wrong context and fresh unauthenticated use fail;
  deliberate early-AAD control reproduces the cached denial on API37 too.
- Historical credential blocker is now explained by application input timing and
  reproduced/fixed on both images. Earlier host/startup/focus/typed failures remain
  in this history; they were not suppressed or counted as passes.
- Resume: document section 24, update ADR-007/evidence/READMEs, retain accurate
  154 JVM / 20 selected + 4 interactive API35 / 4 interactive constrained API37
  scopes and prioritize remaining full sensitive graph/process-death/SAF work.

### 2026-10-05 — P11 correction checkpoint documented; continuation handoff

**Status:** Completed — authenticated-AAD implementation and stated automated verification scope.

- Updated PROJECT_CONTEXT.md section 24/top/source map/Phase A–E estimate, ADR-007,
  both READMEs, security evidence, release preparation and current P11/P12 statuses.
  Prior failed commands/old artifact hashes remain in execution history.
- Current evidence: 154 JVM cases (app's 53 reran; others up-to-date); 20 default
  selected API35 cases plus four direct interactive cases, all passed (24 distinct).
  Same four interactive cases also passed on constrained API37; disabling optional
  Google background packages there is explicit. Hardware/manual execution not claimed.
- Release artifact report: APK 4,872,189 bytes / SHA-256
  `4dfe23171c4a3298d69e3dc21801a2d1e9364694271b15ce781c33addee8dcbb`;
  AAB 6,125,274 bytes / SHA-256
  `c1aa1e301c06a88d6f5eb84c641d3d1d82692aab029dfa5a8da82f47b3157e38`.
  Unsigned outputs and lint 0 errors/16 warnings remain accurately qualified.
- Stopped only the new AAD37 comparison, restored prior isolated `PasskeyCompass_API35`
  on `emulator-5556` and installed the corrected debug APK successfully. User AVDs,
  real credentials and source UI were not changed. No data-format/key migration.
- Application/test source has not changed after successful native/device/artifact
  checks; final edits are Markdown. Reading current docs against those results is
  the final verification; no extra unchanged runtime tests are required.
- Resume: P11 full authenticated Compose/saved-state/bundle/actual process-death and
  real picker/provider journeys on emulators. Physical biometric/invalidation/OEM,
  power/device-loss/Android transfer, manual TalkBack, independent assessment and
  publisher/signing/Play work remain. P14 remains blocked by original-wording requirement.

### 2026-10-05 — P11 full vault UI/lifecycle continuation started

**Status:** In progress.

- User will use an Android phone and requested continuation. Resumed section 24;
  the authenticated-AAD correction and existing architecture remain the checkpoint.
- Initial `adb devices -l` sees only `emulator-5556`. Requested USB debugging/host
  authorization and manual system-prompt approval; no phone credential is requested.
- Scope: actual vault CRUD/search/generator/reveal/copy UI and lock/background/
  recreation/inactivity sensitive-state cleanup with isolated synthetic storage.
  Inspect production composition/saved-state/lifecycle ownership before choosing
  a test seam. Existing application vaults/keys must not be overwritten by fixtures.
- Required checks: meaningful Android UI/lifecycle execution, sensitive-state audit,
  native JVM/build/instrumentation/release checks for any source changes. Record
  actual physical execution separately from emulator results or test compilation.
- Resume: implement the narrowly scoped UI/platform fixture, run available checks
  while waiting for the phone, then execute the physical test scope when available.

### 2026-10-05 — P11 isolated full-graph tests implemented; compilation correction

**Status:** Implemented — verification pending.

- Added opt-in `VaultUiJourneyRunner`, test-only Application/Activity subclasses and
  four real-prompt full Compose graph cases. Fresh private generations, scoped settings
  and an owned-key-only cleanup capability prevent fixtures touching existing vaults.
  Production classes expose subclass composition hooks only; no runtime test flag,
  new permission, UI redesign or crypto/data-format change.
- Tests cover CRUD/search/generator/reveal/copy/manual lock, navigation disposal,
  real background/recreation/session revocation, actual Activity saved-bundle canary
  audit and the production one-minute inactivity monitor. OS process death remains
  a separate next checkpoint; recreation is not reported as process death.
- Phone now connected: vivo V2545, Android 16/API36, security patch 2026-08-01.
  User confirmed readiness for manual system prompts. Device identifier is omitted.
- JDK17 `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest --max-workers=2 --no-daemon`
  failed in 45s at new test compilation: missing generic Compose `assert` extension
  import. Main application compilation/debug APK succeeded; tests not executed.
  Added the missing import; no assertion or authentication requirement relaxed.
- Resume: compile/install corrected app/test APKs and execute a focused physical
  UI journey with manual authentication, then complete remaining cases/build checks.

### 2026-10-05 — P11 UI fixture compiled/installed; separate runner registration corrected

**Status:** Implemented — physical execution pending.

- JDK17 `./gradlew :app:assembleDebugAndroidTest --max-workers=2 --no-daemon`
  passed in 40s after the import correction. Debug and test APK installs on the
  user's API36 phone both succeeded without clearing application data.
- Direct manual first-case launch failed before executing tests: the test manifest's
  sole instrumentation tag had been replaced by AGP's default runner override.
  `pm list instrumentation` confirmed only AndroidJUnitRunner was registered.
- Added an explicit default runner tag before the separate fixture runner;
  `./gradlew :app:processDebugAndroidTestManifest --max-workers=2 --no-daemon`
  passed in 17s. Merged manifest now contains both default and isolated runner entries.
  This correction affects the test APK only; no release component/permission added.
- Resume: rebuild/install test APK, launch isolated first physical UI case and
  manually approve system authentication; record actual outcomes rather than build claims.

### 2026-10-05 — P11 first physical full-graph execution reached clipboard boundary

**Status:** Implemented — verification pending; physical case failed.

- Corrected test APK packaging/install passed in 24s; separate runner now launches.
- Exact physical selection (device identifier omitted):
  `adb -s <phone> shell am instrument -w -r -e class 'com.passkeycompass.ui.vault.VaultUiJourneyTest#vaultCrudSearchGeneratorRevealCopyAndManualLock' -e manualAuthentication true -e timeout_msec 600000 com.passkeycompass.debug.test/com.passkeycompass.ui.vault.VaultUiJourneyRunner`.
- Executed 1 case in 24.965s: failed at immediate `primaryClip!!` read after UI copy.
  Real manual restore/unlock and preceding actual account/save/generator/search/reveal
  steps were reached, but the complete case is not counted as passed.
- Replaced the unsafe test dereference with a bounded foreground-focus/readiness
  wait that still requires exact copied synthetic-password equality. Production
  clipboard policy/authentication/assertion target unchanged. If unavailable after
  the wait, investigate actual platform/session behavior rather than skip the check.
- Fixture cleanup closed Activity/session and removed only attempt-owned test
  generations/keys/settings. No phone screen-lock setting or existing vault reset.
- Resume: compile/install updated test APK and repeat focused physical case, then
  address demonstrated failures and run the rest of UI/lifecycle/saved-state scope.

### 2026-10-05 — P11 focused phone retry exposed save-readiness race in the fixture

**Status:** Implemented — verification pending.

- Test rebuild passed in 33s; physical focused execution ran 1 case in 34.092s,
  failed before clipboard at `.single()` because the repository query was still empty.
- The fixture waited for the account title after Save, but that same text existed
  in the still-visible editor while asynchronous persistence was running. It now
  first waits for the actual "Your vault" list transition (after save callback),
  then the row title before reading storage. Applied to initial save and edit save.
- This is a test synchronization correction; no production storage/authentication
  behavior or persistence assertion changed. Clipboard outcome remains pending.
- Resume: rebuild/install and run the full four-case physical scope, preserving
  each actual result and investigating any remaining platform or product failures.

### 2026-10-05 — P11 physical four-case execution: three passes, foreground timeout failed

**Status:** In progress — diagnose foreground timeout; three physical cases passed.

- JDK17 `./gradlew :app:assembleDebugAndroidTest --max-workers=2 --no-daemon`
  passed in 39s; test APK `adb -s <phone> install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`
  succeeded. Added test-window-only `FLAG_KEEP_SCREEN_ON` plus foreground-lifecycle
  and minimum-duration assertions to avoid confusing screen-off/background lock
  with the configured foreground timeout. Phone lock settings remain untouched.
- Exact selection: `adb -s <phone> shell am instrument -w -r -e class com.passkeycompass.ui.vault.VaultUiJourneyTest -e manualAuthentication true -e timeout_msec 600000 com.passkeycompass.debug.test/com.passkeycompass.ui.vault.VaultUiJourneyRunner`.
- Physical result: 4 cases in 183.394s, 3 passed / 1 failed. Passing cases:
  `vaultCrudSearchGeneratorRevealCopyAndManualLock`,
  `backgroundAndRecreationDiscardDraftAndExcludeCanariesFromSavedBundle`, and
  `navigationDisposesTheUnsavedEditor`. Save-readiness and clipboard checks now pass;
  genuine system approval, encrypted persistence, explicit reveal/copy/manual lock,
  session revocation, actual saved-Bundle canary exclusion and draft disposal exercised.
- `configuredForegroundInactivityLocksTheActualGraph` failed with
  `ComposeTimeoutException: Condition still not satisfied after 80000 ms` at its
  session-closure wait. User confirmed the phone was left untouched. Do not count
  inactivity as verified or assume user interaction; investigate production monitor
  and test scheduler. Recreation remains distinct from actual OS process death.
- Resume: inspect timer creation/scheduling and reproduce the demonstrated cause;
  fix it with meaningful regression coverage, rerun focused physical timeout, then
  required JVM/default Android/debug/minified APK/AAB/lint/artifact checks.

### 2026-10-05 — P11 focused timeout diagnostics implemented

**Status:** Implemented — verification pending.

- The real Activity factory enables monitoring and uses `SystemClock.elapsedRealtime`;
  Compose's source controls recomposition time without replacing `Dispatchers.Main`.
  Source inspection alone does not explain the physical timeout.
- Added selected-policy assertion and temporary failure-only reflection in the
  instrumentation fixture for foreground/enabled/job-active/elapsed-time/policy/screen
  scalars. No credential, key, account, bundle or provider values are collected.
  These diagnostics are to be removed after the cause is demonstrated.
- Resume: build/install test APK and retry only the foreground-inactivity case
  with manual system approval and the phone untouched after unlock.

### 2026-10-05 — P11 focused timer diagnostics show unexpected inactivity resets

**Status:** In progress — timeout not yet verified.

- Same focused command as earlier, selecting
  `VaultUiJourneyTest#configuredForegroundInactivityLocksTheActualGraph`; build
  succeeded in 42s and test APK installed. One physical case failed in 94.185s.
- Failure-only scalars: foreground=true, monitoring=true, timerActive=true,
  inactivityMillis=5989, timeout=ONE_MINUTE, screen=UNLOCKED after the 80s wait.
  The monitor is running; its recorded last interaction was unexpectedly refreshed
  near the end of the untouched-phone interval. This does not yet establish the
  origin of those resets or a production timer defect.
- Added temporary test-Activity callback count/caller-method-path capture to identify
  whether resets originate in `onUserInteraction`; collects no input values or codes.
- Resume: retry focused physical case, identify the reset source and remove temporary
  diagnostics after fixing the demonstrated cause, then finish required regressions.

### 2026-10-05 — P11 callbacks traced; native build baseline passed during diagnosis

**Status:** In progress — physical inactivity remains unverified.

- Focused test rebuild passed in 43s; one physical timeout case failed in 95.524s.
  Diagnostics now show five Activity interaction callbacks during the idle interval,
  with `android.app.Activity.dispatchTouchEvent` / DecorView / ViewRootImpl caller
  path and only 5405ms since the last reset after waiting 80s. The user confirmed
  no mirroring/auto-clicker/accessibility/keep-awake tool is generating taps.
- Independent required baseline command:
  `./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:bundleRelease :app:lintDebug --max-workers=2 --no-daemon`.
  **BUILD SUCCESSFUL in 6m 54s**, 191 tasks (27 executed/164 up-to-date); app JVM
  suite reran, others up-to-date, release APK/AAB rebuilt and lint executed.
  Current baseline has no production timer correction; artifact/report audit pending.
- Fixture experiment: settle Compose, pause synthetic composition clock during the
  real-time wait and poll with Android main-thread synchronization/SystemClock only;
  require zero additional interaction callbacks plus real timeout/session closure.
  Added temporary numeric touch-source/flags/input-device/event-age diagnostics to
  distinguish injection from device delivery. No coordinates or input values retained.
- Resume: execute this focused experiment, retain failed/pass evidence, remove
  temporary diagnostics once origin is demonstrated, then default suite/artifact
  checks and update the checkpoint with accurately qualified physical scope.

### 2026-10-05 — P11 real-clock comparison confirms input-contaminated phone interval

**Status:** Implemented — verification pending for controlled timeout scope;
physical idle verification Blocked by unexpected input.

- Test build passed in 39s; focused physical case failed in 94.401s even with
  Compose's synthetic clock paused. Nine new interaction callbacks occurred;
  production monitor remained active/foreground, with only 6207ms since last input.
- Touch metadata: touchscreen source 4098, input-device 6, flags=0, event age=5ms.
  A filtered `adb -s <phone> shell dumpsys input` read identified device 6 as
  built-in (`IsExternal: false`), sources KEYBOARD | TOUCHSCREEN. Its unexpected
  event origin is unresolved; no claim of deliberate user input or timer defect.
- Removed temporary reflection, caller paths and touch metadata from test sources.
  Retained only an input-count assertion: fail promptly when the idle interval
  receives an extra callback; never ignore input, skip the case or weaken the timeout.
  Real-time/foreground/session-closure/minimum-duration assertions remain.
- Packaged release verifier passed:
  `python3 tools/verify_release.py --build-tools "/Users/harshkumar/Library/Android/sdk/build-tools/36.0.0" --bundle app/build/outputs/bundle/release/app-release.aab`.
  131 runtime components; signature false for unsigned APK as expected. Report
  readback confirms app's 53 JVM cases and lint 0 errors/16 warnings.
- Resume: compile cleaned fixture, run default selected Android scope, then execute
  real-authentication UI timeout on a controlled synthetic API35 AVD. Preserve the
  three physical passes and input-contaminated phone failure separately.

### 2026-10-05 — P11 cleaned fixture compiled; older emulator baseline interrupted

**Status:** In progress — controlled emulator execution pending.

- Cleaned test APK build passed in 38s; app/test installation succeeded on the
  prior isolated `PasskeyCompass_API35` emulator. Direct default selection:
  `adb -s emulator-5556 shell am instrument -w -r -e notAnnotation com.passkeycompass.security.RequiresDisposableCredential -e timeout_msec 120000 com.passkeycompass.debug.test/androidx.test.runner.AndroidJUnitRunner`.
  Host invocation exceeded 600s without JUnit status/result; it is interrupted,
  not a passed default suite. Existing earlier 20-case evidence remains historical.
- Verified the separate synthetic `PasskeyCompass_AAD35` AVD/config under the
  approved temporary directory. Temporary guarded helper will stop only the named
  prior isolated emulator and reinitialize only AAD35, run the 20-case baseline,
  then configure an in-process random emulator PIN for the focused real timeout.
  Physical phone and user AVDs are outside all automated credential/data operations.
- Resume: execute `python3 <approved-temp>/p11-ui-timeout-run.py`, check JUnit text,
  then final cleaned-test lint/report checks and update scoped checkpoint.

### 2026-10-05 — P11 controlled real foreground timeout and default suite passed

**Status:** Completed — controlled API35 foreground-inactivity/default-suite scope;
physical idle case remains Blocked by unexpected touchscreen input.

- `python3 /var/folders/88/3ykq2r_d28b3zn5whd67_5nm0000gn/T/omnirush/p11-ui-timeout-run.py`
  passed. Only the named synthetic AAD35 AVD was reinitialized; emulator hardware
  guard and random in-process credential were verified before automatic input.
- Default direct selection: **OK (20 tests)** in 83.166s, all 20 start/result
  statuses were successful, no failures/errors/assumption skips. This resolves the
  interrupted older-emulator baseline for the new source checkpoint.
- Isolated direct `VaultUiJourneyTest#configuredForegroundInactivityLocksTheActualGraph`:
  **OK (1 test)** in 86.692s. Real credential restore/unlock, selected/persisted
  one-minute policy, at least one minute of actual monotonic time, continuously
  resumed lifecycle, zero extra interaction callbacks, session closure, locked
  graph/search exclusion and authenticated encrypted-vault reopen all passed.
- No production timeout or interaction policy was weakened or changed. Phone
  evidence stays three passing UI/lifecycle cases plus an input-contaminated idle
  failure, distinct from this controlled emulator result and actual OS process death.
- Resume: final cleaned-instrumentation lint/readback and checkpoint documentation;
  then actual process-death/SAF coverage and a clean physical idle interval when
  unexpected touchscreen delivery is resolved.

### 2026-10-05 — P11 vault UI/lifecycle checkpoint verified and documented

**Status:** Completed — stated vault UI/lifecycle/controlled-timeout and native
regression/build scope. Broader P11 remains In progress; physical idle input blocker retained.

- Final cleaned-test `./gradlew :app:lintDebug --max-workers=2 --no-daemon`
  passed in 48s; instrumentation lint reran, unchanged main/JVM lint up-to-date.
  Current result remains 0 errors/16 warnings. Test APK compilation/packaging,
  154 JVM baseline, debug/minified APK/AAB and packaged checks passed as recorded above.
- Current executed Android scope: three physical API36 vault journeys; one controlled
  API35 full-graph foreground-timeout case; reexecuted 20 default API35 cases. Earlier
  four manager/native credential cases on API35/constrained API37 remain separate
  section-24 evidence and were not reexecuted in this slice.
- Artifact report: unsigned APK 4,872,189 bytes / SHA-256
  `9f9a38b92604df2b9b1480398eb1651f48ecc57d10f56f2e2007cf220ff1bc88`;
  unsigned AAB 6,125,273 bytes / SHA-256
  `c9c8549f01ae065fadd9d519561a494d291c809cc3a3d6a83b63738b5e424c2c`.
  131 components and packaged manifest/backup/notices/16KB checks passed.
- Updated PROJECT_CONTEXT.md section 25, checkpoint/phase/source maps, both READMEs,
  security evidence and release preparation. Temporary reflection/caller/input-value
  diagnostics are removed; only the non-secret idle-input counter/assertions remain.
- Resume: actual OS process-death and real SAF picker/provider journeys. Retry
  physical inactivity only with a clean interval; unexpected built-in touchscreen
  input remains unexplained. Remaining hardware/biometric/recovery/accessibility/
  independent review/publisher inputs and user-directed P14 blocker remain.

### 2026-10-05 — P11 checkpoint readback; phone disconnected before optional test update

**Status:** Completed — checkpoint documentation/verification scope;
physical inactivity remains Blocked.

- Read back section 25/progress against actual results and artifact report. JVM XML
  headers confirm domain 9/core 18/data 74/app 53, zero failures/errors/skips; app reran,
  unchanged suites remain up-to-date. Both test runners are correctly registered.
- Source search confirms temporary private-field reflection/caller/input metadata
  diagnostics are absent. Final changes after successful native/lint/device checks
  are Markdown only; no unchanged application checks repeated.
- Optional `adb -s <phone> install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`
  failed: device not found. The phone disconnected during emulator verification.
  The final cleaned test APK is compiled/packaged and installed on the controlled
  emulator, but that last phone update is not claimed successful.
- Resume physical work: reconnect/authorize USB, install the cleaned test APK and
  obtain a genuinely clean one-minute idle interval; do not suppress valid touches.
  Independent continuation: actual OS process-death and real SAF picker/provider
  journeys. Latest verified scope remains section 25; broader P11 is incomplete.

### 2026-10-05 — P11 additional physical-device execution started

**Status:** In progress — new physical-device scope.

- User connected another device and requested immediate execution. `adb devices -l`
  identifies a Samsung SM-P615 physical device plus the controlled emulator. Selected
  the physical device explicitly; its identifier is omitted from project logs.
- Target: Android 13/API33, security patch 2025-04-01; meets the existing minSdk30.
  Current debug/test APK metadata confirms the expected packages and minSdk30.
- Resume from section 25 with the cleaned, already compiled/verified fixture; no
  application or authentication-policy change. Scope: the four isolated real-prompt
  vault UI/saved-state/lifecycle/inactivity cases, manual approval only. Automatic
  credential input remains emulator-only; existing vaults/keys/lock settings preserved.
- Resume: install both APKs with `install -r`, execute VaultUiJourneyRunner with
  `manualAuthentication=true`, inspect actual JUnit results and record any failure
  before extending the physical checkpoint. No new execution pass is claimed yet.

### 2026-10-05 — P11 Samsung execution: physical timeout passed; search journey failed

**Status:** In progress — three physical cases passed, search case under investigation.

- Both `adb -s <samsung-device> install -r` commands succeeded for the current
  debug APK and cleaned test APK, without clearing application data.
- Exact selection: `adb -s <samsung-device> shell am instrument -w -r -e class com.passkeycompass.ui.vault.VaultUiJourneyTest -e manualAuthentication true -e timeout_msec 600000 com.passkeycompass.debug.test/com.passkeycompass.ui.vault.VaultUiJourneyRunner`.
- Physical result: 4 cases in 171.551s, 3 passed / 1 failed. Real one-minute
  foreground inactivity passed on Samsung API33, including zero extra input,
  continuously resumed lifecycle/session closure and authenticated reopen. Background/
  recreation/saved-Bundle canary checks and navigation draft disposal also passed.
- CRUD/search case failed at `waitForText("No matching accounts")` after search
  replacement: `ComposeTimeoutException` after 15000ms, line116. Restore/unlock,
  save and stored generator/notes assertions passed before this boundary; the whole
  CRUD case is not counted as passed. The earlier vivo input blocker remains its
  separate device-specific history; Samsung physical idle now has positive evidence.
- Inspecting query publication and virtualized LazyColumn/IME visibility before
  changing production behavior. Resume: diagnose/correct demonstrated cause and
  execute a focused Samsung CRUD/search retry; retain all assertions.

### 2026-10-05 — P11 Samsung search fixture readiness refined

**Status:** Implemented — verification pending.

- Vault search/results live in one virtualized LazyColumn. Search input focuses the
  IME, which can obscure/uncompose the result item in the tablet viewport; current
  failure does not yet prove a repository/search defect.
- Updated only the search test helper to assert the exact query reached EditableText
  and hide only the IME through WindowInsetsController before observing results.
  Does not press Back/navigate, change query/storage, extend the timeout or weaken
  the required no-match/result assertions. This retry will distinguish input/viewport
  readiness from an unresolved actual search publication failure.
- Resume: rebuild/install test APK and retry only the physical CRUD/search case
  with manual approval. If still failing, investigate the demonstrated query/state
  failure rather than count it as a pass.

### 2026-10-05 — P11 search helper compilation corrected

**Status:** Implemented — verification pending.

- `./gradlew :app:assembleDebugAndroidTest :app:lintDebug --max-workers=2 --no-daemon`
  failed in 50s: installed Compose API returns Unit from `performTextReplacement`,
  so chaining the new `.assert` produced a receiver-type compilation error.
- Kept the SemanticsNodeInteraction in a local variable, then performed replacement
  and assertion separately. No test assertion changed. Installation/device retry
  did not execute because compilation failed; prior three Samsung passes remain.
- Resume: rerun the same compile/lint/install/focused physical command.

### 2026-10-05 — P11 exact search query passed; empty-result visibility still pending

**Status:** Implemented — verification pending.

- Repeated build/lint passed in 51s and test APK installed. Focused physical CRUD
  case failed in 30.421s at the same 15s empty-result text wait. The new exact
  EditableText assertion passed, so the synthetic query reached the actual field;
  requesting IME dismissal alone did not make the result text observable.
- Added distinct checks for actual repository zero matches and the visible list
  header's "0 matching accounts", then explicitly scroll the virtualized container
  to its no-match item before checking its text. This diagnoses state publication
  versus lazy-item visibility while retaining exact search assertions and timeout.
- Positive username search likewise checks the exact stored account ID, visible
  "1 matching account" header and explicit virtualized-row scrolling.
- Resume: compile/install and rerun focused Samsung case. A failure before header
  zero would require actual search-state investigation; no full CRUD pass claimed yet.

### 2026-10-05 — P11 focused Samsung CRUD/search passed; four physical cases verified

**Status:** Completed — four-case Samsung physical vault UI/lifecycle/inactivity scope;
checkpoint documentation pending, broader P11 remains incomplete.

- `./gradlew :app:assembleDebugAndroidTest :app:lintDebug --max-workers=2 --no-daemon`
  passed in 52s; updated test APK installed successfully. No production source changed.
- Exact focused selection: `adb -s <samsung-device> shell am instrument -w -r -e class 'com.passkeycompass.ui.vault.VaultUiJourneyTest#vaultCrudSearchGeneratorRevealCopyAndManualLock' -e manualAuthentication true -e timeout_msec 600000 com.passkeycompass.debug.test/com.passkeycompass.ui.vault.VaultUiJourneyRunner`.
- Result: **OK (1 test)** in 65.66s. Exact query, actual stored zero/single-account
  results, visible matching-count header and scrolling the virtualized no-match/
  matching-row items all pass. Complete generator/save/search/reveal/exact clipboard/
  edit/delete cancellation/manual lock/reopen/confirmed deletion journey passed.
- The original search timeout was a lazy-item visibility assumption in the fixture;
  query publication/storage assertions pass. Updated only test IME/scroll readiness
  and strengthened result checks, without changing app search or relaxing assertions.
- Together with the three earlier Samsung passes, all four physical cases are
  verified across recorded runs (not a single all-green four-case invocation).
  Real one-minute physical idle now has positive API33 evidence; the earlier vivo
  touchscreen-input issue remains separate unresolved device-specific history.
- Required changed-scope checks passed: test compilation/packaging, instrumentation
  lint and focused physical execution. Previous unchanged production/JVM/release
  evidence remains section 25; no redundant JVM/release rerun claimed.
- Resume: document section 26 and align checkpoint/evidence/READMEs, then actual
  process-death/recovery-sensitive-state/SAF picker/provider coverage in P11.

### 2026-10-05 — P11 Samsung checkpoint documentation verified

**Status:** Completed — four-case physical Samsung and documentation scope;
broader P11 remains In progress.

- Updated/read back PROJECT_CONTEXT.md section 26, source/security/progress summaries,
  this log, both READMEs and security/release evidence against actual execution.
  Samsung's initial three passes plus corrected focused CRUD pass are explicit;
  the original failing full run and interim failures remain in history.
- Lint report readback: 0 errors/16 warnings. Final test-source readback confirms
  exact repository/query/header/row assertions and explicit virtualized scrolling;
  no production code or authorization policy changed. Current app/test APKs are
  installed on Samsung; no further unchanged application checks were necessary.
- Kept unchanged section-25 JVM/default/release artifact evidence separate from new
  physical executions. The vivo input issue remains its unresolved device-specific
  history; physical one-minute inactivity is now positively verified on Samsung.
- Resume: actual OS process-death/recovery-key/restore-sensitive-state and real SAF
  picker/provider handoff. Broader biometrics/OEM/recovery/durability/accessibility/
  independent review/publisher work and approved-wording P14 requirement remain.

### 2026-10-05 — P11 actual process-death/SAF and launcher refinement started

**Status:** In progress.

- User requested the next P11 process-death/file-picker/recovery scope and a logo
  that occupies the launcher icon properly. Resumed section26; Samsung API33 and
  controlled API35 emulator are connected. Physical identifier omitted from logs.
- Current launcher uses the portrait `drawable-nodpi/passkey_compass_logo.png` with
  large baked-in pale margins. Plan: full-bleed green adaptive layers, larger crisp
  lock/compass mark within the mask-safe area, and Android13 monochrome support.
- Process-death controller must survive target death. Use a separate test-only
  verification package/UID with actual MainActivity/session/crypto/storage behavior,
  test-only observation and DocumentsProvider; release/default debug composition
  retains its security model. Manual authentication only on physical hardware.
- Required verification: actual old-PID disappearance/new-process locked restart,
  sensitive saved-state canaries and recovery input cleanup; real create/open-document
  picker handoff and encrypted recovery verification/restore; debug/test/verification/
  minified release/AAB/lint/artifact checks after changes. Keep killed probes distinct
  from passing JUnit cases and record actual device versus compilation scope.
- Resume: implement adaptive resources and isolated verification harness, build and
  execute meaningful flows; immediately record implementation/checks/blockers.

### 2026-10-05 — Launcher adaptive artwork implemented

**Status:** Implemented — verification pending.

- Added full-bleed green gradient/diagonal background and scalable white lock/compass
  foreground, with essential mark inside Android's centered66dp safe circle. Added
  API26 adaptive and API33 monochrome icon resources; manifest icon/roundIcon both
  reference the adaptive mipmap. Original branding bitmap remains available.
- Removes the launcher-visible portrait bitmap margins; Android supplies its device
  mask while the background occupies the full icon. No security/storage change.
- Resume: compile/install debug artwork and inspect packaged icon resources; complete
  actual Android drawable rendering alongside isolated verification harness checks.

### 2026-10-05 — Adaptive icon compiled/installed; process/SAF harness implemented

**Status:** Implemented — verification pending for new process/SAF scope.

- `./gradlew :app:assembleDebug --max-workers=2 --no-daemon` passed in46s; updated
  debug APK installed successfully on Samsung with `install -r`. Packaged `aapt2
  dump xmltree ... --file res/mipmap-anydpi-v33/ic_launcher.xml` confirms actual
  adaptive background/foreground/monochrome resource references. Device drawable
  rendering and final minified artifact checks remain pending.
- Added separate `deviceVerification` build type / `.verification` application ID,
  explicit `android:testOnly=true`, variant-only actual MainActivity subclass,
  DUMP-protected scalar/bitmap probe and MANAGE_DOCUMENTS-protected test DocumentsProvider.
  Production/debug APKs do not receive those observation/provider components.
- Added variant-only recovery journeys for real create/open picker cancellation,
  encrypted write/readback/key confirmation/import/errors/acknowledged restore and
  real-prompt reopen; sensitive recovery input/raw test-key/editor saved-Bundle audits.
- Added asserted editor/restore-input preparation probes and external host controller
  `tools/verify_device_journeys.py`: targeted foreground SIGKILL and background OS kill,
  old-PID disappearance, new locked process, actual same-task/saved-Bundle restoration
  for background case and fresh-authentication/retained-vault/no-draft verification.
  Intentionally killed preparation probes are not counted as passing JUnit cases.
- Test package/UID and owned fixture marker isolate persistent data/keys; only
  synthetic records/ciphertext and scalar audit reports are used. Host redacts synthetic
  key strings; physical credentials remain exclusively manual Android prompt input.
- Resume: compile verification app/test APKs with `-PcompassTestBuildType=deviceVerification`,
  fix actual errors, render the installed adaptive icon, then run physical journeys
  and final default/JVM/release/lint/artifact checks, preserving exact scopes/results.

### 2026-10-05 — Verification APKs compiled; actual Android icon rendering checked

**Status:** Implemented — device journeys pending.

- `./gradlew :app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest -PcompassTestBuildType=deviceVerification --max-workers=2 --no-daemon`
  passed in2m24s. Both variant sources/test sources compile and package; host CLI
  `python3 tools/verify_device_journeys.py --help` passed. No journey execution yet.
- Merged manifests confirm separate package/testOnly=true, actual base Application,
  verification Activity, DUMP probe and MANAGE_DOCUMENTS URI-grant provider. Test
  instrumentation correctly targets `.verification`; default/release checks remain.
- Verification APK installed successfully on Samsung. Shell-protected `render_icon`
  returned rendered=true; retrieved/read the512px offscreen PackageManager drawable.
  Actual device mask has full green coverage, large clean white lock/compass and no
  portrait-image padding. This is resource rendering, not a sensitive-screen capture.
- Refined test helper to drive Compose launcher effects before waiting on an external
  DocumentsUI window; bounded real picker/root checks retain target/authority ownership.
- Resume: rebuild changed verification test APK, run physical SAF cancellation/full
  export/verify/restore via the guarded host controller, then actual process-death probes.

### 2026-10-05 — Physical SAF tests reached real picker; system-control readiness corrected

**Status:** Implemented — verification pending; initial device execution failed.

- Changed verification test APK build passed in48s; guarded host installed both
  APKs and executed `python3 tools/verify_device_journeys.py --serial <samsung-device> --manual-authentication --only saf`.
- Actual Samsung result:2 cases in47.48s,2 failed. Export reached the real picker
  root but cached UiObject2 became stale during `chooseRoot`; cancellation stopped
  at UiDevice's false Back-injection return before checking the actual result.
  Neither complete SAF case is counted as passed. Real restore/unlock preparation
  succeeded; failures are at external system-control interaction boundaries.
- Added bounded reacquisition on StaleObjectException for named owned-root/file/save
  controls. Cancellation now observes the actual picker return and has a shell Back
  fallback only while DocumentsUI owns the window; session closure/no destination/
  no created kit assertions remain. No credential automation or app-policy change.
- Resume: rebuild fixture and rerun physical SAF cases; then actual process probes.

### 2026-10-05 — Real SAF cancellation passed; export unlock landing assumption corrected

**Status:** Implemented — roundtrip verification pending; cancellation case passed.

- Test rebuild passed in44s; same guarded physical SAF command executed2 cases in
  179.62s: cancellation passed, roundtrip failed waiting120s for "Your vault" after
  returning from the real create-document picker and fresh authentication.
- Successful cancellation proves actual external picker/null-result handoff, immediate
  session revocation, no export destination/new kit and fresh reopening on Samsung.
- Source inspection identifies fixture landing error: a pending export deliberately
  opens Recovery after fresh unlock, then encrypts/writes/reads back before key display;
  it does not land on the vault list. Updated helper to assert actual UNLOCKED state
  and use the Recovery key-display readiness for that path. Core handoff unchanged.
- Earlier stale-control/Back-status failures remain in history; roundtrip not counted
  passed. Resume: rebuild and execute physical SAF scope, then process-death probes.

### 2026-10-05 — Manual saved-Bundle audit preserves live Activity lifecycle

**Status:** Implemented — verification pending.

- Manual invocation of real ComponentActivity/FragmentActivity save callbacks can
  mark lifecycle CREATED and FragmentManager state-saved. The verification subclass
  now restores the prior lifecycle/state-not-saved/resumed fragment state after its
  manual audit, so the test seam cannot poison a subsequent real prompt or foreground
  process probe. Actual OS onSave/onStop callbacks retain normal behavior.
- This change exists only in the testOnly variant. Snapshot bytes/patterns remain
  transient; persistent observation contains only counts/booleans/scalar stage data.
- Resume: rebuild both verification app/test APKs and rerun physical SAF flows, then
  actual foreground/background process-death verification.

### 2026-10-05 — Physical real SAF roundtrip/cancellation passed

**Status:** Completed — Samsung real-picker/synthetic-provider recovery scope;
actual process-death checks pending.

- Both verification APK builds passed in46s; host physical SAF selection returned
  **OK (2 tests)** in92.902s, no failures/skips. Root refetching and correct Recovery
  landing resolve earlier fixture failures; manual audit preserves live lifecycle.
- Actual Android create/open picker/URI handoff, session closure/fresh unlock,
  encrypted descriptor write/readback, one-time key display/confirmation/current
  readiness, invalid-key rejection, authenticated preview, explicit replacement/fresh
  system authorization, changed generation/locked restore/fresh reopen and restored
  readiness reset passed. Recovery key-entry/display saved-Bundle audits passed.
- Cancellation passed in the same run: null destination/no created kit, revoked
  session and fresh reopening. Provider is a real test-only DocumentsProvider with
  private synthetic ciphertext; no cloud/provider/OEM matrix claim.
- Controller now uses owned-UID/PID SIGKILL for both foreground and OS-saved background
  cases because active instrumentation is not a cached process eligible for am-kill.
  Scope is abrupt real process death and same-task restoration, not natural LMK pressure.
  No process-death pass is claimed until old-PID disappearance/cold state checks execute.
- Resume: run guarded `--only process` on Samsung, approve real system prompts and
  verify cold process/session/task/saved-Bundle/retained-vault outcomes; then final checks.

### 2026-10-05 — P11 actual process-death execution resumed

**Status:** In progress — physical foreground/background process-death scope.

- Read current context/progress and inspected the owned-package controller and
  verification journeys. Latest actual SAF run passed both cases in92.902s; section26
  remains the documented overall checkpoint until new-scope checks complete.
- Running `python3 tools/verify_device_journeys.py --serial <samsung-device> --manual-authentication --only process`
  from `passkey-compass-android/`. Only the separate testOnly verification UID/PID
  is killed; physical system authentication remains manual. Both abrupt death cases
  require old-PID disappearance/new locked process; background additionally requires
  the actual same OS-saved task/Bundle. Killed preparations are not passing JUnit cases.
- Resume: record actual controller/JUnit results immediately; correct demonstrated
  failures if any, then native/default/lint/unsigned APK/AAB/artifact checks.

### 2026-10-05 — Samsung signal boundary failed; testOnly self-death seam added

**Status:** Implemented — verification pending; first process-death execution failed.

- The physical `--only process` command reached asserted `editor-ready`, actual
  RESUMED/UNLOCKED/live session and no saved-state leak, then failed before death:
  Samsung `run-as ... kill -9 <owned-pid>` returned `unknown pid`. Independent
  `pidof`/probe confirmed the same target remained alive. No process-death pass.
- Non-mutating diagnosis: toybox kill -0 returned unknown pid; shell built-in kill -0
  returned Permission denied under runas_app SELinux despite matching verification
  UID. Therefore run-as kill -0 is not reliable evidence of death on this device.
- Added DUMP-protected variant-only `terminate` command: validates supplied PID equals
  its own, replies, then Process.killProcess(self) sends abrupt SIGKILL. It does not
  finish Activity, pre-lock auth, or mutate vault data. Existing exact testOnly package
  guard remains. Production/debug contain no probe component or termination command.
- Host confirms observed PID belongs to `pidof` target package, requires scheduling
  acknowledgement, and now independently polls package PID disappearance rather
  than treating a signal-permission error as death. All cold/same-task/Bundle/auth
  assertions remain. Abrupt death scope is not a natural low-memory-killer claim.
- Resume: rebuild both verification APKs, retry physical process flows/manual prompts,
  and record actual outcomes before broadening checkpoint.

### 2026-10-05 — Actual foreground death observed; relaunch CLI corrected

**Status:** Implemented — full process-death scope verification pending.

- Both verification APK tasks passed in42s. Physical process retry reached live
  editor-ready, scheduled abrupt self-SIGKILL and independently observed old-PID
  disappearance; instrumentation correctly reported Process crashed for the
  intentionally killed preparation (not counted as a passing JUnit case).
- Controller then failed before cold checks: API33 am-start rejects the unsupported
  `--activity-new-task` option. Changed host relaunch to portable numeric Intent flags
  `-f 0x10020000` (NEW_TASK | REORDER_TO_FRONT), preserving task-reuse intent without
  CLEAR_TASK/force-stop. No app change or cold-restart pass claimed at this stage.
- Resume: rerun the same guarded physical `--only process` selection and retain all
  new-PID/locked/same-task/OS-Bundle/fresh-authentication assertions.

### 2026-10-05 — Foreground cold authentication passed; background resume refined

**Status:** Implemented — complete background process journey pending.

- Guarded physical process retry: foreground live-session SIGKILL/old-PID loss/new
  locked process/secure window/no auth navigation/no saved-state leak passed;
  `verifyColdRestartNeedsAuthenticationAndDiscardsDraft` then **OK (1 test)** in9.505s
  with fresh physical authentication, two retained records and all editor fields blank.
- Background preparation reached entered recovery key, then actual Home/onStop/new
  OS capture/input-preview cleanup and abrupt death. First asynchronous am-start
  did not expose a resumed Activity within20s; controller failed at cold readiness.
  No complete background pass. A later independent `am start -W -f 0x10020000 ...`
  brought the existing task forward; probe showed a new locked/secure Activity with
  restored/audited Bundle. That diagnosis is not substituted for the failed assertion.
- Background resume now explicitly `am task focus <observed-task-id>` to restore the
  saved task without adding/reordering Activity; foreground am-start waits with -W.
  Actual same-task/restored-Bundle/locked/fresh-auth/no-draft requirements unchanged.
- Resume: rerun guarded `--only process`; final native/default/artifact checks follow
  only after the full process selection passes.

### 2026-10-05 — Instrumentation force-stop identified; no-restart attachment selected

**Status:** Implemented — background retry pending.

- Task-focus retry again passed foreground cold JUnit (**OK (1 test)** in10.462s)
  and background stop/input clearing/death, but no resumed Activity. Background
  complete journey still failed. Filtered package-only ActivityManager logs show
  `Force stopping ... finished inst` immediately after instrumented process death;
  this destroys the saved task, so task focus alone cannot fix it.
- Android13 AOSP ActivityManagerService inspected: INSTR_FLAG_NO_RESTART attaches
  to an existing process and skips the finishInstrumentationLocked force-stop.
  Background controller now starts the isolated app, then attaches with
  `am instrument --no-restart`; this preserves normal saved-task semantics after
  abrupt death. Same task/incoming actual Bundle assertions are retained.
- No production auth/storage/lifecycle or Activity saved-state behavior changed.
  Earlier normal instrumentation deaths are not claimed as same-task restoration.
- Resume: execute full guarded physical process selection; record actual no-restart
  support and background restoration result, then final regression/artifact checks.

### 2026-10-05 — No-restart supported; verification-only coroutine handler packaged

**Status:** Implemented — verification pending.

- Physical retry again passed foreground cold JUnit (**OK (1 test)** in6.41s).
  Samsung accepts --no-restart, but background Compose test failed before fixture
  setup in0.097s: `Exception handler was not found via a ServiceLoader` in
  kotlinx.coroutines.test.TestScopeImpl.enter. No background ready/death/pass.
- No-restart attaches after actual app coroutines initialized their platform
  ServiceLoader from app-only classes. Added kotlinx-coroutines-test exclusively to
  `deviceVerificationImplementation`, so its test handler exists at first launch
  and the existing Compose harness can attach; debug/release dependencies unchanged.
- Resume: rebuild verification app/test APKs and execute `--only all` physically to
  check both SAF cases after variant dependency change and both death/cold journeys.
  Then required normal regression/lint/release exclusion and artifact checks.

### 2026-10-05 — Interrupted P11 checkpoint inspected and resumed

**Status:** In progress — verification of existing implementation.

- Read PROJECT_CONTEXT.md, WORK_PROGRESS.md, security evidence, native README and
  actual authentication/session/storage/backup/recovery/navigation/verification code.
  The last execution entry, rather than the older section26 summary, is the resume
  point: verification-only coroutine-test handler addition after no-restart attachment.
- Samsung SM-P615 and API35 emulator are attached. User confirmed readiness for
  manual Android authentication on Samsung. No phone credential is supplied to the host.
- Delivered the current-state/security/build report before application changes.
  Existing native architecture, cryptographic formats and production behavior remain
  the continuation baseline; no new critical production defect confirmed in inspection.
- Last verified new scope remains two Samsung SAF cases plus foreground death/cold
  reopen across recorded attempts. Background same-task death is still unverified.
- Resume: rebuild `:app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest`
  with `-PcompassTestBuildType=deviceVerification`, run guarded physical `--only all`,
  record actual results immediately and address demonstrated blockers before final checks.

### 2026-10-05 — Resumed verification APK build passed; Samsung execution starting

**Status:** Implemented — verification pending for the physical journey scope.

- From `passkey-compass-android/`:
  `env JAVA_HOME="/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home" PATH="/opt/homebrew/opt/openjdk@17/bin:$PATH" ./gradlew :app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest -PcompassTestBuildType=deviceVerification --max-workers=2 --no-daemon`
- Result: **BUILD SUCCESSFUL in 8s**, 90 actionable tasks (1 executed/89 up-to-date).
  Inventory regenerated with 131 components/zero missing license metadata. App/test
  compilation and packaging were already up-to-date, indicating the stopped session
  had produced those outputs; this incremental check does not establish device passes.
- Resume: `python3 tools/verify_device_journeys.py --serial <samsung-device> --manual-authentication --only all`;
  require actual SAF and both abrupt-death/cold-reopen results before completion.

### 2026-10-05 — Resumed Samsung SAF and both actual process-death journeys passed

**Status:** Completed — stated Samsung testOnly physical journey scope;
normal regression/release/lint/artifact checks pending.

- Executed from `passkey-compass-android/`:
  `python3 tools/verify_device_journeys.py --serial <samsung-device> --manual-authentication --only all`.
  Both APK installs succeeded; controller exited successfully with final selected-scope PASS.
- Actual create/open SAF export/readback/key confirmation/import/error/explicit restore
  and cancellation: **OK (2 tests), 50.806s**, both success statuses, no failures/skips.
  This uses Android's real picker and the isolated synthetic DocumentsProvider.
- Foreground preparation reached asserted editor-ready with a live authorized session,
  then abrupt self-SIGKILL/old-PID disappearance/new locked process/secure window/no
  restored authorization/no saved-state leak passed. Fresh manual authentication,
  two retained accounts and blank editor fields: **OK (1 test), 9.096s**.
- Background no-restart attachment reached asserted restore-ready; actual Home/onStop
  cleared recovery input/preview and captured the OS Bundle before abrupt death.
  Old-PID disappearance/new locked process, **same OS-saved task**, incoming/restored
  Bundle audit, secure window and sensitive-state exclusion all passed. Fresh manual
  authentication/retained accounts/blank editor: **OK (1 test), 7.152s**.
- The existing verification-only coroutine handler fix resolves the interrupted
  no-restart ServiceLoader blocker on Samsung API33. No new application fix needed.
  Two intentionally killed preparations report Process crashed as expected and are
  not counted as successful JUnit cases; cold-reopen JUnit execution is separate.
- Scope is actual abrupt process death, not natural LMK pressure, power loss, stock
  production-package instrumentation or broad cloud/provider/OEM recovery evidence.
  Physical credentials remained manual; no crypto/key-policy/data-format migration.
- Resume: required normal JVM/default API35 Android/debug/test/minified unsigned APK/AAB,
  lint, packaged-artifact and verification-only component/dependency exclusion checks.

### 2026-10-05 — Resumed normal native/default-device/release checks passed

**Status:** Native/default-device build invocation passed; report/artifact audit pending.

- Exact command from `passkey-compass-android/`:
  `env JAVA_HOME="/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home" PATH="/opt/homebrew/opt/openjdk@17/bin:$PATH" ANDROID_SERIAL=emulator-5556 ./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:assembleDebug :app:assembleRelease :app:bundleRelease :app:lintDebug :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.timeout_msec=120000 --max-workers=2 --no-daemon`.
- **BUILD SUCCESSFUL in 3m 19s**, 222 tasks (49 executed/173 up-to-date).
  App JVM tests reran; domain/core/data suites unchanged/up-to-date. Normal test
  sources recompiled; debug/test APK outputs up-to-date; minified/resource-shrunk
  unsigned release APK/AAB rebuilt with adaptive resources. Debug lint executed.
- Connected execution selected only `PasskeyCompass_AAD35` API35 through ANDROID_SERIAL;
  Samsung interactive journeys are the separate preceding evidence. No new compiler
  or test-task failure; report counts/lint and artifact contract still need readback.
- Runtime inventory regenerated: 131 components, zero missing license metadata.
  Host Gradle dependency uses a deprecated Unsafe API; no application failure reported.
- Resume: audit JVM/connected XML and lint, run packaged release verifier and confirm
  verification-only components/coroutine-test dependency exclusion, then section27 docs.

### 2026-10-05 — Final reports/artifacts audited; verification-only isolation confirmed

**Status:** Completed — Samsung SAF/process-death and normal regression/artifact scope;
checkpoint documentation in progress.

- Current JVM XML headers: **154 cases**, domain9/core18/data74/app53, zero failures/
  errors/skips. App53 executed in the final command; other unchanged suites were
  up-to-date, not freshly rerun. Connected API35 XML: **20 executed cases**, zero
  failures/errors/skips. Interactive prior native/vault cases remain separate history.
- Lint XML: **0 errors/16 warnings**. Current warnings include unnecessary v26 resource
  qualification and monochrome warning on the fallback adaptive resource despite
  the existing API33 monochrome variant. No warnings suppressed or dependency upgrades.
- `python3 tools/verify_release.py --build-tools "/Users/harshkumar/Library/Android/sdk/build-tools/36.0.0" --bundle app/build/outputs/bundle/release/app-release.aab`
  **PASS**: policies, notices, 131 licensed runtime components, APK/native16KB and
  AAB structure/assets/ELF. APK signature false, expected for unsigned engineering output.
- `./gradlew :app:dependencyInsight --configuration releaseRuntimeClasspath --dependency kotlinx-coroutines-test --max-workers=2 --no-daemon`
  passed in6s with no matching dependency; same command using debugRuntimeClasspath
  passed in5s with none. Both used the recorded Homebrew JDK17 environment.
- Packaged debug manifest decoded with
  `aapt2 dump xmltree --file AndroidManifest.xml app/build/outputs/apk/debug/app-debug.apk`;
  normal debug has no VerificationActivity/probe/DocumentsProvider/testOnly flag.
  Actual release verifier and merged release manifest confirm their exclusion too.
- Release APK **4,875,837 bytes**, SHA-256
  `3653347b924bf745c3494f5d3c385f0c40fb5b4ec1a529e20cc15cbcbe4b8426`;
  unsigned AAB **6,128,907 bytes**, SHA-256
  `c7f2d1c562d849f05edca949a059ad0c30e34c7a4e30cbbd6029269ad1299c0c`.
  Report: `app/build/reports/release-verification.json`.
- Resume: update PROJECT_CONTEXT.md section27/source/progress maps, both READMEs and
  security/release evidence; then physical biometric/invalidation/cross-device recovery.
  P11 broader matrix, manual accessibility, independent/publisher work and P14 remain.

### 2026-10-05 — Section 27 checkpoint documented; normal Samsung app reopened

**Status:** Completed — interrupted Samsung SAF/process-death scope, required normal
regression/artifact checks and checkpoint documentation. Broader P11 remains open.

- Updated/read back PROJECT_CONTEXT.md section 27/top/source/security/phase maps,
  this current checkpoint, both READMEs, SECURITY_EVIDENCE.md and RELEASE_PREPARATION.md
  against actual controller/JUnit/XML/lint/artifact/dependency/manifest results.
  Prior failures and earlier scopes remain in execution history.
- New physical evidence: two SAF JUnit cases (50.806s), foreground/background actual
  abrupt-death controller passes and separate fresh-authenticated cold-reopen runs
  (9.096s/7.152s). Background restores the same OS-saved task/Bundle. Preparation
  crashes, repeated cold method and synthetic-provider limitations remain explicit.
- Normal baseline: app 53 JVM cases reran, domain 9/core 18/data 74 up-to-date,
  total 154 zero failures/errors/skips; 20 reexecuted default API35 cases zero failures/
  errors/skips; build 3m19s, lint 0 errors/16 warnings, unsigned APK/AAB/verifier pass.
- `adb -s <samsung-device> install -r app/build/outputs/apk/debug/app-debug.apk && adb -s <samsung-device> shell am start -W -n com.passkeycompass.debug/com.passkeycompass.MainActivity`
  succeeded: install Success; launch Status ok / COLD / TotalTime 5518ms. The normal
  app is open for continued user testing; no application data reset performed.
- No application/test source edits were needed in this session: the previous
  implementation's coroutine-test handler fix was verified rather than reimplemented.
  Final source edits are documentation only; no extra unchanged checks required.
- Exact next scope: hardware strong biometrics/enrollment/credential invalidation,
  second-device synthetic backup/key recovery, wider local/USB/cloud providers and
  other ceremony/preview/authorization/commit interruption states. Natural LMK,
  power-loss/Android transfer, manual TalkBack/IME/layout, independent assessment,
  publisher/signing/Play and approved P14 wording remain separately unfinished.

### 2026-10-05 — Next P11 phase started: cross-device recovery and hardware authentication

**Status:** In progress.

- User requested implementation of the next phase. Resumed section 27 and existing
  testOnly verification/provider/controller and native credential fixtures.
- Samsung API33 and controlled API35 emulator are attached; no second physical
  biometric phone is attached at phase start. Inspect actual strong-biometric
  capability before selecting executable hardware scope.
- Scope: a real source recovery ceremony, host transfer of encrypted backup only,
  separately recorded user-held key entry on another device, new device-bound
  generation/authenticated content comparison, missing-key fail-closed behavior and
  actual hardware capability/biometric checks where supported. Fixtures remain in
  `.verification`; no production vault/key-policy/file-format redesign.
- Cross-device controller must never collect/store the recovery key or phone credential.
  Enrollment/secure-lock changes require manual device work; do not automate changes
  to a user's physical lock/enrollment. Distinguish missing-key deletion from actual
  platform invalidation, unsupported hardware from passing biometric evidence.
- Resume: inspect test seams/capabilities, implement owned cross-device fixtures and
  controller, build, execute available target scope and record exact blockers/results.

### 2026-10-05 — Cross-device/hardware verification fixtures implemented; verification pending

**Status:** Implemented — verification pending.

- Added testOnly cross-device source/receiver journeys in
  `app/src/androidTestDeviceVerification/java/com/passkeycompass/verification/VerificationRecoveryJourneyTest.kt`.
  The source creates three synthetic accounts, performs the real recovery-key ceremony,
  records only bounded public receipt metadata, removes source generations/keys during
  fixture cleanup and leaves encrypted backup bytes for transfer. The receiver requires
  source-key removal, rejects an unrelated recovery key before preview, verifies the
  full backup, performs explicit fresh-device restore/authentication and compares all
  restored snapshot fields/counts. Recovery key and phone credentials remain manual.
- Added `tools/verify_cross_device_recovery.py`: two-device controller installs only
  the verification APKs, streams manual action prompts, transfers only encrypted
  `.pcbak` bytes plus bounded public receipt metadata in memory, validates file ID/
  digests/size/source-key removal and removes the source fixture artifacts afterward.
  It never accepts a recovery key or device credential argument.
- Added six Python transfer-boundary tests covering exact public metadata, duplicate or
  forbidden recovery fields, ciphertext modification/size mismatch, source-key removal,
  path/alias validation. All **6 tests passed**.
- Added verification probe capability reporting and focused hardware tests for enrolled
  strong biometric + credential fallback/key identity, secure-hardware metadata and
  explicit missing-device-key fail-closed behavior. Missing-key deletion is labeled a
  synthetic key-loss test, not biometric enrollment invalidation.
- Extended the existing device controller with `--only hardware` and `--only key-loss`.
- Verification build with JDK17:
  `./gradlew :app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest -PcompassTestBuildType=deviceVerification --max-workers=2 --no-daemon`
  initially caught a test-only `Key`/`SecretKey` type error; after correction it passed
  in **15s**, 90 tasks (5 executed/85 up-to-date). One expected test-source deprecation
  warning remains for `KeyInfo.isInsideSecureHardware`; no production code changed.
- Python syntax/help checks passed for both controllers. Physical execution is pending:
  `adb devices -l` currently shows only the existing API35 emulator; the previous
  Samsung tablet and second phone are not attached at this checkpoint.
- Resume: connect and authorize both physical devices. Run cross-device controller
  with source/target serials; then run Samsung/second-phone `--only hardware` where
  `BiometricManager` reports enrolled strong biometric, and document unsupported OEMs
  without counting them as passes.

### 2026-10-05 — Cross-device physical execution blocked at manual source ceremony

**Status:** Implemented — verification pending; physical execution blocked.

- Devices became available: Samsung SM-P615 `R52N918J83P`, vivo V2545
  `10BG3917JB00250`, and the API35 emulator. User selected Samsung as source and vivo
  as receiver.
- Controller setup initially failed before installation because it cleared the isolated
  package before first install. Corrected `tools/verify_cross_device_recovery.py` to
  install both testOnly APKs, then clear only `com.passkeycompass.verification`.
- First execution reached source key display but hit Espresso `AppNotIdleException`
  during the manual pause after 433.664s. No transfer occurred. Replaced the manual
  ceremony waits with bounded UiAutomator external-text polling, avoiding Espresso's
  idle requirement while a person operates the phone.
- Rebuild after the synchronization correction passed:
  `./gradlew :app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest -PcompassTestBuildType=deviceVerification --max-workers=2 --no-daemon`
  **BUILD SUCCESSFUL in 15s**, 90 tasks (5 executed/85 up-to-date). The only warning
  is the test-only deprecated `KeyInfo.isInsideSecureHardware` read.
- Second execution again reached
  `cross_stage=record-source-key-and-confirm-kit`, but did not reach “Recovery kit
  checked” within 240s and failed at `waitForExternalText`. No backup/key was
  transferred; the receiver journey did not start. Probe state after failure showed
  no active verification Activity/process and no saved-state leak. This is an
  operator/manual ceremony timeout, not cryptographic or restore evidence.
- Local checks remain passing: six Python transfer-boundary tests; Python syntax/help;
  normal domain/core/data/app JVM tests and debug/deviceVerification lint (`BUILD
  SUCCESSFUL in 40s` before the final external-wait-only test rebuild). No production
  app behavior, key policy or backup format changed.
- Resume: run the controller while the operator is watching both devices, complete
  the Samsung displayed-key → “I've stored…” → confirmation sequence, then enter the
  separately recorded key on vivo and authorize restore. Do not log or send the key
  through the host. Hardware biometric execution remains pending until the manual
  ceremony and device capability checks can run.

### 2026-10-05 — Cross-device fixture final local checks passed; physical scope remains blocked

**Status:** Completed — implementation/local verification scope; physical recovery and
hardware authentication remain pending.

- Final `:app:lintDeviceVerification --max-workers=2 --no-daemon` passed in **8s**;
  verification-variant lint has no new failure. Final Python compile and six transfer
  boundary tests passed in **0.004s**.
- `adb devices -l` shows both selected physical devices and the emulator: Samsung
  `R52N918J83P`, vivo `10BG3917JB00250`, `emulator-5556`. Connectivity alone is not
  treated as a recovery or biometric result.
- Source/receiver roles remain Samsung → vivo. Two executions reached the source
  ceremony but timed out before manual confirmation; no recovery key, backup bytes or
  phone credential entered the host/log, and no receiver restore was run.
- Ready-to-retry command:
  `python3 tools/verify_cross_device_recovery.py --source R52N918J83P --target 10BG3917JB00250`.
  The operator must watch the source screen while the command runs and complete the
  displayed-key → confirmation sequence before the controller can transfer ciphertext.
- After successful transfer, run `tools/verify_device_journeys.py --serial <device>
  --manual-authentication --only hardware` on each device reporting enrolled
  `BIOMETRIC_STRONG`; unsupported/unavailable capability is recorded as such, not a pass.

### 2026-10-05 — Manual Samsung freeze confirmed by user; harness correction started

**Status:** In progress — cross-device harness remediation.

- User reports the recovery-key display freezes and “I've stored my recovery key”
  cannot be tapped during automation. The earlier attribution to an uncompleted
  operator ceremony was premature; no user-fault/crypto result is established.
- Subsequent host calls were aborted during manual pauses. A staged controller build
  passed in17s, but prepare-source was aborted once and later timed out. The host's
  automatic public-button tap was inappropriate before the operator records the key;
  it will be removed. Neither partial run establishes source/receiver success.
- Existing cross-device tests run under ComposeTestRule, which supplies a test frame
  clock; the external manual wait does not advance it. Correct the cross-device
  test harness to ActivityScenario/UiAutomator with normal real-time Compose frames.
- Previous host UI hierarchy dumps could include synthetic key text. Stop hierarchy
  export entirely, remove the specific temporary device XML files, and observe only
  scalar test stages/results through the DUMP-protected verification probe.
- Resume: replace only the unverified cross-device fixture/controller, preserve
  previously verified SAF/process-death tests and production behavior, rebuild and
  require an actual touch/confirmation transition before continuing transfer.

### 2026-10-05 — Physical testing paused; continue offline development

**Status:** In progress — physical verification intentionally paused until tomorrow.

- User reported the borrowed-phone Samsung test became unusable at the recovery-key
  display and requested remaining development work instead of more device attempts.
- The latest short source-stage run was aborted before a verified scalar transition;
  no recovery key, ciphertext transfer, receiver restore or biometric result is
  claimed. Samsung scalar inspection showed `device_secure=true`, credential auth
  available and no active verification Activity after the earlier aborted process;
  these are diagnostics only, not a test pass.
- Do not restart the physical controller tonight. Keep both phones' normal app data
  untouched. Tomorrow resume with the staged real-time fixture only after rebuilding
  and confirming the source process remains alive between commands.
- Offline work target: compile the new ActivityScenario-based fixture, remove any
  UI-hierarchy/key-content observation, add provider/recovery interruption boundary
  coverage, and run JVM/Python/lint/build checks without device interaction.

### 2026-10-05 — Offline SAF boundary hardening completed; physical resume deferred

**Status:** Completed — code-only hardening/local verification scope. Physical
Samsung → vivo execution remains deferred until tomorrow.

- Hardened `data/src/main/java/com/passkeycompass/data/backup/BackupDocumentWriter.kt`:
  it now rejects empty or over-`PortableBackupContainer.MAX_FILE_BYTES` ciphertext
  before parsing/opening the selected provider. This keeps the destination boundary
  bounded even if a future caller bypasses the portable-container service.
- Added `BackupDocumentsInstrumentedTest.invalidBackupSizeDoesNotOpenTheSelectedProvider`:
  both oversized and empty inputs fail before provider access. Existing write/readback,
  denied-provider, mismatch and cancellation cases remain unchanged.
- Corrected the cross-device harness direction for tomorrow: the new
  `ManualCrossDeviceRecoveryTest` uses real-time `ActivityScenario`/UiAutomator rather
  than a Compose test clock for the manual ceremony. The staged controller now has
  `prepare-source`, `source-screen`, `transfer-target`, `target-screen` and
  `finish-target` commands and observes only DUMP-protected scalar stages/results.
  It no longer dumps the UI hierarchy or automatically taps the recovery-key screen.
- Verification-variant build/lint after the harness changes:
  `./gradlew :app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest :app:lintDeviceVerification -PcompassTestBuildType=deviceVerification --max-workers=2 --no-daemon`
  **BUILD SUCCESSFUL in 34s**, 119 tasks (9 executed/110 up-to-date).
- Local production-adjacent checks after the SAF hardening:
  `./gradlew :data:testDebugUnitTest :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:lintDebug --max-workers=2 --no-daemon`
  **BUILD SUCCESSFUL in 41s**, 83 tasks (24 executed/59 up-to-date). Python syntax,
  staged-controller help and six transfer-boundary tests passed (**6/6**, 0.003s).
- No device test was run after the user paused physical work. No recovery key,
  credential, backup or normal-app data was accessed or changed by this code-only slice.
- Tomorrow resume: install the current verification APKs, run `prepare-source`, approve
  Samsung authentication, run `source-screen`, complete the public key ceremony manually,
  then run the next short staged command. If source scalar stage does not advance,
  stop and diagnose before involving the vivo device.
- Cleanup attempt after the pause could not reach either phone because both USB devices
  had disconnected (`adb: device ... not found`). No cleanup success is claimed. The
  controller clears only the verification package before the next run; reconnect both
  phones tomorrow and confirm that package state before reinstalling.

### 2026-10-05 — Real-time cross-device fixture completion checks hardened

**Status:** Implemented — verification pending; no device execution after the pause.

- `ManualCrossDeviceRecoveryTest` now treats source readiness as an actual scalar
  transition plus authenticated current readiness, rather than absence of a UI button.
  It checks source account count/digests/provider read/write counters, target receipt
  schema/digests/source-alias format, fresh target key, restored snapshot digest/count
  and target readiness reset. Target setup no longer assumes a source Activity or
  source fixture files exist locally.
- Fixture cleanup is owned-state guarded and publishes only scalar role/result/stage;
  target cleanup cannot accidentally delete source material. Main-thread clipboard
  cleanup and main-thread-safe ViewModel access were added.
- `VerificationActivity` exposes bounded cross-role/stage/result/backup-digest scalar
  observation through the existing DUMP-protected probe. No UI hierarchy, recovery key,
  account content or credential is exported.
- The staged controller now uses the dedicated real-time fixture and five short phases.
  It no longer uses the old Compose-clock test class for cross-device work. Physical
  execution is still deferred; no result is claimed from the earlier aborted process.
- Verification build after these fixture changes:
  `./gradlew :app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest -PcompassTestBuildType=deviceVerification --max-workers=2 --no-daemon`
  **BUILD SUCCESSFUL in 15s**, 90 tasks (12 executed/78 up-to-date).
- The borrowed phones were disconnected during cleanup, so no verification package
  cleanup result is claimed. Tomorrow reconnect and clear only the testOnly package
  through the staged `prepare-source` command before starting.

### 2026-10-05 — P13/P15 code-only refinement started

**Status:** Completed — local code-only implementation/verification scope. Physical P11
execution remains paused and P14 wording remains blocked.

- User requested the remaining development work continue without touching the borrowed
  phones. This phase is limited to accessibility/responsive UI source improvements,
  actionable local lint/release-baseline cleanup and local verification.
- Initial inspection covered the shared Compose primitives, public guidance screens,
  authenticated navigation shell, account actions, existing accessibility tests,
  release artifact verifier, manifest and backup rules.
- Updated `ui/components/CompassComponents.kt` so warning/error notes merge their
  announcement content into one polite live region and radio choices expose a merged
  `Role.RadioButton` control with selection state. Reordered the section-heading
  modifier parameter to follow the Compose API convention.
- Removed six no-op `ViewModel.onCleared()` super calls, switched the auto-lock
  preference write to the AndroidX KTX editor, and referenced `@string/app_name` from
  the manifest so the app label is localized and the unused-resource warning is removed.
- Preserve the existing security model, package boundaries, verification-only build
  isolation and all previously verified P11 evidence. Do not add study wording or
  claim TalkBack, hardware, provider, cross-device or signed-release execution.
- Local verification completed; exact results are recorded in the final section below.
- Resume action: tomorrow return to P11 physical staging only after reconnecting both
  phones and rebuilding the current verification APKs.

### 2026-10-05 — P13/P15 code-only refinement verified

**Status:** Completed — local implementation and verification scope only. This does
not close P11 physical verification, independent review, signed release or P14.

- Final local Gradle check:
  `./gradlew :data:testDebugUnitTest :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:lintDebug --max-workers=2 --no-daemon`
  passed in **8s**; JVM test tasks were up-to-date, Android-test Kotlin compilation
  and lint passed.
- Fresh lint:
  `./gradlew :app:lintDebug --rerun-tasks --max-workers=2 --no-daemon` passed in
  **50s**, **0 errors / 7 warnings**. Remaining warnings are target SDK, Gradle,
  dependency freshness and the intentional adaptive-icon resource split.
- Release packaging:
  `./gradlew :app:bundleRelease --max-workers=2 --no-daemon` passed in **10s**.
  `python3 tools/verify_release.py --build-tools "$ANDROID_HOME/build-tools/36.0.0" --bundle app/build/outputs/bundle/release/app-release.aab`
  passed with **131 runtime components** and an intentionally unsigned APK.
- Python checks passed:
  `python3 -m unittest discover -s tools -p 'test_*.py'` (**6/6**), Python syntax
  compilation for all three tools, and both verifier `--help` checks. A first direct
  invocation of `python3 -m unittest tools/test_verify_cross_device_recovery.py`
  failed only because that form omitted `tools/` from the import path; the repository
  discovery command above is the corrected passing invocation.
- No device, emulator, recovery key, credential, provider or normal-app data was
  accessed during this phase.

### 2026-10-06 — P11 verification build passed; source readiness failed

**Status:** In progress — cross-device physical scope blocked at source readiness.

- From `passkey-compass-android/`:
  `env JAVA_HOME="/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home" PATH="/opt/homebrew/opt/openjdk@17/bin:$PATH" ./gradlew :app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest -PcompassTestBuildType=deviceVerification --max-workers=2 --no-daemon`
  passed: **BUILD SUCCESSFUL in 19s**, 90 tasks (8 executed/82 up-to-date).
  Verification main/test Kotlin compiled; both APK outputs are available. Inventory:
  131 components, zero missing/inherited license metadata gaps.
- `python3 tools/verify_cross_device_recovery.py --source <samsung-device> --target <vivo-device> --phase prepare-source`
  returned `SOURCE TEST STARTED`. Both verification APKs installed on both phones;
  only `com.passkeycompass.verification` was cleared. Normal app data was not cleared.
- `python3 tools/verify_cross_device_recovery.py --source <samsung-device> --target <vivo-device> --phase source-screen`
  exited 1 after approximately eleven minutes with
  `Timed out waiting for scalar stage: source-key-display`. This is a failed
  source-readiness wait, not a recovery, key-transfer or receiver-restore result.
- Protected source probe after the failure: role=source, stage=failed, result=failed,
  Activity absent, captures=2, state_leak=false. The verification process remained
  present. The receiver has no started role/stage/result and no active Activity.
  Both phones and the emulator remain connected. No ciphertext transfer occurred.
- The current report overwrites the last working stage on failure and the host
  continues waiting after a terminal failed result. This obscures the cause and
  delays reporting; inspect/improve these test-only scalar boundaries before retry.
  No attribution to operator actions, OS authentication or cryptography is established.
- Resume action: preserve the last scalar stage, fail promptly on a terminal fixture
  failure, run relevant local harness checks, then confirm the operator is watching
  Samsung before a short source-only retry.

### 2026-10-06 — P11 source-stage failure reporting corrected

**Status:** Implemented — verification pending.

- Updated the testOnly `ManualCrossDeviceRecoveryTest` to retain
  `cross_last_stage` whenever a manual source/receiver stage is published. The
  DUMP-protected scalar probe now exposes that non-secret stage marker after cleanup.
- Updated `tools/verify_cross_device_recovery.py` to stop immediately when the
  fixture reports a terminal failed/cleanup-failed result and include only the last
  scalar stage in the error. It still never reads UI hierarchy or key content.
- No production app behavior, cryptography, recovery format, normal-app data or
  authentication policy changed. The currently installed APKs are stale relative
  to this correction and must be rebuilt before retrying.
- Resume action: compile the changed verification APK/test APK, run Python syntax/
  transfer-boundary checks, reinstall/clear only the verification package and retry
  `prepare-source` followed by `source-screen` while the operator watches Samsung.

### 2026-10-06 — P11 corrected source retry stopped at source unlock

**Status:** In progress — source ceremony remains blocked before key display.

- Rebuilt verification APKs were installed by the staged controller; the controller
  again cleared only the verification package on Samsung/vivo and started the
  source-only test. No receiver test or encrypted-backup transfer started.
- Corrected `source-screen` now detected the terminal result immediately and exited
  with `Source fixture failed after stage: source-unlock`. Scalar readback showed
  role=source, last stage=source-unlock, result=failed, Activity absent,
  state_leak=false, captures=2. The Samsung launcher was focused afterward; no
  recovery key or ciphertext was observed by the host.
- This proves only that the source fixture did not complete its post-restore unlock
  stage within its bounded authentication wait. It does not establish a production
  authentication, cryptographic, recovery-format or receiver failure. The source
  flow has multiple manual Android approvals; the exact prompt/operator sequence
  must be confirmed before changing code.
- Resume action: start another source-only attempt with the operator watching every
  Samsung prompt (initial restore authorization, vault unlock, then export unlock),
  confirm the source reaches `source-key-display`, and only then transfer anything
  to vivo.

### 2026-10-06 — P11 second corrected source retry repeated the manual boundary

**Status:** In progress — cross-device source ceremony still blocked at manual unlock.

- Restarted the staged source-only flow with the rebuilt verification APKs. The
  controller again installed/cleared only the verification package and did not start
  the receiver or transfer encrypted bytes.
- `--phase source-screen` again exited immediately with
  `Source fixture failed after stage: source-unlock`. The prior prompt report says
  only the initial restore authorization was approved; the source-vault unlock and
  export unlock prompts were not completed. No recovery key was collected by the
  host and no receiver restore result exists.
- Do not attribute this repeated boundary to production cryptography or change the
  authentication flow without a complete manual prompt sequence. The local build,
  Python checks and scalar-failure reporting remain passing/verified.
- Resume action: when the operator can watch Samsung continuously, retry once more
  and approve all required prompts in order; if the second prompt is not displayed
  or cannot be approved, capture only scalar/process/window evidence and keep the
  cross-device result blocked.

### 2026-10-06 — P11 two-device completion attempt resumed

**Status:** In progress — Samsung source to vivo receiver execution.

- User requested completing the inherently two-device test while both phones are
  available, rather than substituting one-device checks. The current target remains
  Samsung source → vivo receiver.
- This attempt will use the already corrected staged controller and only the
  testOnly verification package. The host will transfer encrypted backup bytes and
  bounded public receipt metadata only; recovery-key entry and all phone
  authentication remain manual on the devices.
- Resume action: confirm both physical devices are attached, run `prepare-source`,
  complete all Samsung prompts through `source-key-display`, then transfer to vivo
  and complete receiver verification/restore.

### 2026-10-06 — P11 live two-device attempt stopped at source unlock

**Status:** In progress — physical source ceremony still blocked.

- Both physical devices were attached and the corrected `prepare-source` phase
  installed/cleared only the verification package on Samsung and vivo.
- `--phase source-screen` exited with
  `Source fixture failed after stage: source-unlock`. The receiver was not started,
  no backup bytes were transferred, and no recovery key or credential reached the
  host. This is the third recorded source-stage stop at the same manual boundary.
- The source-side fixture's first restore authorization completed, then its bounded
  second unlock wait did not complete. No production authentication or crypto defect
  is established; do not change the auth flow to avoid this physical prompt.
- Resume action: the operator must be actively watching Samsung and approve the
  second source-vault unlock prompt, then the third export-unlock prompt. Once the
  scalar stage reaches `source-key-display`, continue immediately with
  `transfer-target` while keeping the displayed key on the phones only.

### 2026-10-06 — P11 source fixture reduced to the necessary manual prompts

**Status:** Implemented — verification pending.

- Updated only the testOnly `ManualCrossDeviceRecoveryTest` source setup. It now
  creates the empty synthetic source vault through one real device-credential setup
  prompt, closes that temporary session, then performs the normal fresh unlock and
  export ceremony. It no longer restores a sample backup merely to seed the source.
- The source still writes three synthetic records and exercises the real encrypted
  export/readback, readiness, saved-state audit and source-key cleanup. The receiver
  still performs the full wrong-key rejection, authenticated preview, fresh-device
  restore, new-key assertion and restored-content comparison.
- This is a verification-fixture simplification only: production code, authentication
  policy, backup format and recovery protocol are unchanged. It reduces the source
  manual sequence to setup authentication, source unlock and export unlock.
- Resume action: rebuild the verification APKs, rerun local checks, then retry the
  two-device flow with the current source/receiver roles and record the actual result.

### 2026-10-06 — P11 source-fixture compile correction

**Status:** Implemented — verification pending.

- The first build after reducing source prompts failed only in the test fixture:
  `forEach(repository::save)` could not bind the repository’s suspend `save` method.
- Replaced that expression with an explicit loop inside `runBlocking`. No assertion,
  authentication requirement, production source or recovery behavior changed.
- The independent Python transfer-boundary suite still passed **6/6**. The corrected
  verification APK/test APK and lint must be rebuilt before another device attempt.
- Resume action: rerun the verification build/lint, then retry the two-device staged
  source flow while the operator watches the source phone.

### 2026-10-06 — P11 reversed-role attempt stopped at source authentication

**Status:** In progress — physical source authentication still requires manual action.

- With the reduced-prompt fixture built and linted, the temporary vivo-source →
  Samsung-receiver attempt stopped at `source-authentication`. No receiver test,
  backup transfer or recovery-key handling occurred.
- Corrected the staged controller’s misleading hardcoded “Samsung” prompt message to
  say “source device,” so future role changes are unambiguous. This is host-tool text
  only; no app behavior changed.
- Resume action: use the original Samsung-source → vivo-receiver roles, approve the
  clearly identified source setup prompt, source unlock prompt and export unlock
  prompt, then continue the staged transfer immediately.

### 2026-10-06 — P11 source fixture now uses the authenticated setup session

**Status:** Implemented — verification pending.

- Further simplified only the cross-device test fixture after both physical roles
  stopped at the redundant post-setup `source-unlock` step. The source now calls the
  normal `AuthenticationViewModel` setup path, creates its three synthetic records
  in that authenticated session, and then follows the real export flow, including
  its required fresh export unlock.
- The receiver-side authenticated restore, wrong-key rejection, source-key removal,
  fresh target key and restored snapshot comparison are unchanged. Production source,
  key policy, backup format and recovery behavior are unchanged.
- This reduces source manual authentication to setup plus export unlock. The next
  build/device result determines whether the previous stop was solely fixture
  sequencing or a physical prompt boundary.
- Resume action: rebuild verification APKs/lint, then run Samsung-source →
  vivo-receiver with the operator approving both source prompts.

### 2026-10-06 — P11 final physical retry stopped at source authentication

**Status:** Blocked — two-device recovery requires manual source-device authentication.

- Rebuilt the latest verification APKs/test APKs and ran the Samsung-source →
  vivo-receiver attempt. `prepare-source` installed/cleared only the verification
  package on both devices and started the source test.
- `--phase source-screen` exited immediately with
  `Source fixture failed after stage: source-authentication`. No source vault was
  created, no recovery key was displayed, no receiver test started and no encrypted
  bytes were transferred.
- The source test now has only the required setup and export prompts. The remaining
  failure is before the first source setup callback, so it cannot be completed by
  host-side testing without someone approving the Android prompt on the source
  phone. No credential was requested from or recorded by the host.
- Verification APK/test APK compilation and verification-variant lint passed after
  the fixture correction. The cross-device physical result remains unpassed rather
  than being inferred from local checks.
- Resume action: when manual source authentication can be completed, rerun
  `prepare-source` and `source-screen`; after `source-key-display`, continue
  `transfer-target`, `target-screen` and `finish-target` immediately.

### 2026-10-06 — P11 diagnosis isolated Samsung auth and vivo ADB authorization

**Status:** In progress — two-device retry blocked by receiver connection authorization.

- Focused production control on Samsung:
  `adb -s <samsung> shell am instrument -w -r -e class
  com.passkeycompass.security.DeviceUnlockInstrumentedTest#realCredentialPromptSetsUpAndReopensAnEncryptedVault
  -e manualAuthentication true -e timeout_msec 180000
  com.passkeycompass.debug.test/androidx.test.runner.AndroidJUnitRunner`
  returned **OK (1 test) in 8.747s**. Production `DeviceUnlockManager` setup,
  encrypted persistence and reopen succeeded with real Samsung authentication.
- The next cross-device `prepare-source` did not start the test: Samsung APK
  installation succeeded, but adb reported the vivo receiver as **device
  unauthorized** and refused its APK installation. This is a host/device USB
  authorization blocker, not a recovery or cryptographic result.
- No receiver package state or normal app data was changed after the unauthorized
  operation; no backup/key transfer occurred. The verification package is already
  installed on Samsung only for the next source diagnostic.
- Resume action: accept USB debugging on vivo, confirm both serials report
  `device`, reinstall/clear only the verification package on both, then retry the
  staged source and receiver phases.

### 2026-10-06 — P11 source-authentication diagnostics added

**Status:** Implemented — verification pending.

- USB authorization was corrected: both Samsung and vivo reported `device`, and
  both verification APKs installed. The clean retry still stopped at
  `source-authentication`; no receiver or transfer started.
- Added testOnly scalar diagnostics that publish only the failed auth stage, the
  `AuthenticationScreen` enum and the `isAuthenticating` boolean when the bounded
  prompt wait expires. No prompt text, credential, key, account or provider data is
  recorded. The diagnostics are needed to distinguish a pending/missing callback
  from a returned authentication failure.
- The focused production Samsung setup/reopen control remains **OK (1 test)**;
  this diagnostic change does not alter production authentication or policy.
- Resume action: rebuild verification APKs/lint, run one diagnostic source attempt,
  read the protected scalar result, then fix only the demonstrated test boundary.

### 2026-10-06 — P11 source failure diagnosed as owned-alias cleanup bug

**Status:** Implemented — verification pending.

- Direct JUnit execution of the source method captured the real failure:
  `IllegalStateException` in `cleanupAndPublishResult`, at the assertion requiring
  the recorded source alias to be absent. The scalar report showed the source had
  reached `source-key-display`, produced a backup digest and completed its body;
  this was not an Android prompt or Keystore failure.
- Root cause: the simplified source setup uses the fixed legacy alias
  `passkey_compass_device_unlock_v1`, while cleanup only deleted aliases derived
  from `vault-generations/<id>`. Cleanup then marked the successful source test
  failed and overwrote the controller’s visible result.
- Fixed only testOnly cleanup to delete and verify the owned recorded source alias
  before setting `sourceKeysRemoved=true`. The production app, key policy, backup
  format and recovery behavior are unchanged. The Samsung production setup/reopen
  control remains **OK (1 test)**.
- Resume action: rebuild verification APKs/lint, clear only the verification package,
  rerun Samsung-source → vivo-receiver and verify the complete transfer/restore.

### 2026-10-06 — P11 source JUnit passed; vivo disconnected before transfer

**Status:** In progress — source complete, receiver transfer pending device reconnect.

- After rebuilding the legacy-alias cleanup fix, the source method was run directly
  on Samsung with visible JUnit output:
  `ManualCrossDeviceRecoveryTest#createCrossDeviceRecoveryKit` returned
  **OK (1 test) in 144.97s**. Scalar readback showed `cross_stage=complete`,
  `cross_result=passed`, source-key cleanup complete and an encrypted-backup digest.
- The staged `transfer-target` command then waited because the vivo receiver
  disconnected. `adb devices` now shows Samsung and the emulator, but not vivo.
  No receiver test, recovery-key transfer or restore result is claimed.
- Samsung retains only the testOnly encrypted backup/receipt needed for the next
  transfer phase. Do not rerun `prepare-source` after reconnect, because it would
  clear that source fixture. Reconnect/authorize vivo, reinstall its verification
  APKs if needed without clearing the source, then run `transfer-target`.
- Resume action: confirm vivo reports `device`, install the two current verification
  APKs on vivo if required, run `--phase transfer-target`, enter the private key on
  vivo, approve restore authentication and finish `target-screen`/`finish-target`.

### 2026-10-06 — P11 receiver reconnect not visible to adb

**Status:** In progress — source passed; receiver device unavailable to host.

- User indicated vivo was reconnected, but a fresh `adb devices -l` still showed
  only Samsung and the API35 emulator. `adb reconnect offline` did not make vivo
  appear. No install, clear, transfer or receiver operation was attempted.
- The passed Samsung source receipt/backup remains the resume point. Do not run
  `prepare-source`; it would discard the passed source fixture.
- Resume action: make vivo appear as an authorized `device` in `adb devices -l`,
  install the current verification APKs without clearing source Samsung data, then
  run `transfer-target` followed by `target-screen` and `finish-target`.

### 2026-10-06 — P11 transfer wait diagnosed as run-as command bug

**Status:** Implemented — verification pending.

- After vivo reconnected, Samsung still reported the passed source receipt and
  encrypted backup, and the receiver verification APKs were installed. The first
  `transfer-target` retry hung before starting the receiver.
- Root cause: the host controller checked the receipt using
  `run-as <package> sh -c "test -s …"`. On this Android shell, that form did not
  evaluate the file test correctly even though direct `run-as <package> ls` showed
  the receipt and encrypted document. Changed the controller to invoke
  `run-as <package> test -s <path>` directly.
- No source data, recovery key or normal app data changed. The passed Samsung
  source fixture remains the transfer input.
- Resume action: rerun `transfer-target`, then complete the vivo key-entry,
  authentication and `finish-target` phases.

### 2026-10-06 — P11 legacy source-alias contract corrected

**Status:** Implemented — verification pending.

- The corrected source receipt uses the owned verification legacy alias, but the
  controller and receiver test still required a generation-derived alias. Updated
  both test-only validators to accept exactly `passkey_compass_device_unlock_v1` or
  the existing `passkey_compass_restore_<32-hex>_v1` form; unrelated aliases remain
  rejected.
- Added a Python boundary assertion for the allowed legacy alias. Production code,
  Keystore aliases, backup format and recovery behavior are unchanged.
- Resume action: run the transfer-boundary tests, rebuild/reinstall the verification
  APKs, then retry `transfer-target` from the preserved Samsung source receipt.

### 2026-10-06 — P11 receiver transfer boundary corrected

**Status:** Implemented — verification pending.

- The next transfer retry exposed a physical-shell write issue: direct diagnosis
  showed `run-as <package> sh -c` escaped the app working directory. The controller
  now checks files with direct `run-as test -s` and writes encrypted/public fixture
  bytes with direct app-UID `tee`, followed by mode `600`.
- The receiver validator now accepts the owned verification legacy source alias as
  well as generation-derived aliases. Unrelated aliases remain rejected. These are
  test-only/controller boundary corrections; production code and backup formats are
  unchanged.
- Python transfer tests remained **6/6 passed**. Verification APK/test APK and
  deviceVerification lint passed in **23s** after the receiver-test correction.
- Resume action: retry the preserved Samsung source receipt through the receiver and
  record the full two-device result.

### 2026-10-06 — P11 Samsung→vivo cross-device recovery passed

**Status:** Completed — stated physical two-device/testOnly recovery scope.

- `ManualCrossDeviceRecoveryTest#createCrossDeviceRecoveryKit` passed directly on
  Samsung with real manual setup/export authentication:
  **OK (1 test) in 144.97s**. Source scalar result was complete; source alias/key
  cleanup and encrypted backup receipt were published.
- `ManualCrossDeviceRecoveryTest#restoreCrossDeviceRecoveryKit` passed directly on
  vivo after encrypted-backup-only transfer and manual recovery-key entry:
  **OK (1 test) in 398.507s**. It exercised unrelated-key rejection, authenticated
  preview, fresh-device restore authorization, a new target key, authenticated
  reopen, restored three-record comparison and readiness reset.
- `finish-target` returned:
  `PASS: two-device key-separated recovery, fresh target key and authenticated reopen`.
- Final scalar readback: source and target both `cross_result=passed` and
  `cross_stage=complete`; source and target private test artifacts were cleaned,
  and both phones remained connected. The host never received a recovery key or
  phone credential; it transferred only encrypted backup bytes and bounded public
  receipt metadata.
- Fixed test-only causes found during this phase: legacy source-alias cleanup,
  receipt existence check, app-private byte push, and legacy-alias validation. The
  Samsung production authentication control independently passed **OK (1 test) in
  8.747s**.
- Remaining P11 work: enrolled strong-biometric/fallback and synthetic key-loss
  checks, broader providers/interruption/OEM/API coverage, natural LMK/power-loss/
  Android transfer behavior, and manual accessibility/full layout checks.
- Resume action: continue P11 with hardware capability/biometric checks; do not
  rerun the completed cross-device source/receiver scope unless the fixture changes.

### 2026-10-06 — P11 Samsung-only hardware phase started

**Status:** In progress — awaiting Samsung USB authorization.

- The next P11 scope is now Samsung-only: enrolled strong-biometric capability and
  credential fallback, followed by synthetic device-key-loss fail-closed behavior.
  These checks use the dedicated testOnly verification package and do not clear or
  modify the normal app.
- `adb devices -l` currently reports the Samsung SM-P615 as `unauthorized`; only
  the API35 emulator is authorized. No hardware/key-loss test has run yet.
- Resume action: accept USB debugging on Samsung, confirm it reports `device`, then
  run `tools/verify_device_journeys.py --serial <samsung> --manual-authentication
  --only hardware` and the matching `--only key-loss` check.

### 2026-10-06 — P11 Samsung-only phase still blocked by adb authorization

**Status:** Blocked — Samsung is not authorized to the host.

- After the user reconnect attempt, `adb devices -l` still reports the Samsung
  serial as `unauthorized`; the API35 emulator remains authorized. `adb reconnect
  offline` removed the stale transport once, but the next connection returned to
  `unauthorized`.
- No Samsung hardware, biometric, fallback or key-loss test has run. No package,
  normal app data or device security setting was changed during this attempt.
- Resume action: unlock Samsung, accept the current USB debugging authorization
  dialog (or revoke/re-authorize this laptop under Developer options), and wait for
  `adb devices -l` to show `R52N918J83P device`. Then run the hardware and key-loss
  checks without rerunning the completed cross-device recovery.

### 2026-10-06 — P11 Samsung key-loss passed; strong biometric unavailable

**Status:** Completed — Samsung synthetic key-loss scope; biometric scope unavailable.

- Samsung-only command:
  `python3 tools/verify_device_journeys.py --serial R52N918J83P --manual-authentication --only key-loss`
  returned **OK (1 test) in 9.467s** and `PASS: selected isolated device journeys`.
- The test removed only the owned synthetic generation Keystore alias and verified
  RecoveryRequired while preserving the encrypted snapshot/pointer. This is
  synthetic key-loss evidence, not biometric enrollment invalidation evidence.
- Samsung capability probe for `--only hardware` returned:
  `device_secure=true, credential_status=0, strong_biometric_status=12`. The tool
  correctly stopped with `Enrolled strong biometric unavailable; no hardware pass
  claimed`. No biometric/fallback test was run or counted.
- No normal app data or device security setting changed. The remaining biometric
  scope requires a physical target with enrolled strong-biometric hardware; broader
  provider/interruption/OEM/power-loss work remains.
- Resume action: use a physical target with enrolled strong-biometric hardware for
  the manual fallback test, or continue the non-biometric P11 provider/interruption
  matrix on the available target.

### 2026-10-06 — P14 revised scope: modern wording for this app

**Status:** In progress.

- User approved modern app-specific product wording instead of waiting for missing
  original baseline/refined study material. The original study-mode requirement is
  superseded; its historical absence is still recorded in prior audit/phase entries.
- Reviewed native Welcome, unlock setup, locked, Recovery and backup verification/
  restore screens and the existing large-text/control guidance tests.
- Scope: simplify helper text and progress/error explanations while accurately
  describing local-only unlock, separate backup/key recovery, kit rotation, preview
  versus restore, explicit replacement and uncertain restore completion.
- Required checks: Android debug/test compilation and packaging, debug lint, and
  the existing guidance accessibility cases on an available isolated emulator.
  UI copy checks do not close broader P11 hardware/provider/interruption coverage.
- Resume action: run the stated build/accessibility checks and align the current
  roadmap and handoff docs with the verified revised scope.

### 2026-10-06 — P14 modern product wording implemented

**Status:** Implemented — verification pending.

- Updated native `WelcomeScreen`, `UnlockSetupScreen`, `LockedScreen`,
  `RecoveryScreen` and `BackupVerificationScreen` helper text. Recovery explanations
  now describe saved accounts/backup files rather than revisions, generations or
  staging; progress and retry messages state the action needed next.
- Preserved the product's actual constraints in the copy: phone unlock works here,
  another phone needs both backup and key, every kit has its own key, preview does
  not restore accounts, replacement is explicit, retained copies are not recovery
  backups, and uncertain completion requires checking unlock before retrying.
- The revised P14 scope is a single modern production copy set. The missing original
  study no longer blocks this scope. No user-research or historical study result is
  claimed; existing action labels and navigation stay compatible with the fixtures.
- Resume action: build/package the debug app and existing test APK, run debug lint
  and the existing guidance accessibility cases on the isolated emulator. Then align
  the current roadmap and handoff docs with the verified revised scope.

### 2026-10-06 — P14 modern product wording verified

**Status:** Completed — modern app-specific wording scope.

- Native check command:
  `./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:assembleDebugAndroidTest :app:assembleDebug :app:lintDebug --max-workers=2 --no-daemon`
  passed in **47s**. JVM suites, debug/test APK compilation and packaging, and lint
  passed; no security or navigation behavior changed.
- API35 emulator command:
  `adb -s emulator-5556 shell am instrument -w -r -e class com.passkeycompass.ui.GuidanceAccessibilityTest -e timeout_msec 120000 com.passkeycompass.debug.test/androidx.test.runner.AndroidJUnitRunner`
  returned **OK (4 tests) in 4.017s**.
- The verified copy scope covers modern explanations for local phone unlock, separate
  backup/key recovery, preview versus restore, explicit replacement, retained copies
  and uncertain completion. This is one production copy set, not an A/B study and
  not a claim about missing historical research results.
- P14 is complete for the revised product scope. P11 broader provider/interruption/
  OEM work remains independent.

### 2026-10-06 — P11 broader Samsung-only verification resumed

**Status:** In progress.

- Samsung SM-P615 is authorized and connected. The completed Samsung→vivo recovery,
  Samsung synthetic key-loss and P14 modern-copy scopes will not be rerun.
- Next scope: Samsung provider failure/cancellation boundaries, restore/recovery
  interruption checks available in the testOnly harness, and a fresh local release
  artifact verification pass.
- Strong-biometric fallback remains unavailable on this Samsung tablet; no biometric
  pass will be inferred. Public release still requires external signing, publisher/
  Play inputs and independent security review.
- Resume action: run the available Samsung-only provider/interruption checks, then
  run release artifact, manifest, dependency/license and unsigned-signature checks.

### 2026-10-06 — P11 Samsung provider/interruption boundaries passed

**Status:** Completed — Samsung non-prompt provider/storage/security boundary scope.

- Installed the updated debug/test APKs on Samsung and ran:
  `adb -s R52N918J83P shell am instrument -w -r -e class 'com.passkeycompass.data.BackupDocumentsInstrumentedTest,com.passkeycompass.data.LocalVaultStorageInstrumentedTest,com.passkeycompass.data.RestoreGenerationInstrumentedTest,com.passkeycompass.data.RecoveryReadinessInstrumentedTest,com.passkeycompass.data.UnlockPreferenceInstrumentedTest,com.passkeycompass.security.PlatformSecurityInstrumentedTest' -e notAnnotation com.passkeycompass.security.RequiresDisposableCredential -e timeout_msec 120000 com.passkeycompass.debug.test/androidx.test.runner.AndroidJUnitRunner`
- Result: **OK (12 tests) in 51.631s**. Provider denial/non-content URI,
  truncation/readback mismatch, cancellation before access, invalid-size pre-open
  rejection, encrypted CRUD/generation/readiness/preference persistence, secure
  window/session revocation and sensitive clipboard replacement behavior passed.
- No recovery key, phone credential, normal vault data or device security setting was
  accessed or changed by this scope. Previously completed Samsung→vivo recovery and
  Samsung synthetic key-loss evidence remain separate.
- Resume action: rebuild release artifacts with the modern copy, run packaged
  verifier and release negative checks, then record public-release blockers.

### 2026-10-06 — Local release baseline rebuilt after modern wording

**Status:** Completed — local release-preparation scope.

- Release command:
  `./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:assembleDebug :app:assembleRelease :app:bundleRelease :app:lintDebug --max-workers=2 --no-daemon`
  passed in **1m46s**. JVM suites, debug/test/release APKs, unsigned AAB and lint
  passed after the wording changes.
- Packaged verifier:
  `python3 tools/verify_release.py --build-tools "/Users/harshkumar/Library/Android/sdk/build-tools/36.0.0" --bundle app/build/outputs/bundle/release/app-release.aab`
  passed with **131 runtime components** and packaged manifest, offline, backup,
  notices, license and native-alignment checks.
- Expected negative check:
  `python3 tools/verify_release.py --build-tools "/Users/harshkumar/Library/Android/sdk/build-tools/36.0.0" --apk app/build/outputs/apk/release/app-release-unsigned.apk --require-signed --report app/build/reports/unsigned-modern-copy-rejection.json`
  correctly failed with `Signed APK required`; no signed-release claim is made.
- Public release blockers remain external: publisher keystore/signing inputs,
  Play account/listing/data-safety/release decisions, independent security review,
  manual accessibility/device coverage and remaining P11 interruption/OEM/power-loss
  checks.
- Resume action: continue P11 remaining interruption/OEM/durability evidence or obtain
  publisher/reviewer inputs for a signed release candidate.

### 2026-10-06 — P11 Samsung real SAF interruption/recovery passed

**Status:** Completed — current Samsung testOnly SAF interruption/recovery scope.

- Rebuilt the current verification APKs and ran:
  `python3 tools/verify_device_journeys.py --serial R52N918J83P --manual-authentication --only saf`
- Result: **OK (2 tests) in 59.548s**. Real Android picker export cancellation,
  session revocation/no-created-kit behavior, encrypted write/readback, recovery-key
  confirmation, authenticated preview, explicit restore/new generation, fresh
  authentication/reopen and readiness reset passed on Samsung.
- This re-verifies the current source checkpoint after the modern wording changes.
  It does not establish natural LMK, power-loss, cloud-provider, Android-transfer or
  broad OEM behavior.
- Resume action: continue P11 durability/OEM/Android-transfer coverage when targets
  are available; current Samsung SAF interruption scope is complete.

### 2026-10-06 — P11 durability/device-loss phase started

**Status:** In progress.

- The next internal-readiness scope is natural process pressure, reboot/power-loss-
  style interruption, Android backup/device-transfer behavior and broader OEM/provider
  boundaries. Existing Samsung SAF/provider, abrupt process-death and encrypted
  storage evidence remain complete and will not be duplicated unnecessarily.
- Feasible work will be separated into deterministic JVM/instrumentation failure
  injection, controlled process/lifecycle execution and unavailable physical/OEM
  evidence. No power-loss or Android-transfer pass will be inferred from build tests.
- Resume action: inspect backup policy/runtime seams and existing process-death/
  generation failure-injection coverage, then implement/run only missing durable
  boundaries on the available Samsung/emulator targets.

### 2026-10-06 — P11 durability review completed for available scope

**Status:** Completed — deterministic/local and available Samsung scope; external
durability targets remain.

- Reviewed the existing durable-boundary implementation and tests. JVM coverage
  already injects local-write, generation activation, cleanup, readiness metadata,
  restore cancellation and uncertain-activation failures, asserting a readable old
  or new selection, retryable cleanup and truthful UI state.
- Restore ViewModel coverage already exercises background before decryption, prompt
  cancellation, late activation rejection, recreation/rebinding and late decrypted
  snapshot wiping. Existing Samsung process-death and current real SAF tests pass.
- No duplicate production or test code was added for a boundary already covered by
  meaningful failure-injection tests. No natural LMK, power-loss, Android transfer or
  broad OEM/provider pass is inferred from these deterministic tests.
- Resume action: obtain a controlled device/OEM target for natural memory pressure,
  reboot/power-loss-style interruption and Android backup/device-transfer testing;
  until then P11 available internal coverage is complete for this phase.

### 2026-10-06 — P11 Samsung process/lifecycle recheck started

**Status:** Implemented — verification pending.

- Running the existing testOnly process/lifecycle journey on Samsung as the next
  safe available durability check. This is an artificial abrupt-process-death and
  OS-saved task/Bundle restoration check, not a natural LMK or power-loss claim.
- The journey is scoped to the verification package and must not clear or modify
  normal app data.
- Resume action: execute the exact Samsung process command, record the outcome and
  update the P11 checkpoint.

### 2026-10-06 — P11 Samsung process/lifecycle recheck passed

**Status:** Completed — artificial process-death/lifecycle scope.

- Ran:
  `python3 tools/verify_device_journeys.py --serial R52N918J83P --manual-authentication --only process`
- Result: **PASS** for both selected journeys. The intentionally terminated
  preparation probes were followed by successful cold-restart assertions for locked
  state/authentication, draft disposal, scalar/saved-state handling and restore-entry
  task restoration.
- This is artificial abrupt process death with Android OS-saved task/Bundle behavior.
  It does not establish natural LMK, true power loss, Android backup/transfer or broad
  OEM behavior.
- Resume action: obtain a controlled second OEM/device or transfer fixture for the
  remaining P11 durability evidence; do not infer those passes from this run.

### 2026-10-06 — P11 Android backup/transfer policy phase started

**Status:** Implemented — verification pending.

- The next available scope is a non-destructive runtime check of the installed
  package's Android backup flags and declared extraction policy on connected targets.
- This phase may confirm package-policy wiring and target capability, but it cannot
  be recorded as a full Android backup/device-transfer pass without an active backup
  transport or controlled second-device restore fixture.
- Resume action: inspect connected targets/package identity, run the runtime policy
  checks without clearing app data, then record the evidence and limitation.

### 2026-10-06 — P11 Android backup eligibility check passed

**Status:** Completed — non-destructive package-policy scope.

- Connected targets: Samsung `R52N918J83P` and API emulator `emulator-5556`. The
  Samsung Backup Manager was enabled and exposed local/D2D transports; the emulator
  Backup Manager was disabled.
- Ran:
  `adb -s R52N918J83P shell bmgr backupnow --monitor com.passkeycompass.debug`
- Result: `Package com.passkeycompass.debug with result: Backup is not allowed`; the
  command completed successfully without clearing or restoring app data.
- This runtime eligibility result agrees with `android:allowBackup="false"` and the
  cloud/device-transfer exclusions. It is not a full Android transfer/restore pass.
- Resume action: obtain a controlled second-device transfer fixture if runtime
  Android transfer evidence is required; otherwise continue with release-readiness
  and manual device coverage.

### 2026-10-06 — P11 connected-device matrix started

**Status:** In progress.

- The operator reports both targets are connected. This phase will identify the
  attached serials and roles first, then run the complete safe verification matrix
  in one session to avoid repeated device setup.
- Planned scopes are isolated cross-device recovery, process/lifecycle, SAF
  interruption, synthetic key-loss, hardware capability and non-destructive backup
  eligibility. Normal app data must not be cleared or modified.
- Strong-biometric results will be recorded according to actual device capability;
  a device without enrolled `BIOMETRIC_STRONG` cannot produce a biometric pass.
- Resume action: inspect `adb devices -l`, build/install the current verification
  artifacts once, execute each applicable journey and record exact outcomes.

### 2026-10-06 — P11 Samsung→vivo source stage interaction failed

**Status:** Blocked — source-stage harness/device interaction; verification pending.

- Connected targets were confirmed as Samsung `R52N918J83P` source and vivo
  `10BG3917JB00250` receiver. The current device-verification APKs built successfully
  in 9s and the staged controller installed/cleared only the verification packages.
- `python3 tools/verify_cross_device_recovery.py --source R52N918J83P --target 10BG3917JB00250 --phase prepare-source`
  started the source test. After the manual Android lock prompt, the source Activity
  exited because the test could not observe the expected `Your vault` screen.
- The next `source-screen` phase reported: `FAIL: Source fixture failed after stage:
  source-authentication`. The scalar report contained no credential/key material and
  showed no state leak; this is not a recovery or cryptographic result.
- Resume action: retry the source stage with the operator leaving the verification app
  in the foreground after approving the device credential; continue only after the
  controller reports `SOURCE READY`.

### 2026-10-06 — P11 Samsung UI automation service reset pending authorization

**Status:** Blocked — physical USB authorization pending.

- Samsung diagnostics showed the Android UI automation service was already registered,
  causing `UiDevice.getUiAutomation()` to return null and the source test to exit
  after the lock prompt. This is a test-device service state, not an app or recovery
  assertion.
- Rebooted only Samsung `R52N918J83P` to reset the service. After reboot, `adb devices`
  reports Samsung as `unauthorized`; vivo and the emulator remain connected.
- Resume action: unlock Samsung and accept the USB debugging RSA prompt, confirm the
  serial returns `device`, then restart the staged source flow.

### 2026-10-09 — P11 final available testing pass started

- **Status:** In progress.
- **Scope:** Resume from the documented Samsung USB/UI-automation blocker. Inspect attached
  targets, rerun the available non-destructive Android verification scopes and native/release
  checks, and record exact execution results. Do not clear normal app data or infer unavailable
  biometric/OEM/power-loss evidence.
- **Last verified checkpoint:** Samsung provider/SAF/process checks, Samsung→vivo recovery,
  synthetic key-loss, Android backup eligibility, P14 guidance checks, 154 JVM tests and the
  local unsigned release verifier are documented above.
- **Resume action:** inspect `adb devices -l`; if Samsung is authorized, run the pending
  verification journeys and then the final native/artifact checks. If authorization remains
  unavailable, complete all local checks and record the physical blocker without claiming a
  device pass.

### 2026-10-09 — P11 available local checks completed; Android host execution blocked

- **Status:** Completed — available local verification scope; Android device/toolchain scope
  remains blocked in this sandbox.
- **Implementation:** Fixed the root web prototype's only targeted source-formatting issue in
  `src/main.tsx` (consistent double-quoted module and DOM-element strings). No Android,
  cryptographic, recovery, or device-verification source changed.
- **Verification passed:**
  - `pnpm install --frozen-lockfile` completed after the copied install was missing the
    platform-specific Rolldown optional binding; the offline attempt was blocked by missing
    cached registry metadata.
  - `./node_modules/.bin/tsc --noEmit` passed.
  - `./node_modules/.bin/vite build --outDir /tmp/passkey-compass-final-build-2` passed.
  - `./node_modules/.bin/oxfmt --check src` passed.
  - `python3 -m unittest discover -s tools -p 'test_*.py'` passed: **6 tests**, zero failures.
  - `python3 -m py_compile tools/verify_release.py tools/verify_device_journeys.py
    tools/verify_cross_device_recovery.py tools/test_verify_cross_device_recovery.py` passed.
  - All three verifier `--help` commands passed.
- **Android execution boundary:** `./gradlew :domain:test :core:test :data:testDebugUnitTest
  :app:testDebugUnitTest --no-daemon` stopped before Gradle because `JAVA_HOME` is unset and
  no `java` executable exists. `adb devices -l` also cannot run because `adb` is absent. The
  Android release verifier cannot be rerun without the installed Android build-tools; prior
  device/build/artifact results remain historical evidence recorded above, not new execution.
- **Remaining/blockers:** Samsung UI-automation/USB authorization recovery, natural LMK,
  power-loss/device-transfer, strong-biometric invalidation, manual accessibility, broader
  OEM/provider coverage, independent review and signed/publisher release inputs remain open.
- **Resume action:** use the host environment containing JDK 17, Android SDK Platform 37,
  Build-Tools 36.0.0, `adb` and authorized targets; run the pending physical checks and
  release command from `RELEASE_PREPARATION.md`, then append fresh results here.

### 2026-10-09 — Native verification resumed with a sandbox JDK

- **Status:** In progress.
- The host bridge can list/fetch files, but cannot execute host commands or access attached
  phones. Host toolchains are macOS binaries; copying them does not provide Linux execution.
- Downloaded/extracted Linux ARM64 Temurin JDK 17 into `/tmp/omnirush/passkey-jdk17`.
  The initial download timed out at 120 seconds; resuming completed successfully, and
  `/tmp/omnirush/passkey-jdk17/bin/java -version` reports **17.0.20.1+1**.
- This supersedes the missing-Java blocker above for subsequent commands. SDK/Gradle
  dependencies still need verification. No native tests or physical device tests have
  passed in this session yet.
- **Resume action:** run the actual Gradle checks with this temporary JDK and provision
  only the additional build dependencies required by their result.

### 2026-10-09 — Native JVM/data verification completed; app AAPT2 boundary recorded

- **Status:** Completed — available JVM/data scope; Android app/device/release scope remains
  blocked by the sandbox toolchain/architecture.
- **Toolchain:** Temporary Linux ARM64 Temurin JDKs were used only under `/tmp`:
  JDK 17 for project compatibility and JDK 25 for the generated Gradle daemon requirement.
  Gradle 9.6.0 downloaded successfully through the project wrapper. The project files and
  machine-specific `local.properties` were not changed.
- **Passed, with tests actually rerun:**

  ```sh
  env JAVA_HOME=/tmp/omnirush/passkey-jdk25 \
    PATH=/tmp/omnirush/passkey-jdk25/bin:/tmp/omnirush/passkey-jdk17/bin:$PATH \
    ./gradlew :domain:test :core:test :data:testDebugUnitTest --rerun-tasks --no-daemon \
    -Dorg.gradle.java.installations.paths=/tmp/omnirush/passkey-jdk17,/tmp/omnirush/passkey-jdk25 \
    -Pandroid.injected.sdk.dir=/Users/harshkumar/Library/Android/sdk
  ```

  Result: **BUILD SUCCESSFUL in 39s**, 23 tasks executed. Domain, core and data JVM test
  tasks completed without failures; existing suite totals are domain 9, core 18 and data 74.
  The Android SDK platform/build-tools metadata was sufficient for the data library test.
- **App boundary:** The same compatible invocation for
  `:app:testDebugUnitTest --rerun-tasks` reached Android resource processing but failed when
  the cached Linux x86_64 AAPT2 daemon was launched on this Linux ARM64 sandbox:
  `rosetta error: failed to open elf at /lib64/ld-linux-x86-64.so.2`. This is an execution
  architecture/toolchain limitation; no app test result or release build pass is claimed.
  Gradle also warned that Android Platform-Tools were unavailable, so no instrumentation
  device execution is possible here.
- **Remaining/blockers:** App JVM tests, Android app/resource compilation, release APK/AAB,
  lint, instrumentation, `adb` device journeys and physical/OEM evidence still require the
  user host’s compatible toolchain or an ARM64-compatible Android SDK/AAPT2 setup. Prior
  successful app/device/release results remain historical evidence above.
- **Resume action:** On the user host, run the full command from `RELEASE_PREPARATION.md`
  with the installed JDK 17/Android SDK, then rerun Samsung/device-verification journeys after
  USB authorization is restored.

### 2026-10-09 — P11 app/release/device verification pass started

- **Status:** In progress.
- **Scope:** Execute the app JVM tests, debug/release APK/AAB, lint and packaged verifier
  using the available temporary JDK/SDK setup. Attempt the documented device-verification
  entry point without changing normal app data or claiming physical evidence from an absent
  device bridge.
- **Previous checkpoint:** Domain/core/data JVM tests passed after rerunning 101 tests in the
  sandbox. The app task previously stopped at an incompatible AAPT2 binary before tests ran.
- **Resume action:** Run the app/release command with `--continue` so all independent task
  failures are visible, then check `adb devices -l` and update this phase with exact results.

### 2026-10-09 — P11 app/release/device verification blocked at sandbox toolchain boundary

- **Status:** Blocked — sandbox architecture/toolchain; no production defect established.
- **Native command attempted:**

  ```sh
  env JAVA_HOME=/tmp/omnirush/passkey-jdk25 \
    PATH=/tmp/omnirush/passkey-jdk25/bin:/tmp/omnirush/passkey-jdk17/bin:$PATH \
    ./gradlew :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:assembleDebug \
    :app:assembleRelease :app:bundleRelease :app:lintDebug --rerun-tasks --continue --no-daemon \
    -Dorg.gradle.java.installations.paths=/tmp/omnirush/passkey-jdk17,/tmp/omnirush/passkey-jdk25 \
    -Pandroid.injected.sdk.dir=/Users/harshkumar/Library/Android/sdk
  ```

- **Observed:** Gradle reached app Kotlin compilation, release inventory generation and
  multiple packaging tasks. Inventory generation reported **131 components / zero license
  metadata gaps**. App debug/androidTest/release resource tasks failed when the cached
  `aapt2-9.4.1-15978811-linux` x86_64 executable was launched on the ARM64 sandbox:
  `rosetta error: failed to open elf at /lib64/ld-linux-x86-64.so.2`. The daemon then
  disappeared while lint tasks were continuing. No app JVM test, APK/AAB, lint or new
  packaged-verifier pass is claimed from this invocation.
- **Device attempts:** `adb devices -l` failed with `adb: command not found`.
  `verify_device_journeys.py --serial R52N918J83P --manual-authentication --only all`
  and the staged cross-device `prepare-source` both stopped before installation because
  `/home/omnirush/Library/Android/sdk/platform-tools/adb` is absent. No device, package,
  key, credential or normal-app data was accessed.
- **Remaining/blockers:** Run app JVM/release/lint/verifier checks on the user host or with
  an ARM64-compatible Android SDK/AAPT2. Physical Samsung UI-automation recovery, device
  verification, manual accessibility, strong-biometric/OEM/durability evidence and external
  release gates remain open.
- **Resume action:** On the user host, run the full command in
  `docs/RELEASE_PREPARATION.md`, then run the Samsung/device-verification commands after
  USB authorization is restored. Preserve prior passing evidence and append fresh reports.

### 2026-10-09 — P15 release-readiness/security handoff started

- **Status:** In progress.
- **Scope:** Review the existing release-preparation and security-evidence handoff, verify
  available local reports/artifacts and identify the exact external inputs required for a
  release candidate. Preserve P11's unresolved device/OEM evidence separately.
- **Available baseline:** Local unsigned release preparation, dependency/license inventory,
  packaged-policy checks, JVM/data tests and prior selected-device evidence are recorded above.
  Production signing, independent assessment, Play submission and several device/OEM gates
  are not yet available in this environment.
- **Resume action:** Read `docs/SECURITY_EVIDENCE.md`, inspect the current verifier report and
  release inputs, run only reproducible local checks, then record the P15 handoff status.

### 2026-10-09 — P15 local release-readiness/security handoff audited

- **Status:** Completed — local handoff audit; external release gates remain blocked.
- **Evidence reviewed:** `docs/SECURITY_EVIDENCE.md`, `docs/RELEASE_PREPARATION.md`, the
  release verifier source and the current Android artifact directories. The handoff clearly
  separates implementation evidence from independent audit/MASVS certification, signed
  runtime evidence, Play approval and external provider/device-transfer claims.
- **Local checks passed:** Python transfer-boundary tests **6/6**, verifier Python syntax
  compilation and `verify_release.py --help`. Existing unsigned APK/AAB files are present but
  dated from the prior successful build checkpoint; they are not treated as fresh artifacts
  from the blocked app build.
- **Verifier boundary:** Running
  `python3 tools/verify_release.py --build-tools /Users/harshkumar/Library/Android/sdk/build-tools/36.0.0 --apk app/build/outputs/apk/release/app-release-unsigned.apk --bundle app/build/outputs/bundle/release/app-release.aab --report /tmp/omnirush/release-p15-audit.json`
  stopped with `Exec format error` because the fetched macOS `aapt2` cannot execute in the
  Linux sandbox. No new packaged-verifier report is claimed; the historical successful report
  and hashes remain documented in earlier checkpoints.
- **External blockers:** Independent security assessment of the custom container/key hierarchy
  and durability protocol; production keystore/signing inputs; final vulnerability review;
  legal/privacy/support URLs; Play Data safety/listing/testing decisions; signed delivery APK
  checks; and unresolved P11 strong-biometric, OEM, accessibility and transfer evidence.
- **Resume action:** On the user host, complete the release command and packaged verifier from
  `docs/RELEASE_PREPARATION.md`, sign only through the protected publisher environment, give the
  exact source/artifact identities to an independent reviewer, and record findings/retests
  before making any public-release claim.

### 2026-10-09 — P11 connected-device verification retry started

- **Status:** In progress.
- **Scope:** User reports connected devices. Retry authorized-device discovery and the existing
  isolated verification matrix: Samsung/vivo cross-device recovery where both roles are present,
  SAF/process journeys, synthetic key-loss and hardware capability checks. Run only the
  testOnly verification package for device journeys; preserve normal app data and keep recovery
  keys/credentials on the devices.
- **Previous blockers:** This sandbox previously lacked `adb`; Samsung UI automation/USB
  authorization and the app/release AAPT2 boundary remain documented separately.
- **Resume action:** Run `adb devices -l`, verify the current verification APKs, then select
  only applicable device commands and record each result immediately.

### 2026-10-09 — P11 connected devices unavailable to the execution sandbox

- **Status:** Blocked — device bridge boundary; no device test result inferred.
- `adb devices -l` from the Android project failed with `/usr/bin/bash: adb: command not
  found`.
- The host bridge confirmed the user’s `~/Library/Android/sdk/platform-tools/adb` exists, but
  fetching it into this sandbox showed a macOS universal Mach-O binary. Direct execution failed
  with `Exec format error`; the sandbox cannot execute host commands or access the host USB
  transports. Connected phones on the user machine therefore cannot be driven from this session.
- No APK was installed, no verification package was cleared, and no device data, credentials,
  recovery keys or normal-app data was accessed. Previously recorded Samsung/vivo results remain
  unchanged and are not reclassified.
- **Resume action on the user host:** from `passkey-compass-android/`, run the already-built
  verification flow with macOS `adb`: `adb devices -l`, then
  `python3 tools/verify_device_journeys.py --serial <device> --manual-authentication --only all`.
  For the two-device scope, use the staged `verify_cross_device_recovery.py` phases with the
  authorized source/receiver serials. Run the release command and packaged verifier from
  `docs/RELEASE_PREPARATION.md` on that same host.

### 2026-10-09 — P11 device bridge recheck remains unavailable

- **Status:** Blocked — sandbox cannot execute the user-host device bridge.
- A fresh `adb devices -l` still returns `/usr/bin/bash: adb: command not found` in this
  session. The fetched user-host binary is present and is a macOS universal Mach-O executable;
  this Linux sandbox cannot execute it. No device serials or authorization state are visible
  here, and no device test was started.
- **Resume action:** Run `adb devices -l` in the user’s Mac Terminal. Once serials show
  `device`, run the documented verification commands from that same Terminal; no project code
  change is required for this bridge issue.

### 2026-10-09 — Host ADB server discovered; device access restored

- **Status:** Completed — discovery and actual remote-device command execution. Earlier
  statements that device access was impossible from this sandbox are superseded.
- The sandbox has no USB mount, and macOS executables cannot run here. However, the
  existing Mac ADB server at `host.docker.internal:5037` is reachable. A framed
  `host:devices-l` request returned both Samsung SM-P615 and vivo V2545 as `device`;
  a transport-selected shell request returned Samsung's model successfully.
- Temporary `/tmp/omnirush/adb-host-proxy.py` implements the controller's needed ADB
  operations over that server. Device shell exit status and APK transfer/install worked.
  Its first instrumented run was interrupted by a 15-second socket timeout; removing
  that timeout allowed the outer controller's bounded execution to finish. This first
  interrupted run is not a device pass. A maintained native-client setup is next.

### 2026-10-09 — Samsung/vivo physical verification through the restored bridge

- **Status:** Completed for the following executed scopes; cross-device retry unresolved.
- Commands from `passkey-compass-android/` used the existing verification APKs and
  `python3 tools/verify_device_journeys.py --adb /tmp/omnirush/adb-host-proxy.py
  --serial <selected-device> --manual-authentication --only <scope>`.
  APKs were installed with `-r -t`; no fresh APK build is claimed.
- **Samsung SAF:** `--only all` ran two cases in 158.811s: cancellation passed;
  export/restore timed out at `VerificationRecoveryJourneyTest.kt:374` waiting for
  `Vault restored`. Direct focused instrumentation selecting
  `VerificationRecoveryJourneyTest#realSafExportVerifyAndRestore` then passed
  **OK (1 test), 49.65s**. Both cases pass across recorded runs, not one green run.
  The timeout alone does not establish missed operator input or its underlying cause.
- **Samsung process:** `--only process` passed foreground and background actual abrupt
  death/locked restart checks, with same OS-saved task restoration in the background
  case. Fresh-authenticated cold-reopen JUnit checks passed in **7.52s / 6.659s**.
  Intentionally killed preparations are not passing JUnit cases or natural LMK evidence.
- **Samsung key-loss:** `--only key-loss` passed **OK (1 test), 9.378s**.
  `--only hardware` reported secure device/credential status 0/strong-biometric status
  12 and stopped before biometric execution; no Samsung biometric pass is claimed.
- **vivo SAF/process:** `--only all` passed both SAF cases (**68.575s**), both abrupt
  death/locked-restart checks, same OS-saved background task restoration, and separate
  fresh-authenticated cold-reopen checks (**5.602s / 5.991s**).
- **vivo hardware:** `--only hardware` reported strong-biometric status 0 and passed
  **OK (2 tests), 32.428s**: missing owned-key fail-closed behavior plus strong-biometric
  preference change/unlock and one-off credential fallback with the vault key preserved.
  The fixture reported `key_inside_secure_hardware=true`. Enrollment invalidation is
  separate and was not executed.
- **Cross-device retry:** `verify_cross_device_recovery.py --adb /tmp/omnirush/adb-host-proxy.py
  --source <samsung> --target <vivo> --phase prepare-source`, then `source-screen`, failed
  twice after `source-authentication`. No transfer or receiver test occurred. Scalar
  readback showed `cross_failure_stage=none`, `cross_failure_screen=none`, captures 0
  and no active Activity. Earlier commentary attributing this to an unapproved prompt
  was unsupported: the stage also covers later UI readiness. Capture actual JUnit
  failure before retrying. Normal app data remains outside the fixture.

### 2026-10-09 — P11 physical matrix executed through the restored host ADB server

- **Status:** Implemented — physical verification substantially complete; one vivo lifecycle
  case and build/release environment remain unresolved.
- **Bridge:** The sandbox reached the Mac ADB server at `host.docker.internal:5037`. Temporary
  `/tmp/omnirush/adb-host-proxy.py` provided device selection, shell exit status, sync APK
  transfer, and stdin writes. Both physical serials reported `device`; normal app data was
  not cleared. The proxy's first 15-second socket timeout was corrected before final runs.
- **Isolated Samsung verification:** Existing deviceVerification APKs installed successfully.
  SAF cancellation passed and the focused real SAF export/verify/restore passed **OK (1 test),
  49.65s**. Process/lifecycle passed foreground and background abrupt-death cold restarts,
  same-task OS-Bundle restoration and fresh-authenticated reopen (**7.52s / 6.659s** cold
  JUnit cases). Synthetic key-loss passed **OK (1 test), 9.378s**. Hardware capability
  returned `device_secure=true, credential_status=0, strong_biometric_status=12`; no Samsung
  strong-biometric pass was claimed.
- **Isolated vivo verification:** SAF passed **OK (2 tests), 68.575s**. Foreground/background
  abrupt-death, locked restart, same-task Bundle restoration and fresh-authenticated reopen
  passed (**5.602s / 5.991s**). Hardware returned strong-biometric status 0 and passed **OK
  (2 tests), 32.428s**, including credential fallback/key preservation and owned-key loss.
- **Cross-device recovery:** Samsung source JUnit passed **OK (1 test), 138.686s** after
  direct execution. Encrypted backup bytes/public receipt were transferred to vivo through
  the proxy; no recovery key or credential reached the host. Vivo receiver JUnit passed
  **OK (1 test), 340.53s**, including unrelated-key rejection, authenticated preview, fresh
  target key/restore, authenticated reopen, three-record comparison and readiness reset.
  `finish-target` returned `PASS: two-device key-separated recovery, fresh target key and
  authenticated reopen`; final source/receiver cleanup had already completed in that pass.
  A later cleanup retry correctly found the already-cleaned source boundary and is not a
  recovery failure.
- **Physical default instrumentation:** Samsung debug/test APKs installed and the default
  non-disposable suite passed **OK (21 tests), 65.666s**. Vivo ran the same 21-case suite:
  **19 passed, 2 failed**. The two failures were `secureWindowAndActivityStopRevokeOwnedSession`
  (initial run; focused clean retry passed) and
  `stoppedActivityCancelsPromptAndClosesLateSuccess`, which still timed out while
  `ActivityScenario.close()` waited for the stopped Activity. Storage, Keystore, clipboard,
  guidance, practice and the remaining lifecycle cases passed. This is an OEM/test-lifecycle
  boundary requiring a focused follow-up; no production behavior was changed.
- **Remaining:** Fresh app/release/lint/verifier execution is still blocked by the sandbox's
  x86_64 AAPT2 versus ARM64 environment. Samsung strong-biometric enrollment/invalidation,
  natural LMK/power-loss/device-transfer, manual TalkBack/full IME/layout review, independent
  security review and signed/Play inputs remain separate gates.
- **Resume action:** Reproduce the single vivo stopped-Activity timeout in isolation after a
  clean device state, then run the release command/verifier on the compatible macOS build host.

### 2026-10-09 — P11 vivo lifecycle retry after clean reboot

- **Status:** Implemented — focused retry passed; full-suite ordering/OEM timeout remains.
- Rebooted only the vivo device without clearing app data. The focused
  `PlatformSecurityInstrumentedTest#stoppedActivityCancelsPromptAndClosesLateSuccess`
  then passed **OK (1 test), 33.019s**.
- The subsequent complete physical default suite still returned **20/21**: the same
  stopped-Activity case timed out during `ActivityScenario.close()` after its assertions,
  while the other 20 cases passed. This preserves the distinction between a passing
  isolated retry and a failing full-suite execution; no production code or test assertion
  was changed.
- Samsung disconnected after the physical runs; vivo remained authorized. A temporary
  `/data/local/tmp` bridge probe on Samsung was scheduled for cleanup but could not be
  rechecked after that disconnect; it contained no app credential or recovery material.
- **Resume action:** treat the vivo full-suite timeout as the remaining device/OEM test
  issue, keep the isolated focused pass, and run the fresh release/build verifier on a
  compatible host.

### 2026-10-09 — P16 navigation, recovery-key and provider UX fixes started

- **Status:** In progress.
- **Requested scope:** Keep bottom navigation labels visible after selecting Recovery,
  Passkeys or Settings; offer an explicit recovery-key copy action; explain the supported
  backup destinations and provider trust boundary.
- **Implementation plan:** Force `NavigationBarItem` labels to remain visible and give icons
  meaningful content descriptions. Route recovery-key copying through the existing
  ownership-aware sensitive clipboard with its one-minute best-effort clear. Keep Android's
  system `ACTION_CREATE_DOCUMENT`/`ACTION_OPEN_DOCUMENT` provider model rather than adding
  Google Drive/OneDrive SDKs or network accounts; explain that installed providers and USB
  storage can appear in the system picker and receive only encrypted `.pcbak` bytes.
- **Resume action:** Run source formatting/type checks, Android compilation where the current
  AAPT2 environment permits, and the existing relevant tests.

### 2026-10-09 — P16 navigation, recovery-key and provider UX fixes verified at source/JVM level

- **Status:** Implemented — source/JVM verification passed; Android test-resource/package
  verification remains blocked by the known sandbox AAPT2 architecture.
- **Changes:**
  - `NavigationBarItem(alwaysShowLabel = true)` now keeps Vault, Recovery, Passkeys and
    Settings labels visible. Bottom-nav icons also expose their tab labels to accessibility.
  - Recovery key display now has an explicit **Copy recovery key** action. It uses the existing
    ownership-aware sensitive clipboard and clears its owned clip after about 60 seconds when
    possible. The screen warns that clipboard history/sync can expose the key.
  - Recovery guidance now explains that Android's system picker may offer installed Google
    Drive, OneDrive, USB storage and other document providers. No vendor SDK/account/network
    integration was added; only encrypted `.pcbak` bytes are handed to the selected provider.
- **Verification passed:** `./node_modules/.bin/oxfmt --check src`, root `tsc --noEmit`,
  Python syntax checks and transfer-boundary tests **6/6**. `:app:compileDebugKotlin`
  passed with the Android source changes.
- **Packaging boundary:** `:app:compileDebugAndroidTestKotlin` reached resource processing
  but failed before test compilation because cached Linux x86_64 AAPT2 cannot run on this
  ARM64 sandbox (`rosetta error: failed to open elf at /lib64/ld-linux-x86-64.so.2`).
  No APK/release/lint pass is claimed from this source change in the sandbox.
- **Resume action:** Build/package on the compatible Mac Android toolchain, manually verify
  the four persistent labels, copy-warning behavior and installed SAF providers, then rerun
  the relevant UI/instrumentation suite.

### 2026-10-09 — P16 Samsung update started; AAPT2 compatibility wrapper available

- **Status:** In progress — requested installation of the latest UX changes on Samsung.
- Samsung is authorized through `/tmp/omnirush/adb-host-proxy.py`; the existing debug APK
  is dated 2026-10-06 and does not contain P16. Do not install that stale output as an update.
- Provisioned temporary QEMU x86_64 plus extracted Debian amd64 runtime libraries under
  `/tmp/omnirush`; the existing Maven AAPT2 now runs through
  `/tmp/omnirush/aapt2-arm64-wrapper version` and reports `2.20-15978811`.
- Initial `:app:assembleDebug --rerun-tasks` used
  `-Dandroid.aapt2FromMavenOverride=/tmp/omnirush/aapt2-arm64-wrapper`, which did not select
  the override. Resource processing still launched the unwrapped AAPT2, and the daemon
  disappeared. No new APK or installation pass is claimed from that invocation.
- **Resume action:** use the AGP project property (`-Pandroid.aapt2FromMavenOverride=...`)
  and bounded worker/memory settings, verify the fresh APK and compatible signature, then
  install with `-r` and launch on Samsung. Preserve installed app data.

### 2026-10-09 — P16 fresh APK built; Samsung Secure Folder signature conflict

- **Status:** Implemented — APK build passed; installation blocked by an old debug package
  in Samsung Secure Folder.
- `:app:assembleDebug` passed with one worker, in-process Kotlin compilation and the
  temporary QEMU/AAPT2 wrapper. The output is a fresh debug APK containing the P16 changes.
- Installing with `-r -t` failed with
  `INSTALL_FAILED_UPDATE_INCOMPATIBLE`: the existing `com.passkeycompass.debug` package is
  signed with the Mac debug key while the sandbox build uses a different temporary debug key.
  The package is listed as uninstalled for user 0 but remains installed for Samsung's
  Secure Folder user 150. The normal `com.passkeycompass` production package was not touched.
- Attempts used `pm uninstall -k` for the debug and debug-test package only; the Secure Folder
  signature owner remains because the shell cannot administer user 150.
- **Resume action:** uninstall only the old `Passkey Compass debug`/debug test app from
  Samsung Secure Folder through the phone UI, then install the fresh APK with the proxy and
  launch `com.passkeycompass.debug`. Do not uninstall the normal Passkey Compass package.

### 2026-10-09 — P16 preview APK installed and launched on Samsung

- **Status:** Completed — fresh preview installation and launch; in-place debug update remains
  blocked by Secure Folder's old signing key.
- `:app:assembleDebug` passed in **43s** using the temporary ARM64-compatible AAPT2 wrapper
  and `-PcompassDebugSuffix=.preview`. The build was reverted to its normal `.debug` suffix
  after producing the preview APK; no persistent package-configuration change remains.
- The fresh APK installed successfully on Samsung as `com.passkeycompass.preview` and
  launched with `am start -W`; status was `ok`, version `0.1.0-foundation-debug`.
- The existing `com.passkeycompass.debug` Secure Folder package was not removed or overwritten;
  the normal `com.passkeycompass` package/data were not touched. The preview package has fresh
  app state and is available for manual setup/navigation/recovery-key-copy inspection.
- **Resume action:** Manually inspect the persistent bottom labels and recovery-key copy warning
  in `com.passkeycompass.preview`. Remove the preview package afterward if desired; use the
  Secure Folder UI to remove the old debug package before attempting an in-place `.debug` update.

### 2026-10-09 — P16 follow-up started: hover labels and destination panel

- **Status:** In progress.
- User reports that bottom-menu labels still disappear during hover and requests a modern
  interaction effect plus a choice panel before the phone-storage picker.
- Scope: a stable, shared bottom bar with permanently rendered labels, explicit readable
  colors and animated hover/focus/press feedback; a destination panel explaining device,
  cloud-provider and USB selection before launching Android's document picker.
- Inspection found a separate Scaffold/bottom bar inside every animated NavHost destination.
  Move the shell outside those transitions so navigation does not fade the bar itself.
- Correction to the old header: the QEMU/AAPT2 wrapper already resolved debug packaging,
  and `com.passkeycompass.preview` was installed/launched in the preceding entry. The
  Secure Folder `.debug` signature conflict remains a separate installation constraint.
- Required checks: native compilation/build, focused Compose interaction/large-text/panel
  regression checks where device access permits, and the affected recovery picker fixtures.
  Record instrumentation compilation separately from actual execution.
- **Resume action:** implement the shared bar and pre-picker panel, then run focused checks.

### 2026-10-09 — P16 follow-up implemented and preview installed

- **Status:** Implemented — source, instrumentation compilation, build and Samsung preview
  installation passed; manual hover/pointer and full authenticated UI inspection remain.
- Replaced the per-destination `NavigationBar` instances with one shared `CompassBottomBar`
  outside the `NavHost` transition. Vault, Recovery, Passkeys and Settings labels are always
  composed; selection, hover, focus and press use stable readable colors, a rounded surface,
  ripple feedback, a pointer hand icon and a small icon lift/scale animation. The text itself
  does not fade or scale during interaction.
- Added a Recovery `ModalBottomSheet` titled **Choose a backup location** before the Android
  document picker. It explains device folders, cloud providers and USB/other locations, and
  explains how to switch away from phone storage when Android opens its last-used location.
  The actual provider selection remains Android's system picker; only encrypted `.pcbak` bytes
  leave the app.
- Updated the physical/device-verification recovery journeys to click **Open Android picker**
  after the new panel appears.
- Verification from `passkey-compass-android/` (JDK 25 plus temporary compatible AAPT2):
  `:app:compileDebugKotlin` passed in 48s; `:app:compileDebugAndroidTestKotlin` passed in
  41s; `:app:compileDeviceVerificationAndroidTestKotlin -PcompassTestBuildType=deviceVerification`
  passed in 1m02s with one existing deprecation warning; `:app:assembleDebug`
  with `-PcompassDebugSuffix=.preview` passed in 41s.
- A first rerun of `:app:compileDebugAndroidTestKotlin` failed because the new test used
  the composable's trailing-lambda position for a non-final callback parameter; the test was
  corrected to use `onTabSelected = { ... }`, and the same compile then passed in 23s.
- The temporary `.preview` build was reverted to the normal `.debug` configuration after
  packaging. The APK installed with `-r -t` and launched successfully on Samsung as
  `com.passkeycompass.preview`, version `0.1.0-foundation-debug`. The normal
  `com.passkeycompass` package/data and the old Secure Folder `.debug` package were not touched.
- Samsung manual UI readback passed through the host-ADB bridge: the Recovery screen exposed
  all four bottom labels (`Vault`, `Recovery`, `Passkeys`, `Settings`) at the same time, and
  tapping **Make a new recovery kit** exposed the **Choose a backup location** sheet with
  device, cloud and USB guidance plus **Open Android picker** and **Not now** actions. Tapping
  **Not now** returned to Recovery without opening storage.
- **Remaining:** A physical mouse/stylus hover pass was not available through the ADB touch
  bridge; the hover/focus/press state implementation is compiled and the touch UI is verified.
- **Resume action:** If a pointer is available, inspect the hover lift/background effect; remove
  the temporary preview package if it is no longer needed.

### 2026-10-09 — P16 clipboard reliability fix implemented

- **Status:** Implemented — source/unit/instrumentation compilation and preview packaging passed;
  latest Samsung installation is blocked by device disconnection.
- Root cause: `MainActivity.onStop()` and authenticated navigation disposal cleared the owned
  clipboard as soon as the user left Passkey Compass. This made the recovery key disappear
  before it could be pasted into another app.
- Removed those immediate clears. The sensitive clip remains pasteable while switching apps,
  then the ownership-aware timer clears recovery keys after approximately 5 minutes and normal
  password clips after approximately 60 seconds; Activity destruction remains a cleanup boundary.
  The app never clears a replacement clip it does not own.
- `SensitiveClipboard.copySensitive()` now verifies the platform accepted exactly one matching
  text item and returns a Boolean. Recovery keys use a five-minute bounded copy window, can be
  copied again while displayed, and have a **Clear copied key now** action. Recovery UI reports
  **Copy failed — try again** with a manual fallback note when verification fails.
- Added an instrumentation regression covering pasteability after Activity stop. The existing
  sensitive-clip clearing/replacement test remains in place.
- Verification passed from `passkey-compass-android/`: `:app:testDebugUnitTest` plus
  `:app:compileDebugAndroidTestKotlin` completed successfully in 41s. The updated
  `:app:assembleDebug -PcompassDebugSuffix=.preview` passed in 37s; the build configuration
  was restored to `.debug` afterward.
- The latest preview install could not run because Samsung `R52N918J83P` disappeared from the
  host ADB server. The previous preview touch UI readback passed; this clipboard build still
  needs a real cross-app paste check after reconnection.
- **Resume action:** Reconnect Samsung, install the preview APK, copy the recovery key, switch
  to a text/note field in another app, paste within five minutes, and record the result.

### 2026-10-09 — P17 secure erase and modern UI reduction started

- **Status:** In progress.
- Requested scope: verify current storage/recovery behavior, add the necessary secure local-vault
  erase action, reduce text-heavy presentation, improve icon hierarchy and lock-screen sizing,
  and retain modern accessibility/provider/security principles.
- Required constraints: erase only local app-owned vault state after fresh authentication and
  explicit confirmation; never erase external `.pcbak` files; preserve fail-closed behavior;
  do not add cloud sync, broad storage access, or plaintext export.
- Inspection targets: `VaultGenerationStorage`/`VaultCleanup`, authentication callbacks,
  Settings, Recovery, Locked/UnlockSetup screens, shared components and theme dimensions.
- **Resume action:** implement the verified erase boundary and concise UI pass, then run the
  native tests/build and update this log with exact results.

### 2026-10-09 — P17 secure erase and modern UI reduction implemented

- **Status:** Implemented — data/app unit tests, Android test compilation, device-verification
  test compilation and preview packaging passed; Samsung installation is pending reconnection.
- Added `VaultEraseController` for the app-owned local storage boundary. It requires the caller
  to perform fresh device authentication first, deletes Passkey Compass Keystore aliases before
  local vault files, removes active/retained generations, selector temporaries, legacy markers
  and local unlock settings, and preserves external `.pcbak` files/unrelated root files.
- Added `AuthenticationViewModel.authenticateForErase()` and `DeviceAuthenticator.Operation.ERASE`.
  The freshly authenticated session is closed before the erase runs on `Dispatchers.IO`; success
  returns to first-run setup, while a partial/error result fails closed into recovery-required.
- Settings now includes a danger-zone **Erase local vault** card with explicit irreversible
  confirmation, external-backup warning, fresh authentication and failure feedback.
- Reduced text density across Welcome, unlock setup, locked, recovery-required, Recovery and
  Settings screens. Replaced ambiguous vault/add/recovery icon choices where appropriate,
  increased the lock presentation to an 88dp tile with a 44dp lock icon, and retained 48dp+
  controls, headings, scrolling and large-text behavior.
- Added `VaultEraseTest` and an authentication ViewModel regression for fresh-auth erase.
- Verification passed from `passkey-compass-android/` with the temporary compatible AAPT2:
  `:data:testDebugUnitTest :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin` passed
  in 1m06s; `:app:compileDeviceVerificationAndroidTestKotlin -PcompassTestBuildType=deviceVerification`
  passed in 3m03s with one existing deprecation warning; preview `:app:assembleDebug
  -PcompassDebugSuffix=.preview` passed in 35s. A later data/app unit-test rerun passed in 31s.
- One combined invocation initially failed during task selection because the
  `deviceVerification` test-build-type property removes the `testDebugUnitTest` task from
  that invocation. The commands were split by variant and then passed. An initial erase-flow
  compile also caught and corrected an invalid lambda return label.
- Samsung was not available in the host ADB server for the latest install. The preview APK is
  ready; physical erase/paste/UI verification remains pending device reconnection.
- Final post-correction reruns passed: `:app:testDebugUnitTest` plus
  `:app:compileDebugAndroidTestKotlin` in 21s, `:app:compileDeviceVerificationAndroidTestKotlin
  -PcompassTestBuildType=deviceVerification` in 35s with the same existing deprecation warning,
  and the complete preview `:app:assembleDebug -PcompassDebugSuffix=.preview` in 23s. The
  build configuration is restored to the normal `.debug` suffix.
- Samsung `R52N918J83P` reconnected through the host ADB bridge. The latest preview APK
  installed with `-r -t` and launched successfully as `com.passkeycompass.preview`, version
  `0.1.0-foundation-debug`. The normal production package/data were not touched.
- **Resume action:** Reconnect Samsung, install `com.passkeycompass.preview`, verify the concise
  lock/recovery/settings hierarchy, authenticate the erase dialog, confirm local reset returns
  to Welcome, and verify an external `.pcbak` remains untouched.

### 2026-10-10 — P17 device verification resumed; ADB connectivity diagnosis started

- **Status:** In progress.
- User reports the Samsung tablet is connected and requested diagnosis before continuing
  verification. The latest prior entry confirms the P17 preview installed/launched;
  physical erase/paste assertions remain pending.
- This session starts with an empty `/tmp/omnirush`, no local `adb`, and no retained
  proxy/JDK/AAPT2 compatibility tools from yesterday. A framed `host:devices-l` request
  to `host.docker.internal:5037` did not connect. Explicit IPv4 checks of the resolved
  host address, container gateway and loopback returned connection refused; the host
  IPv6 route was unavailable. This does not establish that the tablet is disconnected.
- **Resume action:** inspect the available host bridge/network and ADB access mechanisms;
  restore a supported connection if possible, then query device authorization/package
  state before starting P16/P17 checks. No device test or app-data change has occurred.

### 2026-10-10 — Host ADB reachable; Samsung connection confirmed

- **Status:** Completed — connection diagnosis/device discovery only.
- The next explicit IPv4 probe to the same host ADB endpoint succeeded. A framed
  `host:devices-l` request returned `OKAY` and Samsung SM-P615 in authorized `device`
  state over USB. No vivo was listed in this response.
- The host file bridge separately confirmed the Mac SDK `platform-tools/adb` exists.
  Local USB is not exposed to this Linux sandbox; the supported working path is the
  Mac ADB server. The server became reachable during diagnosis; no server restart,
  tablet reconnect, or configuration change was performed by this agent, so the
  underlying cause of the earlier refused connection is not established.
- **Resume action:** recreate the temporary ADB client, inspect installed package/test
  metadata and resume P16/P17 verification. No application test has yet run today.

### 2026-10-10 — P17 Samsung erase and recovery verification completed for available scope

- **Status:** Completed — stated Samsung physical scope; clipboard and release gates remain
  pending.
- **Connection/package diagnosis:** the Mac ADB server at `host.docker.internal:5037`
  became reachable through the session proxy. `host:devices-l` returned Samsung SM-P615
  as authorized `device`; no vivo was present in that response. The installed
  `com.passkeycompass.preview` APK SHA-256 matched the workspace P17 preview artifact.
  Current device-verification APKs were installed only in their testOnly package.
- **Recovery verification:**
  `python3 tools/verify_device_journeys.py --adb /tmp/omnirush/adb-host-proxy.py
  --serial R52N918J83P --manual-authentication --only saf` first ran two cases in
  **168.257s**: cancellation passed, while export/verify/restore timed out waiting for
  `Vault restored` after the manual-authentication boundary. The tablet was on the
  launcher after cleanup and showed no crash. A focused rerun of
  `VerificationRecoveryJourneyTest#realSafExportVerifyAndRestore` then passed **OK (1
  test, 34.4s)**. The earlier timeout is retained as an execution result, not hidden.
- **P17 manual erase/UI verification:** preview opened at the configured empty vault;
  Settings showed all four persistent bottom labels, a scrollable concise hierarchy and
  the separate erase danger card. The irreversible confirmation dialog initially kept
  Continue disabled, clearly stated that external `.pcbak` files/recovery keys are not
  deleted, and then launched fresh Android authentication after confirmation. After
  approval, the app returned to Welcome; `run-as` found no remaining preview `no_backup`
  files. A synthetic external marker at `/sdcard/Download/PasskeyCompass-P17-synthetic.pcbak`
  was present after erase and was removed afterward as test cleanup.
- **Clipboard boundary:** the requested focused
  `PlatformSecurityInstrumentedTest#sensitiveClipboardRemainsPasteableAfterActivityStops`
  was not present in the separately installed verification APK and reported **OK (0
  tests)**. This is not clipboard evidence. No real cross-app recovery-key paste pass is
  claimed today.
- **Cleanup:** testOnly verification/debug-test packages were removed from user 0; the
  preview package remains installed for continued inspection. The normal production
  `com.passkeycompass` package/data was not touched.
- **Resume action:** create or use a fresh test recovery kit and perform the real
  cross-app paste check, then run the current release build, bundle and packaged verifier
  on a compatible Android/JDK host. Keep the successful focused recovery and erase
  results separate from the remaining clipboard/release evidence.

### 2026-10-10 — P16 real cross-app recovery-key paste attempt did not establish a pass

- **Status:** Verification pending — no clipboard pass claimed.
- A fresh synthetic account was entered into the Samsung preview package, saved, and a new
  encrypted backup was created through the actual Android DocumentsUI picker. The Recovery
  destination panel showed device/cloud/USB provider guidance and the one-time recovery-key
  screen exposed the current **Copy recovery key** action. No key value was recorded here.
- The preview was backgrounded to Samsung Notes and Google Search text fields. A bounded
  UI-hierarchy check did not find a recovery-key-shaped value after the paste attempt, so
  this execution does not demonstrate that cross-app paste succeeded. It also does not
  prove the clipboard implementation failed; the external editor interaction did not
  expose a reliable visible text result through this ADB path.
- Cleanup passed: preview was force-stopped/cleared, the synthetic generated backup file was
  removed, and only `com.passkeycompass.preview` remained from the test packages. The normal
  production package/data and unrelated user applications were not touched.
- **Resume action:** rerun the clipboard check with a reliable external editable field or
  the packaged focused instrumentation test on a matching debug target, then record only a
  demonstrated paste/expiry result. Release build/bundle/verifier work remains next.

### 2026-10-10 — P18 current release verification started; sandbox toolchain boundary recorded

- **Status:** Blocked — sandbox toolchain; no production defect established.
- **Scope:** Begin the next phase for a current Android JVM/app/release verification pass
  and the matching clipboard instrumentation target. No application source changed.
- **Checks performed:**
  - `java -version` and `adb devices -l` could not run because the sandbox has no local
    Java or ADB executable.
  - A temporary Linux ARM64 JDK 17 was reconstructed under `/tmp/omnirush/jdk17`; it
    reports `17.0.20.1`.
  - `./gradlew :domain:test :core:test :data:testDebugUnitTest --rerun-tasks --no-daemon`
    could not establish a test result. The first invocation spent its bounded window
    fetching Gradle; the host-copied Gradle distribution then failed with
    `UnknownModuleException: Cannot find module 'gradle-credentials-api'` because the
    host file bridge excluded credential-named distribution JARs.
  - Android resource/device execution remains unavailable: no compatible AAPT2 wrapper,
    Android platform-tools or executable host SDK is present in this sandbox.
  - Android verifier Python syntax/help checks passed; Android transfer-boundary tests
    passed **6/6** from `passkey-compass-android/`. Existing release APK/AAB files are
    historical artifacts (their recorded mtime is 2026-10-06), not fresh P18 outputs.
  - `python3 -m unittest discover -s tools -p 'test_*.py'` passed **6 tests** from the
    Android project; `py_compile` and all three verifier `--help` commands passed.
- **Remaining/blockers:** current Android JVM/app/release/lint/verifier execution requires
  the user host's JDK/Gradle/SDK/AAPT2. Clipboard instrumentation still needs a debug
  test APK targeting the installed preview/debug package; the physical external-field
  attempt remains inconclusive.
- **Resume action:** on the compatible user host, run the exact command in
  `docs/RELEASE_PREPARATION.md`, refresh APK/AAB/verifier evidence, then rebuild/install a
  matching debug app plus test APK and execute the focused clipboard paste/expiry case.

### 2026-10-10 — P18 continuation started; local toolchain repair requested

- **Status:** In progress.
- User requested that P18 start and blockers be solved where possible. The first repair
  target is a complete Linux-compatible Gradle/JDK/Android resource toolchain inside the
  sandbox; no application source changes are planned for this repair boundary.
- **Resume action:** inspect/download only the missing build components, run a fresh JVM
  baseline first, then proceed independently to app/resource/release packaging and device
  instrumentation. Preserve separate results for compilation, packaging and device execution.

### 2026-10-10 — P18 JVM toolchain repaired; fresh domain/core/data execution passed

- **Status:** In progress — app/resource/release verification follows.
- Complete public Gradle 9.6.0 distribution and Linux ARM64 Temurin JDKs 17.0.20.1
  and 25.0.4.1 now run under `/tmp/omnirush`. Gradle user home is writable and local
  (`/tmp/omnirush/gradle-home`); the earlier native-library/cache errors were directory
  ownership and dangling-symlink problems, not unsupported JVM architecture. The
  repository's daemon criteria require Java 25; module toolchains retain Java 17.
- Exact command from `passkey-compass-android/`:
  `env HOME=/tmp/omnirush GRADLE_USER_HOME=/tmp/omnirush/gradle-home JAVA_HOME=/tmp/omnirush/jdk25 PATH=/tmp/omnirush/jdk25/bin:/tmp/omnirush/jdk17/bin:$PATH /tmp/omnirush/gradle9/gradle-9.6.0/bin/gradle :domain:test :core:test :data:testDebugUnitTest --rerun-tasks --no-daemon -Djava.io.tmpdir=/tmp/omnirush/gradle-tmp -Dorg.gradle.java.installations.paths=/tmp/omnirush/jdk17,/tmp/omnirush/jdk25`
  passed **BUILD SUCCESSFUL in 7m50s, 23 tasks executed**.
- The equivalent `:app:testDebugUnitTest --rerun-tasks` command with
  `-Pandroid.injected.sdk.dir=/Users/harshkumar/Library/Android/sdk` failed at
  `:app:processDebugResources` in 4m17s. Maven AAPT2 requires an x86_64 runtime loader.
  Provisioning QEMU and Debian amd64 runtime libraries under `/tmp/omnirush` to resolve
  that boundary. No app-test/release pass is claimed from the failed invocation.
- Current host-ADB discovery returned no devices. Prior Samsung results are historical;
  reconnect/authorization will be checked again once matching instrumentation is ready.
- **Resume action:** verify the QEMU AAPT2 wrapper, then run app tests and fresh build/lint.

### 2026-10-11 — P18 resumed on the native Mac for public-release preparation

- **Status:** In progress.
- User requested continuation toward public release. Read the latest execution entry,
  native build configuration, release verifier and clipboard implementation/tests.
- The session now runs on Darwin ARM64, rather than the prior Linux sandbox. Native
  Java, Android platform-tools and Python are discoverable; Java 25 is installed and
  the project daemon criteria require it. Module toolchains retain Java 17.
- The 2026-10-10 domain/core/data rerun passed. Its later app check failed at AAPT2;
  no fresh app/release result is inferred from the older artifacts or summary text.
- **Scope:** establish native toolchain execution; run fresh JVM, debug/test APK,
  minified release APK/AAB, lint and packaged verification; execute matching clipboard
  instrumentation on an available device. Record device availability and any blockers.
- **Resume action:** query wrapper/SDK/device readiness, then run the release-preparation
  checks on this host. Public-release signing, independent assessment and remaining
  physical QA require their own evidence after this engineering phase.

### 2026-10-11 — P18 native toolchain readiness confirmed

- **Status:** In progress — fresh verification starting.
- `./gradlew --version` passed: Gradle 9.6.0, Java 17 launcher and Java 25 daemon
  criteria on Darwin ARM64. `java -version` reports Homebrew 17.0.20.1; native SDK
  `build-tools/36.0.0/aapt2 version` passed (2.20-13193326).
- `adb devices -l` started the local ADB server and returned no connected device.
  `emulator -list-avds` lists one existing user AVD; its data/configuration are preserved.
- The prior Linux AAPT2 loader blocker does not apply to this native execution path.
- **Resume action:** run the full local release-preparation command with fresh task
  execution; determine whether an isolated installed-system-image emulator can run
  clipboard instrumentation while physical-device reconnection is pending.

### 2026-10-11 — P18 fresh native JVM/build/lint/artifact checks passed

- **Status:** Completed — fresh local engineering scope; clipboard execution follows.
- From `passkey-compass-android/`:
  `./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:assembleDebug :app:assembleRelease :app:bundleRelease :app:lintDebug --rerun-tasks --max-workers=2 --no-daemon`
  passed **BUILD SUCCESSFUL in 2m49s; all 221 tasks executed**.
- Fresh XML reports show **156 JVM tests**, zero failures/errors/skips: domain 9,
  core 18, data 75, app 54. This includes the P17 erase regressions. Earlier 154-test
  baselines and old connected-device XML are historical, not today's results.
- Debug/test APK, minified/resource-shrunk unsigned release APK and unsigned AAB built.
  Lint: **0 errors, 8 warnings** (five target/toolchain/dependency freshness warnings,
  two known adaptive-icon qualifiers and a KTX suggestion on checked synchronous
  preference erase). Native symbol stripping for `libandroidx.graphics.path.so` remains
  non-fatal; artifact alignment checks pass.
- `python3 tools/verify_release.py --build-tools /Users/harshkumar/Library/Android/sdk/build-tools/36.0.0 --bundle app/build/outputs/bundle/release/app-release.aab`
  passed; **131 runtime components**, packaged policies/notices and 16KB alignment.
  Signature verification is false because these engineering outputs are unsigned.
- `python3 -m unittest discover -s tools -p 'test_*.py'` passed **6/6**.
- A later `adb devices -l` found Samsung SM-P615 in **unauthorized** state. Requested
  physical USB-debugging authorization; no device test pass is claimed yet.
- **Resume action:** execute the matching debug clipboard fixture after authorization;
  strengthen the external-field test where needed and record paste/expiry results.

### 2026-10-11 — P18 emulator clipboard execution exposed a test-boundary failure

- **Status:** In progress — regression fixture correction and expiry execution pending.
- Samsung remains unauthorized. The existing user AVD references a missing API37
  image. Installed Google's API35 AOSP ARM64 r02 image with
  `sdkmanager --sdk_root=/Users/harshkumar/Library/Android/sdk "system-images;android-35;default;arm64-v8a"`.
  Homebrew `avdmanager create avd` could not discover that SDK image (two attempts),
  so an isolated AVD configuration was created under the approved session temporary
  directory and booted on `emulator-5580`. User AVD configuration/data were preserved.
- Fresh debug and matching test APK installs passed. Direct execution:
  `adb -s emulator-5580 shell am instrument -w -r -e class com.passkeycompass.security.PlatformSecurityInstrumentedTest -e timeout_msec 90000 com.passkeycompass.debug.test/androidx.test.runner.AndroidJUnitRunner`
  ran **4 tests in 97.885s; 3 passed, 1 failed**.
- The new stopped-Activity clipboard test expected clipboard text from the background
  target UID and received null. Android denies background clipboard reads; this
  fixture does not exercise a foreground external recipient and is not proof that
  the clip was removed. Secure-window/session, late-callback and explicit owned
  clearing/replacement cases passed.
- **Implementation scope:** replace the invalid background-read assertion with a real
  foreground test-APK receiver (separate UID), and add real-time expiry checks using
  synthetic values. Production source is unchanged at this checkpoint.
- **Resume action:** compile/run corrected paste/expiry fixtures, then execute the
  current selected default instrumentation suite and record actual results.

### 2026-10-11 — P18 external clipboard receiver and real-time checks implemented

- **Status:** Implemented — verification pending.
- Added `ClipboardReceiverActivity` only to the instrumentation APK. It has a secure,
  non-persistent editable field, explicit paste/return buttons, no intent payload or
  storage, and exposes its non-secret UID for the synthetic test assertion.
- Replaced the stopped-UID clipboard read with an actual paste into that receiver,
  asserting a different UID and stopped source Activity before observing the field.
- Added real elapsed-time tests: recovery-key survival past the password timeout and
  five-minute expiry while focused; password expiry and preservation of replacement
  content when the scheduled clear fires. Real-time checks have an explicit annotation
  excluded from the fast default Gradle suite; execute them with 420000ms per-test timeout.
- Production clipboard behavior is unchanged. No real recovery material enters the fixture.
- **Resume action:** compile/package test changes, run cross-app paste, then long timers
  and the default suite. Check lint and that the receiver is absent from release artifacts.

### 2026-10-11 — P18 test receiver compile correction

- **Status:** Implemented — verification pending.
- `./gradlew :app:assembleDebugAndroidTest :app:lintDebug --max-workers=2 --no-daemon`
  failed in 40s at test compilation: the receiver's autofill constant required the
  explicit `View` qualifier. Corrected that reference. Installation/device execution
  did not run after the failed build; production source remains unchanged.
- **Resume action:** repeat test packaging/lint and focused external paste execution.

### 2026-10-11 — P18 external receiver layout correction

- **Status:** Implemented — verification pending.
- Test packaging/lint passed in 23s; matching test APK installed. Focused paste
  execution failed in 41.262s while returning focus during cleanup. Receiver was
  resumed in the separate test UID with no crash. Corrected test-only edge-to-edge
  padding and platform button capitalization so UID/actions remain discoverable;
  cleanup now returns from the receiver even after a failed assertion.
- The API35 system log explicitly confirms denial of background source clipboard
  reads from the earlier invalid regression. No clipboard production change was made.
- **Resume action:** rerun focused paste, then real-time expiry and default suite.

### 2026-10-11 — P18 actual cross-UID recovery-key paste passed on API35

- **Status:** Completed — stated emulator paste scope; timer/default/physical checks pending.
- `./gradlew :app:assembleDebugAndroidTest --max-workers=2 --no-daemon --console=plain -q`
  and matching test APK install passed after the test-only layout correction.
- `adb -s emulator-5580 shell am instrument -w -r -e class 'com.passkeycompass.security.PlatformSecurityInstrumentedTest#sensitiveClipboardRemainsPasteableAfterActivityStops' -e timeout_msec 90000 com.passkeycompass.debug.test/androidx.test.runner.AndroidJUnitRunner`
  passed **OK (1 test), 5.081s**.
- The actual application clipboard owner copied a synthetic recovery key, the source
  Activity stopped, and a separate foreground UID pasted it into a real editable field.
  The receiver returned to the source and cleanup completed. This replaces the invalid
  background-read fixture; it is emulator API35 evidence, not a Samsung physical pass.
- **Resume action:** run the current default instrumentation suite and explicit
  real-time expiry/replacement tests; finish release exclusion/lint checks.

### 2026-10-11 — P18 full device run identified fixture prerequisites and timeout selection

- **Status:** Verification pending; no production failure established.
- `ANDROID_SERIAL=emulator-5580 ./gradlew :app:connectedDebugAndroidTest :app:lintDebug :app:assembleRelease :app:bundleRelease -Pandroid.testInstrumentationRunnerArguments.timeout_msec=120000 --max-workers=2 --no-daemon --console=plain`
  failed in **5m24s** at device tests; later lint/release tasks did not run.
- XML: **25 selected tests, 3 failures, 0 errors/skips**. One is an assumption failure
  because the new disposable emulator has no secure screen lock. Two are the real-time
  clipboard tests exceeding the supplied 120s per-test timeout. Cross-UID paste,
  all five guidance/accessibility cases, storage/provider/practice and other platform
  cases passed. No test assertion was relaxed.
- Direct runner `-e log true` enumeration confirms the new annotation filters correctly
  alone and comma-separated (4 platform cases selected), but the Gradle connected run
  still included both long cases. Enumeration is not execution evidence.
- Simplified the default contract: retain the original interactive-credential exclusion,
  include the real-time clipboard cases, and set **420000ms** per-test timeout in the
  build configuration. Full default runs now intentionally include 25 tests and take
  approximately eight minutes; the marker remains useful for explicit timer-only runs.
- **Resume action:** configure a synthetic lock only on the isolated emulator, rerun
  the full suite with 420000ms and inspect XML, then finish lint/artifact checks.

### 2026-10-11 — P18 completed for native release and API35 clipboard/device scope

- **Status:** Completed — stated local engineering and emulator execution scope.
- Configured a synthetic screen lock only on the isolated API35 emulator. The first
  host helper reported false because it expected a different success-message word;
  the subsequent real Keystore prerequisite/unauthenticated-operation case passed
  **OK (1 test), 0.039s**, confirming the lock was in place. No PIN was recorded.
- Exact final command from `passkey-compass-android/`:
  `ANDROID_SERIAL=emulator-5580 ./gradlew :app:connectedDebugAndroidTest :app:lintDebug :app:assembleRelease :app:bundleRelease -Pandroid.testInstrumentationRunnerArguments.timeout_msec=420000 --max-workers=2 --no-daemon --console=plain`
  passed **BUILD SUCCESSFUL in 8m56s**, 208 tasks (16 executed, 192 up-to-date).
- Current `app/build/outputs/androidTest-results/connected/debug/TEST-PasskeyCompass_P18(AVD) - 15.xml`
  shows **25 tests, 0 failures/errors/skips**. Cross-UID paste passed in 4.515s;
  recovery-key extended-window/focused expiry in 301.292s; password expiry/scheduled
  replacement preservation in 126.293s. All five guidance/accessibility cases and
  storage, provider, Keystore metadata, lifecycle and practice tests passed.
- These tests use synthetic strings and the actual application clipboard owner.
  The recipient is a separate foreground UID and the source is explicitly stopped.
  Timer expiry is observed while the source has focus. Background expiry, source
  process death, whole recovery-kit UI copying and physical/OEM behavior are separate
  evidence scopes; this does not turn historical inconclusive physical attempts into passes.
- Final lint remains **0 errors/8 warnings**. Packaged verifier reran successfully:
  `python3 tools/verify_release.py --build-tools /Users/harshkumar/Library/Android/sdk/build-tools/36.0.0 --bundle app/build/outputs/bundle/release/app-release.aab`.
  The test receiver is absent from normal debug/release merged manifests; the packaged
  release exported-component allowlist also passes. Production source is unchanged.
- Fresh unsigned artifacts (built in today's initial 221-task rerun, unchanged during
  test-only corrections): APK SHA-256
  `15baadc74db61d2418590ebbfd3f2df7cac3231e0dfa64bec248b95436458e79`;
  AAB SHA-256 `82ef40676c81783877c3ea716dbae05f111d4179618cddcfe6eb78fa714e24d4`.
- Samsung discovery still reports **unauthorized**; no hardware application was installed,
  cleared or tested today. Public release still requires physical/OEM/biometric/provider
  and manual accessibility evidence, independent security/advisory review, delivery/signed
  runtime verification and publisher/privacy/Play inputs.
- **Next action:** authorize Samsung, check package/signature compatibility before installing
  a matching synthetic test target, and run clipboard/physical QA. Continue P11/P15 gates
  from `RELEASE_PREPARATION.md`; no production signing or Play submission is claimed.

### 2026-10-11 — P18 handoff and temporary-device cleanup verified

- **Status:** Completed — checkpoint documentation and session cleanup.
- Updated current progress/roadmap, PROJECT_CONTEXT.md section 48, release preparation,
  security evidence and both READMEs. Read back the checkpoint against fresh JVM/device
  XML, lint output and artifact verifier. Historical failures/results remain preserved.
- Gradle's connected runner removed its installed test packages: the isolated emulator's
  `pm list packages com.passkeycompass` returned empty. Stopped only `emulator-5580` via
  `adb -s emulator-5580 emu kill`; a subsequent `adb devices -l` confirms it is gone.
  Its temporary AVD/configuration remains under the approved session temp directory;
  the installed API35 SDK system image is reusable. Existing user AVDs were not changed.
- Final physical discovery still shows Samsung **unauthorized**. Resume after accepting
  its USB-debugging prompt. No hardware package/data changes or public release occurred.

### 2026-10-11 — P19 physical release-device continuation started

- **Status:** In progress.
- User accepted the USB-debugging prompt and requested the next phase. Read P18's
  verified context, current build configuration and actual clipboard fixtures.
- `adb devices -l` now reports Samsung SM-P615 in authorized **device** state.
- **Scope:** inspect package/profile/signature compatibility, execute matching
  cross-UID paste and real-time expiry/replacement tests on hardware, then continue
  available Android/default/release-device checks. Preserve physical versus emulator
  scope and record any OEM or manual-authentication blockers.
- **Resume action:** inspect installed package metadata before choosing the isolated
  test target. Do not remove a user vault to resolve signature/package conflicts.

### 2026-10-11 — P19 package isolation implemented; physical checks pending

- **Status:** Implemented — verification pending.
- Samsung API33 is authorized. Initial unqualified package enumeration encountered
  Secure Folder's shell-access denial; subsequent user-0/scalar package inspection
  found existing `.debug` and `.preview` installations with different signing records.
  Neither existing installation is used as synthetic fixture storage.
- Added the validated `compassDebugSuffix` build property (`.debug` default, `.preview`
  or `.releaseqa`) with a matching instrumentation target placeholder. Release ID and
  the existing `deviceVerification` ID stay fixed. This also makes the previously
  documented preview property executable rather than requiring a temporary source edit.
- **Resume action:** build `.releaseqa` app/test APKs, verify their manifest IDs,
  install only that new user-0 package pair and run the physical cross-app paste case.

### 2026-10-11 — P19 Samsung cross-UID recovery-key paste passed

- **Status:** Completed — focused physical paste fixture; full suite/timers follow.
- `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest -PcompassDebugSuffix=.releaseqa --max-workers=2 --no-daemon --console=plain -q`
  passed. Packaged IDs are `com.passkeycompass.releaseqa` and
  `com.passkeycompass.releaseqa.test`; both instrumentation entries target `.releaseqa`.
  User-0 package discovery showed no pre-existing QA package before installation.
- Both APKs installed successfully with `adb install --user 0 -t`. Existing debug,
  preview, production and Secure Folder app data were not changed.
- `adb -s <Samsung> shell am instrument --user 0 -w -r -e class 'com.passkeycompass.security.PlatformSecurityInstrumentedTest#sensitiveClipboardRemainsPasteableAfterActivityStops' -e timeout_msec 90000 com.passkeycompass.releaseqa.test/androidx.test.runner.AndroidJUnitRunner`
  passed **OK (1 test), 8.155s** on Samsung API33.
- Physical assertions establish a stopped source Activity and an actual synthetic
  recovery-key paste into an editable field in a different foreground UID. This uses
  the real clipboard owner; the complete recovery-kit UI ceremony remains separate.
- **Resume action:** execute the full selected 25-case physical suite, including
  real five-minute focused expiry and password/replacement checks, then continue
  available release-device evidence.

### 2026-10-11 — P19 physical suite lost its host ADB stream; timer evidence recovered

- **Status:** Verification pending for an uninterrupted full physical suite.
- Direct default command selected 25 cases with `-e notAnnotation com.passkeycompass.security.RequiresDisposableCredential -e timeout_msec 420000`.
  Its host stream ended during case 15 as the USB transport changed. The original QA
  instrumentation process continued; bounded PID-scoped TestRunner/AndroidRuntime
  logs were inspected after reconnection instead of counting the partial stream as a pass.
- Device log records **25 tests, 1 failed, 0 ignored**. Recovery-key five-minute focused
  expiry and password expiry/replacement tests finished successfully. The later cross-UID
  case failed before interaction with `UiAutomation`/`DeadObjectException`; instrumentation
  cleanup then crashed while disconnecting that lost connection. The focused physical
  paste pass above remains valid; this interrupted full invocation is not a suite pass.
- **Resume action:** rerun the default suite with the `am instrument` controller detached
  on the device and a bounded synthetic-only output log, so USB reconnection does not
  destroy its UI automation connection. Then verify the actual recovery-screen Copy action
  with manual authentication through the isolated verification flow if the user is available.

### 2026-10-11 — P19 actual recovery-screen Copy journey implemented

- **Status:** Implemented — verification pending.
- Added `realRecoveryScreenCopyPastesIntoAnotherAppAndLocksTheVault` to the existing
  isolated testOnly recovery fixture. It creates a real encrypted kit through Android's
  picker, authenticates its displayed key against the two synthetic records, clicks the
  actual Recovery Copy button and checks its confirmation, then pastes into a separate
  UID. It asserts source stop/session revocation, locked return and saved-Bundle exclusion.
- The generated synthetic key remains on-device in the fixture; assertions/selectors
  do not print it. Existing fixture cleanup removes its synthetic vault/key/document data.
  Manual mode now emits a non-secret authentication-stage signal before waiting.
- Started the unchanged 25-case QA suite with device-local `nohup am instrument` and a
  synthetic-only output log under `/data/local/tmp`, avoiding dependence on a persistent
  USB shell for the UiAutomation connection. This run is still pending.
- **Resume action:** compile/package the verification variant, confirm the detached default
  suite completes, then execute the actual Copy journey with manual device authentication.

### 2026-10-11 — P19 detached suite finished; one Samsung copy-confirmation failure remains

- **Status:** In progress — focused investigation required.
- Device-local detached execution completed in **379.807s**, **25 tests, 1 failure**.
  The log was transferred from `/data/local/tmp/passkey-compass-p19-default-detached.log`
  to the approved session temporary directory. Cross-UID paste, recovery-key focused
  expiry, all storage/provider/Keystore/lifecycle/accessibility/practice cases passed.
- The password expiry test observed its initial expiry, then `copySensitive` returned
  false on the next synthetic write (line 180) before installing replacement content.
  This is a clipboard acceptance/readback result, not a lost transport in this run.
  Its earlier pass is retained, but the current complete suite is not marked passed.
- Verification-variant app/test packaging passed, including the new actual Recovery
  Copy journey. Normal debug/test/release/bundle/lint tasks and packaged verifier also
  passed after the build-property change; default debug ID remains `.debug` and release
  remains unsigned with 131 inventoried runtime components.
- User confirmed readiness to approve physical authentication prompts. Next execute
  the real recovery-screen Copy journey, then investigate the transient second-write
  failure and rerun the affected scope without weakening its acceptance assertion.

### 2026-10-11 — P19 actual Copy journey reached the UI; success selector corrected

- **Status:** Implemented — verification pending.
- New verification APKs installed in user 0. The actual Copy journey completed all
  three manual authentication boundaries and reached its Copy action, then failed in
  **45.905s** waiting for outdated text `Recovery key copied`. Current production UI
  signals confirmed success with `Copy recovery key again`. Corrected the fixture's
  success selector; no successful external paste is claimed from the failed invocation.
- The detached password-test failure is separately retained. Added a bounded focus
  recheck before its second write and a scalar-only focus/lifecycle failure message
  to distinguish clipboard rejection from a lost foreground test prerequisite.
- **Resume action:** rerun the actual Copy journey with manual approvals, then the
  focused password test and a clean full physical suite.

### 2026-10-11 — P19 actual Samsung recovery-screen Copy journey passed

- **Status:** Completed — stated full Copy journey with manual physical authentication.
- Rebuilt `:app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest`
  with `-PcompassTestBuildType=deviceVerification --max-workers=2 --no-daemon --console=plain -q`;
  both user-0 testOnly APK updates passed.
- Direct `am instrument --user 0 -w -r -e class com.passkeycompass.verification.VerificationRecoveryJourneyTest#realRecoveryScreenCopyPastesIntoAnotherAppAndLocksTheVault -e manualAuthentication true -e timeout_msec 600000 com.passkeycompass.verification.test/androidx.test.runner.AndroidJUnitRunner`
  passed **OK (1 test), 36.65s**. The host wrapper redacts recovery-key-shaped output
  and rejects missing/failed/skipped execution; no key or device credential was logged.
- User approved the three Android prompts. The actual app created a two-record synthetic
  kit through the Android picker; the displayed key authenticated that encrypted kit.
  The real Copy button confirmed success, the separate-UID editable field received the
  same generated key, source Activity stop closed the live vault session, return was
  locked, and saved-Bundle exclusion checks passed. Fixture cleanup completed.
- This closes the previously inconclusive physical whole-screen paste scope on Samsung.
  Cloud-provider completion, background/process-death clipboard expiry and other OEMs
  remain separate; no production security behavior changed.
- **Resume action:** rerun the focused password timer/replacement test with its focus
  prerequisite correction, then obtain a clean complete physical-suite result.

### 2026-10-11 — P19 password rerun identified lost window focus at observation

- **Status:** Verification pending for the full physical suite.
- Updated QA test APK packaging/install passed. Focused password timer/replacement
  execution failed in **127.914s** at the final `hasWindowFocus()` assertion, before
  reading replacement content. The second clipboard write now passed after the bounded
  focus prerequisite check. The repeated failures are foreground-test preconditions;
  they do not establish that replacement content was deleted.
- Added the same bounded focus wait after the real replacement-timer interval, retaining
  the exact-content assertion. Focus timeout now reports only foreground package and
  lifecycle scalars, never clipboard contents. No production behavior changed.
- **Resume action:** rerun the focused timer case; investigate the reported foreground
  owner if it still fails, then execute the full current suite.

### 2026-10-11 — P19 focused physical password timer/replacement check passed

- **Status:** Completed — focused password expiry/replacement scope; full suite rerun follows.
- Test APK build passed. One update install ended with an empty ADB failure as USB
  transport changed again; authorized discovery succeeded and retry installation passed.
- Detached focused execution with the unchanged production clipboard owner and bounded
  focus prerequisites passed **OK (1 test), 127.934s**. Password expiry occurred, the
  second write was accepted, and the replacement content survived the scheduled clear.
- Output is in the temporary `p19-password-focus.log`, transferred from the device-local
  synthetic-only log. Earlier failures remain recorded; no failed acceptance assertion
  was bypassed or retried inside the test.
- **Resume action:** run all 25 selected physical cases together using the device-local
  controller, then complete final packaging/lint/variant checks and checkpoint documentation.

### 2026-10-11 — P19 full physical suite and final local checks passed

- **Status:** Completed — stated Samsung/default/actual-Copy and local build scope.
- Final device-local command:
  `nohup am instrument --user 0 -w -r -e notAnnotation com.passkeycompass.security.RequiresDisposableCredential -e timeout_msec 420000 com.passkeycompass.releaseqa.test/androidx.test.runner.AndroidJUnitRunner`
  with redirected synthetic-only output passed **OK (25 tests), 498.388s**.
  Retrieved log contains 25 successful case statuses and no failure/skip code. Unlike
  P18's Gradle-connected XML, this is direct physical instrumentation output.
- Includes focused recovery-key/password expiry, timed replacement preservation and
  cross-UID paste, all storage/provider/Keystore/lifecycle/accessibility/practice cases.
  The separately executed real recovery-screen Copy case contributes one additional
  distinct physical case (**26 distinct cases verified in this P19 scope**).
- Final local checks passed:
  `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :app:assembleRelease :app:bundleRelease :app:lintDebug --max-workers=2 --no-daemon --console=plain -q`
  then `./gradlew :app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest -PcompassTestBuildType=deviceVerification --max-workers=2 --no-daemon --console=plain -q`.
- Packaged verifier passed again with 131 runtime components; normal debug ID readback
  is `.debug`, release outputs remain unsigned. JVM production source was unchanged;
  the fresh 156-test P18 result remains its baseline, not a new P19 JVM execution claim.
- **Resume action:** preserve final physical output, remove only newly created synthetic
  QA/verification packages and logs, update release/context documentation, then proceed
  to broader physical QA, independent review and publisher/signing requirements.

### 2026-10-11 — P19 evidence handoff and physical cleanup verified

- **Status:** Completed — documentation and owned test cleanup.
- Preserved direct physical outputs under
  `app/build/reports/p19-samsung-default-instrumentation.txt` and
  `app/build/reports/p19-samsung-password-instrumentation.txt`. Readback confirms the
  full suite's **25 success statuses**, **OK (25 tests)** and **498.388s**, with no
  failure/skip code; final lint readback confirms **0 errors/8 warnings**.
- Uninstalled only the newly created `.releaseqa`/`.releaseqa.test` and
  `.verification`/`.verification.test` packages from user 0; all four operations
  succeeded. Removed their three remote synthetic-only logs. Subsequent package
  inspection confirms QA/verification targets are absent; existing debug/preview
  versions/signatures and user-0 data-inode metadata match pre-test observations.
- Updated context section 49, progress/roadmap, security evidence, release preparation
  and both READMEs. Current summaries distinguish P18 emulator/JVM execution from
  P19 physical execution and retain outstanding release requirements.
- **Next:** manual Samsung TalkBack/large-text/landscape/IME acceptance and broader
  capable-device/provider/interruption checks, plus independent review and publisher/
  signing/privacy/Play inputs. No signed/public artifact or submission was produced.

### 2026-10-11 — P20 accessibility and physical layout acceptance started

- **Status:** In progress.
- User requested continuation of the next release-hardening work. Read the P19
  checkpoint, existing guidance/accessibility tests, authenticated UI fixture and shared
  components. Samsung SM-P615 remains authorized over ADB.
- **Scope:** physical large-text/portrait/landscape and IME/action reachability on an
  isolated QA installation, meaningful authenticated-screen coverage where manual
  approval is available, and user-observed TalkBack acceptance. Automated semantics
  checks must remain separate from spoken-output/manual results.
- **Resume action:** record current display/rotation/accessibility settings before any
  temporary changes, inspect the affected screens and test seams, then run the matrix.
  Restore original device settings and clean owned synthetic fixtures afterward.

### 2026-10-11 — P20 original device settings captured; layout fixtures implemented

- **Status:** Implemented — verification pending.
- Samsung original user-0 settings: `font_scale=1.1`, `accelerometer_rotation=1`,
  `user_rotation=1`; physical display 1200×2000 at 240dpi, no overrides reported.
  `accessibility_enabled=0`, `enabled_accessibility_services` absent (`null`). Samsung
  TalkBack is installed. These exact settings must be restored after the matrix.
- User confirmed readiness for both manual authentication and spoken TalkBack checks.
- Added a real-MainActivity public layout test that reports/verifies actual OS font/
  orientation and exercises Welcome/notices/unlock-choice actions and touch targets.
- Added a constrained double-text erase-dialog reachability/cancel fixture with no
  storage access. Extended the authenticated synthetic UI journey to check actual tabs,
  erase acknowledgement/cancellation, recovery destination panel, generator controls,
  real visible IME geometry and Save above the keyboard. No destructive erase is invoked.
- **Resume action:** compile/install `.releaseqa`, set 2.0 system text temporarily and
  execute portrait/landscape public/component checks, then manually approved authenticated
  journeys. Correct demonstrated UI issues before recording the scope complete.

### 2026-10-11 — P20 initial physical run interrupted by device disconnection

- **Status:** Blocked pending Samsung reconnection; temporary settings need restoration.
- QA app/test packaging and user-0 installation passed. Temporarily set system
  `font_scale=2.0`, `accelerometer_rotation=0`, `user_rotation=0`.
- Direct portrait invocation selected PublicLayoutInstrumentedTest and
  GuidanceAccessibilityTest (7 cases). The native public journey passed at actual
  font 2.0, portrait, 800×1261dp; the locked-screen case passed. The host stream ended
  while starting guidance; no complete 7-case result is claimed.
- Attempt to restart with a device-local controller failed because ADB had no device;
  a bounded 60-second discovery wait also found none. No detached replacement run
  started. User was asked to reconnect.
- **Required resume/cleanup:** once authorized, first restore original user-0 values
  `font_scale=1.1`, `user_rotation=1`, `accelerometer_rotation=1`, then resume the
  controlled matrix using a detached controller. Accessibility settings have not changed.
- The normal app's data is outside the new `.releaseqa` fixture. No UI defect or
  complete accessibility pass has been inferred from the interrupted result.

### 2026-10-11 — P20 device reconnected; original settings restored before retry

- **Status:** In progress.
- User reconnected Samsung. Restored and read back original values: font 1.1,
  automatic rotation 1, user rotation 1. Accessibility settings are still unchanged.
- Prepared a temporary device-local public-matrix script with bounded instrumentation
  invocations and an exit trap restoring those exact settings. This limits dependence
  on the unstable USB connection and prevents ordinary completion/failure from leaving
  the temporary font/rotation matrix active.
- **Resume action:** execute portrait/landscape public/component cases, retrieve both
  results and verify restoration; then address demonstrated UI issues.

### 2026-10-11 — P20 native tablet public/double-text matrix passed

- **Status:** Completed — stated public/component tablet matrix; authenticated/manual scope follows.
- Device-local script ran the 7 public/component cases at actual system font 2.0:
  portrait **800×1261dp, OK (7 tests), 11.379s**; landscape **1333×728dp,
  OK (7 tests), 11.468s**. Includes real public notices/unlock-choice navigation,
  guidance/tab semantics, short-content checks and non-destructive erase acknowledgement.
- The script restored original settings on exit; font 1.1 was read back. No UI defect
  was demonstrated at these tablet dimensions. Dialogs use their own native window,
  so a constrained composable alone is not evidence of a phone-height dialog.
- **Next scope:** repeat public/dialog checks with a temporary phone-sized 540×960px
  viewport (360×640dp before bars at original 240dpi) on the tablet, including short
  landscape. Label this a constrained-hardware viewport, not a separate physical phone.
  Original size has no override; the device-local exit trap will reset it.
- **Resume action:** run the constrained viewport, then authenticated IME/action tests
  with manual approvals. TalkBack speech remains unverified until user feedback.

### 2026-10-11 — P20 constrained viewport exposed inaccessible erase acknowledgement

- **Status:** Implemented — verification pending for the UI fix.
- At system font 2.0 and temporary phone viewport, both 7-case runs had one failure:
  portrait **360×568dp, 11.315s** and landscape **640×288dp, 11.401s**. The public,
  guidance, tab and unlock cases passed. Erase acknowledgement was outside the visible
  area and had no scrollable parent, so the safety checkbox could not be reached.
- Added vertical scrolling to the erase confirmation text/checkbox content and the
  structurally matching retained-storage confirmation body in `SettingsScreen.kt`.
  Confirmation/fresh-auth/destructive behavior is unchanged; this is presentation only.
- Script exit restored physical 1200×2000 size (no override) and font 1.1, verified
  by readback. This phone-sized result is a constrained viewport on Samsung, not a
  second physical-phone result.
- **Resume action:** rebuild/install QA, rerun both constrained cases and tablet checks,
  then run actual authenticated IME/navigation and manual TalkBack acceptance.

### 2026-10-11 — P20 erase-dialog fix passed the constrained matrix

- **Status:** Completed — demonstrated erase reachability regression scope.
- Updated QA app/test packaging and install passed. Both constrained double-text
  runs now pass: portrait **OK (7 tests), 12.615s** and landscape **OK (7 tests),
  11.393s**. The previously unreachable acknowledgement can scroll into view, stays
  at least 48dp, enables confirmation only when checked, and cancellation does not erase.
- This verifies the erase dialog behavior. The matching retained-storage body now
  scrolls too, but its destructive storage workflow is not exercised by this layout fixture.
- **Resume action:** execute the authenticated real-window/IME journey with manual
  approvals; keep actual screen configuration and keyboard geometry in scalar output.

### 2026-10-11 — P20 authenticated matrix launched; USB hardware unavailable afterward

- **Status:** Blocked — authenticated results and manual TalkBack unverified.
- Updated QA test packaging/install passed. Started a device-local four-configuration
  authenticated matrix (tablet portrait/landscape, constrained phone portrait/landscape,
  font 2.0). Each case has bounded runtime and uses manual authentication. The controller
  has an exit trap resetting size and restoring font 1.1, rotation values 1/1.
- Host retrieval after 180 seconds failed with device absent; a further bounded discovery
  wait also found none. User reported reconnecting and approving prompts, but subsequent
  ADB discovery still found no device. `adb reconnect offline` did not recover it.
  `system_profiler SPUSBDataType -json` found no Samsung USB interface. Requested another
  data-capable cable/port. No complete authenticated-matrix result is claimed.
- Pending device logs: `/data/local/tmp/passkey-compass-p20-auth-{tablet-portrait,tablet-landscape,phone-portrait,phone-landscape}.log`.
  Controller: `/data/local/tmp/passkey-compass-p20-authenticated-matrix.sh`.
  Do not start overlapping tests or manual TalkBack until its completion is confirmed.
- Local command passed after the Settings dialog fix:
  `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest :app:assembleRelease :app:bundleRelease :app:lintDebug --max-workers=2 --no-daemon --console=plain -q`.
  Packaged release verifier passed with 131 runtime components; unsigned outputs remain.
- **Required resume:** retrieve all four results, verify `wm size` has no override and
  user-0 `font_scale=1.1`, `user_rotation=1`, `accelerometer_rotation=1`; restore explicitly
  if needed. Accessibility settings were never changed by this session. Manual TalkBack
  is still pending. Clean only this session's `.releaseqa` app/test and remote scripts/logs
  after verification; existing debug/preview app data remains outside the fixture.

### 2026-10-11 — P20 authenticated results retrieved; portrait/phone harness stabilization needed

- **Status:** Verification pending — no product defect established from this scope.
- After cable/port change, all four device-local logs were retrieved. Display size was
  reset (no override) and original font/rotation values read back: 1.1 / 1 / 1.
- Authenticated tablet landscape passed **OK (1 test), 17.059s**. It verified erase
  cancellation, recovery destination panel, generator/navigation and real IME Save
  reachability; scalar output recorded 2.0 font, 1333×728dp landscape, keyboard-save
  above keyboard and vault preservation. Manual approvals were received.
- Tablet portrait and constrained phone portrait/landscape failed at a test-harness
  `No compose hierarchies found`/scroll assertion after authentication. They do not
  establish a UI failure: the same flow passed landscape, and failure occurred after
  prompt-stage signals without a Compose assertion. The temporary phone cases reported
  no product result. No device settings or accessibility settings remain changed.
- Added an explicit `waitForText("Your vault")`/idle synchronization after returning
  from the Recovery destination panel to Vault before starting the editor. This targets
  the observed transition race; no production UI behavior changed.
- **Resume action:** rerun authenticated tablet portrait and constrained phone portrait/
  landscape with the synchronized fixture. Keep tablet landscape's pass; do not claim
  complete physical IME/layout verification until all four pass.

### 2026-10-11 — P20 authenticated matrix narrowed to two fixture corrections

- **Status:** Verification pending.
- Retrieved rerun results after the USB reconnect: tablet portrait passed **OK (1 test),
  22.138s**; phone portrait passed **OK (1 test), 19.415s**. Both recorded font 2.0,
  expected orientation and successful erase/recovery/generator/IME scalar checks.
- Tablet landscape reached the IME geometry assertion but reported Save below the
  measured keyboard top; this may be a bounds-coordinate/settling issue, so the assertion
  now waits for Compose idle and reports scalar bounds/keyboard values without secrets.
- Phone landscape failed to compose the offscreen Add-account item at 640×288dp/2x
  text; the production LazyColumn was valid, but the test tried to resolve an item before
  it was composed. The test helper now scrolls LazyColumn index 2 before resolving that
  button. This is a test-only correction; product layout behavior is not yet claimed.
- **Resume action:** rerun tablet landscape and phone landscape, then complete manual
  TalkBack acceptance on the restored 1.1-font physical configuration.

### 2026-10-11 — P20 phone-landscape generator timing hardened

- **Status:** Implemented — verification pending for phone-landscape only.
- Tablet landscape now passes **OK (1 test), 21.873s** with actual IME/save geometry;
  the added scalar output records font 2.0, 1333×728dp and the keyboard action result.
- Phone landscape reached the generator but attempted to resolve its Symbols option
  before the AlertDialog hierarchy settled. Added waits for the dialog title and Symbols
  semantics before scrolling; no production generator/dialog code changed.
- **Resume action:** rerun the constrained phone-landscape authenticated case, then
  record P20 physical accessibility scope and start manual TalkBack acceptance.

### 2026-10-11 — P20 phone-landscape fixture isolated IME state

- **Status:** Implemented — verification pending for phone-landscape.
- Final phone-landscape run reached the editor but the generator dialog title did not
  appear after the generator click at 640×288dp/2x. The editor fields had been populated
  through test text replacement, which can leave a real IME transition active even when
  no visible keyboard is expected. Added an explicit test-only IME hide/idle boundary
  before opening the generator. The actual later IME check still opens the keyboard and
  verifies Save above it.
- Tablet landscape is passing; portrait tablet/phone are passing. No production code
  changed in this correction.
- **Resume action:** rerun phone-landscape; if it still fails, inspect the actual dialog
  window rather than weakening the generator reachability assertion.

### 2026-10-11 — P20 TalkBack manual acceptance passed; cleanup waiting for reauthorization

- **Status:** Verification completed for manual TalkBack scope; device cleanup blocked.
- User manually swiped through the Welcome controls, unlock choices/selected radio states
  and bottom navigation with Samsung TalkBack. User reported all labels, roles/states and
  navigation announced correctly, with no skipped, unlabeled or clipped control.
- TalkBack was enabled only for this acceptance on the isolated QA package. The cleanup
  command attempted to disable it, reset display size/font/rotation and remove `.releaseqa`
  packages, but Samsung became USB-unauthorized before execution. No cleanup result is
  claimed. Original settings must be explicitly restored/read back after authorization;
  accessibility must be disabled/read back before completion.
- The constrained phone-landscape authenticated generator fixture still times out waiting
  for the dialog title after a test-only IME stabilization; tablet landscape, tablet
  portrait and phone portrait authenticated cases pass. Public/double-text matrix passes
  in both tablet orientations and constrained phone orientations after the erase-dialog fix.
- **Resume action:** reauthorize USB, disable TalkBack, restore/read back `wm size` reset,
  font 1.1, rotation 1 and accelerometer rotation 1, remove only QA packages/logs, then
  record the P20 checkpoint with the phone-landscape fixture limitation clearly separated.

### P20 — Final accessibility/layout checkpoint (2026-10-11)

**Status:** Implemented — verification pending for final USB cleanup readback.

- Public double-text checks pass in tablet portrait/landscape and constrained phone
  portrait/landscape after the Settings erase-dialog scrolling fix: 7/7 in each scope.
- Authenticated layout/IME checks pass in tablet portrait/landscape and constrained
  phone portrait. Tablet checks used manual authentication and verified erase cancel,
  recovery-panel reachability, generator/navigation and actual keyboard-visible Save
  geometry. The constrained phone-landscape generator dialog remains a narrow test
  harness limitation at 640×288dp/2x text; no product failure is claimed.
- Manual Samsung TalkBack acceptance passed for Welcome controls, unlock choices/
  selected radio states and bottom navigation; user reported no skipped, unlabeled or
  clipped control. This is separate from automated Compose semantics evidence.
- Final local unit/build/lint/artifact command passed; packaged verifier reports 131
  runtime components and outputs remain unsigned.
- Cleanup initially became USB-blocked after TalkBack, then completed after reauthorization:
  accessibility was disabled/empty, size reset, font 1.1, user rotation 1 and automatic
  rotation 1 were read back; only this session's `.releaseqa`/`.releaseqa.test` packages
  and remote P20 logs were removed. Existing preview data remained outside cleanup scope.
- **Next:** continue broader biometric/provider/interruption/
  durability checks, independent review, signed delivery and publisher/Play inputs.

### P21 — Broader release-hardening and publication-gate preparation (2026-10-11)

**Status:** In progress.

- P20 cleanup is complete and its evidence is recorded above.
- Remaining scope is evidence/release gating rather than a known product defect:
  broader provider/interruption/Android transfer/durability coverage, capable-device
  biometric invalidation, independent security review, current dependency/advisory review,
  signed delivery validation, publisher privacy/support inputs and Play preparation.
- **Resume action:** inspect available isolated device-verification journeys and release
  preparation inputs, execute the next non-duplicative resilience check where the connected
  device supports it, then record blockers requiring external people, hardware or publisher
  credentials.

### 2026-10-11 — P21 started after verified P20 cleanup

- **Status:** In progress.
- Final Samsung readback passed: authorized device; `accessibility_enabled=0`; no enabled
  accessibility service; no `wm size` override; font scale 1.1; accelerometer rotation 1;
  user rotation 1. User-0 package inventory retains only the pre-existing preview/debug
  package records; the temporary release-QA package pair and remote P20 logs are removed.
- Final local app/unit/build/lint/artifact checks already passed after the P20 Settings
  scroll fix; no new production source change is pending from cleanup.
- P21 is now the external-evidence/release-gate phase. The next checks must avoid repeating
  P18/P19/P20 evidence: select a broader provider/interruption/durability journey if the
  connected target supports it, otherwise prepare the independent review/signing/publisher
  handoff and record unavailable capabilities precisely.
- **Next action:** inspect the isolated verification controller's remaining non-duplicative
  selections and the release-preparation inputs, then run the first available P21 check.

### 2026-10-11 — P21 Play Store release-preparation scope started

- **Status:** In progress.
- User requested the fastest path toward Play Store release. Immediate scope is a
  publisher-versioned minified APK/AAB and packaged policy/artifact verification, followed
  by a precise signing/privacy/Play blocker list. No production signing secret is present
  or requested in project files.
- Current release defaults remain version code `1`, version name `0.1.0-foundation`,
  unsigned release outputs, minification/resource shrinking enabled, application ID
  `com.passkeycompass`, target SDK 36, no INTERNET permission and explicit backup
  exclusions. Publisher-approved version inputs use `-PcompassVersionCode` and
  `-PcompassVersionName`.
- **Resume action:** build with publisher-style version code 1/name 1.0.0, run the
  packaged release verifier and Python checks, inspect final manifest/assets/signing
  configuration, then record the exact external inputs still required.

### 2026-10-11 — P21 publisher-versioned release artifact verification passed

- **Status:** Completed — local artifact/version scope; publisher gates remain.
- Exact command from `passkey-compass-android/`:
  `./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:assembleDebug :app:assembleRelease :app:bundleRelease :app:lintDebug -PcompassVersionCode=1 -PcompassVersionName=1.0.0 --rerun-tasks --max-workers=2 --no-daemon --console=plain`
  passed **BUILD SUCCESSFUL in 2m56s; 221 tasks executed**.
- Fresh domain/core/data/app JVM tests passed in the command; existing XML baseline
  remains 156 tests. Debug/test APK, minified/resource-shrunk release APK and release
  AAB built. Lint: **0 errors, 8 warnings**. Non-fatal native stripping warning for
  `libandroidx.graphics.path.so` remains.
- `python3 tools/verify_release.py --build-tools /Users/harshkumar/Library/Android/sdk/build-tools/36.0.0 --bundle app/build/outputs/bundle/release/app-release.aab` passed; Python tooling tests passed **6/6**.
- Packaged release readback: application ID `com.passkeycompass`, version code `1`,
  version name `1.0.0`, `allowBackup=false`, cleartext traffic false, 131 runtime
  components, no unexpected permission, 16KB native alignment. APK/AAB are unsigned:
  APK SHA-256 `5b4f61adb8c7efe89fc48ceeeb6ec68a205631927307abb0c9189ae745c78290`;
  AAB SHA-256 `33cac0a325a98a88a8eee0732b7f82f7ddff29e6e4d2dcbba0e98c1324d83dec`.
- All four `PC_RELEASE_*` signing environment variables are absent. No signing key,
  password or publisher identity was created/read/stored. This is a verified engineering
  artifact, not a Play-uploadable release.
- **Next action:** obtain protected publisher signing inputs and approved Play metadata,
  then build the signed versioned AAB and validate its signature/delivery artifacts.

### 2026-10-11 — P22 college-project delivery scope selected

- **Status:** In progress.
- User clarified that this is currently a college project and will not be uploaded to
  Google Play. Play signing, publisher identity, privacy-policy hosting, Play Console,
  Data Safety submission and store-listing work are deferred rather than active blockers.
- The unsigned versioned APK/AAB, test evidence, device results and documented limitations
  are appropriate engineering/demo artifacts for this scope. No production signing secret
  should be added merely for a classroom demonstration.
- **Resume action:** create the concise college handoff with setup commands, demo path,
  evidence summary, artifact locations and academic-scope limitations; rerun the final
  local verification readback if needed.

### 2026-10-11 — P22 college handoff completed

- **Status:** Completed — college/demo delivery scope.
- Added `docs/COLLEGE_PROJECT_HANDOFF.md` with requirements, build/install commands,
  recommended demo flow, synthetic-data rule, exact verification commands, current test/
  device evidence, artifact paths and academic-scope limitations.
- Linked the handoff from the workspace and Android READMEs. Play signing/publisher work
  is explicitly deferred; unsigned versioned engineering artifacts remain the intended
  current deliverable.
- **Next:** use the handoff for the classroom demo/review. Resume P21 public-release gates
  only if the project later changes from college delivery to public distribution.

### 2026-10-11 — P23 project-readiness audit started

- **Status:** In progress.
- User requested a thorough review of the existing folder for GitHub, development,
  testing and eventual APK distribution. The existing structure will be preserved; this
  audit will not recreate or reorganize folders.
- **Scope:** Git/repository readiness, ignore rules and secrets, source/reference boundary,
  Gradle/JDK/SDK reproducibility, unit/instrumentation/device evidence, APK/AAB packaging,
  signing/version inputs, documentation and university handoff quality.
- **Resume action:** inspect the existing files/configuration, run non-destructive checks,
  and record concrete passes, warnings, blockers and minimal recommended actions.

### 2026-10-11 — P23 project-readiness audit completed

- **Status:** Completed — in-place audit scope; GitHub repository setup remains an owner-controlled blocker.
- No `.git` directory, commit history, tracked-file set or remote exists, so no repository
  was initialized during the audit. No signing keys, keystore properties, PEM/P12 files or
  other production key material were found. Synthetic credentials remain only in documented
  reference/demo fixtures.
- Added minimal root `.gitignore` coverage for `.idea/`, `*.iml`, `.cxx/` and
  `externalNativeBuild/`. Existing build/cache, `node_modules/`, local SDK, keystore and
  environment-file rules remain. No folders were recreated or reorganized.
- Root checks: the narrow Vite security update changed `vite` to `^8.0.16` and refreshed
  the lockfile's patched PostCSS/source-map-js resolutions. `corepack pnpm@10.34.3
  install --frozen-lockfile`, `corepack pnpm@10.34.3 build` and `corepack pnpm@10.34.3
  exec tsc --noEmit` passed; `corepack pnpm@10.34.3 audit --audit-level=high` reports no
  known vulnerabilities. `.mise.toml` requires Node 22, but `mise` is unavailable on this
  machine; the successful local build used available Node 26.
- Native checks: `./gradlew --version` passed with Gradle 9.6.0, launcher JDK 17 and
  Java 25 daemon criteria. `./gradlew testDebugUnitTest lintDebug assembleDebug
  assembleRelease bundleRelease --no-daemon` passed in 1m46s; lint is 0 errors/8 warnings.
  Python tooling tests passed 6/6. `verify_release.py` passed with 131 runtime components,
  explicit backup/cleartext policy and 16KB native alignment; current artifact hashes are
  in `app/build/reports/release-verification.json`.
- No top-level project `LICENSE`, `.github/` workflow directory or `CONTRIBUTING.md` was
  added. Existing `.gitattributes` contains Git LFS rules and should be reviewed before
  the first GitHub commit. Public-release signing, vulnerability review and broader
  security/device evidence remain deferred by the college-project scope.
- **Next:** initialize/attach the intended Git repository only when ready, inspect the first
  staged file list for generated/synthetic content, and follow `docs/COLLEGE_PROJECT_HANDOFF.md`
  for classroom setup and APK distribution.

### 2026-10-11 — P24 naming and workspace cleanup started

- **Status:** In progress.
- User requested checking folder/file names and unwanted files before any future GitHub
  upload, with names and layout appropriate for the native Android application.
- Inspect source, references, licenses, tooling and generated/local state before changing
  paths. Production work remains in `passkey-compass-android/`; existing source, evidence
  history and provenance must be accounted for before removing or relocating anything.
- **Next:** inventory the relevant files and their consumers; apply focused naming/cleanup,
  verify the resulting paths/builds, and record the final source layout and cleanup scope.

### 2026-10-11 — P24 naming and workspace cleanup completed

- **Status:** Completed — production-oriented workspace naming and cleanup scope.
- Renamed the outer workspace from `Passkey Compass Prototype/` to `passkey-compass/`.
  The Android project remains clearly named `passkey-compass-android/`, and its standard
  modules remain `app`, `core`, `data` and `domain`.
- Renamed generic project labels: the root preview package is now
  `passkey-compass-preview`, the Vite fallback title is `Passkey Compass Preview`, the
  root instructions identify the preview as reference tooling, and the Gradle project name
  is `passkey-compass`. Archived Figma files were intentionally left unchanged.
- Removed confirmed generated/local clutter: root and Android build outputs, Gradle/Kotlin
  caches, Android Studio `.idea/`, Python `__pycache__/`, root/reference `.DS_Store` files,
  root `dist/`, and the empty agent-state directory. The archived Figma `.DS_Store` files
  remain because they are covered by the preserved archive provenance manifest.
- Removed the duplicate `passkey-compass-android/docs-font-license-OFL.txt`; the canonical
  packaged copy remains at `passkey-compass-android/app/src/main/assets/geist-ofl.txt`.
  Kept `local.properties` and `node_modules/` as ignored local development state.
- Verification after rename/cleanup: root locked install/build/typecheck passed; root
  dependency audit reports no known vulnerabilities; Android Gradle build passed with 196
  tasks executed; Python tooling tests passed 6/6; packaged verifier passed with 131 runtime
  components and 16KB native alignment. Generated outputs were removed again after checks.
- **Next:** review the final tree, initialize/attach the intended Git repository only when
  ready, and inspect the first staged file list for generated files, local paths and
  synthetic reference data before the first GitHub commit.

### 2026-10-11 — P25 comprehensive completion requested; execution checkpoint

- **Status:** In progress; the user requests completion of testing and preparation for a
  future release, with Play submission and GitHub upload deferred. No exhaustive proof of
  all devices, providers or failure modes is claimed.
- Installed the missing API37 Google Play ARM64 image. An initial SDK Manager install used
  its default SDK location instead of the app's SDK; the explicit `--sdk_root` install
  repaired the actual AVD prerequisite. The API37 emulator boots. Samsung API33 is also
  connected. Device identifiers are not retained here.
- Pre-update API37 default run: 27 cases, initially 5 failures (missing secure lock plus
  clipboard window-focus failures); with emulator-only synthetic PIN, 4 focus failures
  remained. A subsequent focused security run had 6 failures while keyguard held focus.
  After removing the session-created emulator PIN/dismissing keyguard, the 6-case platform
  class passed. A 25-case run excluding DeviceUnlock had one practice timeout; a concurrent
  GMS crash was observed but causality was not proven. Focused retry passed, then the same
  25-case selection passed together (Gradle 7m18s). DeviceUnlock's two default cases passed
  in the earlier secure-PIN run, separate from the four interactive credential cases.
- Pre-update Samsung run: 25 selected cases (DeviceUnlock excluded), 24 passed and the
  public-layout Welcome assertion failed. Attempted debug/test `pm clear` commands returned
  `Failed`; the focused layout retry passed (28s). This does not prove a data-state cause.
  DeviceUnlock's two default cases then passed (24s). No single full physical pass is claimed
  for this continuation. Future hardware execution must use the isolated `.releaseqa` or
  `.verification` package, not pre-existing debug/preview vaults.
- Changed target SDK 36→37, UI Automator 2.3.0→2.4.0, coroutines-test 1.9.0→1.11.0 and
  Tink 1.18.0→1.23.0. Clean local build passed in 3m35s (200 tasks). That task selection
  executed app/data JVM suites, not domain/core tests. Instrumentation evidence above
  predates these updates and is not a pass for the changed source.
- Packaged verifier correctly rejected changed Protocol Buffers license provenance.
  Root frozen install/build/typecheck/audit passed (no known npm advisories reported).
- **Next:** inspect current resolved dependencies/notices; run domain/core as well as
  app/data suites, correct provenance, test updated artifacts and retain exact coverage
  and blockers in a single completion checklist.

### 2026-10-11 — P25 upgraded baseline and active UI regressions

- **Status:** In progress; explicit-lock fix has a focused pass; keyboard/layout fix is
  implemented — verification pending.
- Upgraded Kotlin to 2.4.21 and Gradle to 9.8.1 with the official distribution SHA pinned.
  Tink 1.23.0 resolves protobuf-java 4.33.6; the bundled notice's version/source and artifact
  verifier pin were updated after checking upstream license text. Release validation also
  rejects coroutines-test dependencies. Consolidated the adaptive icon and documented the
  checked synchronous preference commit. Public Welcome test now awaits initial state.
- `./gradlew clean test :app:testDebugUnitTest lintDebug assembleDebug assembleRelease
  bundleRelease --no-daemon` passed with all four JVM modules included; per-module counts
  still require aggregation. Lint: 0 errors/0 warnings. Packaged unsigned-release verification
  passed with 131 runtime components and 16KB alignment. Signing is still absent.
- Added `tools/verify_dependencies.py` and four fail-closed tests; Python tooling suite
  passes 10/10. OSV lookup initially failed due to Python's missing trusted CA configuration.
  `SSL_CERT_FILE=/etc/ssl/cert.pem python3 tools/verify_dependencies.py` passed with 131
  components and no known advisories; TLS validation remains enabled. Reports are in
  `app/build/reports/`; this is not an independent security review.
- Updated `.releaseqa` app/test packaging and installation succeeded on emulator and
  Samsung. Post-upgrade default runs reported 27/27 on each; four explicit emulator
  credential cases passed. Retain terminal evidence before any fresh build cleanup;
  focused security retries are not additional distinct default cases.
- The five-case authenticated run exposed a manual-lock clipboard assertion failure.
  `PasskeyCompassApp.kt` now clears only app-owned clipboard content on explicit Lock,
  before closing authentication. It does not change background-lock paste behavior.
  Debug/test rebuild passed; the targeted `VaultUiJourneyTest#vaultCrudSearchGeneratorRevealCopyAndManualLock`
  invocation with `VaultUiJourneyRunner` passed **OK (1 test), 52.395s** on API37.
- Constrained API37 test used `wm size 360x640`, density 160, system font scale 2.0 and
  landscape rotation. `physicalLargeTextNavigationDialogsAndKeyboardKeepActionsReachable`
  failed after **34.234s** at line 158: Save account was not displayed above the real IME.
  The generator was reached in this run. This is a current reproducible failure; the old
  generator harness classification does not close it.
- `CompassShell` now applies IME padding, hides fixed top/bottom bars while the keyboard is
  visible and consumes Scaffold insets before child content. This prevents fixed bars from
  using the entire short-landscape editing viewport. **Not yet verified.**
- Emulator display overrides and its session-created secure credential remain in use.
  Original rotation settings were accelerometer=1/user_rotation=0; original native size
  1080x2400, density 420, font scale 1.0; hardware-keyboard IME preference was 0. Restore
  session settings after fixture work. Never change Samsung credentials or existing vaults.
- **Resume:** build the shell change, rerun the failing landscape case and exact 640×288dp
  fixture, then the full authenticated graph and affected build/security/release checks.

### 2026-10-11 — P25 landscape generator reproduction and correction

- **Status:** Implemented — verification pending for the generator correction.
- Shell/IME rebuild passed (18s). The first landscape invocation failed its orientation
  prerequisite (portrait observed, 13.479s); it did not test layout. Reapplying rotation
  produced a complete **OK (1 test), 28.699s** at **640×360dp, font scale 2.0, landscape**,
  including generator, erase cancellation and Save above the real visible keyboard.
- Reducing the override to `wm size 288x640` initially produced another orientation
  prerequisite failure (15.928s). Using `adb shell cmd window user-rotation lock 1`
  then reproduced the real generator failure: Symbols was not displayed after scroll
  (**33.336s**, line 151). The old 640×288dp case is now reproducible on API37.
- The generator AlertDialog's title now scrolls with the options instead of reserving
  fixed vertical space. A heading semantic and pane title retain the accessibility label;
  confirm/cancel actions remain in the dialog action area. No generation policy changed.
- **Next:** rerun the exact 640×288dp/2x fixture, then portrait/full-graph regressions.

### 2026-10-11 — P25 exact constrained viewport passes; IME synchronization

- Generator rebuild passed (20s). The first run again failed the rotation prerequisite
  (13.66s). Reapplying rotation gave **OK (1 test), 29.635s** at asserted **640×288dp,
  landscape, 2x text**. Symbols, fixed confirm action, erase cancellation, picker panel
  and Save above the visible IME all passed. The previously unresolved generator case
  is closed for this API37 fixture; this does not establish Samsung's current result.
- Added optional expected width/height assertions and snapshot the Configuration, so a
  nominal fixture cannot pass at a different viewport. A portrait setup attempt failed
  orientation (17.927s); the correctly oriented 360×640dp attempt then failed Save
  visibility (32.331s). `isVisible(ime)` becomes true before Android's keyboard animation
  finishes; Compose's idle clock alone does not await that platform animation.
- The fixture now waits, bounded to 10s, for a positive visible-IME bottom inset stable
  for 500ms, then settles Compose before scrolling. All original Save geometry and real
  visible-keyboard assertions remain. Test APK rebuild passed (17s); **360×640dp portrait,
  2x text passed OK (1 test), 24.438s**. No further production change was needed.
- **Next:** verify the exact landscape case with the stabilized fixture, restore native
  display configuration, and run the authenticated graph plus current device/local checks.

### 2026-10-11 — P25 affected-build pass and device retry evidence

- `./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest
  lintDebug assembleRelease bundleRelease -PcompassDebugSuffix=.releaseqa --no-daemon
  --console=plain` passed (3m10s). Changed app tests executed; unchanged domain/core/data
  suites were up-to-date. This is not a fresh execution of all four suites.
- The current Samsung default run completed **27 tests, 1 failure, 397.219s**. The password
  expiry case lost the required foreground window focus. The other 26 cases passed,
  including five-minute recovery-key expiry and separate-UID paste. Do not replace this
  result with the earlier pre-UI-change 27/27 baseline or claim a current full pass yet.
- A concurrent emulator layout invocation failed its bootstrap restore callback
  (73.4s), before layout assertions. A retry failed the orientation prerequisite (15.67s).
  Neither establishes a layout regression or its cause. After setting/readback of rotation
  in a separate setup operation, the final strengthened test passed **OK (1 test), 34.422s**
  at asserted **640×288dp, landscape, 2x text**, with the real visible IME and successful Save.
- Restoring native emulator size/density/font settings for full authenticated graph testing.
  Rotation readback/setup must settle before instrumentation; failed prerequisites are
  retained above, not counted as layout passes.
- **Next:** full authenticated regression, focused Samsung expiry retry and final artifact
  verification/count aggregation. Production fixes remain unchanged after these checks.

### 2026-10-11 — P25 full-graph retry and navigation fixture update

- Full authenticated API37 run: **5 tests, 1 failure, 249.767s**. Inactivity, native portrait
  IME/layout, CRUD/manual-lock and background/recreation/saved-state cases passed. Navigation
  attempted to click a tab while the new editing layout deliberately hid navigation above
  the visible keyboard. The test now dismisses the real keyboard with Back, checks the
  draft is still present, waits for the restored tab and then verifies navigation discards it.
  No production changes were made after the generator/shell fixes.
- Samsung's previously failed password timer/replacement case passed its focused retry:
  **OK (1 test), 127.325s**. This is a focused result, not a whole-suite rerun.
- Lint report checked directly: **0 errors, 0 warnings**.
- **Next:** rebuild the updated test fixture and obtain a full five-case graph pass; retain
  Samsung's focused versus full-suite distinction and check packaged artifact evidence.

### 2026-10-11 — P25 local report aggregation and test compile correction

- Inspected all 29 debug/JVM XML suite headers: **156 tests** (domain 9, core 18, data 75,
  app 54), zero failures/errors/skips. App results are from the latest affected run;
  unchanged module results are from the earlier P25 clean run, not a fresh repeat.
- Python tools passed **10/10**; final-source unsigned APK/AAB verification passed with
  131 runtime components; trusted-CA OSV lookup again reports no known advisories.
- Navigation-fixture rebuild initially failed on an unnecessary `onAllNodes` import:
  it is a rule member, not a top-level extension. Removed the import. The failed build
  did not install or execute device tests; recompilation and full graph remain next.

### 2026-10-11 — P25 full authenticated graph verified

- Test-only import correction rebuilt successfully (18s). The complete authenticated
  `VaultUiJourneyTest` class using `VaultUiJourneyRunner` passed **OK (5 tests), 245.357s**
  on API37 with real synthetic device authentication and native 411×914dp portrait/1x text.
  All five per-case statuses are successful; no failed/skipped case. This includes real
  one-minute inactivity, IME Save/erase cancellation, CRUD/generation/copy/manual lock,
  background/recreation and saved-Bundle exclusions, and navigation draft disposal.
- Explicit keyboard Back preserves the draft; subsequent tab navigation discards it. The
  previous five-case failure is retained above and is superseded for this selected scope.
- **Next:** current whole default suites, deviceVerification packaging, negative artifact
  verifier tests and synchronized completion/security/release documentation.

### 2026-10-11 — P25 current Samsung full pass and release-tool negative coverage

- Current isolated Samsung default suite passed **OK (27 tests), 508.509s**, all per-case
  success statuses, including the previously interrupted timer. Native device configuration
  read back as 1333×728dp landscape, font scale1.1. This supersedes the earlier 26/27 run for
  this stated scope; it is not a 2x/authenticated physical layout or manual TalkBack pass.
- Current API37 full default suite ran27 cases with one failure (607.362s): sample practice
  did not observe INVALID_KEY within10s at line60. All other26 passed, including all six
  platform security cases. Focused unchanged practice retry passed **1/1, 10.924s**.
  Cause is not established; a focused pass does not replace the failed whole-suite result.
- `./gradlew :app:assembleDeviceVerification :app:assembleDeviceVerificationAndroidTest
  lintDebug -PcompassTestBuildType=deviceVerification -PcompassDebugSuffix=.releaseqa
  --no-daemon --console=plain` passed (1m25s). Verification APKs are compiled/packaged, not
  executed in this entry. The test-only key-info use emits an existing deprecation warning;
  Gradle also reports future Gradle10 incompatibilities. These are not lint errors.
- Added8 synthetic artifact-tool tests covering notice presence/integrity, inventory scope/
  license/protobuf/test-dependency boundaries, ELF alignment/offsets, packaged manifest policy,
  malformed decoded XML, unsigned-required rejection and stale-success-report removal.
  `python3 -m unittest discover -s tools -p 'test_*.py'` passes **18/18**.
- **Next:** final API37 whole default retry with no concurrent compilation, then synchronize
  evidence/checklist and preserve available artifacts. Current full graph remains5/5.

### 2026-10-11 — P25 current API37 whole default suite passed

- Serialized unchanged API37 default retry passed **OK (27 tests), 572.785s**, with all27
  per-case successes and no failure/skip. Together with Samsung's27/27 and the authenticated
  five-case graph, this verifies the stated post-fix regression scope. Earlier intermittent
  practice/focus failures remain recorded; no unsupported root cause or universal stability
  claim is inferred from the final successful run.
- Invocation: `adb -s <api37> shell am instrument -w -r -e notAnnotation
  com.passkeycompass.security.RequiresDisposableCredential -e timeout_msec 420000
  com.passkeycompass.releaseqa.test/androidx.test.runner.AndroidJUnitRunner`.
- **Next:** execute available isolated real SAF/process-restart verification, then restore
  session-created emulator settings and synchronize the completion/release/security docs.

### 2026-10-11 — P25 isolated SAF return synchronization

- Confirmed the emulator had only session QA packages, then invoked
  `python3 tools/verify_device_journeys.py --serial <api37> --synthetic-emulator-pin-env
  PC_QA_SYNTHETIC_PIN --only all` with the emulator-only disposable input supplied through
  that environment variable. No physical credential automation or existing vault access.
- SAF selection ran2 tests: cancellation passed; export/verify/restore failed returning
  from the system Save action with `No compose hierarchies found` (74.924s total). The
  fail-closed controller stopped before process-death probes; those have not run yet.
- The test's bounded `waitForText` now allows an empty Compose-root collection while
  DocumentsUI returns, instead of throwing immediately. The15s deadline and required
  locked/authorized states remain. This is test synchronization only, verification pending.
- **Next:** rebuild the isolated test APK and rerun the selected SAF/process controller.

### 2026-10-11 — P25 real SAF and foreground process-death evidence

- Isolated test APK rebuilt (18s). Corrected controller run passed the complete real SAF
  pair **2/2, 90.567s**: export/key ceremony/verification/restore and cancellation through
  Android's document picker backed by the isolated test provider.
- Foreground editor preparation reached `editor-ready`; controller verified the owned
  PID, intentionally killed it, observed a new locked process/secure window/clean saved
  state, then passed the authenticated cold-restart assertion **1/1, 12.818s**. The killed
  preparation is not a JUnit pass and does not simulate natural low memory or power loss.
- The subsequent no-restart background-restore preparation failed bootstrap unlock at
  its30s callback deadline (45.273s test). It never reached `restore-ready`, so no background
  process-death pass is claimed for that attempt. Production behavior was not changed.
- **Next:** isolate the process-only retry; preserve this mixed result and its exact scope.

### 2026-10-11 — P25 process-only retry and synthetic input prerequisite

- Process-only retry again passed foreground death and authenticated cold restart
  (**1/1,12.166s**). Background preparation reached `restore-ready`; the controller
  verified session revocation on Home, killed the owned process, and confirmed the same
  OS-saved task/Bundle restored into a new locked secure process without sensitive state.
- Its final fresh-authentication assertion timed out (**40.668s**). Therefore background
  death/locked-state observations pass, but the complete background restart journey does
  not yet pass. The script correctly returns failure rather than accepting partial evidence.
- Synthetic emulator prompt input now waits for the actual focused Android EditText, bounded
  to10s, instead of relying on a500ms sleep after window focus. The physical path remains
  manual. This adds an explicit input prerequisite; the cause of earlier timeouts is not
  established until the changed fixture is verified. No production authorization changes.
- **Next:** rebuild and rerun process-only with the strengthened input prerequisite.

### 2026-10-11 — P25 API37 synthetic prompt control diagnosis

- The proposed focused-EditText prerequisite was invalid for API37: it failed before input
  (16.654s). A bounded diagnostic retry (16.452s) inspected only public view class/resource/
  focus metadata, never credential text, and confirmed a Compose `cred_pin_pad` plus
  `key_enter` control instead of EditText. Removed the invalid assumption and diagnostic.
- API37 emulator automation now waits for that actual SystemUI keypad, taps public numeric
  buttons and confirms through the observed enter control. Older emulator behavior and
  manual physical authentication remain unchanged. Input gating is bounded and no prompt
  text/entered credential is logged. **Verification pending**; earlier timeout causes are
  not conclusively attributed solely to this input race.
- **Next:** rebuild, run the SAF pair and both process probes with their final authenticated
  cold-restart checks. Keep any unresolved scope explicit rather than retrying into a claim.

### 2026-10-11 — P25 complete selected recovery/process controller passed

- Rebuilt isolated test APK (16s). With observed API37 keypad controls, `--only all`
  now passes end to end: real SAF pair **2/2,98.541s**, foreground owned-process death
  followed by authenticated cold restart **1/1,15.253s**, and background restore-entry
  death/same OS-saved task restoration followed by authenticated restart **1/1,13.664s**.
- Controller confirmed new locked processes, secure windows, revoked sessions/navigation,
  empty sensitive restore state and real saved-Bundle canary exclusion. Both deliberately
  killed preparation probes are observations, not successful JUnit cases. Earlier failures
  remain in this history; natural low memory, physical power loss and other OEMs are separate.
- Production source is unchanged since the clipboard/shell/generator fixes. Test-only
  polling and native credential control selection address observed automation boundaries.
- **Next:** current actual recovery-screen Copy/key-loss cases, final evidence synchronization
  and cleanup of this session's isolated packages/display/credential settings.

### 2026-10-11 — P25 current regression checkpoint, artifact identity and cleanup

- **Completed for the stated local/default-device/authenticated-API37/recovery-process scope.**
  P25 as a whole remains in progress; all open gates are retained in `COMPLETION_CHECKLIST.md`.
- Current actual recovery-screen Copy/external paste/locked return and missing-device-key
  cases passed together **OK (2 tests), 58.056s**. Final default-debug lint reran successfully
  (27s), report directly confirms 0 errors/0 warnings. Final packaged verifier passes.
- Unsigned APK: `app/build/outputs/apk/release/app-release-unsigned.apk`, 4981057 bytes,
  SHA-256 `9fa37ab9ef803e2de6441aafb24535994d9a539f7f9be046b73c5c3e8c0a3bfe`.
- Unsigned AAB: `app/build/outputs/bundle/release/app-release.aab`, 6250748 bytes,
  SHA-256 `936cb625611c02484313a5f8dc6fe4ab1fe8d68f56de50eacf2d8b8a3a0aa6fd`.
- OSV report: 2026-10-11T14:06:21.880950+00:00, 131 queried components, no known advisories;
  inventory SHA-256 `ecc7887023d0ce214efa4a28a1e9d3e10e69081a96a15a9762ff5ff18e55ab17`.
  The report is an exact-version database lookup, not exhaustive vulnerability coverage.
- Removed session-created `.releaseqa` app/test packages on emulator/Samsung and
  `.verification` app/test packages on emulator; all six uninstalls succeeded. Cleared
  only the session-created emulator lock credential. Restored emulator native 1080x2400,
  density420, font scale1.0, accelerometer rotation1 and user rotation0; disabled test
  stay-awake (readback0). Timeout remains600000ms because its original value was not saved.
- An unscoped Samsung package-list read encountered a restricted secondary profile.
  Owner-user (`--user 0`) readback confirms only the existing preview remains; no restricted
  profile data was accessed. Emulator owner-user has no Passkey Compass QA packages.
- Updated README/context section56, security/release/classroom guides and completion
  checklist with current scope. Kept original failures, reference archives and generated
  evidence/artifacts; no Git initialization/upload, production signing or publishing occurred.
- **Resume:** API30/API35 compatibility, signed minified delivery/update/bundletool rehearsal,
  then coordinated physical authenticated/TalkBack/provider/cross-device coverage. Independent
  review and publisher/license/signing inputs remain separate unclosed gates.

### 2026-10-12 — P25 finalization resumed; Samsung failures under investigation

- **Status:** In progress; changed test fixture is verification pending.
- Samsung API33 became available. The first `ANDROID_SERIAL=<samsung> ./gradlew
  :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.timeout_msec=420000
  --max-workers=2 --no-daemon` failed in 5m23s: 27 cases, one second-clipboard-write failure,
  zero skips. Gradle connected testing removed its debug/test installations afterward.
- Explicit `:app:installDebug :app:installDebugAndroidTest --max-workers=2 --no-daemon`
  restored those synthetic packages; focused direct instrumentation reproduced the second
  write failure (56.232s). An experimental 200ms readback retry failed (13.082s) and was
  fully reverted. Scalar diagnostics confirmed an absent readback, not its cause; the
  earlier commentary attributing this conclusively to an OEM expiry race was premature.
- Further focused attempts failed (50.869s absent readback; 16.932s/8.168s focus prerequisite;
  64.103s stable-empty focus prerequisite). Test changes temporarily relaxed focus to
  RESUMED and added a 2s empty observation. That fixture passed once (130.807s), but relaxed
  focus can confuse Android-denied clipboard reads with emptiness. This is not accepted as
  final expiry evidence; restore trustworthy read prerequisites before further acceptance.
- The changed whole-suite retry failed in 9m11s: 27 cases, one Welcome-readiness timeout
  (`PublicLayoutInstrumentedTest.kt:38`), no skips; clipboard cases passed in that run.
  These are distinct results, not a whole-suite pass. Unscoped package listing hit Samsung's
  restricted secondary profile; owner-user readback showed the existing preview only.
- Production clipboard source is restored to its prior implementation. No user vault was
  intentionally cleared; use `.releaseqa` and explicit serial/owner-user installs from here.
- **Next:** reliable focused clipboard observation and public-layout prerequisites; install
  bundletool and disposable compatibility emulators in parallel with hardware diagnosis.

### 2026-10-12 — P25 trustworthy Samsung whole-suite pass and delivery tools

- **Completed — stated Samsung default scope:** hardened clipboard fixture samples only
  with unlocked keyguard AND focused window, requires 2s of stable observed emptiness and
  preserves the bounded deadline/resumed lifecycle. Unfocused reads never count as expiry.
  Added public Welcome scalar-only failure diagnostics and a test-only keep-screen-on flag.
- Rebuilt isolated `.releaseqa` app/test with `./gradlew :app:assembleDebug
  :app:assembleDebugAndroidTest -PcompassDebugSuffix=.releaseqa --max-workers=2
  --no-daemon --console=plain` (26s). Explicit owner-user `adb install --user 0 -r -t`
  installed both. Focused Welcome + clipboard pair passed **2/2,136.426s**.
- Whole direct Samsung run `adb -s <samsung> shell am instrument --user 0 -w -r
  -e notAnnotation com.passkeycompass.security.RequiresDisposableCredential
  -e timeout_msec 420000 com.passkeycompass.releaseqa.test/androidx.test.runner.AndroidJUnitRunner`
  passed **27/27,514.79s**, all per-case successes and no skips. This supersedes the failed
  whole runs for the stated default scope without asserting a proven OEM root cause.
- Installed bundletool1.18.3 and API30/API35 ARM64 Google APIs images. Homebrew avdmanager
  initially resolved the wrong SDK root; installing `cmdline-tools;latest` inside the actual
  SDK and invoking its avdmanager created `Compass_P25_API30` and `Compass_P25_API35`.
  API30 boot completed on emulator-5560. A synthetic credential setup succeeded but the host
  message validator expected different wording; verify credential before rerunning setup.
- `bundletool validate --bundle=app/build/outputs/bundle/release/app-release.aab` passed.
  `bundletool build-apks --bundle=app/build/outputs/bundle/release/app-release.aab
  --output=app/build/outputs/p25-rehearsal-universal.apks --mode=universal` passed, using
  the existing Android **debug test certificate**, not a publisher signing identity.
- **Next:** API30/API35 execution and minified delivery/install/update runtime assertions.

### 2026-10-12 — P25 minimum/representative API default suites pass

- **Completed — API30/API35 default compatibility scope:** the same hardened27-case suite
  passed on API30 **27/27,520.91s** and API35 **27/27,556.369s**. Each direct run selected
  `notAnnotation=com.passkeycompass.security.RequiresDisposableCredential`, timeout420000,
  runner `com.passkeycompass.releaseqa.test/androidx.test.runner.AndroidJUnitRunner`.
  Host checked both `OK (27 tests)` and exactly27 per-case success codes; no skips/failures.
  Both are newly created ARM64 Google APIs emulators with synthetic screen locks.
- **Implemented — verification pending:** added an opt-in, emulator-allowlisted
  `ReleaseDeliveryJourneyTest` that drives the separate actual `com.passkeycompass` release
  app via UI Automator. It checks expected version/certificate, rejects debug/testOnly,
  creates a synthetic account and asserts authenticated reopen/password persistence before
  and after an external same-certificate install/update. It never accesses app-private files
  or injects a substitute authentication/session. Release package visibility is test-only.
- New instrumentation compiled/packaged (29s). Bundletool-generated universal release APK
  installs on API30 and apksigner verifies its Android Debug rehearsal certificate.
  Certificate SHA-256: `caca274e9d65a6986b2460979f900898b33a759a85eb3a3db7dd2b41e0bd4e44`.
  This is test signing, not publisher authorization.
- **Next:** execute release create/update checks, positive-auth compatibility, then final
  lint/artifact/evidence checks and coordinated physical authentication/accessibility gates.

### 2026-10-12 — P25 positive-auth pass; delivery/UI fixture corrections

- API35 explicit manager/native credential cases passed **4/4,74.696s** (setup/reopen,
  restore/preference/key-loss, native binding/wrong-AAD and early-AAD negative control).
  `verify_release.py --apk app/build/outputs/p25-delivery-v1/universal.apk --require-signed
  --build-tools <sdk>/build-tools/36.0.0 --report app/build/reports/p25-delivery-v1-verification.json`
  passed including signature verification and131 runtime components.
- Release black-box runtime initially failed its AVD-name prerequisite (0.416s): API30
  exposes `ro.kernel.qemu.avd_name`, API35 `ro.boot.qemu.avd_name`; allowlisted fallback added.
  Package metadata then failed twice before UI: instrumentation runs under the QA target UID,
  so test-APK queries and temporary shell permission adoption did not provide visibility on
  API30. Removed both approaches; added exact release-package visibility in debug-only manifest.
- Minified release setup then succeeded, but unconditional Back after UiAutomator `setText`
  left the editor when no IME was shown (32.788s). Now Back is conditional on actual IME state.
  Reset only this session's owned synthetic production-ID installation on the disposable API30
  emulator for a fresh create fixture. Next attempt saved/reopened/revealed the correct account,
  then failed on stale accessibility Back node (29.288s); bounded selector re-resolution added.
- API35 authenticated full graph ran5 cases (243.622s):4 passed, CRUD timed out at a saved
  account row below the shorter411×731dp lazy-list viewport. Added explicit count/scroll-to-row
  prerequisites rather than requiring an uncomposed item to appear. Production source unchanged.
- **Status:** fixture changes implemented — verification pending. **Next:** final release
  create phase, whole authenticated graph and same-certificate higher-version delivery update.

### 2026-10-12 — P25 release update and manual Samsung continuation

- API30 release create/cold reopen/exact-password/manual-lock passed **1/1,40.75s**.
  Corrected API35 authenticated whole graph passed **5/5,241.228s**. API30 applicable
  real-credential cases passed **3/3,52.418s**; the API31+-only early-AAD control is outside
  the API30 selection, not counted as an executed or skipped success.
- Built version2/name1.0.0-rc1 with `./gradlew :app:assembleRelease :app:bundleRelease
  -PcompassVersionCode=2 -PcompassVersionName=1.0.0-rc1 --max-workers=2 --no-daemon --quiet`.
  Bundletool generated default split and universal `.apks` sets with the same rehearsal key.
  In-place v1 universal→v2 split installation on API30 retained the real vault and passed
  authenticated exact-password/explicit-lock verification **1/1,24.544s** without data clear.
- API35 initial release create saved data but failed locating the account after prompt
  (86.323s). Added an explicit vault-return prerequisite before any scroll. Further verify
  reached the correct password but failed final Lock (39.389s); clickable-ancestor targeting
  then passed v1 verification **1/1,17.775s**. V2 split install preserved the password but
  failed immediate post-Hide assertion (17.813s); now waits for Show-password semantics and
  absence of plaintext. Subsequent final-Lock failure (37.802s) retained. Public-state-only
  UI observation showed Settings/Lock still visible, so the fixture now dispatches the public
  accessibility ACTION_CLICK on the resolved button instead of moving scroll coordinates.
  No production change or successful complete API35-update claim yet.
- User confirmed availability for manual Samsung prompts. Full five-case physical graph:
  **4 pass/1 fail,134.119s**; native landscape1333×728dp/font1.1 IME/layout, CRUD/copy/lock,
  background/recreation/saved-state and navigation passed. Inactivity failed foreground
  lifecycle prerequisite; unchanged focused retry also failed (58.475s). Added scalar
  lifecycle/elapsed/configuration/power/keyguard diagnostics without weakening assertions.
- Samsung original readback before further setup: stay-awake0, screen timeout600000,
  accelerometer rotation1, user rotation1. No setting has been changed in this entry.
- **Status:** release/API35 click and physical inactivity diagnostics verification pending.
  **Next:** resolve these current failures, then real physical recovery and final packaging.

### 2026-10-12 — P25 physical graph and signed split-update verified

- **Completed — physical authenticated five-case scope:** focused strict Samsung inactivity
  passed **1/1,79.514s**, followed by the complete five-case manual-authenticated graph
  **5/5,153.843s**. Foreground/zero-extra-input assertions remain intact; no weakened idle
  proof. Native landscape1333×728dp/font1.1 layout/real-IME Save and erase cancellation pass.
  Earlier failed runs remain documented; no conclusive cause inferred from passing retries.
- **Completed — signed minified API30/API35 split-update scope:** API35 v2 exact-password/
  hide/Settings/manual-lock verification now passes **1/1,16.774s**, after the earlier API30
  v2 pass24.544s. The same pre-update synthetic vault survives v1 universal→v2 split delivery
  on both devices, with expected version and same-certificate checks plus fresh authentication.
- Final click correction uses bounded traversal of public Compose accessibility descendants
  and ACTION_CLICK on the actual button. Framework find-by-text did not enumerate virtual
  descendants (9.95s prerequisite failure); no production callback/authorization was bypassed.
  Release source has no test hooks. Installed artifacts retain the Android Debug rehearsal
  certificate and do not establish a publisher-authorized signing identity.
- **Next:** physical real SAF/recovery/Copy/process controller; final local lint, signed
  universal candidate and evidence package. Broader external review/biometric/provider gates
  remain explicitly tracked rather than silently reclassified as passes.

### 2026-10-12 — P25 current physical SAF and foreground process checks

- Rebuilt verification APK/test with `./gradlew :app:assembleDeviceVerification
  :app:assembleDeviceVerificationAndroidTest -PcompassTestBuildType=deviceVerification
  --max-workers=2 --no-daemon --quiet`.
- `python3 tools/verify_device_journeys.py --serial <samsung> --manual-authentication --only all`
  passed real SAF export/verify/restore and cancellation **2/2,74.526s** with manual system
  authentication. Foreground owned-process SIGKILL/new locked process/saved-state checks
  passed, followed by fresh authenticated cold-reopen **1/1,6.605s**.
- Background preparation timed out returning from the selected sample file (25.857s,
  line489); the controller correctly failed before claiming background death. Added typed
  restore-step/problem/selected/open/lifecycle/foreground diagnostics, never URI/key/text.
  The killed foreground preparation is an observation, not a passing JUnit case.
- V2 universal candidate extraction and required-signature/artifact verification passed:
  `python3 tools/verify_release.py --build-tools <sdk>/build-tools/36.0.0
  --apk app/build/outputs/p25-delivery-v2/universal.apk
  --bundle app/build/outputs/bundle/release/app-release.aab --require-signed
  --report app/build/reports/p25-delivery-v2-verification.json`.
- **Next:** diagnosed process-only rerun and current physical Copy/key-loss cases.

### 2026-10-12 — P25 physical process controller passes; final fixture checks

- Process-only Samsung controller now passes both foreground and background sequences,
  including actual same OS-saved task/Bundle restoration and authenticated cold reopen
  **1/1,7.72s** and **1/1,7.753s** respectively. No assertion was relaxed. Background's
  earlier picker-return timeout is retained; diagnostic rerun did not establish its cause.
- Current physical Copy + synthetic key-loss pair ran2 cases (45.493s): key-loss passed;
  Copy timed out awaiting picker return to locked state, before its third authentication.
  Strengthened `clickSystem` to reacquire a node and require stable, nonempty visible bounds
  across250ms before touch injection. Copy/picker verification pending after this change.
- API30 authenticated graph ran5 cases (208.489s), four passed; navigation failed solely
  UiAutomator `pressBack()`'s boolean return assertion. The test now checks the actual bounded
  IME-disappearance result and retained draft before navigating; neither behavioral assertion
  is removed. Full API30 graph rerun pending. No production source changes.
- **Next:** execute updated picker Copy/key-loss and API30 graph; final local/artifact checks.

### 2026-10-12 — P25 compatibility closure and authorized permanent signing

- Physical recovery Copy/key-loss pair passes **2/2,30.276s** after stable picker-node
  reacquisition. API30's prior navigation injection-return failure is resolved by asserting
  actual IME disappearance/draft preservation. A subsequent full run failed rich-annotation
  equality despite identical query characters (185.536s); exact-character comparison preserves
  the intended query assertion. Final API30 authenticated whole graph passes **5/5,204.361s**.
- Samsung current authenticated2x-text portrait **1/1,23.553s** (800×1261dp) and landscape
  **1/1,21.586s** (1333×728dp) pass real-IME Save/dialog/erase-cancellation assertions.
  Original font/rotation restored in host `finally`: font1.1, accelerometer1, user rotation1.
- User explicitly chose **Create protected key**: authorized creating a permanent signing
  keystore outside the project and storing its random password in a protected credential manager. No
  production password or keystore is to enter source, CLI arguments, output or progress logs.
- **Status:** permanent signing/delivery In progress. Earlier test-signed artifacts retain
  their rehearsal designation. No Play submission or independent-review claim follows.
- **Next:** implement/run protected signing setup, signed versioned APK/AAB, final artifact
  verification and actual signed delivery on disposable targets before installing on hardware.

### 2026-10-12 — P25 protected signing initialized and baseline executed

- **Implemented and locally verified:** `tools/release_signing.py` initializes once without
  overwriting existing material, stores a64-character random password in macOS Keychain via
  stdin, generates an RSA4096 PKCS12 key outside source with directory0700/keystore0600,
  and builds using PC_RELEASE_* environment variables with configuration cache disabled.
  Bundletool receives the password through `/dev/stdin`, never argv or a password file.
  Initial4 safety-boundary tests passed; added a fifth for bundletool's stdin boundary.
- User-authorized keystore is stored outside the repository and protected by the owner's
  credential manager. Exact paths, credential-manager identifiers and certificate fingerprints
  are intentionally omitted from tracked documentation. This is a new local owner-authorized
  signing identity, not Play enrollment.
- `python3 tools/release_signing.py build --version-code 1 --version-name 1.0.0-rc1`
  passed (1m42s); signed APK/AAB and owner-signed universal delivery set generated.
  Replaced only the owned disposable-emulator rehearsal installs (never hardware vaults).
  Owner-signed create/cold reopen/password/manual lock passes API35 **1/1,42.271s** and
  API30 **1/1,32.12s**. API30 first hit a stale editable node (15.554s); bounded field
  re-resolution fixed the fixture, then the owned empty test installation was recreated.
- Final build defaults now versionCode2/versionName1.0.0; explicit version overrides remain.
- **Status:** final owner-signed version2 build/update/evidence verification pending.
- **Next:** final signed build, same-key update on both emulators, artifact checks and hardware install.

### 2026-10-12 — P25 owner-signed 1.0.0 verified and installed

- **Completed — signed build/runtime and available local/device scope.** P25's broader external
  review/provider/hardware/publication gates remain open; none is represented as executed.
- `python3 tools/release_signing.py build --version-code 2 --version-name 1.0.0` passed
  **2m13s**,97 tasks (20 executed/77 up-to-date). `python3 tools/release_signing.py apks
  --output app/build/outputs/owner-signed-1.0.0.apks` generated permanent-key split delivery.
  Same-key upgrade of the existing owner-signed baseline retained vault/password and passed
  complete verify/explicit-lock cases on API30 **1/1,23.091s** and API35 **1/1,24.227s**.
- Final `verify_release.py --build-tools <sdk>/build-tools/36.0.0
  --apk app/build/outputs/apk/release/app-release.apk
  --bundle app/build/outputs/bundle/release/app-release.aab --require-signed
  --report app/build/reports/final-release-verification.json` passed and records version2/1.0.0.
  `jarsigner -verify app/build/outputs/bundle/release/app-release.aab` reports jar verified;
  `bundletool validate --bundle=app/build/outputs/bundle/release/app-release.aab` passed.
- `SSL_CERT_FILE=/etc/ssl/cert.pem python3 tools/verify_dependencies.py` passed at
  2026-10-12T14:35:56.768244+00:00,131 components/no known advisories. Inventory digest remains
  `ecc7887023d0ce214efa4a28a1e9d3e10e69081a96a15a9762ff5ff18e55ab17`.
- Final `./gradlew :domain:test :core:test :data:testDebugUnitTest :app:testDebugUnitTest
  :app:compileDebugAndroidTestKotlin :app:lintDebug -PcompassDebugSuffix=.releaseqa
  --max-workers=2 --no-daemon --console=plain` passed **51s**,87 tasks (13 executed/74 up-to-date).
  JVM tasks reused156 green results, not a fresh156 execution. Lint XML has zero issues.
- `python3 -m unittest discover -s tools -p 'test_*.py'` passes **28/28**. New export helper
  requires correct version, exact verified hashes/signature, fresh inventory-matched clean
  advisory evidence and mapping/docs before atomic export; no private signing material enters it.
- Installed the final signed APK on Samsung only after confirming its main package was absent.
  Launch passed (`Status: ok`, cold1771ms). User reported **All checks passed** for TalkBack
  setup/fake account/detail/password show-hide/Recovery sample/Settings on that signed app.
  This is explicitly owner-reported acceptance, not agent audio inspection.
- Readback: accessibility disabled0/services empty, font1.1, automatic rotation1/user rotation1.
  Samsung secure credential status0; strong-biometric status12/unavailable. Broader biometric
  invalidation needs another capable device; no hardware-biometric pass is claimed.
- Cleanup: owned emulator release/QA apps and synthetic credentials removed, stay-awake off,
  API30/API35 emulators stopped. Samsung USB disconnected during first cleanup attempt; user
  reconnected, all4 QA/test package removals succeeded. Owner-user package list now contains
  only `com.passkeycompass` and the pre-existing `com.passkeycompass.preview`.
- Final APK4993341 bytes, SHA-256
  `962ade59c626e0376845e22e393f1111342700451be07e4df46a9deebd6ab71b`.
  Final AAB6279542 bytes, SHA-256
  `7ad4e1818209551d8b38ac5a51cdfdad1b24b63bfa2c21ff31d3cc32f352a6a3`.
- Updated handoff, context57, checklist, security/release docs and READMEs. **Next:** run the
  final evidence exporter and verify its output identities before declaring packaging complete.

### 2026-10-12 — P25 final delivery package verified

- **Completed — signed 1.0.0 installation/evidence handoff.**
- `python3 tools/export_release_evidence.py --output ../releases/PasskeyCompass-1.0.0`
  passed and atomically published the APK/AAB, mapping, signature/advisory reports, security
  evidence, handoff and execution-history snapshot, plus **157 source-file SHA-256 identities**.
  Every copied member was digest-checked before publication. No signing key/password exported.
- `shasum -a 256 ../releases/PasskeyCompass-1.0.0/PasskeyCompass-1.0.0.apk
  ../releases/PasskeyCompass-1.0.0/PasskeyCompass-1.0.0.aab` exactly matches the final verified
  hashes above. Delivery folder is ignored and survives ordinary Android Gradle cleanup.
- Final state: permanent signed app remains installed on Samsung alongside the existing
  preview; temporary QA packages removed; synthetic emulator apps/credentials cleaned and
  emulators stopped. No failed current selected check is represented as a pass; historical
  failed attempts remain in this log. Public-distribution/external-review gates remain open.
- **Resume:** use `RELEASE_HANDOFF.md` for this installation and future same-key builds.
  Coordinate capable biometric hardware, the remaining external matrix, independent review
  and publisher/Play inputs before public distribution; no additional feature phase is required
  for this stated signed-app handoff.

## Template for each future execution entry

### YYYY-MM-DD — Pxx: phase name

- **Status:** In progress / Implemented — verification pending / Completed / Blocked.
- **Scope and changes:** What was actually implemented; relevant source paths.
- **Verification:** Exact commands, outcomes and execution versus compilation.
- **Remaining/blockers:** Unfinished work, failed checks or unavailable requirements.
- **Resume action:** The precise next step. Update the current checkpoint and roadmap too.
