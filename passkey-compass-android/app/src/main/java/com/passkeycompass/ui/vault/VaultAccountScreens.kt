package com.passkeycompass.ui.vault

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.passkeycompass.domain.passwordgenerator.PasswordGeneratorOptions
import com.passkeycompass.domain.vault.VaultEntryField
import com.passkeycompass.domain.vault.VaultEntryValidationIssue
import com.passkeycompass.ui.components.CompassIconTile
import com.passkeycompass.ui.components.CompassNote
import com.passkeycompass.ui.components.CompassOutlineButton
import com.passkeycompass.ui.components.CompassPrimaryButton
import com.passkeycompass.ui.theme.CompassMuted
import kotlin.math.roundToInt

@Composable
fun AccountDetailScreen(
    viewModel: VaultEditorViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleted: () -> Unit,
    onCopyPassword: (String) -> Boolean,
) {
    val state by viewModel.state.collectAsState()
    var showPassword by remember { mutableStateOf(false) }
    var passwordCopied by remember { mutableStateOf(false) }
    var passwordCopyFailed by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null)
            Text("Back", modifier = Modifier.padding(start = 8.dp))
        }
        if (state.isLoading) {
            Text("Opening encrypted account…", style = MaterialTheme.typography.bodyLarge, color = CompassMuted)
        } else if (state.errorMessage != null) {
            CompassNote(text = checkNotNull(state.errorMessage), title = "Account unavailable", error = true)
        } else {
            CompassIconTile(icon = Icons.Outlined.Key, large = true, contentDescription = "Account")
            Text(state.title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
            if (state.username.isNotEmpty()) {
                ReadOnlyField(label = "Username", value = state.username)
            }
            OutlinedTextField(
                value = state.password,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Password") },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (showPassword) "Hide password" else "Show password",
                        )
                    }
                },
            )
            CompassOutlineButton(
                text = if (passwordCopied) "Password copied" else "Copy password",
                icon = Icons.Outlined.ContentCopy,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    passwordCopied = onCopyPassword(state.password)
                    passwordCopyFailed = !passwordCopied
                },
            )
            if (passwordCopyFailed) {
                CompassNote(
                    "Android did not confirm the clipboard write. Try copying again.",
                    title = "Password copy not confirmed",
                    warning = true,
                )
            }
            if (passwordCopied) {
                Text(
                    "The clipboard will be cleared when possible. Other apps may already have read copied content.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CompassMuted,
                )
            }
            if (state.notes.isNotEmpty()) {
                ReadOnlyField(label = "Notes", value = state.notes, minLines = 4)
            }
            CompassNote(
                text = "This account is stored in the encrypted local vault. Copy a password only when you need it; copied content is cleared when possible.",
            )
            CompassPrimaryButton(
                text = "Edit account",
                icon = Icons.Outlined.Edit,
                modifier = Modifier.fillMaxWidth(),
                onClick = onEdit,
            )
            CompassOutlineButton(
                text = "Delete account",
                icon = Icons.Outlined.Delete,
                modifier = Modifier.fillMaxWidth(),
                onClick = { confirmDelete = true },
            )
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { if (!state.isSaving) confirmDelete = false },
            title = { Text("Delete this account?") },
            text = { Text("This permanently removes the account from this phone's encrypted vault. It will not change any backup already saved elsewhere.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        viewModel.delete(onDeleted)
                    },
                    enabled = !state.isSaving,
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }, enabled = !state.isSaving) { Text("Cancel") }
            },
        )
    }
}

