package com.passkeycompass.data

import android.content.ContentProvider
import android.content.ContentResolver
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.passkeycompass.data.backup.BackupDocumentReader
import com.passkeycompass.data.backup.BackupDocumentWriter
import com.passkeycompass.data.backup.PortableBackupContainer
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileNotFoundException
import java.util.UUID
import java.util.concurrent.CancellationException

/** Real ContentResolver/descriptor adapters, with an in-process synthetic provider. */
@RunWith(AndroidJUnit4::class)
class BackupDocumentsInstrumentedTest {
    @Test fun writeTruncatesAndReadsBackThroughContentResolver() = withProvider { provider, resolver ->
        provider.file.writeBytes(ByteArray(100) { 8 })
        val encrypted = ByteArray(31) { it.toByte() }
        BackupDocumentWriter(resolver).writeAndVerify(DOCUMENT, encrypted) {}
        assertEquals(listOf("wt", "r"), provider.modes)
        assertArrayEquals(encrypted, provider.file.readBytes())
        assertArrayEquals(encrypted, BackupDocumentReader(resolver).read(DOCUMENT) {})
    }

    @Test fun deniedProviderAndNonContentUrisDoNotReturnBytes() = withProvider { provider, resolver ->
        provider.denied = true
        expectFailure<FileNotFoundException> { BackupDocumentReader(resolver).read(DOCUMENT) {} }
        expectFailure<FileNotFoundException> { BackupDocumentWriter(resolver).writeAndVerify(DOCUMENT, byteArrayOf(1)) {} }
        val opened = provider.modes.size
        expectFailure<IllegalArgumentException> { BackupDocumentReader(resolver).read("file:///synthetic.pcbak") {} }
        assertEquals(opened, provider.modes.size)
    }

    @Test fun changedReadbackCannotCompleteTheWrite() = withProvider { provider, resolver ->
        provider.changedReadback = true
        expectFailure<IllegalStateException> { BackupDocumentWriter(resolver).writeAndVerify(DOCUMENT, byteArrayOf(1, 2, 3)) {} }
    }

    @Test fun cancellationBeforeProviderAccessDoesNotOpenADocument() = withProvider { provider, resolver ->
        expectFailure<CancellationException> { BackupDocumentWriter(resolver).writeAndVerify(DOCUMENT, byteArrayOf(1)) { throw CancellationException() } }
        expectFailure<CancellationException> { BackupDocumentReader(resolver).read(DOCUMENT) { throw CancellationException() } }
        assertTrue(provider.modes.isEmpty())
    }

    @Test fun invalidBackupSizeDoesNotOpenTheSelectedProvider() = withProvider { provider, resolver ->
        expectFailure<IllegalArgumentException> {
            BackupDocumentWriter(resolver).writeAndVerify(DOCUMENT, ByteArray(PortableBackupContainer.MAX_FILE_BYTES + 1)) {}
        }
        expectFailure<IllegalArgumentException> {
            BackupDocumentWriter(resolver).writeAndVerify(DOCUMENT, ByteArray(0)) {}
        }
        assertTrue(provider.modes.isEmpty())
    }

    private fun withProvider(block: (SyntheticProvider, ContentResolver) -> Unit) {
        val directory = File(InstrumentationRegistry.getInstrumentation().targetContext.noBackupFilesDir, "documents-test-${UUID.randomUUID()}")
        check(directory.mkdir())
        try {
            val provider = SyntheticProvider(directory)
            block(provider, ContentResolver.wrap(provider))
        } finally { directory.deleteRecursively() }
    }

    private inline fun <reified T : Throwable> expectFailure(block: () -> Unit) {
        try { block(); fail("Expected ${T::class.java.simpleName}") }
        catch (error: Throwable) { if (error !is T) throw error }
    }

    private class SyntheticProvider(directory: File) : ContentProvider() {
        val file = File(directory, "encrypted-synthetic.pcbak")
        private val changed = File(directory, "changed.pcbak").apply { writeBytes(byteArrayOf(7)) }
        val modes = mutableListOf<String>()
        var denied = false
        var changedReadback = false
        override fun onCreate() = true
        override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
            modes += mode
            if (denied) throw FileNotFoundException("Synthetic denied provider")
            return ParcelFileDescriptor.open(if (mode == "r" && changedReadback) changed else file, ParcelFileDescriptor.parseMode(mode))
        }
        override fun getType(uri: Uri) = "application/octet-stream"
        override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null
        override fun insert(uri: Uri, values: ContentValues?): Uri? = null
        override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) = 0
        override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) = 0
    }

    private companion object { const val DOCUMENT = "content://synthetic-passkey-compass/backup" }
}
