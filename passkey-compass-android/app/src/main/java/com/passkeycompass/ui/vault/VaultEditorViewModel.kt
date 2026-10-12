package com.passkeycompass.ui.vault

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.passkeycompass.domain.passwordgenerator.PasswordGenerator
import com.passkeycompass.domain.passwordgenerator.PasswordGeneratorOptions
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryDraft
import com.passkeycompass.domain.vault.VaultEntryField
import com.passkeycompass.domain.vault.VaultEntryId
import com.passkeycompass.domain.vault.VaultEntryValidationIssue
import com.passkeycompass.domain.vault.VaultEntryValidationResult
import com.passkeycompass.domain.vault.VaultEntryValidator
import com.passkeycompass.domain.vault.VaultRepository
import com.passkeycompass.data.vault.VaultWriteUncertainException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class VaultEditorMode { NONE, NEW, DETAIL, EDIT }

data class VaultEditorUiState(
    val mode: VaultEditorMode = VaultEditorMode.NONE,
    val id: VaultEntryId? = null,
    val title: String = "",
    val username: String = "",
    val password: String = "",
    val notes: String = "",
    val createdAtEpochMillis: Long? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<VaultEntryField, VaultEntryValidationIssue> = emptyMap(),
) {
    // Sensitive values must never appear in diagnostics or accidental logs.
    override fun toString(): String =
        "VaultEditorUiState(mode=$mode, id=$id, title=<redacted>, username=<redacted>, password=<redacted>, notes=<redacted>, createdAtEpochMillis=$createdAtEpochMillis, isLoading=$isLoading, isSaving=$isSaving, errorMessage=$errorMessage, fieldErrors=$fieldErrors)"
}

/**
 * Owns sensitive editor/detail state only while the authenticated vault graph
 * exists. It never uses SavedStateHandle and never puts a password in a route.
 */
class VaultEditorViewModel(private val repository: VaultRepository, private val io: CoroutineDispatcher = Dispatchers.IO) : ViewModel() {
    class Factory(private val repository: VaultRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(VaultEditorViewModel::class.java))
            return VaultEditorViewModel(repository) as T
        }
    }

    private val mutableState = MutableStateFlow(VaultEditorUiState())
    val state = mutableState.asStateFlow()
    private val passwordGenerator = PasswordGenerator()
    private var operationJob: Job? = null

    fun beginNew() {
        cancelOperation()
        mutableState.value = VaultEditorUiState(mode = VaultEditorMode.NEW)
    }

    fun beginDetail(id: VaultEntryId) {
        cancelOperation()
        mutableState.value = VaultEditorUiState(mode = VaultEditorMode.DETAIL, id = id, isLoading = true)
        operationJob = viewModelScope.launch {
            try {
                val entry = withContext(io) { repository.get(id) }
                if (entry == null) {
                    mutableState.value = VaultEditorUiState(
                        mode = VaultEditorMode.DETAIL,
                        id = id,
                        errorMessage = "This account is no longer available.",
                    )
                } else {
                    mutableState.value = entry.toUiState(VaultEditorMode.DETAIL)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                mutableState.value = VaultEditorUiState(
                    mode = VaultEditorMode.DETAIL,
                    id = id,
                    errorMessage = "The encrypted account could not be opened. No data was changed.",
                )
            }
        }
    }

    fun beginEdit() {
        if (state.value.mode == VaultEditorMode.DETAIL && state.value.id != null) {
            mutableState.update { it.copy(mode = VaultEditorMode.EDIT, errorMessage = null) }
        }
    }

    fun setTitle(value: String) = mutableState.update { it.copy(title = value, fieldErrors = it.fieldErrors - VaultEntryField.TITLE) }

    fun setUsername(value: String) = mutableState.update { it.copy(username = value, fieldErrors = it.fieldErrors - VaultEntryField.USERNAME) }

    fun setPassword(value: String) = mutableState.update { it.copy(password = value, fieldErrors = it.fieldErrors - VaultEntryField.PASSWORD) }

    fun setNotes(value: String) = mutableState.update { it.copy(notes = value, fieldErrors = it.fieldErrors - VaultEntryField.NOTES) }

    fun generatePassword(options: PasswordGeneratorOptions = PasswordGeneratorOptions()) {
        setPassword(passwordGenerator.generate(options))
    }

    fun save(onSaved: () -> Unit) {
        val current = state.value
        if (current.mode !in setOf(VaultEditorMode.NEW, VaultEditorMode.EDIT) || current.isSaving) return
        val validation = VaultEntryValidator.validate(
            VaultEntryDraft(
                title = current.title,
                username = current.username,
                password = current.password,
                notes = current.notes,
            ),
        )
        val draft = when (validation) {
            is VaultEntryValidationResult.Invalid -> {
                mutableState.update {
                    it.copy(fieldErrors = validation.errors.associate { error -> error.field to error.issue })
                }
                return
            }
            is VaultEntryValidationResult.Valid -> validation.draft
        }

        val now = System.currentTimeMillis()
        val id = current.id ?: VaultEntryId.random()
        val createdAt = current.createdAtEpochMillis ?: now
        val entry = VaultEntry(
            id = id,
            title = draft.title,
            username = draft.username,
            password = draft.password,
            notes = draft.notes,
            createdAtEpochMillis = createdAt,
            updatedAtEpochMillis = maxOf(now, createdAt),
        )
        mutableState.update { it.copy(isSaving = true, errorMessage = null) }
        operationJob?.cancel()
        operationJob = viewModelScope.launch {
            try {
                withContext(io) { repository.save(entry) }
                mutableState.update { it.copy(isSaving = false) }
                onSaved()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.update {
                    it.copy(isSaving = false, errorMessage = writeFailureMessage(error, "save"))
                }
            }
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val id = state.value.id ?: return
        if (state.value.isSaving) return
        mutableState.update { it.copy(isSaving = true, errorMessage = null) }
        operationJob?.cancel()
        operationJob = viewModelScope.launch {
            try {
                withContext(io) { repository.delete(id) }
                mutableState.update { it.copy(isSaving = false) }
                onDeleted()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.update {
                    it.copy(isSaving = false, errorMessage = writeFailureMessage(error, "deletion"))
                }
            }
        }
    }

    /** Clears the editor/detail state when leaving the sensitive workspace. */
    fun clear() {
        cancelOperation()
        mutableState.value = VaultEditorUiState()
    }

    private fun cancelOperation() {
        operationJob?.cancel()
        operationJob = null
    }

    private fun writeFailureMessage(error: Exception, action: String): String =
        if (error is VaultWriteUncertainException) {
            "The account $action may have completed, but storage durability could not be confirmed. Lock and unlock, then check the account before retrying."
        } else {
            "The account $action could not be confirmed. Lock and unlock to check the saved vault before retrying."
        }

    override fun onCleared() {
        clear()
    }

    private fun VaultEntry.toUiState(mode: VaultEditorMode) = VaultEditorUiState(
        mode = mode,
        id = id,
        title = title,
        username = username,
        password = password,
        notes = notes,
        createdAtEpochMillis = createdAtEpochMillis,
    )
}
