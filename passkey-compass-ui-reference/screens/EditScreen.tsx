// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function EditScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<>
          <Heading title={isNew ? "Add account" : "Edit account"}>
            Demo: use sample details, never a real password.
          </Heading>
          <Field label="Site or app" value={form.site} onChange={noop} placeholder="e.g. Demo Shop" error={formError && !form.site.trim()
        ? "Add a made-up site name."
        : undefined}/>
          <Field label="Username" value={form.username} onChange={noop} placeholder="demo.user@example.com"/>
          <Field label="Password" value={form.password} type={revealed ? "text" : "password"} onChange={noop} error={formError && !form.password
        ? "Add or generate a fake password."
        : undefined}>
            <IconButton icon={revealed ? EyeOff : Eye} label="Toggle fake password visibility" onClick={noop}/>
          </Field>
          <Button kind="ghost" className="mb-3 px-0" onClick={noop}>
            <KeyRound size={17}/> Generate password <ChevronRight size={17}/>
          </Button>
          <label htmlFor="notes" className="mb-2 block text-[16px] font-medium">
            Notes
          </label>
          <textarea id="notes" value={form.notes} onChange={noop} rows={3} className="mb-5 w-full resize-none rounded-lg border border-input bg-white p-3 text-[16px]" placeholder="Optional, made-up notes"/>
          <Button className="w-full" onClick={noop}>
            Save account
          </Button>
        </>);
}
