// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function DetailScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return selected ? (<>
          <div className="mb-5 flex items-center gap-3">
            <Tile icon={accountIcons[selected.site] ?? Vault}/>
            <div>
              <h1 className="text-[26px] font-semibold">{selected.site}</h1>
              <Badge>Demo account</Badge>
            </div>
          </div>
          <div className="mb-5 rounded-xl border border-border bg-white p-4">
            <p className="mb-1 text-[13px] text-muted-foreground">Username</p>
            <p className="mb-5 break-all text-[16px]">{selected.username}</p>
            <p className="text-[13px] text-muted-foreground">Password</p>
            <div className="flex items-center justify-between">
              <p className="min-w-0 break-all font-mono text-[16px]">
                {revealed ? selected.password : "••••••••••••"}
              </p>
              <div className="flex">
                <IconButton icon={revealed ? EyeOff : Eye} label={revealed ? "Hide password" : "Reveal password after unlock"} onClick={noop}/>
                <IconButton icon={Copy} label="Copy fake password" onClick={noop}/>
              </div>
            </div>
          </div>
          <div className="mb-5 rounded-xl border border-border bg-white p-4">
            <div className="mb-3 flex items-center justify-between">
              <h2 className="font-semibold">Sign-in status</h2>
              <Badge>User-reported</Badge>
            </div>
            <p className="mb-3 text-[16px]">
              Password saved: <strong className="font-medium">Yes</strong>
            </p>
            <Toggle label={`Passkey created: ${selected.passkey ? "Yes" : "Not confirmed"}`} checked={selected.passkey} onChange={noop}/>
            <Toggle label={`Recovery method checked: ${selected.checked ? "Yes" : "Not checked"}`} checked={selected.checked} onChange={noop}/>
            <p className="mt-2 text-[14px] leading-5 text-muted-foreground">
              Your updates, not verified by Compass.
            </p>
          </div>
          <p className="mb-1 text-[13px] font-medium text-muted-foreground">
            Notes
          </p>
          <p className="mb-5 text-[16px] leading-6">
            {selected.notes || "No notes added."}
          </p>
          <Button className="w-full" onClick={noop}>
            Edit account
          </Button>
          <Button kind="ghost" className="mt-2 w-full text-[#953f35]" onClick={noop}>
            <Trash2 size={17}/> Delete this account
          </Button>
        </>) : null;
}
