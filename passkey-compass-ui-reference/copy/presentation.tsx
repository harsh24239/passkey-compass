// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import type { Screen, Overlay, RecoveryError } from '../models';
type BackupLocation = {
  name: string
  icon: LucideIcon
}
export const accountIcons: Record<string, LucideIcon> = {
  ShopKart: ShoppingBag,
  "Google account": KeyRound,
  GitHub: CodeXml,
  "Campus Library": BookOpen,
};

export const backupLocations: BackupLocation[] = [
  { name: "USB drive", icon: HardDrive },
  { name: "Computer", icon: Monitor },
  { name: "Google Drive", icon: Cloud },
  { name: "OneDrive", icon: Cloud },
];

export const readinessStates = [
  "No recovery kit yet",
  "Backup needs updating",
  "Recovery kit ready",
  "Recovery kit unfinished",
];

export const screenInfo: Record<Screen, [string, string]> = {
  welcome: [
    "Get started",
    "Unlock this phone with your fingerprint. Recover on another phone with both your file and key.",
  ],
  setup: [
    "Set up unlock",
    "Choose how to open this phone’s vault. The identity prompt is simulated.",
  ],
  vault: [
    "Your vault",
    "Find saved accounts, copy a password, or add fake details. Back up after making changes.",
  ],
  detail: [
    "Account details",
    "View the password and update sign-in status. Statuses are based on what you enter.",
  ],
  edit: [
    "Add or edit an account",
    "Use fake details only. Required fields are checked before saving.",
  ],
  locked: [
    "Vault locked",
    "Your saved accounts stay on this phone. Unlocking does not restore a backup.",
  ],
  recovery: [
    "Recovery readiness",
    "Prepare a recovery kit or use an existing kit on a new phone. The sample walkthrough is optional help.",
  ],
  backup: [
    "Save a backup",
    "The kit needs two items: a backup file and a separately saved recovery key.",
  ],
  key: [
    "Save your recovery key",
    "Save all 12 words separately. The app cannot replace a lost key or keep a recovery copy.",
  ],
  "confirm-key": [
    "Confirm the saved key",
    "Enter all 12 words from your saved copy. A matching complete key finishes the kit.",
  ],
  "kit-done": [
    "Recovery kit ready",
    "Both items are saved. Keep them in separate safe places and update the file after changes.",
  ],
  practice: [
    "Sample walkthrough",
    "An optional tutorial with two sample accounts—not recovery of your own vault.",
  ],
  "practice-done": [
    "Walkthrough complete",
    "The sample restore worked. You still need your own backup file and recovery key.",
  ],
  restore: [
    "Restore on a new phone",
    "Choose a saved demo snapshot for a separate simulated new phone. Bring its matching key; there is no email or support reset.",
  ],
  "restore-key": [
    "Enter the recovery key",
    "The matching key opens the selected backup. A wrong key leaves the current vault unchanged.",
  ],
  checking: [
    "Checking the backup",
    "The prototype is checking the sample file and key. No accounts have changed yet.",
  ],
  verified: [
    "Backup verified",
    "Review the selected snapshot. The new phone changes only after confirmation; the original phone is untouched.",
  ],
  "restore-done": [
    "New phone restored",
    "The chosen snapshot is now in the simulated new phone. The original phone is unchanged.",
  ],
  error: [
    "Restore stopped safely",
    "Follow the error’s next action. The current vault is unchanged.",
  ],
  passkeys: [
    "Passkey guidance",
    "Learn where a service manages passkeys. Compass does not create or store them.",
  ],
  service: [
    "Service guidance",
    "Check sign-in and recovery options with the service. Keep the old password until you have verified access.",
  ],
  settings: [
    "App settings",
    "Change this phone’s unlock method. This does not change what is needed for recovery.",
  ],
};

export const dialogInfo: Record<Exclude<Overlay, null>, [string, string, LucideIcon]> =
  {
    biometric: [
      "Confirm your identity",
      "This simulated Android prompt checks identity on this phone. It is not recovery.",
      Fingerprint,
    ],
    save: [
      "Save the backup file",
      "Choose where to save the file. Compass does not provide cloud storage or sync.",
      FileDown,
    ],
    open: [
      "Choose a backup file",
      "Select a saved demo file at its chosen location. Recovery also needs the matching complete key.",
      Folder,
    ],
    replace: [
      "Confirm replacement",
      "Replacing removes the current demo accounts. Cancel leaves them unchanged.",
      Vault,
    ],
    delete: [
      "Confirm deletion",
      "Deleting removes this demo account. Existing backup files do not change.",
      Trash2,
    ],
    generator: [
      "Create a demo password",
      "Adjust the length and characters, then fill the account form.",
      KeyRound,
    ],
    external: [
      "Simulated service link",
      "See where a service manages passkeys. No external website is opened.",
      ArrowUpRight,
    ],
  };

export const errorInfo: Record<RecoveryError, [string, string]> = {
  wrong: [
    "Key doesn’t match",
    "Check all 12 words and their order. Use the key saved with this file.",
  ],
  damaged: [
    "Unable to open backup",
    "This file is damaged or invalid. Choose an unchanged backup copy.",
  ],
  version: [
    "Backup format not supported",
    "This demo file uses a newer format. Choose a supported backup; this prototype cannot upgrade it.",
  ],
  "missing-file": [
    "Backup file missing",
    "Your key alone cannot recover accounts. Check the location where you saved the file, or another saved copy.",
  ],
  "missing-key": [
    "Recovery key missing",
    "The file alone cannot recover accounts. Look for the matching 12-word key you saved separately.",
  ],
};

