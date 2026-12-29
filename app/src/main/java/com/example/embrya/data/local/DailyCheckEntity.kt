package com.example.embrya.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_checks",
    indices = [Index(value = ["userId"]), Index(value = ["userId", "tanggal"])]
)
@kotlinx.serialization.Serializable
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
    val createdAt: Long = System.currentTimeMillis(),
    val automaticRisk: String? = null,
    val reviewerId: Long? = null,
    val reviewerName: String? = null,
    val reviewNote: String? = null,
    val reviewedAt: Long? = null
)

internal val CHECK_HISTORY_MIGRATION = object : androidx.room.migration.Migration(2, 3) {
    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        db.execSQL("DROP INDEX IF EXISTS index_daily_checks_userId_tanggal")
        db.execSQL("CREATE INDEX index_daily_checks_userId_tanggal ON daily_checks(userId, tanggal)")
    }
}

val DailyCheckEntity.needsReview: Boolean
    get() = reviewedAt == null && com.example.embrya.model.Gejala.LAIN in gejala

internal val REVIEW_MIGRATION = object : androidx.room.migration.Migration(3, 4) {
    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE daily_checks ADD COLUMN automaticRisk TEXT")
        db.execSQL("ALTER TABLE daily_checks ADD COLUMN reviewerId INTEGER")
        db.execSQL("ALTER TABLE daily_checks ADD COLUMN reviewerName TEXT")
        db.execSQL("ALTER TABLE daily_checks ADD COLUMN reviewNote TEXT")
        db.execSQL("ALTER TABLE daily_checks ADD COLUMN reviewedAt INTEGER")
    }
}
