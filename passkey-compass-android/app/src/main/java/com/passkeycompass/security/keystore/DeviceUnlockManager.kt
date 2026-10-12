package com.passkeycompass.security.keystore

import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.passkeycompass.core.crypto.VaultKeyEnvelope
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.vault.LocalVaultStorage
import com.passkeycompass.data.vault.DirectorySync
import com.passkeycompass.data.vault.VaultBinding
import com.passkeycompass.data.vault.RestoreGeneration
import com.passkeycompass.data.vault.RestoreTargetChangedException
import com.passkeycompass.data.vault.RestoreActivationUncertainException
import com.passkeycompass.domain.UnlockMethod
import com.passkeycompass.domain.VaultAccessState
import com.passkeycompass.security.authentication.DeviceAuthenticator
import com.passkeycompass.security.authentication.DeviceAuthenticator.Operation
import com.passkeycompass.security.authentication.DeviceAuthenticator.Result
import com.passkeycompass.security.authentication.DeviceVaultRestorer
import com.passkeycompass.security.authentication.RestoreTarget
import com.passkeycompass.security.authentication.DeviceVaultRestorer.Result as RestoreResult
import com.passkeycompass.security.authentication.DeviceVaultRestorer.Problem as DeviceRestoreProblem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.DataInputStream
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.BadPaddingException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Device-bound local unlock foundation.
 *
 * The authenticated Keystore operation now protects a fresh random local vault
 * key in a strict envelope. The envelope is only the key-at-rest boundary; it
 * is not the vault database or the portable backup format. A successful result
 * owns a short-lived [VaultSession] that the application must close on lock.
 */
