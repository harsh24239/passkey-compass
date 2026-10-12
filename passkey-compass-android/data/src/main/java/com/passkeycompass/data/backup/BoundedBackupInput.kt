package com.passkeycompass.data.backup

import java.io.ByteArrayOutputStream
import java.io.InputStream

class BackupInputTooLargeException : IllegalArgumentException("Backup file exceeds the supported size")

/** Caps actual bytes read, including a growing stream or an inaccurate provider length. */
object BoundedBackupInput {
    fun read(input: InputStream, checkCancelled: () -> Unit = {}): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        try {
            while (true) {
                checkCancelled()
                val count = input.read(buffer, 0, minOf(buffer.size, PortableBackupContainer.MAX_FILE_BYTES - output.size() + 1))
                if (count < 0) break
                if (count == 0) {
                    val next = input.read()
                    if (next < 0) break
                    if (output.size() == PortableBackupContainer.MAX_FILE_BYTES) throw BackupInputTooLargeException()
                    output.write(next)
                } else {
                    if (count > PortableBackupContainer.MAX_FILE_BYTES - output.size()) throw BackupInputTooLargeException()
                    output.write(buffer, 0, count)
                }
            }
            checkCancelled()
            return output.toByteArray()
        } finally {
            buffer.fill(0)
        }
    }
}
