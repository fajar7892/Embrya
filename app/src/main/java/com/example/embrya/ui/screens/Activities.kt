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

import com.example.embrya.model.*

@Composable
internal fun Choices(options: List<String>, selected: Int, select: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEachIndexed { index, label ->
            Box(Modifier.weight(1f)) { Action(label, if (index == selected) olive else Color.White) { select(index) } }
        }
    }
}

@Composable
internal fun IntensitySettings() {
    val prefs = LocalContext.current.getSharedPreferences("intensity", 0)
    var expanded by remember { mutableStateOf(false) }
    Action(if (expanded) "Kembali ke aturan risiko" else "Kelola Intensitas Aktivitas") { expanded = !expanded }
    if (!expanded) return
    var medium by remember { mutableIntStateOf(prefs.getInt("medium", 3)) }
    var heavy by remember { mutableIntStateOf(prefs.getInt("heavy", 5)) }
    val points = remember { activityPoints.mapValues { prefs.getInt(it.key, it.value) }.toList().toMutableStateMap() }
    EmbryaCard {
        Text("Skor 0–7 = poin jenis + durasi + kelelahan", fontWeight = FontWeight.Bold)
        Text("Durasi ≤15 menit = 0 · 16–30 = 1 · >30 = 2\nKelelahan 1–2 = 0 · 3 = 1 · 4–5 = 2\nAngkat berat selalu dikategorikan Berat.")
        Text("Ringan 0–${medium-1} · Sedang $medium–${heavy-1} · Berat $heavy–7")
        Text("Batas bawah sedang")
        Choices((1..6).map { "$it" }, medium-1) { medium = it+1 }
        Text("Batas bawah berat")
        Choices((2..7).map { "$it" }, heavy-2) { heavy = it+2 }
        if (medium >= heavy) Text("Batas berat harus lebih tinggi dari sedang.")
        points.keys.sorted().forEach { name ->
            Text(name)
            Choices(listOf("0","1","2","3"), points.getValue(name)) { points[name] = it }
        }
        Action("Simpan aturan intensitas", enabled = medium < heavy) {
            val edit = prefs.edit().putInt("medium",medium).putInt("heavy",heavy)
            points.forEach { (name, value) -> edit.putInt(name, value) }
            edit.apply()
            expanded = false
        }
    }
}

