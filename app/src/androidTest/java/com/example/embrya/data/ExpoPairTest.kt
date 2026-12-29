package com.example.embrya.data

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.embrya.data.local.DailyCheckEntity
import com.example.embrya.util.DateUtils
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import org.json.JSONArray
import org.junit.*
import org.junit.runner.RunWith
import java.io.File

/** Run stages 1,3,5 on the mothers' device and 2,4,6 on the experts' device. */
@RunWith(AndroidJUnit4::class)
class ExpoPairTest {
    @Test fun teamConsent() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val fixture = File(context.noBackupFilesDir,"team.json")
        Assume.assumeTrue(fixture.isFile)
        val stage = requireNotNull(InstrumentationRegistry.getArguments().getString("stage")).toInt()
        val accounts = JSONArray(fixture.readText())
        fun account(index: Int) = accounts.getJSONObject(index)
        runBlocking {
            suspend fun login(index: Int): AppContainer {
                val entry = account(index)
                val email = entry.getString("email")
                require(email.endsWith("@embrya.example"))
                val app = AppContainer(context)
                val user = app.authRepository.login(email,entry.getString("password")).getOrThrow()
                Assert.assertEquals(if (stage%2==1) "IBU_HAMIL" else "PAKAR",user.role)
                app.sessionManager.saveUserId(user.id)
                return app
            }
            if (stage%2==1) {
                for (i in 0..1) {
                    val app = login(i)
                    val id = requireNotNull(app.sessionManager.currentUserIdFlow.first())
                    val cloud = app.cloud
                    if (stage==1) {
                        Assert.assertFalse(cloud.team.value.sharing)
                        if (app.dao.getDailyChecksForUser(id).isEmpty()) {
                            app.dao.insertDailyCheck(DailyCheckEntity(userId=id,tanggal=DateUtils.todayEpochDay(),
                                mingguKehamilan=28,gejala=listOf("Keluhan lainnya"),minumSuplemen=true,
                                polaMakan=true,catatan="Contoh expo",risiko="YELLOW"))
                            cloud.refresh()
                        }
                    }
                    if (stage==3 && i==1) {
                        val check = app.dao.getDailyChecksForUser(id).first()
                        Assert.assertEquals(2,cloud.team.value.history[check.id]?.size)
                        Assert.assertEquals("Pakar Rani",check.reviewerName)
                        Assert.assertTrue(app.dao.getInstruksiForPatient(id).any { it.isi.contains("Pakar Laras") })
                        Assert.assertTrue(app.dao.getRemindersForUser(id).any { it.pesan.contains("Pakar Rani") })
                        Assert.assertTrue(DemoRules(context,id).read().any { it.id=="team-test" })
                    }
                    val allowed = stage==1 || (stage==3 && i==0)
                    Assert.assertTrue(cloud.submit("consent",JSONObject().put("allowed",allowed)))
                    Assert.assertEquals(allowed,cloud.team.value.sharing)
                    app.authRepository.disconnect()
                }
            } else {
                val a=login(0)
                val b=login(1)
                val expected=when(stage){2->2;4->1;else->0}
                for (app in listOf(a,b)) {
                    val patients=app.cloud.team.value.patients
                    Assert.assertEquals(expected,patients.size)
                    val id=requireNotNull(app.sessionManager.currentUserIdFlow.first())
                    Assert.assertEquals(expected,app.dao.getPatientsByPakarId(id).size)
                }
                if (stage==2) {
                    val id=a.cloud.team.value.patients.single { a.dao.getUserById(it)?.namaLengkap=="Ibu Maya" }
                    val check=a.dao.getDailyChecksForUser(id).first()
                    context.getSharedPreferences("expo_test",0).edit().putLong("id",id).commit()
                    Assert.assertTrue(a.cloud.event(id,"reviews","Tinjauan pertama",check.id,"YELLOW",0))
                    Assert.assertFalse(b.cloud.event(id,"reviews","Versi lama",check.id,"RED",0))
                    val version=b.cloud.team.value.history.getValue(check.id).last().version
                    Assert.assertTrue(b.cloud.event(id,"reviews","Tinjauan kedua",check.id,"GREEN",version))
                    Assert.assertTrue(a.cloud.event(id,"instructions","Contoh arahan"))
                    Assert.assertTrue(b.cloud.event(id,"reminders","Contoh pengingat"))
                    val data=DemoRules(context,requireNotNull(a.sessionManager.currentUserIdFlow.first())).read()
                    val items=DemoRules(context,0).encode(data).put(JSONObject().put("id","team-test")
                        .put("condition","Keluhan lainnya").put("name","Simulasi tim").put("risk","YELLOW"))
                    Assert.assertTrue(a.cloud.submit("team_rules",JSONObject().put("expected",a.cloud.team.value.ruleVersion).put("items_in",items)))
                    b.cloud.refresh()
                    Assert.assertEquals(a.cloud.team.value.ruleVersion,b.cloud.team.value.ruleVersion)
                } else {
                    val id=context.getSharedPreferences("expo_test",0).getLong("id",0)
                    for (app in listOf(a,b)) {
                        Assert.assertNull(app.dao.getUserById(id))
                        Assert.assertTrue(app.dao.getDailyChecksForUser(id).isEmpty())
                        Assert.assertFalse(app.cloud.event(id,"instructions","Harus ditolak"))
                    }
                    if(stage==4) {
                        val store=DemoRules(context,requireNotNull(b.sessionManager.currentUserIdFlow.first()))
                        Assert.assertTrue(b.cloud.submit("team_rules",JSONObject().put("expected",b.cloud.team.value.ruleVersion)
                            .put("items_in",store.encode(store.read().filterNot { it.id=="team-test" }))))
                    }
                }
                a.authRepository.disconnect()
                b.authRepository.disconnect()
            }
        }
    }
}
