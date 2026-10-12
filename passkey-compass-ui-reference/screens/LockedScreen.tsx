// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function LockedScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<div className="flex min-h-[550px] flex-col items-center justify-center text-center">
          <Tile icon={LockKeyhole} large/>
          <div className="mt-5">
            <Badge>Locked</Badge>
          </div>
          <h1 className="mt-4 text-[28px] font-semibold">
            Your vault is locked.
          </h1>
          <p className="mt-3 mb-7 text-[16px] leading-6 text-muted-foreground">
            Your passwords stay on this phone.
          </p>
          <Button className="w-full" onClick={noop}>
            {unlockMethod === "pin" ? (<Smartphone size={20}/>) : (<Fingerprint size={20}/>)}{" "}
            {unlockMethod === "pin"
        ? "Unlock with screen lock"
        : "Unlock with fingerprint"}
          </Button>
          <p className="mt-5 text-[14px] leading-5 text-muted-foreground">
            Unlocking opens this phone only. Another phone needs your backup
            file AND recovery key.
          </p>
        </div>);
}
