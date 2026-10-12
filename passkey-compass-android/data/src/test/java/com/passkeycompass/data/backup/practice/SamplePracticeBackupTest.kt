package com.passkeycompass.data.backup.practice

import com.passkeycompass.core.crypto.RecoveryKeyCodec
import com.passkeycompass.data.backup.BackupRestoreService
import com.passkeycompass.data.backup.PortableBackupContainer
import com.passkeycompass.data.vault.VaultSnapshotCodec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SamplePracticeBackupTest {
    @Test
    fun `sample uses the real container but decodes only the fixed synthetic accounts`() {
        SamplePracticeBackup().createSample().use { kit ->
            val display = kit.consumeKeyDisplay()!!
            assertNull(kit.consumeKeyDisplay())
            assertFalse(kit.toString().contains(display))
            val secret = RecoveryKeyCodec.decode(display)
            try {
                val verifier = BackupRestoreService()
                verifier.inspect(kit.encryptedBackup)
                val preview = verifier.preview(kit.encryptedBackup, secret)
                assertEquals(2, preview.accountCount)
                assertEquals(listOf("Sample mail", "Sample shopping"), preview.titles)
                val entries = VaultSnapshotCodec.decode(verifier.openSnapshot(kit.encryptedBackup, secret))
                assertEquals(listOf("practice-mail", "practice-shopping"), entries.map { it.id.value })
                assertTrue(entries.all { it.password.startsWith("fake-") && it.notes.startsWith("Synthetic") })
                val encodedText = kit.encryptedBackup.decodeToString()
                assertFalse(encodedText.contains(display))
                assertTrue(entries.none { encodedText.contains(it.title) || encodedText.contains(it.password) })
            } finally { secret.fill(0) }
        }
    }

    @Test
    fun `every walkthrough gets an independent key and epoch and old keys cannot open new samples`() {
        val source = SamplePracticeBackup()
        source.createSample().use { first ->
            source.createSample().use { second ->
                val firstDisplay = first.consumeKeyDisplay()!!
                val secondDisplay = second.consumeKeyDisplay()!!
                assertNotEquals(firstDisplay, secondDisplay)
                assertNotEquals(PortableBackupContainer.inspect(first.encryptedBackup).recoveryEpoch, PortableBackupContainer.inspect(second.encryptedBackup).recoveryEpoch)
                val firstSecret = RecoveryKeyCodec.decode(firstDisplay)
                val secondSecret = RecoveryKeyCodec.decode(secondDisplay)
                try {
                    assertFailsWith<PortableBackupContainer.PortableBackupAuthenticationException> {
                        BackupRestoreService().preview(second.encryptedBackup, firstSecret)
                    }
                    assertEquals(2, BackupRestoreService().preview(first.encryptedBackup, firstSecret).accountCount)
                    assertEquals(2, BackupRestoreService().preview(second.encryptedBackup, secondSecret).accountCount)
                } finally { firstSecret.fill(0); secondSecret.fill(0) }
            }
        }
    }

    @Test
    fun `modified or incomplete samples cannot return any authenticated preview`() {
        SamplePracticeBackup().createSample().use { kit ->
            val secret = RecoveryKeyCodec.decode(kit.consumeKeyDisplay()!!)
            try {
                val changed = kit.encryptedBackup.copyOf().also { it[it.lastIndex] = (it.last().toInt() xor 1).toByte() }
                assertFailsWith<PortableBackupContainer.PortableBackupAuthenticationException> { BackupRestoreService().preview(changed, secret) }
                val incomplete = kit.encryptedBackup.copyOf(kit.encryptedBackup.size - 1)
                assertFailsWith<IllegalArgumentException> { BackupRestoreService().preview(incomplete, secret) }
            } finally { secret.fill(0) }
        }
    }

    @Test
    fun `closing a sample drops its key display and clears its owned encoded bytes`() {
        val kit = SamplePracticeBackup().createSample()
        val owned = kit.encryptedBackup
        assertTrue(owned.any { it != 0.toByte() })
        kit.close()
        kit.close()
        assertNull(kit.consumeKeyDisplay())
        assertTrue(owned.all { it == 0.toByte() })
    }
}
