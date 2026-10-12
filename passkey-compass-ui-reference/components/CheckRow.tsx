// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import type { ReactNode } from 'react';
import Badge from './Badge';
export default function CheckRow({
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
