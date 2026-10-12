package com.passkeycompass.ui.authentication

import com.passkeycompass.domain.UnlockMethod
import com.passkeycompass.domain.AutoLockTimeout
import com.passkeycompass.domain.VaultAccessState
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.security.authentication.DeviceAuthenticator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.ExperimentalCoroutinesApi

@OptIn(ExperimentalCoroutinesApi::class)
class AuthenticationViewModelTest {
    @Test
    fun `backgrounding cancels setup and ignores a late success`() {
        val viewModel = AuthenticationViewModel(VaultAccessState.NotConfigured)
        val authenticator = FakeAuthenticator()
        viewModel.onStart()
        viewModel.continueSetup()
        viewModel.authenticate(authenticator)

        assertTrue(viewModel.state.value.isAuthenticating)
        viewModel.onStop()
        authenticator.succeed()

        assertEquals(AuthenticationScreen.WELCOME, viewModel.state.value.screen)
        assertFalse(viewModel.state.value.isAuthenticating)
        assertTrue(authenticator.wasCancelled)
        assertEquals(null, viewModel.state.value.navigationSession)
        assertTrue(authenticator.lastSession?.isClosed == true)
    }

    @Test
    fun `successful unlock creates a navigation session and lock revokes it`() {
        val viewModel = AuthenticationViewModel(VaultAccessState.Locked)
        val authenticator = FakeAuthenticator()
        viewModel.onStart()
        viewModel.authenticate(authenticator)
        authenticator.succeed()

        assertEquals(AuthenticationScreen.UNLOCKED, viewModel.state.value.screen)
        assertNotNull(viewModel.state.value.navigationSession)
        assertEquals(UnlockMethod.BIOMETRIC, viewModel.state.value.preferredMethod)

        viewModel.lock()

        assertEquals(AuthenticationScreen.LOCKED, viewModel.state.value.screen)
        assertEquals(null, viewModel.state.value.navigationSession)
        assertTrue(authenticator.lastSession?.isClosed == true)
    }

    @Test
    fun `failed recovery authentication enters recovery required and revokes navigation`() {
        val viewModel = AuthenticationViewModel(VaultAccessState.Locked)
        val authenticator = FakeAuthenticator()
        viewModel.onStart()
        viewModel.authenticate(authenticator)
        authenticator.fail(recoveryRequired = true)

        assertEquals(AuthenticationScreen.RECOVERY_REQUIRED, viewModel.state.value.screen)
        assertEquals(null, viewModel.state.value.navigationSession)
        assertEquals("Recovery is required", viewModel.state.value.errorMessage)
    }

    @Test
    fun `foreground inactivity locks and closes the session`() {
        val clock = FakeClock()
        val viewModel = AuthenticationViewModel(
            initialAccess = VaultAccessState.Locked,
            initialAutoLockTimeout = AutoLockTimeout.ONE_MINUTE,
            clock = clock,
        )
        val authenticator = FakeAuthenticator()
        viewModel.onStart()
        viewModel.authenticate(authenticator)
        authenticator.succeed()

        clock.nowMillis = AutoLockTimeout.ONE_MINUTE.durationMillis
        viewModel.checkAutoLock()

        assertEquals(AuthenticationScreen.LOCKED, viewModel.state.value.screen)
        assertTrue(authenticator.lastSession?.isClosed == true)
    }

    @Test
    fun `restored selection reconciles first run and recovery state but never unlocks`() {
        for (initial in listOf(VaultAccessState.NotConfigured, VaultAccessState.RecoveryRequired)) {
            val model = AuthenticationViewModel(initial)
            model.onVaultRestored(UnlockMethod.DEVICE_CREDENTIAL)
            assertEquals(AuthenticationScreen.LOCKED, model.state.value.screen)
            assertEquals(UnlockMethod.DEVICE_CREDENTIAL, model.state.value.selectedMethod)
            assertEquals(null, model.activeSessionOrNull())
            assertEquals(null, model.state.value.navigationSession)
            model.lock()
            assertEquals(AuthenticationScreen.LOCKED, model.state.value.screen)
        }
    }

    @Test
    fun `resume discovers a committed generation even if its completion callback was lost`() {
        val model = AuthenticationViewModel(VaultAccessState.NotConfigured)
        model.onStop()
        model.refreshAccess(VaultAccessState.Locked)
        model.onStart()
        assertEquals(AuthenticationScreen.LOCKED, model.state.value.screen)
        assertEquals(null, model.activeSessionOrNull())
        model.onStop()
        assertEquals(AuthenticationScreen.LOCKED, model.state.value.screen)
    }

