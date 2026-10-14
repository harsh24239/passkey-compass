# Passkey Compass 1.0.2 — signed app handoff

> [!NOTE]
> **Release:** 1.0.2 · **Version code:** 4 · **Application ID:** `com.passkeycompass`
>
> **Prepared:** 2026-10-12

This handoff describes the signed evaluation artifact and its verified scope. It is not an
independent security audit or a Play Store approval.

## Installable artifacts

The owner-signed, minified app is installed as an in-place update on the Samsung API33
tablet. Package metadata confirms the original UID and first-install time. The existing
preview is separate. Session QA apps were removed and the owned emulator stopped.

The portable delivery folder is `releases/PasskeyCompass-1.0.2/` at the workspace root:

- `PasskeyCompass-1.0.2.apk` — directly installable Android 11+ app.
- `PasskeyCompass-1.0.2.aab` — signed app bundle for future distribution preparation.
- `MANIFEST.json` — artifact hashes and exact native source-file identities.
- `mapping.txt` — retain with this version for interpreting minified stack traces.
- Release/advisory reports, security evidence and execution-history snapshot.
- `PUBLISHING_PACKAGE.md` — prepared listing/support copy and owner inputs.
- `privacy.txt` — offline privacy notice matching the packaged release asset.

APK SHA-256: `71b641c6ce90d0cc9df5fab0310004ac8985d8e3fa4105481495dc280d8041a5`.
AAB SHA-256: `c8f49fadc52c4588e8478e0c3d2b4c6e6895656b83038b222a5a4ac7584f5fbb`.

The previous 1.0.0 and 1.0.1 delivery folders remain separate historical snapshots.

## Changes in version 1.0.2

- Backup creation can be cancelled while a provider is saving. Control returns immediately;
  late completion cannot display a key or claim a successful kit. A notice explains cleanup
  of a possibly incomplete encrypted destination file. Provider I/O itself may finish later.
- About displays the actual installed version/code. The offline privacy notice now accurately
  covers recovery-key clipboard use, local erasure and cancelled backup files.
- Listing description, support FAQ and factual publisher-form inputs are prepared in
  `PUBLISHING_PACKAGE.md` and included with the release.

## Changes in version 1.0.1

- Password Copy reports success only after Android confirms the exact owned clip; failures
  show a retryable message. Recovery-key Clear also reports unconfirmed clearing truthfully.
- Failed/unconfirmed replacement writes retain cleanup for both possible owned clips.
  Only random labels/deadlines/cancellation handles are retained, not the copied secret.
- Platform clipboard exceptions no longer escape into the UI, lifecycle callback or timer.
  Expired ownership is retried on window focus; active paste windows and foreign clips remain protected.

## Verified scope

- P27: 68/68 app JVM tests, 30/30 tooling tests and lint 0/0. Unchanged core/domain/data test
  tasks were up to date; all current JVM evidence totals 170. Debug and deviceVerification APK/test
  packaging pass. The verification variant's existing hardware-info deprecation is non-fatal.
- Seven API35 focused instrumentation cases pass (12.399s): delayed-save cancellation/no late key,
  public navigation/About, and five document-provider adapter cases. This is focused verification.
- Current signed APK/AAB checks, same-certificate identity, bundletool validation/version/split
  installation and fresh 131-component advisory lookup pass. JAR notices remain as recorded below.
- Actual minified release opens About and shows version 1.0.2 (code 4). Samsung same-UID code 3→code 4 update
  and launch pass; original first-install time retained. User-vault contents were not inspected.

### Earlier 1.0.1 clipboard baseline (P26)

- 66/66 app JVM tests, including 12 new failure/expiry/ownership regressions; lint has no issues.
- Two new Compose success/failure/retry cases pass on Samsung API33.
- Five platform cases pass on Samsung: explicit copy/clear/replacement, five-minute key expiry,
  separate-UID paste, session-stop revocation and late-auth-result cancellation.
- Password expiry/replacement passes on API35 (130.742s). Its Samsung attempt was interrupted
  by leaving the test foreground; the failed result remains in the work log. This is eight
  distinct passing targeted cases across devices, not a new whole-matrix run.
