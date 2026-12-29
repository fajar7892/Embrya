package com.example.embrya.ui.screens

import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.embrya.data.AppContainer
import com.example.embrya.ui.components.EmbryaCard
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
internal fun MonitoringConsent(container: AppContainer) {
    val team by container.cloud.team.collectAsState()
    val scope = rememberCoroutineScope()
    var confirm by remember { mutableStateOf<Boolean?>(null) }
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    EmbryaCard {
        Text("Pemantauan tim Pakar", style = MaterialTheme.typography.titleMedium)
        Text(if (team.sharing) "Aktif · Tim ${team.group}" else "Tidak aktif")
        Text("Dengan izin Ibu, semua Pakar terverifikasi di tim ${team.group} dapat melihat profil, keluhan, aktivitas, kontrol, foto dan riwayat Ibu, serta memberi penilaian dan arahan.")
        Text("Ibu tetap dapat mencatat tanpa berbagi. Izin bisa dicabut kapan saja saat terhubung ke internet.")
        OutlinedButton(enabled = !busy, onClick = { confirm = !team.sharing }) {
            Text(if (busy) "Menyimpan…" else if (team.sharing) "Cabut izin" else "Izinkan pemantauan")
        }
        if (failed) Text("Perubahan belum terkonfirmasi. Periksa koneksi dan coba lagi.",color=MaterialTheme.colorScheme.error)
    }
    confirm?.let { allow ->
        AlertDialog(onDismissRequest = { confirm = null },
            title = { Text(if (allow) "Bagikan catatan dengan tim Pakar?" else "Cabut akses tim Pakar?") },
            text = { Text(if (allow) "Izin berlaku untuk riwayat lama dan catatan baru hingga Ibu mencabutnya."
                else "Setelah server mengonfirmasi, tim tidak bisa lagi mengambil data atau memberi penilaian baru. Riwayat tetap tersedia untuk Ibu.") },
            confirmButton = { TextButton(onClick = {
                confirm = null
                busy = true
                scope.launch {
                    failed = !container.cloud.submit("consent", JSONObject().put("allowed",allow))
                    busy = false
                }
            }) { Text(if (allow) "Saya setuju" else "Cabut akses") } },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text("Batal") } })
    }
}
