package com.passkeycompass.security.preferences

import android.annotation.SuppressLint
import android.content.Context
import androidx.core.content.edit
import com.passkeycompass.domain.AutoLockTimeout

/** Non-sensitive local UI policy. Android backup rules exclude this preference file. */
class AutoLockPreferences(context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun read(): AutoLockTimeout =
        AutoLockTimeout.fromStoredValue(preferences.getString(KEY_AUTO_LOCK_TIMEOUT, null))

    fun write(timeout: AutoLockTimeout) {
        preferences.edit { putString(KEY_AUTO_LOCK_TIMEOUT, timeout.name) }
    }

    // KTX edit(commit = true) returns Unit, losing the failure signal required by erase.
    @SuppressLint("UseKtx")
    fun clear() {
        check(preferences.edit().clear().commit()) { "Could not clear local settings" }
    }

    private companion object {
        const val PREFERENCES_NAME = "passkey_compass_settings"
        const val KEY_AUTO_LOCK_TIMEOUT = "auto_lock_timeout"
    }
}
