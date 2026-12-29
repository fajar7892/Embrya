package com.example.embrya.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Entity(tableName = "journal")
@kotlinx.serialization.Serializable
data class JournalEntry(
    val userId: Long,
    val kind: String,
    val title: String,
    val note: String = "",
    val phone: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val value: Int = 0,
    val duration: Int = 0,
    val intensity: String = "",
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)

val JOURNAL_MIGRATION = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""CREATE TABLE journal (
            userId INTEGER NOT NULL, kind TEXT NOT NULL, title TEXT NOT NULL,
            note TEXT NOT NULL, phone TEXT NOT NULL, timestamp INTEGER NOT NULL,
            value INTEGER NOT NULL, duration INTEGER NOT NULL, intensity TEXT NOT NULL,
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL)""")
    }
}
