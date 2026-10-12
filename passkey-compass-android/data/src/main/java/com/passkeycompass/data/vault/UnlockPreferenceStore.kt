package com.passkeycompass.data.vault

import com.passkeycompass.domain.UnlockMethod
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.StandardCopyOption
import java.util.UUID

/** Non-secret prompt metadata only. It never authorizes a session or changes a key policy. */
class UnlockPreferenceStore(private val directorySync: DirectorySync = DirectorySync.Android) {
    fun read(binding: VaultBinding): UnlockMethod = try {
        val file = binding.directory.resolve(FILE_NAME)
        if (!file.isFile || Files.isSymbolicLink(file.toPath())) UnlockMethod.BIOMETRIC
        else file.inputStream().use { input ->
            val encoded = ByteArray(6)
            var position = 0
            while (position < encoded.size) {
                val next = input.read()
                require(next >= 0)
                encoded[position++] = next.toByte()
            }
            require(input.read() == -1 && encoded.copyOfRange(0, 5).contentEquals(HEADER))
            when (encoded[5].toInt()) {
                1 -> UnlockMethod.BIOMETRIC
                2 -> UnlockMethod.DEVICE_CREDENTIAL
                else -> error("Unsupported prompt preference")
            }
        }
    } catch (_: Exception) { UnlockMethod.BIOMETRIC }

    /** Caller must order this non-secret write against authorization and selection changes. */
    internal fun write(binding: VaultBinding, method: UnlockMethod) {
        val directory = binding.directory
        require(directory.isDirectory && !Files.isSymbolicLink(directory.toPath()))
        val file = directory.resolve(FILE_NAME)
        require(!Files.isSymbolicLink(file.toPath()))
        val temporary = File(directory, ".$FILE_NAME.${UUID.randomUUID()}.tmp")
        try {
            Files.createFile(temporary.toPath())
            FileOutputStream(temporary).use { output ->
                output.write(encode(method))
                output.fd.sync()
            }
            Files.move(temporary.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            // A failure here is not reported as remembered; the new value may already be visible.
            directorySync.sync(directory)
        } finally { runCatching { temporary.delete() } }
    }

    companion object {
        const val FILE_NAME = "unlock-preference.v1"
        private val HEADER = byteArrayOf(0x50, 0x43, 0x55, 0x50, 1) // PCUP v1
        internal fun encode(method: UnlockMethod) = HEADER + byteArrayOf(if (method == UnlockMethod.BIOMETRIC) 1 else 2)
    }
}
