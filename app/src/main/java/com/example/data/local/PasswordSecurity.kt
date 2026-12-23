package com.example.data.local

import android.os.Build
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Cryptographic helpers for on-device password hashing and OTP code generation.
 * Never stores or compares plaintext passwords.
 */
object PasswordSecurity {
    private const val SALT_BYTES = 16
    private const val KEY_LENGTH_BITS = 256
    private const val ITERATIONS = 100_000
    private val secureRandom = SecureRandom()

    private val defaultAlgorithm: String
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            "PBKDF2WithHmacSHA256"
        } else {
            "PBKDF2WithHmacSHA1"
        }

    fun hashPassword(password: String): String {
        val salt = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(salt)
        val algo = defaultAlgorithm
        val derived = deriveKey(password, salt, ITERATIONS, algo)
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashB64 = Base64.encodeToString(derived, Base64.NO_WRAP)
        return listOf(algo, ITERATIONS.toString(), saltB64, hashB64).joinToString("$")
    }

    fun verifyPassword(password: String, storedHash: String): Boolean {
        val parts = storedHash.split("$")
        if (parts.size != 4) return false
        val algo = parts[0]
        val iterations = parts[1].toIntOrNull() ?: return false
        val salt = try {
            Base64.decode(parts[2], Base64.NO_WRAP)
        } catch (_: IllegalArgumentException) {
            return false
        }
        val expected = try {
            Base64.decode(parts[3], Base64.NO_WRAP)
        } catch (_: IllegalArgumentException) {
            return false
        }
        val actual = deriveKey(password, salt, iterations, algo)
        return MessageDigest.isEqual(expected, actual)
    }

    fun generateOtp(): String {
        val code = secureRandom.nextInt(900_000) + 100_000
        return code.toString()
    }

    private fun deriveKey(password: String, salt: ByteArray, iterations: Int, algorithm: String): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(algorithm).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
