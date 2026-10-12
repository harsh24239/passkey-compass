// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import type { ReactNode } from 'react';
export default function RecoveryKeyWords({
  words,
  label = "Fake recovery key",
  fileName,
  sample = false,
  copyState = "idle",
  onCopy = () => {},
}: {
  words: string[]
  label?: string
  fileName?: string
  sample?: boolean
  copyState?: "idle" | "copied" | "failed"
  onCopy?: () => void
}) {
  const keyText = words.join(" ")
  const copyKey = onCopy;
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
