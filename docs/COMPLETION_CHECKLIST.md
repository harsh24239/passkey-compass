# Passkey Compass completion checklist

> [!NOTE]
> Updated 2026-10-12. **Signed 1.0.2 app update verified and installed.** Broader external and
> public-distribution gates remain open.

This is the current work queue. [`WORK_PROGRESS.md`](WORK_PROGRESS.md) retains exact executions,
including unsuccessful runs.

## Completion rules

- A build, compilation, focused retry and whole-suite device execution are distinct results.
- Re-run affected checks after SDK/dependency or production changes. P18–P24 results
  remain historical evidence, not automatic approval for P25's target SDK 37/Tink update.
- Record pass, pending, blocked or accepted limitation with the evidence and scope.
  No category is silently omitted. No finite test matrix proves all possible failures.
- Use synthetic fixtures and isolated `.releaseqa` / `.verification` packages on hardware.
  Never clear an existing user/debug/preview vault to obtain a passing test.
- Play submission and GitHub upload are deferred. Future release preparation is active.

## Local correctness and build

- [x] Domain/core/data/app JVM evidence: 9/18/75/68 tests (170 total), with zero
  failures, errors or skips. P27 reran 68 app tests; unchanged suites were up to date.
- [x] P27 debug/default and deviceVerification app/test compilation/packaging.
- [x] Owner-signed minified version 4/name 1.0.2 APK/AAB, lint 0/0, packaged
  permissions/exported components, backup exclusions, licenses, 131 runtime components and
  16 KB alignment. Artifact hashes
  are retained in the current handoff and generated release-verification report.
- [x] Python tooling tests: 30/30, including signing secrecy/non-overwrite and versioned evidence export.
- [x] Current exact-version Android OSV scan: 131 components, no known advisories.
  Database coverage is not exhaustive; signed-release-time rescan remains required.
- [x] Root preview frozen install, build, typecheck and npm advisory scan (P25 before any
  later web changes). The immutable original archive is historical, not a deploy target.

**P27 local/device delta:** Signed 1.0.2 build (2m 14s), 68 app JVM tests, 30 Python tests, lint 0/0 and
fresh artifact/advisory checks pass. Seven focused API35 cancellation/public/provider tests pass.
Actual minified About shows version 1.0.2 (code 4); Samsung same-UID in-place update and launch pass.

**P26 local/device delta:** Signed 1.0.1 build (2m 8s), 66 app JVM tests, 30 Python tests, lint 0/0 and
fresh artifact/advisory checks pass. Two Samsung UI and five platform cases pass; the interrupted
Samsung password-expiry case passes on API35. Same-key Samsung in-place update/launch and API35
bundletool split smoke launch pass. Exact commands/failures are in `WORK_PROGRESS.md`.

**Earlier P25 final local scope:** signed build 2m 13s; final JVM/instrumentation
compilation/lint 51s (JVM tasks up to date, not newly executed 156 tests), lint 0/0,
required-signature artifact checks and fresh 131-component OSV scan pass. Bundletool 1.18.3 validates and generates delivery
APKs with the owner-authorized certificate. Root TypeScript/Vite/audit checks also passed today.

## Functional and device matrix

P26/P27 rechecked their focused deltas above. Whole-device/authenticated matrices below retain
their P25 execution scope and were not all repeated for 1.0.2.

- [x] Current 27 default cases on API37 (572.785s) and Samsung API33 (508.509s), zero failed
  or skipped cases in the final whole runs. Earlier timeouts/focus failures remain logged.
- [x] Four explicit API37 credential/Keystore cases passed in P25 before the UI fixes:
  setup/reopen, restore/change/key-loss, crypto/wrong AAD and early-AAD negative control.
- [x] API37 authenticated CRUD/search/generator/reveal/copy/delete/manual lock full graph.
- [x] API37 foreground inactivity, background lock, recreation, navigation draft disposal
  and real Activity saved-Bundle canary exclusion; complete five-case graph 245.357s.
- [x] API37 fresh-kit ceremony/export/verification/restore and cancellation through the real
  system picker/test provider (2/2, 98.541s); actual recovery-screen Copy to another UID and
  synthetic device-key loss (2/2, 58.056s). Physical current-build manual reruns remain below.
- [x] Samsung manual-authenticated whole graph 5/5, SAF 2/2, Copy/key-loss 2/2, foreground/background
  process restart and fresh authenticated reopen. Providers remain the isolated SAF test fixture.
