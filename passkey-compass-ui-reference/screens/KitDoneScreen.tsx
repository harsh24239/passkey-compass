// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function KitDoneScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<>
          <Tile icon={CheckCheck} large/>
          <Heading title="Recovery kit ready">
            {currentDraft?.backup?.accounts.length ?? 0} accounts backed up to{" "}
            {currentDraft?.backup?.location}.
          </Heading>
          <Note icon={FileKey2}>
            Keep the file and key separately. You’ll need both to recover your
            accounts.
          </Note>
          <p className="my-5 text-[14px] leading-6 text-muted-foreground">
            Backups don’t update automatically. Make a new kit after changing
            your vault.
          </p>
          {readiness === 1 && (<Note warning title="This snapshot is now older">
              Your vault changed after this file was saved. Create an updated
              kit.
            </Note>)}
          <Button className="mt-5 w-full" onClick={noop}>
            Back to recovery plan
            <ArrowRight size={17}/>
          </Button>
          <Button kind="ghost" className="mt-3 w-full" onClick={noop}>
            Optional: try sample walkthrough
          </Button>
        </>);
}
