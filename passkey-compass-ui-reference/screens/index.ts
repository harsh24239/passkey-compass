import WelcomeScreen from './WelcomeScreen';
import SetupScreen from './SetupScreen';
import VaultScreen from './VaultScreen';
import LockedScreen from './LockedScreen';
import DetailScreen from './DetailScreen';
import EditScreen from './EditScreen';
import RecoveryScreen from './RecoveryScreen';
import BackupScreen from './BackupScreen';
import KeyScreen from './KeyScreen';
import ConfirmKeyScreen from './ConfirmKeyScreen';
import KitDoneScreen from './KitDoneScreen';
import PracticeScreen from './PracticeScreen';
import PracticeDoneScreen from './PracticeDoneScreen';
import RestoreScreen from './RestoreScreen';
import RestoreKeyScreen from './RestoreKeyScreen';
import CheckingScreen from './CheckingScreen';
import VerifiedScreen from './VerifiedScreen';
import RestoreDoneScreen from './RestoreDoneScreen';
import ErrorScreen from './ErrorScreen';
import PasskeysScreen from './PasskeysScreen';
import ServiceScreen from './ServiceScreen';
import SettingsScreen from './SettingsScreen';
export const screenRenderers = {
  'welcome': WelcomeScreen,
  'setup': SetupScreen,
  'vault': VaultScreen,
  'locked': LockedScreen,
  'detail': DetailScreen,
  'edit': EditScreen,
  'recovery': RecoveryScreen,
  'backup': BackupScreen,
  'key': KeyScreen,
  'confirm-key': ConfirmKeyScreen,
  'kit-done': KitDoneScreen,
  'practice': PracticeScreen,
  'practice-done': PracticeDoneScreen,
  'restore': RestoreScreen,
  'restore-key': RestoreKeyScreen,
  'checking': CheckingScreen,
  'verified': VerifiedScreen,
  'restore-done': RestoreDoneScreen,
  'error': ErrorScreen,
  'passkeys': PasskeysScreen,
  'service': ServiceScreen,
  'settings': SettingsScreen,
};
