package com.passkeycompass.core.security.session

import java.util.concurrent.atomic.AtomicBoolean

/**
 * Short-lived access boundary for decrypted vault-key material.
 *
 * This is not a key store and must never be serialized. The key is copied into
 * the session and each operation receives a temporary copy that is cleared in
 * a finally block. Managed-runtime copies cannot be guaranteed to disappear,
 * but this keeps the lifetime explicit and makes lock revocation testable.
 */
class VaultSession private constructor(keyMaterial: ByteArray) : AutoCloseable {
    private val closed = AtomicBoolean(false)
    private val key = keyMaterial.copyOf()

    init {
        require(key.size == KEY_BYTES) { "Vault session key must be 256 bits" }
    }

    val isClosed: Boolean
        get() = closed.get()

    /**
     * Runs one short-lived operation with a temporary key copy.
     *
     * Callers must not retain the supplied array or return it from the block.
     */
    fun <T> withKey(block: (ByteArray) -> T): T {
        check(!closed.get()) { "Vault session is closed" }
        val temporaryKey = synchronized(key) {
            check(!closed.get()) { "Vault session is closed" }
            key.copyOf()
        }
        return try {
            val result = block(temporaryKey)
            check(!closed.get()) { "Vault session is closed" }
            result
        } finally {
            temporaryKey.fill(0)
        }
    }

    /**
     * Serializes a short storage-publication step against lock revocation.
     * Encryption and bulk I/O must happen before this block. Lock can revoke an
     * in-flight operation, but cannot interrupt an already started file move.
     */
    fun <T> commitWhileActive(block: () -> T): T = synchronized(key) {
        check(!closed.get()) { "Vault session is closed" }
        block()
    }

    override fun close() {
        if (closed.compareAndSet(false, true)) {
            synchronized(key) {
                key.fill(0)
            }
        }
    }

    companion object {
        const val KEY_BYTES = 32

        fun open(keyMaterial: ByteArray): VaultSession = VaultSession(keyMaterial)
    }
}
