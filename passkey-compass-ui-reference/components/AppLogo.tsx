// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import type { ReactNode } from 'react';
import logoUrl from '../assets/branding/logo.png';
export default function AppLogo({ className = "" }: { className?: string }) {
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
