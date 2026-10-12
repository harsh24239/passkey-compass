// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
export default function PickerDialog({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const PromptIcon = promptMethod === 'pin' ? Smartphone : Fingerprint;
const practiceFileLocation = 'Computer';
const unusableDemoFiles = [
  { id: -1, name: "Damaged-backup.pcbak", error: "damaged" },
  { id: -2, name: "Newer-format-backup.pcbak", error: "version" },
];
return (<>
                        <h2 id="dialog-title" className="mb-5 text-[23px] font-semibold">
                          {overlay === "save" ? "Save to" : "Open from"}
                        </h2>
                        {(overlay === "save" || savePurpose === "practice") && (<div className="mb-4 flex items-start gap-3 rounded-lg border border-border p-3">
                            <FileKey2 size={24} className="shrink-0 text-primary"/>
                            <div className="min-w-0">
                              <p className="break-all text-[14px] font-medium">
                                {savePurpose === "practice"
            ? "Practice-backup.pcbak"
            : "PasskeyCompass-kit-" +
                currentDraft?.id +
                ".pcbak"}
                              </p>
                              <p className="mt-1 text-[13px] leading-5 text-muted-foreground">
                                {savePurpose === "practice"
            ? "2 sample accounts · practice only"
            : accounts.length +
                " accounts · current vault snapshot"}
                              </p>
                            </div>
                          </div>)}
                        <fieldset className="mb-4">
                          <legend className="mb-2 text-[14px] font-medium">
                            {overlay === "save"
        ? "Save outside this phone"
        : "Choose a location"}
                          </legend>
                          <div className="space-y-2">
                            {backupLocations.map(({ name, icon: LocationIcon }) => (<label key={name} className={"flex min-h-14 cursor-pointer items-center gap-2 rounded-lg border px-3 py-2 text-[14px] " +
            (pickerLocation === name
                ? "border-primary bg-secondary"
                : "border-border bg-white hover:bg-background")}>
                                  <LocationIcon size={18} className="shrink-0 text-primary" aria-hidden="true"/>
                                  <span className="flex-1">{name}</span>
                                  <input type="radio" name="backup-location" value={name} checked={pickerLocation === name} onChange={noop} className="size-4 shrink-0 accent-primary"/>
                                </label>))}
                          </div>
                        </fieldset>
                        {overlay === "open" && savePurpose === "restore" && (<fieldset className="mb-4">
                            <legend className="mb-2 text-[14px] font-medium">
                              Saved backups
                            </legend>
                            <div className="space-y-2">
                              {availableBackups.map((backup) => (<label key={backup.id} className={"flex min-h-16 cursor-pointer items-start gap-3 rounded-lg border p-3 " +
                (pickerBackupId === backup.id
                    ? "border-primary bg-secondary"
                    : "border-border")}>
                                  <input type="radio" name="saved-backup" value={backup.id} checked={pickerBackupId === backup.id} onChange={noop} className="mt-1 size-4 shrink-0 accent-primary"/>
                                  <span className="min-w-0">
                                    <span className="block break-all text-[14px] font-medium">
                                      {backup.name}
                                    </span>
                                    <span className="mt-1 block text-[12px] leading-5 text-muted-foreground">
                                      {backup.accounts.length} accounts ·{" "}
                                      {backup.createdAt}
                                      <br />
                                      {backup.confirmed
                ? "Key confirmed when kit was made"
                : "Key not yet confirmed—use its matching saved copy"}
                                    </span>
                                  </span>
                                </label>))}
                            </div>
                            {!availableBackups.length && (<p className="rounded-lg bg-background p-3 text-[14px] leading-5 text-muted-foreground">
                                No backups here. Try the location where you
                                saved your file.
                              </p>)}
                          </fieldset>)}
                        {overlay === "open" && savePurpose === "practice" && (<p className="mb-4 text-[14px] leading-5 text-muted-foreground">
                            {openLocation === practiceFileLocation
            ? "Practice file found. Enter its key on the next screen."
            : "No practice file at this location. Choose " +
                practiceFileLocation +
                "."}
                          </p>)}
                        {overlay === "open" && savePurpose === "restore" && (<details className="mb-4 rounded-lg border border-border p-3">
                            <summary className="flex min-h-12 cursor-pointer items-center gap-2 text-[13px] font-medium">
                              <FlaskConical size={16} aria-hidden="true"/>{" "}
                              Unusable demo files
                            </summary>
                            <p className="mb-2 text-[12px] leading-5 text-muted-foreground">
                              Error examples only—not your saved accounts.
                            </p>
                            <div className="space-y-2">
                              {unusableDemoFiles.map((file) => (<label key={file.id} className="flex min-h-12 cursor-pointer items-center gap-2 rounded-lg border border-border p-2 text-[13px]">
                                  <input type="radio" name="saved-backup" value={file.id} checked={pickerBackupId === file.id} onChange={noop} className="size-4 shrink-0 accent-primary"/>
                                  <span className="break-all">{file.name}</span>
                                </label>))}
                            </div>
                          </details>)}
                        <p className="mb-4 text-[13px] leading-5 text-muted-foreground">
                          Demo picker—no file is written or uploaded. These are
                          external locations, not Compass storage or sync.
                        </p>
                        {overlay === "save" && (<>
                            {saveError && (<p role="alert" className="mb-3 rounded-lg bg-[#fbf0ee] p-3 text-[14px] leading-5 text-[#953f35]">
                                {saveError}
                              </p>)}
                          </>)}
                        <div className="sticky bottom-0 flex justify-end gap-2 bg-white pt-3">
                          <Button kind="ghost" onClick={noop}>
                            Cancel
                          </Button>
                          <Button kind="outline" disabled={!pickerLocation ||
        (overlay === "open" &&
            (savePurpose === "practice"
                ? openLocation !== practiceFileLocation
                : !availableBackups.some((backup) => backup.id === pickerBackupId) &&
                    !unusableDemoFiles.some((file) => file.id === pickerBackupId)))} onClick={noop}>
                            {overlay === "save" ? "Save" : "Open"}
                          </Button>
                        </div>
                      </>);
}
