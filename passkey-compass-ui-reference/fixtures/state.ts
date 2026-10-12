// Extracted visual reference. Fake display fixtures only; not production behavior.
import values from './default-state.json';
import type { Account, BackupSummary, KitSummary, Screen, Device, Overlay, RecoveryError } from '../models';
export type ReferenceState = Omit<typeof values, 'screen'|'overlay'|'device'|'selected'|'currentDraft'|'latestKit'|'lastBackup'|'errorType'|'selectedBackup'|'savedBackups'|'availableBackups'|'serviceChecks'> & {
 screen: Screen; overlay: Overlay; device: Device; selected: Account | null;
 currentDraft: KitSummary | null; latestKit: BackupSummary | null; lastBackup: string | null;
 errorType: RecoveryError; selectedBackup: BackupSummary | null;
 savedBackups: BackupSummary[]; availableBackups: BackupSummary[];
 serviceChecks: Record<string, boolean[]>;
};
export const defaultState = values as ReferenceState;
export const noop = () => {};
