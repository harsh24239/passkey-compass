package com.passkeycompass.data.backup

import com.passkeycompass.core.crypto.RecoveryKeyCodec
import com.passkeycompass.data.vault.VaultSnapshotCodec
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class BackupRestoreServiceTest {
    private val key = ByteArray(RecoveryKeyCodec.KEY_BYTES) { (it + 1).toByte() }
    private val service = BackupRestoreService()

    @Test
    fun `v1 known fixture still decrypts after switching HKDF provider`() {
        // Fixed synthetic v1 file generated independently with Node/OpenSSL:
        // key=01..20, salt=11*16, epoch=22*16, nonces=33*12/44*12,
        // backup key=55*32, and a PCVS v1 empty snapshot. Never production keys.
        val fixture = hex("5043424b01011111111111111111111111111111111122222222222222222222222222222222333333333333333333333333444444444444444444444444000000090c70f72f0d25a5cc9aea4b0171b48f0f700b9ea1c27bd5c0d7b702531f49d8663b64b5167551abf5f774fe824f546f9db688efa4ca4e7d3820587fd8500eb8b85ce02f5d44e9f21ee7")
        assertEquals(VerifiedBackupPreview(0, emptyList()), service.preview(fixture, key))
    }

    @Test
    fun `preview is bounded and contains no passwords notes or usernames`() {
        val entries = (0 until 25).map { entry("id-$it", "Synthetic $it") }
        val snapshot = VaultSnapshotCodec.encode(entries)
        try {
            val encoded = PortableBackupContainer.create(snapshot, key)
            val preview = service.preview(encoded, key)
            assertEquals(25, preview.accountCount)
            assertEquals(entries.take(20).map { it.title }, preview.titles)
            assertFalse(preview.toString().contains("Synthetic"))
            assertFalse(preview.toString().contains("fake-password"))
        } finally {
            snapshot.fill(0)
        }
    }

    @Test
    fun `corrupted final tag prevents any preview`() {
        val snapshot = VaultSnapshotCodec.encode(listOf(entry("first", "Synthetic first"), entry("second", "Synthetic second")))
        val encoded = PortableBackupContainer.create(snapshot, key)
        snapshot.fill(0)
        encoded[encoded.lastIndex] = (encoded.last().toInt() xor 1).toByte()
        assertFailsWith<PortableBackupContainer.PortableBackupAuthenticationException> { service.preview(encoded, key) }
    }

    @Test
    fun `fully authenticated but malformed UTF-8 account data is rejected`() {
        val snapshot = rawRecordSnapshot(byteArrayOf(0xc3.toByte(), 0x28))
        val encoded = PortableBackupContainer.create(snapshot, key)
        snapshot.fill(0)
        assertFailsWith<InvalidBackupSnapshotException> { service.preview(encoded, key) }
    }

    @Test
    fun `duplicate ids and invalid record counts are rejected after authentication`() {
        val one = VaultSnapshotCodec.encode(listOf(entry("duplicate", "Synthetic")))
        val duplicateSnapshot = one.copyOfRange(0, 9).also { it[8] = 2 } + one.copyOfRange(9, one.size) + one.copyOfRange(9, one.size)
        val encoded = PortableBackupContainer.create(duplicateSnapshot, key)
        assertFailsWith<InvalidBackupSnapshotException> { service.preview(encoded, key) }
        val negativeCount = one.copyOfRange(0, 9).also { for (index in 5..8) it[index] = 0xff.toByte() }
        assertFailsWith<InvalidBackupSnapshotException> {
            service.preview(PortableBackupContainer.create(negativeCount, key), key)
        }
        one.fill(0)
        duplicateSnapshot.fill(0)
        negativeCount.fill(0)
    }

    @Test
    fun `format inspection gives typed compatibility errors`() {
        val encoded = PortableBackupContainer.create(byteArrayOf(1), key)
        assertFailsWith<PortableBackupContainer.UnsupportedVersionException> { service.inspect(encoded.copyOf().also { it[4] = 2 }) }
        assertFailsWith<PortableBackupContainer.UnsupportedSuiteException> { service.inspect(encoded.copyOf().also { it[5] = 2 }) }
        assertFailsWith<IllegalArgumentException> { service.inspect(encoded.copyOf().also { for (index in 62..65) it[index] = 0xff.toByte() }) }
        assertFailsWith<IllegalArgumentException> { service.inspect(encoded.copyOf(encoded.size - 1)) }
        assertFailsWith<IllegalArgumentException> { service.inspect(encoded + byteArrayOf(0)) }
    }

    @Test
    fun `malformed record past the preview limit rejects the entire backup`() {
        val snapshot = VaultSnapshotCodec.encode((0 until 22).map { entry("id-$it", "Synthetic $it") })
        // The 22nd record's update time is now earlier than its creation time.
        // It must still be checked even though only 20 titles would be shown.
        snapshot.fill(0, snapshot.size - 8, snapshot.size)
        val encoded = PortableBackupContainer.create(snapshot, key)
        snapshot.fill(0)
        assertFailsWith<InvalidBackupSnapshotException> { service.preview(encoded, key) }
        assertFailsWith<InvalidBackupSnapshotException> { service.openSnapshot(encoded, key) }
    }

    @Test
    fun `restore snapshot is authenticated validated and independently owned`() {
        val entries = listOf(entry("restored", "Synthetic restore"))
        val snapshot = VaultSnapshotCodec.encode(entries)
        val encoded = PortableBackupContainer.create(snapshot, key)
        try {
            val restored = service.openSnapshot(encoded, key)
            assertEquals(entries, VaultSnapshotCodec.decode(restored))
            assertFailsWith<PortableBackupContainer.PortableBackupAuthenticationException> { service.openSnapshot(encoded, ByteArray(32) { 9 }) }
        } finally { snapshot.fill(0) }
    }

    private fun entry(id: String, title: String) = VaultEntry(
        VaultEntryId(id), title, "fake-user", "fake-password", "fake-note", 1_000, 1_000,
    )

    private fun rawRecordSnapshot(titleBytes: ByteArray): ByteArray {
        val output = ByteArrayOutputStream()
        DataOutputStream(output).use { data ->
            data.write(byteArrayOf(0x50, 0x43, 0x56, 0x53, 1))
            data.writeInt(1)
            listOf("id".encodeToByteArray(), titleBytes, "fake-user".encodeToByteArray(), "fake-password".encodeToByteArray(), "fake-note".encodeToByteArray()).forEach {
                data.writeInt(it.size)
                data.write(it)
            }
            data.writeLong(1_000)
            data.writeLong(1_000)
        }
        return output.toByteArray()
    }

    private fun hex(value: String) = value.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
