package com.example.embrya.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "supplement_logs",
    indices = [Index(value = ["userId", "tanggal"], unique = true)]
)
@kotlinx.serialization.Serializable
data class SupplementLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val userId: Long,
    val tanggal: Long, // epoch day
    val sudahDiminum: Boolean
)
