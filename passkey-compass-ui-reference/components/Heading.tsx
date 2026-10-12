// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import type { ReactNode } from 'react';
export default function Heading({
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
