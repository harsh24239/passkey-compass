package com.passkeycompass.data.backup

import android.content.ContentResolver
import android.net.Uri
import java.security.MessageDigest

fun interface BackupDestination {
    fun writeAndVerify(document: String, encryptedBackup: ByteArray, checkCancelled: () -> Unit)
}

/** Writes already-encrypted backup bytes to a user-selected SAF document. */
class BackupDocumentWriter(private val contentResolver: ContentResolver) : BackupDestination {
    override fun writeAndVerify(document: String, encryptedBackup: ByteArray, checkCancelled: () -> Unit) {
        require(encryptedBackup.isNotEmpty() && encryptedBackup.size <= PortableBackupContainer.MAX_FILE_BYTES) {
            "Encrypted backup size is invalid"
        }
        val uri = Uri.parse(document)
        require(uri.scheme == "content") { "Choose a destination through Android's document picker" }
        checkCancelled()
        val output = requireNotNull(contentResolver.openOutputStream(uri, "wt")) {
            "The selected backup destination could not be opened"
        }
        output.use { stream ->
            var position = 0
            while (position < encryptedBackup.size) {
                checkCancelled()
                val count = minOf(8192, encryptedBackup.size - position)
                stream.write(encryptedBackup, position, count)
                position += count
            }
            stream.flush()
        }
        val readBack = BackupDocumentReader(contentResolver).read(document, checkCancelled)
        try {
            check(MessageDigest.isEqual(encryptedBackup, readBack)) { "Saved backup readback did not match" }
        } finally {
            readBack.fill(0)
        }
    }
}
