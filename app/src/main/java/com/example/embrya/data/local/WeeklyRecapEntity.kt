package com.example.embrya.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "weekly_recaps",
    indices = [Index(value = ["userId", "mingguKe"], unique = true)]
)
@kotlinx.serialization.Serializable
data class WeeklyRecapEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val userId: Long,
    val mingguKe: Int,
    val status: String, // "BELUM_DIKIRIM", "TERKIRIM"
    val dikirimPada: Long? = null
)
