# ADR-007: Supply Keystore AAD after operation authentication

**Date:** 2026-10-05  
**Status:** Accepted — implementation/API 35 and constrained API 37 scope verified. See
[`PROJECT_CONTEXT.md`](../PROJECT_CONTEXT.md), section 24, and [`WORK_PROGRESS.md`](../WORK_PROGRESS.md).

## Finding

Setup, unlock/preference change and restore initialized an authentication-bound
AES-GCM Cipher and called `updateAAD` before passing its CryptoObject to the system
prompt. The native-framework-only comparison used the same ordering, so it did
not independently exclude this application error.

On Android's Keystore2 provider, AAD is input to a live Keystore operation:
`AdditionalAuthenticationDataStream.update` calls `KeyStoreOperation.updateAad`.
`AndroidKeyStoreCipherSpiBase.engineUpdateAAD` catches a Keystore denial and stores
it in `mCachedException`. A later `engineDoFinal` throws that cached exception even
if a subsequent system prompt successfully authenticated the operation. Changing
prompt flags or weakening the key's authentication policy cannot repair the
already-poisoned Cipher safely.

Platform source inspected (Android 15 release branch):

- [AndroidKeyStoreCipherSpiBase.java](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/android15-release/keystore/java/android/security/keystore2/AndroidKeyStoreCipherSpiBase.java)
- [AndroidKeyStoreAuthenticatedAESCipherSpi.java](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/android15-release/keystore/java/android/security/keystore2/AndroidKeyStoreAuthenticatedAESCipherSpi.java)

The old native comparison was reproduced on a fresh isolated API35 emulator:
system prompt success followed by IllegalBlockSizeException/KeyStoreException.
Exact execution and corrected positive/negative evidence belong in WORK_PROGRESS.md.

## Decision

Before prompting, only initialize the Cipher and obtain its operation-bound
CryptoObject. After a current successful authentication callback, use the Cipher
returned in that CryptoObject, supply the existing envelope AAD exactly once, then
call `doFinal`. Do not reinitialize the Cipher after authentication or substitute
a new operation. Retain all current cancellation/stale-callback gates.

The key still requires per-operation strong biometric OR device credential
authentication with randomized AES-256-GCM. No timeout window, authentication-free
key, prompt-only authorization or unsupported hidden API is introduced.

## Data compatibility and migration

The AAD bytes `PasskeyCompass.device-vault-key-envelope.v1`, AES-GCM parameters,
key aliases/policy, envelope/snapshot framing and `.pcbak` v1 remain identical.
Only the timing of a Keystore input call changes. Existing valid envelopes remain
decryptable with their existing key; no rewrap, key rotation or file migration is
required and no existing file is automatically rewritten by this correction.

Failed old attempts produced no successfully authenticated key envelope in the
reproduced path. Incomplete/missing-key generations must continue to fail closed;
the app must not reset them into an empty vault. This correction cannot recover
lost keys/data without the user's usable backup/key pair.

## Verification scope

- Explicitly selected Android regression control retains the old early-AAD order
  on a unique test key and checks its cached authorization failure on Keystore2.
- Correct native ordering checks authenticated encrypt/decrypt, rejection of a
  fresh unauthenticated operation, and rejection of authenticated wrong AAD.
- Real app-manager fixtures exercise setup/account persistence/unlock and fresh
  restore/unlock/preference change/missing-key recovery with synthetic records.
- Interactive fixtures support `manualAuthentication=true`, with no credential
  argument or automatic input; automation remains restricted to emulator hardware.
  Setup refuses to touch an existing legacy alias. Other fixtures use unique aliases
  and private directories. Test data/credential values are not logged.
- Hardware biometrics/OEM/API matrix, true process death, providers, power-loss and
  independent review remain separate P11/release requirements.
