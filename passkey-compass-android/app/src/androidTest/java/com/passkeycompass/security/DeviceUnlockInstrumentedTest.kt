package com.passkeycompass.security

import android.app.KeyguardManager
import android.os.Build
import android.os.SystemClock
import android.os.ParcelFileDescriptor
import android.security.keystore.KeyInfo
import android.security.keystore.KeyProperties
import android.view.KeyEvent
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import androidx.test.filters.SdkSuppress
import com.passkeycompass.MainActivity
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.vault.LocalVaultStorage
import com.passkeycompass.data.vault.VaultBinding
import com.passkeycompass.core.crypto.RecoveryKeyCodec
import com.passkeycompass.data.backup.BackupRestoreService
import com.passkeycompass.data.backup.practice.SamplePracticeBackup
import com.passkeycompass.domain.UnlockMethod
import com.passkeycompass.domain.VaultAccessState
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId
import com.passkeycompass.security.authentication.DeviceAuthenticator
import com.passkeycompass.security.authentication.DeviceVaultRestorer
import com.passkeycompass.security.keystore.DeviceUnlockKeyPolicy
import com.passkeycompass.security.keystore.DeviceUnlockManager
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.security.KeyStore
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.runBlocking

/** Opt-in prompts: automatic input is emulator-only; physical devices use manualAuthentication. */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class RequiresDisposableCredential

@RunWith(AndroidJUnit4::class)
class DeviceUnlockInstrumentedTest {
    @Test fun keyParametersRemainPerOperationStrongBiometricOrCredential() {
        val spec = DeviceUnlockKeyPolicy.parameters("synthetic-policy-spec")
        assertEquals(256, spec.keySize)
        assertEquals(KeyProperties.AUTH_BIOMETRIC_STRONG or KeyProperties.AUTH_DEVICE_CREDENTIAL, spec.userAuthenticationType)
        assertEquals(0, spec.userAuthenticationValidityDurationSeconds)
        assertTrue(spec.isUserAuthenticationRequired)
        assertTrue(spec.isRandomizedEncryptionRequired)
        assertArrayEquals(arrayOf(KeyProperties.BLOCK_MODE_GCM), spec.blockModes)
    }

