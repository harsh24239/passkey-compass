package com.passkeycompass.verification

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.os.Parcel
import android.os.Process
import android.view.WindowManager
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import com.passkeycompass.MainActivity
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.ui.authentication.AuthenticationViewModel
import com.passkeycompass.ui.recovery.RecoveryDocumentsViewModel
import com.passkeycompass.ui.recovery.RestoreViewModel
import java.lang.ref.WeakReference
import java.nio.charset.StandardCharsets

/** Included only in the separately installed testOnly verification APK/UID. */
class VerificationActivity : MainActivity() {
    private val transientPatterns = mutableListOf<ByteArray>()

    override fun onCreate(savedInstanceState: Bundle?) {
        requireVerificationPackage(this)
        super.onCreate(savedInstanceState)
        current = WeakReference(this)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        report(this).edit().putBoolean("restored_bundle", savedInstanceState != null)
            .putInt("created_pid", Process.myPid()).putInt("task_id", taskId).commit()
        if (savedInstanceState != null) inspect(savedInstanceState, incoming = true)
    }

    fun watchText(value: String) {
        for (charset in charsets) transientPatterns += value.toByteArray(charset)
    }

    fun watchVaultKey(session: VaultSession) {
        session.withKey { transientPatterns += it.copyOf() }
    }

    fun captureSavedBundle() {
        val state = Bundle()
        val priorLifecycle = lifecycle.currentState
        try { onSaveInstanceState(state) } finally {
            state.clear()
            // A manual snapshot must not leave ComponentActivity/FragmentActivity in saved state.
            (lifecycle as? LifecycleRegistry)?.currentState = priorLifecycle
            onStateNotSaved()
            if (priorLifecycle == Lifecycle.State.RESUMED) onResumeFragments()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        inspect(outState, incoming = false)
    }

    private fun inspect(state: Bundle, incoming: Boolean) {
        val parcel = Parcel.obtain()
        try {
            parcel.writeBundle(state)
            val bytes = parcel.marshall()
            try {
                var found = transientPatterns.any { contains(bytes, it) }
                for (value in CANARIES) for (charset in charsets) {
                    val pattern = value.toByteArray(charset)
                    try { if (contains(bytes, pattern)) found = true } finally { pattern.fill(0) }
                }
                // Catch grouped recovery-key strings even after a new process loses audit patterns.
                for (charset in charsets) if (KEY_FORMAT.containsMatchIn(String(bytes, charset))) found = true
                val preferences = report(this)
                preferences.edit().putBoolean("state_leak", preferences.getBoolean("state_leak", false) || found)
                    .putInt("captures", preferences.getInt("captures", 0) + 1)
                    .putBoolean("incoming_audited", incoming || preferences.getBoolean("incoming_audited", false)).commit()
            } finally { bytes.fill(0) }
        } finally {
            parcel.recycle()
            transientPatterns.forEach { it.fill(0) }
            transientPatterns.clear()
        }
    }

    override fun onDestroy() {
        transientPatterns.forEach { it.fill(0) }
        transientPatterns.clear()
        if (current.get() === this) current.clear()
        super.onDestroy()
    }

    companion object {
        const val PACKAGE = "com.passkeycompass.verification"
        const val TITLE = "Process-death synthetic draft"
        const val USERNAME = "process-canary@example.test"
        const val PASSWORD = "fake-process-password-canary"
        const val NOTES = "Synthetic process-death notes canary"
        val CANARIES = listOf(TITLE, USERNAME, PASSWORD, NOTES)
        val KEY_FORMAT = Regex("[A-Z2-7]{5}(?:-[A-Z2-7]{5}){10}")
        private val charsets = listOf(StandardCharsets.UTF_8, StandardCharsets.UTF_16LE, StandardCharsets.UTF_16BE)
        var current = WeakReference<VerificationActivity>(null)
            private set

        fun requireVerificationPackage(context: Context) {
            check(context.packageName == PACKAGE && context.applicationInfo.flags and ApplicationInfo.FLAG_TEST_ONLY != 0) {
                "Requires the dedicated testOnly verification package"
            }
        }

        fun report(context: Context) = context.getSharedPreferences("verification_observation", Context.MODE_PRIVATE)

        fun resetReport(context: Context) { requireVerificationPackage(context); report(context).edit().clear().commit() }

        fun observe(context: Context): Bundle {
            requireVerificationPackage(context)
            val prefs = report(context)
            return Bundle().apply {
                putInt("pid", Process.myPid())
                putInt("captures", prefs.getInt("captures", 0))
                putBoolean("state_leak", prefs.getBoolean("state_leak", false))
                putBoolean("restored_bundle", prefs.getBoolean("restored_bundle", false))
                putBoolean("incoming_audited", prefs.getBoolean("incoming_audited", false))
                putString("stage", prefs.getString("stage", "none"))
                putString("cross_role", prefs.getString("cross_role", "none"))
                putString("cross_stage", prefs.getString("cross_stage", "none"))
                putString("cross_last_stage", prefs.getString("cross_last_stage", "none"))
                putString("cross_result", prefs.getString("cross_result", "none"))
                putString("cross_failure_stage", prefs.getString("cross_failure_stage", "none"))
                putString("cross_failure_screen", prefs.getString("cross_failure_screen", "none"))
                putString("cross_failure_authenticating", prefs.getString("cross_failure_authenticating", "none"))
                putString("cross_backup_digest", prefs.getString("cross_backup_digest", "none"))
                val activity = current.get()
                putBoolean("activity_present", activity != null)
                if (activity != null) {
                    putInt("task_id", activity.taskId)
                    putString("lifecycle", activity.lifecycle.currentState.name)
                    putBoolean("secure_window", activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0)
                    val authentication = ViewModelProvider(activity)[AuthenticationViewModel::class.java]
                    putString("authentication", authentication.state.value.screen.name)
                    putBoolean("session_active", authentication.activeSessionOrNull() != null)
                    putBoolean("navigation_active", authentication.state.value.navigationSession != null)
                    val restore = ViewModelProvider(activity)[RestoreViewModel::class.java].state.value
                    putBoolean("restore_key_empty", restore.enteredKey.isEmpty())
                    putBoolean("restore_preview_empty", restore.preview == null)
                    putBoolean("export_pending", ViewModelProvider(activity)[RecoveryDocumentsViewModel::class.java].state.value.exportDestination != null)
                }
            }
        }

        private fun contains(bytes: ByteArray, pattern: ByteArray): Boolean {
            if (pattern.isEmpty() || pattern.size > bytes.size) return false
            for (start in 0..bytes.size - pattern.size) {
                var matches = true
                for (index in pattern.indices) if (bytes[start + index] != pattern[index]) { matches = false; break }
                if (matches) return true
            }
            return false
        }
    }
}
