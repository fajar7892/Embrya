package com.example.embrya.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "instruksi_medis",
    indices = [Index(value = ["pasienId"]), Index(value = ["pakarId"])]
)
@kotlinx.serialization.Serializable
data class InstruksiMedisEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val pakarId: Long,
    val pasienId: Long,
    val isi: String,
    val createdAt: Long = System.currentTimeMillis(),
    val sudahDibaca: Boolean = false
)
