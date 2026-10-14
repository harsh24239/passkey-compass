# ADR-004: Durable local writes and cancellable checked-kit publication

## Status

Accepted and implemented for the current encrypted private-file repository. The documented JVM
and build evidence does not establish physical power-loss durability or independent review.

## Decision

Keep the encrypted private-file repository and all existing cryptographic formats.
Local account writes use the same publication principles as staged restore:

1. Encode/encrypt in bounded memory, clearing owned plaintext buffers.
2. Write and fsync an encrypted temporary file in the snapshot directory.
3. Recheck authorization and atomically replace the snapshot. There is no
   non-atomic fallback when the filesystem cannot support this operation.
4. Fsync the containing directory before reporting success.

The replacement/sync block is serialized against session revocation. A started
commit can finish during locking. Before publication, failure preserves the old
snapshot. A move/fsync failure may have published the new snapshot; preserve it
and report `VaultWriteUncertainException`, rather than deleting or silently
rolling back complete authenticated data. Initialization likewise preserves an
uncertain complete candidate. First-run envelope publication requires atomic
move and directory sync.

Editor save/delete errors instruct the user to lock, unlock and inspect saved
data before retrying. They do not claim that a failed callback proves no mutation.

## Recovery confirmation cancellation

Synchronous crypto/provider work can return after a coroutine is cancelled.
Recheck cancellation after backup authentication and just before the metadata
rename, inside the authorization-ordered publication block. Propagate cancellation
without declaring completion or treating it as a metadata-warning success.
Once publication starts, it may finish as cancellation begins.

An idempotent same-receipt confirmation still retries directory fsync: the
previous attempt may have renamed the record but failed the durability step.
Do not increment the kit number for that retry. Readable metadata after an
uncertain write does not prove power-loss durability; cleanup rechecks and syncs
the active storage before destroying retained copies.

## Compatibility and evidence

No cipher, nonce, KDF, recovery-key encoding or v1 file format changes. Existing
valid files remain readable without migration. Already-lost unsynced changes are
not recoverable through a storage-policy update.

JVM tests inject every local-write checkpoint, fsync failure, revocation and
confirmation cancellation, and check authenticated old/new results and accurate
UI errors. Android storage instrumentation compiles but requires an attached
API-30+ device. These tests do not simulate physical power loss or independently
review the application. The verification record is `PROJECT_CONTEXT.md`, section 20.
