package com.example.security

import android.util.Base64
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object SecurityVault {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "OmniCreatorSessionVaultKey_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_IV_LENGTH = 12
    private const val GCM_TAG_LENGTH = 128
    private const val SALT_LENGTH = 16
    const val PBKDF2_ITERATIONS = 310_000
    private const val PIN_HASH_ITERATIONS = 120_000

    init {
        runCatching { initKeyStore() }
    }

    private fun initKeyStore() {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
        keyStore.load(null)

        if (!keyStore.containsAlias(KEY_ALIAS)) {
            val keyGenerator = KeyGenerator.getInstance(
                android.security.keystore.KeyProperties.KEY_ALGORITHM_AES,
                ANDROID_KEYSTORE
            )
            val keyGenParameterSpec = android.security.keystore.KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                android.security.keystore.KeyProperties.PURPOSE_ENCRYPT or android.security.keystore.KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()

            keyGenerator.init(keyGenParameterSpec)
            keyGenerator.generateKey()
        }
    }

    private fun getSecretKey(): SecretKey {
        initKeyStore()
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
        keyStore.load(null)
        return (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)
            ?: throw IllegalStateException("AndroidKeyStore vault key is unavailable")
    }

    fun encrypt(plainText: String): String {
        if (plainText.isEmpty()) return ""
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())
        val iv = cipher.iv
        val cipherText = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

        val combined = ByteArray(iv.size + cipherText.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(cipherText, 0, combined, iv.size, cipherText.size)

        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    fun decrypt(encryptedText: String): String {
        if (encryptedText.isEmpty()) return ""
        return try {
            val combined = Base64.decode(encryptedText, Base64.NO_WRAP)
            if (combined.size <= GCM_IV_LENGTH) return ""

            val iv = ByteArray(GCM_IV_LENGTH)
            val cipherText = ByteArray(combined.size - GCM_IV_LENGTH)
            System.arraycopy(combined, 0, iv, 0, GCM_IV_LENGTH)
            System.arraycopy(combined, GCM_IV_LENGTH, cipherText, 0, cipherText.size)

            val cipher = Cipher.getInstance(TRANSFORMATION)
            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), spec)

            String(cipher.doFinal(cipherText), Charsets.UTF_8)
        } catch (_: Exception) {
            // Fail closed: never return raw/corrupted data on authentication failure
            ""
        }
    }

    /**
     * Generates cryptographically random high-entropy tokens via SecureRandom.
     */
    fun generateRandomSecretToken(byteLength: Int = 24): String {
        val bytes = ByteArray(byteLength)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    /**
     * Derives a salted PBKDF2WithHmacSHA256 verifier pair for local app PIN protection.
     */
    fun hashPin(pin: String): Pair<String, String> {
        require(pin.length >= 4 && pin.all { it.isDigit() }) { "PIN must be at least 4 digits" }
        val salt = ByteArray(SALT_LENGTH).also { SecureRandom().nextBytes(it) }
        val digest = pbkdf2(pin.toCharArray(), salt, PIN_HASH_ITERATIONS, 256)
        return try {
            Base64.encodeToString(salt, Base64.NO_WRAP) to Base64.encodeToString(digest, Base64.NO_WRAP)
        } finally {
            digest.fill(0)
        }
    }

    fun verifyPin(pin: String, saltBase64: String, expectedDigestBase64: String): Boolean {
        if (pin.isBlank() || saltBase64.isBlank() || expectedDigestBase64.isBlank()) return false
        return try {
            val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
            val expected = Base64.decode(expectedDigestBase64, Base64.NO_WRAP)
            val actual = pbkdf2(pin.toCharArray(), salt, PIN_HASH_ITERATIONS, 256)
            try {
                MessageDigest.isEqual(actual, expected)
            } finally {
                actual.fill(0)
                expected.fill(0)
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Portable AES-256-GCM encryption derived via PBKDF2WithHmacSHA256 so encrypted backups
     * can be restored across reinstalls without relying on any hardcoded fallback secret.
     */
    fun encryptPortable(
        plainText: String,
        passphrase: String,
        iterations: Int = PBKDF2_ITERATIONS
    ): String {
        require(passphrase.isNotBlank()) { "Backup passphrase must not be blank" }
        val random = SecureRandom()
        val salt = ByteArray(SALT_LENGTH).also { random.nextBytes(it) }
        val iv = ByteArray(GCM_IV_LENGTH).also { random.nextBytes(it) }

        val keyBytes = pbkdf2(passphrase.toCharArray(), salt, iterations, 256)
        return try {
            val key = SecretKeySpec(keyBytes, "AES")
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))
            val cipherText = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

            val combined = ByteArray(salt.size + iv.size + cipherText.size)
            System.arraycopy(salt, 0, combined, 0, salt.size)
            System.arraycopy(iv, 0, combined, salt.size, iv.size)
            System.arraycopy(cipherText, 0, combined, salt.size + iv.size, cipherText.size)

            Base64.encodeToString(combined, Base64.NO_WRAP)
        } finally {
            keyBytes.fill(0)
        }
    }

    fun decryptPortable(
        encryptedPayload: String,
        passphrase: String,
        iterations: Int = PBKDF2_ITERATIONS
    ): String {
        require(passphrase.isNotBlank()) { "Backup passphrase must not be blank" }
        require(iterations in 12_000..1_000_000) { "Unsupported PBKDF2 iteration count" }
        val combined = Base64.decode(encryptedPayload.trim(), Base64.NO_WRAP)
        require(combined.size > SALT_LENGTH + GCM_IV_LENGTH) { "Invalid backup payload" }

        val salt = combined.copyOfRange(0, SALT_LENGTH)
        val iv = combined.copyOfRange(SALT_LENGTH, SALT_LENGTH + GCM_IV_LENGTH)
        val cipherText = combined.copyOfRange(SALT_LENGTH + GCM_IV_LENGTH, combined.size)

        val keyBytes = pbkdf2(passphrase.toCharArray(), salt, iterations, 256)
        return try {
            val key = SecretKeySpec(keyBytes, "AES")
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))

            String(cipher.doFinal(cipherText), Charsets.UTF_8)
        } finally {
            keyBytes.fill(0)
        }
    }

    private fun pbkdf2(password: CharArray, salt: ByteArray, iterations: Int, keyBits: Int): ByteArray {
        val spec = PBEKeySpec(password, salt, iterations, keyBits)
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            password.fill('\u0000')
        }
    }
}