@Composable
internal fun ColumnScope.Activities(uid: Long, dao: EmbryaDao, entries: List<JournalEntry>, page: String, open: (String) -> Unit) {
    val list = "Aktivitas hari ini"
    var editing by remember { mutableStateOf<JournalEntry?>(null) }
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val today = stamp(System.currentTimeMillis())
    if (page == list && editing == null) {
        Text(today.uppercase())
        Action("+ Catat aktivitas") { open("Catat Aktivitas") }
        Text("Aktivitas tercatat", fontSize = 20.sp)
        val items = entries.filter { it.kind == "activity" && stamp(it.timestamp) == today }
        if (items.isEmpty()) Text("Belum ada aktivitas hari ini.")
        items.forEach { item ->
            EmbryaCard {
                Text(item.description())
                Spacer(Modifier.height(10.dp))
                PairActions("Ubah", "Hapus", a = { editing = item }, b = {
                    android.app.AlertDialog.Builder(ctx).setTitle("Hapus aktivitas?").setMessage(item.title)
                        .setNegativeButton("Batal", null).setPositiveButton("Hapus") { _, _ -> scope.launch { dao.deleteEntry(item) } }.show()
                })
            }
        }
        val previous = entries.filter { it.kind == "activity" && stamp(it.timestamp) != today }
        if (previous.isNotEmpty()) {
            Text("Riwayat aktivitas", fontWeight = FontWeight.Bold)
            previous.sortedByDescending { it.timestamp }.forEach { item ->
                EmbryaCard { Text(stamp(item.timestamp) + " · " + item.description()) }
            }
        }
        return
    }
    val old = editing
    if (old != null) {
        BackHandler { editing = null }
        Text("Ubah aktivitas", fontSize = 22.sp)
    }
    var type by rememberSaveable { mutableStateOf(old?.title ?: page.takeIf { it in activityPoints }.orEmpty()) }
    var time by rememberSaveable { mutableStateOf(old?.let { stamp(it.timestamp,"HH:mm") }.orEmpty()) }
    var duration by rememberSaveable { mutableIntStateOf(durationChoice(old?.duration ?: 0)) }
    var fatigue by rememberSaveable { mutableIntStateOf(old?.value?.takeIf { it in 1..5 } ?: 0) }
    var note by rememberSaveable { mutableStateOf(old?.note.orEmpty()) }
    var menu by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val fieldColors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color(0xFF71867E),
        unfocusedContainerColor = MaterialTheme.colorScheme.surface, focusedContainerColor = MaterialTheme.colorScheme.surface)
    Column(if (page == list) Modifier else Modifier.weight(1f).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Jenis aktivitas", fontWeight = FontWeight.Bold)
        Box {
            Action(type.ifEmpty { "Pilih jenis aktivitas" } + "  ⌄", Color.White) { menu = true }
            DropdownMenu(menu, { menu = false }) {
                activityPoints.keys.forEach { DropdownMenuItem(text = { Text(it) }, onClick = { type = it; menu = false }) }
            }
        }
        OutlinedTextField(time, { time = it }, Modifier.fillMaxWidth(), colors = fieldColors, shape = RoundedCornerShape(8.dp), label = { Text("Jam (HH:mm)") },
            singleLine = true, isError = time.isNotEmpty() && !validTime(time),
            trailingIcon = { TextButton(onClick = {
                val now = Calendar.getInstance()
                android.app.TimePickerDialog(ctx, { _, h, m -> time = String.format(Locale.US,"%02d:%02d",h,m) },
                    now.get(Calendar.HOUR_OF_DAY),now.get(Calendar.MINUTE),true).show()
            }) { Text("Pilih jam") } })
        if (time.isNotEmpty() && !validTime(time)) Text("Gunakan format 24 jam, misalnya 07:30.", color = MaterialTheme.colorScheme.error)
        Text("Durasi", fontWeight = FontWeight.Bold)
        Choices(durations, duration) { duration = it }
        Text("Kelelahan · 1 tidak lelah / 5 sangat lelah", fontWeight = FontWeight.Bold)
        Choices((1..5).map { "$it" }, fatigue - 1) { fatigue = it+1 }
        Text(if (fatigue == 0) "Belum dipilih" else "Kelelahan $fatigue/5")
        OutlinedTextField(note, { note = it }, Modifier.fillMaxWidth(), colors = fieldColors, shape = RoundedCornerShape(8.dp), label = { Text("Catatan (opsional)") })
    }
    Action("Simpan aktivitas", enabled = !busy && type in activityPoints && validTime(time) &&
        fatigue in 1..5 && duration in durations.indices) {
        val prefs = ctx.getSharedPreferences("intensity",0)
        val level = activityLevel(type,prefs.getInt(type,activityPoints.getValue(type)),duration,fatigue,
            prefs.getInt("medium",3),prefs.getInt("heavy",5))
        val timestamp = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY,time.take(2).toInt())
            set(Calendar.MINUTE,time.takeLast(2).toInt())
            set(Calendar.SECOND,0)
            set(Calendar.MILLISECOND,0)
        }.timeInMillis
        if (timestamp > System.currentTimeMillis()) {
            Toast.makeText(ctx,"Jam aktivitas belum terjadi",Toast.LENGTH_SHORT).show()
        } else {
            busy = true
            scope.launch {
                dao.saveEntry(JournalEntry(uid,"activity",type,note,timestamp=timestamp,value=fatigue,
                    duration=old?.duration?.takeIf { durationChoice(it) == duration } ?: duration,
                    intensity=level,id=old?.id ?: 0L))
                editing = null
                open(list)
            }
        }
    }
}

internal fun JournalEntry.description() =
    "${stamp(timestamp,"HH:mm")} · $title · ${durationLabel(duration)}\n● $intensity · Kelelahan: ${fatigueLabel(value)}\n$note".trim()

internal fun DailyCheckEntity.summary() = listOfNotNull(com.example.embrya.util.DateUtils.format(tanggal, "d MMMM yyyy"), risiko,
    gejala.joinToString().ifBlank { null }, beratBadanKg?.let { "$it kg" },
    sistolik?.let { "TD $it/${diastolik ?: "–"}" }, catatan.ifBlank { null }).joinToString(" · ")

