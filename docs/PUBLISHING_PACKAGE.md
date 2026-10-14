# Passkey Compass — publishing copy and owner inputs

> [!NOTE]
> Prepared on 2026-10-12 for the native Android app. This package is ready for publisher review;
> it does not mean that a store listing has been created or submitted.

App implementation and signed delivery are tracked in [`RELEASE_HANDOFF.md`](RELEASE_HANDOFF.md),
separately from the publishing prerequisites below.

This document is a prepared input package for a publisher or professor. It is not a live store
listing, privacy-policy publication or approval record. Replace owner placeholders with verified
publisher information before submitting anything to a store.

## Store listing copy

**App name:** Passkey Compass

**Short description:**

Keep passwords on your phone with encrypted backups and a separate recovery key.

**Full description:**

Passkey Compass keeps your passwords in an encrypted vault on your Android device.
There is no Passkey Compass account, vault server or automatic cloud synchronization.

Unlock with your phone's screen lock or a supported strong fingerprint or face unlock.
Add, edit, search and delete accounts, and generate passwords with the character groups
and length you choose. The vault locks when you leave the app, with an additional
configurable inactivity timeout while it is open.

Make a recovery kit before you need it. The kit has two separate parts: an encrypted
.pcbak backup file and a recovery key shown once during creation. Choose a local folder,
USB storage or an installed cloud document provider through Android's file picker.
Passkey Compass encrypts the backup before writing it and checks the saved bytes. Your
provider is responsible for any upload and its own privacy and retention policies.

Keep the backup file and its matching recovery key separately. Both are needed to recover
your accounts on another device. Verify a backup before relying on it, or try the included
sample walkthrough to learn the recovery steps without changing your own vault.

The recovery status shows whether your latest checked kit includes the current vault.
Make a new kit after changing your accounts. Older backups still need their original keys.

Passwords and recovery keys are copied only when you ask. Sensitive clipboard marking and
timed cleanup are best-effort; clipboard history and copies in other apps are outside the
app's control. Ordinary screenshots of the vault are blocked.

Passkey Compass also explains provider-managed passkeys and links to official guides.
It does not create, store or manage passkeys and is not an Android autofill service.

Important: there is no password-reset email or company recovery service. Losing the backup
or its matching key can prevent recovery. Uninstalling, clearing app data or erasing the local
vault can remove access to your accounts. Export and verify a kit first.

Requires Android 11 or later. Available offline in English. No advertising, analytics or
developer crash-report upload is included in this build.

## Privacy and support content

- **Policy source:** `passkey-compass-android/app/src/main/assets/privacy.txt`. The same text is
  available offline under **Privacy and open-source notices**. The installed version is shown there.
- Before publishing that policy, add the actual publisher's identity, public privacy contact
  and effective date, then host it on a publicly accessible HTTPS page.
- Support guidance can use the questions below. A public support email or URL must belong to
  the publisher; no address, domain or legal identity is invented in this project.

### How do I move to another phone?

On the original phone, make a new recovery kit and confirm the recovery key. Keep its encrypted
file and matching key separately. On the new phone, choose **Verify an existing backup**, select
the .pcbak file, enter its key, review the authenticated account summary and choose restore.
Confirm any replacement and authorize the new vault with the new phone's authentication.

### Why does the app ask me to unlock after choosing a backup destination?

Android's file picker takes the app out of the foreground, which locks the vault. Unlock again
to encrypt and save the selected backup. A cancelled save may leave an incomplete encrypted
file; remove it at that location before trying again.

### Can support recover my lost key or passwords?

No. There is no developer-held vault or reset service. Recovery requires a readable backup
file and its matching recovery key. A phone PIN is not a recovery key.

### Why doesn't my checked backup include a newly edited account?

A backup is a snapshot. Make and check a new kit after changing the vault. Each older backup
still uses its original recovery key.

### What does deleting data remove?

Deleting an account changes the active vault. External backups and retained restore copies
are not rewritten. Settings allows eligible retained-copy cleanup and freshly authenticated
local-vault erasure. Delete external backups separately in the provider that holds them.

### Why does Copy or Clear report that Android did not confirm it?

Android may deny clipboard access or another app may replace the clipboard. Return to the
foreground and retry. The app avoids clearing a newer clip it does not own. Timed cleanup
cannot guarantee removal from clipboard history, other apps or a stopped process.

## Facts for publisher-completed store forms

- **Package ID:** `com.passkeycompass`; minimum Android API 30; target SDK 37 in the current build.
- The app has no account registration, sign-in credentials for a reviewer or account-deletion
  website requirement arising from an app-owned account. Local vault erasure is in Settings.
- Authentication is delegated to Android; the app does not receive PINs, passwords or biometric
  templates from the system prompt. Both allowed authenticators can open the device key.
- Vault records stay in app-private encrypted storage. App-managed backend collection,
  advertising, analytics and crash uploads are absent, and the app lacks INTERNET permission.
- User-selected document providers, keyboards/clipboard history and explicitly opened browsers
  operate outside the app. Review their relevance under the store's current definitions instead
  of blindly copying a blanket “no sharing” answer.
- Reviewers can create synthetic vault entries and use sample recovery. Do not provide real
  user passwords, recovery keys, backup files or signing secrets in store forms/screenshots.
- App screenshots are intentionally blocked. Use only an isolated synthetic fixture for approved
  listing artwork; do not weaken the release's secure-window policy to capture user data.

## Inputs required from the owner or an external party

1. Public publisher name, support/privacy contact and the HTTPS hosting destination.
2. App-source license/copyright choice and approved listing/content-rating/Data Safety answers.
3. Publisher-controlled Play Console access, country/distribution choices and enrollment.
4. An owner-chosen encrypted off-machine backup destination for the existing signing identity.
5. Independent security-review results and the remaining physical/provider validation scope
   documented in `COMPLETION_CHECKLIST.md`.

Do not create a new signing identity for publication. Use the existing certificate and decide
Play App Signing/upload-key handling with the publisher before first submission. Recheck current
store requirements and advisory results at submission time. No upload or third-party hosting
has been performed by preparing this package.
