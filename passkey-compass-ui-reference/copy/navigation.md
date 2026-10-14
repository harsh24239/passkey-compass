# Passkey Compass — UI navigation map

This map records the source prototype's navigation intent for visual review. It is not a native
route contract and does not implement permissions, authentication or vault authorization.

> [!NOTE]
> Route names and transitions in this file describe presentation fixtures. The Android app uses
> its own authenticated navigation graph and system-owned authentication/document-picker surfaces.

## Primary navigation

- **Vault** — `vault`, `detail`, `edit`, `locked`: browse/search accounts, inspect/edit/delete an account, and lock/unlock this phone.
- **Recovery** — `recovery`, `backup`, `key`, `confirm-key`, `kit-done`, `practice`, `practice-done`, `restore`, `restore-key`, `checking`, `verified`, `restore-done`, `error`: prepare a file and separate key, learn the flow, or restore on a new phone.
- **Passkeys** — `passkeys`, `service`: provider-specific guidance and a user-reported checklist; the app does not manage passkeys.
- **Settings** — `settings`, plus `setup` when changing unlock: local unlock method and manual lock.

## First-run flow

```text
welcome
  → setup
  → reference-only identity confirmation
  → vault
```

The first-run message distinguishes:

- Unlocking opens the vault on this phone.
- Recovery on another phone requires both the backup file and separately saved recovery key.
- There is no company account, reset email, or support recovery.

The native app should preserve the copy while replacing the simulated identity step with a real Android authentication-bound key operation.

## Vault flow

```text
vault
  → detail
    → edit
    → delete confirmation
  → edit (Add account)
  → lock
    → locked
      → real BiometricPrompt / device credential
      → previous destination
```

Reference behaviors:

- Search filters site and username.
- Empty vault and no-results states are distinct.
- Password is masked by default; reveal and copy are step-up actions in the prototype.
- Notes, provider status, and recovery status are shown as user-entered/reference data.
- Existing backup snapshots do not update after account changes.

## Recovery-kit flow

```text
recovery
  → backup
    → save file dialog
    → key
      → confirm-key
        → kit-done
```

Alternative transitions:

- `recovery` → unfinished kit continuation.
- `key` → review key / confirm.
- `confirm-key` → mismatch error in place.
- `kit-done` → recovery or optional practice.

The native implementation must use SAF and a reviewed encrypted backup format. The visible key ceremony is a UX reference only.

## Practice flow

```text
recovery
  → practice(step 0: choose sample file)
  → practice(step 1: enter sample key)
  → practice(step 2: inspect sample accounts)
  → practice-done
  → recovery
```

Practice is not a backup test in the source prototype. It must remain clearly isolated from the user's vault and must not imply that a real backup was verified.

## Restore flow

```text
recovery
  → restore (new phone)
    → open file dialog
    → restore-key
      → checking
        → verified
          → replace confirmation
            → restore-done
              → setup unlock on new phone
                → vault
```

Error returns:

- Wrong key → `error(wrong)` → `restore-key`.
- Damaged/invalid file → `error(damaged)` → choose another file.
- Unsupported version → `error(version)` → choose supported file.
- Missing file → `error(missing-file)` → original phone/recovery plan.
- Missing key → `error(missing-key)` → original phone/recovery plan.

Native restore requirements beyond this map:

- Authenticate and fully validate the file before preview.
- Preserve an existing vault by default.
- Never silently overwrite or merge.
- Stage and activate crash-safely.
- Recreate new-device keys and local unlock; biometrics/passkeys do not transfer.

## Passkey guidance flow

```text
passkeys
  → service
    → simulated external-link dialog
    → user-reported checklist
  → passkeys
```

The prototype's “provider link” is inert. The production app should use carefully reviewed official links or platform flows only after a separate scope and trust decision.

## Dialog types

- `biometric`: simulated device identity confirmation.
- `save`: simulated destination selection.
- `open`: simulated backup selection.
- `delete`: account deletion confirmation.
- `replace`: restore/replacement confirmation.
- `generator`: password-generation options.
- `external`: simulated provider guidance link.

The clean reference uses a single picker presentation for the `save` and `open` visual variants. The Android application should use actual system surfaces for BiometricPrompt and SAF, not imitate them.

## Missing study mode

The current source has a guide panel and practice walkthrough, but no baseline/refined wording state, participant/session model, study task runner, or result export. This map does not invent those behaviors.
