package com.passkeycompass.domain.vault

/**
 * Session-scoped contract for the local vault.
 *
 * Implementations must be created only after the caller has an authorized
 * vault session. The contract intentionally exposes summaries for list/search
 * so callers do not load passwords and notes for every row.
 */
interface VaultRepository {
    suspend fun listSummaries(query: String = ""): List<VaultEntrySummary>

    suspend fun get(id: VaultEntryId): VaultEntry?

    suspend fun save(entry: VaultEntry)

    suspend fun delete(id: VaultEntryId)
}
