# ADR-005: Sample-only practice recovery without production capabilities

## Status

Accepted and implemented for the optional native walkthrough. It is intentionally isolated from
the production vault, readiness metadata and restore activation.

## Decision

Provide an optional native Recovery walkthrough using a newly encrypted in-memory
kit with two fixed synthetic accounts. Reuse `.pcbak` v1, the recovery-key codec
and complete read-only authentication/validation. Do not port the browser demo's
plaintext key comparison or simulated verification.

The sample source accepts no caller-supplied records, repository/session, path,
Context or document provider. The production practice ViewModel factory creates
only that source and a read-only backup verifier. It never receives real document
adapters, a readiness tracker, local vault access or a restore-activation boundary.

The UI follows supplied file → enter separately noted sample key → review titles.
It labels the file as in-memory, displays the sample key for one step only and
states that completion does not check or change the user's recovery kit/vault.
There is no external file picker, clipboard action, disk write or persisted
completion flag. The sample key uses the existing native 11-group encoding.

## Lifetime and verification

Disable saved-state registration in the practice navigation entry. Clear key/input
references and owned mutable buffers on verification/completion, cancellation,
stop/disposal and ViewModel-store clearing. Reject stale worker results; recreation
requires a new sample. Managed-runtime string erasure cannot be guaranteed.

JVM tests exercise real sample authentication, wrong keys, malformed/tampered
files and cancellation. An integration test proves practice leaves synthetic
production-vault files, records and checked-kit metadata unchanged. Two Compose
UI tests compile/package; runtime execution requires an API-30+ device and is
recorded separately. See `../PROJECT_CONTEXT.md`, section 21, and `../WORK_PROGRESS.md`.

No production cryptographic format/key-policy change or data migration is made.
