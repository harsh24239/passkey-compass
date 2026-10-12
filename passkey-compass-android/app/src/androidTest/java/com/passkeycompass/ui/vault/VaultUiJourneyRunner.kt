package com.passkeycompass.ui.vault

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Parcel
import android.view.WindowManager
import androidx.test.runner.AndroidJUnitRunner
import com.passkeycompass.MainActivity
import com.passkeycompass.application.PasskeyCompassApplication
import com.passkeycompass.data.backup.RecoveryMetadataStore
import com.passkeycompass.data.vault.EncryptedVaultRepository
import com.passkeycompass.data.vault.LocalVaultStorage
import com.passkeycompass.data.vault.VaultCleanupController
import com.passkeycompass.data.vault.VaultKeyAliases
import com.passkeycompass.security.preferences.AutoLockPreferences
import java.io.File
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.util.UUID

/** Explicitly selected test runner; never replaces the production application outside instrumentation. */
class VaultUiJourneyRunner : AndroidJUnitRunner() {
    override fun newApplication(cl: ClassLoader, className: String, context: Context): Application =
        super.newApplication(cl, VaultUiTestApplication::class.java.name, context)

    override fun newActivity(cl: ClassLoader, className: String, intent: Intent): Activity =
        super.newActivity(cl, if (className == MainActivity::class.java.name) AuditedVaultActivity::class.java.name else className, intent)
}

/** Same app composition with private synthetic generations, preferences and key-deletion capability. */
class VaultUiTestApplication : PasskeyCompassApplication() {
    private class Fixture(val root: File, val storage: LocalVaultStorage, val preferenceName: String) {
        val ownedAliases = mutableSetOf<String>()
    }

    private var current: Fixture? = null
    val savedStateAudit = SavedStateAudit()

    private fun fixture(): Fixture = current ?: run {
        val id = UUID.randomUUID().toString().replace("-", "")
        val root = noBackupFilesDir.resolve("p11-ui-$id")
        check(root.mkdir()) { "Synthetic fixture directory must be new" }
        Fixture(root, LocalVaultStorage(root), "p11_ui_settings_$id").also { current = it }
    }

    override val localVaultStorage: LocalVaultStorage get() = fixture().storage

    override val autoLockPreferences: AutoLockPreferences
        get() {
            val name = fixture().preferenceName
            val scopedContext = object : ContextWrapper(this) {
                override fun getSharedPreferences(nameIgnored: String, mode: Int): SharedPreferences =
                    this@VaultUiTestApplication.getSharedPreferences(name, mode)
            }
            return AutoLockPreferences(scopedContext)
        }

    /** Only a generation already selected inside this newly created fixture can be owned. */
    fun recordFixtureGeneration() {
        val fixture = fixture()
        val binding = fixture.storage.activeBinding()
        check(binding.generationId != null && binding.directory.parentFile == fixture.root.resolve("vault-generations"))
        check(fixture.ownedAliases.add(binding.keyAlias))
    }

    override fun createVaultCleanup(repository: EncryptedVaultRepository): VaultCleanupController {
        val fixture = fixture()
        val restrictedKeys = object : VaultKeyAliases {
            private fun store() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            override fun aliases(): Set<String> = fixture.ownedAliases.filterTo(mutableSetOf()) { store().containsAlias(it) }
            override fun delete(alias: String) {
                check(alias in fixture.ownedAliases) { "Fixture cannot delete an unrelated key" }
                store().deleteEntry(alias)
            }
        }
        return VaultCleanupController(repository, fixture.storage.generations, RecoveryMetadataStore(repository), restrictedKeys)
    }

    fun disposeFixture() {
        val fixture = current ?: return
        sensitiveClipboard.clearIfOwned()
        // Discover only attempt-created generation IDs under this exact private fixture.
        val directories = fixture.root.resolve("vault-generations").listFiles().orEmpty()
        directories.filter { it.isDirectory && Regex("[0-9a-f]{32}").matches(it.name) }.forEach {
            fixture.ownedAliases += "passkey_compass_restore_${it.name}_v1"
        }
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        fixture.ownedAliases.forEach { if (store.containsAlias(it)) store.deleteEntry(it) }
        check(fixture.root.deleteRecursively()) { "Synthetic fixture cleanup failed" }
        deleteSharedPreferences(fixture.preferenceName)
        savedStateAudit.reset()
        current = null
    }
}

/** Real lifecycle/content/authentication, with saved-bundle audit and an idle-input counter. */
class AuditedVaultActivity : MainActivity() {
    var userInteractionCount = 0
        private set

    override fun onUserInteraction() {
        userInteractionCount++
        super.onUserInteraction()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Test window only: distinguish foreground inactivity from phone screen-off locking.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        (application as VaultUiTestApplication).savedStateAudit.inspect(outState)
    }

    fun captureSavedStateForAudit() {
        val state = Bundle()
        onSaveInstanceState(state)
        state.clear()
    }
}

/** Stores counts/booleans only; does not retain the bundle, parcel or sensitive text. */
class SavedStateAudit {
    var captures = 0
        private set
    var foundCanary = false
        private set

    fun reset() { captures = 0; foundCanary = false }

    fun inspect(state: Bundle) {
        val parcel = Parcel.obtain()
        try {
            parcel.writeBundle(state)
            val encoded = parcel.marshall()
            try {
                for (canary in VaultUiCanaries.ALL) {
                    for (charset in listOf(StandardCharsets.UTF_8, StandardCharsets.UTF_16LE, StandardCharsets.UTF_16BE)) {
                        val pattern = canary.toByteArray(charset)
                        try { if (contains(encoded, pattern)) foundCanary = true } finally { pattern.fill(0) }
                    }
                }
                captures++
            } finally { encoded.fill(0) }
        } finally { parcel.recycle() }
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

internal object VaultUiCanaries {
    const val TITLE = "Synthetic UI mailbox"
    const val EDITED_TITLE = "Synthetic UI mailbox edited"
    const val USERNAME = "p11-ui-canary@example.test"
    const val PASSWORD = "fake-p11-editor-password-canary"
    const val NOTES = "Synthetic P11 notes canary; not real account data."
    val ALL = listOf(TITLE, EDITED_TITLE, USERNAME, PASSWORD, NOTES)
}
