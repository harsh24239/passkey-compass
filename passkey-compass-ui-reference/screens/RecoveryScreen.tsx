// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function RecoveryScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<>
          <p className="mb-4 text-[16px] leading-6 text-muted-foreground">
            Recovery needs both your backup file and key.
          </p>
          <div className="mb-8 space-y-3">
            <button onClick={noop} className="flex min-h-24 w-full items-start gap-3 rounded-xl bg-primary p-3 text-left text-white hover:bg-[#28583e]">
              <FileDown size={23} className="mt-1 shrink-0" aria-hidden="true"/>
              <span>
                <span className="block text-[16px] font-semibold">
                  {currentDraft && !keySaved
        ? "Continue unfinished kit"
        : "Make recovery kit"}
                </span>
                <span className="mt-1 block text-[14px] leading-5">
                  Save your accounts and a separate 12-word key.
                </span>
              </span>
            </button>
            <button onClick={noop} className="flex min-h-24 w-full items-start gap-3 rounded-xl border border-border bg-white p-3 text-left hover:bg-secondary">
              <Smartphone size={23} className="mt-1 shrink-0 text-primary" aria-hidden="true"/>
              <span>
                <span className="block text-[16px] font-semibold">
                  Restore on a new phone
                </span>
                <span className="mt-1 block text-[14px] leading-5 text-muted-foreground">
                  Use your saved backup file and key.
                </span>
              </span>
            </button>
          </div>
          <details className="mb-5 rounded-xl border border-border bg-white p-4">
            <summary className="flex min-h-12 cursor-pointer items-center gap-2 text-[14px] font-semibold">
              <ShieldCheck size={18} className="shrink-0 text-primary"/>
              {readinessStates[readiness]}
            </summary>
            {latestKit && (<p className="text-[13px] leading-5 text-muted-foreground">
                Completed kit: {latestKit.name} · {latestKit.accounts.length}{" "}
                accounts.{" "}
                {JSON.stringify(latestKit.accounts) === JSON.stringify(accounts)
            ? "Matches this vault."
            : "Older snapshot; export an updated kit."}
              </p>)}
            <p className="mt-2 text-[13px] text-muted-foreground">
              Last file saved: {lastBackup ?? "Not yet"}
            </p>
            {currentDraft && !keySaved && (<p className="mt-2 text-[13px] leading-5 text-primary">
                Unfinished kit:{" "}
                {fileSaved
            ? "file saved; key not confirmed."
            : "file and key still need saving."}{" "}
                Your progress is kept.
              </p>)}
          </details>
          <section aria-label="Optional recovery help" className="border-t border-border pt-3">
            <p className="px-1 text-[12px] font-medium text-muted-foreground">
              Help & learning
            </p>
            <button type="button" onClick={noop} className="mt-1 flex min-h-[72px] w-full items-center gap-3 rounded-lg px-1 py-3 text-left transition-colors hover:bg-secondary active:bg-secondary">
              <BookOpen size={20} strokeWidth={1.7} className="shrink-0 text-muted-foreground" aria-hidden="true"/>
              <span className="min-w-0 flex-1">
                <span className="block text-[14px] font-medium">
                  Practice with sample data
                </span>
                <span className="mt-1 block text-[12px] leading-5 text-muted-foreground">
                  Optional · doesn’t recover your accounts
                </span>
              </span>
              <ChevronRight size={17} className="shrink-0 text-muted-foreground" aria-hidden="true"/>
            </button>
            {practiceCompleted && (<p className="mt-1 pl-9 text-[12px] leading-5 text-muted-foreground">
                Walkthrough completed · kit status unchanged
              </p>)}
          </section>
        </>);
}
