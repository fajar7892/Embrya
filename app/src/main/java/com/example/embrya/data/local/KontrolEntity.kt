package com.example.embrya.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Hasil kontrol klinik/puskesmas yang dicatat ibu hamil. */
@Entity(tableName = "kontrol_records", indices = [Index(value = ["userId"])])
data class KontrolEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val userId: Long,
    val tanggal: Long, // epoch day
    val beratBadanKg: Float? = null,
    val hbGdl: Float? = null,
    val sistolik: Int? = null,
    val diastolik: Int? = null,
    val risiko: String, // "GREEN", "YELLOW", "RED"
    val createdAt: Long = System.currentTimeMillis()
)
