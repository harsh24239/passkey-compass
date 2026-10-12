package com.passkeycompass.core.crypto

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class HkdfSha256Test {
    @Test
    fun `RFC 5869 case 1 known answer`() {
        assertContentEquals(
            hex("3cb25f25faacd57a90434f64d0362f2a2d2d0a90cf1a5a4c5db02d56ecc4c5bf34007208d5b887185865"),
            HkdfSha256.deriveKey(ByteArray(22) { 0x0b }, hex("000102030405060708090a0b0c"), hex("f0f1f2f3f4f5f6f7f8f9"), 42),
        )
    }

    @Test
    fun `RFC 5869 case 3 empty salt and info known answer`() {
        assertContentEquals(
            hex("8da4e775a563c18f715f802a063c5a31b8a11f5c5ee1879ec3454e5f3c738d2d9d201395faa4b61a96c8"),
            HkdfSha256.deriveKey(ByteArray(22) { 0x0b }, ByteArray(0), ByteArray(0), 42),
        )
    }
    @Test
    fun `derivation is deterministic and context separated`() {
        val input = ByteArray(32) { it.toByte() }
        val salt = ByteArray(16) { (it + 1).toByte() }
        val first = HkdfSha256.deriveKey(input, salt, "capsule".encodeToByteArray(), 32)
        val second = HkdfSha256.deriveKey(input, salt, "capsule".encodeToByteArray(), 32)
        val differentContext = HkdfSha256.deriveKey(input, salt, "snapshot".encodeToByteArray(), 32)

        assertContentEquals(first, second)
        assertFalse(first.contentEquals(differentContext))
        first.fill(0)
        second.fill(0)
        differentContext.fill(0)
    }

    @Test
    fun `bounds are enforced`() {
        assertFailsWith<IllegalArgumentException> {
            HkdfSha256.deriveKey(ByteArray(0), ByteArray(16), byteArrayOf(), 32)
        }
        assertFailsWith<IllegalArgumentException> {
            HkdfSha256.deriveKey(ByteArray(32), ByteArray(16), byteArrayOf(), 0)
        }
    }

    private fun hex(value: String): ByteArray = value.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
