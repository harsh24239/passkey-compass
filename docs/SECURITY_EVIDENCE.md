# Passkey Compass — security evidence and review handoff

> [!WARNING]
> Updated 2026-10-12. This document contains implementation evidence; it is not an independent
> audit and does not provide MASVS certification.

Use [`PROJECT_CONTEXT.md`](PROJECT_CONTEXT.md), accepted ADRs and the immutable execution history
in [`WORK_PROGRESS.md`](WORK_PROGRESS.md) as the checkpoint source.

**2026-10-12 recovery/update checkpoint (section 59):** Owner-signed 1.0.2 (version code 4) is
installed in place on Samsung. Backup creation cancellation is available during provider I/O;
generation checks suppress a late key and owned buffers are cleared. A bounded non-cooperating
synthetic provider test verifies cancellation UI/late completion. App JVM 68/68, tooling 30/30,
seven focused API 35 cases, lint and signed artifact/advisory checks pass. Other JVM tasks were
up to date.
Actual minified release About/version readback and same-UID Samsung update/launch pass.
Publication copy is prepared; it does not supply independent review or publisher approval.

**Earlier 2026-10-12 clipboard/update checkpoint (section 58):** Owner-signed 1.0.1 (version code 3)
is installed in place on Samsung with the original UID/install identity. Copy/Clear feedback is conditional
on platform confirmation; failed writes preserve cleanup, exceptions are contained and expired
ownership retries on focus. Only non-secret ownership metadata is retained. App JVM 66/66,
Python 30/30, two Samsung UI cases, five Samsung platform cases and one API35 expiry/replacement
case pass; the interrupted physical expiry attempt remains in the log. Lint and same-key signed
artifact/advisory checks pass; bundletool split installation/launch is a smoke check. Prior full
device/authenticated matrices below are P25 evidence. No new independent audit is claimed.

**Earlier 2026-10-12 signed-app checkpoint (section 57):** Owner-signed 1.0.0 (version code 2)
was installed on Samsung. Current default 27/27 and authenticated 5/5 pass on API 30/API 35/Samsung;
applicable credential cases 3/3 and 4/4 pass on API 30/API 35. Physical SAF, recovery Copy/key-loss, controlled
foreground/background restart, 2x layouts and owner-reported signed-app TalkBack sample
walkthrough pass. Same-certificate signed v1→v2 split updates preserve vault/password and require
fresh authentication on both emulators. APK/AAB signatures, bundletool, lint 0/0, 28 Python
tooling tests and a 131-component advisory scan pass; 156 JVM evidence remains green.
Permanent private signing material is outside source and protected by the owner's credential
manager; no private signing material is included in this evidence.
Independent review, strong-biometric hardware and the broader external matrix remain open.
See `RELEASE_HANDOFF.md` and `COMPLETION_CHECKLIST.md`; earlier entries retain their dates/scopes.

**Earlier P25 scope (section 56):** current default suites pass 27/27 on API37 and Samsung
API33; real-authenticated API37 graph passes 5/5 including explicit-lock clipboard clearing,
inactivity and saved-state exclusion. Exact 640×288dp landscape/2x and 360×640dp portrait/2x
keyboard/generator fixtures pass. Real SAF pair, actual recovery-screen separate-UID Copy,
synthetic key loss and controlled foreground/background process-death/fresh-auth reopen pass
on API37. This does not establish natural LMK/power-loss, cloud providers or independent review.
156 JVM tests, 18 Python tests, lint 0/0 and unsigned packaged checks pass. Exact-Maven OSV
lookup reports no known advisories for 131 components. P25's remaining gates and prior failed
attempts are explicit in `COMPLETION_CHECKLIST.md` and `WORK_PROGRESS.md`.

**Historical P19 physical scope (section 49):** all 25 then-current default Samsung API33 cases pass
together, plus one actual recovery-screen Copy journey with three manual authentication
approvals. That journey creates/authenticates a synthetic kit, copies through the real UI,
pastes in another UID, confirms session revocation/locked return and audits saved state.
Temporary QA/verification packages were removed. The debug-suffix property supports safe
isolated physical targets; production clipboard/crypto behavior is unchanged.

**P18 local/emulator scope (section 48):** fresh 156 JVM tests and all 25 current default API35
instrumentation cases pass with zero failures/errors/skips. Fresh native debug/test/
unsigned minified APK/AAB and packaged verifier pass; lint has 0 errors/8 warnings.
The clipboard regression now pastes through an actual separate-UID foreground field,
with the source stopped. Real five-minute key expiry and password expiry/replacement
preservation pass while focused. Background/process-death/OEM cleanup and full physical
key-ceremony copying were separate at P18; P19 now verifies the selected Samsung actual
Copy journey. Background/process-death/OEM cleanup remains unverified. The test
receiver exists only in the instrumentation APK. Production security behavior is unchanged.

