// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function WelcomeScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<>
          <AppLogo className="mb-5 size-16 rounded-[18px] shadow-[0_8px_20px_-10px_rgba(27,70,48,0.55)]"/>
          <Heading title="Your passwords. Your phone.">
            No app account. No automatic cloud sync.
          </Heading>
          <div className="mb-5 grid grid-cols-2 gap-3">
            <div className="rounded-xl border border-border bg-white p-3.5">
              <Fingerprint size={26} strokeWidth={1.5} className="mb-3 text-primary"/>
              <h2 className="mb-2 text-[16px] leading-5 font-semibold">
                Unlock{" "}
                <span className="block text-[13px] font-normal text-muted-foreground">
                  (this phone)
                </span>
              </h2>
              <p className="text-[16px] leading-[1.45] text-muted-foreground">
                Your fingerprint opens this phone only.
              </p>
            </div>
            <div className="rounded-xl border border-border bg-white p-3.5">
              <FileKey2 size={26} strokeWidth={1.5} className="mb-3 text-primary"/>
              <h2 className="mb-2 text-[16px] leading-5 font-semibold">
                Recover{" "}
                <span className="block text-[13px] font-normal text-muted-foreground">
                  (another phone)
                </span>
              </h2>
              <p className="text-[16px] leading-[1.45] text-muted-foreground">
                You need your backup file{" "}
                <strong className="text-foreground">AND</strong> recovery key.
              </p>
            </div>
          </div>
          <div className="mb-5 rounded-2xl bg-secondary p-4">
            <p className="text-[14px] leading-5 text-muted-foreground">
              No reset email or support recovery. Keep both your file and key
              safe.
            </p>
          </div>
        </>);
}
