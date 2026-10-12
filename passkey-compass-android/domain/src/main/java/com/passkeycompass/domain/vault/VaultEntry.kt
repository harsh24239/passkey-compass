package com.passkeycompass.domain.vault

import java.security.SecureRandom

/** Opaque logical identifier for a vault entry, generated with CSPRNG material. */
@JvmInline
value class VaultEntryId(val value: String) {
    init {
        require(value.isNotBlank()) { "Vault entry id must not be blank" }
        require(value.length <= MAX_ID_LENGTH) { "Vault entry id is too long" }
    }

    companion object {
        const val MAX_ID_LENGTH = 128
        private val random = SecureRandom()
        private val hex = "0123456789abcdef".toCharArray()

        /** Generates an opaque identifier without relying on a predictable counter. */
        fun random(): VaultEntryId {
            val bytes = ByteArray(16).also(random::nextBytes)
            return VaultEntryId(buildString(bytes.size * 2) {
                bytes.forEach { byte ->
                    val unsigned = byte.toInt() and 0xff
                    append(hex[unsigned ushr 4])
                    append(hex[unsigned and 0x0f])
                }
            })
        }
    }
}

/**
 * A decrypted entry that may exist only inside an authorized vault session.
 *
 * This model is intentionally not a persistence format. The data layer must
 * encrypt it before writing and must not log, serialize into navigation state,
 * or place it in Android saved state.
 */
data class VaultEntry(
    val id: VaultEntryId,
    val title: String,
    val username: String,
    val password: String,
    val notes: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
) {
    override fun toString(): String =
        "VaultEntry(id=$id, title=<redacted>, username=<redacted>, password=<redacted>, notes=<redacted>, createdAtEpochMillis=$createdAtEpochMillis, updatedAtEpochMillis=$updatedAtEpochMillis)"
}

/** A non-secret projection suitable for list/search screens after unlock. */
data class VaultEntrySummary(
    val id: VaultEntryId,
    val title: String,
    val username: String,
    val updatedAtEpochMillis: Long,
)
