package com.example.embrya.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val role: String, // "IBU_HAMIL" atau "PAKAR"
    val namaLengkap: String,
    val email: String,
    val passwordHash: String,
    val salt: String,
    val noWhatsApp: String? = null,
    val hpht: Long? = null, // epoch day
    val pakarId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
