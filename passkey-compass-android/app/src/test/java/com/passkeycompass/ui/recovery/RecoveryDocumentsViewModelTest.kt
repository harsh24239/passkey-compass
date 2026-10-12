package com.passkeycompass.ui.recovery

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RecoveryDocumentsViewModelTest {
    @Test
    fun `repeat exports suggest different nonsecret backup names`() {
        val documents = RecoveryDocumentsViewModel()
        documents.requestExport()
        val first = documents.state.value.request!!.filename
        documents.received(RecoveryPicker.CREATE_BACKUP, null)
        documents.requestExport()
        val second = documents.state.value.request!!.filename
        assertTrue(first.startsWith("PasskeyCompass-backup-") && first.endsWith(".pcbak"))
        assertFalse(first == second)
    }
    @Test
    fun `export handoff is one shot and contains only destination state`() {
        val documents = RecoveryDocumentsViewModel()
        documents.requestExport()
        val id = documents.state.value.request!!.id
        documents.markLaunched(id)
        assertNull(documents.state.value.request)
        documents.received(RecoveryPicker.CREATE_BACKUP, "content://synthetic/export")
        assertEquals("content://synthetic/export", documents.consumeExportDestination())
        assertNull(documents.consumeExportDestination())
        assertFalse(documents.state.value.restoreOpen)
    }

    @Test
    fun `import result remains available outside the revoked auth graph`() {
        val documents = RecoveryDocumentsViewModel()
        documents.requestImport()
        documents.markLaunched(documents.state.value.request!!.id)
        // No dependency on an auth route or local session: a stopped/recreated
        // authenticated graph cannot own or lose this result.
        documents.received(RecoveryPicker.OPEN_BACKUP, "content://synthetic/import")
        assertTrue(documents.state.value.restoreOpen)
        assertEquals("content://synthetic/import", documents.consumeImportDocument())
        assertNull(documents.consumeImportDocument())
    }

    @Test
    fun `cancelled or late picker results cannot start verification`() {
        val documents = RecoveryDocumentsViewModel()
        documents.requestImport()
        documents.closeRestore()
        documents.requestImport() // Must not overlap the outstanding picker.
        assertNull(documents.state.value.request)
        documents.received(RecoveryPicker.OPEN_BACKUP, "content://synthetic/late")
        assertFalse(documents.state.value.restoreOpen)
        assertNull(documents.consumeImportDocument())
        documents.requestImport()
        documents.received(RecoveryPicker.OPEN_BACKUP, null)
        assertFalse(documents.state.value.restoreOpen)
    }

    @Test
    fun `wrong result kind cannot consume a pending request and launcher failure is recoverable`() {
        val documents = RecoveryDocumentsViewModel()
        documents.requestImport()
        val id = documents.state.value.request!!.id
        documents.received(RecoveryPicker.CREATE_BACKUP, "content://synthetic/wrong-kind")
        assertEquals(id, documents.state.value.request!!.id)
        documents.closeRestore()
        documents.launchFailed(id)
        assertTrue(documents.state.value.pickerFailed)
        documents.requestImport()
        documents.received(RecoveryPicker.OPEN_BACKUP, "content://synthetic/retry")
        assertTrue(documents.state.value.restoreOpen)
        assertEquals("content://synthetic/retry", documents.consumeImportDocument())
    }
}