**P20 accessibility scope (section 50):** public 2x-text tablet and constrained-phone
layout checks pass, and authenticated tablet/phone-portrait layout/IME checks pass.
Manual TalkBack acceptance reports correct Welcome, unlock-choice and bottom-tab
announcements. Phone-landscape generator remains a narrow test-harness limitation;
TalkBack cleanup/settings/package readback then passed after USB reauthorization. This is
UX/platform validation, separate from independent security review.

The following earlier counts and device comparisons retain their historical scope.

The app remains a development build. The diagnosed early-AAD authentication defect
is fixed and verified for API35/constrained API37 scope in PROJECT_CONTEXT.md section 24;
Section 26 retains four physical Samsung vault cases including foreground timeout;
sections 27, 38 and 39 add Samsung real SAF recovery/cancellation, artificial abrupt
foreground/background process death with actual same OS-saved task/Bundle restoration,
fresh authentication and Android backup eligibility evidence.
Section 32 adds a passing isolated Samsung→vivo key-separated recovery with encrypted-
backup-only host transfer, separate key entry, fresh target restore and authenticated
reopen; broader hardware/provider/interruption evidence remains.
Normal 154-JVM baseline/20 reexecuted default API35 cases/build/lint/artifact checks pass;
app 53 JVM reran, other unchanged suites up-to-date. The isolated testOnly provider and
intentionally killed preparations are qualified separately. Vivo input issue,
broader device/interruption evidence and independent assessment remain.

## Threat boundary and key hierarchy

- Private Android storage may be copied/corrupted; portable backup bytes and providers
  are untrusted. Encryption/authentication do not prevent deletion, rollback or denial
  of service. A compromised/rooted OS or already authorized session is outside the
  confidentiality guarantee; screenshot/clipboard controls are best-effort.
- A randomized AES-GCM Keystore key requires per-operation strong biometric OR
  device credential authentication. It wraps a random 256-bit local vault key.
  Prompt preference is non-secret metadata, not an enforcement policy. Raw key
  access uses a revocable `VaultSession`; no server-held key or reset path exists.
- Each kit has a fresh random backup key, public context and random 256-bit recovery
  key. HKDF-SHA-256/Tink derives the recovery wrapping key; authenticated key capsule
  and AES-GCM snapshot bind format/context. The recovery key is never in the kit or
  retained recoverably. Review the exact framing/AAD/key separation in core sources.
- Restore authenticates/validates all records before preview, reauthenticates before
  activation, wraps a fresh local key and durably selects a staged generation.
  An already-started atomic publication/removal may finish during cancellation.

## Evidence by MASVS-oriented area

### Storage and privacy

- `EncryptedVaultRepositoryTest`, `VaultSnapshotCodecTest`, readiness/maintenance/
  generation tests: bounds, tamper/truncation/trailing bytes, ciphertext privacy,
  unknown/symlink preservation, current-check cleanup gating and revocation.
- Android storage tests execute filesystem sync, activation/readiness/cleanup with
  synthetic envelopes; they do not prove a real authenticated key journey.
- `PlatformSecurityInstrumentedTest` executes secure-window, Activity stop, stale
  callback/cancellation and owned sensitive clipboard/replacement behavior.
- Practice Compose recreation clears sample input/ceremony. Actual vault editor
  background/recreation/navigation disposal and Activity saved-Bundle canary checks
  pass on physical API36/API33. Section 27's recovery key-display/entry and actual
  incoming OS-Bundle audits pass on Samsung; abrupt foreground/background death,
  same-task restoration/locked new process/fresh-authenticated reopen pass. Canary
  exclusion is not exhaustive leak proof; other sensitive interruption states remain.
- Packaged backup exclusion rules/manifest are checked by `tools/verify_release.py`.
  Samsung runtime `bmgr backupnow` returned `Backup is not allowed` for the installed
  debug package. Full Android/OEM backup-device-transfer runtime behavior remains
  pending; package eligibility is not a transfer/restore pass.

### Cryptography and authentication

- `AuthenticatedPayloadTest`, `VaultKeyEnvelopeTest`, recovery-key/HKDF/container/
  fixture tests exercise strict framing, RFC 5869 vectors and independent v1 fixture.
  Primitive vectors do not constitute review of the whole custom protocol.
- Authentication ViewModel tests cover session ownership, late success, cancellation,
  inactivity, durable preference/authorized change and Activity rebinding.
