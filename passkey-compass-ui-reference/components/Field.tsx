// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import type { ReactNode } from 'react';
export default function Field({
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
