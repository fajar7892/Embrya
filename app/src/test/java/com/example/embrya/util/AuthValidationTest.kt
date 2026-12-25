package com.example.embrya.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidationTest {

    @Test
    fun emailValidation_validEmail_returnsTrue() {
        val email = "siti.aminah@email.com"
        val isValid = email.contains("@") && email.contains(".")
        assertTrue(isValid)
    }

    @Test
    fun passwordValidation_min8Chars_returnsTrue() {
        val pass = "password123"
        val isValid = pass.length >= 8
        assertTrue(isValid)
    }

    @Test
    fun passwordValidation_shortPassword_returnsFalse() {
        val pass = "short"
        val isValid = pass.length >= 8
        assertFalse(isValid)
    }
}
