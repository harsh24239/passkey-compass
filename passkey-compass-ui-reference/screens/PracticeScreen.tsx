// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function PracticeScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<>
          <Badge>
            <BookOpen size={14}/> Optional tutorial · sample data
          </Badge>
          <div className="mt-4">
            <Progress labels={["Choose file", "Enter key", "Check accounts"]} step={practiceStep}/>
          </div>
          <Heading title={[
        "Try restoring a sample",
        "Enter the sample key",
        "Check the sample accounts",
    ][practiceStep]}>
            {[
        "A supplied file and key—not your backup. Your vault stays unchanged.",
        "Use the 12 words supplied with the sample backup.",
        "Both sample accounts and passwords should be here.",
    ][practiceStep]}
          </Heading>
          {practiceStep === 0 && (<>
              <div className="mb-4 flex items-center gap-3 rounded-xl border border-border bg-white p-3">
                <FileKey2 size={24} className="shrink-0 text-primary"/>
                <div>
                  <p className="text-[14px] font-semibold">
                    Practice-backup.pcbak
                  </p>
                  <p className="mt-1 text-[13px] text-muted-foreground">
                    2 sample accounts · Computer
                  </p>
                </div>
              </div>
              <RecoveryKeyWords words={practiceKey} label="12-word sample key" sample/>
              <Button className="w-full" onClick={noop}>
                Choose sample backup <Folder size={17}/>
              </Button>
            </>)}
          {practiceStep === 1 && (<>
              <p className="mb-4 flex items-center gap-2 text-[14px] text-primary">
                <FileCheck2 size={18}/> Practice-backup.pcbak selected
              </p>
              <KeyEntry label="12-word sample key" value={practiceKeyValue} onChange={noop} error={practiceKeyError}/>
              <details className="mb-4 rounded-xl border border-border bg-white p-3">
                <summary className="flex min-h-12 cursor-pointer items-center gap-2 text-[14px] font-medium text-primary">
                  <KeyRound size={17}/> View sample key
                </summary>
                <RecoveryKeyWords words={practiceKey} label="Sample key reference" sample/>
              </details>
              <Button className="w-full" disabled={!practiceKeyValue.trim()} onClick={noop}>
                Restore sample accounts <ArrowRight size={17}/>
              </Button>
            </>)}
          {practiceStep === 2 && (<>
              {sampleRows}
              <Note icon={ShieldCheck}>
                Sample accounts only. Your own vault and backup haven’t changed.
              </Note>
              <Button className="mt-5 w-full" disabled={!practiceRestored} onClick={noop}>
                Finish walkthrough <Check size={17}/>
              </Button>
            </>)}
        </>);
}
