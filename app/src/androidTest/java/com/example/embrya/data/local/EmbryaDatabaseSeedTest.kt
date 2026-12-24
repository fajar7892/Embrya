package com.example.embrya.data.local

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EmbryaDatabaseSeedTest {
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
    fun seedIsIdempotentAndLinksDemoPatientsToPakar() = runBlocking {
        seedDatabase(dao)
        seedDatabase(dao)

        val pakar = dao.getUserByEmail("dr.andini@email.com")
        assertNotNull(pakar)

        val demoEmails = listOf(
            "siti.aminah@email.com",
            "ratna.dewi@email.com",
            "maya.putri@email.com",
            "nurul.hidayah@email.com"
        )

        demoEmails.forEach { email ->
            val patient = dao.getUserByEmail(email)
            assertNotNull(patient)
            assertEquals(pakar?.id, patient?.pakarId)
        }

        val patients = dao.getPatientsByPakarId(pakar!!.id)
        assertEquals(4, patients.size)

        val risks = patients.associate { patient ->
            patient.email to dao.getDailyChecksForUser(patient.id).first().risiko
        }
        assertEquals("GREEN", risks["siti.aminah@email.com"])
        assertEquals("RED", risks["ratna.dewi@email.com"])
        assertEquals("YELLOW", risks["maya.putri@email.com"])
        assertEquals("GREEN", risks["nurul.hidayah@email.com"])
    }
}
