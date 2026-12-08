package database

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {
    private const val algorithm = "pbkdf2-sha256"
    private const val iterations = 120_000
    private const val keyLengthBits = 256
    private const val saltLengthBytes = 16
    private val secureRandom = SecureRandom()

    // Hashes a pass using PBKDF2 with SHA-256
    // Also returns a string in the format: algorithm$iterations$salt$hash
    fun hash(password: String): String {
        val salt = ByteArray(saltLengthBytes)
        secureRandom.nextBytes(salt)
        val derivedKey = deriveKey(password, salt, iterations)
        val encoder = Base64.getUrlEncoder().withoutPadding()
        return "$algorithm\$$iterations\$${encoder.encodeToString(salt)}\$${encoder.encodeToString(derivedKey)}"
    }

    // Verifies a password against a previously hashed value
    fun verify(password: String, encodedHash: String): Boolean {
        val parts = encodedHash.split('$')
        if (parts.size != 4 || parts[0] != algorithm) return false

        val rounds = parts[1].toIntOrNull() ?: return false
        if (rounds !in 10_000..1_000_000) return false

        return try {
            val decoder = Base64.getUrlDecoder()
            val salt = decoder.decode(parts[2])
            val expectedKey = decoder.decode(parts[3])
            val actualKey = deriveKey(password, salt, rounds)
            MessageDigest.isEqual(expectedKey, actualKey)
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    // Derives a key from the password and salt using PBKDF2 with SHA-256
    private fun deriveKey(password: String, salt: ByteArray, rounds: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, rounds, keyLengthBits)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }
    }
}