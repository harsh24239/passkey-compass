// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function VerifiedScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<>
          <Progress labels={["Choose file", "Enter key", "Review"]} step={2}/>
          <Tile icon={ShieldCheck} large/>
          <Heading title="Ready to restore">
            {selectedBackup?.accounts.length ?? 0} accounts in this backup.
          </Heading>
          {selectedBackup && (<div className="mb-5 divide-y divide-border rounded-xl border border-border bg-white px-4">
              {selectedBackup.accounts.map((account) => (<div key={account.id} className="py-3">
                  <p className="text-[15px] font-medium">{account.site}</p>
                  <p className="mt-1 break-all text-[13px] text-muted-foreground">
                    {account.username}
                  </p>
                </div>))}
            </div>)}
          <Note warning={newPhoneAccounts.length > 0} title={newPhoneAccounts.length
        ? "Replaces this phone’s vault"
        : "Your original phone stays unchanged"}>
            {newPhoneAccounts.length
        ? "The " +
            newPhoneAccounts.length +
            " accounts on this phone will be replaced, not merged."
        : "Only this new phone receives the restored accounts."}
          </Note>
          <Button className="mt-5 w-full" disabled={!selectedBackup || verifiedBackupId !== selectedBackup.id} onClick={noop}>
            Restore {selectedBackup?.accounts.length ?? 0} accounts
          </Button>
          <Button kind="ghost" className="mt-3 w-full" onClick={noop}>
            Cancel restore
          </Button>
        </>);
}
