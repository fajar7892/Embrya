package com.example.embrya.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.embrya.data.AppContainer
import com.example.embrya.data.local.*
import com.example.embrya.ui.components.EmbryaCard
import com.example.embrya.ui.viewmodel.IbuHamilViewModel
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


internal val olive = com.example.embrya.ui.theme.TealPrimary
internal val blush = com.example.embrya.ui.theme.TealPrimaryContainer
internal val ink = com.example.embrya.ui.theme.OnSurfaceLight
internal fun stamp(time: Long, pattern: String = "d MMMM yyyy") =
    SimpleDateFormat(pattern, Locale("id", "ID")).format(Date(time))
internal fun mealKey() = "meal_" + stamp(System.currentTimeMillis(), "yyyyMMdd")

@Composable
internal fun Action(label: String, color: Color = olive, enabled: Boolean = true, click: () -> Unit) {
    Surface(onClick = click, enabled = enabled, shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        color = if (enabled) color else Color.LightGray,
        border = if (color == Color.White) BorderStroke(1.dp, Color(0xFFD7E5DE)) else null,
        contentColor = if (color == blush || color == Color.White || !enabled) olive else Color.White) {
        Box(Modifier.padding(6.dp), contentAlignment = Alignment.Center) {
            Text(label, fontSize = 14.sp, lineHeight = 17.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun PairActions(first: String, second: String, color: Color = Color.White, a: () -> Unit, b: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) { Action(first, color, click = a) }
        Box(Modifier.weight(1f)) { Action(second, color, click = b) }
    }
}

@Composable
fun MotherTools(user: UserEntity, container: AppContainer, page: String, week: Int,
    updateWeek: (Int) -> Unit, open: (String) -> Unit, tab: (Int) -> Unit, modifier: Modifier = Modifier) {
    val dao = container.dao
    val entries by remember(user.id) { dao.journal(user.id) }.collectAsState(emptyList())
    val checks by remember(user.id) { dao.observeDailyChecksForUser(user.id) }.collectAsState(emptyList())
    val context = LocalContext.current
    val prefs = remember(user.id) { context.getSharedPreferences("routine_${user.id}", 0) }
    val scope = rememberCoroutineScope()
    val daily = page == "Catatan tambahan"
    val back = { when (page) { "Catatan tambahan" -> tab(3); "Catat Aktivitas" -> open("Aktivitas hari ini"); "RS Rujukan" -> open("Darurat"); else -> open("") } }
    BackHandler(onBack = back)
    Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).then(if (daily) Modifier else Modifier.systemBarsPadding()).imePadding()) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!daily) Box(Modifier.width(40.dp)) { Action("←", blush, click = back) }
                Text(page,
                    fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            }
        }
        key(page) {
            val form = page == "Catat Aktivitas"
            Column(Modifier.fillMaxSize().then(if (form) Modifier else Modifier.verticalScroll(rememberScrollState())).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (page) {
                    "Catatan tambahan" -> {
                        Text("Opsional", fontWeight = FontWeight.Bold)
                        Action("Hitung gerakan janin", blush) { open("Hitung Gerakan Janin") }
                        Action("Aktivitas dan riwayat", blush) { open("Aktivitas hari ini") }
                        Action("Selesai") { tab(0) }
                    }
                    "Hitung Gerakan Janin" -> {
                        var count by rememberSaveable { mutableIntStateOf(0) }
                        var start by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }
                        var seconds by remember { mutableLongStateOf(0) }
                        LaunchedEffect(start) {
                            while (true) { seconds = ((System.currentTimeMillis()-start)/1000).coerceAtLeast(0); delay(1000) }
                        }
                        Surface(shape = RoundedCornerShape(14.dp), color = olive, contentColor = Color.White) {
                            Column(Modifier.fillMaxWidth().padding(36.dp), horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("$count", fontSize = 54.sp, fontWeight = FontWeight.Bold)
                                Text("gerakan tercatat")
                                PairActions("−", "+", a = { if (count > 0) count-- }, b = { count++ })
                                Action("Simpan hasil", blush) {
                                    val result = JournalEntry(user.id, "movement", "$count gerakan dalam ${seconds/60} menit ${seconds%60} detik")
                                    scope.launch { dao.saveEntry(result); count = 0; start = System.currentTimeMillis() }
                                }
                            }
                        }
                        Text("Waktu berjalan: ${seconds/60} menit ${seconds%60} detik")
                        EmbryaCard {
                            Text("Riwayat", fontWeight = FontWeight.Bold)
                            entries.filter { it.kind == "movement" }.forEach { Text(stamp(it.timestamp,"d MMM HH:mm") + " · " + it.title) }
                        }
                    }
                    "Persiapan Persalinan" -> {
                        val items = listOf("Buku KIA", "KTP, KK, dan kartu BPJS", "Tempat dan penolong persalinan",
                            "Kendaraan ke faskes", "Pendamping persalinan", "Calon pendonor darah", "Dana persalinan", "Pakaian ibu dan perlengkapan bayi")
                        var ready by remember { mutableStateOf(prefs.getStringSet("ready", emptySet()).orEmpty().toSet()) }
                        Text("${ready.size} dari 8 siap · minggu ke-$week", Modifier.fillMaxWidth().background(Color(0xFFFFF8C2), RoundedCornerShape(16.dp)).padding(14.dp), color = ink)
                        items.forEach { name ->
                            Tick(name, name in ready) {
                                ready = if (name in ready) ready - name else ready + name
                                prefs.edit().putStringSet("ready", ready).apply()
                            }
                        }
                        Text("Rencana persalinan", fontWeight = FontWeight.Bold)
                        listOf("Tempat bersalin", "Penolong", "Pendamping", "Transportasi", "Pendonor", "Dana").forEach { name ->
                            var value by remember { mutableStateOf(prefs.getString(name, "").orEmpty()) }
                            OutlinedTextField(value, { value = it; prefs.edit().putString(name, it).apply() }, Modifier.fillMaxWidth(), label = { Text(name) })
                        }
                    }
                    "Jadwal ANC" -> {
                        var schedule by remember { mutableStateOf(prefs.getString("anc", "").orEmpty()) }
                        Text("Pemeriksaan berikutnya", fontWeight = FontWeight.Bold)
                        OutlinedTextField(schedule, { schedule = it }, Modifier.fillMaxWidth(), label = { Text("Tanggal, jam, Pakar, lokasi dan catatan") })
                        Action("Simpan jadwal", blush) {
                            prefs.edit().putString("anc", schedule).apply()
                            tab(2)
                            Toast.makeText(context, "Jadwal tersimpan", Toast.LENGTH_SHORT).show()
                        }
                    }
                    "Darurat", "RS Rujukan" -> Hospitals(user, dao, entries, page == "Darurat", open)
                    "Riwayat cek keluhan" -> ComplaintHistory(checks)
                    "Riwayat" -> History(entries, checks, user.namaLengkap) { tab(2) }
                    else -> Activities(user.id, dao, entries, page, open)
                }
            }
        }
    }
}

@Composable
internal fun Tick(label: String, selected: Boolean, click: () -> Unit) {
    Surface(onClick = click, color = if (selected) blush else Color.White, shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(selected, null)
            Text(label, Modifier.padding(start = 12.dp), color = ink)
        }
    }
}
