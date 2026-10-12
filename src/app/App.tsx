import {
  Children,
  Fragment,
  cloneElement,
  isValidElement,
  useEffect,
  useRef,
  useState,
  type ReactNode,
} from "react"
import {
  createBrowserRouter,
  RouterProvider,
  useLocation,
  useNavigate,
} from "react-router"
import logoUrl from "@/assets/logo.png"
import {
  ArrowLeft,
  ArrowRight,
  ArrowUpRight,
  Check,
  CheckCheck,
  ChevronRight,
  CircleAlert,
  CodeXml,
  Cloud,
  Compass,
  Copy,
  File,
  FileCheck2,
  FileDown,
  FileKey2,
  Fingerprint,
  Folder,
  HardDrive,
  Info,
  KeyRound,
  LockKeyhole,
  Monitor,
  Plus,
  Search,
  Settings2,
  ShieldCheck,
  ShoppingBag,
  BookOpen,
  Smartphone,
  Trash2,
  Vault,
  X,
  Eye,
  EyeOff,
  FlaskConical,
  type LucideIcon,
} from "lucide-react"

type Screen = "welcome" | "setup" | "vault" | "detail" | "edit" | "locked" | "recovery" | "backup" | "key" | "confirm-key" | "kit-done" | "practice" | "practice-done" | "restore" | "restore-key" | "checking" | "verified" | "restore-done" | "error" | "passkeys" | "service" | "settings"
type Account = {
  id: number
  site: string
  username: string
  password: string
  notes: string
  passkey: boolean
  checked: boolean
}
type Device = "original" | "new"
type NavigationOptions = {
  phone?: Device
  step?: number
  replace?: boolean
}
type RestoreOrigin = {
  screen: Screen
  phone: Device
}
type RecoveryError = "wrong" | "damaged" | "version" | "missing-file" | "missing-key"
type UnusableDemoFile = {
  id: number
  name: string
  error: RecoveryError
}
const unusableDemoFiles: UnusableDemoFile[] = [
  { id: -1, name: "Damaged-backup.pcbak", error: "damaged" },
  { id: -2, name: "Newer-format-backup.pcbak", error: "version" },
]
type DemoBackup = {
  id: number
  name: string
  accounts: Account[]
  key: string[]
  location: string
  createdAt: string
  sourceDevice: Device
  confirmed: boolean
}
type KitDraft = {
  id: number
  key: string[]
  backup: DemoBackup | null
  viewed: boolean
  sourceDevice: Device
}
type Overlay = "biometric" | "save" | "open" | "delete" | "replace" | "generator" | "external" | null
const initialAccounts: Account[] = [
  {
    id: 1,
    site: "ShopKart",
    username: "demo.user@example.com",
    password: "Xk9-demo-Pass!",
    notes: "Fake shopping account for this prototype.",
    passkey: false,
    checked: false,
  },
  {
    id: 2,
    site: "Google account",
    username: "demo.student@example.com",
    password: "Google-demo-27!",
    notes: "Sample account. Not a real sign-in.",
    passkey: true,
    checked: true,
  },
  {
    id: 3,
    site: "GitHub",
    username: "demo-student",
    password: "Git-demo-8x!",
    notes: "Sample university projects account.",
    passkey: false,
    checked: false,
  },
  {
    id: 4,
    site: "Campus Library",
    username: "demo.student",
    password: "Library-demo-6!",
    notes: "Sample library account.",
    passkey: false,
    checked: true,
  },
]
const accountIcons: Record<string, LucideIcon> = {
  ShopKart: ShoppingBag,
  "Google account": KeyRound,
  GitHub: CodeXml,
  "Campus Library": BookOpen,
}
const demoWordBank =
  "river amber cloud meadow stone maple orbit gentle harbor velvet dawn pebble forest copper willow ocean silver garden breeze cedar blossom valley lantern hazel winter coral moss feather lake sun fern island".split(
    " ",
  )
function makeDemoKey(seed: number) {
  return Array.from(
    { length: 12 },
    (_, index) =>
      demoWordBank[
        (Math.floor(seed / Math.pow(demoWordBank.length, index % 6)) +
          index * 5) %
          demoWordBank.length
      ],
  )
}
function keyMatches(value: string, key: string[]) {
  return value.trim().toLowerCase().replace(/\s+/g, " ") === key.join(" ")
}
const practiceKey = makeDemoKey(9001)
const practiceFileLocation = "Computer"
const practiceAccounts: Account[] = [
  {
    ...initialAccounts[0],
    site: "Sample Shop",
    username: "fake.student@example.com",
    password: "Shop-demo-24!",
  },
  {
    ...initialAccounts[3],
    site: "Sample Library",
    username: "fake.student@example.com",
    password: "Library-demo-6!",
  },
]
const readinessStates = [
  "No recovery kit yet",
  "Backup needs updating",
  "Recovery kit ready",
  "Recovery kit unfinished",
]
type BackupLocation = {
  name: string
  icon: LucideIcon
}
const backupLocations: BackupLocation[] = [
  { name: "USB drive", icon: HardDrive },
  { name: "Computer", icon: Monitor },
  { name: "Google Drive", icon: Cloud },
  { name: "OneDrive", icon: Cloud },
]
const buttonBase =
  "inline-flex min-h-12 items-center justify-center gap-2 rounded-lg px-4 py-3 text-[16px] font-medium transition-colors disabled:cursor-not-allowed disabled:opacity-45"

function Button({
  children,
  onClick,
  kind = "primary",
  className = "",
  disabled = false,
}: {
  children: ReactNode
  onClick?: () => void
  kind?: "primary" | "outline" | "ghost"
  className?: string
  disabled?: boolean
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      disabled={disabled}
      className={`${buttonBase} ${
        kind === "primary"
          ? "bg-primary text-white hover:bg-[#28583e]"
          : kind === "outline"
            ? "border border-input bg-white hover:bg-background"
            : "text-primary hover:bg-secondary"
      } ${className}`}
    >
      {children}
    </button>
  )
}
function IconButton({
  icon: Icon,
  label,
  onClick,
}: {
  icon: LucideIcon
  label: string
  onClick: () => void
}) {
  return (
    <button
      type="button"
      aria-label={label}
      onClick={onClick}
      className="flex size-12 shrink-0 items-center justify-center rounded-lg text-muted-foreground hover:bg-secondary"
    >
      <Icon size={20} strokeWidth={1.7} />
    </button>
  )
}
function Tile({
  icon: Icon,
  large = false,
}: {
  icon: LucideIcon
  large?: boolean
}) {
  return (
    <div
      className={`flex shrink-0 items-center justify-center rounded-xl bg-secondary text-primary ${
        large ? "size-16" : "size-11"
      }`}
    >
      <Icon size={large ? 32 : 23} strokeWidth={1.6} />
    </div>
  )
}
function Badge({ children }: { children: ReactNode }) {
  return (
    <span className="inline-flex items-center gap-1 rounded-full bg-secondary px-2.5 py-1 text-[11px] font-medium text-primary">
      {children}
    </span>
  )
}
function Note({
  children,
  title,
  warning = false,
  error = false,
  icon: Icon = Info,
}: {
  children: ReactNode
  title?: string
  warning?: boolean
  error?: boolean
  icon?: LucideIcon
}) {
  return (
    <div
      role={error ? "alert" : undefined}
      className={`flex gap-2.5 rounded-xl border p-3 text-[14px] leading-[1.5] ${
        error
          ? "border-[#e4c8c5] bg-[#fbf0ee] text-[#953f35]"
          : warning
            ? "border-[#e6d9b8] bg-[#faf5e8] text-[#76591e]"
            : "border-border bg-white text-muted-foreground"
      }`}
    >
      <Icon size={20} strokeWidth={1.7} className="mt-0.5 shrink-0" />
      <div>
        {title && <strong className="mb-1 block font-semibold">{title}</strong>}
        {children}
      </div>
    </div>
  )
}
function Heading({
  eyebrow,
  title,
  children,
}: {
  eyebrow?: string
  title: string
  children?: ReactNode
}) {
  return (
    <div className="mb-4">
      {eyebrow && (
        <p className="mb-2 text-[11px] font-semibold tracking-[0.13em] text-primary uppercase">
          {eyebrow}
        </p>
      )}
      <h1
        tabIndex={-1}
        className="text-[26px] leading-[1.2] font-semibold tracking-[-0.3px] focus:outline-none"
      >
        {title}
      </h1>
      {children && (
        <p className="mt-2 text-[16px] leading-6 text-muted-foreground">
          {children}
        </p>
      )}
    </div>
  )
}
type ProgressProps = {
  labels: string[]
  step: number
}
function Progress({ labels, step }: ProgressProps) {
  return (
    <div
      aria-label={`Step ${step + 1} of ${labels.length}: ${labels[step]}`}
      className="mb-4 flex gap-2"
    >
      {labels.map((label, index) => (
        <div key={label} className="min-w-0 flex-1">
          <div
            className={`h-1 rounded-full ${
              index <= step ? "bg-primary" : "bg-border"
            }`}
          />
          <span
            className={`mt-2 block text-[11px] leading-4 ${
              index <= step
                ? "font-medium text-primary"
                : "text-muted-foreground"
            }`}
          >
            {label}
          </span>
        </div>
      ))}
    </div>
  )
}
function CheckRow({
  done,
  children,
  next = false,
}: {
  done: boolean
  children: ReactNode
  next?: boolean
}) {
  return (
    <div className="flex items-start gap-3 py-4">
      <span
        className={`mt-0.5 flex size-5 shrink-0 items-center justify-center rounded-full ${
          done ? "bg-secondary text-primary" : "border border-input"
        }`}
      >
        {done && <Check size={13} />}
      </span>
      <div className="text-[16px] font-medium">
        {children}
        {next && (
          <div className="mt-2">
            <Badge>Next step</Badge>
          </div>
        )}
      </div>
    </div>
  )
}
function Field({
  label,
  value,
  onChange,
  placeholder,
  error,
  type = "text",
  children,
}: {
  label: string
  value: string
  onChange: (value: string) => void
  placeholder?: string
  error?: string
  type?: string
  children?: ReactNode
}) {
  const id = label.toLowerCase().replace(/ /g, "-")
  return (
    <div className="mb-4">
      <label htmlFor={id} className="mb-2 block text-[16px] font-medium">
        {label}
      </label>
      <div className="relative">
        <input
          id={id}
          type={type}
          value={value}
          onChange={(event) => onChange(event.target.value)}
          placeholder={placeholder}
          aria-invalid={!!error}
          aria-describedby={error ? `${id}-error` : undefined}
          className={`min-h-12 w-full rounded-lg border bg-white px-3 py-3 text-[16px] ${
            children ? "pr-12" : ""
          } ${error ? "border-[#b45a4e]" : "border-input"}`}
        />
        {children && <div className="absolute top-0 right-0">{children}</div>}
      </div>
      {error && (
        <p
          id={`${id}-error`}
          role="alert"
          className="mt-2 rounded-lg bg-[#fbf0ee] p-2 text-[16px] text-[#953f35]"
        >
          {error}
        </p>
      )}
    </div>
  )
}
function Toggle({
  label,
  checked,
  onChange,
}: {
  label: string
  checked: boolean
  onChange: () => void
}) {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      onClick={onChange}
      className="flex min-h-12 w-full items-center justify-between gap-4 text-left text-[16px]"
    >
      <span>{label}</span>
      <span
        className={`flex h-6 w-11 shrink-0 items-center rounded-full p-0.5 transition-colors ${
          checked ? "bg-primary" : "bg-[#a2aba5]"
        }`}
      >
        <span
          className={`size-5 rounded-full bg-white transition-transform ${
            checked ? "translate-x-5" : "translate-x-0"
          }`}
        />
      </span>
    </button>
  )
}

function separatePrimaryAction(
  node: ReactNode,
): {
  content: ReactNode
  action: ReactNode
} {
  if (
    !isValidElement<{
      kind?: string
      className?: string
      children?: ReactNode
    }>(node)
  )
    return { content: node, action: null }
  if (
    node.type === Button &&
    (!node.props.kind || node.props.kind === "primary")
  ) {
    return {
      content: null,
      action: cloneElement(node, { className: "w-full min-h-12 leading-6" }),
    }
  }
  if (node.type !== Fragment) return { content: node, action: null }
  let action: ReactNode = null
  const children = Children.toArray(node.props.children).map((child) => {
    if (action) return child
    const result = separatePrimaryAction(child)
    action = result.action
    return result.content
  })
  return { content: cloneElement(node, { children }), action }
}

const screenInfo: Record<Screen, [string, string]> = {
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
}
function AppLogo({ className = "" }: { className?: string }) {
  return (
    <span
      className={`relative block shrink-0 overflow-hidden bg-primary ${className}`}
    >
      <img
        src={logoUrl}
        alt="Passkey Compass logo"
        className="absolute top-[-35.7%] left-[-7.4%] h-auto w-[115.3%] max-w-none"
      />
    </span>
  )
}
function RecoveryKeyWords({
  words,
  label = "Fake recovery key",
  fileName,
  sample = false,
}: {
  words: string[]
  label?: string
  fileName?: string
  sample?: boolean
}) {
  const keyText = words.join(" ")
  const [copyState, setCopyState] = useState<"idle" | "copied" | "failed">(
    "idle",
  )
  useEffect(() => {
    setCopyState("idle")
  }, [keyText])
  const copyKey = async () => {
    try {
      await navigator.clipboard.writeText(keyText)
      setCopyState("copied")
    } catch {
      setCopyState("failed")
    }
  }
  return (
    <div className="mb-5 rounded-xl border border-border bg-white p-4">
      <div className="mb-3 flex items-start justify-between gap-2">
        <div>
          <p className="text-[15px] font-semibold">
            {sample ? "Sample key" : "One key"} · 12 words
          </p>
          <p className="mt-1 text-[13px] leading-5 text-muted-foreground">
            Keep this exact order.
          </p>
        </div>
        <KeyRound
          size={20}
          className="shrink-0 text-primary"
          aria-hidden="true"
        />
      </div>
      {fileName && (
        <p className="mb-4 break-all rounded-lg bg-secondary p-2.5 text-[13px] leading-5 text-primary">
          Key for: <span className="font-mono">{fileName}</span>
        </p>
      )}
      <p
        role="group"
        aria-label={label}
        className="rounded-lg bg-background p-3 font-mono text-[17px] leading-8 select-text"
      >
        {keyText}
      </p>
      <button
        type="button"
        onClick={() => void copyKey()}
        className="mt-3 flex min-h-12 w-full items-center justify-center gap-2 rounded-lg border border-input text-[14px] font-medium text-primary hover:bg-secondary"
        aria-label={sample ? "Copy sample key" : "Copy recovery key"}
      >
        {copyState === "copied" ? (
          <Check size={17} aria-hidden="true" />
        ) : (
          <Copy size={17} aria-hidden="true" />
        )}
        {copyState === "copied"
          ? "Copied"
          : sample
            ? "Copy sample key"
            : "Copy recovery key"}
      </button>
      <p
        role="status"
        aria-live="polite"
        className={
          copyState === "failed"
            ? "mt-2 text-[13px] leading-5 text-muted-foreground"
            : "sr-only"
        }
      >
        {copyState === "failed"
          ? "Couldn’t copy. Select the words to copy manually, or write them down."
          : copyState === "copied"
            ? sample
              ? "Sample key copied."
              : "Recovery key copied. Save it separately from the file."
            : ""}
      </p>
      <p className="mt-4 border-t border-border pt-3 text-[13px] leading-5 text-muted-foreground">
        {sample
          ? "For this tutorial only—not for your accounts."
          : "Save this key separately from the backup file."}
      </p>
    </div>
  )
}
function KeyEntry({
  label,
  value,
  onChange,
  error,
}: {
  label: string
  value: string
  onChange: (value: string) => void
  error?: string
}) {
  const id = label.toLowerCase().replace(/ /g, "-")
  const count = value.trim() ? value.trim().split(/\s+/).length : 0
  return (
    <div className="mb-5">
      <label htmlFor={id} className="mb-2 block text-[15px] font-medium">
        {label}
      </label>
      <textarea
        id={id}
        value={value}
        onChange={(event) => onChange(event.target.value)}
        rows={3}
        spellCheck={false}
        autoCapitalize="none"
        autoComplete="off"
        aria-invalid={!!error}
        aria-describedby={`${id}-hint${error ? ` ${id}-error` : ""}`}
        className={`w-full resize-none rounded-lg border bg-white p-3 font-mono text-[16px] leading-6 ${
          error ? "border-[#b45a4e]" : "border-input"
        }`}
        placeholder="Enter all 12 saved words, in order"
      />
      <p id={`${id}-hint`} className="mt-1 text-[13px] text-muted-foreground">
        {count}/12 words entered · one complete key
      </p>
      {error && (
        <p
          id={`${id}-error`}
          role="alert"
          className="mt-2 rounded-lg bg-[#fbf0ee] p-3 text-[14px] leading-5 text-[#953f35]"
        >
          {error}
        </p>
      )}
    </div>
  )
}

