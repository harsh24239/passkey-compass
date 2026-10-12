// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function ServiceScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<>
          <Heading title={service}>
            {service === "Google account"
        ? "Set up a passkey with Google"
        : "Set up a passkey with GitHub"}
          </Heading>
          <Badge>
            <KeyRound size={13}/> Passkey supported
          </Badge>
          <Button className="mt-4 mb-5 w-full" onClick={noop}>
            Open security settings <ArrowUpRight size={18}/>
          </Button>
          <Note icon={KeyRound} title="Who stores your passkey">
            Your device's passkey manager, not Compass. Compass does not create,
            store or manage passkeys.
          </Note>
          <p className="my-4 text-[14px] leading-5 text-muted-foreground">
            Test sign-in before removing your password. A new phone may need
            approval from your old phone or another sign-in method.
          </p>
          <div className="rounded-xl border border-border bg-white p-4">
            <div className="mb-2 flex items-center justify-between">
              <h2 className="font-semibold">Your checklist</h2>
              <Badge>User-reported</Badge>
            </div>
            {[
        "Passkey created",
        "Recovery options checked",
        "Saved password kept",
    ].map((label, index) => (<label key={label} className="flex min-h-12 items-center gap-3 py-2 text-[15px] leading-5">
                <input type="checkbox" checked={serviceChecks[service][index]} onChange={noop} className="mt-1 size-5 shrink-0 accent-primary"/>
                {label}
              </label>))}
            {serviceChecks[service].every(Boolean) && (<Badge>
                <Check size={13}/> Done (user-reported)
              </Badge>)}
          </div>
        </>);
}
