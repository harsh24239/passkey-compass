package com.passkeycompass.ui.recovery

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class RecoveryPicker { CREATE_BACKUP, OPEN_BACKUP }
data class RecoveryPickerRequest(val id: Long, val kind: RecoveryPicker, val filename: String)
data class RecoveryDocumentState(
    val request: RecoveryPickerRequest? = null,
    val restoreOpen: Boolean = false,
    val exportDestination: String? = null,
    val importDocument: String? = null,
    val pickerFailed: Boolean = false,
) {
    override fun toString(): String = "RecoveryDocumentState(request=$request, restoreOpen=$restoreOpen, URIs=<redacted>)"
}

/** Activity-scoped picker handoff. Only non-sensitive URI state survives Activity stop. */
class RecoveryDocumentsViewModel : ViewModel() {
    private val mutableState = MutableStateFlow(RecoveryDocumentState())
    val state = mutableState.asStateFlow()
    private var nextId = 0L
    private var inFlight: RecoveryPickerRequest? = null
    private var discardResult = false

    fun requestExport() = request(RecoveryPicker.CREATE_BACKUP)
    fun requestImport() = request(RecoveryPicker.OPEN_BACKUP)

    private fun request(kind: RecoveryPicker) {
        if (inFlight != null) return
        val timestamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).format(Date())
        val filename = "PasskeyCompass-backup-$timestamp-${UUID.randomUUID().toString().take(8)}.pcbak"
        val request = RecoveryPickerRequest(++nextId, kind, filename)
        inFlight = request
        mutableState.value = RecoveryDocumentState(request = request, restoreOpen = kind == RecoveryPicker.OPEN_BACKUP)
    }

    fun markLaunched(id: Long) {
        if (inFlight?.id == id) mutableState.value = state.value.copy(request = null)
    }

    fun received(kind: RecoveryPicker, document: String?) {
        if (inFlight?.kind != kind) return
        inFlight = null
        if (discardResult) {
            discardResult = false
            return
        }
        mutableState.value = when (kind) {
            RecoveryPicker.CREATE_BACKUP -> RecoveryDocumentState(exportDestination = document)
            RecoveryPicker.OPEN_BACKUP -> RecoveryDocumentState(restoreOpen = document != null, importDocument = document)
        }
    }

    fun launchFailed(id: Long) {
        if (inFlight?.id != id) return
        inFlight = null
        discardResult = false
        mutableState.value = RecoveryDocumentState(pickerFailed = true)
    }

    fun consumeExportDestination(): String? {
        val destination = state.value.exportDestination
        mutableState.value = state.value.copy(exportDestination = null)
        return destination
    }

    fun consumeImportDocument(): String? {
        val document = state.value.importDocument
        mutableState.value = state.value.copy(importDocument = null)
        return document
    }

    fun closeRestore() {
        // Keep a cancelled outstanding picker reserved until its result arrives;
        // a late result must not be mistaken for a newly launched picker.
        if (inFlight != null) discardResult = true
        mutableState.value = RecoveryDocumentState()
    }
}
