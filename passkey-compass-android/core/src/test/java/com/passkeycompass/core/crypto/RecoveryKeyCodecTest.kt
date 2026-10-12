package com.passkeycompass.core.crypto

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RecoveryKeyCodecTest {
    @Test
    fun `generated key round trips and is human readable`() {
        val material = RecoveryKeyCodec.generate()
        try {
            assertEquals(RecoveryKeyCodec.DISPLAY_LENGTH, material.display.length)
            assertTrue(material.display.contains('-'))
            val decoded = RecoveryKeyCodec.decode(material.display)
            val copy = material.copySecret()
            assertContentEquals(copy, decoded)
            copy.fill(0)
            decoded.fill(0)
        } finally {
            material.close()
        }
    }

    @Test
    fun `checksum and invalid characters are rejected`() {
        val secret = ByteArray(RecoveryKeyCodec.KEY_BYTES) { (it + 3).toByte() }
        val display = RecoveryKeyCodec.encode(secret)
        val replacement = if (display[0] == 'A') 'B' else 'A'
        val changed = replacement + display.substring(1)

        assertFailsWith<IllegalArgumentException> { RecoveryKeyCodec.decode(changed) }
        assertFailsWith<IllegalArgumentException> { RecoveryKeyCodec.decode("0" + display.substring(1)) }
        val material = RecoveryKeyCodec.RecoveryKeyMaterial(secret, display)
        assertFalse(material.toString().contains(display))
        material.close()
    }

    @Test
    fun `input bounds padding and closed material fail closed`() {
        val material = RecoveryKeyCodec.generate()
        val display = material.display
        assertFailsWith<IllegalArgumentException> { RecoveryKeyCodec.decode("A".repeat(RecoveryKeyCodec.MAX_INPUT_LENGTH + 1)) }
        // A 34-byte base32 payload has three zero padding bits in its last
        // character; accepting non-zero padding creates alternate encodings.
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
        val last = alphabet.indexOf(display.last())
        val nonCanonical = display.dropLast(1) + alphabet[last or 1]
        assertFailsWith<IllegalArgumentException> { RecoveryKeyCodec.decode(nonCanonical) }
        material.close()
        assertFailsWith<IllegalStateException> { material.copySecret() }
        assertFailsWith<IllegalStateException> { material.display }
    }
}
