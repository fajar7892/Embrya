package com.example.embrya.data

import com.example.embrya.data.local.EmbryaDao
import com.example.embrya.data.local.UserEntity
import com.example.embrya.util.PasswordHasher
import com.example.embrya.util.AuthValidator

class AuthRepository(private val dao: EmbryaDao) {

    suspend fun register(
        role: String,
        namaLengkap: String,
        email: String,
        password: String,
        noWhatsApp: String? = null,
        hpht: Long? = null,
        pakarId: Long? = null
    ): Result<Long> {
        val cleanEmail = AuthValidator.normalizeEmail(email)
        AuthValidator.validateRegistration(namaLengkap, cleanEmail, password)?.let {
            return Result.failure(Exception(it))
        }

        val existing = dao.getUserByEmail(cleanEmail)
        if (existing != null) {
            return Result.failure(Exception("Email sudah terdaftar"))
        }

        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashPassword(password, salt)

        val user = UserEntity(
            role = role,
            namaLengkap = namaLengkap.trim(),
            email = cleanEmail,
            passwordHash = hash,
            salt = salt,
            noWhatsApp = noWhatsApp,
            hpht = hpht,
            pakarId = pakarId
        )

        val id = dao.insertUser(user)
        return Result.success(id)
    }

    suspend fun login(email: String, password: String): Result<UserEntity> {
        val genericError = Exception("Email atau kata sandi salah")
        val user = dao.getUserByEmail(AuthValidator.normalizeEmail(email)) ?: return Result.failure(genericError)

        val isValid = PasswordHasher.verifyPassword(password, user.salt, user.passwordHash)
        if (!isValid) {
            return Result.failure(genericError)
        }

        return Result.success(user)
    }

    suspend fun getUserById(userId: Long): UserEntity? {
        return dao.getUserById(userId)
    }

    suspend fun getListPakar(): List<UserEntity> {
        return dao.getListPakar()
    }
}
