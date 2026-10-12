// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function SetupScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<>
          <Heading title="Unlock your vault">
            {device === "new"
        ? "Set up unlocking on this new phone."
        : "Choose how to open the vault on this phone."}
          </Heading>
          <div className="mb-5 space-y-3" role="radiogroup" aria-label="Unlock method" onKeyDown={noop}>
            {[
        {
            id: "fingerprint",
            icon: Fingerprint,
            title: "Fingerprint or face",
            desc: "Use your phone’s biometrics",
        },
        {
            id: "pin",
            icon: Smartphone,
            title: "Phone screen lock",
            desc: "PIN, pattern or password",
        },
    ].map((option) => (<button key={option.id} role="radio" data-method={option.id} tabIndex={pendingUnlockMethod === option.id ? 0 : -1} aria-checked={pendingUnlockMethod === option.id} onClick={noop} className={`flex min-h-24 w-full items-center gap-3 rounded-xl border p-4 text-left ${pendingUnlockMethod === option.id
            ? "border-primary bg-secondary"
            : "border-border bg-white"}`}>
                <option.icon size={26} className="shrink-0 text-primary" strokeWidth={1.6}/>
                <div className="flex-1">
                  <p className="text-[16px] font-semibold">{option.title}</p>
                  <p className="mt-1 text-[16px] text-muted-foreground">
                    {option.desc}
                  </p>
                </div>
                <span className={`flex size-5 shrink-0 items-center justify-center rounded-full border ${pendingUnlockMethod === option.id
            ? "border-primary"
            : "border-input"}`}>
                  {pendingUnlockMethod === option.id && (<span className="size-2.5 rounded-full bg-primary"/>)}
                </span>
              </button>))}
          </div>
          <Note icon={ShieldCheck}>
            Unlocking works on this phone only—not for recovery.
          </Note>
          <Button className="w-full" onClick={noop}>
            {pendingUnlockMethod === "pin"
        ? "Use phone screen lock"
        : "Use fingerprint"}
          </Button>
        </>);
}