class DeviceUnlockManager(
    private val activity: FragmentActivity,
    private val vaultStorage: LocalVaultStorage,
) : DeviceAuthenticator, DeviceVaultRestorer {
    private val appContext = activity.applicationContext
    private val legacyMarkerFile = appContext.noBackupFilesDir.resolve("device-unlock-marker.v1")
    private var activeCancellation: DeviceAuthenticator.Cancellation? = null
    private val secureRandom = SecureRandom()

    fun cancelAuthentication() { activeCancellation?.cancel() }

    fun accessState(): VaultAccessState = try {
        val binding = vaultStorage.activeBinding()
        val keyExists = keyStore().containsAlias(binding.keyAlias)
        val envelopeExists = binding.envelopeFile.exists()
        val vaultExists = vaultStorage.exists()
        when {
            binding.generationId == null && legacyMarkerFile.exists() -> VaultAccessState.RecoveryRequired
            binding.generationId == null && !envelopeExists && !keyExists && !vaultExists -> VaultAccessState.NotConfigured
            binding.envelopeFile.isFile && keyExists && vaultExists -> VaultAccessState.Locked
            else -> VaultAccessState.RecoveryRequired
        }
    } catch (_: Exception) {
        VaultAccessState.RecoveryRequired
    }

    override fun captureRestoreTarget(): RestoreTarget = RestoreTarget(
        storage = vaultStorage.generations.captureTarget(),
        requiresReplacement = accessState() != VaultAccessState.NotConfigured,
    )

    override fun restore(
        snapshot: ByteArray,
        target: RestoreTarget,
        method: UnlockMethod,
        replacementConfirmed: Boolean,
        onResult: (RestoreResult) -> Unit,
    ): DeviceAuthenticator.Cancellation {
        cancelAuthentication()
        val generation = RestoreGeneration.create()
        var finished = false
        var createdKey = false
        var prompt: BiometricPrompt? = null
        var worker: Job? = null
        var workerOwnsBuffers = false
        var session: VaultSession? = null
        var envelope: ByteArray? = null

        fun cleanupBeforeWorker() {
            session?.close()
            snapshot.fill(0)
            envelope?.fill(0)
            if (createdKey) runCatching { keyStore().deleteEntry(generation.keyAlias) }
        }
        val cancellation = DeviceAuthenticator.Cancellation {
            if (!finished) {
                finished = true
                activeCancellation = null
                prompt?.cancelAuthentication()
                worker?.cancel()
                session?.close() // Orders revocation against the pointer commit.
                if (!workerOwnsBuffers) cleanupBeforeWorker()
            }
        }
        activeCancellation = cancellation
        fun finish(result: RestoreResult) {
            if (finished) return
            finished = true
            activeCancellation = null
            onResult(result)
        }
        fun authenticationFailed() {
            cleanupBeforeWorker()
            finish(RestoreResult.Failure(DeviceRestoreProblem.AUTHENTICATION))
        }

        try {
            require(!target.requiresReplacement || replacementConfirmed)
            if (captureRestoreTarget() != target) {
                cleanupBeforeWorker()
                finish(RestoreResult.Failure(DeviceRestoreProblem.TARGET_CHANGED))
                return cancellation
            }
            val allowed = when (method) {
                UnlockMethod.BIOMETRIC -> BiometricManager.Authenticators.BIOMETRIC_STRONG
                UnlockMethod.DEVICE_CREDENTIAL -> BiometricManager.Authenticators.DEVICE_CREDENTIAL
            }
            if (BiometricManager.from(activity).canAuthenticate(allowed) != BiometricManager.BIOMETRIC_SUCCESS) {
                authenticationFailed()
                return cancellation
            }
            check(!keyStore().containsAlias(generation.keyAlias))
            val key = getOrCreateKey(generation.keyAlias) { createdKey = true }
            check(createdKey) { "Restore must use a fresh key alias" }
            val cipher = Cipher.getInstance(TRANSFORMATION).apply {
                init(Cipher.ENCRYPT_MODE, key)
            }
            val info = BiometricPrompt.PromptInfo.Builder()
                .setTitle("Authorize vault restore")
                .setSubtitle("Set up unlock on this phone")
                .setDescription("Protect the restored vault with this phone's authentication. Your backup recovery key is separate.")
                .setAllowedAuthenticators(allowed)
                .apply { if (method == UnlockMethod.BIOMETRIC) setNegativeButtonText("Cancel") }
                .build()
            prompt = BiometricPrompt(activity, object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (!finished && !workerOwnsBuffers) authenticationFailed()
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    if (finished || workerOwnsBuffers) return
                    try {
                        val authenticated = checkNotNull(result.cryptoObject?.cipher)
                        // updateAAD is a Keystore operation too. Before prompt authorization
                        // its denial can be cached by the provider and poison doFinal.
                        authenticated.updateAAD(ENVELOPE_ASSOCIATED_DATA)
                        val vaultKey = ByteArray(VaultKeyEnvelope.KEY_BYTES).also(secureRandom::nextBytes)
                        try {
                            val plaintext = VaultKeyEnvelope.encode(vaultKey)
                            try {
                                val wrapped = authenticated.doFinal(plaintext)
                                try {
                                    require(authenticated.iv.size == GCM_IV_BYTES)
                                    envelope = byteArrayOf(1) + authenticated.iv + wrapped
                                } finally { wrapped.fill(0) }
                            } finally { plaintext.fill(0) }
                            session = VaultSession.open(vaultKey)
                        } finally { vaultKey.fill(0) }
                        val authorized = checkNotNull(session)
                        val wrappedEnvelope = checkNotNull(envelope)
                        workerOwnsBuffers = true
                        worker = activity.lifecycleScope.launch(start = CoroutineStart.UNDISPATCHED) {
                            var retainGeneration = false
                            var terminal: RestoreResult? = null
                            try {
                                withContext(Dispatchers.IO) {
                                    val context = coroutineContext
                                    val staged = vaultStorage.generations.stage(generation, snapshot, authorized, wrappedEnvelope, method) { context.ensureActive() }
                                    try {
                                        vaultStorage.generations.activate(staged, target.storage, replacementConfirmed, authorized) { context.ensureActive() }
                                        retainGeneration = true
                                    } catch (error: RestoreActivationUncertainException) {
                                        // Set inside IO even when cancellation masks its exception on return.
                                        retainGeneration = true
                                        throw error
                                    }
                                }
                                terminal = RestoreResult.Activated
                            } catch (error: CancellationException) {
                                throw error
                            } catch (_: RestoreActivationUncertainException) {
                                terminal = RestoreResult.Failure(DeviceRestoreProblem.ACTIVATION_UNCERTAIN)
                            } catch (_: RestoreTargetChangedException) {
                                terminal = RestoreResult.Failure(DeviceRestoreProblem.TARGET_CHANGED)
                            } catch (_: Exception) {
                                terminal = RestoreResult.Failure(DeviceRestoreProblem.STORAGE)
                            } finally {
                                authorized.close()
                                snapshot.fill(0)
                                wrappedEnvelope.fill(0)
                                if (!retainGeneration) {
                                    withContext(NonCancellable + Dispatchers.IO) {
                                        val discarded = runCatching { vaultStorage.generations.discard(generation) }.isSuccess
                                        if (discarded && createdKey) runCatching { keyStore().deleteEntry(generation.keyAlias) }
                                    }
                                }
                            }
                            finish(terminal)
                        }
                    } catch (_: Exception) {
                        if (!workerOwnsBuffers) authenticationFailed()
                    }
                }
            })
            prompt.authenticate(info, BiometricPrompt.CryptoObject(cipher))
        } catch (_: Exception) {
            prompt?.cancelAuthentication()
            if (!workerOwnsBuffers) authenticationFailed()
        }
        return cancellation
    }

    override fun authenticate(
        method: UnlockMethod,
        operation: Operation,
        onResult: (Result) -> Unit,
    ): DeviceAuthenticator.Cancellation {
        cancelAuthentication()
        var finished = false
        var prompt: BiometricPrompt? = null
        var createdSetupKey = false
        var attemptBinding: VaultBinding? = null
        fun discardUncommittedSetupKey() {
            // Only roll back a key created by THIS attempt, never an existing alias.
            val binding = attemptBinding
            if (createdSetupKey && binding != null && !binding.envelopeFile.exists()) {
                runCatching { keyStore().deleteEntry(binding.keyAlias) }
            }
        }
        val cancellation = DeviceAuthenticator.Cancellation {
            if (!finished) {
                finished = true // Suppress late callbacks before cancelling the system prompt.
                activeCancellation = null
                prompt?.cancelAuthentication()
                discardUncommittedSetupKey()
            }
        }
        activeCancellation = cancellation
        fun finish(result: Result) {
            if (finished) {
                if (result is Result.Success) result.session.close()
                return
            }
            finished = true
            activeCancellation = null
            if (result is Result.Failure) discardUncommittedSetupKey()
            onResult(result)
        }
        try {
        // Never rewrite a configured or mismatched key/envelope/vault generation.
        val expectedState = if (operation == Operation.SETUP) VaultAccessState.NotConfigured else VaultAccessState.Locked
        if (accessState() != expectedState) {
            finish(Result.Failure("Local unlock is already configured or needs recovery.", recoveryRequired = true))
            return cancellation
        }
        val allowedAuthenticators = when (method) {
            UnlockMethod.BIOMETRIC -> BiometricManager.Authenticators.BIOMETRIC_STRONG
            UnlockMethod.DEVICE_CREDENTIAL -> BiometricManager.Authenticators.DEVICE_CREDENTIAL
        }
        val capability = BiometricManager.from(activity).canAuthenticate(allowedAuthenticators)
        if (capability != BiometricManager.BIOMETRIC_SUCCESS) {
            finish(Result.Failure(capabilityMessage(capability)))
            return cancellation
        }

        val prepared = try {
            val binding = vaultStorage.activeBinding().also { attemptBinding = it }
            prepareCipher(operation, binding) { createdSetupKey = true }
        } catch (error: KeyPermanentlyInvalidatedException) {
            finish(Result.Failure("This phone's unlock key is no longer available. Use an approved backup to recover the vault.", recoveryRequired = true))
            return cancellation
        } catch (error: Exception) {
            finish(Result.Failure(
                "This phone could not prepare local unlock. No vault data was changed.",
                recoveryRequired = operation != Operation.SETUP,
            ))
            return cancellation
        }

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(
                when (operation) {
                    Operation.SETUP -> "Set up vault unlock"
                    Operation.ERASE -> "Confirm vault erase"
                    else -> "Unlock your vault"
                },
            )
            .setSubtitle("Passkey Compass")
            .setDescription(
                when (method) {
                    UnlockMethod.BIOMETRIC -> if (operation == Operation.ERASE) "Confirm erasing this phone's local vault. External backups are not affected." else "Use a strong biometric on this phone. This is not recovery."
                    UnlockMethod.DEVICE_CREDENTIAL -> if (operation == Operation.ERASE) "Confirm erasing this phone's local vault. External backups are not affected." else "Use this phone's PIN, pattern, or password. This is not recovery."
                },
            )
            .setAllowedAuthenticators(allowedAuthenticators)
            .apply {
                if (method == UnlockMethod.BIOMETRIC) setNegativeButtonText("Cancel")
            }
            .build()

        prompt = BiometricPrompt(
            activity,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    if (finished) return
                    try {
                        val authenticatedCipher = result.cryptoObject?.cipher
                        if (authenticatedCipher == null) {
                            finish(Result.Failure("The system did not return an authenticated operation."))
                            return
                        }
                        val completed = complete(operation, authenticatedCipher, prepared.ciphertext, checkNotNull(attemptBinding), prepared.envelopeDigest)
                        val remembered = if (completed is Result.Success && operation in setOf(Operation.SETUP, Operation.CHANGE_PREFERENCE)) {
                            runCatching { vaultStorage.rememberUnlockMethod(completed.session, method) }.isSuccess
                        } else true
                        finish(if (completed is Result.Success) completed.copy(preferenceRemembered = remembered) else completed)
                    } finally {
                        prepared.ciphertext?.fill(0)
                    }
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    finish(Result.Failure(errString.toString()))
                }
            },
        )
        prompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(prepared.cipher))
        } catch (_: Exception) {
            prompt?.cancelAuthentication()
            finish(Result.Failure("This phone could not start local unlock. No vault data was changed."))
        }
        return cancellation
    }

    private data class PreparedUnlock(val cipher: Cipher, val ciphertext: ByteArray?, val envelopeDigest: String?)

    private fun prepareCipher(operation: Operation, binding: VaultBinding, onSetupKeyCreated: () -> Unit): PreparedUnlock {
        val key = when (operation) {
            Operation.SETUP -> getOrCreateKey(binding.keyAlias, onSetupKeyCreated)
            Operation.UNLOCK, Operation.CHANGE_PREFERENCE, Operation.ERASE -> getExistingKey(binding.keyAlias)
        }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        var ciphertext: ByteArray? = null
        var envelopeDigest: String? = null
        if (operation == Operation.SETUP) {
            cipher.init(Cipher.ENCRYPT_MODE, key)
        } else {
            val encoded = DataInputStream(binding.envelopeFile.inputStream()).use { input ->
                ByteArray(ENVELOPE_FILE_BYTES).also {
                    input.readFully(it)
                    require(input.read() == -1) { "Vault key envelope contains trailing data" }
                }
            }
            try {
                envelopeDigest = VaultBinding.envelopeDigest(encoded)
                require(encoded[0].toInt() == ENVELOPE_FORMAT_VERSION) { "Vault key envelope version is unsupported" }
                val iv = encoded.copyOfRange(1, 1 + GCM_IV_BYTES)
                ciphertext = encoded.copyOfRange(ENVELOPE_HEADER_SIZE, encoded.size)
                cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            } finally {
                encoded.fill(0)
            }
        }
        // Only initialize before the prompt; defer all input (including AAD)
        // until the system returns this authorized CryptoObject.
        return PreparedUnlock(cipher, ciphertext, envelopeDigest)
    }

    private fun complete(operation: Operation, cipher: Cipher, ciphertext: ByteArray?, binding: VaultBinding, envelopeDigest: String?): Result = try {
        check(vaultStorage.activeBinding() == binding) { "Active vault changed during authentication" }
        cipher.updateAAD(ENVELOPE_ASSOCIATED_DATA)
        when (operation) {
            Operation.SETUP -> {
                val vaultKey = ByteArray(VaultKeyEnvelope.KEY_BYTES).also(secureRandom::nextBytes)
                val plaintext = VaultKeyEnvelope.encode(vaultKey)
                val iv = cipher.iv
                try {
                    val encryptedKey = cipher.doFinal(plaintext)
                    try {
                        require(iv.size == GCM_IV_BYTES) { "Unexpected provider IV length" }
                        val session = VaultSession.open(vaultKey)
                        try {
                            // Publish the encrypted empty vault first. The envelope
                            // is the final setup marker. Any interrupted pair fails
                            // closed on the next launch; no old vault is replaced.
                            vaultStorage.initializeNew(session)
                            val envelope = byteArrayOf(ENVELOPE_FORMAT_VERSION.toByte()) + iv + encryptedKey
                            val digest = VaultBinding.envelopeDigest(envelope)
                            writeEnvelope(binding.envelopeFile, envelope)
                            vaultStorage.recordAuthenticatedEnvelope(session, binding, digest)
                            Result.Success(session)
                        } catch (error: Exception) {
                            if (!binding.envelopeFile.exists()) vaultStorage.discardUncommittedInitialization()
                            session.close()
                            throw error
                        }
                    } finally {
                        encryptedKey.fill(0)
                    }
                } finally {
                    plaintext.fill(0)
                    vaultKey.fill(0)
                }
            }

            Operation.UNLOCK, Operation.CHANGE_PREFERENCE, Operation.ERASE -> {
                val plaintext = cipher.doFinal(checkNotNull(ciphertext))
                try {
                    val vaultKey = VaultKeyEnvelope.decode(plaintext)
                    try {
                        val session = VaultSession.open(vaultKey)
                        try {
                            // Authenticate the complete local snapshot before
                            // exposing an unlocked application session.
                            vaultStorage.validate(session)
                            vaultStorage.recordAuthenticatedEnvelope(session, binding, checkNotNull(envelopeDigest))
                            Result.Success(session)
                        } catch (error: Exception) {
                            session.close()
                            throw error
                        }
                    } finally {
                        vaultKey.fill(0)
                    }
                } finally {
                    plaintext.fill(0)
                }
            }
        }
    } catch (error: KeyPermanentlyInvalidatedException) {
        Result.Failure("This phone's unlock key is no longer available. Use an approved backup to recover the vault.", recoveryRequired = true)
    } catch (_: BadPaddingException) {
        Result.Failure("The local key envelope could not be authenticated. No vault data was changed.", recoveryRequired = true)
    } catch (error: Exception) {
        Result.Failure(
            "The local vault could not be authenticated. No vault data was changed.",
            recoveryRequired = operation != Operation.SETUP,
        )
    }

    private fun writeEnvelope(envelopeFile: File, encoded: ByteArray) {
        val parent = envelopeFile.parentFile ?: error("Vault key envelope must have a parent directory")
        require(parent.exists() || parent.mkdirs()) { "Vault key envelope directory could not be created" }
        val temporary = File(parent, ".${envelopeFile.name}.tmp")
        try {
            FileOutputStream(temporary).use { output ->
                output.write(encoded)
                output.fd.sync()
            }
            check(!envelopeFile.exists()) { "The local vault key envelope already exists" }
            Files.move(temporary.toPath(), envelopeFile.toPath(), StandardCopyOption.ATOMIC_MOVE)
            DirectorySync.Android.sync(parent)
        } finally {
            encoded.fill(0)
            if (temporary.exists()) temporary.delete()
        }
    }

    private fun getOrCreateKey(alias: String, onSetupKeyCreated: () -> Unit): SecretKey {
        val existing = keyStore().getKey(alias, null) as? SecretKey
        if (existing != null) return existing
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        generator.init(DeviceUnlockKeyPolicy.parameters(alias))
        return generator.generateKey().also { onSetupKeyCreated() }
    }

    private fun getExistingKey(alias: String): SecretKey =
        (keyStore().getKey(alias, null) as? SecretKey)
            ?: error("The local unlock key is missing")

    private fun keyStore(): KeyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }

    private fun capabilityMessage(code: Int): String = when (code) {
        BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> "This phone has no compatible biometric hardware."
        BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> "The phone's authentication hardware is temporarily unavailable."
        BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> "Set up a strong biometric or secure phone screen lock first."
        BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED -> "The phone requires a security update before local unlock can be used."
        else -> "This phone cannot provide the selected local unlock method."
    }

    private companion object {
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val ENVELOPE_FORMAT_VERSION = 1
        const val GCM_TAG_BITS = 128
        const val GCM_IV_BYTES = 12
        const val ENVELOPE_HEADER_SIZE = 1 + GCM_IV_BYTES
        const val ENVELOPE_FILE_BYTES = ENVELOPE_HEADER_SIZE + VaultKeyEnvelope.ENCODED_BYTES + (GCM_TAG_BITS / 8)
        val ENVELOPE_ASSOCIATED_DATA = "PasskeyCompass.device-vault-key-envelope.v1".encodeToByteArray()
    }
}
