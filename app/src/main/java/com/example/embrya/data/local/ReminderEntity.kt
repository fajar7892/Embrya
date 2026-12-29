package com.example.embrya.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reminders",
    indices = [Index(value = ["userId"])]
)
@kotlinx.serialization.Serializable
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val userId: Long,
    val pesan: String,
    val createdAt: Long = System.currentTimeMillis(),
    val sudahDibaca: Boolean = false
)
