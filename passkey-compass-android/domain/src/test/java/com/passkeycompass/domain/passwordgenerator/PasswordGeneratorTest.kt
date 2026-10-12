package com.passkeycompass.domain.passwordgenerator

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class PasswordGeneratorTest {
    private val deterministicRandom = PasswordRandomSource { 0 }
    private val generator = PasswordGenerator(deterministicRandom)

    @Test
    fun `generated password has requested length and every enabled group`() {
        val password = generator.generate(
            PasswordGeneratorOptions(
                length = 16,
                includeLowercase = true,
                includeUppercase = true,
                includeDigits = true,
                includeSymbols = true,
            ),
        )

        assertEquals(16, password.length)
        assertTrue(password.any(Char::isLowerCase))
        assertTrue(password.any(Char::isUpperCase))
        assertTrue(password.any(Char::isDigit))
        assertTrue(password.any { it in "!@#$%^&*()-_=+[]{};:,.?" })
    }

    @Test
    fun `single enabled group is supported`() {
        val password = generator.generate(
            PasswordGeneratorOptions(
                length = 12,
                includeLowercase = false,
                includeUppercase = false,
                includeDigits = true,
                includeSymbols = false,
            ),
        )

        assertEquals(12, password.length)
        assertTrue(password.all(Char::isDigit))
    }

    @Test
    fun `invalid length is rejected`() {
        assertFailsWith<IllegalArgumentException> {
            PasswordGeneratorOptions(length = 7)
        }
        assertFailsWith<IllegalArgumentException> {
            PasswordGeneratorOptions(length = 33)
        }
    }

    @Test
    fun `no enabled group is rejected`() {
        assertFailsWith<IllegalArgumentException> {
            generator.generate(
                PasswordGeneratorOptions(
                    includeLowercase = false,
                    includeUppercase = false,
                    includeDigits = false,
                    includeSymbols = false,
                ),
            )
        }
    }
}
