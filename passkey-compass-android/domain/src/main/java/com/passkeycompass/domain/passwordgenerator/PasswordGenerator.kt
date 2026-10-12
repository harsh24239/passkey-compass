package com.passkeycompass.domain.passwordgenerator

import java.security.SecureRandom

/**
 * User-controlled password generation policy.
 *
 * The returned password is sensitive application data. Callers should keep it
 * in the shortest practical scope and must not log it or place it in saved
 * state/navigation arguments.
 */
data class PasswordGeneratorOptions(
    val length: Int = DEFAULT_LENGTH,
    val includeLowercase: Boolean = true,
    val includeUppercase: Boolean = true,
    val includeDigits: Boolean = true,
    val includeSymbols: Boolean = true,
) {
    init {
        require(length in MIN_LENGTH..MAX_LENGTH) {
            "Password length must be between $MIN_LENGTH and $MAX_LENGTH characters"
        }
    }

    internal companion object {
        const val MIN_LENGTH = 8
        const val MAX_LENGTH = 32
        const val DEFAULT_LENGTH = 20
    }
}

/** A bounded random integer source, kept internal so production callers cannot replace SecureRandom accidentally. */
internal fun interface PasswordRandomSource {
    fun nextInt(until: Int): Int

    companion object {
        fun secure(): PasswordRandomSource {
            val secureRandom = SecureRandom()
            return PasswordRandomSource { until -> secureRandom.nextInt(until) }
        }
    }
}

/**
 * Generates passwords with SecureRandom-backed, bounded character selection.
 *
 * Each enabled character group contributes at least one character. Remaining
 * characters are sampled from the combined pool, then the complete result is
 * Fisher-Yates shuffled using the same bounded random source.
 */
class PasswordGenerator {
    private val random: PasswordRandomSource

    constructor() {
        random = PasswordRandomSource.secure()
    }

    internal constructor(random: PasswordRandomSource) {
        this.random = random
    }
    fun generate(options: PasswordGeneratorOptions = PasswordGeneratorOptions()): String {
        val groups = buildList {
            if (options.includeLowercase) add(LOWERCASE)
            if (options.includeUppercase) add(UPPERCASE)
            if (options.includeDigits) add(DIGITS)
            if (options.includeSymbols) add(SYMBOLS)
        }
        require(groups.isNotEmpty()) { "Enable at least one character group" }
        require(options.length >= groups.size) {
            "Password length must cover every enabled character group"
        }

        val combined = groups.joinToString(separator = "")
        val characters = ArrayList<Char>(options.length)
        groups.forEach { group ->
            characters += group[random.nextInt(group.length)]
        }
        repeat(options.length - characters.size) {
            characters += combined[random.nextInt(combined.length)]
        }

        for (index in characters.lastIndex downTo 1) {
            val swapIndex = random.nextInt(index + 1)
            val current = characters[index]
            characters[index] = characters[swapIndex]
            characters[swapIndex] = current
        }

        return buildString(options.length) {
            characters.forEach(::append)
        }
    }

    private companion object {
        const val LOWERCASE = "abcdefghijklmnopqrstuvwxyz"
        const val UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        const val DIGITS = "0123456789"
        const val SYMBOLS = "!@#$%^&*()-_=+[]{};:,.?"
    }
}
