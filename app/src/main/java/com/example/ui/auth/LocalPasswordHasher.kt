package com.example.ui.auth

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class SaltedHash(
    val hashBase64: String,
    val saltBase64: String
)

object LocalPasswordHasher {
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16
    private val USERNAME_REGEX = Regex("^[a-z0-9_.-]{3,32}$")
    private val random = SecureRandom()

    fun normalizeUsername(raw: String): String = raw.trim().lowercase(Locale.ROOT)

    fun isValidUsername(raw: String): Boolean = USERNAME_REGEX.matches(normalizeUsername(raw))

    fun isValidPassword(raw: String): Boolean = raw.length >= 6

    fun hashSecret(secret: String): SaltedHash {
        val salt = ByteArray(SALT_BYTES)
        random.nextBytes(salt)
        val hash = deriveKey(secret.toCharArray(), salt)
        return SaltedHash(
            hashBase64 = Base64.encodeToString(hash, Base64.NO_WRAP),
            saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        )
    }

    fun verifySecret(secret: String, saltBase64: String, expectedHashBase64: String): Boolean {
        return try {
            val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
            val expected = Base64.decode(expectedHashBase64, Base64.NO_WRAP)
            val actual = deriveKey(secret.toCharArray(), salt)
            MessageDigest.isEqual(actual, expected)
        } catch (_: Exception) {
            false
        }
    }

    private fun deriveKey(chars: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(chars, salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(ALGORITHM)
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
