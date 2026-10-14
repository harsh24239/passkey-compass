# ADR-003: Checked-kit readiness and explicit retained-storage removal

> [!NOTE]
> Implemented and JVM/build-verified. Current evidence is in [`../PROJECT_CONTEXT.md`](../PROJECT_CONTEXT.md),
> sections 20 and 36–39. Samsung Android SAF/process-lifecycle and backup-eligibility checks
> pass for the stated isolated scopes.

Natural LMK/power-loss behavior, full Android transfer/OEM behavior and independent review remain
pending. Cancellation and local-write durability refinements are recorded in
[`ADR-004`](ADR-004-local-write-durability.md).

## Readiness

Use the SHA-256 digest of the authenticated **encrypted local snapshot** as an
opaque revision. It is not a password/credential hash or monotonic edit counter.
Capture revision and logical export in one repository operation. Preserve local
snapshot and `.pcbak` v1 compatibility; never place a recovery secret in metadata.

After SAF write/readback and separately entered key authentication, persist an
AEAD-protected per-vault check containing the exported revision, public recovery
epoch, encrypted backup digest, timestamp, kit sequence and account count. Do not
persist provider URIs. Only the latest checked kit is recorded; old file/key pairs
remain valid for their old snapshots. Every repeat kit rotates key and epoch.

Missing metadata means not checked, mismatched revision means stale, and unreadable
metadata means unavailable. A new authenticated kit may repair the metadata.
Metadata failure does not invalidate the exported kit, but must not claim readiness.
Restored generations start without a locally checked kit. Current means last
confirmed coverage, not proof of external-file availability or cloud durability.

## Retention and cleanup

Default retention remains unchanged until the user explicitly requests removal
from an unlocked vault. Require a currently checked kit, an authenticated active
snapshot, a durable current selector/generation and a reviewed inventory.

Delete only unselected, app-owned generation directories with recognized regular
files, matching restore aliases, inactive legacy files/alias, and recognized
unselected selector temporaries. Preserve active files/key, unknown names/contents,
symlinks and unrelated aliases. Abort on changed selection/revision/inventory.

Delete obsolete aliases before their files; a failed key deletion preserves the
files. Each candidate is serialized against session revocation, and file removal
uses checked one-level deletion rather than recursive traversal. Persist deletion
with directory sync; report partial progress, permit a fresh inventory/retry and
never perform automatic rollback. A started candidate removal may finish during
cancellation. Physical flash erasure and recall of external backups are not implied.

Do not scan directories to choose an active generation. Cleanup is inventory
inspection, not recovery. Re-check the selected generation and readiness under
the repository/storage locks; keep an unreadable or uncertain selector intact.
Device/Keystore/power-loss validation and independent review remain required.
