// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function RestoreKeyScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<>
          <Progress labels={["Choose file", "Enter key", "Review"]} step={1}/>
          <Heading title="Enter your saved recovery key">
            Enter the 12 words saved with this backup.
          </Heading>
          {selectedBackup ? (<>
              <div className="mb-5 rounded-xl border border-border bg-white p-4">
                <p className="break-all text-[14px] font-semibold">
                  {selectedBackup.name}
                </p>
                <p className="mt-2 text-[13px] leading-5 text-muted-foreground">
                  {selectedBackup.accounts.length} accounts ·{" "}
                  {selectedBackup.location}
                  <br />
                  Saved {selectedBackup.createdAt}
                </p>
              </div>
              <KeyEntry label="Enter your 12-word recovery key" value={restoreValue} onChange={noop}/>
            </>) : (<Note warning>
              No file is selected. Go back and choose a saved backup.
            </Note>)}
          <Note icon={KeyRound}>
            No reset email or support recovery. A lost key cannot be replaced.
          </Note>
          <Button className="mt-5 w-full" disabled={!selectedBackup || !restoreValue.trim()} onClick={noop}>
            Check backup and key
            <ShieldCheck size={17}/>
          </Button>
          <Button kind="ghost" className="mt-3 w-full" onClick={noop}>
            Choose a different file
          </Button>
          <Button kind="ghost" className="mt-2 w-full" onClick={noop}>
            I can’t find my recovery key
          </Button>
        </>);
}