    @Test fun actualKeystoreKeyIsNonExportableAndRejectsAnUnauthenticatedOperation() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assumeTrue("Requires a securely locked test device", context.getSystemService(KeyguardManager::class.java).isDeviceSecure)
        val alias = "passkey-compass-instrumented-${UUID.randomUUID()}"
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            val key = KeyGenerator.getInstance("AES", "AndroidKeyStore").apply { init(DeviceUnlockKeyPolicy.parameters(alias)) }.generateKey()
            assertNull(key.encoded)
            val info = SecretKeyFactory.getInstance("AES", "AndroidKeyStore").getKeySpec(key, KeyInfo::class.java) as KeyInfo
            assertTrue(info.isUserAuthenticationRequired)
            assertEquals(KeyProperties.AUTH_BIOMETRIC_STRONG or KeyProperties.AUTH_DEVICE_CREDENTIAL, info.userAuthenticationType)
            assertEquals(0, info.userAuthenticationValidityDurationSeconds)
            assertTrue(runCatching { Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, key) }.doFinal(byteArrayOf(1)) }.isFailure)
        } finally { if (keyStore.containsAlias(alias)) keyStore.deleteEntry(alias) }
    }

    @Test @RequiresDisposableCredential
    fun frameworkCredentialCryptoBindingComparison() {
        val approval = promptApproval()
        val alias = "passkey-compass-native-prompt-${UUID.randomUUID()}"
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            val key = KeyGenerator.getInstance("AES", "AndroidKeyStore").apply { init(DeviceUnlockKeyPolicy.parameters(alias)) }.generateKey()
            val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, key) }
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val encrypted = frameworkOperation(scenario, cipher, approval) {
                    it.updateAAD("synthetic-binding".encodeToByteArray())
                    it.doFinal(byteArrayOf(1, 2, 3))
                }
                assertNull(encrypted.failure, encrypted.failure)
                val ciphertext = checkNotNull(encrypted.output)
                try {
                    val decrypt = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, cipher.iv)) }
                    val opened = frameworkOperation(scenario, decrypt, approval) {
                        it.updateAAD("synthetic-binding".encodeToByteArray())
                        it.doFinal(ciphertext)
                    }
                    assertNull(opened.failure, opened.failure)
                    val plaintext = checkNotNull(opened.output)
                    try { assertArrayEquals(byteArrayOf(1, 2, 3), plaintext) } finally { plaintext.fill(0) }

                    // Prompt success authorizes one operation, not every later use of this key.
                    assertTrue(runCatching {
                        Cipher.getInstance("AES/GCM/NoPadding").apply {
                            init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, cipher.iv))
                            updateAAD("synthetic-binding".encodeToByteArray())
                        }.doFinal(ciphertext)
                    }.isFailure)

                    val wrongContext = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, cipher.iv)) }
                    val rejected = frameworkOperation(scenario, wrongContext, approval) {
                        it.updateAAD("different-synthetic-binding".encodeToByteArray())
                        it.doFinal(ciphertext)
                    }
                    assertNull(rejected.output)
                    assertTrue("Authenticated context mismatch must fail", rejected.failure?.contains("AEADBadTagException") == true)
                } finally { ciphertext.fill(0) }
            }
        } finally { if (keyStore.containsAlias(alias)) keyStore.deleteEntry(alias) }
    }

    @Test @RequiresDisposableCredential @SdkSuppress(minSdkVersion = 31)
    fun frameworkPreAuthenticationAadPoisonsThePendingOperation() {
        val approval = promptApproval()
        val alias = "passkey-compass-early-aad-${UUID.randomUUID()}"
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            val key = KeyGenerator.getInstance("AES", "AndroidKeyStore").apply { init(DeviceUnlockKeyPolicy.parameters(alias)) }.generateKey()
            val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
                init(Cipher.ENCRYPT_MODE, key)
                // Deliberate old ordering, isolated to this regression control.
                updateAAD("synthetic-binding".encodeToByteArray())
            }
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val rejected = frameworkOperation(scenario, cipher, approval) { it.doFinal(byteArrayOf(1, 2, 3)) }
                assertNull(rejected.output)
                assertTrue("Early AAD must expose the cached authorization failure", rejected.failure?.contains("IllegalBlockSizeException; cause=KeyStoreException") == true)
            }
        } finally { if (keyStore.containsAlias(alias)) keyStore.deleteEntry(alias) }
    }

    @Test @RequiresDisposableCredential
    fun realCredentialPromptSetsUpAndReopensAnEncryptedVault() {
        val approval = promptApproval()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        // Setup's legacy alias is fixed. Refuse to touch it if it already belongs to an install.
        require(!keyStore.containsAlias(VaultBinding.LEGACY_KEY_ALIAS)) { "Setup fixture needs an unused legacy alias; use a clean test installation" }
        val root = File(context.noBackupFilesDir, "setup-prompt-test-${UUID.randomUUID()}")
        check(root.mkdir())
        val storage = LocalVaultStorage(root)
        var setupStarted = false
        var ownedSession: VaultSession? = null
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var manager: DeviceUnlockManager
            try {
                scenario.onActivity { manager = DeviceUnlockManager(it, storage) }
                assertEquals(VaultAccessState.NotConfigured, manager.accessState())
                val setupResult = AtomicReference<DeviceAuthenticator.Result>()
                val setupDone = CountDownLatch(1)
                scenario.onActivity {
                    setupStarted = true
                    manager.authenticate(UnlockMethod.DEVICE_CREDENTIAL, DeviceAuthenticator.Operation.SETUP) { setupResult.set(it); setupDone.countDown() }
                }
                approvePrompt(approval)
                assertTrue("Setup callback absent", setupDone.await(approval.waitSeconds, TimeUnit.SECONDS))
                assertTrue("Authenticated setup failed", setupResult.get() is DeviceAuthenticator.Result.Success)
                val setup = setupResult.get() as DeviceAuthenticator.Result.Success
                ownedSession = setup.session
                assertTrue(setup.preferenceRemembered)
                val entry = VaultEntry(VaultEntryId.random(), "Synthetic setup account", "learner@example.test", "fake-setup-password", "Synthetic test notes only", 1_000, 1_000)
                runBlocking { storage.open(setup.session).save(entry) }
                setup.session.close()
                ownedSession = null
                assertTrue(runCatching { setup.session.withKey { Unit } }.isFailure)
                val before = storage.activeBinding().snapshotFile.readBytes()

                val unlockedResult = AtomicReference<DeviceAuthenticator.Result>()
                val unlockedDone = CountDownLatch(1)
                scenario.onActivity { manager.authenticate(UnlockMethod.DEVICE_CREDENTIAL, DeviceAuthenticator.Operation.UNLOCK) { unlockedResult.set(it); unlockedDone.countDown() } }
                approvePrompt(approval)
                assertTrue("Unlock callback absent", unlockedDone.await(approval.waitSeconds, TimeUnit.SECONDS))
                assertTrue("Authenticated unlock failed", unlockedResult.get() is DeviceAuthenticator.Result.Success)
                val unlocked = unlockedResult.get() as DeviceAuthenticator.Result.Success
                ownedSession = unlocked.session
                val reopened = runBlocking { storage.open(unlocked.session).get(entry.id) }
                assertEquals(entry, reopened)
                assertArrayEquals(before, storage.activeBinding().snapshotFile.readBytes())
                assertEquals(UnlockMethod.DEVICE_CREDENTIAL, LocalVaultStorage(root).preferredUnlockMethod())
            } finally {
                ownedSession?.close()
                if (setupStarted) {
                    scenario.onActivity { manager.cancelAuthentication() }
                    if (keyStore.containsAlias(VaultBinding.LEGACY_KEY_ALIAS)) keyStore.deleteEntry(VaultBinding.LEGACY_KEY_ALIAS)
                }
                root.deleteRecursively()
            }
        }
    }

    @Test @RequiresDisposableCredential
    fun realCredentialPromptRestoresUnlocksAndRemembersWithoutReplacingItsKey() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val approval = promptApproval()
        val root = File(instrumentation.targetContext.noBackupFilesDir, "real-prompt-test-${UUID.randomUUID()}")
        check(root.mkdir())
        val storage = LocalVaultStorage(root)
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        var ownedAlias: String? = null
        var ownedSession: VaultSession? = null
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var manager: DeviceUnlockManager
            var managerReady = false
            try {
                val restored = AtomicReference<DeviceVaultRestorer.Result>()
                val restoreDone = CountDownLatch(1)
                val kit = SamplePracticeBackup().createSample()
                val secret = RecoveryKeyCodec.decode(checkNotNull(kit.consumeKeyDisplay()))
                val snapshot = try { BackupRestoreService().openSnapshot(kit.encryptedBackup, secret) }
                    finally { secret.fill(0); kit.close() }
                scenario.onActivity { activity ->
                    manager = DeviceUnlockManager(activity, storage)
                    managerReady = true
                    val target = manager.captureRestoreTarget()
                    manager.restore(snapshot, target, UnlockMethod.DEVICE_CREDENTIAL, target.requiresReplacement) { restored.set(it); restoreDone.countDown() }
                }
                approvePrompt(approval)
                assertTrue("Restore callback did not arrive", restoreDone.await(approval.waitSeconds, TimeUnit.SECONDS))
                assertEquals(DeviceVaultRestorer.Result.Activated, restored.get())
                ownedAlias = storage.activeBinding().keyAlias
                assertTrue(snapshot.all { it == 0.toByte() })
                assertEquals(UnlockMethod.DEVICE_CREDENTIAL, LocalVaultStorage(root).preferredUnlockMethod())
                val before = storage.activeBinding().snapshotFile.readBytes()
                for (operation in listOf(DeviceAuthenticator.Operation.UNLOCK, DeviceAuthenticator.Operation.CHANGE_PREFERENCE)) {
                    val result = AtomicReference<DeviceAuthenticator.Result>()
                    val done = CountDownLatch(1)
                    scenario.onActivity { manager.authenticate(UnlockMethod.DEVICE_CREDENTIAL, operation) { result.set(it); done.countDown() } }
                    approvePrompt(approval)
                    assertTrue("Unlock callback did not arrive", done.await(approval.waitSeconds, TimeUnit.SECONDS))
                    assertTrue("Authenticated operation failed", result.get() is DeviceAuthenticator.Result.Success)
                    val success = result.get() as DeviceAuthenticator.Result.Success
                    ownedSession = success.session
                    assertTrue(success.preferenceRemembered)
                    storage.validate(success.session)
                    assertEquals(listOf("Sample mail", "Sample shopping"), runBlocking { storage.open(success.session).listSummaries("").map { it.title } })
                    assertEquals(ownedAlias, storage.activeBinding().keyAlias)
                    assertArrayEquals(before, storage.activeBinding().snapshotFile.readBytes())
                    success.session.close()
                    ownedSession = null
                }
                keyStore.deleteEntry(checkNotNull(ownedAlias))
                scenario.onActivity { assertEquals(VaultAccessState.RecoveryRequired, manager.accessState()) }
                assertArrayEquals(before, storage.activeBinding().snapshotFile.readBytes())
            } finally {
                scenario.onActivity { if (managerReady) manager.cancelAuthentication() }
                ownedSession?.close()
                ownedAlias?.let { if (keyStore.containsAlias(it)) keyStore.deleteEntry(it) }
                // On failure before callback, remove only unique aliases belonging to this fixture.
                root.resolve("vault-generations").listFiles().orEmpty().forEach { directory ->
                    if (Regex("[0-9a-f]{32}").matches(directory.name)) {
                        val alias = "passkey_compass_restore_${directory.name}_v1"
                        if (keyStore.containsAlias(alias)) keyStore.deleteEntry(alias)
                    }
                }
                root.deleteRecursively()
            }
        }
    }

    private class PromptApproval(val syntheticPin: String?, val waitSeconds: Long) {
        override fun toString() = "PromptApproval(<redacted>)"
    }

    private fun promptApproval(): PromptApproval {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val arguments = InstrumentationRegistry.getArguments()
        val pin = arguments.getString("syntheticCredentialPin")
        val manual = arguments.getString("manualAuthentication") == "true"
        require(instrumentation.targetContext.getSystemService(KeyguardManager::class.java).isDeviceSecure) { "Configure a secure screen lock on the test device first" }
        if (manual) {
            require(pin == null) { "Manual authentication must not receive a credential argument" }
            return PromptApproval(null, 120)
        }
        require(Build.HARDWARE in setOf("ranchu", "goldfish")) { "Automatic credential input is restricted to emulator hardware" }
        require(pin != null && pin.length in 4..16 && pin.all { it in '0'..'9' }) { "Supply a disposable emulator PIN, or select manual authentication" }
        return PromptApproval(pin, 30)
    }

    private fun approvePrompt(approval: PromptApproval) {
        approval.syntheticPin?.let(::confirmCredential)
        // Manual mode waits for the person to approve Android's own prompt.
    }

    private class FrameworkOutcome(val output: ByteArray?, val failure: String?)

    private fun frameworkOperation(
        scenario: ActivityScenario<MainActivity>,
        cipher: Cipher,
        approval: PromptApproval,
        action: (Cipher) -> ByteArray,
    ): FrameworkOutcome {
        val done = CountDownLatch(1)
        val output = AtomicReference<ByteArray>()
        val failure = AtomicReference<String>()
        var signal: android.os.CancellationSignal? = null
        try {
            scenario.onActivity { activity ->
                signal = android.os.CancellationSignal()
                android.hardware.biometrics.BiometricPrompt.Builder(activity)
                    .setTitle("Synthetic crypto binding comparison")
                    .setAllowedAuthenticators(android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                    .build().authenticate(android.hardware.biometrics.BiometricPrompt.CryptoObject(cipher), signal, activity.mainExecutor,
                        object : android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
                            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) { failure.set("Framework prompt error $errorCode"); done.countDown() }
                            override fun onAuthenticationSucceeded(result: android.hardware.biometrics.BiometricPrompt.AuthenticationResult) {
                                try { output.set(action(checkNotNull(result.cryptoObject?.cipher))) }
                                catch (error: Exception) { failure.set("Framework crypto rejected: ${error.javaClass.simpleName}; cause=${error.cause?.javaClass?.simpleName}") }
                                finally { done.countDown() }
                            }
                        })
            }
            approvePrompt(approval)
            assertTrue("Framework callback absent", done.await(approval.waitSeconds, TimeUnit.SECONDS))
            return FrameworkOutcome(output.get(), failure.get())
        } finally { signal?.cancel() }
    }

    private fun confirmCredential(pin: String) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        val automation = instrumentation.uiAutomation
        val deadline = SystemClock.elapsedRealtime() + 20_000
        var focusedPrompt = false
        while (!focusedPrompt && SystemClock.elapsedRealtime() < deadline) {
            // Secure credential windows may be omitted from accessibility entirely.
            // This opt-in emulator fixture inspects shell window metadata, never credential text.
            focusedPrompt = ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand("dumpsys window displays")).bufferedReader().use { reader ->
                reader.lineSequence().any { it.contains("mCurrentFocus=") && it.contains("BiometricPrompt") }
            }
            if (!focusedPrompt) SystemClock.sleep(100)
        }
        assertTrue("System credential prompt did not receive focus", focusedPrompt)
        device.waitForIdle()
        SystemClock.sleep(500)
        // System owns all credential input. No value is entered into an app field or logged.
        pin.forEach { digit -> assertTrue("System key injection failed", device.pressKeyCode(KeyEvent.KEYCODE_0 + digit.digitToInt())) }
        assertTrue("System confirmation key injection failed", device.pressKeyCode(KeyEvent.KEYCODE_ENTER))
    }
}
