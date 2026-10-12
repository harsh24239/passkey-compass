package com.passkeycompass.verification

import android.content.Context
import android.database.Cursor
import android.database.MatrixCursor
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract.Document
import android.provider.DocumentsContract.Root
import android.provider.DocumentsProvider
import java.io.File
import java.util.UUID

/** Real SAF provider, present only in the testOnly APK; its files contain synthetic ciphertext. */
class VerificationDocumentsProvider : DocumentsProvider() {
    override fun onCreate(): Boolean { VerificationActivity.requireVerificationPackage(checkNotNull(context)); return true }

    override fun queryRoots(projection: Array<out String>?): Cursor = MatrixCursor(projection ?: ROOT_COLUMNS).apply {
        val row = newRow()
        for (column in columnNames) row.add(when (column) {
            Root.COLUMN_ROOT_ID -> ROOT_ID
            Root.COLUMN_DOCUMENT_ID -> ROOT_ID
            Root.COLUMN_TITLE -> ROOT_TITLE
            Root.COLUMN_SUMMARY -> "Isolated encrypted verification files"
            Root.COLUMN_FLAGS -> Root.FLAG_SUPPORTS_CREATE or Root.FLAG_SUPPORTS_IS_CHILD
            Root.COLUMN_MIME_TYPES -> "application/octet-stream"
            Root.COLUMN_AVAILABLE_BYTES -> directory(checkNotNull(context)).usableSpace
            else -> null
        })
    }

    override fun queryDocument(documentId: String, projection: Array<out String>?): Cursor =
        MatrixCursor(projection ?: DOCUMENT_COLUMNS).apply { addDocument(this, documentId) }

    override fun queryChildDocuments(parentDocumentId: String, projection: Array<out String>?, sortOrder: String?): Cursor {
        require(parentDocumentId == ROOT_ID)
        return MatrixCursor(projection ?: DOCUMENT_COLUMNS).apply {
            directory(checkNotNull(context)).listFiles().orEmpty().filter { VALID_ID.matches(it.name) }.take(30)
                .sortedBy { it.name }.forEach { addDocument(this, it.name) }
        }
    }

    override fun createDocument(parentDocumentId: String, mimeType: String, displayName: String): String {
        require(parentDocumentId == ROOT_ID && mimeType == "application/octet-stream")
        val id = UUID.randomUUID().toString().replace("-", "") + ".pcbak"
        check(file(id).createNewFile())
        names().edit().putString(id, displayName.take(160)).commit()
        return id
    }

    override fun openDocument(documentId: String, mode: String, signal: CancellationSignal?): ParcelFileDescriptor {
        signal?.throwIfCanceled()
        val preferences = names()
        val counter = if ('w' in mode) "writes" else "reads"
        preferences.edit().putInt(counter, preferences.getInt(counter, 0) + 1).commit()
        return ParcelFileDescriptor.open(file(documentId), ParcelFileDescriptor.parseMode(mode))
    }

    override fun deleteDocument(documentId: String) { check(file(documentId).delete()); names().edit().remove(documentId).commit() }
    override fun isChildDocument(parentDocumentId: String, documentId: String): Boolean = parentDocumentId == ROOT_ID && VALID_ID.matches(documentId)

    private fun addDocument(cursor: MatrixCursor, id: String) {
        val root = id == ROOT_ID
        val file = if (root) directory(checkNotNull(context)) else file(id)
        val row = cursor.newRow()
        for (column in cursor.columnNames) row.add(when (column) {
            Document.COLUMN_DOCUMENT_ID -> id
            Document.COLUMN_DISPLAY_NAME -> if (root) ROOT_TITLE else names().getString(id, "Verification.pcbak")
            Document.COLUMN_MIME_TYPE -> if (root) Document.MIME_TYPE_DIR else "application/octet-stream"
            Document.COLUMN_FLAGS -> if (root) Document.FLAG_DIR_SUPPORTS_CREATE else Document.FLAG_SUPPORTS_WRITE or Document.FLAG_SUPPORTS_DELETE
            Document.COLUMN_SIZE -> if (root) 0L else file.length()
            Document.COLUMN_LAST_MODIFIED -> file.lastModified()
            else -> null
        })
    }

    private fun file(id: String): File { require(VALID_ID.matches(id)); return directory(checkNotNull(context)).resolve(id) }
    private fun names() = checkNotNull(context).getSharedPreferences("verification_documents", Context.MODE_PRIVATE)

    companion object {
        const val ROOT_TITLE = "Compass test files"
        private const val ROOT_ID = "verification-root"
        private val VALID_ID = Regex("[0-9a-f]{32}\\.pcbak")
        private val ROOT_COLUMNS = arrayOf(Root.COLUMN_ROOT_ID, Root.COLUMN_DOCUMENT_ID, Root.COLUMN_TITLE, Root.COLUMN_SUMMARY, Root.COLUMN_FLAGS, Root.COLUMN_MIME_TYPES, Root.COLUMN_AVAILABLE_BYTES)
        private val DOCUMENT_COLUMNS = arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_MIME_TYPE, Document.COLUMN_FLAGS, Document.COLUMN_SIZE, Document.COLUMN_LAST_MODIFIED)

        fun directory(context: Context): File {
            VerificationActivity.requireVerificationPackage(context)
            return context.noBackupFilesDir.resolve("verification-documents").apply { check(isDirectory || mkdir()) }
        }
    }
}
