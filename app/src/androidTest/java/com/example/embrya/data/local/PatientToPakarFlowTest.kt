package com.example.embrya.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PatientToPakarFlowTest {
    private lateinit var database: EmbryaDatabase
    private lateinit var dao: EmbryaDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, EmbryaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.embryoDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun testPatientRegistrationCheckSavingAndPakarVisibilityFlow() = runBlocking {
        // 1. Daftar Pakar A dan Pakar B
        val pakarAId = dao.insertUser(
            UserEntity(
                role = "PAKAR",
                namaLengkap = "dr. Andini, Sp.OG",
                email = "dr.andini@email.com",
                passwordHash = "hashA",
                salt = "saltA"
            )
        )
        val pakarBId = dao.insertUser(
            UserEntity(
                role = "PAKAR",
                namaLengkap = "dr. Budi, Sp.OG",
                email = "dr.budi@email.com",
                passwordHash = "hashB",
                salt = "saltB"
            )
        )

        // 2. Daftar Pasien 1 (memilih Pakar A) dan Pasien 2 (memilih Pakar B)
        val todayEpoch = System.currentTimeMillis() / 86400000L
        val patient1Id = dao.insertUser(
            UserEntity(
                role = "IBU_HAMIL",
                namaLengkap = "Ibu Siti",
                email = "siti@email.com",
                passwordHash = "hash1",
                salt = "salt1",
                hpht = todayEpoch - (28 * 7),
                pakarId = pakarAId
            )
        )
        val patient2Id = dao.insertUser(
            UserEntity(
                role = "IBU_HAMIL",
                namaLengkap = "Ibu Ani",
                email = "ani@email.com",
                passwordHash = "hash2",
                salt = "salt2",
                hpht = todayEpoch - (20 * 7),
                pakarId = pakarBId
            )
        )

        // 3. Simpan pemeriksaan harian Pasien 1 dengan status risiko "RED"
        val check1Id = dao.insertDailyCheck(
            DailyCheckEntity(
                userId = patient1Id,
                tanggal = todayEpoch,
                mingguKehamilan = 28,
                gejala = listOf("Pusing hebat", "Pandangan kabur"),
                minumSuplemen = true,
                polaMakan = true,
                catatan = "Keluhan tinggi",
                sistolik = 145,
                diastolik = 95,
                risiko = "RED"
            )
        )
        assertTrue(check1Id > 0)

        // 4. Simpan pemeriksaan harian Pasien 2 dengan status risiko "GREEN"
        val check2Id = dao.insertDailyCheck(
            DailyCheckEntity(
                userId = patient2Id,
                tanggal = todayEpoch,
                mingguKehamilan = 20,
                gejala = emptyList(),
                minumSuplemen = true,
                polaMakan = true,
                catatan = "Normal",
                sistolik = 118,
                diastolik = 76,
                risiko = "GREEN"
            )
        )
        assertTrue(check2Id > 0)

        // 5. Verifikasi Data Terlihat oleh Pakar A
        val pakarAPatients = dao.getPatientsWithHealthDataByPakarId(pakarAId)
        assertEquals(1, pakarAPatients.size)

        val pakarAPatientRecord = pakarAPatients.first()
        assertEquals(patient1Id, pakarAPatientRecord.patient.id)
        assertEquals("Ibu Siti", pakarAPatientRecord.patient.namaLengkap)
        assertEquals(pakarAId, pakarAPatientRecord.patient.pakarId)

        val patient1Check = pakarAPatientRecord.latestDailyCheck
        assertNotNull(patient1Check)
        assertEquals(patient1Id, patient1Check?.userId)
        assertEquals("RED", patient1Check?.risiko)

        // 6. Verifikasi Data Terlihat oleh Pakar B (dan Pasien 1 dari Pakar A TIDAK muncul di Pakar B)
        val pakarBPatients = dao.getPatientsWithHealthDataByPakarId(pakarBId)
        assertEquals(1, pakarBPatients.size)

        val pakarBPatientRecord = pakarBPatients.first()
        assertEquals(patient2Id, pakarBPatientRecord.patient.id)
        assertEquals("Ibu Ani", pakarBPatientRecord.patient.namaLengkap)
        assertEquals(pakarBId, pakarBPatientRecord.patient.pakarId)

        val patient2Check = pakarBPatientRecord.latestDailyCheck
        assertNotNull(patient2Check)
        assertEquals(patient2Id, patient2Check?.userId)
        assertEquals("GREEN", patient2Check?.risiko)

        // Pastikan tidak ada kebocoran data antar pakar
        assertTrue(pakarAPatients.none { it.patient.id == patient2Id })
        assertTrue(pakarBPatients.none { it.patient.id == patient1Id })
    }
}