@Composable
fun AccountEditorScreen(
    viewModel: VaultEditorViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    var showPassword by remember { mutableStateOf(false) }
    var showGenerator by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TextButton(onClick = onBack, enabled = !state.isSaving, modifier = Modifier.heightIn(min = 48.dp)) {
            Icon(Icons.Outlined.Close, contentDescription = null)
            Text("Cancel", modifier = Modifier.padding(start = 8.dp))
        }
        Text(
            if (state.mode == VaultEditorMode.NEW) "Add account" else "Edit account",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            "Stored only in your encrypted vault on this phone.",
            style = MaterialTheme.typography.bodyLarge,
            color = CompassMuted,
        )
        EditorField(
            value = state.title,
            onValueChange = viewModel::setTitle,
            label = "Site or account name",
            error = state.fieldErrors[VaultEntryField.TITLE].message(),
            enabled = !state.isSaving,
        )
        EditorField(
            value = state.username,
            onValueChange = viewModel::setUsername,
            label = "Username or email",
            error = state.fieldErrors[VaultEntryField.USERNAME].message(),
            enabled = !state.isSaving,
            keyboardType = KeyboardType.Email,
        )
        OutlinedTextField(
            value = state.password,
            onValueChange = viewModel::setPassword,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isSaving,
            singleLine = true,
            label = { Text("Password") },
            isError = state.fieldErrors.containsKey(VaultEntryField.PASSWORD),
            supportingText = state.fieldErrors[VaultEntryField.PASSWORD]?.message()?.let { message -> { Text(message) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }, enabled = !state.isSaving) {
                    Icon(
                        imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (showPassword) "Hide password" else "Show password",
                    )
                }
            },
        )
        CompassOutlineButton(
            text = "Generate secure password",
            icon = Icons.Outlined.Key,
            modifier = Modifier.fillMaxWidth(),
            onClick = { showGenerator = true },
        )
        EditorField(
            value = state.notes,
            onValueChange = viewModel::setNotes,
            label = "Notes (optional)",
            error = state.fieldErrors[VaultEntryField.NOTES].message(),
            enabled = !state.isSaving,
            minLines = 4,
        )
        if (state.errorMessage != null) {
            CompassNote(text = checkNotNull(state.errorMessage), error = true)
        }
        CompassPrimaryButton(
            text = if (state.isSaving) "Saving…" else "Save account",
            icon = Icons.Outlined.Check,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isSaving,
            onClick = { viewModel.save(onSaved) },
        )
        CompassNote(text = "Passwords are handled only inside this unlocked session. They are not written to navigation or saved UI state.")
    }

    if (showGenerator) {
        PasswordGeneratorDialog(
            onDismiss = { showGenerator = false },
            onGenerate = { options ->
                viewModel.generatePassword(options)
                showGenerator = false
            },
        )
    }
}

@Composable
private fun ReadOnlyField(label: String, value: String, minLines: Int = 1) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        minLines = minLines,
    )
}

@Composable
private fun EditorField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    enabled: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { message -> { Text(message) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        minLines = minLines,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PasswordGeneratorDialog(
    onDismiss: () -> Unit,
    onGenerate: (PasswordGeneratorOptions) -> Unit,
) {
    var length by remember { mutableFloatStateOf(20f) }
    var lowercase by remember { mutableStateOf(true) }
    var uppercase by remember { mutableStateOf(true) }
    var digits by remember { mutableStateOf(true) }
    var symbols by remember { mutableStateOf(true) }
    val enabledGroups = listOf(lowercase, uppercase, digits, symbols).count { it }
    val canGenerate = enabledGroups > 0 && length.roundToInt() >= enabledGroups

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { paneTitle = "Password generator" },
        text = {
            // Keep the heading in the scrollable area: a fixed two-line title at
            // 2x text can otherwise leave no usable space for options in landscape.
            Column(
                modifier = Modifier.widthIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    "Password generator",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() },
                )
                Text("Length: ${length.roundToInt()}", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = length,
                    onValueChange = { length = it },
                    valueRange = 8f..32f,
                    steps = 23,
                    modifier = Modifier.semantics { contentDescription = "Password length" },
                )
                GeneratorOption("Lowercase letters", lowercase) { lowercase = it }
                GeneratorOption("Uppercase letters", uppercase) { uppercase = it }
                GeneratorOption("Numbers", digits) { digits = it }
                GeneratorOption("Symbols", symbols) { symbols = it }
                if (!canGenerate) {
                    Text("Enable at least one group.", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onGenerate(
                        PasswordGeneratorOptions(
                            length = length.roundToInt(),
                            includeLowercase = lowercase,
                            includeUppercase = uppercase,
                            includeDigits = digits,
                            includeSymbols = symbols,
                        ),
                    )
                },
                enabled = canGenerate,
            ) { Text("Use password") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun GeneratorOption(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

private fun VaultEntryValidationIssue?.message(): String? = when (this) {
    VaultEntryValidationIssue.REQUIRED -> "Required"
    VaultEntryValidationIssue.TOO_LONG -> "This field is too long"
    VaultEntryValidationIssue.INVALID_CONTROL_CHARACTER -> "Contains an unsupported control character"
    null -> null
}
