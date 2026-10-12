package com.passkeycompass.data

/**
 * Data-layer alias for the domain vault contract.
 *
 * Concrete implementations must use reviewed encrypted storage and be bound
 * to an authorized session; this module must not grow an in-memory fake
 * repository. The current implementation lives in `data.vault` and is still
 * local-vault foundation work, not the portable backup format.
 */
typealias VaultRepository = com.passkeycompass.domain.vault.VaultRepository
