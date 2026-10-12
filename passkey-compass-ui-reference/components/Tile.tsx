// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import type { ReactNode } from 'react';
export default function Tile({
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
