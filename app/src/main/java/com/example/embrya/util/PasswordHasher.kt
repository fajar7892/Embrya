package com.example.embrya.util

import android.annotation.SuppressLint
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.spec.KeySpec
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH = 256
    private const val SALT_LENGTH = 16

    @SuppressLint("NewApi")
    fun generateSalt(): String {
        val salt = ByteArray(SALT_LENGTH)
        SecureRandom().nextBytes(salt)
        return Base64.getEncoder().encodeToString(salt)
    }

    @SuppressLint("NewApi")
    fun hashPassword(password: String, saltStr: String): String {
        val salt = Base64.getDecoder().decode(saltStr)
        val spec: KeySpec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        return Base64.getEncoder().encodeToString(hash)
    }

    @SuppressLint("NewApi")
    fun verifyPassword(password: String, saltStr: String, expectedHashStr: String): Boolean {
        val computedHashStr = hashPassword(password, saltStr)
        val computedBytes = Base64.getDecoder().decode(computedHashStr)
        val expectedBytes = Base64.getDecoder().decode(expectedHashStr)
        return MessageDigest.isEqual(computedBytes, expectedBytes)
    }
}
