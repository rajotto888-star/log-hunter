package com.yourname.archiveapp.core.crypto

import android.content.Context
import com.yourname.archiveapp.core.data.local.ArchiveDao
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EncryptionManager @Inject constructor(
    @ApplicationContext context: Context,
    private val archiveDao: ArchiveDao
) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val secureRandom = SecureRandom()

    private val GCM_IV_LENGTH_BYTES = 12
    private val GCM_TAG_LENGTH_BITS = 128

    fun generateMasterKey(): ByteArray {
        val keyBytes = ByteArray(32)
        secureRandom.nextBytes(keyBytes)
        return keyBytes
    }

    fun encrypt(plaintext: String, masterKeyBytes: ByteArray): String {
        val secretKey = SecretKeySpec(masterKeyBytes, "AES")
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val iv = ByteArray(GCM_IV_LENGTH_BYTES)
        secureRandom.nextBytes(iv)
        val spec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, spec)
        val encrypted = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        val combined = iv + encrypted
        return Base64.getEncoder().encodeToString(combined)
    }

    fun decrypt(encryptedBase64: String, masterKeyBytes: ByteArray): String {
        val combined = Base64.getDecoder().decode(encryptedBase64)
        val iv = combined.copyOfRange(0, GCM_IV_LENGTH_BYTES)
        val ciphertext = combined.copyOfRange(GCM_IV_LENGTH_BYTES, combined.size)
        val secretKey = SecretKeySpec(masterKeyBytes, "AES")
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val spec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
        val decrypted = cipher.doFinal(ciphertext)
        return String(decrypted, Charsets.UTF_8)
    }

    fun computeChainHash(recordBody: String, previousHash: String): String {
        val input = "$recordBody|$previousHash"
        val messageDigest = MessageDigest.getInstance("SHA-256")
        val hashBytes = messageDigest.digest(input.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    fun computeSha256(content: String): String {
        val messageDigest = MessageDigest.getInstance("SHA-256")
        val hashBytes = messageDigest.digest(content.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    suspend fun encryptPendingRecords(masterKeyBytes: ByteArray): Int {
        val pending = archiveDao.getPendingSyncRecords()
        var count = 0
        var previousHash = "GENESIS"
        for (record in pending) {
            val body = record.body ?: ""
            val chainHash = computeChainHash(body, previousHash)
            previousHash = chainHash
            count++
        }
        return count
    }
}
