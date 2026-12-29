package com.example.embrya.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EmbryaDao {
    @Query("DELETE FROM users WHERE id=:id AND role='IBU_HAMIL'")
    suspend fun removeCachedPatient(id: Long)
    @Query("DELETE FROM instruksi_medis WHERE pasienId=:id")
    suspend fun clearInstructions(id: Long)
    @Query("DELETE FROM reminders WHERE userId=:id")
    suspend fun clearReminders(id: Long)
    @Query("""UPDATE daily_checks SET automaticRisk=COALESCE(automaticRisk,risiko),
        risiko=:risk,reviewerId=:actor,reviewerName=:name,reviewNote=:note,reviewedAt=:time
        WHERE id=:key AND userId=:patient""")
    suspend fun applyTeamReview(key: Long, patient: Long, actor: Long, name: String,
        risk: String, note: String, time: Long)

    @androidx.room.Upsert
    suspend fun cacheProfiles(profiles: List<UserEntity>)

    @Query("SELECT * FROM supplement_logs WHERE userId=:id ORDER BY id")
    suspend fun supplements(id: Long): List<SupplementLogEntity>

    @Query("DELETE FROM journal WHERE userId=:id")
    suspend fun clearJournal(id: Long)

    @Query("DELETE FROM photo_attachments WHERE userId=:id")
    suspend fun clearPhotos(id: Long)

    @Query("DELETE FROM daily_checks WHERE userId=:id")
    suspend fun clearChecks(id: Long)

    @Query("DELETE FROM weekly_recaps WHERE userId=:id")
    suspend fun clearRecaps(id: Long)

    @Query("DELETE FROM supplement_logs WHERE userId=:id")
    suspend fun clearSupplements(id: Long)

    @androidx.room.Transaction
    suspend fun removeHospital(entry: JournalEntry, replacement: JournalEntry?) {
        deleteEntry(entry)
        if (replacement != null) saveEntry(replacement.copy(value = 1))
    }

    @Query("SELECT * FROM journal WHERE userId = :userId ORDER BY timestamp DESC, id DESC")
    fun journal(userId: Long): Flow<List<JournalEntry>>

    @androidx.room.Upsert
    suspend fun saveEntry(entry: JournalEntry)

    @androidx.room.Delete
    suspend fun deleteEntry(entry: JournalEntry)

    @androidx.room.Transaction
    suspend fun setPrimary(entry: JournalEntry, old: JournalEntry?) {
        if (old != null && old.id != entry.id) saveEntry(old.copy(value = 0))
        saveEntry(entry.copy(value = 1))
    }

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Long): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUserById(userId: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE role = 'PAKAR'")
    suspend fun getListPakar(): List<UserEntity>

    @Query("SELECT * FROM users WHERE pakarId = :pakarId")
    suspend fun getPatientsByPakarId(pakarId: Long): List<UserEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("""
        UPDATE daily_checks SET automaticRisk = COALESCE(automaticRisk, risiko),
            risiko = :level, reviewNote = TRIM(:note), reviewedAt = :time, reviewerId = :expert,
            reviewerName = (SELECT namaLengkap FROM users WHERE id = :expert)
        WHERE id = :checkId AND userId = :patient AND :level IN ('GREEN','YELLOW','RED')
          AND LENGTH(TRIM(:note)) > 0
          AND EXISTS (SELECT 1 FROM users WHERE id = :patient AND pakarId = :expert)
          AND EXISTS (SELECT 1 FROM users WHERE id = :expert AND role = 'PAKAR')
    """)
    suspend fun reviewCheck(checkId: Long, patient: Long, expert: Long, level: String,
                            note: String, time: Long): Int

    // DailyCheck
    @Query("SELECT * FROM daily_checks WHERE userId = :userId ORDER BY tanggal DESC, createdAt DESC, id DESC")
    suspend fun getDailyChecksForUser(userId: Long): List<DailyCheckEntity>

    @Query("SELECT * FROM daily_checks WHERE userId = :userId ORDER BY tanggal DESC, createdAt DESC, id DESC")
    fun observeDailyChecksForUser(userId: Long): Flow<List<DailyCheckEntity>>

    @Query("SELECT * FROM daily_checks WHERE userId = :userId AND tanggal = :tanggal ORDER BY createdAt DESC, id DESC LIMIT 1")
    suspend fun getDailyCheckForDate(userId: Long, tanggal: Long): DailyCheckEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyCheck(check: DailyCheckEntity): Long

    // WeeklyRecap
    @Query("SELECT * FROM weekly_recaps WHERE userId = :userId AND mingguKe = :mingguKe LIMIT 1")
    suspend fun getWeeklyRecap(userId: Long, mingguKe: Int): WeeklyRecapEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeeklyRecap(recap: WeeklyRecapEntity): Long

    @Query("SELECT * FROM weekly_recaps WHERE userId = :userId")
    suspend fun getAllWeeklyRecaps(userId: Long): List<WeeklyRecapEntity>

    // SupplementLog
    @Query("SELECT * FROM supplement_logs WHERE userId = :userId AND tanggal = :tanggal LIMIT 1")
    suspend fun getSupplementLog(userId: Long, tanggal: Long): SupplementLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplementLog(log: SupplementLogEntity): Long

    // PhotoAttachment
    @Query("SELECT * FROM photo_attachments WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getPhotosForUser(userId: Long): List<PhotoAttachmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: PhotoAttachmentEntity): Long

    @Query("DELETE FROM photo_attachments WHERE id = :photoId")
    suspend fun deletePhotoById(photoId: Long)

    @Query("SELECT * FROM photo_attachments WHERE id = :photoId LIMIT 1")
    suspend fun getPhotoById(photoId: Long): PhotoAttachmentEntity?

    // InstruksiMedis
    @Query("SELECT * FROM instruksi_medis WHERE pasienId = :pasienId ORDER BY createdAt DESC")
    suspend fun getInstruksiForPatient(pasienId: Long): List<InstruksiMedisEntity>

    @Query("SELECT * FROM instruksi_medis WHERE pasienId = :pasienId ORDER BY createdAt DESC")
    fun observeInstruksiForPatient(pasienId: Long): Flow<List<InstruksiMedisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInstruksi(instruksi: InstruksiMedisEntity): Long

    @Update
    suspend fun updateInstruksi(instruksi: InstruksiMedisEntity)

    // Reminder
    @Query("SELECT * FROM reminders WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getRemindersForUser(userId: Long): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeRemindersForUser(userId: Long): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)
}
