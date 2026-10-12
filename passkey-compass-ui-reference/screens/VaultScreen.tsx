// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function VaultScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<>
          <div className="mb-5 flex items-start justify-between">
            <div>
              <h1 className="text-[28px] font-semibold tracking-[-0.6px]">
                Your vault
              </h1>
              <p className="mt-1 text-[16px] text-muted-foreground">
                {accounts.length} saved{" "}
                {accounts.length === 1 ? "account" : "accounts"}
              </p>
            </div>
          </div>
          <div className="relative mb-5">
            <label className="block">
              <span className="sr-only">Search saved accounts</span>
              <Search size={19} className="absolute top-3.5 left-3 text-muted-foreground"/>
              <input value={query} onChange={noop} placeholder="Search accounts" className="h-12 w-full rounded-lg border border-input bg-white pr-12 pl-10 text-[16px]"/>
            </label>
            {query && (<div className="absolute top-0 right-0">
                <IconButton icon={X} label="Clear search" onClick={noop}/>
              </div>)}
          </div>
          <div className="mb-5 overflow-hidden rounded-xl border border-border bg-white">
            {accounts
        .filter((account) => `${account.site} ${account.username}`
        .toLowerCase()
        .includes(query.toLowerCase()))
        .map((account) => {
        const AccountIcon = accountIcons[account.site] ?? Vault;
        return (<button key={account.id} onClick={noop} className="group flex min-h-[76px] w-full items-center gap-3 border-b border-border px-3 py-2.5 text-left last:border-0 hover:bg-background">
                    <span className="flex size-10 shrink-0 items-center justify-center rounded-xl border border-border text-lg font-semibold text-primary">
                      <AccountIcon size={20} strokeWidth={1.7}/>
                    </span>
                    <div className="min-w-0 flex-1">
                      <p className="text-[16px] font-medium">{account.site}</p>
                      <p className="mt-1 truncate text-[14px] text-muted-foreground">
                        {account.username}
                      </p>
                    </div>
                    <ChevronRight size={18} className="shrink-0 text-muted-foreground transition-transform group-active:translate-x-1"/>
                  </button>);
    })}
            {accounts.filter((account) => `${account.site} ${account.username}`
        .toLowerCase()
        .includes(query.toLowerCase())).length === 0 && (<div className="flex flex-col items-center p-6 text-center">
                <Tile icon={query ? Search : Vault}/>
                <h2 className="mt-4 font-semibold">
                  {query ? "No matching accounts" : "Your vault is empty"}
                </h2>
                <p className="mt-2 text-[14px] leading-5 text-muted-foreground">
                  {query
            ? "Try a site name or username."
            : "Add a sample account to get started."}
                </p>
                {query && (<Button kind="ghost" className="mt-2" onClick={noop}>
                    Clear search
                  </Button>)}
              </div>)}
          </div>
        </>);
}
