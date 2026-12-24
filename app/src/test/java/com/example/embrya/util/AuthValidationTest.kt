package com.example.embrya.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidationTest {

    private fun validate(
        email: String = "siti@email.com",
        password: String = "password123",
        nama: String = "Siti"
    ) = AuthValidator.validateRegistration(nama, email, password)

    @Test
    fun validData_returnsNull() {
        assertNull(validate())
    }

    @Test
    fun invalidEmail_returnsError() {
        listOf("siti", "@.", "siti@email", "si ti@email.com").forEach {
            assertEquals("Format email tidak valid", validate(email = it))
        }
    }

    @Test
    fun shortPassword_returnsError() {
        assertEquals("Kata sandi minimal 8 karakter", validate(password = "1234567"))
    }

    @Test
    fun blankName_returnsError() {
        assertEquals("Nama lengkap tidak boleh kosong", validate(nama = "  "))
    }

    @Test
    fun normalizeEmail_trimsAndLowercases() {
        assertEquals("siti@email.com", AuthValidator.normalizeEmail("  Siti@Email.COM "))
    }
}