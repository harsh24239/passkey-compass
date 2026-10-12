// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import Tile from './Tile';
import type { ReferenceState } from '../fixtures/state';
export default function SampleRows({ state }: {state: ReferenceState}) { const {practiceAccounts,practiceStep} = state; return (<div className="mb-4 overflow-hidden rounded-xl border border-border bg-white">
      {practiceAccounts.map((account) => (<div key={account.id} className="flex items-center gap-3 border-b border-border p-3 last:border-0">
          <Tile icon={account.site === "Sample Shop" ? ShoppingBag : BookOpen}/>
          <div className="min-w-0 flex-1">
            <p className="font-medium">{account.site}</p>
            <p className="mt-1 truncate text-[14px] text-muted-foreground">
              {account.username}
            </p>
            {practiceStep === 2 && (<p className="mt-2 font-mono text-[14px]">
                <span className="sr-only">Sample password: </span>
                {account.password}
              </p>)}
          </div>
          {practiceStep === 2 && (<Check size={17} className="shrink-0 text-primary"/>)}
        </div>))}
    </div>); }
