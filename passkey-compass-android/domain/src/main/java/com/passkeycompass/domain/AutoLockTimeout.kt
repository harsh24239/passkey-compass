package com.passkeycompass.domain

/** Inactivity policy for the foreground vault session. Backgrounding still locks immediately. */
enum class AutoLockTimeout(val durationMillis: Long, val label: String) {
    ONE_MINUTE(60_000L, "After 1 minute"),
    FIVE_MINUTES(5 * 60_000L, "After 5 minutes"),
    FIFTEEN_MINUTES(15 * 60_000L, "After 15 minutes"),
    ;

    companion object {
        val default: AutoLockTimeout = FIVE_MINUTES

        fun fromStoredValue(value: String?): AutoLockTimeout =
            entries.firstOrNull { it.name == value } ?: default
    }
}
