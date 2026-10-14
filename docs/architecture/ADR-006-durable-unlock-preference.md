# ADR-006: Durable preferred prompt with compatible device-key policy

**Date:** 2026-10-04  
**Status:** Accepted — implementation verification is recorded in [`WORK_PROGRESS.md`](../WORK_PROGRESS.md).

## Decision

The preferred unlock method is non-secret, per-generation **prompt metadata**.
The wrapping key continues to require a cryptographically authenticated operation
with strong biometrics OR device credentials. Selecting biometrics does not create
a biometric-only key. Setup, Settings and restore explain the compatible fallback.
Weak biometrics do not authorize the key. No alias rotation, key-policy migration,
vault re-encryption or portable backup-format migration is performed.

`unlock-preference.v1` is exactly six bytes: `PCUP`, version 1, method 1 (strong
biometric) or 2 (device credential). It lives alongside that generation's encrypted
snapshot/envelope. Missing, unreadable, symlinked, unsupported, truncated or appended
metadata defaults to the previous biometric prompt; the alternate phone method is
still available. Corrupt active selection still fails closed independently.
Metadata never grants access, restores a session or determines an alias/key policy.

## Authorization and durability

- Only authenticated setup or an explicit Settings change remembers a new choice.
  The change performs a fresh prompt/unwrapping/full snapshot validation with the
  existing key (`CHANGE_PREFERENCE`); it does not recreate the key.
- Storage requires an active session with envelope proof for the selected binding.
  Publication is ordered against generation activation and session revocation.
- A new unique temporary file is fsynced, atomically renamed with no fallback,
  then the containing directory is fsynced. Failure is never reported as remembered;
  a failed post-rename sync may already expose the new value. Valid vault unlock
  remains successful with an explicit persistence notice; retry/restart reconciles.
- A one-off alternate unlock does not silently replace the saved preference.
- Restore writes/fsyncs its chosen preference inside the unselected generation
  before generation sync and selector publication. Lost/cancelled UI callbacks or
  uncertain pointer publication therefore reconcile the preference of whichever
  complete generation is actually selected on restart.
- Recognized preference files/temporary files participate in existing explicitly
  authorized retained-generation cleanup; active/unknown files remain protected.

## Limits and verification

This metadata is not encrypted or an anti-rollback security policy. Tampering can
change a prompt, never remove the key's Android authorization requirement.
Biometric enrollment effects depend on the actual dual-authenticator policy and
device implementation; `setInvalidatedByBiometricEnrollment(true)` must not be
described as a guarantee of invalidation for credential-compatible keys.
Removing/resetting phone credentials or unavailable keys still requires recovery.

JVM tests cover metadata framing/defaults, byte preservation, authorized/revoked/
stale-generation writes, staged selection and fsync uncertainty/retry, plus prompt
preference and fresh-process authentication state. Android tests and exact actual
execution results are recorded separately in WORK_PROGRESS.md. Emulator execution
does not establish hardware security, physical power-loss behavior or OEM coverage.
