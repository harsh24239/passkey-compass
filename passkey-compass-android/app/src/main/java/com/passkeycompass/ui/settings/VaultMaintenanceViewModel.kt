package com.passkeycompass.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.passkeycompass.data.vault.CleanupChangedException
import com.passkeycompass.data.vault.CleanupNotReadyException
import com.passkeycompass.data.vault.CleanupPlan
import com.passkeycompass.data.vault.CleanupResult
import com.passkeycompass.data.vault.VaultCleanup
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MaintenanceUiState(val busy: Boolean = false, val plan: CleanupPlan? = null, val confirmed: Boolean = false, val result: CleanupResult? = null, val message: String? = null)

class VaultMaintenanceViewModel(private val cleanup: VaultCleanup, private val io: CoroutineDispatcher = Dispatchers.IO) : ViewModel() {
    class Factory(private val cleanup: VaultCleanup) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(VaultMaintenanceViewModel::class.java))
            return VaultMaintenanceViewModel(cleanup) as T
        }
    }
    private val mutableState = MutableStateFlow(MaintenanceUiState())
    val state = mutableState.asStateFlow()
    private var job: Job? = null
    private var generation = 0L

    fun review() {
        if (state.value.busy) return
        clear()
        val attempt = generation
        mutableState.value = MaintenanceUiState(busy = true)
        job = viewModelScope.launch {
            try {
                val plan = withContext(io) { cleanup.inspect() }
                if (generation == attempt) mutableState.value = MaintenanceUiState(plan = plan)
            } catch (error: CancellationException) { throw error } catch (error: Exception) {
                if (generation == attempt) mutableState.value = MaintenanceUiState(message = message(error))
            }
        }
    }

    fun confirm(value: Boolean) {
        if (!state.value.busy && state.value.plan != null) mutableState.value = state.value.copy(confirmed = value)
    }

    fun remove() {
        val plan = state.value.plan ?: return
        if (state.value.busy || !state.value.confirmed || !plan.hasRemovableItems) return
        val attempt = generation
        mutableState.value = MaintenanceUiState(busy = true)
        job = viewModelScope.launch {
            try {
                val result = withContext(io) {
                    val context = coroutineContext
                    cleanup.remove(plan) { context.ensureActive() }
                }
                if (generation == attempt) mutableState.value = MaintenanceUiState(result = result)
            } catch (error: CancellationException) { throw error } catch (error: Exception) {
                if (generation == attempt) mutableState.value = MaintenanceUiState(message = message(error))
            }
        }
    }

    fun clear() { generation++; job?.cancel(); job = null; mutableState.value = MaintenanceUiState() }
    override fun onCleared() { clear() }
    private fun message(error: Exception) = when (error) {
        is CleanupNotReadyException -> "Unlock again and confirm a recovery kit covering the current vault before removing old copies."
        is CleanupChangedException -> "The vault or retained-storage inventory changed. Review it again before removing anything."
        else -> "Retained storage could not be checked or removed completely. The active vault is preserved. Review again after checking storage."
    }
}
