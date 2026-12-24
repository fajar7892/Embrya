package com.example.embrya.util

object AuthValidator {
    private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun normalizeEmail(email: String): String = email.trim().lowercase()

    fun validateRegistration(nama: String, email: String, password: String): String? = when {
        nama.isBlank() -> "Nama lengkap tidak boleh kosong"
        !EMAIL_REGEX.matches(email) -> "Format email tidak valid"
        password.length < 8 -> "Kata sandi minimal 8 karakter"
        else -> null
    }
}