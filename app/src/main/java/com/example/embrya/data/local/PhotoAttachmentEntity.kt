package com.example.embrya.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "photo_attachments",
    indices = [Index(value = ["userId"])]
)
@kotlinx.serialization.Serializable
data class PhotoAttachmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val userId: Long,
    val jenis: String, // "USG", "LAB", "BUKU_KIA", "LAINNYA"
    val label: String,
    val filePath: String,
    val createdAt: Long = System.currentTimeMillis()
)
