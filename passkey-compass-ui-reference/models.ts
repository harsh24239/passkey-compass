// Extracted visual reference. Fake display fixtures only; not production behavior.
export type Screen = "welcome" | "setup" | "vault" | "detail" | "edit" | "locked" | "recovery" | "backup" | "key" | "confirm-key" | "kit-done" | "practice" | "practice-done" | "restore" | "restore-key" | "checking" | "verified" | "restore-done" | "error" | "passkeys" | "service" | "settings"

export type Account = {
  id: number
  site: string
  username: string
  password: string
  notes: string
  passkey: boolean
  checked: boolean
}

export type Device = "original" | "new"

export type Overlay = "biometric" | "save" | "open" | "delete" | "replace" | "generator" | "external" | null

export type RecoveryError = "wrong" | "damaged" | "version" | "missing-file" | "missing-key"

export type BackupSummary = {
  id: number; name: string; accounts: Account[]; location: string;
  createdAt: string; sourceDevice: Device; confirmed: boolean;
};
export type KitSummary = { id: number; backup: BackupSummary | null; viewed: boolean; sourceDevice: Device };
