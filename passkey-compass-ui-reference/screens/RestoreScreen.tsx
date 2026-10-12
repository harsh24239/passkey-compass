// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function RestoreScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<>
          <Progress labels={["Choose file", "Enter key", "Review"]} step={0}/>
          <Heading title="Restore on this new phone">
            Bring your backup file and its matching key.
          </Heading>
          <div className="mb-5 rounded-xl bg-secondary p-4">
            <p className="flex items-center gap-2 font-semibold">
              <Smartphone size={20}/>
              New phone · {newPhoneAccounts.length} accounts
            </p>
            <p className="mt-2 text-[14px] leading-5 text-muted-foreground">
              Fingerprint unlock cannot restore a backup.
            </p>
          </div>
          {!savedBackups.length && (<p className="my-5 text-[14px] leading-6 text-muted-foreground">
              No backup available. Make a recovery kit on your original phone
              first.
            </p>)}
          <Button className="mt-5 w-full" disabled={!savedBackups.length} onClick={noop}>
            Choose your saved backup file
            <Folder size={18}/>
          </Button>
          <Button kind="ghost" className="mt-2 w-full" onClick={noop}>
            I can’t find my backup file
          </Button>
        </>);
}
