package com.example.embrya.data

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.embrya.EmbryaApplication
import com.example.embrya.MainActivity
import com.example.embrya.data.local.JournalEntry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class CloudLoginTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun loginAndReadRemoteInstruction() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val fixture = File(context.noBackupFilesDir, "cloud-test.json")
        val message = File(context.noBackupFilesDir, "host-stamp.txt")
        assumeTrue(fixture.isFile && message.isFile)
        val stamp = message.readText().trim()
        val user = JSONArray(fixture.readText()).getJSONObject(1)
        require(user.getString("email").endsWith("@example.invalid"))
        ui.onAllNodes(hasSetTextAction())[0].performTextInput(user.getString("email"))
        ui.onAllNodes(hasSetTextAction())[1].performTextInput(user.getString("password"))
        ui.onNodeWithText("Masuk").performScrollTo().performClick()
        ui.waitUntil(45000) { ui.onAllNodesWithText("Beranda").fetchSemanticsNodes().isNotEmpty() }
        val container = (context.applicationContext as EmbryaApplication).container
        runBlocking {
            val id = requireNotNull(container.sessionManager.currentUserIdFlow.first())
            assertTrue(container.dao.getInstruksiForPatient(id).any { it.isi == "Uji komputer $stamp" })
            container.dao.saveEntry(JournalEntry(id,"activity","Uji emulator",stamp))
        }
        val before = container.cloud.generation.value
        ui.waitUntil(35000) { container.cloud.generation.value > before }
        runBlocking {
            container.authRepository.disconnect()
            container.sessionManager.clearSession()
        }
    }
}
