package com.example.embrya.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun saltGeneration_producesDifferentSalts() {
        val salt1 = PasswordHasher.generateSalt()
        val salt2 = PasswordHasher.generateSalt()
        assertNotEquals(salt1, salt2)
    }

    @Test
    fun hashPassword_samePasswordDifferentSalts_producesDifferentHashes() {
        val password = "securePassword123"
        val salt1 = PasswordHasher.generateSalt()
        val salt2 = PasswordHasher.generateSalt()

        val hash1 = PasswordHasher.hashPassword(password, salt1)
        val hash2 = PasswordHasher.hashPassword(password, salt2)

        assertNotEquals(hash1, hash2)
    }

    @Test
    fun verifyPassword_correctPassword_returnsTrue() {
        val password = "mySecretPassword"
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashPassword(password, salt)

        assertTrue(PasswordHasher.verifyPassword(password, salt, hash))
    }

    @Test
    fun verifyPassword_wrongPassword_returnsFalse() {
        val password = "mySecretPassword"
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashPassword(password, salt)

        assertFalse(PasswordHasher.verifyPassword("wrongPassword", salt, hash))
    }
}
