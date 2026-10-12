package com.passkeycompass.ui.recovery.practice

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.passkeycompass.data.backup.practice.SamplePracticeBackup
import com.passkeycompass.ui.components.CompassCard
import com.passkeycompass.ui.components.CompassIconTile
import com.passkeycompass.ui.components.CompassNote
import com.passkeycompass.ui.components.CompassOutlineButton
import com.passkeycompass.ui.components.CompassPrimaryButton
import com.passkeycompass.ui.theme.CompassMuted

@Composable
fun PracticeRecoveryScreen(viewModel: PracticeRecoveryViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsState()
    var displayedSampleKey by remember { mutableStateOf<String?>(null) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    fun closePractice() { displayedSampleKey = null; viewModel.clear(); onBack() }
    BackHandler(onBack = ::closePractice)
    LaunchedEffect(state.step) {
        displayedSampleKey = if (state.step == PracticeStep.CHOOSE_FILE) viewModel.consumeSampleKeyDisplay() else null
    }
    DisposableEffect(viewModel, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP || event == Lifecycle.Event.ON_DESTROY) {
                displayedSampleKey = null
                viewModel.clear()
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer); displayedSampleKey = null; viewModel.clear() }
    }

    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CompassIconTile(Icons.AutoMirrored.Outlined.MenuBook, large = true)
        Text("Optional tutorial · sample data", style = MaterialTheme.typography.labelLarge, color = CompassMuted)
        Text("Practice recovery", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
        CompassNote("Only the supplied sample is opened here. Your vault and real recovery kit are unchanged. Do not enter a real recovery key.")
        when (state.step) {
            PracticeStep.INTRO -> {
                CompassCard {
                    Text("Unlocking and recovery are different", style = MaterialTheme.typography.titleMedium)
                    Text("Fingerprint, face or screen lock unlocks the vault on this phone. Another phone needs the encrypted backup file AND its separately stored recovery key.", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 8.dp))
                }
                Text("Try a supplied encrypted backup with two fake accounts. No file is saved or selected from your storage, and no new vault is created.", style = MaterialTheme.typography.bodyLarge, color = CompassMuted)
                CompassPrimaryButton("Start sample walkthrough", modifier = Modifier.fillMaxWidth(), onClick = viewModel::startPractice)
            }
            PracticeStep.PREPARING -> Text("Preparing an encrypted sample…", modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            PracticeStep.CHOOSE_FILE -> {
                StepHeading("1 of 3 · Choose file", "Try restoring a sample")
                SampleFileCard()
                if (displayedSampleKey != null) {
                    CompassCard {
                        Text("Sample recovery key", style = MaterialTheme.typography.titleMedium)
                        Text("Note this sample key before continuing. It is shown only for this step and will not open your real backup.", style = MaterialTheme.typography.bodyLarge, color = CompassMuted, modifier = Modifier.padding(top = 8.dp))
                        Text(checkNotNull(displayedSampleKey), fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
                    }
                    CompassPrimaryButton("I've noted the key · Choose sample backup", modifier = Modifier.fillMaxWidth(), onClick = {
                        displayedSampleKey = null
                        viewModel.chooseSampleFile()
                    })
                } else {
                    CompassNote("If you did not note the sample key, start again with a new sample.", warning = true)
                    CompassPrimaryButton("Prepare a new sample", modifier = Modifier.fillMaxWidth(), onClick = viewModel::startPractice)
                }
            }
            PracticeStep.ENTER_KEY -> {
                StepHeading("2 of 3 · Enter key", "Enter the sample key")
                SampleFileCard()
                Text("The sample file is selected. Enter the key you noted in the previous step. Phone authentication cannot open this backup by itself.", style = MaterialTheme.typography.bodyLarge, color = CompassMuted)
                OutlinedTextField(
                    value = state.enteredSampleKey,
                    onValueChange = viewModel::setSampleKey,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Sample recovery key only") },
                    supportingText = { Text("11 groups of 5 characters. Hyphens and spaces are accepted.") },
                    singleLine = true,
                    isError = state.problem != null,
                    keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { viewModel.verifySample() }),
                    visualTransformation = PasswordVisualTransformation(),
                )
                state.problem?.let { ProblemNote(it) }
                CompassPrimaryButton("Open sample backup", modifier = Modifier.fillMaxWidth(), enabled = state.enteredSampleKey.isNotBlank(), onClick = viewModel::verifySample)
                CompassOutlineButton("Start again with a new sample", modifier = Modifier.fillMaxWidth(), onClick = viewModel::startPractice)
            }
            PracticeStep.VERIFYING -> Text("Authenticating the complete sample backup…", modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            PracticeStep.REVIEW -> {
                StepHeading("3 of 3 · Check accounts", "Check the sample accounts")
                val preview = checkNotNull(state.preview)
                Text("${preview.accountCount} sample accounts verified", style = MaterialTheme.typography.titleMedium)
                preview.titles.forEach { title ->
                    CompassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        Text("Fake tutorial account", style = MaterialTheme.typography.bodyLarge, color = CompassMuted)
                    }
                }
                CompassNote("The complete sample was authenticated before these titles appeared. This is a read-only walkthrough; your own accounts have not been restored or replaced.")
                CompassPrimaryButton("Finish walkthrough", icon = Icons.Outlined.Check, modifier = Modifier.fillMaxWidth(), onClick = viewModel::finishPractice)
            }
            PracticeStep.COMPLETE -> {
                StepHeading("Walkthrough complete", "File + key = recovery")
                CompassNote("You opened the sample using its file AND key. Fingerprint or screen lock only unlocks this phone. Practice did not create, update or test your real recovery kit.", title = "Sample walkthrough complete", icon = Icons.Outlined.Check)
                Text("For your real accounts, make a recovery kit and keep its file and key separately. Verify your saved backup to check that pair.", style = MaterialTheme.typography.bodyLarge, color = CompassMuted)
                CompassPrimaryButton("Back to your recovery plan", modifier = Modifier.fillMaxWidth(), onClick = ::closePractice)
            }
            PracticeStep.ERROR -> {
                ProblemNote(state.problem ?: PracticeProblem.SAMPLE_UNAVAILABLE)
                CompassPrimaryButton("Prepare a new sample", modifier = Modifier.fillMaxWidth(), onClick = viewModel::startPractice)
            }
        }
        if (state.step != PracticeStep.COMPLETE) {
            CompassOutlineButton("Leave practice", modifier = Modifier.fillMaxWidth(), onClick = ::closePractice)
        }
    }
}

