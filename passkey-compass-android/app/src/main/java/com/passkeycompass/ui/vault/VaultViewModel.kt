package com.passkeycompass.ui.vault

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.passkeycompass.domain.vault.VaultEntrySummary
import com.passkeycompass.domain.vault.VaultRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VaultUiState(
    val query: String = "",
    val summaries: List<VaultEntrySummary> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

/**
 * Session-scoped view model for non-sensitive vault list projections.
 * Passwords and notes are never loaded for the list screen.
 */
class VaultViewModel(private val repository: VaultRepository) : ViewModel() {
    class Factory(private val repository: VaultRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(VaultViewModel::class.java))
            return VaultViewModel(repository) as T
        }
    }

    private val mutableState = MutableStateFlow(VaultUiState())
    val state = mutableState.asStateFlow()
    private var loadJob: Job? = null

    init {
        loadSummaries("")
    }

    fun setQuery(query: String) {
        mutableState.update { it.copy(query = query) }
        loadSummaries(query)
    }

    fun refresh() {
        loadSummaries(state.value.query)
    }

    private fun loadSummaries(query: String) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch(Dispatchers.IO) {
            mutableState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val summaries = repository.listSummaries(query)
                mutableState.update { current ->
                    current.copy(summaries = summaries, isLoading = false, errorMessage = null)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                mutableState.update {
                    it.copy(
                        summaries = emptyList(),
                        isLoading = false,
                        errorMessage = "The encrypted vault could not be read. No account data was changed.",
                    )
                }
            }
        }
    }

    override fun onCleared() {
        loadJob?.cancel()
    }
}
