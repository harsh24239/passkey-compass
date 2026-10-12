package com.passkeycompass.data.vault

import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class VaultSnapshotCodecTest {
    @Test
    fun `valid Unicode passwords retain exact whitespace and combining characters`() {
        val entry = entry("unicode").copy(password = "  🔐 café e\u0301  ")
        val encoded = VaultSnapshotCodec.encode(listOf(entry))
        assertEquals(entry, VaultSnapshotCodec.decode(encoded).single())
        assertTrue(encoded.all { it == 0.toByte() })
    }

    @Test
    fun `unpaired surrogate cannot silently change a password when encoding`() {
        assertFailsWith<IllegalArgumentException> {
            VaultSnapshotCodec.encode(listOf(entry("invalid-unicode").copy(password = "synthetic-\uD800")))
        }
    }

    @Test
    fun `oversized output is rejected during writing`() {
        val notes = "x".repeat(16_384)
        assertFailsWith<IllegalArgumentException> {
            VaultSnapshotCodec.encode((0 until 600).map { entry("id-$it").copy(notes = notes) })
        }
    }

    @Test
    fun `invalid lengths truncated fields trailing bytes and invalid times fail closed and clear input`() {
        val original = VaultSnapshotCodec.encode(listOf(entry("id")))
        val invalidInputs = listOf(
            original.copyOf().also { for (offset in 9..12) it[offset] = 0xff.toByte() },
            original.copyOf(14),
            original + byteArrayOf(1),
            original.copyOf().also { it.fill(0, it.size - 8, it.size) },
            byteArrayOf(1),
        )
        for (encoded in invalidInputs) {
            assertFailsWith<IllegalArgumentException> { VaultSnapshotCodec.decode(encoded) }
            assertTrue(encoded.all { it == 0.toByte() })
        }
        original.fill(0)
    }

    private fun entry(id: String) = VaultEntry(
        VaultEntryId(id), "Synthetic", "fake-user", "fake-password", "fake-note", 1_000, 1_000,
    )
}