@Composable
private fun StepHeading(progress: String, title: String) {
    Text(progress, style = MaterialTheme.typography.labelLarge, color = CompassMuted)
    Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
}

@Composable
private fun SampleFileCard() {
    CompassCard(modifier = Modifier.fillMaxWidth()) {
        Text(SamplePracticeBackup.FILE_NAME, style = MaterialTheme.typography.titleMedium)
        Text("${SamplePracticeBackup.ACCOUNT_COUNT} fake accounts · supplied in memory · not saved", style = MaterialTheme.typography.bodyLarge, color = CompassMuted)
    }
}

@Composable
private fun ProblemNote(problem: PracticeProblem) {
    CompassNote(when (problem) {
        PracticeProblem.SAMPLE_UNAVAILABLE -> "The supplied sample could not be prepared. Try a new sample; your vault is unchanged."
        PracticeProblem.INVALID_KEY -> "Check the sample key's characters and length. Use the supplied sample key, not your real recovery key."
        PracticeProblem.KEY_OR_FILE_MISMATCH -> "The key may not match this sample, or the sample may be damaged. Check your noted sample key or start with a new sample."
        PracticeProblem.VERIFICATION_FAILED -> "The complete sample could not be verified. No sample accounts are shown. Start with a new sample."
    }, error = true, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive })
}
