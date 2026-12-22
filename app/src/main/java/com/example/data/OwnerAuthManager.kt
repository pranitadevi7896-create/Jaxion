package com.example.data

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

class OwnerAuthManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isPinConfigured(): Boolean {
        return !prefs.getString(KEY_PIN_HASH, null).isNullOrBlank() &&
            !prefs.getString(KEY_PIN_SALT, null).isNullOrBlank()
    }

    fun getOwnerName(): String {
        return prefs.getString(KEY_OWNER_NAME, DEFAULT_OWNER_NAME).orEmpty()
            .ifBlank { DEFAULT_OWNER_NAME }
    }

    fun getLockoutRemainingSeconds(): Int {
        val lockoutUntil = prefs.getLong(KEY_LOCKOUT_UNTIL, 0L)
        val remainingMs = lockoutUntil - System.currentTimeMillis()
        return if (remainingMs > 0L) ((remainingMs + 999L) / 1000L).toInt() else 0
    }

    fun setupOwner(ownerName: String, pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = hashPin(pin, salt)
        prefs.edit()
            .putString(KEY_OWNER_NAME, ownerName.trim().ifBlank { DEFAULT_OWNER_NAME })
            .putString(KEY_PIN_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_PIN_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL, 0L)
            .apply()
    }

    sealed class VerifyResult {
        data object Success : VerifyResult()
        data class Invalid(val remainingAttempts: Int) : VerifyResult()
        data class LockedOut(val secondsRemaining: Int) : VerifyResult()
    }

    fun verifyPin(pin: String): VerifyResult {
        val lockedSecs = getLockoutRemainingSeconds()
        if (lockedSecs > 0) {
            return VerifyResult.LockedOut(lockedSecs)
        }

        val saltB64 = prefs.getString(KEY_PIN_SALT, null) ?: return VerifyResult.Invalid(MAX_ATTEMPTS)
        val expectedHashB64 = prefs.getString(KEY_PIN_HASH, null) ?: return VerifyResult.Invalid(MAX_ATTEMPTS)

        val salt = Base64.decode(saltB64, Base64.NO_WRAP)
        val expectedHash = Base64.decode(expectedHashB64, Base64.NO_WRAP)
        val actualHash = hashPin(pin, salt)

        return if (MessageDigest.isEqual(expectedHash, actualHash)) {
            prefs.edit()
                .putInt(KEY_FAILED_ATTEMPTS, 0)
                .putLong(KEY_LOCKOUT_UNTIL, 0L)
                .apply()
            VerifyResult.Success
        } else {
            val failed = prefs.getInt(KEY_FAILED_ATTEMPTS, 0) + 1
            if (failed >= MAX_ATTEMPTS) {
                val until = System.currentTimeMillis() + LOCKOUT_DURATION_MS
                prefs.edit()
                    .putInt(KEY_FAILED_ATTEMPTS, 0)
                    .putLong(KEY_LOCKOUT_UNTIL, until)
                    .apply()
                VerifyResult.LockedOut((LOCKOUT_DURATION_MS / 1000L).toInt())
            } else {
                prefs.edit().putInt(KEY_FAILED_ATTEMPTS, failed).apply()
                VerifyResult.Invalid((MAX_ATTEMPTS - failed).coerceAtLeast(1))
            }
        }
    }

    fun changePin(currentPin: String, newPin: String): VerifyResult {
        val check = verifyPin(currentPin)
        if (check is VerifyResult.Success) {
            setupOwner(getOwnerName(), newPin)
        }
        return check
    }

    private fun hashPin(pin: String, salt: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        var result = salt + pin.toByteArray(Charsets.UTF_8)
        repeat(HASH_ITERATIONS) {
            digest.reset()
            digest.update(salt)
            result = digest.digest(result)
        }
        return result
    }

    companion object {
        private const val PREFS_NAME = "jaxion_owner_auth"
        private const val KEY_OWNER_NAME = "owner_name"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_FAILED_ATTEMPTS = "failed_attempts"
        private const val KEY_LOCKOUT_UNTIL = "lockout_until"
        private const val DEFAULT_OWNER_NAME = "Jaxion Owner"
        private const val MAX_ATTEMPTS = 5
        private const val LOCKOUT_DURATION_MS = 30_000L
        private const val HASH_ITERATIONS = 1000
    }
}