- 30/30 Python tooling tests. Same-certificate APK signature, AAB JAR verification, bundletool
  validation/version metadata and signed split installation/launch pass. JAR verification emits
  self-signed/no-timestamp and JarInputStream manifest-order warnings; bundletool delivery succeeds.
- Fresh exact-version OSV scan: 131 components, no known advisories. Packaged permissions,
  offline/backup policy, license inventory and 16 KB alignment checks pass.
- Samsung same-UID code 2→code 3 update and launch pass. Vault contents were not inspected.

### Earlier 1.0.0 baseline (P25)

- 27 default Android cases pass on each of API30, API35 and physical Samsung API33.
- All five authenticated graph cases pass together on each of those three targets.
- API30's three applicable real-credential cases and API35's four cases pass.
- Samsung real SAF export/verify/restore/cancellation, actual recovery-screen Copy into
  another UID, synthetic key loss and controlled foreground/background process restart pass.
- Samsung 2x-text portrait/landscape layouts retain reachable dialogs and Save above the IME.
- The owner reports a successful signed-app TalkBack walkthrough through setup, fake account,
  details/show-hide, Recovery/sample recovery and Settings. This is user-reported manual QA.
- Owner-signed v1→v2 split updates pass on API30/API35 without clearing the existing vault;
  the exact saved password survives and fresh authentication is required.
- 156 existing JVM tests remain green; final Gradle checks reused up-to-date JVM results.
  Final lint: zero errors/warnings. Python tooling: 28 passing tests.
- APK signature, AAB JAR signature, bundletool validation, manifest/offline/backup policies,
  licenses and 16 KB native alignment pass. Current exact-version OSV scan covers 131 components
  and reports no known advisories.

Earlier unsuccessful attempts and their corrections remain in `docs/WORK_PROGRESS.md`.

## Signing and future builds

The owner-authorized permanent signing identity is stored outside the repository in a protected
credential manager. Exact filesystem paths, credential-manager identifiers and certificate
fingerprints are intentionally omitted from tracked documentation. No signing password or
keystore is stored in this project. Preserve the existing identity for future updates and keep an
encrypted off-machine backup under the owner's control.

From `passkey-compass-android/`:

```sh
python3 tools/release_signing.py inspect
python3 tools/release_signing.py build --version-code 4 --version-name 1.0.2
python3 tools/release_signing.py apks --output app/build/outputs/new-signed-delivery.apks
python3 tools/verify_release.py --build-tools "$HOME/Library/Android/sdk/build-tools/36.0.0" \
  --apk app/build/outputs/apk/release/app-release.apk \
  --bundle app/build/outputs/bundle/release/app-release.aab --require-signed \
  --report app/build/reports/final-release-verification.json
SSL_CERT_FILE=/etc/ssl/cert.pem python3 tools/verify_dependencies.py
python3 tools/export_release_evidence.py --version-code 4 --version-name 1.0.2 \
  --output ../releases/PasskeyCompass-1.0.2
```

The exporter refuses an existing destination and rejects unsigned/mismatched artifacts,
incorrect version labels, incomplete/stale advisory checks and a different packaged inventory.
Increase the version code for subsequent releases. Do not reinitialize or replace the key.
Plain Gradle release builds remain unsigned unless the documented signing environment is set.

## Public-distribution gates

This is a verified signed installation candidate, not an independent security audit or Play
approval. Remaining external work is retained in `docs/COMPLETION_CHECKLIST.md`:

- Capable physical strong-biometrics/enrollment-invalidation and broader provider/OEM,
  natural-low-memory/power-loss/transfer/current two-physical-device matrices.
- Full real-backup TalkBack ceremony beyond the accepted sample walkthrough.
- Independent review of the custom backup/container and durable storage protocols.
- Publisher identity/source-license decision, hosted privacy/support pages, store content and
  then-current Play requirements. Signing is configured; Play enrollment/submission is deferred.

Clipboard cleanup remains best-effort under Android background/process restrictions. Keep
recovery files and their separately stored keys together as a matching pair; no server reset exists.
