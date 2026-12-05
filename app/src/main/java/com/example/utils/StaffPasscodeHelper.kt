package com.example.utils

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object StaffPasscodeHelper {
    private const val LEGACY_SALT = "vidyasagar_salt_"
    private const val PBKDF2_PREFIX = "pbkdf2"
    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val DEFAULT_ITERATIONS = 15_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16

    // Precomputed PBKDF2-HMAC-SHA256 salted hashes (distinct credentials for Admin vs Teacher)
    const val DEFAULT_ADMIN_PASSCODE_HASH =
        "pbkdf2$15000\$e0847a4fd9e90c46b233f0604b05edca\$48ad96ad4794d3ce6312bd02676c636b1e54016fa5ea54896f084708d4fe4f44"
    const val DEFAULT_TEACHER_PASSCODE_HASH =
        "pbkdf2$15000\$86e3a8d43c2d5b4664712a6ed079cfc9\$102b8a8a27d6e0d6eb75d2684767ff990b52f572563ada75e2cfef7773170b4a"

    private val secureRandom by lazy { SecureRandom() }

    fun hashPasscode(rawPasscode: String): String {
        val salt = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(salt)
        val derived = derivePbkdf2(rawPasscode, salt, DEFAULT_ITERATIONS)
        return "$PBKDF2_PREFIX$$DEFAULT_ITERATIONS$${salt.toHex()}$${derived.toHex()}"
    }

    fun verifyPasscode(
        inputPasscode: String,
        storedHash: String,
        fallbackHash: String = DEFAULT_TEACHER_PASSCODE_HASH
    ): Boolean {
        val targetHash = storedHash.ifBlank { fallbackHash }
        if (targetHash.startsWith("$PBKDF2_PREFIX$")) {
            val parts = targetHash.split("$")
            if (parts.size != 4) return false
            val iterations = parts[1].toIntOrNull()?.coerceIn(1_000, 100_000) ?: return false
            val salt = hexToBytes(parts[2]) ?: return false
            val expected = hexToBytes(parts[3]) ?: return false
            val actual = derivePbkdf2(inputPasscode, salt, iterations)
            return MessageDigest.isEqual(actual, expected)
        }
        // Legacy SHA-256 verification path for upgraded v2 databases
        return verifyLegacySha256(inputPasscode, targetHash)
    }

    fun isLegacyHash(storedHash: String): Boolean =
        storedHash.isNotBlank() && !storedHash.startsWith("$PBKDF2_PREFIX$")

    private fun verifyLegacySha256(inputPasscode: String, targetHex: String): Boolean {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest((LEGACY_SALT + inputPasscode).toByteArray(Charsets.UTF_8))
        val inputHex = bytes.toHex()
        return MessageDigest.isEqual(
            inputHex.toByteArray(Charsets.UTF_8),
            targetHex.toByteArray(Charsets.UTF_8)
        )
    }

    private fun derivePbkdf2(passcode: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(passcode.toCharArray(), salt, iterations, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(PBKDF2_ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun hexToBytes(hex: String): ByteArray? {
        if (hex.length % 2 != 0) return null
        return runCatching {
            ByteArray(hex.length / 2) { idx ->
                hex.substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
            }
        }.getOrNull()
    }
}

class LoginRateLimiter(
    private val maxAttemptsBeforeLock: Int = 5,
    private val baseCooldownMillis: Long = 30_000L,
    private val maxCooldownMillis: Long = 300_000L
) {
    private data class BucketState(
        var failedAttempts: Int = 0,
        var lockedUntilMillis: Long = 0L,
        var lockEscalations: Int = 0
    )

    private val buckets = mutableMapOf<String, BucketState>()

    @Synchronized
    fun remainingCooldownSeconds(bucketKey: String, nowMillis: Long = System.currentTimeMillis()): Int {
        val state = buckets[bucketKey] ?: return 0
        val remainingMs = state.lockedUntilMillis - nowMillis
        if (remainingMs <= 0L) return 0
        return ((remainingMs + 999L) / 1000L).toInt()
    }

    @Synchronized
    fun recordFailure(bucketKey: String, nowMillis: Long = System.currentTimeMillis()): Int {
        val state = buckets.getOrPut(bucketKey) { BucketState() }
        if (state.lockedUntilMillis > nowMillis) {
            return ((state.lockedUntilMillis - nowMillis + 999L) / 1000L).toInt()
        }
        state.failedAttempts += 1
        if (state.failedAttempts >= maxAttemptsBeforeLock) {
            val multiplier = 1L shl state.lockEscalations.coerceAtMost(4)
            val cooldown = (baseCooldownMillis * multiplier).coerceAtMost(maxCooldownMillis)
            state.lockedUntilMillis = nowMillis + cooldown
            state.failedAttempts = 0
            state.lockEscalations += 1
            return ((cooldown + 999L) / 1000L).toInt()
        }
        return 0
    }

    @Synchronized
    fun remainingAttemptsBeforeLock(bucketKey: String): Int {
        val used = buckets[bucketKey]?.failedAttempts ?: 0
        return (maxAttemptsBeforeLock - used).coerceAtLeast(0)
    }

    @Synchronized
    fun recordSuccess(bucketKey: String) {
        buckets.remove(bucketKey)
    }
}
