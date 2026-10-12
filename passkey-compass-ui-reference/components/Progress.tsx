// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import type { ReactNode } from 'react';
type ProgressProps = {
  labels: string[]
  step: number
}
export default function Progress({ labels, step }: ProgressProps) {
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
