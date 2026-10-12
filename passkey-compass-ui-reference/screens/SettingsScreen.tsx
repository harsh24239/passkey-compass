// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function SettingsScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<>
          <p className="mb-4 text-[16px] leading-6 text-muted-foreground">
            Manage unlocking on this phone.
          </p>
          <div className="mb-5 rounded-xl border border-border bg-white p-4">
            <div className="mb-3 flex items-center gap-3">
              <Tile icon={unlockMethod === "pin" ? Smartphone : Fingerprint}/>
              <div>
                <p className="font-semibold">Vault unlocking</p>
                <p className="text-[16px] text-muted-foreground">
                  {unlockMethod === "pin"
        ? "Phone screen lock"
        : "Fingerprint or face"}
                </p>
              </div>
            </div>
            <p className="text-[14px] leading-5 text-muted-foreground">
              Unlocks this phone, not your backup.
            </p>
            <Button kind="ghost" className="mt-2 px-0" onClick={noop}>
              Change unlock method <ChevronRight size={16}/>
            </Button>
          </div>
          <button aria-label="Lock vault" className="mb-5 flex min-h-[72px] w-full items-center gap-3 rounded-xl border border-border bg-white p-4 text-left" onClick={noop}>
            <Tile icon={LockKeyhole}/>
            <div className="flex-1">
              <p className="font-semibold">Lock vault</p>
              <p className="mt-1 text-[14px] text-muted-foreground">
                Unlock again to view accounts
              </p>
            </div>
            <ChevronRight size={18} className="text-muted-foreground"/>
          </button>
          <div className="mt-5 flex gap-3 px-1">
            <Info size={18} className="mt-0.5 shrink-0 text-muted-foreground"/>
            <div>
              <h2 className="text-[14px] font-medium">About this demo</h2>
              <p className="mt-1 text-[13px] leading-5 text-muted-foreground">
                Fake data and simulated prompts. Resets on reload.
              </p>
            </div>
          </div>
        </>);
}
