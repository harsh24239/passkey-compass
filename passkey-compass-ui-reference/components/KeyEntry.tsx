// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import type { ReactNode } from 'react';
export default function KeyEntry({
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