    @Test fun `fresh process reads preferred prompt but never restores authorization`() {
        val model = AuthenticationViewModel(VaultAccessState.Locked, initialPreferredMethod = UnlockMethod.DEVICE_CREDENTIAL)
        assertEquals(UnlockMethod.DEVICE_CREDENTIAL, model.state.value.selectedMethod)
        assertEquals(AuthenticationScreen.LOCKED, model.state.value.screen)
        assertEquals(null, model.activeSessionOrNull())
        assertEquals(null, model.state.value.navigationSession)
    }

    @Test fun `one off alternative unlock does not replace the saved prompt preference`() {
        val model = AuthenticationViewModel(VaultAccessState.Locked, initialPreferredMethod = UnlockMethod.DEVICE_CREDENTIAL)
        val authenticator = FakeAuthenticator()
        model.onStart()
        model.selectMethod(UnlockMethod.BIOMETRIC)
        model.authenticate(authenticator)
        authenticator.succeed()
        assertEquals(DeviceAuthenticator.Operation.UNLOCK, authenticator.operation)
        assertEquals(UnlockMethod.DEVICE_CREDENTIAL, model.state.value.preferredMethod)
        model.lock()
        assertEquals(UnlockMethod.DEVICE_CREDENTIAL, model.state.value.selectedMethod)
    }

    @Test fun `changing a preference uses a fresh authorized operation and failed change preserves old choice`() {
        val model = AuthenticationViewModel(VaultAccessState.Locked)
        val authenticator = FakeAuthenticator()
        model.onStart()
        model.authenticate(authenticator)
        authenticator.succeed()
        model.changeUnlockMethod()
        model.selectMethod(UnlockMethod.DEVICE_CREDENTIAL)
        model.authenticate(authenticator)
        assertEquals(DeviceAuthenticator.Operation.CHANGE_PREFERENCE, authenticator.operation)
        authenticator.fail(recoveryRequired = false)
        assertEquals(UnlockMethod.BIOMETRIC, model.state.value.preferredMethod)
        model.authenticate(authenticator)
        authenticator.succeed()
        assertEquals(UnlockMethod.DEVICE_CREDENTIAL, model.state.value.preferredMethod)
        assertTrue(model.state.value.openSettings)
        model.lock()
    }

    @Test fun `unconfirmed preference persistence is visible without losing the valid session`() {
        val model = AuthenticationViewModel(VaultAccessState.NotConfigured)
        val authenticator = FakeAuthenticator()
        model.onStart()
        model.continueSetup()
        model.selectMethod(UnlockMethod.DEVICE_CREDENTIAL)
        model.authenticate(authenticator)
        authenticator.succeed(preferenceRemembered = false)
        assertNotNull(model.activeSessionOrNull())
        assertNotNull(model.state.value.preferenceNotice)
        model.onStop()
        model.refreshAccess(VaultAccessState.Locked, UnlockMethod.BIOMETRIC)
        assertEquals(UnlockMethod.BIOMETRIC, model.state.value.selectedMethod)
        assertEquals(null, model.activeSessionOrNull())
    }

    @Test fun `vault erase requires a fresh operation then returns to first run`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val model = AuthenticationViewModel(VaultAccessState.Locked)
            val authenticator = FakeAuthenticator()
            model.onStart()
            model.authenticate(authenticator)
            authenticator.succeed()
            var erased = false

            model.authenticateForErase(authenticator) { erased = true }
            assertEquals(DeviceAuthenticator.Operation.ERASE, authenticator.operation)
            authenticator.succeed()
            runCurrent()

            assertTrue(erased)
            assertEquals(AuthenticationScreen.WELCOME, model.state.value.screen)
            assertEquals(null, model.activeSessionOrNull())
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class FakeAuthenticator : DeviceAuthenticator {
        private var callback: ((DeviceAuthenticator.Result) -> Unit)? = null
        var wasCancelled = false
            private set
        var operation: DeviceAuthenticator.Operation? = null

        override fun authenticate(
            method: UnlockMethod,
            operation: DeviceAuthenticator.Operation,
            onResult: (DeviceAuthenticator.Result) -> Unit,
        ): DeviceAuthenticator.Cancellation {
            this.operation = operation
            callback = onResult
            return DeviceAuthenticator.Cancellation {
                wasCancelled = true
                // Keep the callback to model a platform callback racing cancellation.
            }
        }

        fun succeed(preferenceRemembered: Boolean = true) {
            lastSession = VaultSession.open(ByteArray(VaultSession.KEY_BYTES) { 7 })
            callback?.invoke(DeviceAuthenticator.Result.Success(lastSession!!, preferenceRemembered))
        }

        var lastSession: VaultSession? = null

        fun fail(recoveryRequired: Boolean) {
            callback?.invoke(DeviceAuthenticator.Result.Failure("Recovery is required", recoveryRequired))
        }
    }

    private class FakeClock(var nowMillis: Long = 0L) : MonotonicClock {
        override fun nowMillis(): Long = this.nowMillis
    }
}
