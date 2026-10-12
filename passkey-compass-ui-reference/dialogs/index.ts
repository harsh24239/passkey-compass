import BiometricDialog from './BiometricDialog';
import PickerDialog from './PickerDialog';
import DeleteDialog from './DeleteDialog';
import ReplaceDialog from './ReplaceDialog';
import GeneratorDialog from './GeneratorDialog';
import ExternalDialog from './ExternalDialog';
export const dialogRenderers = {biometric:BiometricDialog,save:PickerDialog,open:PickerDialog,delete:DeleteDialog,replace:ReplaceDialog,generator:GeneratorDialog,external:ExternalDialog};
