// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import type { ReactNode } from 'react';
export default function Note({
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
