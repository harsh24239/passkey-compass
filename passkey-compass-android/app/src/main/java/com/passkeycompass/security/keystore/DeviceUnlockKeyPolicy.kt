package com.passkeycompass.security.keystore

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties

/** Compatible per-operation policy; selecting a preferred prompt does not restrict this key. */
object DeviceUnlockKeyPolicy {
    fun parameters(alias: String): KeyGenParameterSpec = KeyGenParameterSpec.Builder(
        alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
    )
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setKeySize(256)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        .setRandomizedEncryptionRequired(true)
        .setUserAuthenticationRequired(true)
        .setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG or KeyProperties.AUTH_DEVICE_CREDENTIAL)
        .setInvalidatedByBiometricEnrollment(true)
        .build()
}
