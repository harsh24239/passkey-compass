package com.passkeycompass.security.keystore

import com.passkeycompass.data.vault.VaultKeyAliases
import com.passkeycompass.data.vault.VaultBinding
import java.security.KeyStore

/** App-namespaced alias inventory/deletion only; never reads key material. */
class AndroidVaultKeyAliases : VaultKeyAliases {
    private fun store() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    override fun aliases(): Set<String> {
        val result = mutableSetOf<String>()
        val names = store().aliases()
        while (names.hasMoreElements()) {
            check(result.size < 1024) { "Key inventory exceeds supported bound" }
            result += names.nextElement()
        }
        return result
    }
    override fun delete(alias: String) {
        require(alias == VaultBinding.LEGACY_KEY_ALIAS || Regex("passkey_compass_restore_[0-9a-f]{32}_v1").matches(alias))
        store().run {
            deleteEntry(alias)
            check(!containsAlias(alias)) { "Device key deletion was not confirmed" }
        }
    }
}
