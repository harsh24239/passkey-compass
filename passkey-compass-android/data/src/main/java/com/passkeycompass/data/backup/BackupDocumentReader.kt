package com.passkeycompass.data.backup

import android.content.ContentResolver
import android.net.Uri

fun interface BackupSource {
    fun read(document: String, checkCancelled: () -> Unit): ByteArray
}

/**
 * Bounded reader for untrusted SAF documents. The filename, provider, and
 * reported length are not trusted; content is capped before parsing.
 */
class BackupDocumentReader(private val contentResolver: ContentResolver) : BackupSource {
    override fun read(document: String, checkCancelled: () -> Unit): ByteArray {
        val uri = Uri.parse(document)
        require(uri.scheme == "content") { "Select a backup through Android's document picker" }
        checkCancelled()
        val input = requireNotNull(contentResolver.openInputStream(uri)) {
            "The selected backup file could not be opened"
        }
        input.use { stream ->
            return BoundedBackupInput.read(stream, checkCancelled)
        }
    }

}
