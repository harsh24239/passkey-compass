package com.passkeycompass.data.vault

import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VaultEraseTest {
    @Test
    fun `erase removes local generations and app key aliases but preserves unrelated files`() {
        val root = Files.createTempDirectory("passkey-erase").toFile()
        try {
            val generation = "a".repeat(32)
            val generationDirectory = root.resolve("vault-generations/$generation").apply { mkdirs() }
            generationDirectory.resolve("vault.snapshot.v1").writeBytes(byteArrayOf(1, 2, 3))
            generationDirectory.resolve("device-vault-key-envelope.v1").writeBytes(byteArrayOf(4, 5))
            root.resolve(VaultGenerationStorage.POINTER_FILE).writeBytes("PCGP1$generation".encodeToByteArray())
            root.resolve("device-unlock-marker.v1").writeBytes(byteArrayOf(6))
            root.resolve("unrelated-feature.txt").writeText("preserve")
            val aliases = FakeAliases(mutableSetOf(VaultBinding.LEGACY_KEY_ALIAS, "passkey_compass_restore_${generation}_v1", "unrelated-feature-key"))

            VaultEraseController(VaultGenerationStorage(root, DirectorySync { }), aliases, DirectorySync { }).erase()

            assertFalse(root.resolve(VaultGenerationStorage.POINTER_FILE).exists())
            assertFalse(root.resolve("device-unlock-marker.v1").exists())
            assertFalse(root.resolve("vault-generations").exists())
            assertTrue(root.resolve("unrelated-feature.txt").isFile)
            assertEquals(setOf("unrelated-feature-key"), aliases.values)
        } finally {
            root.deleteRecursively()
        }
    }

    private class FakeAliases(val values: MutableSet<String>) : VaultKeyAliases {
        override fun aliases(): Set<String> = values.toSet()
        override fun delete(alias: String) { check(values.remove(alias)) }
    }
}