function PhoneSwitcher({
  device,
  disabled,
  onChange,
}: {
  device: Device
  disabled: boolean
  onChange: (device: Device) => void
}) {
  return (
    <div
      role="group"
      aria-label="Preview phone"
      className="flex gap-1 rounded-xl border border-border bg-white p-1"
    >
      {(["original", "new"] as Device[]).map((phone) => (
        <button
          key={phone}
          type="button"
          aria-pressed={device === phone}
          disabled={disabled}
          onClick={() => onChange(phone)}
          className={`flex min-h-12 flex-1 items-center justify-center gap-2 rounded-lg px-2 text-[13px] font-medium whitespace-nowrap disabled:cursor-not-allowed disabled:opacity-50 ${
            device === phone
              ? "bg-secondary text-primary"
              : "text-muted-foreground hover:bg-background"
          }`}
        >
          <Smartphone size={15} className="hidden shrink-0 min-[420px]:block" />{" "}
          {phone === "original" ? "Original phone" : "New phone"}
        </button>
      ))}
    </div>
  )
}

const screenIcons: Record<Screen, LucideIcon> = {
  welcome: Compass,
  setup: Fingerprint,
  vault: Vault,
  detail: FileKey2,
  edit: File,
  locked: LockKeyhole,
  recovery: ShieldCheck,
  backup: FileDown,
  key: KeyRound,
  "confirm-key": KeyRound,
  "kit-done": CheckCheck,
  practice: FlaskConical,
  "practice-done": ShieldCheck,
  restore: Smartphone,
  "restore-key": KeyRound,
  checking: ShieldCheck,
  verified: FileCheck2,
  "restore-done": CheckCheck,
  error: CircleAlert,
  passkeys: KeyRound,
  service: ArrowUpRight,
  settings: Settings2,
}
const dialogInfo: Record<Exclude<Overlay, null>, [string, string, LucideIcon]> =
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
  }
const errorInfo: Record<RecoveryError, [string, string]> = {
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
}
const practicePrompts = [
  "Use the supplied sample file and key to learn the steps. This tutorial does not create a kit or test your backup.",
  "Enter the matching 12-word sample key. You can review it without changing your own vault.",
  "Check the two restored sample accounts, then finish. Your own vault stays unchanged.",
]
type GuideState = {
  authenticationFailed: boolean
  authenticationWillFail: boolean
  saveWillFail: boolean
  firstAccount: string | null
  searchQuery: string
  fileSaved: boolean
  keyShown: boolean
  keySaved: boolean

  practiceFileChosen: boolean
  practiceKeyEntered: boolean
  backupAccountCount: number
  savedBackupCount: number
  pickerHasFile: boolean
  draftExists: boolean
  practiceRestored: boolean
  newUnlockConfigured: boolean

  errorType: RecoveryError
  unlockMethod: string
  bioPurpose: string
  saveLocation: string
  kitStarted: boolean
  backupStale: boolean
  hasSavedKit: boolean
  selectedFile: boolean
  restoreCount: number
  newPhone: boolean
}
const guideInsights: Record<Screen, [LucideIcon, string, string]> = {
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
}
const dialogInsights: Record<Exclude<Overlay, null>, [LucideIcon, string, string]> =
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
  }
const nextActions: Record<Screen, [string, string]> = {
  welcome: ["Tap Continue", "Set up unlock"],
  setup: ["Choose an unlock method", "Simulated identity prompt"],
  vault: ["Open ShopKart", "Account details"],
  detail: ["Tap Edit account", "Edit the fake account"],
  edit: ["Tap Save account", "Saved account details"],
  locked: ["Tap Unlock with fingerprint", "Simulated identity prompt"],
  recovery: ["Tap Make recovery kit", "Save a backup file"],
  backup: ["Tap Save backup file", "Simulated Save to picker"],
  key: [
    "Tap I saved all 12 words",
    "Confirm the complete key from your saved copy",
  ],
  "confirm-key": [
    "Enter all 12 words, then confirm",
    "Recovery kit ready, if the entry matches",
  ],
  "kit-done": [
    "Tap Back to recovery plan",
    "Your completed kit; the sample walkthrough is optional",
  ],
  practice: ["Follow the sample walkthrough", "The next tutorial step"],
  "practice-done": [
    "Tap Back to your recovery plan",
    "Your recovery kit status is unchanged",
  ],
  restore: [
    "Tap Choose your saved backup file",
    "Choose the location and a saved snapshot",
  ],
  "restore-key": [
    "Enter all 12 words, then tap Check backup and key",
    "Verification or a helpful error",
  ],
  checking: [
    "Wait for the check to finish",
    "Restore summary appears automatically",
  ],
  verified: [
    "Review the accounts, then tap Restore",
    "Replacement confirmation; nothing changes yet",
  ],
  "restore-done": [
    "Tap Open restored vault",
    "View the accounts on the simulated new phone",
  ],
  error: ["Tap Try again", "Retry with the matching key"],
  passkeys: ["Open GitHub", "Service-specific passkey guidance"],
  service: ["Finish the checklist, then go back", "Passkey guidance"],
  settings: ["Tap Change unlock method", "Choose an unlock method"],
}
function getNextAction(
  screen: Screen,
  practiceStep: number,
  overlay: Overlay,
  state: GuideState,
): [string, string] {
  if (overlay === "biometric")
    return [
      state.authenticationFailed ? "Tap Try again" : "Tap Confirm",
      state.authenticationWillFail
        ? "An unsuccessful check keeps this action pending. Retry or cancel."
        : state.bioPurpose === "copy"
          ? "The sample password is copied, without revealing it"
          : state.bioPurpose === "reveal"
            ? "The fake password is shown"
            : "Local access on this phone only",
    ]
  if (overlay === "save")
    return state.saveLocation
      ? [
          "Tap Save",
          state.saveWillFail
            ? "A save error leaves the kit unfinished. Retry Save or choose another location."
            : `Save to ${state.saveLocation} in memory; the complete 12-word key appears next`,
        ]
      : ["Choose a storage location", "Then tap Save. No real file is written"]
  if (overlay === "open")
    return [
      state.pickerHasFile
        ? "Tap Open"
        : screen === "practice"
          ? "Choose Computer for the supplied sample backup"
          : "Select a saved file at its storage location",
      screen === "practice"
        ? "Enter the complete practice key; nothing restores yet"
        : "Enter the matching saved key; no accounts change yet",
    ]
  if (overlay === "replace")
    return [
      "Confirm restore or Cancel",
      "Confirmation changes only the new phone; Cancel leaves both phones unchanged",
    ]
  if (overlay === "delete")
    return [
      "Choose Delete account or Cancel",
      "Existing backup snapshots do not change",
    ]
  if (overlay === "generator")
    return ["Tap Use this password", "Review the account form before saving"]
  if (overlay === "external")
    return ["Tap Return to guidance", "No external website opens"]
  if (screen === "vault")
    return state.firstAccount
      ? ["Open " + state.firstAccount, "Account details"]
      : [
          state.searchQuery ? "Clear the search" : "Tap Add account",
          "Show or create a demo account",
        ]
  if (screen === "setup")
    return [
      state.unlockMethod === "pin"
        ? "Tap Use phone screen lock"
        : "Tap Use fingerprint",
      "Simulated identity prompt",
    ]
  if (screen === "locked" && state.unlockMethod === "pin")
    return ["Tap Unlock with screen lock", "Simulated identity prompt"]
  if (["backup", "key", "confirm-key"].includes(screen) && state.keySaved)
    return [
      "Tap View kit summary",
      "The complete key was confirmed. Use your separately saved copy.",
    ]
  if (screen === "backup")
    return state.fileSaved
      ? [
          "Tap View and save recovery key",
          "Record one complete key: 12 ordered words",
        ]
      : ["Tap Save backup file", "Simulated Save to picker"]
  if (screen === "confirm-key")
    return [
      "Enter all 12 words, then tap Confirm complete key",
      "Recovery kit ready, if the entry matches",
    ]
  if (screen === "practice")
    return [
      [
        "Tap Choose sample backup; its sample key is provided here",
        "Open the supplied file from Computer",
      ],
      [
        state.practiceKeyEntered
          ? "Tap Restore sample accounts"
          : "Enter the 12-word sample key",
        "Only the matching file and key restore these accounts",
      ],
      [
        "Check both accounts, then tap Finish walkthrough",
        "Your own vault and recovery kit remain unchanged",
      ],
    ][practiceStep] as [string, string]
  if (screen === "recovery")
    return [
      state.draftExists
        ? "Choose Continue unfinished kit"
        : "Choose Make recovery kit to prepare",
      "The walkthrough is optional; recovery uses your own saved kit",
    ]
  if (screen === "restore" && !state.savedBackupCount)
    return [
      "Use Phone preview to switch to Original phone",
      "Make a kit there before trying recovery on the new phone",
    ]
  if (screen === "restore-done" && !state.newUnlockConfigured)
    return [
      "Tap Set up unlock",
      "Choose unlocking for this new phone; biometrics are not transferred",
    ]
  if (screen === "verified")
    return [
      "Tap Restore " + state.backupAccountCount + " accounts",
      "A final confirmation; the original phone is unchanged",
    ]
  if (screen === "error")
    return [
      state.errorType === "wrong" ? "Tap Try again" : "Tap Choose another file",
      state.errorType === "wrong"
        ? "Enter the matching saved key"
        : state.errorType.startsWith("missing-")
          ? "Use an existing file-and-key pair. Missing items cannot be reset."
          : "Choose an unchanged, supported backup. Both vaults stay unchanged.",
    ]
  return nextActions[screen]
}
function GuidePanel({
  screen,
  practiceStep,
  overlay,
  state,
  guided,
  onToggle,
}: {
  screen: Screen
  practiceStep: number
  overlay: Overlay
  state: GuideState
  guided: boolean
  onToggle: () => void
}) {
  const [guidePage, setGuidePage] = useState(0)
  useEffect(() => {
    setGuidePage(0)
  }, [screen, practiceStep, overlay])
  const [title, description] = screenInfo[screen]
  const [currentTitle, currentDescription, CurrentIcon] = overlay
    ? dialogInfo[overlay]
    : screen === "error"
      ? [
          ...(errorInfo[state.errorType] ?? errorInfo.wrong),
          CircleAlert,
        ] as [string, string, LucideIcon]
      : [
          title,
          screen === "practice" ? practicePrompts[practiceStep] : description,
          screenIcons[screen],
        ] as [string, string, LucideIcon]
  const [nextAction, nextResult] = getNextAction(
    screen,
    practiceStep,
    overlay,
    state,
  )
  const [InsightIcon, insightTitle, insightCopy] = overlay
    ? dialogInsights[overlay]
    : guideInsights[screen]
  const pages: [LucideIcon, string, string, [string, string][]][] = [
    [
      FileDown,
      "Make recovery kit",
      "Prepare your own accounts before you need recovery.",
      [
        ["Save the file", "Choose where to keep a snapshot of your vault."],
        ["Keep the key separately", "Record all 12 words in the exact order."],
        ["Confirm your copy", "Enter the saved key to finish your kit."],
      ],
    ],
    [
      BookOpen,
      "Optional sample walkthrough",
      "Learning only—not a recovery requirement.",
      [
        ["Start with the sample kit", "A file and key are already provided."],
        ["Choose file → enter key", "Learn how both items work together."],
        ["Check the sample accounts", "Your own vault and kit stay unchanged."],
      ],
    ],
    [
      Smartphone,
      "Restore on a new phone",
      "Bring your saved file AND matching key.",
      [
        [
          "Choose file → enter key",
          "Find the saved file; enter its 12-word key.",
        ],
        ["Review → confirm", "Replaces only the new phone’s vault."],
        ["Set up local unlock", "Only passwords and notes transfer."],
      ],
    ],
    [
      Fingerprint,
      "Unlock is not recovery",
      "These actions solve different problems.",
      [
        [
          "This phone: local unlock",
          "Fingerprint or screen lock opens this vault.",
        ],
        ["Another phone: file AND key", "Both recover your saved accounts."],
        [
          "No email reset or support recovery",
          "Compass cannot replace a missing item.",
        ],
      ],
    ],
    [
      Folder,
      "File & key storage",
      "Keep them in separate safe places.",
      [
        [
          "File: your chosen location",
          "USB drive, Computer, Google Drive, or OneDrive.",
        ],
        [
          "Key: shown after saving the file",
          "One key: 12 ordered words, not 12 keys.",
        ],
        ["Not Compass cloud sync", "Simulated picker. No real file or upload."],
      ],
    ],
    [
      Monitor,
      "Original & new phone",
      "Two separate, simulated devices.",
      [
        ["Original phone", "Create accounts and a recovery kit here."],
        ["New phone", "Restore your kit; set up its own unlock."],
        ["Demo only", "Fake data. Reload resets phones and kits."],
      ],
    ],
  ]
  const pageCount = pages.length + 1
  const [PageIcon, pageTitle, pageDescription, pageSteps] =
    guidePage === 0
      ? [
          CurrentIcon,
          currentTitle,
          currentDescription,
          [],
        ] as [LucideIcon, string, string, [string, string][]]
      : pages[guidePage - 1]
  return (
    <section
      aria-label="Screen guide"
      className="flex h-[360px] shrink-0 flex-col rounded-[20px] border border-border bg-white shadow-[0_12px_36px_-24px_rgba(36,53,44,0.3)]"
    >
      <div className="flex h-14 shrink-0 items-center justify-between gap-2 rounded-t-[20px] border-b border-border bg-background pl-4 pr-2">
        <span className="flex items-center gap-2 text-[13px] font-semibold text-primary">
          <BookOpen size={16} aria-hidden="true" /> Recovery companion
        </span>
        <div
          className="flex items-center gap-1"
          role="group"
          aria-label="Guide navigation"
        >
          <button
            type="button"
            aria-label="Previous guide page"
            disabled={guidePage === 0}
            onClick={() => setGuidePage((current) => current - 1)}
            className="grid size-10 place-items-center rounded-lg text-primary hover:bg-secondary disabled:cursor-default disabled:opacity-30"
          >
            <ArrowLeft size={17} aria-hidden="true" />
          </button>
          <button
            type="button"
            aria-label="Next guide page"
            disabled={guidePage === pageCount - 1}
            onClick={() => setGuidePage((current) => current + 1)}
            className="grid size-10 place-items-center rounded-lg text-primary hover:bg-secondary disabled:cursor-default disabled:opacity-30"
          >
            <ArrowRight size={17} aria-hidden="true" />
          </button>
        </div>
      </div>
      <div className="min-h-0 flex-1 p-4" aria-live="polite" aria-atomic="true">
        <p className="mb-2 flex items-center gap-2 text-[10px] font-medium tracking-[0.08em] text-primary uppercase">
          <PageIcon size={14} aria-hidden="true" />{" "}
          {guidePage === 0 ? "On this screen" : "Flow guide"}
        </p>
        <h2 className="text-[18px] leading-6 font-semibold">{pageTitle}</h2>
        <p className="mt-1.5 text-[12px] leading-[18px] text-muted-foreground">
          {pageDescription}
        </p>
        {guidePage === 0 ? (
          <div className="mt-3 rounded-xl bg-secondary p-3">
            <h3 className="flex items-center gap-2 text-[12px] font-semibold text-primary">
              <InsightIcon size={15} className="shrink-0" aria-hidden="true" />{" "}
              {guided ? "Next step on the phone" : insightTitle}
            </h3>
            <p className="mt-1.5 text-[12px] leading-[18px] text-muted-foreground">
              {guided ? nextAction : insightCopy}
            </p>
            {guided && (
              <p className="mt-1.5 text-[12px] leading-[18px] text-muted-foreground">
                <span className="font-medium text-foreground">Then: </span>
                {nextResult}
              </p>
            )}
          </div>
        ) : (
          <ol className="mt-2 space-y-2">
            {pageSteps.map(([heading, copy], index) => (
              <li key={heading} className="flex items-start gap-2.5">
                <span className="grid size-5 shrink-0 place-items-center rounded-full bg-secondary font-mono text-[10px] font-medium text-primary">
                  {index + 1}
                </span>
                <div>
                  <h3 className="text-[12px] leading-[18px] font-semibold">
                    {heading}
                  </h3>
                  <p className="text-[12px] leading-[18px] text-muted-foreground">
                    {copy}
                  </p>
                </div>
              </li>
            ))}
          </ol>
        )}
      </div>
      <div className="flex h-10 shrink-0 items-center justify-between gap-2 border-t border-border px-4 text-[10px] text-muted-foreground">
        <span
          aria-label={`Guide page ${guidePage + 1} of ${pageCount}`}
          className="font-mono"
        >
          {guidePage + 1} / {pageCount}
        </span>
        {guidePage === 0 ? (
          <button
            type="button"
            aria-pressed={guided}
            aria-label={
              guided ? "Turn off live guidance" : "Turn on step-by-step help"
            }
            onClick={onToggle}
            className="min-h-9 rounded-lg px-2 text-[11px] font-medium text-primary hover:bg-secondary"
          >
            {guided ? "Live help on" : "Live help off"}
          </button>
        ) : (
          <span>Guide only · phone stays unchanged</span>
        )}
      </div>
    </section>
  )
}

