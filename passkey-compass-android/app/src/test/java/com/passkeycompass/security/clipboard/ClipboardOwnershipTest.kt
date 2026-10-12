package com.passkeycompass.security.clipboard

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ClipboardOwnershipTest {
    private val access = FakeClipboard()
    private var time = 0L
    private class Task(val at: Long, val action: () -> Unit, var cancelled: Boolean = false)
    private val tasks = mutableListOf<Task>()
    private val owner = ClipboardOwnership(access, { time }) { delay, action ->
        val task = Task(time + delay, action)
        tasks += task
        val cancel: () -> Unit = { task.cancelled = true }
        cancel
    }

    @Test fun `confirmed password expires at its deadline and not before`() {
        assertTrue(owner.copy("synthetic password", 60_000))
        advanceTo(59_999)
        assertEquals(0, access.clears)
        advanceTo(60_000)
        assertEquals(1, access.clears)
        assertNull(access.label)
    }

    @Test fun `failed replacement cannot cancel or extend previous cleanup`() {
        assertTrue(owner.copy("first synthetic password", 60_000))
        advanceTo(10_000)
        access.failWrite = true
        assertFalse(owner.copy("second synthetic password", 300_000))
        advanceTo(60_000)
        assertEquals(1, access.clears)
        assertNull(access.label)
    }

    @Test fun `accepted but unreadable copy still has cleanup`() {
        access.failMatch = true
        assertFalse(owner.copy("unconfirmed synthetic password", 60_000))
        advanceTo(60_000)
        assertEquals(1, access.clears)
    }

    @Test fun `silently rejected short copy cannot shorten earlier recovery window`() {
        assertTrue(owner.copy("synthetic recovery key", 300_000))
        access.ignoreWrite = true
        assertFalse(owner.copy("synthetic password", 60_000))
        advanceTo(60_000)
        assertEquals(0, access.clears)
        advanceTo(300_000)
        assertEquals(1, access.clears)
    }

    @Test fun `new confirmed copy gets its own deadline`() {
        assertTrue(owner.copy("first synthetic password", 60_000))
        advanceTo(10_000)
        assertTrue(owner.copy("synthetic recovery key", 300_000))
        advanceTo(60_000)
        assertEquals(0, access.clears)
        advanceTo(310_000)
        assertEquals(1, access.clears)
    }

    @Test fun `foreign replacement survives both explicit clear and timeout`() {
        assertTrue(owner.copy("synthetic password", 60_000))
        access.label = "another-app"
        assertTrue(owner.clearIfOwned())
        advanceTo(60_000)
        assertEquals("another-app", access.label)
        assertEquals(0, access.clears)
    }

    @Test fun `unreadable expired clip is retried when focus returns`() {
        assertTrue(owner.copy("synthetic password", 60_000))
        access.hideLabel = true
        advanceTo(60_000)
        assertFalse(owner.clearIfOwned())
        assertEquals(0, access.clears)
        access.hideLabel = false
        owner.clearExpiredIfOwned()
        assertEquals(1, access.clears)
    }

    @Test fun `platform read exception cannot crash timer and retains cleanup`() {
        assertTrue(owner.copy("synthetic password", 60_000))
        access.failRead = true
        advanceTo(60_000)
        assertFalse(owner.clearIfOwned())
        access.failRead = false
        owner.clearExpiredIfOwned()
        assertEquals(1, access.clears)
    }

    @Test fun `clear exception reports failure and permits retry`() {
        assertTrue(owner.copy("synthetic password", 60_000))
        access.failClear = true
        assertFalse(owner.clearIfOwned())
        access.failClear = false
        assertTrue(owner.clearIfOwned())
        advanceTo(60_000)
        assertEquals(1, access.clears)
    }

    @Test fun `silently rejected clear cannot report success or drop cleanup`() {
        assertTrue(owner.copy("synthetic password", 60_000))
        access.ignoreClear = true
        assertFalse(owner.clearIfOwned())
        access.ignoreClear = false
        advanceTo(60_000)
        assertNull(access.label)
    }

    @Test fun `foreground retry preserves an unexpired paste window`() {
        assertTrue(owner.copy("synthetic recovery key", 300_000))
        advanceTo(65_000)
        owner.clearExpiredIfOwned()
        assertEquals(0, access.clears)
        advanceTo(300_000)
        assertEquals(1, access.clears)
    }

    @Test fun `unconfirmed writes have bounded metadata without losing original cleanup`() {
        access.failMatch = true
        access.hideLabel = true
        repeat(100) { assertFalse(owner.copy("synthetic password", 60_000)) }
        assertEquals(64, access.writes)
        access.hideLabel = false
        advanceTo(60_000)
        assertEquals(1, access.clears)
    }

    private fun advanceTo(target: Long) {
        while (true) {
            val task = tasks.filter { !it.cancelled && it.at <= target }.minByOrNull { it.at } ?: break
            tasks.remove(task)
            time = task.at
            task.action()
        }
        time = target
    }

    private class FakeClipboard : ClipboardAccess {
        var label: String? = null
        private var text: String? = null
        var writes = 0
        var clears = 0
        var failWrite = false
        var ignoreWrite = false
        var failMatch = false
        var failRead = false
        var hideLabel = false
        var failClear = false
        var ignoreClear = false

        override fun write(label: String, value: String) {
            if (failWrite) throw SecurityException("Synthetic platform denial")
            writes++
            if (!ignoreWrite) { this.label = label; text = value }
        }
        override fun matches(label: String, value: String): Boolean {
            if (failMatch) throw SecurityException("Synthetic readback denial")
            return this.label == label && text == value
        }
        override fun currentLabel(): String? {
            if (failRead) throw SecurityException("Synthetic read denial")
            return if (hideLabel) null else label
        }
        override fun clear() {
            if (failClear) throw SecurityException("Synthetic clear denial")
            clears++
            if (!ignoreClear) { label = null; text = null }
        }
    }
}
