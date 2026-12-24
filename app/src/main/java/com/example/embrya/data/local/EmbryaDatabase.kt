package com.example.embrya.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.embrya.util.PasswordHasher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        DailyCheckEntity::class,
        WeeklyRecapEntity::class,
        SupplementLogEntity::class,
        PhotoAttachmentEntity::class,
        InstruksiMedisEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(EmbryaTypeConverters::class)
abstract class EmbryaDatabase : RoomDatabase() {
    abstract fun embryoDao(): EmbryaDao

    companion object {
        @Volatile
        private var INSTANCE: EmbryaDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): EmbryaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EmbryaDatabase::class.java,
                    "embrya_database"
                )
                    // fallbackToDestructiveMigration hanya untuk debug development/prototipe lokal
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance

                // Seeding dijalankan untuk setiap startup agar database lama/parsial
                // juga dilengkapi. seedDatabase sendiri bersifat idempotent.
                scope.launch(Dispatchers.IO) {
                    seedDatabase(instance.embryoDao())
                }
                instance
            }
        }
    }
}

suspend fun seedDatabase(dao: EmbryaDao) {
    val pakarId = dao.getUserByEmail("dr.andini@email.com")?.id
        ?: run {
            val saltPakar = PasswordHasher.generateSalt()
            val hashPakar = PasswordHasher.hashPassword("password123", saltPakar)
            dao.insertUser(
                UserEntity(
                    role = "PAKAR",
                    namaLengkap = "dr. Andini, Sp.OG",
                    email = "dr.andini@email.com",
                    passwordHash = hashPakar,
                    salt = saltPakar,
                    noWhatsApp = "6281234567890"
                )
            )
        }

    // Seed 4 Patient Demos
    val todayEpoch = System.currentTimeMillis() / 86400000L

    // Patient 1: Siti Aminah (28 Mg, HPHT = today - (28 * 7))
    val hphtSiti = todayEpoch - (28 * 7).toLong()
    val sitiId = dao.getUserByEmail("siti.aminah@email.com")?.id
        ?: dao.insertUser(
            run {
                val salt = PasswordHasher.generateSalt()
                UserEntity(
                    role = "IBU_HAMIL",
                    namaLengkap = "Ibu Siti Aminah",
                    email = "siti.aminah@email.com",
                    passwordHash = PasswordHasher.hashPassword("password123", salt),
                    salt = salt,
                    hpht = hphtSiti,
                    pakarId = pakarId
                )
            }
        )
    ensurePatientLink(dao, sitiId, pakarId)
    if (dao.getDailyChecksForUser(sitiId).isEmpty()) {
        for (i in 6 downTo 0) {
            dao.insertDailyCheck(
                DailyCheckEntity(
                    userId = sitiId,
                    tanggal = todayEpoch - i.toLong(),
                    mingguKehamilan = 28,
                    gejala = emptyList(),
                    minumSuplemen = true,
                    polaMakan = true,
                    catatan = "Kondisi stabil hari ke-$i",
                    beratBadanKg = 65.4f,
                    sistolik = 118,
                    diastolik = 76,
                    risiko = "GREEN"
                )
            )
        }
    }

    // Patient 2: Ratna Dewi (34 Mg, Red risk due to high BP)
    val hphtRatna = todayEpoch - (34 * 7).toLong()
    val ratnaId = dao.getUserByEmail("ratna.dewi@email.com")?.id
        ?: dao.insertUser(
            run {
                val salt = PasswordHasher.generateSalt()
                UserEntity(
                    role = "IBU_HAMIL",
                    namaLengkap = "Ibu Ratna Dewi",
                    email = "ratna.dewi@email.com",
                    passwordHash = PasswordHasher.hashPassword("password123", salt),
                    salt = salt,
                    hpht = hphtRatna,
                    pakarId = pakarId
                )
            }
        )
    ensurePatientLink(dao, ratnaId, pakarId)
    if (dao.getDailyChecksForUser(ratnaId).isEmpty()) {
        dao.insertDailyCheck(
            DailyCheckEntity(
                userId = ratnaId,
                tanggal = todayEpoch,
                mingguKehamilan = 34,
                gejala = listOf("Tekanan darah tinggi", "Lemas berat"),
                minumSuplemen = true,
                polaMakan = true,
                catatan = "Tekanan darah 145/95",
                beratBadanKg = 70.1f,
                sistolik = 145,
                diastolik = 95,
                risiko = "RED"
            )
        )
    }

    // Patient 3: Maya Putri (22 Mg, Yellow risk, 1 unreported weekly recap)
    val hphtMaya = todayEpoch - (22 * 7).toLong()
    val mayaId = dao.getUserByEmail("maya.putri@email.com")?.id
        ?: dao.insertUser(
            run {
                val salt = PasswordHasher.generateSalt()
                UserEntity(
                    role = "IBU_HAMIL",
                    namaLengkap = "Ibu Maya Putri",
                    email = "maya.putri@email.com",
                    passwordHash = PasswordHasher.hashPassword("password123", salt),
                    salt = salt,
                    hpht = hphtMaya,
                    pakarId = pakarId
                )
            }
        )
    ensurePatientLink(dao, mayaId, pakarId)
    if (dao.getDailyChecksForUser(mayaId).isEmpty()) {
        dao.insertDailyCheck(
            DailyCheckEntity(
                userId = mayaId,
                tanggal = todayEpoch,
                mingguKehamilan = 22,
                gejala = listOf("Mual muntah berlebih"),
                minumSuplemen = false,
                polaMakan = true,
                catatan = "Mual berulang",
                beratBadanKg = 58.2f,
                sistolik = 112,
                diastolik = 74,
                risiko = "YELLOW"
            )
        )
    }
    if (dao.getWeeklyRecap(mayaId, 22) == null) {
        dao.insertWeeklyRecap(
            WeeklyRecapEntity(
                userId = mayaId,
                mingguKe = 22,
                status = "BELUM_DIKIRIM"
            )
        )
    }

    // Patient 4: Nurul Hidayah (19 Mg, Green)
    val hphtNurul = todayEpoch - (19 * 7).toLong()
    val nurulId = dao.getUserByEmail("nurul.hidayah@email.com")?.id
        ?: dao.insertUser(
            run {
                val salt = PasswordHasher.generateSalt()
                UserEntity(
                    role = "IBU_HAMIL",
                    namaLengkap = "Ibu Nurul Hidayah",
                    email = "nurul.hidayah@email.com",
                    passwordHash = PasswordHasher.hashPassword("password123", salt),
                    salt = salt,
                    hpht = hphtNurul,
                    pakarId = pakarId
                )
            }
        )
    ensurePatientLink(dao, nurulId, pakarId)
    if (dao.getDailyChecksForUser(nurulId).isEmpty()) {
        dao.insertDailyCheck(
            DailyCheckEntity(
                userId = nurulId,
                tanggal = todayEpoch,
                mingguKehamilan = 19,
                gejala = emptyList(),
                minumSuplemen = true,
                polaMakan = true,
                catatan = "Stabil normal",
                beratBadanKg = 55.0f,
                sistolik = 118,
                diastolik = 76,
                risiko = "GREEN"
            )
        )
    }
}

private suspend fun ensurePatientLink(dao: EmbryaDao, patientId: Long, pakarId: Long) {
    val patient = dao.getUserById(patientId)
    if (patient != null && patient.pakarId != pakarId) {
        dao.updateUser(patient.copy(pakarId = pakarId))
    }
}