@Composable
internal fun History(entries: List<JournalEntry>, checks: List<DailyCheckEntity>, name: String, control: () -> Unit) {
    var period by rememberSaveable { mutableIntStateOf(0) }
    var type by rememberSaveable { mutableStateOf("Semua") }
    var risk by rememberSaveable { mutableStateOf("Semua") }
    val days = (0 until if (period == 0) 7 else 30).map {
        Calendar.getInstance().apply { add(Calendar.DATE,-it) }.timeInMillis
    }
    Text("Riwayat harian", fontSize = 24.sp)
    Text("Keluhan, hasil ukur, dan aktivitas dalam satu linimasa.")
    Choices(listOf("7 hari","30 hari"), period) { period = it }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(listOf("Semua") + activityPoints.keys, listOf("Semua","GREEN","YELLOW","RED")).forEachIndexed { index, opts ->
            var show by remember { mutableStateOf(false) }
            Box(Modifier.weight(1f)) {
                Action(if (index == 0) "Jenis: $type ⌄" else "Risiko: $risk ⌄", Color.White) { show = true }
                DropdownMenu(show, { show = false }) {
                    opts.forEach { DropdownMenuItem(text = { Text(it) }, onClick = {
                        if (index == 0) type = it else risk = it
                        show = false
                    }) }
                }
            }
        }
    }
    val records = entries.filter { it.kind == "activity" && (type == "Semua" || type == it.title) }.groupBy { stamp(it.timestamp) }
    val results = checks.filter { risk == "Semua" || risk == it.risiko }.groupBy { com.example.embrya.util.DateUtils.format(it.tanggal, "d MMMM yyyy") }
    val controls = entries.filter { it.kind == "control" && type == "Semua" && risk == "Semua" }.groupBy { stamp(it.timestamp) }
    val visible = days.filter {
        val date = stamp(it)
        (risk == "Semua" || date in results) && (type == "Semua" || date in records) && (date in results || date in records || date in controls)
    }
    if (visible.isEmpty()) Text("Tidak ada hasil") else {
        EmbryaCard {
            Text("Aktivitas vs keluhan", fontWeight = FontWeight.Bold)
            Text("Jumlah aktivitas · 🔴 Ada keluhan", fontSize = 12.sp)
            val max = visible.maxOf { records[stamp(it)].orEmpty().size }.coerceAtLeast(1)
            Row(Modifier.horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.Bottom) {
                days.reversed().forEach { day ->
                    val date = stamp(day)
                    val n = if (day in visible) records[date].orEmpty().size else 0
                    Column(Modifier.width(43.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (day in visible && results[date].orEmpty().any { it.gejala.isNotEmpty() }) "●" else " ", color = Color.Red)
                        Text("$n")
                        Box(Modifier.width(17.dp).height((80*n/max).dp).background(olive, RoundedCornerShape(4.dp)))
                        Text(stamp(day,"d/M"), fontSize = 11.sp)
                    }
                }
            }
        }
        Text("Grafik tidak menunjukkan hubungan sebab akibat.")
        visible.forEach { day ->
            val date = stamp(day)
            Text(date, fontWeight = FontWeight.Bold)
            EmbryaCard {
                controls[date]?.forEach { Text(it.title) }
                results[date]?.forEach { check ->
                    Text(check.summary())
                    if (com.example.embrya.util.DateUtils.todayEpochDay(check.createdAt) == check.tanggal) {
                        var details by remember(check.id) { mutableStateOf(false) }
                        TextButton(onClick = { details = !details }) { Text("Aktivitas 24 jam sebelumnya") }
                        if (details) Text(entries.filter { it.kind == "activity" && check.createdAt-it.timestamp in 0L..86400000L }
                            .joinToString("\n") { it.description() }.ifEmpty { "Tidak ada aktivitas" })
                    }
                }
                records[date]?.forEach { Text(it.description(), Modifier.padding(vertical = 5.dp)) }
            }
        }
    }
    if (visible.isNotEmpty()) {
        val ctx = LocalContext.current
        var preview by remember { mutableStateOf(false) }
        Action("Pratinjau PDF") { preview = true }
        if (preview) {
            val lines = buildList {
                add(name)
                visible.forEach { day ->
                    val date = stamp(day)
                    add(date)
                    controls[date]?.forEach { add(it.title) }
                    results[date]?.forEach { add(it.summary()) }
                    records[date]?.forEach { add(it.description()) }
                    entries.filter { it.kind == "movement" && stamp(it.timestamp) == date }.forEach { add(it.title) }
                }
            }
            AlertDialog(onDismissRequest = { preview = false }, title = { Text("Ringkasan aktivitas") },
                text = { Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text("Bagikan hanya kepada penerima tepercaya. Jangan menunda pertolongan.", color = MaterialTheme.colorScheme.error)
                    lines.forEach { Text(it) }
                } },
                confirmButton = { TextButton(onClick = { shareReport(ctx,lines) }) { Text("Bagikan PDF") } },
                dismissButton = { TextButton(onClick = { preview = false }) { Text("Tutup") } })
        }
    }
    Action("Pemeriksaan rutin", Color.White, click = control)
}