export const guideInsights: Record<Screen, [LucideIcon, string, string]> = {
  welcome: [
    Smartphone,
    "Two different jobs",
    "Unlocking opens the vault already on this phone. Recovery brings saved accounts to another phone using two things you kept beforehand.",
  ],
  setup: [
    Fingerprint,
    "A local unlock choice",
    "Fingerprint and phone screen lock are ways to open this phone. Changing between them does not replace your recovery key.",
  ],
  vault: [
    FileDown,
    "Changes need a fresh backup",
    "Adding, editing, or deleting an account changes this vault only. An older backup still contains the older account details.",
  ],
  detail: [
    ShieldCheck,
    "Status is your own record",
    "Account checks and passkey labels reflect what you enter here. Compass does not verify access with the service.",
  ],
  edit: [
    File,
    "Use made-up details",
    "Save changes to update the demo vault. Cancel leaves the saved account alone. Never enter a real password in this prototype.",
  ],
  locked: [
    Fingerprint,
    "Locked is not lost",
    "The accounts are still on this phone. Unlock them here; use recovery only when you need to restore a backup.",
  ],
  recovery: [
    ShieldCheck,
    "Prepare now. Restore when needed.",
    "Make a kit to save your accounts and matching key. Use that kit on a new phone when needed. The optional walkthrough only teaches the steps.",
  ],
  backup: [
    Folder,
    "You choose the storage",
    "USB drive, Computer, Google Drive, and OneDrive are simulated picker destinations—not storage or sync supplied by Compass.",
  ],
  key: [
    KeyRound,
    "Keep the matching 12 words",
    "Copy every word in order and keep the key apart from the file. Do not rely on this phone as the only place you can find either item.",
  ],
  "confirm-key": [
    KeyRound,
    "Check your saved copy",
    "Enter the complete 12-word key from the copy you kept. This checks the whole key; it does not restore any accounts.",
  ],
  "kit-done": [
    CheckCheck,
    "Prepared is not synced",
    "Your file is a snapshot, not a live copy. Export a fresh backup after changes and keep the matching recovery key accessible.",
  ],
  practice: [
    FlaskConical,
    "A separate practice space",
    "The two sample accounts belong to this exercise. Restoring them does not replace your own demo vault or test your personal backup.",
  ],
  "practice-done": [
    ShieldCheck,
    "Practice builds confidence",
    "You have rehearsed the restore steps. On another phone, you would still need your own current file and its matching key.",
  ],
  restore: [
    FileKey2,
    "Start with the file",
    "Choose the backup you want to restore, then supply its matching recovery key. Your new phone’s fingerprint cannot open the old backup.",
  ],
  "restore-key": [
    KeyRound,
    "The pair must match",
    "A key from a different kit will not work. Checking the file and key does not yet change the new phone.",
  ],
  checking: [
    ShieldCheck,
    "Check before replacing",
    "This is a simulated verification. Wait for the result; your current demo accounts stay unchanged during this check.",
  ],
  verified: [
    CircleAlert,
    "Review before you replace",
    "Restoring replaces the new phone’s vault, not the original phone. Review the selected accounts; confirm separately before anything changes.",
  ],
  "restore-done": [
    CheckCheck,
    "Two phones, separate vaults",
    "Passwords and notes are restored, not biometrics or passkeys. Sign-in checklist entries are unconfirmed on the new phone; check them with the provider again. The original phone is unchanged.",
  ],
  error: [
    ShieldCheck,
    "Your current vault is safe",
    "A failed check has not replaced any accounts. Follow the error-specific retry action. There is no reset email or support recovery.",
  ],
  passkeys: [
    ArrowUpRight,
    "Guidance, not management",
    "Passkeys are managed by each service and its supported providers. Compass only helps you understand and record your sign-in options.",
  ],
  service: [
    CheckCheck,
    "Verify with the service",
    "Keep the old password until you have checked another sign-in and the service’s recovery options. Checklist marks are self-reported.",
  ],
  settings: [
    Settings2,
    "Phone settings stay local",
    "Changing the unlock method affects this phone only. It does not change the file-and-key requirement for recovery elsewhere.",
  ],
};

export const dialogInsights: Record<Exclude<Overlay, null>, [LucideIcon, string, string]> =
  {
    biometric: [
      Smartphone,
      "Only this phone",
      "This demo fails the first check once for each phone, action, and unlock method. Retry to continue. No real biometrics are used.",
    ],
    save: [
      Folder,
      "A picker, not cloud sync",
      "Each kit’s first save fails once in this demo. Retry Save or choose another location. No real file is written or uploaded.",
    ],
    open: [
      FileKey2,
      "A file is only one half",
      "Opening only selects a file. Both practice and recovery require its matching complete 12-word key before accounts can be restored.",
    ],
    replace: [
      CircleAlert,
      "Replacement cannot merge accounts",
      "Confirmation restores the selected snapshot only to the new phone. If it already has accounts, they are replaced, not merged. The original phone is untouched.",
    ],
    delete: [
      Trash2,
      "Deletion stays in this vault",
      "Deleting removes this demo entry. It does not erase it from existing backups; export a fresh backup after a change.",
    ],
    generator: [
      KeyRound,
      "A demo password only",
      "Use this password fills the form, but does not save the account. Review the form and save it separately.",
    ],
    external: [
      ArrowUpRight,
      "No service connection",
      "This link is simulated. No website opens, no sign-in happens, and no passkey is created or changed.",
    ],
  };

export const practicePrompts = [
  "Use the supplied sample file and key to learn the steps. This tutorial does not create a kit or test your backup.",
  "Enter the matching 12-word sample key. You can review it without changing your own vault.",
  "Check the two restored sample accounts, then finish. Your own vault stays unchanged.",
];
