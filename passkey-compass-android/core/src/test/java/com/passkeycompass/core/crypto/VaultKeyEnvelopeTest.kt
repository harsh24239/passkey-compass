package com.passkeycompass.core.crypto

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith

class VaultKeyEnvelopeTest {
    private val key = ByteArray(VaultKeyEnvelope.KEY_BYTES) { (it + 1).toByte() }

    @Test
    fun `round trip preserves the vault key`() {
        assertContentEquals(key, VaultKeyEnvelope.decode(VaultKeyEnvelope.encode(key)))
    }

    @Test
    fun `invalid size magic and version are rejected`() {
        assertFailsWith<IllegalArgumentException> {
            VaultKeyEnvelope.decode(ByteArray(VaultKeyEnvelope.ENCODED_BYTES - 1))
        }
        assertFailsWith<IllegalArgumentException> {
            VaultKeyEnvelope.decode(VaultKeyEnvelope.encode(key).also { it[0] = 0 })
        }
        assertFailsWith<IllegalArgumentException> {
            VaultKeyEnvelope.decode(VaultKeyEnvelope.encode(key).also { it[4] = 2 })
        }
    }

    @Test
    fun `encode copies caller key`() {
        val encoded = VaultKeyEnvelope.encode(key)
        key.fill(0)

        assertContentEquals(
            ByteArray(VaultKeyEnvelope.KEY_BYTES) { (it + 1).toByte() },
            VaultKeyEnvelope.decode(encoded),
        )
    }
}