- [x] API30/API35 default 27/27 each and whole authenticated graph 5/5 each; applicable positive
  credential cases 3/3 and 4/4. API37 P25 evidence remains as recorded above.
- [x] Stated portrait/landscape, tablet/phone, 2x system text, keyboard-visible Save scope; close
  the previously unresolved 640×288dp/2x generator fixture rather than omitting it.
  - [x] Exact API37 640×288dp landscape/2x generator and real-IME Save (34.422s), plus
  360×640dp portrait/2x (24.438s). Samsung current 2x portrait 800×1261dp and landscape
  1333×728dp pass 23.553s/21.586s respectively; API30/API35 native phone IME/layout cases pass in their full graphs.
- [x] Owner-reported manual TalkBack acceptance on the signed app: setup/fake account/detail/
  show-hide/Recovery sample/Settings, reachable labels/states/actions. Accessibility restored off.
- [ ] Broader manual TalkBack real-backup/key-entry/restore ceremony beyond the accepted sample scope.
- [ ] Strong-biometric hardware, fallback, enrollment/credential invalidation on a capable
  disposable device. Samsung SM-P615 lacks strong-biometric capability.

## Resilience and security boundaries

- [x] Clipboard replacement, platform denial, failed writes, timer expiry and retry-on-focus
  controller checks; physical separate-UID paste and one-/five-minute focused expiry coverage.
  OS/process-death/history limitations are documented in the packaged notice. P26 scope applies.
- [ ] Wider OEM/background/process-death clipboard runtime matrix.
- [x] In-process ContentResolver denied/non-content/mismatched-readback/pre-open cancellation/
  invalid-size/write-truncate checks; P27 API35 rerun 5/5. Bounded-reader JVM cases cover stream
  cap/short reads/chunk cancellation. P27 delayed-provider UI cancellation rejects late key display.
- [ ] Real local/USB/cloud destinations and offline/revoked/provider-hang cancellation matrix.
- [ ] Key-display/key-entry/preview/authorization/commit interruptions, failed writes,
  uncertain sync/publication, low storage, cancellation and recoverable restart.
- [ ] Key-separated two-device recovery after source-key loss on current builds.
- [x] Controlled API37 and current Samsung foreground/background owned-process kills, new locked process,
  same OS-saved task/Bundle restoration and fresh-authenticated reopen. Both selected probes
  pass in one final controller run; killed preparations are not successful JUnit cases.
- [ ] Natural low-memory termination, physical power loss and real device transfer/backup
  restore. These are not covered by controlled SIGKILL or source manifest checks.
- [ ] Independent cryptographic/storage/security review with findings and retest record.
  Agent inspection and passing tests are not an independent assessment.

## Future-release readiness

- [x] Test-signing rehearsal followed by user-authorized permanent signing, APK/AAB signatures,
  bundletool validation/delivery and minified runtime on API30/API35. Signed app installed on Samsung.
- [x] Same-certificate v1→v2 split updates preserve vault/password and require fresh authentication
  on API30/API35 (23.091s/24.227s); existing compatible v1 fixture tests remain green.
- [x] Reproducible commands, verified source/artifact identities, mapping and versioned fail-closed
  evidence export. Current delivery is recorded in `RELEASE_HANDOFF.md`; previous 1.0.0/1.0.1
  folders remain immutable historical snapshots. Execution history includes unsuccessful attempts.
- [x] Owner-authorized RSA4096 signing key remains outside source and is protected by the owner's
  credential manager; no signing material is stored in the repository.
- [x] Prepared listing description/support FAQ and source-derived store-form facts in
  `PUBLISHING_PACKAGE.md`; offline policy source and actual installed version are available.
- [ ] Publisher identity, license choice, off-machine signing backup, privacy/support URLs,
  listing/screenshots and approved Data Safety/content answers (owner inputs required).
- [ ] At actual release time, recheck then-current Play/target-SDK/testing requirements,
  final advisory state and signed artifacts. No Play Console action has occurred.

## Current blockers and next action

The signed app and existing preview remain on Samsung. After USB reconnection, all four session
QA/test packages were removed. Font 1.1, rotation 1, automatic rotation 1 and accessibility-off readback
match the original settings. Newly created API30/API35 emulators have their synthetic apps and
credentials removed, stay-awake disabled, and are stopped. Samsung reports strong-biometric
status12 (unavailable), credential status0 and device secure; another capable device is required
for that gate. Independent review, broader real-provider/durability/current two-device checks
and publisher inputs remain external work. See `RELEASE_HANDOFF.md` for artifacts and signing.
