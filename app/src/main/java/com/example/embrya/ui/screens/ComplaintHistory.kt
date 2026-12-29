package com.example.embrya.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.embrya.data.local.DailyCheckEntity
import com.example.embrya.data.local.needsReview
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import kotlinx.coroutines.launch
import com.example.embrya.ui.components.EmbryaCard
import com.example.embrya.util.DateUtils

internal fun DailyCheckEntity.displayTime() = DateUtils.format(tanggal) +
    if (DateUtils.todayEpochDay(createdAt) == tanggal) " · " + stamp(createdAt, "HH:mm") else ""

internal fun DailyCheckEntity.measurements() = listOfNotNull(
    beratBadanKg?.let { "Berat badan $it kg" },
    sistolik?.let { "Tekanan darah $it/$diastolik mmHg" }
).joinToString(" · ")

internal const val WELL_CONFIRMATION = "Saya merasa baik dan tidak ada keluhan hari ini"

internal fun DailyCheckEntity.details() = listOf(
    when {
        gejala.isNotEmpty() -> gejala.joinToString()
        catatan == WELL_CONFIRMATION -> "✓ $WELL_CONFIRMATION"
        else -> "Tidak ada keluhan tercatat"
    }, measurements(), catatan.takeUnless { it == WELL_CONFIRMATION }.orEmpty()
).filter { it.isNotBlank() }.joinToString("\n")

@Composable
internal fun ComplaintHistory(checks: List<DailyCheckEntity>,
    review: (suspend (DailyCheckEntity, String, String, Long) -> Boolean)? = null) {
    val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as com.example.embrya.EmbryaApplication
    val team by app.container.cloud.team.collectAsState()
    var version by remember { mutableLongStateOf(0L) }
    var editing by remember { mutableStateOf<Long?>(null) }
    var period by rememberSaveable { mutableIntStateOf(0) }
    var risk by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable { mutableStateOf("") }
    val labels = mapOf("" to "Semua", "GREEN" to "Risiko rendah", "YELLOW" to "Waspada", "RED" to "Darurat", "PENDING" to "Menunggu tinjauan")
    Text("Periode", fontWeight = FontWeight.SemiBold)
    Choices(listOf("Semua", "7 hari", "30 hari"), period) { period = it }
    var expanded by remember { mutableStateOf(false) }
    Box {
        Action("Risiko · ${labels[risk]} ▾", blush) { expanded = true }
        DropdownMenu(expanded, { expanded = false }) {
            labels.forEach { (code, label) ->
                DropdownMenuItem(text = { Text(label) }, onClick = { risk = code; expanded = false })
            }
        }
    }
    OutlinedTextField(query, { query = it }, label = { Text("Cari keluhan atau catatan") },
        modifier = Modifier.fillMaxWidth(), singleLine = true)
    val today = DateUtils.todayEpochDay()
    val filtered = checks.filter {
        (period == 0 || today - it.tanggal in 0L until (if (period == 1) 7L else 30L)) &&
            (risk.isEmpty() || risk == it.risiko || (risk == "PENDING" && it.needsReview)) &&
            (it.gejala + it.catatan + it.reviewNote.orEmpty()).any { text -> text.contains(query.trim(), ignoreCase = true) }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("${filtered.size} pemeriksaan", fontWeight = FontWeight.Bold)
        if (period != 0 || risk.isNotEmpty() || query.isNotBlank()) {
            TextButton(onClick = { period = 0; risk = ""; query = "" }) { Text("Hapus filter") }
        }
    }
    if (filtered.isEmpty()) Text(if (checks.isEmpty()) "Belum ada cek keluhan." else "Tidak ada hasil yang sesuai.")
    filtered.forEach { check ->
        EmbryaCard {
            Text(check.displayTime(), fontWeight = FontWeight.Bold)
            Text("Minggu ke-${check.mingguKehamilan} · ${labels[check.risiko] ?: check.risiko}")
            Spacer(Modifier.height(8.dp))
            Text(check.details())
            ReviewSummary(check)
            val earlier = team.history[check.id].orEmpty().dropLast(1)
            if (earlier.isNotEmpty()) {
                var show by remember(check.id) { mutableStateOf(false) }
                TextButton(onClick = { show = !show }) { Text(if (show) "Tutup riwayat" else "Riwayat koreksi (${earlier.size})") }
                if (show) earlier.asReversed().forEach { old ->
                    Text("${old.name} · ${stamp(old.time, "d MMM yyyy HH:mm")} · ${labels[old.risk]}")
                    Text(old.note)
                }
            }
            if (review != null) {
                TextButton(onClick = { version = team.history[check.id]?.lastOrNull()?.version ?: 0L; editing = check.id }) {
                    Text(if (check.reviewedAt == null) "Tinjau dan koreksi" else "Edit penilaian")
                }
            }
        }
    }
    val target = checks.firstOrNull { it.id == editing }
    if (target != null && review != null) {
        var level by remember(target.id) { mutableStateOf(target.risiko) }
        var note by remember(target.id) { mutableStateOf(target.reviewNote.orEmpty()) }
        var busy by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        AlertDialog(
            onDismissRequest = { if (!busy) editing = null },
            title = { Text("Penilaian pakar") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(target.displayTime())
                    Text(target.details())
                    Text("Hasil otomatis · ${labels[target.automaticRisk ?: target.risiko]}", fontWeight = FontWeight.Bold)
                    listOf("GREEN", "YELLOW", "RED").forEach { code ->
                        TextButton(onClick = { level = code }, enabled = !busy) {
                            RadioButton(selected = code == level, onClick = null)
                            Text(labels.getValue(code), Modifier.padding(start = 10.dp))
                        }
                    }
                    if ((target.automaticRisk ?: target.risiko) == "RED" && level != "RED")
                        Text("Hasil awal darurat. Pastikan pasien sudah dievaluasi sebelum menurunkan risiko.", color = MaterialTheme.colorScheme.error)
                    OutlinedTextField(note, { note = it }, enabled = !busy,
                        label = { Text("Alasan dan arahan untuk ibu") }, minLines = 2)
                    if (error) Text("Gagal menyimpan. Tutup dan buka kembali untuk memeriksa penilaian terbaru, izin, dan koneksi.", color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                TextButton(enabled = !busy && note.isNotBlank(), onClick = {
                    busy = true
                    scope.launch {
                        try {
                            if (review(target, level, note.trim(), version)) editing = null else error = true
                        } catch (e: android.database.SQLException) { error = true }
                        finally { busy = false }
                    }
                }) { Text("Simpan penilaian") }
            },
            dismissButton = { TextButton(enabled = !busy, onClick = { editing = null }) { Text("Batal") } }
        )
    }
}

@Composable
internal fun ReviewSummary(check: DailyCheckEntity) {
    if (check.needsReview) Text("Menunggu tinjauan pakar", fontWeight = FontWeight.Bold)
    val time = check.reviewedAt ?: return
    fun label(code: String?) = when (code) {
        "GREEN" -> "Risiko rendah"
        "YELLOW" -> "Waspada"
        "RED" -> "Darurat"
        else -> "—"
    }
    Spacer(Modifier.height(8.dp))
    Text("Hasil otomatis · ${label(check.automaticRisk)}")
    Text("Penilaian pakar · ${label(check.risiko)}", fontWeight = FontWeight.Bold)
    Text(check.reviewNote.orEmpty())
    Text("${check.reviewerName} · ${stamp(time, "d MMM yyyy HH:mm")}", style = MaterialTheme.typography.bodySmall)
}