- Default Android Keystore tests check parameters, non-exportability and rejection
  without authentication. **Early-AAD defect corrected:** the previous native fixture
  duplicated app input ordering; Keystore2 cached its pre-authentication denial.
  Unchanged AAD now reaches the returned Cipher after prompt success. Actual manager
  setup/account persistence/unlock and restore/content/unlock/authorized change/missing-
  key recovery, native roundtrip/wrong-AAD/fresh unauthenticated use and old-order
  control pass in four interactive cases on API35 and constrained API37. The latter
  disabled optional Google background packages only in a disposable AVD to avoid
  startup ANRs; it is not stock/hardware/OEM evidence. See ADR-007/section 24.
  Three actual vault UI/lifecycle journeys pass on physical API36, all four on
  Samsung API33 with manual restore/unlock prompts. Real one-minute foreground
  timeout passes on controlled API35 and Samsung API33 with zero extra input.
  Unexpected vivo touchscreen callbacks remain its device-specific blocker.
  Section 27 adds real recovery/restore picker/authentication on Samsung through a
  synthetic DocumentsProvider; selected actual process-death states pass. Artificial
  process-death recheck and package backup exclusion also pass. Biometrics/enrollment/
  invalidation, natural LMK/power-loss, full Android transfer and broader provider/API/
  OEM/interruption work remain;
  sections 25–32 define isolated-fixture and exact execution scopes. Section 32's
  Samsung→vivo cross-device recovery passes in the isolated physical testOnly scope;
  section 33's Samsung synthetic key-loss check passes, while hardware biometric/
  enrollment/invalidation execution remains separate because strong biometric
  capability is unavailable on that tablet.

### Platform, network and code

- The launcher is the app's only unrestricted exported component; the AndroidX
  profile installer receiver is permission-protected by platform `DUMP`. Startup
  provider is unexported. Review changes against the packaged manifest contract.
- No INTERNET permission, analytics/ad/crash-upload SDK or automatic link fetch.
  SAF-selected external providers and explicitly opened browsers have separate policies.
- R8/resource shrinking, debug/test-host exclusion, production inventory/license
  assets and 64-bit native/zip alignment are local build checks. Signed minified
  runtime and delivery APKs remain separate. P25 adds exact-version OSV lookup; broader
  reachability, independent assessment and final-release advisory review remain separate.
- Section 27 confirms verification Activity/probe/DocumentsProvider/testOnly exclusion
  from normal manifests and coroutine-test-handler exclusion from debug/release
  runtime configurations. Only `.verification` carries the DUMP-protected scalar/
  bundle/render/self-death probe and MANAGE_DOCUMENTS-protected synthetic provider.

### Durability and recovery

- Generation/local-write/readiness/cleanup JVM failure-injection tests cover
  pre-publication, atomic replacement, uncertain directory sync, revocation and retry.
- Synthetic-provider Android tests exercise truncate/write/readback, denial, mismatch
  and cancellation; no real cloud-upload/external-picker guarantee is claimed.
- Samsung real Android create/open picker, encrypted descriptor export/readback,
  separately entered key confirmation/current readiness, bad-key error/authenticated
  preview/explicit replacement/new generation/locked restore/reopen/readiness reset
  and cancellation pass in section 27 (**2 JUnit cases, 50.806s**). Provider is isolated
  synthetic ciphertext; readback is not proof of completed cloud upload.
- External host independently observes old-PID disappearance/new locked process after
  testOnly self-SIGKILL. Background uses `am instrument --no-restart` to retain the
  real OS-saved task/Bundle. Cold-reopen assertions pass separately (9.096s/7.152s);
  killed preparations are not JUnit passes. This is abrupt death, not natural LMK.
- True power loss, device-loss, multi-API/OEM and retention/rollback consequences
  need hands-on assessment. The selected Samsung→vivo loss/recovery fixture passes
  with separately held key entry, but it uses an isolated synthetic provider and does
  not establish cloud/provider or Android transfer behavior. Historical/retained
  backups remain valid for their own snapshots; cleanup is not physical erasure or
  external deletion.
- Section 28 adds six local transfer-boundary tests and two-device testOnly journeys.
  Section 32 records the completed Samsung→vivo source/receiver result. The host
  controller is explicitly key/credential-free and only transfers encrypted bytes/
  public receipt metadata.
- Section 29 bounds `BackupDocumentWriter` inputs before provider access and adds an
  instrumentation assertion that invalid empty/oversized inputs do not open a provider.
  The real-time staged cross-device fixture does not inspect UI hierarchy/key content;
  Section 32 records its selected physical execution.
- Section 30 strengthens source/receiver completion assertions and owned cleanup in the
  real-time fixture. Section 32 confirms authenticated readiness/digests/counts/provider
  I/O, source-key absence, fresh target key and readiness reset on the selected
  Samsung→vivo journey. Broader provider/OEM/interruption matrices remain.

## Independent reviewer deliverables

The reviewer should inspect key generation/zeroization limits, nonce/AAD separation,
container/parser bounds, session/lifecycle/saved-state boundaries, symlink/path handling,
TOCTOU selection/revision proofs, concurrency, atomic publish/fsync ambiguity,
recoverability and cleanup ordering. Reproduce the historical early-AAD failure and
retest the corrected positive/negative credential boundary and all reported
failure-injection boundaries, then assess release artifacts
and external provider/backup/device-loss behavior using the missing device matrix.

Record reviewed source/artifact identities, tools/devices, exact procedures, findings,
severity, remediation/retest evidence and accepted limitations. No human independent
review or external certification has occurred. Agent/static inspection, build success
and cryptographic library use must not be presented as those deliverables.
