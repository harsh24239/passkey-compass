package com.passkeycompass.data.backup

import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.concurrent.CancellationException
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BoundedBackupInputTest {
    @Test
    fun `reader accepts exactly the size cap`() {
        val input = ByteArray(PortableBackupContainer.MAX_FILE_BYTES)
        assertEquals(input.size, BoundedBackupInput.read(ByteArrayInputStream(input)).size)
    }

    @Test
    fun `reader consumes at most one byte beyond the cap from an endless stream`() {
        val input = EndlessStream()
        assertFailsWith<BackupInputTooLargeException> { BoundedBackupInput.read(input) }
        assertEquals(PortableBackupContainer.MAX_FILE_BYTES + 1, input.bytesRead)
    }

    @Test
    fun `short reads and zero reads do not lose bytes or loop forever`() {
        val input = object : ByteArrayInputStream(byteArrayOf(1, 2, 3)) {
            private var returnedZero = false
            override fun read(bytes: ByteArray, offset: Int, length: Int): Int {
                if (!returnedZero) { returnedZero = true; return 0 }
                return super.read(bytes, offset, minOf(length, 1))
            }
        }
        assertContentEquals(byteArrayOf(1, 2, 3), BoundedBackupInput.read(input))
    }

    @Test
    fun `cancellation stops reading between chunks`() {
        val input = EndlessStream()
        var checks = 0
        assertFailsWith<CancellationException> {
            BoundedBackupInput.read(input) { if (++checks == 2) throw CancellationException() }
        }
        assertEquals(8192, input.bytesRead)
    }

    private class EndlessStream : InputStream() {
        var bytesRead = 0
        override fun read(): Int { bytesRead++; return 0 }
        override fun read(bytes: ByteArray, offset: Int, length: Int): Int {
            bytes.fill(0, offset, offset + length)
            bytesRead += length
            return length
        }
    }
}
