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

import com.example.embrya.model.validPhone

private fun Context.launchExternal(action: String, uri: String) {
    runCatching { startActivity(Intent(action, Uri.parse(uri))) }.onFailure {
        Toast.makeText(this, "Aplikasi tidak tersedia", Toast.LENGTH_SHORT).show()
    }
}

@Composable
internal fun Hospitals(user: UserEntity, dao: EmbryaDao, entries: List<JournalEntry>, emergency: Boolean, open: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val saved = entries.filter { it.kind == "hospital" }.sortedByDescending { it.value }
    var editing by remember { mutableStateOf<JournalEntry?>(null) }
    var deleting by remember { mutableStateOf<JournalEntry?>(null) }
    val current = editing
    if (current != null) {
        BackHandler { editing = null }
        HospitalForm(current, saved.none { it.id != current.id }, { editing = null }) { entry ->
            scope.launch {
                if (entry.value == 1) dao.setPrimary(entry, saved.firstOrNull()) else dao.saveEntry(entry)
                editing = null
            }
        }
        return
    }
    if (emergency) {
        Text("Bantuan Darurat", fontSize = 22.sp)
        Action("Telepon Ambulans 119", Color(0xFFB91C1C)) { ctx.launchExternal(Intent.ACTION_DIAL, "tel:119") }
        val prefs = ctx.getSharedPreferences("routine_${user.id}",0)
        var number by remember { mutableStateOf(prefs.getString("midwife","").orEmpty()) }
        var edit by remember { mutableStateOf(number.isEmpty()) }
        if (edit) {
            OutlinedTextField(number, { number = it }, Modifier.fillMaxWidth(), label = { Text("Nomor Pakar") })
            Action("Simpan nomor", blush, validPhone(number)) { prefs.edit().putString("midwife", number).apply(); edit = false }
        } else {
            Action("Telepon Pakar") { ctx.launchExternal(Intent.ACTION_DIAL, "tel:$number") }
            TextButton(onClick = { edit = true }) { Text("Ubah nomor Pakar") }
        }
    } else {
        Text("Rumah sakit rujukan", fontSize = 24.sp)
        Text("${saved.size} dari maksimal 3 RS. RS Utama akan tampil pertama saat darurat.")
    }
    if (saved.isEmpty()) Text("RS rujukan belum diatur.")
    saved.forEach { rs ->
        EmbryaCard {
            Text(if (rs.value == 1) "UTAMA" else "CADANGAN", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(rs.title, fontSize = 18.sp)
            Text(rs.note)
            Text("IGD · ${rs.phone}", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            if (emergency) PairActions("Telepon IGD", "Petunjuk arah", a = { ctx.launchExternal(Intent.ACTION_DIAL,"tel:${rs.phone}") },
                b = { ctx.launchExternal(Intent.ACTION_VIEW,"geo:0,0?q=" + Uri.encode(rs.title + " " + rs.note)) })
            else PairActions("Ubah", "Hapus", a = { editing = rs }, b = { deleting = rs })
        }
    }
    if (emergency) {
        Action("Kelola RS Rujukan", blush) { open("RS Rujukan") }
        Text("Bawa Buku KIA dan kartu BPJS.")
        return
    }
    deleting?.let { rs ->
        AlertDialog(onDismissRequest = { deleting = null }, title = { Text("Hapus ${rs.title}?") },
            text = { Text(if (rs.value == 1 && saved.size > 1) "${saved[1].title} akan menjadi RS utama." else "Data RS ini akan dihapus.") },
            confirmButton = { TextButton(onClick = {
                scope.launch { dao.removeHospital(rs, if (rs.value == 1) saved.getOrNull(1) else null); deleting = null }
            }) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Batal") } })
    }
    entries.filter { it.kind == "suggestion" }.forEach { item ->
        EmbryaCard {
            Text("Saran RS dari pakar", fontWeight = FontWeight.Bold)
            Text("${item.title}\n${item.note}\nIGD · ${item.phone}\n${item.intensity}")
            Action("Terima", enabled = saved.size < 3) {
                scope.launch { dao.saveEntry(item.copy(kind = "hospital", value = if (saved.isEmpty()) 1 else 0)) }
            }
            Action("Tolak", Color.White) { scope.launch { dao.deleteEntry(item) } }
        }
    }
    Action("+ Tambah RS manual", enabled = saved.size < 3) {
        editing = JournalEntry(user.id, "hospital","",value = if (saved.isEmpty()) 1 else 0)
    }
    Action("Cari RS terdekat di peta", Color.White) { ctx.launchExternal(Intent.ACTION_VIEW,"geo:0,0?q=rumah+sakit") }
}

@Composable
private fun HospitalForm(item: JournalEntry, only: Boolean, cancel: () -> Unit, save: (JournalEntry) -> Unit) {
    var name by rememberSaveable { mutableStateOf(item.title) }
    var address by rememberSaveable { mutableStateOf(item.note) }
    var phone by rememberSaveable { mutableStateOf(item.phone) }
    var primary by rememberSaveable { mutableStateOf(item.value == 1) }
    var message by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val suggestion = item.kind == "suggestion"
    Text(if (suggestion) "Sarankan RS Rujukan" else "Isi data RS rujukan", fontSize = 21.sp)
    OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Nama RS") })
    OutlinedTextField(address, { address = it }, Modifier.fillMaxWidth(), label = { Text("Alamat lengkap") })
    OutlinedTextField(phone, { phone = it }, Modifier.fillMaxWidth(), label = { Text("Telepon IGD") }, isError = phone.isNotEmpty() && !validPhone(phone))
    Text("Gunakan nomor resmi dengan awalan 0 atau +62.")
    if (suggestion) OutlinedTextField(message, { message = it }, Modifier.fillMaxWidth(), label = { Text("Catatan pakar") })
    else if (!only && item.value == 0) Tick("Jadikan RS Utama",primary) { primary = !primary }
    Action(if (suggestion) "Kirim saran" else "Simpan RS", enabled = !busy && name.isNotBlank() && address.isNotBlank() && validPhone(phone)) {
        busy = true
        save(item.copy(title = name.trim(), note = address.trim(), phone = phone, value = if (primary) 1 else 0, intensity = message))
    }
    Action("Batal", Color.White, click = cancel)
}

@Composable
internal fun PatientJournal(user: UserEntity, container: AppContainer) {
    val dao = container.dao
    val entries by remember(user.id) { dao.journal(user.id) }.collectAsState(emptyList())
    val scope = rememberCoroutineScope()
    var mode by remember(user.id) { mutableIntStateOf(1) }
    val now = System.currentTimeMillis()
    val (recent, older) = entries.filter { it.kind == "activity" && it.timestamp <= now }
        .partition { now - it.timestamp <= 86400000L }
    var expanded by rememberSaveable(user.id) { mutableStateOf(false) }
    EmbryaCard {
        Text("Aktivitas 24 jam terakhir", fontWeight = FontWeight.Bold)
        if (recent.isEmpty()) Text("Belum ada aktivitas dalam 24 jam terakhir.")
        recent.forEach { Text(stamp(it.timestamp) + " · " + it.description(), Modifier.padding(vertical = 6.dp)) }
        if (older.isNotEmpty()) {
            TextButton(onClick = { expanded = !expanded }) {
                Text(if (expanded) "Tutup riwayat" else "Riwayat sebelumnya (${older.size})")
            }
            if (expanded) older.forEach {
                Text(stamp(it.timestamp) + " · " + it.description(), Modifier.padding(vertical = 6.dp))
            }
        }
        entries.filter { it.kind == "feedback" || it.kind == "suggestion" }.forEach { Text(it.title) }
    }
    when (mode) {
        1 -> {
            Action("Beri Catatan Aktivitas") { mode = 2 }
            Action("Sarankan RS Rujukan",Color.White) { mode = 3 }
        }
        2 -> {
            var message by remember { mutableStateOf("") }
            OutlinedTextField(message, { message = it }, Modifier.fillMaxWidth(), label = { Text("Catatan aktivitas") })
            Action("Kirim catatan",enabled = message.isNotBlank()) {
                scope.launch { dao.saveEntry(JournalEntry(user.id,"feedback",message)); mode = 1 }
            }
        }
        3 -> HospitalForm(JournalEntry(user.id,"suggestion",""), false, { mode = 1 }) {
            scope.launch { dao.saveEntry(it); mode = 1 }
        }
    }
}