function Prototype() {
  const navigate = useNavigate()
  const location = useLocation()
  const [sessionReady, setSessionReady] = useState(false)
  const params = new URLSearchParams(location.search)
  const requestedScreen = params.get("screen") ?? "welcome"
  const screen: Screen =
    sessionReady &&
    Object.prototype.hasOwnProperty.call(screenInfo, requestedScreen)
      ? requestedScreen as Screen
      : "welcome"
  const device: Device =
    sessionReady && params.get("phone") === "new" ? "new" : "original"
  const parsedStep = Number(params.get("step") ?? 0)
  const practiceStep = Number.isFinite(parsedStep)
    ? Math.max(0, Math.min(2, Math.floor(parsedStep)))
    : 0
  const [guideOpen, setGuideOpen] = useState(false)
  const [guidedMode, setGuidedMode] = useState(false)
  const [phoneScale, setPhoneScale] = useState(1)
  const stageRef = useRef<HTMLElement>(null)
  useEffect(() => {
    const stage = stageRef.current
    if (!stage) return
    const observer = new ResizeObserver(([entry]) => {
      const { width, height } = entry.contentRect
      if (width > 0 && height > 0)
        setPhoneScale(
          Math.max(0.1, Math.min(1, (width - 20) / 384, (height - 12) / 824)),
        )
    })
    observer.observe(stage)
    return () => observer.disconnect()
  }, [])
  const requestedOverlay = params.get("dialog")
  const overlay: Overlay =
    sessionReady &&
    requestedOverlay &&
    Object.prototype.hasOwnProperty.call(dialogInfo, requestedOverlay)
      ? requestedOverlay as Exclude<Overlay, null>
      : null
  const setOverlay = (next: Overlay) => {
    if (!next) {
      if (overlay) navigate(-1)
      return
    }
    const nextParams = new URLSearchParams(location.search)
    nextParams.set("dialog", next)
    navigate({ pathname: location.pathname, search: nextParams.toString() }, {
      replace: !!overlay,
    })
  }
  const [originalAccounts, setOriginalAccounts] =
    useState<Account[]>(initialAccounts)
  const [newPhoneAccounts, setNewPhoneAccounts] = useState<Account[]>([])
  const accounts = device === "new" ? newPhoneAccounts : originalAccounts
  const setAccounts =
    device === "new" ? setNewPhoneAccounts : setOriginalAccounts
  const [selectedId, setSelectedId] = useState(1)
  const [form, setForm] = useState<Account>({ ...initialAccounts[0] })
  const [isNew, setIsNew] = useState(false)
  const [query, setQuery] = useState("")
  const [revealed, setRevealed] = useState(false)
  const [deviceSettings, setDeviceSettings] = useState({
    original: { locked: false, unlockMethod: "fingerprint", configured: false },
    new: { locked: false, unlockMethod: "fingerprint", configured: false },
  })
  const locked = deviceSettings[device].locked
  const unlockMethod = deviceSettings[device].unlockMethod
  const setLocked = (value: boolean) =>
    setDeviceSettings((current) => ({
      ...current,
      [device]: { ...current[device], locked: value },
    }))
  const setUnlockMethod = (value: string) =>
    setDeviceSettings((current) => ({
      ...current,
      [device]: { ...current[device], unlockMethod: value, configured: true },
    }))
  const [pendingUnlockMethod, setPendingUnlockMethod] = useState("fingerprint")
  const [setupReturnScreen, setSetupReturnScreen] = useState<Screen>("welcome")
  const [bioPurpose, setBioPurpose] =
    useState<"setup" | "unlock" | "reveal" | "copy">("setup")
  const [returnScreens, setReturnScreens] = useState<Record<Device, Screen>>({
    original: "vault",
    new: "vault",
  })
  const returnScreen = returnScreens[device]
  const setReturnScreen = (next: Screen) =>
    setReturnScreens((current) => ({ ...current, [device]: next }))
  const kitCounter = useRef(0)
  const restoreOrigin = useRef<RestoreOrigin>({
    screen: "recovery",
    phone: "original",
  })
  const [savedBackups, setSavedBackups] = useState<DemoBackup[]>([])
  const [drafts, setDrafts] = useState<Record<Device, KitDraft | null>>({
    original: null,
    new: null,
  })
  const draft = drafts[device]
  const setDraft = (
    value: KitDraft | null | ((current: KitDraft | null) => KitDraft | null),
  ) =>
    setDrafts((current) => ({
      ...current,
      [device]: typeof value === "function" ? value(current[device]) : value,
    }))
  const [backupSaveLocation, setBackupSaveLocation] = useState("")

  const [openLocation, setOpenLocation] = useState("USB drive")
  const [confirmValue, setConfirmValue] = useState("")
  const [keyError, setKeyError] = useState("")
  const [restoreValue, setRestoreValue] = useState("")
  const [errorType, setErrorType] = useState<RecoveryError>("wrong")
  const [authenticationFailed, setAuthenticationFailed] = useState(false)
  const [saveError, setSaveError] = useState("")
  const authenticationFailures = useRef(new Set<string>())
  const saveFailures = useRef(new Set<number>())
  useEffect(() => {
    setAuthenticationFailed(false)
    setSaveError("")
  }, [overlay])

  const [practiceKeyValue, setPracticeKeyValue] = useState("")
  const [practiceKeyError, setPracticeKeyError] = useState("")
  const [practiceFileChosen, setPracticeFileChosen] = useState(false)
  const [practiceRestored, setPracticeRestored] = useState(false)

  const [practiceCompleted, setPracticeCompleted] = useState(false)
  const [toast, setToast] = useState("")
  const [length, setLength] = useState(16)
  const [letters, setLetters] = useState(true)
  const [numbers, setNumbers] = useState(true)
  const [symbols, setSymbols] = useState(true)
  const [generatorSeed, setGeneratorSeed] = useState(0)
  const [service, setService] = useState("Google account")
  const [phoneServiceChecks, setPhoneServiceChecks] =
    useState<Record<Device, Record<string, boolean[]>>>({
      original: {
        "Google account": [true, true, false],
        GitHub: [false, false, false],
      },
      new: {
        "Google account": [false, false, false],
        GitHub: [false, false, false],
      },
    })
  const serviceChecks = phoneServiceChecks[device]
  const setServiceChecks = (
    update: (current: Record<string, boolean[]>) => Record<string, boolean[]>,
  ) =>
    setPhoneServiceChecks((current) => ({
      ...current,
      [device]: update(current[device]),
    }))
  const [formError, setFormError] = useState("")
  const [savePurpose, setSavePurpose] = useState("backup")
  const [selectedBackupId, setSelectedBackupId] = useState<number | null>(null)
  const [verifiedBackupId, setVerifiedBackupId] = useState<number | null>(null)
  const [pickerBackupId, setPickerBackupId] = useState<number | null>(null)
  const selectedBackup = savedBackups.find(
    (backup) => backup.id === selectedBackupId,
  )
  const availableBackups = savedBackups.filter(
    (backup) => backup.location === openLocation,
  )
  const currentDraft = draft?.sourceDevice === device ? draft : null
  const fileSaved = !!currentDraft?.backup
  const keyShown = !!currentDraft?.viewed
  const keySaved = !!currentDraft?.backup?.confirmed
  const words = currentDraft?.key ?? []
  const latestKit = [...savedBackups]
    .reverse()
    .find((backup) => backup.sourceDevice === device && backup.confirmed)
  const lastSavedBackup = [...savedBackups]
    .reverse()
    .find((backup) => backup.sourceDevice === device)
  const lastBackup = lastSavedBackup?.createdAt ?? null
  const readiness =
    currentDraft && !keySaved
      ? 3
      : !latestKit
        ? 0
        : JSON.stringify(latestKit.accounts) !== JSON.stringify(accounts)
          ? 1
          : 2
  const promptMethod =
    bioPurpose === "setup" ? pendingUnlockMethod : unlockMethod
  const authenticationAttempt = `${device}:${bioPurpose}:${promptMethod}`
  const authenticationWillFail = !authenticationFailures.current.has(
    authenticationAttempt,
  )
  const saveWillFail =
    !!currentDraft && !saveFailures.current.has(currentDraft.id)
  const PromptIcon = promptMethod === "pin" ? Smartphone : Fingerprint
  const pickerLocation = overlay === "open" ? openLocation : backupSaveLocation
  const setPickerLocation =
    overlay === "open" ? setOpenLocation : setBackupSaveLocation
  const contentRef = useRef<HTMLDivElement>(null)
  const moderatorRef = useRef<HTMLElement>(null)
  const dialogRef = useRef<HTMLElement>(null)
  useEffect(() => {
    if (saveError && dialogRef.current)
      dialogRef.current.scrollTo(0, dialogRef.current.scrollHeight)
  }, [saveError])
  const selected =
    accounts.find((account) => account.id === selectedId) ?? accounts[0]
  const go = (next: Screen, options: NavigationOptions = {}) => {
    setRevealed(false)
    setToast("")
    const nextParams = new URLSearchParams({
      screen: next,
      phone: options.phone ?? device,
    })
    if (next === "practice")
      nextParams.set("step", String(options.step ?? practiceStep))
    navigate({ pathname: location.pathname, search: nextParams.toString() }, {
      replace: options.replace ?? !!overlay,
    })
  }
  const setPracticeStep = (step: number) => go("practice", { step })
  useEffect(() => {
    if (location.search)
      navigate({ pathname: location.pathname, search: "" }, { replace: true })
  }, [])
  useEffect(() => {
    if (!location.search) setSessionReady(true)
  }, [location.search])
  useEffect(() => {
    setRevealed(false)
  }, [screen, device])
  useEffect(() => {
    setServiceChecks((current) =>
      Object.fromEntries(
        Object.entries(current).map(([name, checks]) => {
          const account = accounts.find((item) => item.site === name)
          return [
            name,
            [account?.passkey ?? false, account?.checked ?? false, checks[2]],
          ]
        }),
      ),
    )
  }, [accounts, device])
  useEffect(() => {
    if (guideOpen && window.innerWidth < 860) return
    contentRef.current?.scrollTo(0, 0)
    moderatorRef.current?.scrollTo(0, 0)
    const frame = requestAnimationFrame(() => {
      const heading =
        contentRef.current?.parentElement?.querySelector<HTMLElement>(
          "[data-section-heading]",
        ) ?? contentRef.current?.querySelector<HTMLElement>("h1, h2")
      if (heading) {
        heading.setAttribute("tabindex", "-1")
        heading.focus({ preventScroll: true })
      }
    })
    return () => cancelAnimationFrame(frame)
  }, [screen, device, guideOpen, practiceStep, practiceFileChosen])
  useEffect(() => {
    if (
      !overlay ||
      (guideOpen && window.matchMedia("(max-width: 859px)").matches)
    )
      return
    const previousFocus = document.activeElement as HTMLElement | null
    const dialog = dialogRef.current
    const focusables = () =>
      Array.from(
        dialog?.querySelectorAll<HTMLElement>(
          'button:not(:disabled), input, select, textarea, [tabindex="0"]',
        ) ?? [],
      )
    focusables()[0]?.focus()
    const handleKey = (event: KeyboardEvent) => {
      if (event.key === "Escape") {
        event.preventDefault()
        setOverlay(null)
      }
      if (event.key !== "Tab") return
      const elements = focusables()
      const first = elements[0]
      const last = elements[elements.length - 1]
      if (event.shiftKey && document.activeElement === first) {
        event.preventDefault()
        last?.focus()
      } else if (!event.shiftKey && document.activeElement === last) {
        event.preventDefault()
        first?.focus()
      }
    }
    document.addEventListener("keydown", handleKey)
    return () => {
      document.removeEventListener("keydown", handleKey)
      previousFocus?.focus()
    }
  }, [overlay, guideOpen])
  useEffect(() => {
    if (!toast) return
    const timer = setTimeout(() => setToast(""), 4000)
    return () => clearTimeout(timer)
  }, [toast])
  useEffect(() => {
    if (screen !== "checking") return
    const timer = setTimeout(() => go("verified", { replace: true }), 900)
    return () => clearTimeout(timer)
  }, [screen])
  const notify = (message: string) => setToast(message)
  const copySamplePassword = async () => {
    if (!selected) return
    try {
      await navigator.clipboard.writeText(selected.password)
      notify("Sample password copied.")
    } catch {
      notify("Clipboard unavailable. Show the password to copy it manually.")
    }
  }
  const copyPassword = () => {
    if (revealed) void copySamplePassword()
    else openBio("copy")
  }
  const updateAccountStatus = (
    account: Account,
    field: "passkey" | "checked",
    value: boolean,
  ) => {
    setAccounts((current) =>
      current.map((item) =>
        item.id === account.id ? { ...item, [field]: value } : item,
      ),
    )
    if (serviceChecks[account.site]) {
      setServiceChecks((current) => {
        const checks = [...current[account.site]]
        checks[field === "passkey" ? 0 : 1] = value
        return { ...current, [account.site]: checks }
      })
    }
  }
  const beginBackup = () => {
    if (currentDraft && !keySaved) {
      go(
        currentDraft.backup
          ? currentDraft.viewed
            ? "confirm-key"
            : "key"
          : "backup",
      )
      return
    }
    startNewKit()
  }
  const startNewKit = () => {
    const id = ++kitCounter.current
    setDraft({
      id,
      key: makeDemoKey(id),
      backup: null,
      viewed: false,
      sourceDevice: device,
    })
    setBackupSaveLocation("")
    setConfirmValue("")
    setKeyError("")
    go("backup")
  }
  const beginPractice = () => {
    setPracticeKeyValue("")
    setPracticeKeyError("")
    setPracticeFileChosen(false)
    setPracticeRestored(false)

    go("practice", { step: 0 })
  }
  const triggerError = (type: RecoveryError) => {
    setVerifiedBackupId(null)
    setErrorType(type)
    go("error")
  }
  const startRestore = () => {
    if (
      ![
        "restore",
        "restore-key",
        "checking",
        "verified",
        "restore-done",
        "error",
      ].includes(screen)
    )
      restoreOrigin.current = { screen, phone: device }
    setRestoreValue("")
    setSelectedBackupId(null)
    setVerifiedBackupId(null)
    setPickerBackupId(null)
    go("restore", { phone: "new" })
  }
  const switchPhone = (phone: Device) => {
    if (phone === device) return
    setQuery("")
    setGuideOpen(false)
    if (
      phone === "new" &&
      !newPhoneAccounts.length &&
      !deviceSettings.new.configured
    ) {
      startRestore()
      return
    }
    if (phone === "new" && !deviceSettings.new.configured) {
      setSetupReturnScreen("restore-done")
      setPendingUnlockMethod("fingerprint")
      go("setup", { phone })
      return
    }
    go(deviceSettings[phone].locked ? "locked" : "vault", { phone })
  }
  useEffect(() => {
    if (locked && !["welcome", "setup", "locked"].includes(screen)) {
      setReturnScreen(screen)
      go("locked", { replace: true })
      return
    }
    if (screen === "locked" && !locked) {
      go(returnScreen, { replace: true })
      return
    }
    if (
      device === "new" &&
      newPhoneAccounts.length &&
      !deviceSettings.new.configured &&
      [
        "vault",
        "detail",
        "edit",
        "recovery",
        "passkeys",
        "service",
        "settings",
      ].includes(screen)
    ) {
      setSetupReturnScreen("restore-done")
      setPendingUnlockMethod("fingerprint")
      go("setup", { replace: true })
      return
    }
    if (
      ["backup", "key", "confirm-key", "kit-done"].includes(screen) &&
      !currentDraft
    ) {
      go("recovery", { replace: true })
      return
    }
    if (
      ["checking", "verified"].includes(screen) &&
      (!selectedBackup || verifiedBackupId !== selectedBackup.id)
    ) {
      go(selectedBackup ? "restore-key" : "restore", { replace: true })
      return
    }
    if (screen === "practice") {
      if (practiceStep > 0 && !practiceFileChosen)
        go("practice", { step: 0, replace: true })
      else if (practiceStep > 1 && !practiceRestored)
        go("practice", { step: 1, replace: true })
    }
  }, [
    screen,
    device,
    locked,
    practiceStep,
    practiceFileChosen,

    practiceRestored,

    verifiedBackupId,
    deviceSettings.new.configured,
    newPhoneAccounts.length,
  ])
  const openBio = (purpose: "setup" | "unlock" | "reveal" | "copy") => {
    setBioPurpose(purpose)
    setOverlay("biometric")
  }
  const chooseNav = (next: Screen) => {
    if (locked) {
      setReturnScreen(next)
      go("locked")
    } else go(next)
  }
  const currentTab = [
    "recovery",
    "backup",
    "key",
    "confirm-key",
    "kit-done",
    "practice",
    "practice-done",
    "restore",
    "restore-key",
    "checking",
    "verified",
    "restore-done",
    "error",
  ].includes(screen)
    ? "recovery"
    : ["passkeys", "service"].includes(screen)
      ? "passkeys"
      : screen === "settings"
        ? "settings"
        : "vault"
  const titles: Partial<Record<Screen, string>> = {
    welcome: "Passkey Compass",
    setup: "Passkey Compass",
    vault: "Passkey Compass",
    detail: "Account details",
    edit: "Your vault",
    locked: "Passkey Compass",
    recovery: "Recovery",
    backup: "Recovery kit",
    key: "Recovery kit",
    "confirm-key": "Recovery kit",
    "kit-done": "Recovery",
    practice: "Recovery help",
    "practice-done": "Recovery help",
    restore: "Restore on a new phone",
    "restore-key": "Restore on a new phone",
    checking: "Restore on a new phone",
    verified: "Restore on a new phone",
    "restore-done": "Recovery",
    error: "Restore on a new phone",
    passkeys: "Passkeys",
    service: "Passkey guidance",
    settings: "Settings",
  }
  const sectionHeadingInHeader = ["recovery", "passkeys", "settings"].includes(
    screen,
  )
  const back = () => {
    if (device === "new" && screen === "restore") {
      go(restoreOrigin.current.screen, {
        phone: restoreOrigin.current.phone,
        replace: true,
      })
      return
    }
    if (screen === "restore-done") {
      go(restoreOrigin.current.screen, {
        phone: restoreOrigin.current.phone,
        replace: true,
      })
      return
    }
    if (screen === "practice" && practiceStep > 0) {
      go("practice", { step: practiceStep - 1, replace: true })
      return
    }
    if (screen === "kit-done" || screen === "practice-done") {
      go("recovery", { replace: true })
      return
    }
    if (
      device === "new" &&
      screen === "setup" &&
      !deviceSettings.new.configured
    ) {
      go("restore-done")
      return
    }
    if ((window.history.state?.idx ?? 0) > 0) {
      navigate(-1)
      return
    }
    const parent: Partial<Record<Screen, Screen>> = {
      setup: setupReturnScreen,
      detail: "vault",
      edit: isNew ? "vault" : "detail",
      backup: "recovery",
      key: "backup",
      "confirm-key": "backup",
      "kit-done": "recovery",
      practice: "recovery",
      "practice-done": "recovery",
      restore: "recovery",
      "restore-key": "restore",
      error: "restore",
      verified: "recovery",
      "restore-done": "recovery",
      service: "passkeys",
    }
    go(parent[screen] ?? "vault")
  }
  const hasBack = ![
    "welcome",
    "vault",
    "locked",
    "recovery",
    "passkeys",
    "settings",
    "checking",
  ].includes(screen)
  const charset = `${
    letters ? "abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ" : ""
  }${numbers ? "23456789" : ""}${symbols ? "!@#$%-_" : ""}`
  const generated = Array.from(
    { length },
    (_, index) =>
      charset[(index * 19 + generatorSeed * 7 + 5) % charset.length] ?? "",
  ).join("")
  const sampleRows = (
    <div className="mb-4 overflow-hidden rounded-xl border border-border bg-white">
      {practiceAccounts.map((account) => (
        <div
          key={account.id}
          className="flex items-center gap-3 border-b border-border p-3 last:border-0"
        >
          <Tile
            icon={account.site === "Sample Shop" ? ShoppingBag : BookOpen}
          />
          <div className="min-w-0 flex-1">
            <p className="font-medium">{account.site}</p>
            <p className="mt-1 truncate text-[14px] text-muted-foreground">
              {account.username}
            </p>
            {practiceStep === 2 && (
              <p className="mt-2 font-mono text-[14px]">
                <span className="sr-only">Sample password: </span>
                {account.password}
              </p>
            )}
          </div>
          {practiceStep === 2 && (
            <Check size={17} className="shrink-0 text-primary" />
          )}
        </div>
      ))}
    </div>
  )
  let body: ReactNode

  switch (screen) {
    case "welcome":
      body = (
        <>
          <AppLogo className="mb-5 size-16 rounded-[18px] shadow-[0_8px_20px_-10px_rgba(27,70,48,0.55)]" />
          <Heading title="Your passwords. Your phone.">
            No app account. No automatic cloud sync.
          </Heading>
          <div className="mb-5 grid grid-cols-2 gap-3">
            <div className="rounded-xl border border-border bg-white p-3.5">
              <Fingerprint
                size={26}
                strokeWidth={1.5}
                className="mb-3 text-primary"
              />
              <h2 className="mb-2 text-[16px] leading-5 font-semibold">
                Unlock{" "}
                <span className="block text-[13px] font-normal text-muted-foreground">
                  (this phone)
                </span>
              </h2>
              <p className="text-[16px] leading-[1.45] text-muted-foreground">
                Your fingerprint opens this phone only.
              </p>
            </div>
            <div className="rounded-xl border border-border bg-white p-3.5">
              <FileKey2
                size={26}
                strokeWidth={1.5}
                className="mb-3 text-primary"
              />
              <h2 className="mb-2 text-[16px] leading-5 font-semibold">
                Recover{" "}
                <span className="block text-[13px] font-normal text-muted-foreground">
                  (another phone)
                </span>
              </h2>
              <p className="text-[16px] leading-[1.45] text-muted-foreground">
                You need your backup file{" "}
                <strong className="text-foreground">AND</strong> recovery key.
              </p>
            </div>
          </div>
          <div className="mb-5 rounded-2xl bg-secondary p-4">
            <p className="text-[14px] leading-5 text-muted-foreground">
              No reset email or support recovery. Keep both your file and key
              safe.
            </p>
          </div>
        </>
      )
      break
    case "setup":
      body = (
        <>
          <Heading title="Unlock your vault">
            {device === "new"
              ? "Set up unlocking on this new phone."
              : "Choose how to open the vault on this phone."}
          </Heading>
          <div
            className="mb-5 space-y-3"
            role="radiogroup"
            aria-label="Unlock method"
            onKeyDown={(event) => {
              if (
                ![
                  "ArrowLeft",
                  "ArrowRight",
                  "ArrowUp",
                  "ArrowDown",
                  "Home",
                  "End",
                ].includes(event.key)
              )
                return
              event.preventDefault()
              const next =
                event.key === "Home"
                  ? "fingerprint"
                  : event.key === "End"
                    ? "pin"
                    : pendingUnlockMethod === "pin"
                      ? "fingerprint"
                      : "pin"
              setPendingUnlockMethod(next)
              event.currentTarget
                .querySelector<HTMLButtonElement>(`[data-method="${next}"]`)
                ?.focus()
            }}
          >
            {[
              {
                id: "fingerprint",
                icon: Fingerprint,
                title: "Fingerprint or face",
                desc: "Use your phone’s biometrics",
              },
              {
                id: "pin",
                icon: Smartphone,
                title: "Phone screen lock",
                desc: "PIN, pattern or password",
              },
            ].map((option) => (
              <button
                key={option.id}
                role="radio"
                data-method={option.id}
                tabIndex={pendingUnlockMethod === option.id ? 0 : -1}
                aria-checked={pendingUnlockMethod === option.id}
                onClick={() => setPendingUnlockMethod(option.id)}
                className={`flex min-h-24 w-full items-center gap-3 rounded-xl border p-4 text-left ${
                  pendingUnlockMethod === option.id
                    ? "border-primary bg-secondary"
                    : "border-border bg-white"
                }`}
              >
                <option.icon
                  size={26}
                  className="shrink-0 text-primary"
                  strokeWidth={1.6}
                />
                <div className="flex-1">
                  <p className="text-[16px] font-semibold">{option.title}</p>
                  <p className="mt-1 text-[16px] text-muted-foreground">
                    {option.desc}
                  </p>
                </div>
                <span
                  className={`flex size-5 shrink-0 items-center justify-center rounded-full border ${
                    pendingUnlockMethod === option.id
                      ? "border-primary"
                      : "border-input"
                  }`}
                >
                  {pendingUnlockMethod === option.id && (
                    <span className="size-2.5 rounded-full bg-primary" />
                  )}
                </span>
              </button>
            ))}
          </div>
          <Note icon={ShieldCheck}>
            Unlocking works on this phone only—not for recovery.
          </Note>
          <Button className="w-full" onClick={() => openBio("setup")}>
            {pendingUnlockMethod === "pin"
              ? "Use phone screen lock"
              : "Use fingerprint"}
          </Button>
        </>
      )
      break
    case "vault":
      body = (
        <>
          <div className="mb-5 flex items-start justify-between">
            <div>
              <h1 className="text-[28px] font-semibold tracking-[-0.6px]">
                Your vault
              </h1>
              <p className="mt-1 text-[16px] text-muted-foreground">
                {accounts.length} saved{" "}
                {accounts.length === 1 ? "account" : "accounts"}
              </p>
            </div>
          </div>
          <div className="relative mb-5">
            <label className="block">
              <span className="sr-only">Search saved accounts</span>
              <Search
                size={19}
                className="absolute top-3.5 left-3 text-muted-foreground"
              />
              <input
                value={query}
                onChange={(event) => setQuery(event.target.value)}
                placeholder="Search accounts"
                className="h-12 w-full rounded-lg border border-input bg-white pr-12 pl-10 text-[16px]"
              />
            </label>
            {query && (
              <div className="absolute top-0 right-0">
                <IconButton
                  icon={X}
                  label="Clear search"
                  onClick={() => setQuery("")}
                />
              </div>
            )}
          </div>
          <div className="mb-5 overflow-hidden rounded-xl border border-border bg-white">
            {accounts
              .filter((account) =>
                `${account.site} ${account.username}`
                  .toLowerCase()
                  .includes(query.toLowerCase()),
              )
              .map((account) => {
                const AccountIcon = accountIcons[account.site] ?? Vault
                return (
                  <button
                    key={account.id}
                    onClick={() => {
                      setSelectedId(account.id)
                      go("detail")
                    }}
                    className="group flex min-h-[76px] w-full items-center gap-3 border-b border-border px-3 py-2.5 text-left last:border-0 hover:bg-background"
                  >
                    <span className="flex size-10 shrink-0 items-center justify-center rounded-xl border border-border text-lg font-semibold text-primary">
                      <AccountIcon size={20} strokeWidth={1.7} />
                    </span>
                    <div className="min-w-0 flex-1">
                      <p className="text-[16px] font-medium">{account.site}</p>
                      <p className="mt-1 truncate text-[14px] text-muted-foreground">
                        {account.username}
                      </p>
                    </div>
                    <ChevronRight
                      size={18}
                      className="shrink-0 text-muted-foreground transition-transform group-active:translate-x-1"
                    />
                  </button>
                )
              })}
            {accounts.filter((account) =>
              `${account.site} ${account.username}`
                .toLowerCase()
                .includes(query.toLowerCase()),
            ).length === 0 && (
              <div className="flex flex-col items-center p-6 text-center">
                <Tile icon={query ? Search : Vault} />
                <h2 className="mt-4 font-semibold">
                  {query ? "No matching accounts" : "Your vault is empty"}
                </h2>
                <p className="mt-2 text-[14px] leading-5 text-muted-foreground">
                  {query
                    ? "Try a site name or username."
                    : "Add a sample account to get started."}
                </p>
                {query && (
                  <Button
                    kind="ghost"
                    className="mt-2"
                    onClick={() => setQuery("")}
                  >
                    Clear search
                  </Button>
                )}
              </div>
            )}
          </div>
        </>
      )
      break
    case "locked":
      body = (
        <div className="flex min-h-[550px] flex-col items-center justify-center text-center">
          <Tile icon={LockKeyhole} large />
          <div className="mt-5">
            <Badge>Locked</Badge>
          </div>
          <h1 className="mt-4 text-[28px] font-semibold">
            Your vault is locked.
          </h1>
          <p className="mt-3 mb-7 text-[16px] leading-6 text-muted-foreground">
            Your passwords stay on this phone.
          </p>
          <Button className="w-full" onClick={() => openBio("unlock")}>
            {unlockMethod === "pin" ? (
              <Smartphone size={20} />
            ) : (
              <Fingerprint size={20} />
            )}{" "}
            {unlockMethod === "pin"
              ? "Unlock with screen lock"
              : "Unlock with fingerprint"}
          </Button>
          <p className="mt-5 text-[14px] leading-5 text-muted-foreground">
            Unlocking opens this phone only. Another phone needs your backup
            file AND recovery key.
          </p>
        </div>
      )
      break
    case "detail":
      body = selected ? (
        <>
          <div className="mb-5 flex items-center gap-3">
            <Tile icon={accountIcons[selected.site] ?? Vault} />
            <div>
              <h1 className="text-[26px] font-semibold">{selected.site}</h1>
              <Badge>Demo account</Badge>
            </div>
          </div>
          <div className="mb-5 rounded-xl border border-border bg-white p-4">
            <p className="mb-1 text-[13px] text-muted-foreground">Username</p>
            <p className="mb-5 break-all text-[16px]">{selected.username}</p>
            <p className="text-[13px] text-muted-foreground">Password</p>
            <div className="flex items-center justify-between">
              <p className="min-w-0 break-all font-mono text-[16px]">
                {revealed ? selected.password : "••••••••••••"}
              </p>
              <div className="flex">
                <IconButton
                  icon={revealed ? EyeOff : Eye}
                  label={
                    revealed ? "Hide password" : "Reveal password after unlock"
                  }
                  onClick={() =>
                    revealed ? setRevealed(false) : openBio("reveal")
                  }
                />
                <IconButton
                  icon={Copy}
                  label="Copy fake password"
                  onClick={copyPassword}
                />
              </div>
            </div>
          </div>
          <div className="mb-5 rounded-xl border border-border bg-white p-4">
            <div className="mb-3 flex items-center justify-between">
              <h2 className="font-semibold">Sign-in status</h2>
              <Badge>User-reported</Badge>
            </div>
            <p className="mb-3 text-[16px]">
              Password saved: <strong className="font-medium">Yes</strong>
            </p>
            <Toggle
              label={`Passkey created: ${
                selected.passkey ? "Yes" : "Not confirmed"
              }`}
              checked={selected.passkey}
              onChange={() =>
                updateAccountStatus(selected, "passkey", !selected.passkey)
              }
            />
            <Toggle
              label={`Recovery method checked: ${
                selected.checked ? "Yes" : "Not checked"
              }`}
              checked={selected.checked}
              onChange={() =>
                updateAccountStatus(selected, "checked", !selected.checked)
              }
            />
            <p className="mt-2 text-[14px] leading-5 text-muted-foreground">
              Your updates, not verified by Compass.
            </p>
          </div>
          <p className="mb-1 text-[13px] font-medium text-muted-foreground">
            Notes
          </p>
          <p className="mb-5 text-[16px] leading-6">
            {selected.notes || "No notes added."}
          </p>
          <Button
            className="w-full"
            onClick={() => {
              setIsNew(false)
              setForm({ ...selected })
              setFormError("")
              go("edit")
            }}
          >
            Edit account
          </Button>
          <Button
            kind="ghost"
            className="mt-2 w-full text-[#953f35]"
            onClick={() => setOverlay("delete")}
          >
            <Trash2 size={17} /> Delete this account
          </Button>
        </>
      ) : null
      break
    case "edit":
      body = (
        <>
          <Heading title={isNew ? "Add account" : "Edit account"}>
            Demo: use sample details, never a real password.
          </Heading>
          <Field
            label="Site or app"
            value={form.site}
            onChange={(value) => setForm({ ...form, site: value })}
            placeholder="e.g. Demo Shop"
            error={
              formError && !form.site.trim()
                ? "Add a made-up site name."
                : undefined
            }
          />
          <Field
            label="Username"
            value={form.username}
            onChange={(value) => setForm({ ...form, username: value })}
            placeholder="demo.user@example.com"
          />
          <Field
            label="Password"
            value={form.password}
            type={revealed ? "text" : "password"}
            onChange={(value) => setForm({ ...form, password: value })}
            error={
              formError && !form.password
                ? "Add or generate a fake password."
                : undefined
            }
          >
            <IconButton
              icon={revealed ? EyeOff : Eye}
              label="Toggle fake password visibility"
              onClick={() =>
                revealed ? setRevealed(false) : openBio("reveal")
              }
            />
          </Field>
          <Button
            kind="ghost"
            className="mb-3 px-0"
            onClick={() => setOverlay("generator")}
          >
            <KeyRound size={17} /> Generate password <ChevronRight size={17} />
          </Button>
          <label htmlFor="notes" className="mb-2 block text-[16px] font-medium">
            Notes
          </label>
          <textarea
            id="notes"
            value={form.notes}
            onChange={(event) =>
              setForm({ ...form, notes: event.target.value })
            }
            rows={3}
            className="mb-5 w-full resize-none rounded-lg border border-input bg-white p-3 text-[16px]"
            placeholder="Optional, made-up notes"
          />
          <Button
            className="w-full"
            onClick={() => {
              if (!form.site.trim() || !form.password) {
                setFormError("required")
                return
              }
              setAccounts((current) =>
                isNew
                  ? [...current, form]
                  : current.map((account) =>
                      account.id === form.id ? form : account,
                    ),
              )
              setSelectedId(form.id)
              if (isNew) go("detail", { replace: true })
              else navigate(-1)
              notify("Demo account saved.")
            }}
          >
            Save account
          </Button>
        </>
      )
      break
    case "recovery":
      body = (
        <>
          <p className="mb-4 text-[16px] leading-6 text-muted-foreground">
            Recovery needs both your backup file and key.
          </p>
          <div className="mb-8 space-y-3">
            <button
              onClick={beginBackup}
              className="flex min-h-24 w-full items-start gap-3 rounded-xl bg-primary p-3 text-left text-white hover:bg-[#28583e]"
            >
              <FileDown
                size={23}
                className="mt-1 shrink-0"
                aria-hidden="true"
              />
              <span>
                <span className="block text-[16px] font-semibold">
                  {currentDraft && !keySaved
                    ? "Continue unfinished kit"
                    : "Make recovery kit"}
                </span>
                <span className="mt-1 block text-[14px] leading-5">
                  Save your accounts and a separate 12-word key.
                </span>
              </span>
            </button>
            <button
              onClick={startRestore}
              className="flex min-h-24 w-full items-start gap-3 rounded-xl border border-border bg-white p-3 text-left hover:bg-secondary"
            >
              <Smartphone
                size={23}
                className="mt-1 shrink-0 text-primary"
                aria-hidden="true"
              />
              <span>
                <span className="block text-[16px] font-semibold">
                  Restore on a new phone
                </span>
                <span className="mt-1 block text-[14px] leading-5 text-muted-foreground">
                  Use your saved backup file and key.
                </span>
              </span>
            </button>
          </div>
          <details className="mb-5 rounded-xl border border-border bg-white p-4">
            <summary className="flex min-h-12 cursor-pointer items-center gap-2 text-[14px] font-semibold">
              <ShieldCheck size={18} className="shrink-0 text-primary" />
              {readinessStates[readiness]}
            </summary>
            {latestKit && (
              <p className="text-[13px] leading-5 text-muted-foreground">
                Completed kit: {latestKit.name} · {latestKit.accounts.length}{" "}
                accounts.{" "}
                {JSON.stringify(latestKit.accounts) === JSON.stringify(accounts)
                  ? "Matches this vault."
                  : "Older snapshot; export an updated kit."}
              </p>
            )}
            <p className="mt-2 text-[13px] text-muted-foreground">
              Last file saved: {lastBackup ?? "Not yet"}
            </p>
            {currentDraft && !keySaved && (
              <p className="mt-2 text-[13px] leading-5 text-primary">
                Unfinished kit:{" "}
                {fileSaved
                  ? "file saved; key not confirmed."
                  : "file and key still need saving."}{" "}
                Your progress is kept.
              </p>
            )}
          </details>
          <section
            aria-label="Optional recovery help"
            className="border-t border-border pt-3"
          >
            <p className="px-1 text-[12px] font-medium text-muted-foreground">
              Help & learning
            </p>
            <button
              type="button"
              onClick={beginPractice}
              className="mt-1 flex min-h-[72px] w-full items-center gap-3 rounded-lg px-1 py-3 text-left transition-colors hover:bg-secondary active:bg-secondary"
            >
              <BookOpen
                size={20}
                strokeWidth={1.7}
                className="shrink-0 text-muted-foreground"
                aria-hidden="true"
              />
              <span className="min-w-0 flex-1">
                <span className="block text-[14px] font-medium">
                  Practice with sample data
                </span>
                <span className="mt-1 block text-[12px] leading-5 text-muted-foreground">
                  Optional · doesn’t recover your accounts
                </span>
              </span>
              <ChevronRight
                size={17}
                className="shrink-0 text-muted-foreground"
                aria-hidden="true"
              />
            </button>
            {practiceCompleted && (
              <p className="mt-1 pl-9 text-[12px] leading-5 text-muted-foreground">
                Walkthrough completed · kit status unchanged
              </p>
            )}
          </section>
        </>
      )
      break
    case "backup":
      body = (
        <>
          <Progress
            labels={["Save file", "Save key", "Confirm"]}
            step={fileSaved ? 1 : 0}
          />
          <Heading title="Make your recovery kit">
            Save a backup of your {accounts.length} accounts, then record its
            key.
          </Heading>
          <p className="mb-4 text-[13px] leading-5 text-muted-foreground">
            Includes passwords and notes—not passkeys or phone biometrics.
          </p>
          <div className="mb-5 space-y-3 rounded-xl border border-border bg-white p-4">
            <CheckRow done={fileSaved} next={!fileSaved}>
              Backup file
              {fileSaved && (
                <p className="mt-1 text-[13px] font-normal text-muted-foreground">
                  {currentDraft?.backup?.name} ·{" "}
                  {currentDraft?.backup?.location}
                </p>
              )}
            </CheckRow>
            <CheckRow done={keySaved} next={fileSaved && !keySaved}>
              One complete 12-word recovery key
            </CheckRow>
          </div>
          <Note icon={FileKey2}>
            Save the file somewhere you can access without this phone. Your key
            appears next.
          </Note>
          <Button
            className="w-full"
            disabled={!currentDraft}
            onClick={() => {
              if (fileSaved) {
                setDraft((current) =>
                  current ? { ...current, viewed: true } : current,
                )
                go(keySaved ? "kit-done" : "key")
              } else {
                setSavePurpose("backup")
                setOverlay("save")
              }
            }}
          >
            {fileSaved
              ? keySaved
                ? "View kit summary"
                : "View and save recovery key"
              : "Save backup file"}
            <ArrowRight size={17} />
          </Button>
        </>
      )
      break
    case "key":
      body = (
        <>
          <Progress labels={["Save file", "Save key", "Confirm"]} step={1} />
          <Heading
            title={keySaved ? "Recovery key saved" : "Your recovery key"}
          >
            {keySaved
              ? "Use the copy you saved separately."
              : "Write down or copy all 12 words, then save them separately."}
          </Heading>
          {!keySaved && (
            <RecoveryKeyWords
              words={words}
              fileName={currentDraft?.backup?.name}
            />
          )}
          <Note warning icon={KeyRound}>
            {keySaved
              ? "A lost key cannot be reset. Use your separately saved copy."
              : "Key hidden after confirmation. No key reset."}
          </Note>
          <Button
            className="mt-5 w-full"
            onClick={() => {
              setConfirmValue("")
              setKeyError("")
              go(keySaved ? "kit-done" : "confirm-key")
            }}
          >
            {keySaved ? "View kit summary" : "I saved all 12 words"}
            <ArrowRight size={17} />
          </Button>
        </>
      )
      break
    case "confirm-key":
      body = (
        <>
          <Progress labels={["Save file", "Save key", "Confirm"]} step={2} />
          <Heading title="Check your saved copy">
            Enter all 12 words from the copy you saved.
          </Heading>
          {!keySaved && (
            <KeyEntry
              label="Confirm your 12-word key"
              value={confirmValue}
              onChange={(value) => {
                setConfirmValue(value)
                setKeyError("")
              }}
              error={keyError}
            />
          )}
          <Button
            className="mt-5 w-full"
            disabled={
              !currentDraft?.backup || (!keySaved && !confirmValue.trim())
            }
            onClick={() => {
              if (keySaved) {
                go("kit-done")
                return
              }
              if (!keyMatches(confirmValue, words)) {
                setKeyError(
                  "The complete key does not match. Check all 12 words and their order.",
                )
                return
              }
              const backup = currentDraft?.backup
              if (!backup) return
              const confirmed = { ...backup, confirmed: true }
              setSavedBackups((current) =>
                current.map((item) =>
                  item.id === confirmed.id ? confirmed : item,
                ),
              )
              setDraft((current) =>
                current ? { ...current, backup: confirmed } : current,
              )
              setConfirmValue("")
              go("kit-done")
            }}
          >
            {keySaved ? "View kit summary" : "Confirm complete key"}
            <Check size={17} />
          </Button>
          {!keySaved && (
            <Button
              kind="outline"
              className="mt-3 w-full"
              onClick={() => go("key")}
            >
              Review key before confirming
            </Button>
          )}
        </>
      )
      break
    case "kit-done":
      body = (
        <>
          <Tile icon={CheckCheck} large />
          <Heading title="Recovery kit ready">
            {currentDraft?.backup?.accounts.length ?? 0} accounts backed up to{" "}
            {currentDraft?.backup?.location}.
          </Heading>
          <Note icon={FileKey2}>
            Keep the file and key separately. You’ll need both to recover your
            accounts.
          </Note>
          <p className="my-5 text-[14px] leading-6 text-muted-foreground">
            Backups don’t update automatically. Make a new kit after changing
            your vault.
          </p>
          {readiness === 1 && (
            <Note warning title="This snapshot is now older">
              Your vault changed after this file was saved. Create an updated
              kit.
            </Note>
          )}
          <Button className="mt-5 w-full" onClick={() => go("recovery")}>
            Back to recovery plan
            <ArrowRight size={17} />
          </Button>
          <Button kind="ghost" className="mt-3 w-full" onClick={beginPractice}>
            Optional: try sample walkthrough
          </Button>
        </>
      )
      break
    case "practice":
      body = (
        <>
          <Badge>
            <BookOpen size={14} /> Optional tutorial · sample data
          </Badge>
          <div className="mt-4">
            <Progress
              labels={["Choose file", "Enter key", "Check accounts"]}
              step={practiceStep}
            />
          </div>
          <Heading
            title={
              [
                "Try restoring a sample",
                "Enter the sample key",
                "Check the sample accounts",
              ][practiceStep]
            }
          >
            {
              [
                "A supplied file and key—not your backup. Your vault stays unchanged.",
                "Use the 12 words supplied with the sample backup.",
                "Both sample accounts and passwords should be here.",
              ][practiceStep]
            }
          </Heading>
          {practiceStep === 0 && (
            <>
              <div className="mb-4 flex items-center gap-3 rounded-xl border border-border bg-white p-3">
                <FileKey2 size={24} className="shrink-0 text-primary" />
                <div>
                  <p className="text-[14px] font-semibold">
                    Practice-backup.pcbak
                  </p>
                  <p className="mt-1 text-[13px] text-muted-foreground">
                    2 sample accounts · Computer
                  </p>
                </div>
              </div>
              <RecoveryKeyWords
                words={practiceKey}
                label="12-word sample key"
                sample
              />
              <Button
                className="w-full"
                onClick={() => {
                  setSavePurpose("practice")
                  setOpenLocation(practiceFileLocation)
                  setOverlay("open")
                }}
              >
                Choose sample backup <Folder size={17} />
              </Button>
            </>
          )}
          {practiceStep === 1 && (
            <>
              <p className="mb-4 flex items-center gap-2 text-[14px] text-primary">
                <FileCheck2 size={18} /> Practice-backup.pcbak selected
              </p>
              <KeyEntry
                label="12-word sample key"
                value={practiceKeyValue}
                onChange={(value) => {
                  setPracticeKeyValue(value)
                  setPracticeKeyError("")
                }}
                error={practiceKeyError}
              />
              <details className="mb-4 rounded-xl border border-border bg-white p-3">
                <summary className="flex min-h-12 cursor-pointer items-center gap-2 text-[14px] font-medium text-primary">
                  <KeyRound size={17} /> View sample key
                </summary>
                <RecoveryKeyWords
                  words={practiceKey}
                  label="Sample key reference"
                  sample
                />
              </details>
              <Button
                className="w-full"
                disabled={!practiceKeyValue.trim()}
                onClick={() => {
                  if (!keyMatches(practiceKeyValue, practiceKey)) {
                    setPracticeKeyError(
                      "Key doesn’t match. Check all 12 words and their order.",
                    )
                    return
                  }
                  setPracticeRestored(true)
                  setPracticeKeyValue("")
                  setPracticeStep(2)
                }}
              >
                Restore sample accounts <ArrowRight size={17} />
              </Button>
            </>
          )}
          {practiceStep === 2 && (
            <>
              {sampleRows}
              <Note icon={ShieldCheck}>
                Sample accounts only. Your own vault and backup haven’t changed.
              </Note>
              <Button
                className="mt-5 w-full"
                disabled={!practiceRestored}
                onClick={() => {
                  setPracticeCompleted(true)
                  go("practice-done")
                }}
              >
                Finish walkthrough <Check size={17} />
              </Button>
            </>
          )}
        </>
      )
      break

    case "practice-done":
      body = (
        <>
          <div className="mb-5">
            <Tile icon={ShieldCheck} large />
          </div>
          <Heading title="Walkthrough complete">
            Two sample accounts restored. Your vault is unchanged.
          </Heading>
          <p className="my-5 text-[14px] leading-5 text-muted-foreground">
            Practice doesn’t create or test your own backup. Make a recovery kit
            to protect your accounts.
          </p>
          <Button className="w-full" onClick={() => go("recovery")}>
            Back to your recovery plan <ArrowRight size={17} />
          </Button>
        </>
      )
      break
    case "restore":
      body = (
        <>
          <Progress labels={["Choose file", "Enter key", "Review"]} step={0} />
          <Heading title="Restore on this new phone">
            Bring your backup file and its matching key.
          </Heading>
          <div className="mb-5 rounded-xl bg-secondary p-4">
            <p className="flex items-center gap-2 font-semibold">
              <Smartphone size={20} />
              New phone · {newPhoneAccounts.length} accounts
            </p>
            <p className="mt-2 text-[14px] leading-5 text-muted-foreground">
              Fingerprint unlock cannot restore a backup.
            </p>
          </div>
          {!savedBackups.length && (
            <p className="my-5 text-[14px] leading-6 text-muted-foreground">
              No backup available. Make a recovery kit on your original phone
              first.
            </p>
          )}
          <Button
            className="mt-5 w-full"
            disabled={!savedBackups.length}
            onClick={() => {
              setSavePurpose("restore")
              const newest = savedBackups[savedBackups.length - 1]
              setOpenLocation(newest?.location ?? "USB drive")
              setPickerBackupId(null)
              setOverlay("open")
            }}
          >
            Choose your saved backup file
            <Folder size={18} />
          </Button>
          <Button
            kind="ghost"
            className="mt-2 w-full"
            onClick={() => triggerError("missing-file")}
          >
            I can’t find my backup file
          </Button>
        </>
      )
      break
    case "restore-key":
      body = (
        <>
          <Progress labels={["Choose file", "Enter key", "Review"]} step={1} />
          <Heading title="Enter your saved recovery key">
            Enter the 12 words saved with this backup.
          </Heading>
          {selectedBackup ? (
            <>
              <div className="mb-5 rounded-xl border border-border bg-white p-4">
                <p className="break-all text-[14px] font-semibold">
                  {selectedBackup.name}
                </p>
                <p className="mt-2 text-[13px] leading-5 text-muted-foreground">
                  {selectedBackup.accounts.length} accounts ·{" "}
                  {selectedBackup.location}
                  <br />
                  Saved {selectedBackup.createdAt}
                </p>
              </div>
              <KeyEntry
                label="Enter your 12-word recovery key"
                value={restoreValue}
                onChange={(value) => {
                  setRestoreValue(value)
                  setVerifiedBackupId(null)
                }}
              />
            </>
          ) : (
            <Note warning>
              No file is selected. Go back and choose a saved backup.
            </Note>
          )}
          <Note icon={KeyRound}>
            No reset email or support recovery. A lost key cannot be replaced.
          </Note>
          <Button
            className="mt-5 w-full"
            disabled={!selectedBackup || !restoreValue.trim()}
            onClick={() => {
              if (!selectedBackup) return
              if (!keyMatches(restoreValue, selectedBackup.key)) {
                setVerifiedBackupId(null)
                triggerError("wrong")
                return
              }
              setVerifiedBackupId(selectedBackup.id)
              go("checking")
            }}
          >
            Check backup and key
            <ShieldCheck size={17} />
          </Button>
          <Button
            kind="ghost"
            className="mt-3 w-full"
            onClick={() => go("restore")}
          >
            Choose a different file
          </Button>
          <Button
            kind="ghost"
            className="mt-2 w-full"
            onClick={() => triggerError("missing-key")}
          >
            I can’t find my recovery key
          </Button>
        </>
      )
      break
    case "checking":
      body = (
        <div className="flex min-h-[350px] flex-col items-center justify-center text-center">
          <div className="mb-5 size-12 animate-spin rounded-full border-[3px] border-border border-t-primary motion-reduce:animate-none" />
          <h1 className="text-[26px] font-semibold">Checking file + key</h1>
          <p className="mt-4 text-[15px] leading-6 text-muted-foreground">
            Simulated verification. Neither phone’s accounts have changed.
          </p>
        </div>
      )
      break
    case "verified":
      body = (
        <>
          <Progress labels={["Choose file", "Enter key", "Review"]} step={2} />
          <Tile icon={ShieldCheck} large />
          <Heading title="Ready to restore">
            {selectedBackup?.accounts.length ?? 0} accounts in this backup.
          </Heading>
          {selectedBackup && (
            <div className="mb-5 divide-y divide-border rounded-xl border border-border bg-white px-4">
              {selectedBackup.accounts.map((account) => (
                <div key={account.id} className="py-3">
                  <p className="text-[15px] font-medium">{account.site}</p>
                  <p className="mt-1 break-all text-[13px] text-muted-foreground">
                    {account.username}
                  </p>
                </div>
              ))}
            </div>
          )}
          <Note
            warning={newPhoneAccounts.length > 0}
            title={
              newPhoneAccounts.length
                ? "Replaces this phone’s vault"
                : "Your original phone stays unchanged"
            }
          >
            {newPhoneAccounts.length
              ? "The " +
                newPhoneAccounts.length +
                " accounts on this phone will be replaced, not merged."
              : "Only this new phone receives the restored accounts."}
          </Note>
          <Button
            className="mt-5 w-full"
            disabled={!selectedBackup || verifiedBackupId !== selectedBackup.id}
            onClick={() => setOverlay("replace")}
          >
            Restore {selectedBackup?.accounts.length ?? 0} accounts
          </Button>
          <Button kind="ghost" className="mt-3 w-full" onClick={startRestore}>
            Cancel restore
          </Button>
        </>
      )
      break
    case "restore-done":
      body = (
        <>
          <Tile icon={CheckCheck} large />
          <Heading title="New phone restored">
            {newPhoneAccounts.length} accounts restored from your backup.
          </Heading>
          <Note icon={Smartphone} title="Your original phone is unchanged">
            Passwords and notes restored. Passkeys and biometrics aren’t
            transferred.
          </Note>
          <Button
            className="w-full"
            onClick={() => {
              if (deviceSettings.new.configured) go("vault", { phone: "new" })
              else {
                setSetupReturnScreen("restore-done")
                setPendingUnlockMethod("fingerprint")
                go("setup", { phone: "new" })
              }
            }}
          >
            {deviceSettings.new.configured
              ? "Open restored vault"
              : "Set up unlock"}
            <ArrowRight size={17} />
          </Button>
        </>
      )
      break
    case "error":
      body = (
        <>
          <div className="mb-5">
            <span className="flex size-16 items-center justify-center rounded-xl bg-[#fbf0ee] text-[#953f35]">
              <CircleAlert size={32} strokeWidth={1.6} />
            </span>
          </div>
          <Heading title={errorInfo[errorType][0]} />
          <Note error icon={CircleAlert}>
            {errorInfo[errorType][1]}
          </Note>
          {errorType.startsWith("missing-") && (
            <div className="mt-4">
              <h2 className="text-[14px] font-semibold">
                Recovery blocked without both items
              </h2>
              <p className="mt-1 text-[14px] leading-5 text-muted-foreground">
                No reset email or support recovery.
              </p>
              <p className="mt-3 mb-4 text-[14px] leading-5 text-muted-foreground">
                If you can still unlock the original phone, make a new recovery
                kit there.
              </p>
            </div>
          )}
          <p className="mb-5 text-[16px] leading-6 text-muted-foreground">
            No accounts have changed.
          </p>
          <Button
            className="mt-6 w-full"
            onClick={() => {
              if (errorType === "wrong") {
                setRestoreValue("")
                go("restore-key")
              } else startRestore()
            }}
          >
            {errorType === "wrong" ? "Try again" : "Choose another file"}{" "}
            <ArrowRight size={17} />
          </Button>
          <Button
            kind="ghost"
            className="mt-2 w-full"
            onClick={() => {
              if (errorType.startsWith("missing-"))
                go("recovery", { phone: "original", replace: true })
              else
                go(restoreOrigin.current.screen, {
                  phone: restoreOrigin.current.phone,
                  replace: true,
                })
            }}
          >
            {errorType.startsWith("missing-")
              ? "Use original phone"
              : "Cancel restore"}
          </Button>
        </>
      )
      break
    case "passkeys":
      body = (
        <>
          <p className="mb-4 text-[16px] leading-6 text-muted-foreground">
            Set up passkeys with your account provider, not Compass.
          </p>
          <Note icon={Info}>
            A passkey signs you into an account. A fingerprint unlocks this
            vault on this phone only.
          </Note>
          <div className="mt-5 space-y-3">
            {["Google account", "GitHub"].map((name) => (
              <button
                key={name}
                onClick={() => {
                  setService(name)
                  go("service")
                }}
                className="flex w-full items-center gap-3 rounded-xl border border-border bg-white p-4 text-left"
              >
                <span className="flex size-11 items-center justify-center rounded-xl border border-border text-xl font-medium">
                  {name === "GitHub" ? <CodeXml size={22} /> : "G"}
                </span>
                <div className="flex-1">
                  <h2 className="text-[17px] font-semibold">{name}</h2>
                  <p className="mt-1 text-[16px] text-muted-foreground">
                    {serviceChecks[name].every(Boolean)
                      ? "Done (user-reported)"
                      : "See passkey guidance"}
                  </p>
                </div>
                <ChevronRight size={18} className="text-muted-foreground" />
              </button>
            ))}
          </div>
          <div className="mt-5 rounded-2xl bg-secondary p-4">
            <p className="text-[16px] font-semibold">
              No need to delete your password.
            </p>
            <p className="mt-2 text-[16px] leading-6 text-muted-foreground">
              Keep it until you have tested passkey sign-in and checked account
              recovery.
            </p>
          </div>
        </>
      )
      break
    case "service":
      body = (
        <>
          <Heading title={service}>
            {service === "Google account"
              ? "Set up a passkey with Google"
              : "Set up a passkey with GitHub"}
          </Heading>
          <Badge>
            <KeyRound size={13} /> Passkey supported
          </Badge>
          <Button
            className="mt-4 mb-5 w-full"
            onClick={() => setOverlay("external")}
          >
            Open security settings <ArrowUpRight size={18} />
          </Button>
          <Note icon={KeyRound} title="Who stores your passkey">
            Your device's passkey manager, not Compass. Compass does not create,
            store or manage passkeys.
          </Note>
          <p className="my-4 text-[14px] leading-5 text-muted-foreground">
            Test sign-in before removing your password. A new phone may need
            approval from your old phone or another sign-in method.
          </p>
          <div className="rounded-xl border border-border bg-white p-4">
            <div className="mb-2 flex items-center justify-between">
              <h2 className="font-semibold">Your checklist</h2>
              <Badge>User-reported</Badge>
            </div>
            {[
              "Passkey created",
              "Recovery options checked",
              "Saved password kept",
            ].map((label, index) => (
              <label
                key={label}
                className="flex min-h-12 items-center gap-3 py-2 text-[15px] leading-5"
              >
                <input
                  type="checkbox"
                  checked={serviceChecks[service][index]}
                  onChange={(event) => {
                    const value = event.target.checked
                    const linkedAccount = accounts.find(
                      (account) => account.site === service,
                    )
                    if (index < 2 && linkedAccount)
                      updateAccountStatus(
                        linkedAccount,
                        index === 0 ? "passkey" : "checked",
                        value,
                      )
                    else
                      setServiceChecks((current) => {
                        const next = [...current[service]]
                        next[index] = value
                        return { ...current, [service]: next }
                      })
                  }}
                  className="mt-1 size-5 shrink-0 accent-primary"
                />
                {label}
              </label>
            ))}
            {serviceChecks[service].every(Boolean) && (
              <Badge>
                <Check size={13} /> Done (user-reported)
              </Badge>
            )}
          </div>
        </>
      )
      break
    case "settings":
      body = (
        <>
          <p className="mb-4 text-[16px] leading-6 text-muted-foreground">
            Manage unlocking on this phone.
          </p>
          <div className="mb-5 rounded-xl border border-border bg-white p-4">
            <div className="mb-3 flex items-center gap-3">
              <Tile icon={unlockMethod === "pin" ? Smartphone : Fingerprint} />
              <div>
                <p className="font-semibold">Vault unlocking</p>
                <p className="text-[16px] text-muted-foreground">
                  {unlockMethod === "pin"
                    ? "Phone screen lock"
                    : "Fingerprint or face"}
                </p>
              </div>
            </div>
            <p className="text-[14px] leading-5 text-muted-foreground">
              Unlocks this phone, not your backup.
            </p>
            <Button
              kind="ghost"
              className="mt-2 px-0"
              onClick={() => {
                setPendingUnlockMethod(unlockMethod)
                setSetupReturnScreen("settings")
                go("setup")
              }}
            >
              Change unlock method <ChevronRight size={16} />
            </Button>
          </div>
          <button
            aria-label="Lock vault"
            className="mb-5 flex min-h-[72px] w-full items-center gap-3 rounded-xl border border-border bg-white p-4 text-left"
            onClick={() => {
              setLocked(true)
              setReturnScreen("settings")
              go("locked")
            }}
          >
            <Tile icon={LockKeyhole} />
            <div className="flex-1">
              <p className="font-semibold">Lock vault</p>
              <p className="mt-1 text-[14px] text-muted-foreground">
                Unlock again to view accounts
              </p>
            </div>
            <ChevronRight size={18} className="text-muted-foreground" />
          </button>
          <div className="mt-5 flex gap-3 px-1">
            <Info size={18} className="mt-0.5 shrink-0 text-muted-foreground" />
            <div>
              <h2 className="text-[14px] font-medium">About this demo</h2>
              <p className="mt-1 text-[13px] leading-5 text-muted-foreground">
                Fake data and simulated prompts. Resets on reload.
              </p>
            </div>
          </div>
        </>
      )
      break
    default:
      body = null
  }

  const systemDialog =
    overlay === "biometric" || overlay === "save" || overlay === "open"
  const picker = overlay === "save" || overlay === "open"
  const page = separatePrimaryAction(body)
  return (
    <div className="flex h-dvh min-h-[320px] flex-col overflow-hidden bg-[#eef2ee] px-2 font-sans text-foreground min-[860px]:px-7">
      <p className="sr-only" role="status" aria-live="polite">
        {device === "new" ? "Simulated new phone" : "Original phone"}:{" "}
        {screenInfo[screen][0]}
        {screen === "practice" ? ", step " + (practiceStep + 1) + " of 3" : ""}
      </p>
      <header className="mx-auto flex h-16 w-full max-w-[1120px] shrink-0 items-center justify-between gap-2 border-b border-[#d8e0da]">
        <div className="flex min-w-0 items-center gap-2 min-[480px]:gap-3">
          <AppLogo className="size-9 rounded-xl min-[480px]:size-10" />
          <div>
            <p className="text-[17px] font-semibold">Passkey Compass</p>
            <p className="text-[12px] text-muted-foreground">
              Demo · {device === "new" ? "New phone" : "Original phone"}
            </p>
          </div>
        </div>
        <div className="hidden min-[860px]:block">
          <PhoneSwitcher
            device={device}
            disabled={!deviceSettings.original.configured}
            onChange={switchPhone}
          />
        </div>
        <button
          aria-pressed={guideOpen}
          onClick={() => setGuideOpen((current) => !current)}
          className="flex min-h-12 items-center gap-2 rounded-lg border border-input bg-white px-3 text-[12px] font-medium text-primary min-[860px]:hidden"
        >
          <Info size={15} />
          {guideOpen ? "View phone" : "Phone & guide"}
        </button>
      </header>
      <main className="mx-auto flex min-h-0 w-full max-w-[980px] flex-1 gap-5 py-3 min-[860px]:gap-10">
        <section
          ref={stageRef}
          aria-label="Android app prototype"
          className={`relative min-h-0 min-w-0 flex-1 ${
            guideOpen ? "hidden min-[860px]:block" : "block"
          }`}
        >
          <div
            className="absolute top-1/2 left-1/2 h-[824px] w-[384px] rounded-[46px] border border-[#8e9991] bg-[#29312d] p-[11px] shadow-[0_16px_40px_-12px_rgba(27,45,34,0.3),inset_0_0_0_3px_#c0c7c2,inset_0_0_0_5px_#48524b]"
            style={{ transform: `translate(-50%, -50%) scale(${phoneScale})` }}
          >
            <span
              aria-hidden="true"
              className="absolute top-[160px] -left-[3px] h-16 w-[3px] rounded-l bg-[#77837b]"
            />
            <span
              aria-hidden="true"
              className="absolute top-[245px] -right-[3px] h-12 w-[3px] rounded-r bg-[#77837b]"
            />
            <div
              data-testid="participant-phone"
              className="relative flex h-[800px] w-[360px] flex-col overflow-hidden rounded-[35px] bg-background ring-2 ring-black"
            >
              <div
                aria-hidden="true"
                className="relative flex h-9 shrink-0 items-center justify-between bg-white px-6 text-[12px] font-medium"
              >
                <span className="absolute top-2 left-1/2 size-3 -translate-x-1/2 rounded-full bg-[#19201b] ring-2 ring-[#d9dfdb]" />
                <span>9:41</span>
                <span className="flex items-center gap-1.5">
                  <span className="flex items-end gap-[2px]">
                    {[4, 6, 8, 10].map((h) => (
                      <span
                        key={h}
                        style={{ height: h }}
                        className="w-[3px] rounded-sm bg-foreground"
                      />
                    ))}
                  </span>
                  <span className="h-[10px] w-5 rounded-[3px] border border-foreground p-[1px]">
                    <span className="block h-full w-3/4 rounded-[1px] bg-foreground" />
                  </span>
                </span>
              </div>
              <div className="flex h-14 min-h-14 shrink-0 items-center justify-between border-b border-border bg-white pr-2 pl-4">
                <div className="flex min-w-0 items-center gap-1">
                  {hasBack && (
                    <IconButton
                      icon={ArrowLeft}
                      label="Go back"
                      onClick={back}
                    />
                  )}
                  {sectionHeadingInHeader ? (
                    <h1
                      data-section-heading
                      tabIndex={-1}
                      className="truncate text-[20px] font-semibold focus:outline-none"
                    >
                      {titles[screen]}
                    </h1>
                  ) : (
                    <span
                      className={`${
                        screen === "restore" || screen === "restore-key"
                          ? "text-[15px]"
                          : "text-[17px]"
                      } truncate font-semibold`}
                    >
                      {titles[screen]}
                    </span>
                  )}
                </div>
                {screen === "vault" ? (
                  <IconButton
                    icon={LockKeyhole}
                    label="Lock vault"
                    onClick={() => {
                      setLocked(true)
                      setReturnScreen("vault")
                      go("locked")
                    }}
                  />
                ) : null}
              </div>
              <div
                ref={contentRef}
                className="min-h-0 flex-1 overflow-y-auto overscroll-contain [scrollbar-width:thin] [&_[tabindex='-1']]:outline-none"
              >
                <div
                  key={screen}
                  className="px-5 py-4 motion-safe:animate-screen"
                >
                  {page.content}
                </div>
              </div>
              {page.action && (
                <div className="shrink-0 border-t border-border bg-white px-5 py-3">
                  {page.action}
                </div>
              )}
              {screen === "vault" && (
                <div className="shrink-0 border-t border-border bg-white px-5 py-3">
                  <Button
                    className="w-full"
                    onClick={() => {
                      setIsNew(true)
                      setForm({
                        id: Date.now(),
                        site: "",
                        username: "",
                        password: "",
                        notes: "",
                        passkey: false,
                        checked: false,
                      })
                      setFormError("")
                      go("edit")
                    }}
                  >
                    <Plus size={19} /> Add account
                  </Button>
                </div>
              )}
              {toast && (
                <div
                  role="status"
                  className="shrink-0 border-t border-border bg-background px-4 py-3"
                >
                  <div className="flex items-start gap-2 rounded-xl border border-border bg-white p-3 text-[16px] leading-5">
                    <Check size={18} className="shrink-0 text-primary" />
                    {toast}
                  </div>
                </div>
              )}
              {screen === "welcome" && (
                <div className="shrink-0 border-t border-border bg-white px-5 py-3">
                  <Button className="w-full" onClick={() => go("setup")}>
                    Continue <ArrowRight size={18} />
                  </Button>
                </div>
              )}
              {["vault", "recovery", "passkeys", "settings"].includes(
                screen,
              ) && (
                <nav
                  aria-label="Main navigation"
                  className="flex min-h-[76px] shrink-0 items-center justify-around gap-1 border-t border-border bg-white px-2 py-2"
                >
                  {[
                    { id: "vault", label: "Vault", icon: Vault },
                    { id: "recovery", label: "Recovery", icon: FileKey2 },
                    { id: "passkeys", label: "Passkeys", icon: KeyRound },
                    { id: "settings", label: "Settings", icon: Settings2 },
                  ].map((item) => (
                    <button
                      key={item.id}
                      aria-current={currentTab === item.id ? "page" : undefined}
                      onClick={() => chooseNav(item.id as Screen)}
                      className={`flex min-h-12 min-w-0 flex-1 flex-col items-center gap-1 rounded-2xl px-2 py-2 text-[11px] font-medium ${
                        currentTab === item.id
                          ? "bg-secondary text-primary"
                          : "text-muted-foreground"
                      }`}
                    >
                      <item.icon size={21} strokeWidth={1.7} />
                      {item.label}
                    </button>
                  ))}
                </nav>
              )}
              <div
                aria-hidden="true"
                className="flex h-5 shrink-0 items-center justify-center bg-white"
              >
                <span className="h-1 w-24 rounded-full bg-[#34443a]" />
              </div>
              {overlay && (
                <div
                  className="absolute inset-0 z-40 flex items-end justify-center bg-[#14271e]/35 p-4 pt-[max(64px,env(safe-area-inset-top))] pb-[max(24px,env(safe-area-inset-bottom))]"
                  onClick={(event) => {
                    if (event.target === event.currentTarget && !systemDialog)
                      setOverlay(null)
                  }}
                >
                  <section
                    ref={dialogRef}
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="dialog-title"
                    className={`max-h-full min-h-0 w-full overflow-y-auto rounded-[24px] bg-white p-5 shadow-xl ${
                      systemDialog ? "font-sans" : "border border-border"
                    }`}
                  >
                    {systemDialog && (
                      <p className="mb-4 flex items-center gap-1.5 text-[11px] font-medium tracking-[0.08em] text-[#697078] uppercase">
                        <Smartphone size={14} /> Android system · simulated
                      </p>
                    )}
                    {overlay === "biometric" && (
                      <>
                        <h2
                          id="dialog-title"
                          className="mb-2 text-[22px] font-semibold text-[#24282e]"
                        >
                          {promptMethod === "pin"
                            ? "Confirm screen lock"
                            : "Confirm your identity"}
                        </h2>
                        <p className="text-[16px] text-[#60666d]">
                          Passkey Compass
                        </p>
                        <div className="my-7 flex justify-center">
                          <PromptIcon
                            size={54}
                            strokeWidth={1.5}
                            className="text-[#555f6a]"
                          />
                        </div>
                        <p className="mb-5 text-center text-[16px] text-[#60666d]">
                          {promptMethod === "pin"
                            ? "Use your phone screen lock"
                            : "Touch the fingerprint sensor"}
                          <br />
                        </p>
                        {authenticationFailed && (
                          <p
                            role="alert"
                            className="mb-3 rounded-lg bg-[#fbf0ee] p-3 text-[14px] leading-5 text-[#953f35]"
                          >
                            Identity not confirmed. Try again or cancel. Nothing
                            has changed.
                          </p>
                        )}
                        <div className="grid grid-cols-2 gap-2 border-t border-[#e2e4e3] pt-4">
                          <Button
                            kind="outline"
                            className="col-span-2 w-full border-[#9aa7b4] text-[#355c82]"
                            onClick={() => {
                              if (authenticationWillFail) {
                                authenticationFailures.current.add(
                                  authenticationAttempt,
                                )
                                setAuthenticationFailed(true)
                                return
                              }
                              setAuthenticationFailed(false)
                              if (bioPurpose === "reveal") {
                                setOverlay(null)
                                setRevealed(true)
                              } else if (bioPurpose === "copy") {
                                setOverlay(null)
                                void copySamplePassword()
                              } else if (bioPurpose === "setup") {
                                setUnlockMethod(pendingUnlockMethod)
                                setLocked(false)
                                go(
                                  setupReturnScreen === "settings"
                                    ? "settings"
                                    : "vault",
                                )
                              } else {
                                setLocked(false)
                                go(returnScreen)
                                notify("Vault unlocked.")
                              }
                            }}
                          >
                            {authenticationFailed ? "Try again" : "Confirm"}
                          </Button>
                          <button
                            type="button"
                            onClick={() => setOverlay(null)}
                            className="col-span-2 flex min-h-12 w-full items-center justify-center rounded-lg px-2 text-[14px] font-medium text-[#355c82] transition-colors hover:bg-[#eef3f7]"
                          >
                            Cancel
                          </button>
                        </div>
                      </>
                    )}
                    {picker && (
                      <>
                        <h2
                          id="dialog-title"
                          className="mb-5 text-[23px] font-semibold"
                        >
                          {overlay === "save" ? "Save to" : "Open from"}
                        </h2>
                        {(overlay === "save" || savePurpose === "practice") && (
                          <div className="mb-4 flex items-start gap-3 rounded-lg border border-border p-3">
                            <FileKey2
                              size={24}
                              className="shrink-0 text-primary"
                            />
                            <div className="min-w-0">
                              <p className="break-all text-[14px] font-medium">
                                {savePurpose === "practice"
                                  ? "Practice-backup.pcbak"
                                  : "PasskeyCompass-kit-" +
                                    currentDraft?.id +
                                    ".pcbak"}
                              </p>
                              <p className="mt-1 text-[13px] leading-5 text-muted-foreground">
                                {savePurpose === "practice"
                                  ? "2 sample accounts · practice only"
                                  : accounts.length +
                                    " accounts · current vault snapshot"}
                              </p>
                            </div>
                          </div>
                        )}
                        <fieldset className="mb-4">
                          <legend className="mb-2 text-[14px] font-medium">
                            {overlay === "save"
                              ? "Save outside this phone"
                              : "Choose a location"}
                          </legend>
                          <div className="space-y-2">
                            {backupLocations.map(
                              ({ name, icon: LocationIcon }) => (
                                <label
                                  key={name}
                                  className={
                                    "flex min-h-14 cursor-pointer items-center gap-2 rounded-lg border px-3 py-2 text-[14px] " +
                                    (pickerLocation === name
                                      ? "border-primary bg-secondary"
                                      : "border-border bg-white hover:bg-background")
                                  }
                                >
                                  <LocationIcon
                                    size={18}
                                    className="shrink-0 text-primary"
                                    aria-hidden="true"
                                  />
                                  <span className="flex-1">{name}</span>
                                  <input
                                    type="radio"
                                    name="backup-location"
                                    value={name}
                                    checked={pickerLocation === name}
                                    onChange={() => {
                                      setPickerLocation(name)
                                      setPickerBackupId(null)
                                      setSaveError("")
                                    }}
                                    className="size-4 shrink-0 accent-primary"
                                  />
                                </label>
                              ),
                            )}
                          </div>
                        </fieldset>
                        {overlay === "open" && savePurpose === "restore" && (
                          <fieldset className="mb-4">
                            <legend className="mb-2 text-[14px] font-medium">
                              Saved backups
                            </legend>
                            <div className="space-y-2">
                              {availableBackups.map((backup) => (
                                <label
                                  key={backup.id}
                                  className={
                                    "flex min-h-16 cursor-pointer items-start gap-3 rounded-lg border p-3 " +
                                    (pickerBackupId === backup.id
                                      ? "border-primary bg-secondary"
                                      : "border-border")
                                  }
                                >
                                  <input
                                    type="radio"
                                    name="saved-backup"
                                    value={backup.id}
                                    checked={pickerBackupId === backup.id}
                                    onChange={() =>
                                      setPickerBackupId(backup.id)
                                    }
                                    className="mt-1 size-4 shrink-0 accent-primary"
                                  />
                                  <span className="min-w-0">
                                    <span className="block break-all text-[14px] font-medium">
                                      {backup.name}
                                    </span>
                                    <span className="mt-1 block text-[12px] leading-5 text-muted-foreground">
                                      {backup.accounts.length} accounts ·{" "}
                                      {backup.createdAt}
                                      <br />
                                      {backup.confirmed
                                        ? "Key confirmed when kit was made"
                                        : "Key not yet confirmed—use its matching saved copy"}
                                    </span>
                                  </span>
                                </label>
                              ))}
                            </div>
                            {!availableBackups.length && (
                              <p className="rounded-lg bg-background p-3 text-[14px] leading-5 text-muted-foreground">
                                No backups here. Try the location where you
                                saved your file.
                              </p>
                            )}
                          </fieldset>
                        )}
                        {overlay === "open" && savePurpose === "practice" && (
                          <p className="mb-4 text-[14px] leading-5 text-muted-foreground">
                            {openLocation === practiceFileLocation
                              ? "Practice file found. Enter its key on the next screen."
                              : "No practice file at this location. Choose " +
                                practiceFileLocation +
                                "."}
                          </p>
                        )}
                        {overlay === "open" && savePurpose === "restore" && (
                          <details className="mb-4 rounded-lg border border-border p-3">
                            <summary className="flex min-h-12 cursor-pointer items-center gap-2 text-[13px] font-medium">
                              <FlaskConical size={16} aria-hidden="true" />{" "}
                              Unusable demo files
                            </summary>
                            <p className="mb-2 text-[12px] leading-5 text-muted-foreground">
                              Error examples only—not your saved accounts.
                            </p>
                            <div className="space-y-2">
                              {unusableDemoFiles.map((file) => (
                                <label
                                  key={file.id}
                                  className="flex min-h-12 cursor-pointer items-center gap-2 rounded-lg border border-border p-2 text-[13px]"
                                >
                                  <input
                                    type="radio"
                                    name="saved-backup"
                                    value={file.id}
                                    checked={pickerBackupId === file.id}
                                    onChange={() => setPickerBackupId(file.id)}
                                    className="size-4 shrink-0 accent-primary"
                                  />
                                  <span className="break-all">{file.name}</span>
                                </label>
                              ))}
                            </div>
                          </details>
                        )}
                        <p className="mb-4 text-[13px] leading-5 text-muted-foreground">
                          Demo picker—no file is written or uploaded. These are
                          external locations, not Compass storage or sync.
                        </p>
                        {overlay === "save" && (
                          <>
                            {saveError && (
                              <p
                                role="alert"
                                className="mb-3 rounded-lg bg-[#fbf0ee] p-3 text-[14px] leading-5 text-[#953f35]"
                              >
                                {saveError}
                              </p>
                            )}
                          </>
                        )}
                        <div className="sticky bottom-0 flex justify-end gap-2 bg-white pt-3">
                          <Button kind="ghost" onClick={() => setOverlay(null)}>
                            Cancel
                          </Button>
                          <Button
                            kind="outline"
                            disabled={
                              !pickerLocation ||
                              (overlay === "open" &&
                                (savePurpose === "practice"
                                  ? openLocation !== practiceFileLocation
                                  : !availableBackups.some(
                                      (backup) => backup.id === pickerBackupId,
                                    ) &&
                                    !unusableDemoFiles.some(
                                      (file) => file.id === pickerBackupId,
                                    )))
                            }
                            onClick={() => {
                              const unusableFile = unusableDemoFiles.find(
                                (file) => file.id === pickerBackupId,
                              )
                              if (
                                overlay === "open" &&
                                savePurpose === "restore" &&
                                unusableFile
                              ) {
                                setSelectedBackupId(null)
                                setRestoreValue("")
                                triggerError(unusableFile.error)
                                return
                              }
                              if (savePurpose === "practice") {
                                setPracticeFileChosen(true)
                                setPracticeKeyError("")
                                go("practice", { step: 1, replace: true })
                              } else if (overlay === "save" && currentDraft) {
                                if (saveWillFail) {
                                  saveFailures.current.add(currentDraft.id)
                                  setSaveError(
                                    "Couldn’t save the file. Try again or choose another location.",
                                  )
                                  return
                                }
                                setSaveError("")
                                const backup: DemoBackup = {
                                  id: currentDraft.id,
                                  name:
                                    "PasskeyCompass-kit-" +
                                    currentDraft.id +
                                    ".pcbak",
                                  accounts: accounts.map((account) => ({
                                    ...account,
                                  })),
                                  key: [...currentDraft.key],
                                  location: backupSaveLocation,
                                  createdAt: new Intl.DateTimeFormat("en-GB", {
                                    dateStyle: "medium",
                                    timeStyle: "short",
                                  }).format(new Date()),
                                  sourceDevice: device,
                                  confirmed: false,
                                }
                                setSavedBackups((current) => [
                                  ...current.filter(
                                    (item) => item.id !== backup.id,
                                  ),
                                  backup,
                                ])
                                setDraft((current) =>
                                  current
                                    ? { ...current, backup, viewed: true }
                                    : current,
                                )
                                go("key")
                              } else {
                                setSelectedBackupId(pickerBackupId)
                                setVerifiedBackupId(null)
                                setRestoreValue("")
                                go("restore-key")
                              }
                            }}
                          >
                            {overlay === "save" ? "Save" : "Open"}
                          </Button>
                        </div>
                      </>
                    )}
                    {overlay === "delete" && (
                      <>
                        <h2
                          id="dialog-title"
                          className="mb-3 text-[22px] font-semibold"
                        >
                          Delete this account?
                        </h2>
                        <p className="mb-5 text-[16px] leading-6 text-muted-foreground">
                          Delete {selected?.site} from this vault? This can’t be
                          undone. Saved backups won’t change.
                        </p>
                        <div className="flex justify-end gap-2">
                          <Button kind="ghost" onClick={() => setOverlay(null)}>
                            Cancel
                          </Button>
                          <Button
                            onClick={() => {
                              setAccounts((current) =>
                                current.filter(
                                  (account) => account.id !== selectedId,
                                ),
                              )
                              go("vault")
                              notify("Demo account deleted.")
                            }}
                          >
                            Delete account
                          </Button>
                        </div>
                      </>
                    )}
                    {overlay === "replace" && (
                      <>
                        <h2
                          id="dialog-title"
                          className="mb-3 text-[22px] font-semibold"
                        >
                          {newPhoneAccounts.length
                            ? "Replace the new phone’s vault?"
                            : "Restore to the new phone?"}
                        </h2>
                        <p className="mb-5 text-[16px] leading-6 text-muted-foreground">
                          Restore {selectedBackup?.accounts.length ?? 0}{" "}
                          accounts to this new phone.
                          {newPhoneAccounts.length > 0 &&
                            " Its current " +
                              newPhoneAccounts.length +
                              " accounts will be replaced, not merged."}{" "}
                          Your original phone stays unchanged.
                        </p>
                        <div className="flex justify-end gap-2">
                          <Button kind="ghost" onClick={() => setOverlay(null)}>
                            Cancel
                          </Button>
                          <Button
                            disabled={
                              !selectedBackup ||
                              verifiedBackupId !== selectedBackup.id
                            }
                            onClick={() => {
                              if (
                                !selectedBackup ||
                                verifiedBackupId !== selectedBackup.id
                              )
                                return
                              setNewPhoneAccounts(
                                selectedBackup.accounts.map((account) => ({
                                  ...account,
                                  passkey: false,
                                  checked: false,
                                })),
                              )
                              setPhoneServiceChecks((current) => ({
                                ...current,
                                new: {
                                  "Google account": [false, false, false],
                                  GitHub: [false, false, false],
                                },
                              }))
                              setDeviceSettings((current) => ({
                                ...current,
                                new: { ...current.new, locked: false },
                              }))
                              go("restore-done", {
                                phone: "new",
                                replace: true,
                              })
                            }}
                          >
                            {newPhoneAccounts.length
                              ? "Replace new phone vault"
                              : "Confirm restore"}
                          </Button>
                        </div>
                      </>
                    )}
                    {overlay === "generator" && (
                      <>
                        <div className="mb-4 flex items-center justify-between">
                          <h2
                            id="dialog-title"
                            className="text-[22px] font-semibold"
                          >
                            Password generator
                          </h2>
                          <IconButton
                            icon={X}
                            label="Close generator"
                            onClick={() => setOverlay(null)}
                          />
                        </div>
                        <p className="mb-4 text-[16px] leading-6 text-muted-foreground">
                          For this demo account only.
                        </p>
                        <p className="mb-4 min-h-20 break-all rounded-xl bg-secondary p-4 font-mono text-[17px] text-primary">
                          {generated || "Choose at least one option below."}
                        </p>
                        <label
                          htmlFor="password-length"
                          className="mb-3 flex justify-between text-[16px]"
                        >
                          Length <strong>{length}</strong>
                        </label>
                        <input
                          id="password-length"
                          type="range"
                          min={8}
                          max={32}
                          value={length}
                          onChange={(event) =>
                            setLength(Number(event.target.value))
                          }
                          className="mb-3 h-8 w-full accent-primary"
                        />
                        <Toggle
                          label="Letters"
                          checked={letters}
                          onChange={() => setLetters(!letters)}
                        />
                        <Toggle
                          label="Numbers"
                          checked={numbers}
                          onChange={() => setNumbers(!numbers)}
                        />
                        <Toggle
                          label="Symbols"
                          checked={symbols}
                          onChange={() => setSymbols(!symbols)}
                        />
                        <Button
                          kind="ghost"
                          className="my-2 w-full"
                          disabled={!charset}
                          onClick={() => setGeneratorSeed(generatorSeed + 1)}
                        >
                          Generate another
                        </Button>
                        <Button
                          className="w-full"
                          disabled={!charset}
                          onClick={() => {
                            setForm({ ...form, password: generated })
                            setOverlay(null)
                          }}
                        >
                          Use this password
                        </Button>
                      </>
                    )}
                    {overlay === "external" && (
                      <>
                        <h2
                          id="dialog-title"
                          className="mb-3 text-[22px] font-semibold"
                        >
                          Open official settings
                        </h2>
                        <p className="mb-3 text-[16px] leading-6 text-muted-foreground">
                          Create your passkey in {service}’s security settings,
                          not in Compass.
                        </p>
                        <p className="mb-4 break-all rounded-lg bg-secondary p-3 font-mono text-[13px]">
                          {service === "GitHub"
                            ? "github.com/settings/security"
                            : "myaccount.google.com/security"}
                        </p>
                        <Note>Demo link—no website opens.</Note>
                        <Button
                          className="mt-4 w-full"
                          onClick={() => {
                            setOverlay(null)
                            notify(
                              "Mock external link opened. No browser was launched.",
                            )
                          }}
                        >
                          Return to guidance <ArrowRight size={16} />
                        </Button>
                      </>
                    )}
                  </section>
                </div>
              )}
            </div>
          </div>
        </section>
        <aside
          ref={moderatorRef}
          aria-label="Screen information"
          className={`min-h-0 max-h-full w-full shrink-0 flex-col min-[860px]:my-auto min-[860px]:flex min-[860px]:w-[360px] ${
            guideOpen ? "flex" : "hidden"
          }`}
        >
          <div className="mb-3 shrink-0 rounded-xl border border-border bg-white p-3 min-[860px]:hidden">
            <p className="mb-2 text-[12px] font-medium text-muted-foreground">
              Phone preview · demo
            </p>
            <PhoneSwitcher
              device={device}
              disabled={!deviceSettings.original.configured}
              onChange={switchPhone}
            />
          </div>
          <GuidePanel
            screen={screen}
            practiceStep={practiceStep}
            overlay={overlay}
            guided={guidedMode}
            onToggle={() => setGuidedMode((current) => !current)}
            state={{
              authenticationFailed,
              authenticationWillFail,
              saveWillFail,
              firstAccount:
                accounts.find((account) =>
                  `${account.site} ${account.username}`
                    .toLowerCase()
                    .includes(query.toLowerCase()),
                )?.site ?? null,
              searchQuery: query,
              fileSaved,
              keyShown,
              keySaved,
              kitStarted: !!currentDraft,
              backupStale: readiness === 1,
              hasSavedKit: !!latestKit,
              selectedFile:
                screen === "practice" ? practiceFileChosen : !!selectedBackup,
              restoreCount: selectedBackup?.accounts.length ?? 0,
              newPhone: device === "new",
              practiceFileChosen,
              practiceKeyEntered: !!practiceKeyValue.trim(),
              backupAccountCount: selectedBackup?.accounts.length ?? 0,
              savedBackupCount: savedBackups.length,
              pickerHasFile:
                savePurpose === "practice"
                  ? openLocation === practiceFileLocation
                  : availableBackups.some(
                      (backup) => backup.id === pickerBackupId,
                    ),
              draftExists: !!currentDraft && !keySaved,
              practiceRestored,
              newUnlockConfigured: deviceSettings.new.configured,
              errorType,
              unlockMethod:
                screen === "setup" ? pendingUnlockMethod : unlockMethod,
              bioPurpose,
              saveLocation: pickerLocation,
            }}
          />
        </aside>
      </main>
    </div>
  )
}

const router = createBrowserRouter([{ path: "*", Component: Prototype }])
const previewRevision = import.meta.hot ? Date.now() : "production"

export default function App() {
  return <RouterProvider key={previewRevision} router={router} />
}
