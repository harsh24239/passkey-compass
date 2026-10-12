// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
export default function BiometricDialog({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const PromptIcon = promptMethod === 'pin' ? Smartphone : Fingerprint;
const practiceFileLocation = 'Computer';
const unusableDemoFiles = [
  { id: -1, name: "Damaged-backup.pcbak", error: "damaged" },
  { id: -2, name: "Newer-format-backup.pcbak", error: "version" },
];
return (<>
                        <h2 id="dialog-title" className="mb-2 text-[22px] font-semibold text-[#24282e]">
                          {promptMethod === "pin"
        ? "Confirm screen lock"
        : "Confirm your identity"}
                        </h2>
                        <p className="text-[16px] text-[#60666d]">
                          Passkey Compass
                        </p>
                        <div className="my-7 flex justify-center">
                          <PromptIcon size={54} strokeWidth={1.5} className="text-[#555f6a]"/>
                        </div>
                        <p className="mb-5 text-center text-[16px] text-[#60666d]">
                          {promptMethod === "pin"
        ? "Use your phone screen lock"
        : "Touch the fingerprint sensor"}
                          <br />
                        </p>
                        {authenticationFailed && (<p role="alert" className="mb-3 rounded-lg bg-[#fbf0ee] p-3 text-[14px] leading-5 text-[#953f35]">
                            Identity not confirmed. Try again or cancel. Nothing
                            has changed.
                          </p>)}
                        <div className="grid grid-cols-2 gap-2 border-t border-[#e2e4e3] pt-4">
                          <Button kind="outline" className="col-span-2 w-full border-[#9aa7b4] text-[#355c82]" onClick={noop}>
                            {authenticationFailed ? "Try again" : "Confirm"}
                          </Button>
                          <button type="button" onClick={noop} className="col-span-2 flex min-h-12 w-full items-center justify-center rounded-lg px-2 text-[14px] font-medium text-[#355c82] transition-colors hover:bg-[#eef3f7]">
                            Cancel
                          </button>
                        </div>
                      </>);
}
