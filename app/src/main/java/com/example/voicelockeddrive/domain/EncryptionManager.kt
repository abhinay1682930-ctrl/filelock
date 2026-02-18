package com.example.voicelockeddrive.domain

import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object EncryptionManager {

    private val keyBytes = "1234567890123456".toByteArray() // 16 byte key
    private val key = SecretKeySpec(keyBytes, "AES")

    fun encrypt(data: ByteArray): ByteArray {
        val cipher = Cipher.getInstance("AES")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        return cipher.doFinal(data)
    }

    fun decrypt(data: ByteArray): ByteArray {
        val cipher = Cipher.getInstance("AES")
        cipher.init(Cipher.DECRYPT_MODE, key)
        return cipher.doFinal(data)
    }

    fun generateSessionKey() {}
    fun clearSessionKey() {}
}