package com.passkeycompass.verification

import android.Manifest
import android.app.KeyguardManager
import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Process
import androidx.biometric.BiometricManager
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Shell-protected observation/icon rendering and abrupt self-death; no auth/vault mutation. */
class VerificationProbeProvider : ContentProvider() {
    override fun onCreate(): Boolean { VerificationActivity.requireVerificationPackage(checkNotNull(context)); return true }

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle {
        val context = checkNotNull(context)
        context.enforceCallingOrSelfPermission(Manifest.permission.DUMP, "Verification observation requires shell/system access")
        val done = CountDownLatch(1)
        var result: Bundle? = null
        var failure: Throwable? = null
        Handler(Looper.getMainLooper()).post {
            try {
                result = when (method) {
                    "state" -> VerificationActivity.observe(context)
                    "capabilities" -> Bundle().apply {
                        val manager = BiometricManager.from(context)
                        putInt("strong_biometric_status", manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG))
                        putInt("credential_status", manager.canAuthenticate(BiometricManager.Authenticators.DEVICE_CREDENTIAL))
                        putBoolean("device_secure", context.getSystemService(KeyguardManager::class.java).isDeviceSecure)
                    }
                    "terminate" -> {
                        val pid = Process.myPid()
                        check(arg?.toIntOrNull() == pid) { "Refusing a stale/invalid target PID" }
                        // Reply before abrupt SIGKILL; do not finish the Activity or revoke state here.
                        Handler(Looper.getMainLooper()).postDelayed({ Process.killProcess(pid) }, 500)
                        Bundle().apply { putInt("pid", pid); putBoolean("termination_scheduled", true) }
                    }
                    "render_icon" -> {
                        val bitmap = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888)
                        try {
                            val drawable = context.packageManager.getApplicationIcon(context.applicationInfo)
                            drawable.setBounds(0, 0, 512, 512)
                            drawable.draw(Canvas(bitmap))
                            val destination = File(checkNotNull(context.externalCacheDir), "launcher-icon.png")
                            destination.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
                            Bundle().apply { putBoolean("rendered", true) }
                        } finally { bitmap.recycle() }
                    }
                    else -> error("Unknown verification observation method")
                }
            } catch (error: Throwable) { failure = error } finally { done.countDown() }
        }
        check(done.await(10, TimeUnit.SECONDS)) { "Observation main-thread timeout" }
        failure?.let { throw IllegalStateException("Observation failed", it) }
        return checkNotNull(result)
    }

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
}
