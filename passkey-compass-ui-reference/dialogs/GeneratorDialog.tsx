// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
export default function GeneratorDialog({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const PromptIcon = promptMethod === 'pin' ? Smartphone : Fingerprint;
const practiceFileLocation = 'Computer';
const unusableDemoFiles = [
  { id: -1, name: "Damaged-backup.pcbak", error: "damaged" },
  { id: -2, name: "Newer-format-backup.pcbak", error: "version" },
];
return (<>
                        <div className="mb-4 flex items-center justify-between">
                          <h2 id="dialog-title" className="text-[22px] font-semibold">
                            Password generator
                          </h2>
                          <IconButton icon={X} label="Close generator" onClick={noop}/>
                        </div>
                        <p className="mb-4 text-[16px] leading-6 text-muted-foreground">
                          For this demo account only.
                        </p>
                        <p className="mb-4 min-h-20 break-all rounded-xl bg-secondary p-4 font-mono text-[17px] text-primary">
                          {generated || "Choose at least one option below."}
                        </p>
                        <label htmlFor="password-length" className="mb-3 flex justify-between text-[16px]">
                          Length <strong>{length}</strong>
                        </label>
                        <input id="password-length" type="range" min={8} max={32} value={length} onChange={noop} className="mb-3 h-8 w-full accent-primary"/>
                        <Toggle label="Letters" checked={letters} onChange={noop}/>
                        <Toggle label="Numbers" checked={numbers} onChange={noop}/>
                        <Toggle label="Symbols" checked={symbols} onChange={noop}/>
                        <Button kind="ghost" className="my-2 w-full" disabled={!charset} onClick={noop}>
                          Generate another
                        </Button>
                        <Button className="w-full" disabled={!charset} onClick={noop}>
                          Use this password
                        </Button>
                      </>);
}
