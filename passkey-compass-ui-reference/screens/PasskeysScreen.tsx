// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function PasskeysScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<>
          <p className="mb-4 text-[16px] leading-6 text-muted-foreground">
            Set up passkeys with your account provider, not Compass.
          </p>
          <Note icon={Info}>
            A passkey signs you into an account. A fingerprint unlocks this
            vault on this phone only.
          </Note>
          <div className="mt-5 space-y-3">
            {["Google account", "GitHub"].map((name) => (<button key={name} onClick={noop} className="flex w-full items-center gap-3 rounded-xl border border-border bg-white p-4 text-left">
                <span className="flex size-11 items-center justify-center rounded-xl border border-border text-xl font-medium">
                  {name === "GitHub" ? <CodeXml size={22}/> : "G"}
                </span>
                <div className="flex-1">
                  <h2 className="text-[17px] font-semibold">{name}</h2>
                  <p className="mt-1 text-[16px] text-muted-foreground">
                    {serviceChecks[name].every(Boolean)
            ? "Done (user-reported)"
            : "See passkey guidance"}
                  </p>
                </div>
                <ChevronRight size={18} className="text-muted-foreground"/>
              </button>))}
          </div>
          <div className="mt-5 rounded-2xl bg-secondary p-4">
            <p className="text-[16px] font-semibold">
              No need to delete your password.
            </p>
            <p className="mt-2 text-[16px] leading-6 text-muted-foreground">
              Keep it until you have tested passkey sign-in and checked account
              recovery.
            </p>
          </div>
        </>);
}
