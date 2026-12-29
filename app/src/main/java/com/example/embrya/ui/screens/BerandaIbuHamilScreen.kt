package com.example.embrya.ui.screens
import kotlinx.coroutines.launch
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.embrya.data.AppContainer
import com.example.embrya.data.local.UserEntity
import com.example.embrya.model.RiskLevel
import com.example.embrya.ui.components.EmbryaCard
import com.example.embrya.ui.components.EmbryaTopBar
import com.example.embrya.ui.components.InfoDialog
import com.example.embrya.ui.components.PrimaryButton
import com.example.embrya.ui.components.RiskBadge
import com.example.embrya.ui.components.SecondaryButton
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.LocalRiskColors
import com.example.embrya.ui.theme.TealPrimary
import com.example.embrya.ui.viewmodel.IbuHamilViewModel
import com.example.embrya.util.PregnancyUtils
import java.util.Date

@Composable
fun BerandaIbuHamilScreen(
    profile: Boolean,
    week: Int,
    updateWeek: (Int) -> Unit,
    navigate: (Int) -> Unit,
    currentUser: UserEntity?,
    appContainer: AppContainer,
    onNavigateToCekKeluhan: () -> Unit,
    onLogout: () -> Unit,
    openTool: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val userId = currentUser?.id ?: 0L
    val viewModel: IbuHamilViewModel = viewModel(
        key = "ibu-$userId", factory = IbuHamilViewModel.provideFactory(appContainer.dao, userId)
    )

    val latestCheck by viewModel.latestDailyCheck.collectAsState()
    val supplementTaken by viewModel.supplementTakenToday.collectAsState()
    val weeklyRecap by viewModel.weeklyRecapStatus.collectAsState()
    val reminders by remember(userId) { appContainer.dao.observeRemindersForUser(userId) }.collectAsState(emptyList())
    val messages by remember(userId) { appContainer.dao.observeInstruksiForPatient(userId) }.collectAsState(emptyList())
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    androidx.compose.runtime.LaunchedEffect(userId, appContainer.cloud.generation.collectAsState().value) { viewModel.loadData() }


    val hpht = currentUser?.hpht
    val pregnancyWeeks = week
    val hplEpoch = if (hpht != null) PregnancyUtils.estimatedDueDate(hpht) else 0L
    val hplDateStr = if (hplEpoch > 0) {
        val cal = com.example.embrya.util.DateUtils.calendarOf(hplEpoch)
        String.format("%02d/%02d/%d", cal.get(java.util.Calendar.DAY_OF_MONTH), cal.get(java.util.Calendar.MONTH) + 1, cal.get(java.util.Calendar.YEAR))
    } else "-"

    val hphtStr = if (hpht != null) {
        val cal = com.example.embrya.util.DateUtils.calendarOf(hpht)
        String.format("%02d/%02d/%d", cal.get(java.util.Calendar.DAY_OF_MONTH), cal.get(java.util.Calendar.MONTH) + 1, cal.get(java.util.Calendar.YEAR))
    } else "-"

    val trimester = PregnancyUtils.trimester(pregnancyWeeks)

    val riskLevel = when (latestCheck?.risiko) {
        "RED" -> RiskLevel.RED
        "YELLOW" -> RiskLevel.YELLOW
        "GREEN" -> RiskLevel.GREEN
        else -> RiskLevel.GREEN
    }

    val riskColors = LocalRiskColors.current
    val scrollState = rememberScrollState()

    if (profile) {
        Column(modifier.fillMaxSize().verticalScroll(scrollState).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Profil", style = MaterialTheme.typography.headlineMedium)
            EmbryaCard {
                    Text(
                        text = "Nama: ${currentUser?.namaLengkap ?: "Ibu Siti Aminah"}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Usia Kehamilan: $pregnancyWeeks Minggu (Trimester $trimester)",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Tanggal HPHT: $hphtStr",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Perkiraan Lahir (HPL): $hplDateStr",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
            }
            var editing by remember { mutableStateOf(false) }
            Action("Atur usia kehamilan", blush) { editing = !editing }
            if (editing) {
                Text("Penyesuaian untuk sesi ini. HPHT dan HPL tetap.")
                PairActions("− 1 minggu", "+ 1 minggu", a = { updateWeek((week - 1).coerceAtLeast(4)) },
                    b = { updateWeek((week + 1).coerceAtMost(42)) })
            }
            MonitoringConsent(appContainer)
            Action("Riwayat cek keluhan", Color.White) { openTool("Riwayat cek keluhan") }
            Action("Riwayat pemantauan", Color.White) { openTool("Riwayat") }
            Action("Persiapan persalinan", Color.White) { openTool("Persiapan Persalinan") }
            TextButton(onClick = onLogout) { Text("Keluar dari akun", color = MaterialTheme.colorScheme.error) }
        }
        return
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    val schedule = context.getSharedPreferences("routine_$userId", 0).getString("anc", null)

    Scaffold(
        topBar = {
            EmbryaTopBar(
                title = "Halo, ${currentUser?.namaLengkap?.substringAfter("Ibu ") ?: "Siti"}",
                subtitle = stamp(System.currentTimeMillis(), "EEEE, d MMMM yyyy"),
                onProfileClick = { navigate(4) }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!appContainer.cloud.team.collectAsState().value.sharing) {
                TextButton(onClick = { navigate(4) }) { Text("Pemantauan Pakar belum aktif · Atur di Profil") }
            }
            messages.firstOrNull { !it.sudahDibaca }?.let { message ->
                EmbryaCard {
                    Text("Instruksi Pakar", fontWeight = FontWeight.Bold)
                    Text(message.isi)
                    TextButton(onClick = { scope.launch {
                        appContainer.dao.updateInstruksi(message.copy(sudahDibaca = true))
                    } }) { Text("Tandai dibaca") }
                }
            }
            val unreadReminder = reminders.firstOrNull { !it.sudahDibaca }
            if (unreadReminder != null) {
                EmbryaCard(
                    containerColor = riskColors.yellowContainer.copy(alpha = 0.5f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, riskColors.yellow)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Pesan Peringatan",
                            tint = riskColors.yellow
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Pesan dari Pakar",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = riskColors.yellow
                            )
                            Text(
                                text = unreadReminder.pesan,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            TextButton(onClick = { scope.launch {
                                appContainer.dao.updateReminder(unreadReminder.copy(sudahDibaca = true))
                            } }) { Text("Tandai dibaca") }
                        }
                    }
                }
            }

            PregnancyOverview(pregnancyWeeks, trimester, hplDateStr)
            EmbryaCard {
                Text("Pemeriksaan terakhir", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                Spacer(Modifier.height(12.dp))
                val check = latestCheck
                if (check == null) {
                    Text("Belum ada pemeriksaan. Mulai cek harian untuk mencatat kondisi Ibu.")
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        RiskBadge(level = riskLevel)
                        Text(stamp(check.createdAt), fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ReviewSummary(check)
                    check.catatan?.takeIf { it.isNotBlank() }?.let {
                        Spacer(Modifier.height(10.dp))
                        Text(it, fontSize = 15.sp, lineHeight = 22.sp)
                    }
                }
                Spacer(Modifier.height(16.dp))
                PrimaryButton(text = "Mulai cek harian", onClick = onNavigateToCekKeluhan)
            }
            Surface(onClick = { openTool("Darurat") }, color = riskColors.redContainer,
                shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalHospital, null, tint = riskColors.red)
                    Text("Bantuan darurat", Modifier.weight(1f).padding(start = 12.dp),
                        color = riskColors.onRedContainer, fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.ChevronRight, null, tint = riskColors.red)
                }
            }
            val journal by remember(userId) { appContainer.dao.journal(userId) }.collectAsState(emptyList())
            val today = stamp(System.currentTimeMillis())
            val count = journal.count { it.kind == "activity" && stamp(it.timestamp) == today }
            Surface(onClick = { openTool("Aktivitas hari ini") },
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DirectionsWalk, null)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text("Aktivitas hari ini", fontWeight = FontWeight.Bold)
                        Text(if (count == 0) "Catat aktivitas dan lihat riwayat" else "$count aktivitas tercatat · Lihat riwayat",
                            fontSize = 13.sp)
                    }
                    Icon(Icons.Default.ChevronRight, null)
                }
            }
            EmbryaCard {
                Text("Pengingat hari ini", fontWeight = FontWeight.Bold)
                Tick("Sudah minum tablet tambah darah", supplementTaken) {
                    viewModel.markSupplementToday(!supplementTaken)
                }
                if (userId > 0) com.example.embrya.ReminderToggle(userId)
            }
            EmbryaCard(modifier = Modifier.clickable { navigate(2) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Event, null, tint = MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text("Kontrol berikutnya", fontWeight = FontWeight.Bold)
                        Text(schedule?.takeIf { it.isNotBlank() } ?: "Atur jadwal", fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Default.ChevronRight, null)
                }
            }
            if (weeklyRecap?.status == "TERKIRIM") Text("✓ Rekap minggu ini terkirim")
            else Action("Kirim rekap mingguan", Color.White) { viewModel.sendWeeklyRecap() }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

}

@Composable
private fun PregnancyOverview(week: Int, trimester: Int, due: String) {
    Row(Modifier.fillMaxWidth()
        .background(Brush.linearGradient(listOf(Color(0xFF114D47), Color(0xFF21786A))),
            RoundedCornerShape(24.dp)).padding(20.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("TRIMESTER $trimester", color = Color(0xFFBDEBDD), fontSize = 12.sp,
                letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
            Text("Minggu ke-$week", color = Color.White, fontSize = 24.sp,
                lineHeight = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text("Perkiraan lahir", color = Color(0xFFD1EEE6), fontSize = 13.sp)
            Text(due, color = Color.White, fontWeight = FontWeight.SemiBold)
        }
        Box(Modifier.size(88.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(78.dp)) {
                val ring = Stroke(6.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(Color.White.copy(alpha = 0.18f), style = ring)
                drawArc(Color(0xFFFFD2B5), -90f, 360f * (week / 40f).coerceIn(0f, 1f),
                    false, style = ring)
            }
            Icon(Icons.Default.Favorite, null, Modifier.size(34.dp), tint = Color(0xFFFFD2B5))
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun BerandaIbuHamilScreenPreview() {
    EmbryaTheme {
        // Preview placeholder
    }
}
