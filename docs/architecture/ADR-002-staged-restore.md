# ADR-002: Staged restore with atomic generation selection

## Status

Accepted and implemented for the current encrypted-file architecture. Device durability,
power-loss behavior and independent security review remain separate verification requirements.

## Decision

Keep the native encrypted-file architecture. A restore writes a new, independently
encrypted generation and publishes only a small active-generation pointer.

- Legacy installs keep `vault.snapshot.v1`, `device-vault-key-envelope.v1` and
  `passkey_compass_device_unlock_v1` unchanged until an explicit restore.
- Restores allocate a private random 32-hex-character generation identifier and
  a unique authentication-bound Keystore alias. The identifier is not a key.
- Each `vault-generations/<id>/` contains a snapshot encrypted with a fresh random
  vault key and that key's device-authenticated encrypted envelope.
- `active-vault-generation.v1` is a strict 37-byte PCGP v1 selector. It is private
  metadata, not a portable backup or anti-rollback mechanism. Invalid selectors
  fail closed; startup never scans staged directories to guess a generation.
- Re-enter the recovery key after preview; decrypt/validate the complete backup
  again. Choose the phone authenticator and explicitly acknowledge replacement
  whenever any configured/corrupt local state exists.
- Capture the target selection before authorization and compare it immediately
  before commit; a changed target requires new confirmation.
- Write/fsync both new encrypted files, validate/read back the snapshot and
  envelope, and fsync the generation and its parent. Then write/fsync the pointer
  temporary file, atomically rename it and fsync the root directory. There is no
  non-atomic pointer fallback. Android directory fsync uses `android.system.Os`.
- Retain old generations/legacy files and their keys. Retention is for failure
  recovery; it is not an automatic rollback or a replacement for user backups.

## Cancellation and failure semantics

Before pointer publication the old selection remains active. Attempt-owned
uncommitted files/keys are cleaned up where possible; abandoned staging from
process death is ignored, not activated on startup.

The publication step is serialized against session revocation. An already
started commit may finish when Activity stop begins. If rename or directory sync
has an uncertain outcome, retain both generations and keys and instruct the user
to restart/check unlock. Do not report that the old vault necessarily remained
selected. Startup sees an old or new complete generation, or fails closed if
storage/hardware is damaged. No multi-file in-place replacement is performed.

Restoration does not unlock the new vault. Fresh local device authentication is
required afterward. No plaintext snapshot/key is written to disk or saved state.
Buffers are cleared after ownership ends; managed-runtime/library copies cannot
be guaranteed erased.

## Verification boundaries

Use filesystem failure injection before/after the selector move, fresh storage
instances to simulate restart, wrong-key checks, explicit replacement and stale
callback tests. JVM tests cannot establish Android filesystem/Keystore durability
under real power loss; device/provider/process-death tests and independent review
remain required. Automatic old-generation cleanup and recovery-readiness metadata
are separate work.
