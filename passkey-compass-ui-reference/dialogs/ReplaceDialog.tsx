// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
export default function ReplaceDialog({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const PromptIcon = promptMethod === 'pin' ? Smartphone : Fingerprint;
const practiceFileLocation = 'Computer';
const unusableDemoFiles = [
  { id: -1, name: "Damaged-backup.pcbak", error: "damaged" },
  { id: -2, name: "Newer-format-backup.pcbak", error: "version" },
];
return (<>
                        <h2 id="dialog-title" className="mb-3 text-[22px] font-semibold">
                          {newPhoneAccounts.length
        ? "Replace the new phone’s vault?"
        : "Restore to the new phone?"}
                        </h2>
                        <p className="mb-5 text-[16px] leading-6 text-muted-foreground">
                          Restore {selectedBackup?.accounts.length ?? 0}{" "}
                          accounts to this new phone.
                          {newPhoneAccounts.length > 0 &&
        " Its current " +
            newPhoneAccounts.length +
            " accounts will be replaced, not merged."}{" "}
                          Your original phone stays unchanged.
                        </p>
                        <div className="flex justify-end gap-2">
                          <Button kind="ghost" onClick={noop}>
                            Cancel
                          </Button>
                          <Button disabled={!selectedBackup ||
        verifiedBackupId !== selectedBackup.id} onClick={noop}>
                            {newPhoneAccounts.length
        ? "Replace new phone vault"
        : "Confirm restore"}
                          </Button>
                        </div>
                      </>);
}
