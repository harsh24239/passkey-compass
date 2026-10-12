// Extracted visual reference. Fake display fixtures only; not production behavior.
import { ArrowLeft, ArrowRight, ArrowUpRight, Check, CheckCheck, ChevronRight, CircleAlert, CodeXml, Cloud, Compass, Copy, File, FileCheck2, FileDown, FileKey2, Fingerprint, Folder, HardDrive, Info, KeyRound, LockKeyhole, Monitor, Plus, Search, Settings2, ShieldCheck, ShoppingBag, BookOpen, Smartphone, Trash2, Vault, X, Eye, EyeOff, FlaskConical, type LucideIcon } from 'lucide-react';
import { Button, IconButton, Tile, Badge, Note, Heading, Progress, CheckRow, Field, Toggle, AppLogo, RecoveryKeyWords, KeyEntry } from '../components';
import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';
import type { ReferenceState } from '../fixtures/state';
import { noop } from '../fixtures/state';
import SampleRows from '../components/SampleRows';
export default function ErrorScreen({state}: {state: ReferenceState}) {
const { screen, overlay, device, accounts, newPhoneAccounts, selected, form, isNew, query, revealed, unlockMethod, pendingUnlockMethod, deviceSettings, fileSaved, keySaved, currentDraft, latestKit, lastBackup, readiness, words, practiceKey, practiceAccounts, confirmValue, keyError, restoreValue, errorType, practiceStep, practiceCompleted, practiceKeyValue, practiceKeyError, practiceRestored, savedBackups, selectedBackup, verifiedBackupId, service, serviceChecks, formError, promptMethod, authenticationFailed, pickerLocation, savePurpose, openLocation, availableBackups, pickerBackupId, saveError, length, letters, numbers, symbols, charset, generated, toast } = state;
const sampleRows = <SampleRows state={state} />;
return (<>
          <div className="mb-5">
            <span className="flex size-16 items-center justify-center rounded-xl bg-[#fbf0ee] text-[#953f35]">
              <CircleAlert size={32} strokeWidth={1.6}/>
            </span>
          </div>
          <Heading title={errorInfo[errorType][0]}/>
          <Note error icon={CircleAlert}>
            {errorInfo[errorType][1]}
          </Note>
          {errorType.startsWith("missing-") && (<div className="mt-4">
              <h2 className="text-[14px] font-semibold">
                Recovery blocked without both items
              </h2>
              <p className="mt-1 text-[14px] leading-5 text-muted-foreground">
                No reset email or support recovery.
              </p>
              <p className="mt-3 mb-4 text-[14px] leading-5 text-muted-foreground">
                If you can still unlock the original phone, make a new recovery
                kit there.
              </p>
            </div>)}
          <p className="mb-5 text-[16px] leading-6 text-muted-foreground">
            No accounts have changed.
          </p>
          <Button className="mt-6 w-full" onClick={noop}>
            {errorType === "wrong" ? "Try again" : "Choose another file"}{" "}
            <ArrowRight size={17}/>
          </Button>
          <Button kind="ghost" className="mt-2 w-full" onClick={noop}>
            {errorType.startsWith("missing-")
        ? "Use original phone"
        : "Cancel restore"}
          </Button>
        </>);
}
