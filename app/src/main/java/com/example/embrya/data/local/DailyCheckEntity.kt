package com.example.embrya.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_checks",
    indices = [Index(value = ["userId"]), Index(value = ["userId", "tanggal"], unique = true)]
)
data class DailyCheckEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val userId: Long,
    val tanggal: Long, // epoch day
    val mingguKehamilan: Int,
    val gejala: List<String>,
    val minumSuplemen: Boolean,
    val polaMakan: Boolean,
    val catatan: String,
    val beratBadanKg: Float? = null,
    val sistolik: Int? = null,
    val diastolik: Int? = null,
    val risiko: String, // "GREEN", "YELLOW", "RED"
    val createdAt: Long = System.currentTimeMillis()
)
