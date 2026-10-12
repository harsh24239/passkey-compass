// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import type { ReactNode } from 'react';
const buttonBase =
  "inline-flex min-h-12 items-center justify-center gap-2 rounded-lg px-4 py-3 text-[16px] font-medium transition-colors disabled:cursor-not-allowed disabled:opacity-45";
export default function Button({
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
