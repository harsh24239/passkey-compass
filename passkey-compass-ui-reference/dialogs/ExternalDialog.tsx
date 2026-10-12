// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
export default function ExternalDialog({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const PromptIcon = promptMethod === 'pin' ? Smartphone : Fingerprint;
const practiceFileLocation = 'Computer';
const unusableDemoFiles = [
  { id: -1, name: "Damaged-backup.pcbak", error: "damaged" },
  { id: -2, name: "Newer-format-backup.pcbak", error: "version" },
];
return (<>
                        <h2 id="dialog-title" className="mb-3 text-[22px] font-semibold">
                          Open official settings
                        </h2>
                        <p className="mb-3 text-[16px] leading-6 text-muted-foreground">
                          Create your passkey in {service}’s security settings,
                          not in Compass.
                        </p>
                        <p className="mb-4 break-all rounded-lg bg-secondary p-3 font-mono text-[13px]">
                          {service === "GitHub"
        ? "github.com/settings/security"
        : "myaccount.google.com/security"}
                        </p>
                        <Note>Demo link—no website opens.</Note>
                        <Button className="mt-4 w-full" onClick={noop}>
                          Return to guidance <ArrowRight size={16}/>
                        </Button>
                      </>);
}
