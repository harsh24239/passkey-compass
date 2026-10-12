package com.passkeycompass.core.security.session

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotSame
import kotlin.test.assertTrue

class VaultSessionTest {
    @Test
    fun `session gives operations a copy of the key material`() {
        val original = ByteArray(VaultSession.KEY_BYTES) { it.toByte() }
        val session = VaultSession.open(original)
        original[0] = 99

        var operationKey: ByteArray? = null
        session.withKey { key ->
            operationKey = key
            key[0] = 77
        }

        assertNotSame(original, operationKey)
        assertEquals(0, operationKey?.get(0))
        session.withKey { key -> assertEquals(0, key[0]) }
        session.close()
    }

    @Test
    fun `closed session rejects further operations`() {
        val session = VaultSession.open(ByteArray(VaultSession.KEY_BYTES))
        assertFalse(session.isClosed)
        session.close()
        session.close()
        assertTrue(session.isClosed)
        assertFailsWith<IllegalStateException> {
            session.withKey { }
        }
    }

    @Test
    fun `session requires a 256 bit key`() {
        assertFailsWith<IllegalArgumentException> {
            VaultSession.open(ByteArray(VaultSession.KEY_BYTES - 1))
        }
        assertFailsWith<IllegalArgumentException> {
            VaultSession.open(ByteArray(VaultSession.KEY_BYTES + 1))
        }
    }
}
