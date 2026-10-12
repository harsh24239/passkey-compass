// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function ConfirmKeyScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<>
          <Progress labels={["Save file", "Save key", "Confirm"]} step={2}/>
          <Heading title="Check your saved copy">
            Enter all 12 words from the copy you saved.
          </Heading>
          {!keySaved && (<KeyEntry label="Confirm your 12-word key" value={confirmValue} onChange={noop} error={keyError}/>)}
          <Button className="mt-5 w-full" disabled={!currentDraft?.backup || (!keySaved && !confirmValue.trim())} onClick={noop}>
            {keySaved ? "View kit summary" : "Confirm complete key"}
            <Check size={17}/>
          </Button>
          {!keySaved && (<Button kind="outline" className="mt-3 w-full" onClick={noop}>
              Review key before confirming
            </Button>)}
        </>);
}
