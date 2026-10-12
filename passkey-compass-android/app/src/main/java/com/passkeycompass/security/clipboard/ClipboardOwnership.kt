package com.passkeycompass.security.clipboard

import java.util.UUID

internal interface ClipboardAccess {
    fun write(label: String, value: String)
    fun matches(label: String, value: String): Boolean
    fun currentLabel(): String?
    fun clear()
}

/** Main-thread owner. Retains only random labels, deadlines and cancellable callbacks, never secrets. */
internal class ClipboardOwnership(
    private val clipboard: ClipboardAccess,
    private val now: () -> Long,
    private val schedule: (Long, () -> Unit) -> (() -> Unit),
) {
    private class Pending(val deadline: Long, var cancel: (() -> Unit)? = null)
    private val pending = mutableMapOf<String, Pending>()

    fun copy(value: String, lifetimeMillis: Long): Boolean {
        require(value.isNotEmpty()) { "Clipboard value must not be empty" }
        require(lifetimeMillis > 0)
        clearExpiredIfOwned()
        // Bound metadata even if Android repeatedly accepts writes but denies every read.
        if (pending.size >= 64) return false
        val label = "passkey-compass-${UUID.randomUUID()}"
        val entry = Pending(now() + lifetimeMillis)
        pending[label] = entry
        try {
            entry.cancel = schedule(lifetimeMillis) {
                pending[label]?.cancel = null
                clearExpiredIfOwned()
            }
        } catch (_: RuntimeException) {
            pending.remove(label)
            return false
        }
        val accepted = try {
            clipboard.write(label, value)
            clipboard.matches(label, value)
        } catch (_: RuntimeException) {
            false
        }
        // An unconfirmed write might have succeeded. Keep both its cleanup and any
        // previous clip's original deadline until we can observe which label is current.
        if (accepted) discardExcept(label)
        return accepted
    }

    /** False means clearing could not be confirmed; a foreign replacement is never removed. */
    fun clearIfOwned(): Boolean {
        if (pending.isEmpty()) return true
        return try {
            val label = clipboard.currentLabel() ?: return false
            if (label in pending) {
                clipboard.clear()
                if (clipboard.currentLabel() == label) return false
            }
            discardExcept(null)
            true
        } catch (_: RuntimeException) {
            false
        }
    }

    /** Retry a missed background timeout on window focus without shortening an active paste window. */
    fun clearExpiredIfOwned() {
        if (pending.isEmpty()) return
        try {
            val label = clipboard.currentLabel() ?: return
            discardExcept(label)
            val entry = pending[label] ?: return
            if (now() >= entry.deadline) clearIfOwned()
        } catch (_: RuntimeException) {
            // Android can deny background reads. Keep ownership for the next focused attempt.
        }
    }

    private fun discardExcept(label: String?) {
        val iterator = pending.iterator()
        while (iterator.hasNext()) {
            val (key, entry) = iterator.next()
            if (key != label) {
                entry.cancel?.invoke()
                iterator.remove()
            }
        }
    }
}
