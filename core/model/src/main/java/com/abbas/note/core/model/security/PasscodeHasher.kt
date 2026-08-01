package com.abbas.note.core.model.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Salted PBKDF2 hashing for the app-lock passcode.
 *
 * The passcode itself is never persisted — only a random per-user salt and the derived hash are,
 * so reading the settings DataStore does not reveal the PIN. A digit-only PIN has a small keyspace,
 * so a deliberately slow KDF is used to make offline brute-forcing of a leaked hash expensive.
 *
 * Both [hash] and [verify] are CPU-bound (hundreds of milliseconds); call them off the main thread.
 */
object PasscodeHasher {

    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 100_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_LENGTH_BYTES = 16

    /** Generates a fresh Base64-encoded random salt. A new salt is created every time the PIN is set. */
    fun newSalt(): String {
        val bytes = ByteArray(SALT_LENGTH_BYTES)
        SecureRandom().nextBytes(bytes)
        return bytes.encode()
    }

    /** Derives the Base64-encoded hash of [passcode] using the Base64-encoded [salt]. */
    fun hash(passcode: String, salt: String): String {
        val spec = PBEKeySpec(
            passcode.toCharArray(),
            salt.decode(),
            ITERATIONS,
            KEY_LENGTH_BITS,
        )
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded.encode()
        } finally {
            // Wipe the passcode copy held by the spec as soon as the key is derived.
            spec.clearPassword()
        }
    }

    /**
     * Returns true when [passcode] matches the stored [expectedHash]/[salt] pair.
     * The comparison is constant-time to avoid leaking how much of the hash matched.
     */
    fun verify(passcode: String, expectedHash: String, salt: String): Boolean {
        if (expectedHash.isEmpty() || salt.isEmpty()) return false
        return try {
            MessageDigest.isEqual(hash(passcode, salt).decode(), expectedHash.decode())
        } catch (e: IllegalArgumentException) {
            // Corrupt/hand-edited preference values must never unlock the app.
            false
        }
    }

    private fun ByteArray.encode(): String = Base64.getEncoder().encodeToString(this)

    private fun String.decode(): ByteArray = Base64.getDecoder().decode(this)
}
