// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function BackupScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<>
          <Progress labels={["Save file", "Save key", "Confirm"]} step={fileSaved ? 1 : 0}/>
          <Heading title="Make your recovery kit">
            Save a backup of your {accounts.length} accounts, then record its
            key.
          </Heading>
          <p className="mb-4 text-[13px] leading-5 text-muted-foreground">
            Includes passwords and notes—not passkeys or phone biometrics.
          </p>
          <div className="mb-5 space-y-3 rounded-xl border border-border bg-white p-4">
            <CheckRow done={fileSaved} next={!fileSaved}>
              Backup file
              {fileSaved && (<p className="mt-1 text-[13px] font-normal text-muted-foreground">
                  {currentDraft?.backup?.name} ·{" "}
                  {currentDraft?.backup?.location}
                </p>)}
            </CheckRow>
            <CheckRow done={keySaved} next={fileSaved && !keySaved}>
              One complete 12-word recovery key
            </CheckRow>
          </div>
          <Note icon={FileKey2}>
            Save the file somewhere you can access without this phone. Your key
            appears next.
          </Note>
          <Button className="w-full" disabled={!currentDraft} onClick={noop}>
            {fileSaved
        ? keySaved
            ? "View kit summary"
            : "View and save recovery key"
        : "Save backup file"}
            <ArrowRight size={17}/>
          </Button>
        </>);
}
