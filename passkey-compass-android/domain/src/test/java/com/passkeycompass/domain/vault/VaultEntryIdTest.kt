package com.passkeycompass.domain.vault

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class VaultEntryIdTest {
    @Test
    fun `generated ids are opaque and independently random`() {
        val first = VaultEntryId.random()
        val second = VaultEntryId.random()

        assertEquals(32, first.value.length)
        assertTrue(first.value.all { it in "0123456789abcdef" })
        assertNotEquals(first, second)
    }
}
