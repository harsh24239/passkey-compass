package com.passkeycompass.security.clipboard

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle
import android.os.SystemClock

/**
 * Best-effort sensitive clipboard handling. Call on the main thread.
 *
 * The app does not retain the password after calling the platform clipboard.
 * A random non-secret label lets the app clear only the clip it owns, without
 * deleting a newer clip created by the user or another application.
 */
class SensitiveClipboard(context: Context) {
    private val clipboard = context.getSystemService(ClipboardManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private val ownership = ClipboardOwnership(
        clipboard = object : ClipboardAccess {
            override fun write(label: String, value: String) {
                val clip = ClipData.newPlainText(label, value)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    clip.description.extras = PersistableBundle().apply {
                        putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
                    }
                }
                clipboard.setPrimaryClip(clip)
            }

            override fun matches(label: String, value: String): Boolean {
                val clip = clipboard.primaryClip ?: return false
                return clip.description.label?.toString() == label && clip.itemCount == 1 &&
                    clip.getItemAt(0).text?.toString() == value
            }

            override fun currentLabel(): String? = clipboard.primaryClipDescription?.label?.toString()
            override fun clear() = clipboard.clearPrimaryClip()
        },
        now = SystemClock::elapsedRealtime,
        schedule = { delay, action ->
            val task = Runnable { action() }
            check(handler.postDelayed(task, delay)) { "Clipboard cleanup could not be scheduled" }
            val cancel: () -> Unit = { handler.removeCallbacks(task) }
            cancel
        },
    )

    fun copyPassword(password: String): Boolean = copySensitive(password)

    /** Recovery keys get a longer, still bounded window because they are one-time displayed. */
    fun copyRecoveryKey(value: String): Boolean = ownership.copy(value, RECOVERY_KEY_CLEAR_AFTER_MILLIS)

    /** Copies a user-requested secret and marks it sensitive when the platform supports it. */
    fun copySensitive(value: String): Boolean = ownership.copy(value, CLEAR_AFTER_MILLIS)

    /** Clears only the most recent clip created by this app. */
    fun clearIfOwned(): Boolean = ownership.clearIfOwned()

    fun clearExpiredIfOwned() = ownership.clearExpiredIfOwned()

    private companion object {
        const val CLEAR_AFTER_MILLIS = 60_000L
        const val RECOVERY_KEY_CLEAR_AFTER_MILLIS = 5 * 60_000L
    }
}
