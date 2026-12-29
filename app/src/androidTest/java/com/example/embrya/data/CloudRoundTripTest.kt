package com.example.embrya.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.embrya.data.local.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Opt in with three synthetic accounts in targetContext.noBackupFilesDir, never in the APK. */
@RunWith(AndroidJUnit4::class)
class CloudRoundTripTest {
    @Test fun patientAndExpertUseIndependentRoomCaches() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val fixture = File(context.noBackupFilesDir, "cloud-test.json")
        assumeTrue(fixture.isFile)
        val accounts = JSONArray(fixture.readText())
        val api = SupabaseApi()
        val store = AppContainer(context)
        suspend fun client(index: Int): Pair<CloudSync, EmbryaDao> {
            val account = accounts.getJSONObject(index)
            require(account.getString("email").endsWith("@example.invalid"))
            val auth = JSONObject(api.call("auth/v1/token?grant_type=password",
                JSONObject().put("email", account.getString("email")).put("password", account.getString("password"))))
            val session = CloudSession(api, auth)
            val cache = store.cacheFor(session.uid.toString())
            val engine = CloudSync(context, cache, session, account.getString("email"))
            engine.exchange()
            return engine to cache.embryoDao()
        }
        val (mom, m) = client(1)
        val (expert, e) = client(0)
        val (other, outside) = client(2)
        val patient = mom.id
        val now = System.currentTimeMillis()
        assertNotSame(m,e)
        assertEquals(expert.id, m.getUserById(patient)?.pakarId)
        val note = "uji-$now"
        val cid = m.insertDailyCheck(DailyCheckEntity(userId=patient, tanggal=21000,
            mingguKehamilan=24, gejala=listOf("LAIN"), minumSuplemen=false, polaMakan=true,
            catatan=note, beratBadanKg=60f, sistolik=118, diastolik=76, risiko="YELLOW"))
        m.saveEntry(JournalEntry(patient,"control","BB 60 · TD 118/76 · Hb 11.2",note))
        m.saveEntry(JournalEntry(patient,"activity","Jalan kaki",note))
        m.insertWeeklyRecap(WeeklyRecapEntity(userId=patient,mingguKe=24,status="TERKIRIM"))
        m.insertSupplementLog(SupplementLogEntity(userId=patient,tanggal=21000,sudahDiminum=true))
        val photo = File(context.filesDir, "test-$now.png")
        val image = android.graphics.Bitmap.createBitmap(8, 8, android.graphics.Bitmap.Config.ARGB_8888)
        photo.outputStream().use { image.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it) }
        val photoId = m.insertPhoto(PhotoAttachmentEntity(userId=patient, jenis="USG",label=note,filePath=photo.path))
        assertTrue(mom.exchange())
        assertTrue(expert.exchange())
        val downloaded = e.getPhotosForUser(patient).single { it.label == note }
        assertArrayEquals(photo.readBytes(), File(downloaded.filePath).readBytes())
        val received = e.getDailyChecksForUser(patient).single { it.catatan == note }
        assertEquals(118,received.sistolik)
        assertEquals(2,e.journal(patient).first().count { it.note == note })
        assertTrue(e.getSupplementLog(patient,21000)!!.sudahDiminum)
        assertEquals("TERKIRIM",e.getWeeklyRecap(patient,24)?.status)
        assertEquals(1,e.reviewCheck(received.id,patient,expert.id,"GREEN",note,now))
        e.insertInstruksi(InstruksiMedisEntity(pakarId=expert.id,pasienId=patient,isi=note))
        e.insertReminder(ReminderEntity(userId=patient,pesan=note))
        assertTrue(expert.exchange())
        assertTrue(mom.exchange())
        val reviewed = m.getDailyChecksForUser(patient).single { it.id == cid }
        assertEquals("GREEN",reviewed.risiko)
        assertEquals("YELLOW",reviewed.automaticRisk)
        assertEquals(note,reviewed.reviewNote)
        assertTrue(m.getInstruksiForPatient(patient).any { it.isi==note })
        assertTrue(m.getRemindersForUser(patient).any { it.pesan==note })
        assertFalse(mom.exchange())
        m.deletePhotoById(photoId)
        assertTrue(mom.exchange())
        assertTrue(expert.exchange())
        assertFalse(e.getPhotosForUser(patient).any { it.label == note })
        assertEquals(note,e.getDailyChecksForUser(patient).single { it.catatan == note }.reviewNote)
        photo.delete()
        other.exchange()
        assertNull(outside.getUserById(patient))
        assertTrue(outside.getDailyChecksForUser(patient).isEmpty())
        val denied = runCatching { other.session.rpc("save", JSONObject().put("target",patient)
            .put("payload",JSONObject()).put("expected",0)) }.exceptionOrNull()
        assertEquals(403,(denied as CloudFailure).status)
        listOf(mom,expert,other).forEach { it.session.signOut() }
    }
}
