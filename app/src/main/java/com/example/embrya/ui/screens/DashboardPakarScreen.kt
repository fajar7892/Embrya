package com.example.embrya.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.embrya.data.AppContainer
import com.example.embrya.data.local.UserEntity
import com.example.embrya.model.PatientRecord
import com.example.embrya.model.RiskLevel
import com.example.embrya.ui.components.EmbryaTopBar
import com.example.embrya.ui.components.PatientRowCard
import com.example.embrya.ui.components.StatCard
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.LocalRiskColors
import com.example.embrya.ui.theme.NavyPrimary
import com.example.embrya.ui.viewmodel.PakarViewModel
import com.example.embrya.util.PregnancyUtils

enum class PatientFilter {
    SEMUA,
    MERAH,
    KUNING,
    HIJAU,
    BELUM_LAPOR
}

@Composable
fun DashboardPakarScreen(
    currentPakar: UserEntity?,
    appContainer: AppContainer,
    onPatientClick: (UserEntity) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pakarId = currentPakar?.id ?: 0L
    val viewModel: PakarViewModel = viewModel(
        key = "pakar-$pakarId",
        factory = PakarViewModel.provideFactory(appContainer.dao, pakarId)
    )

    val patients by viewModel.patients.collectAsState()
    var selectedFilter by remember { mutableStateOf(PatientFilter.SEMUA) }
    val context = LocalContext.current
    val riskColors = LocalRiskColors.current

    val totalCount = patients.size
    val highRiskCount = patients.count { it.latestDailyCheck?.risiko == "RED" }
    val unReportedCount = patients.count { it.latestWeeklyRecap == null || it.latestWeeklyRecap?.status == "BELUM_DIKIRIM" }

    val filteredPatients = remember(patients, selectedFilter) {
        when (selectedFilter) {
            PatientFilter.SEMUA -> patients
            PatientFilter.MERAH -> patients.filter { it.latestDailyCheck?.risiko == "RED" }
            PatientFilter.KUNING -> patients.filter { it.latestDailyCheck?.risiko == "YELLOW" }
            PatientFilter.HIJAU -> patients.filter { it.latestDailyCheck?.risiko == "GREEN" || it.latestDailyCheck == null }
            PatientFilter.BELUM_LAPOR -> patients.filter { it.latestWeeklyRecap == null || it.latestWeeklyRecap?.status == "BELUM_DIKIRIM" }
        }
    }

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            EmbryaTopBar(
                title = "EMBRYA KLINIS",
                subtitle = "Dashboard Pakar — ${currentPakar?.namaLengkap ?: "dr. Andini, Sp.OG"}",
                isNavy = true,
                onLogoutClick = onLogout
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
            // StatCards Row Reusable
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Total Dipantau",
                    value = totalCount.toString(),
                    subtitle = "Pasien aktif",
                    containerColor = NavyPrimary.copy(alpha = 0.08f),
                    contentColor = NavyPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Risiko Tinggi",
                    value = highRiskCount.toString(),
                    subtitle = "Perlu tindakan",
                    containerColor = riskColors.redContainer,
                    contentColor = riskColors.red,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Belum Lapor",
                    value = unReportedCount.toString(),
                    subtitle = "Minggu ini",
                    containerColor = riskColors.yellowContainer,
                    contentColor = riskColors.yellow,
                    modifier = Modifier.weight(1f)
                )
            }

            // Header Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Rekap Laporan Pasien",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    color = NavyPrimary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Prioritas Risiko",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Filter Chips Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PatientFilter.entries.forEach { filter ->
                    val filterText = when (filter) {
                        PatientFilter.SEMUA -> "Semua"
                        PatientFilter.MERAH -> "Merah"
                        PatientFilter.KUNING -> "Kuning"
                        PatientFilter.HIJAU -> "Hijau"
                        PatientFilter.BELUM_LAPOR -> "Belum Lapor"
                    }
                    val isSelected = selectedFilter == filter
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                text = filterText,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // List Cards Pasien
            filteredPatients.forEach { item ->
                val user = item.patient
                val hpht = user.hpht
                val weeks = if (hpht != null) PregnancyUtils.pregnancyWeeks(hpht) else 28
                val risk = when (item.latestDailyCheck?.risiko) {
                    "RED" -> RiskLevel.RED
                    "YELLOW" -> RiskLevel.YELLOW
                    else -> RiskLevel.GREEN
                }
                val unreport = item.latestWeeklyRecap == null || item.latestWeeklyRecap?.status == "BELUM_DIKIRIM"
                val summaryText = item.latestDailyCheck?.let { check ->
                    if (check.sistolik != null && check.diastolik != null) {
                        "TD ${check.sistolik}/${check.diastolik} mmHg"
                    } else if (check.gejala.isNotEmpty()) {
                        check.gejala.joinToString(", ")
                    } else if (check.catatan.isNotBlank()) {
                        check.catatan
                    } else {
                        "Kondisi stabil"
                    }
                } ?: "Belum ada laporan harian"

                val lastReportText = item.latestDailyCheck?.let { check ->
                    val todayEpoch = System.currentTimeMillis() / 86400000L
                    val diff = todayEpoch - check.tanggal
                    when {
                        diff <= 0L -> "Hari ini"
                        diff == 1L -> "Kemarin"
                        else -> "$diff hari lalu"
                    }
                } ?: "Belum lapor"

                val record = PatientRecord(
                    id = user.id.toString(),
                    name = user.namaLengkap,
                    pregnancyAgeWeeks = weeks,
                    riskLevel = risk,
                    summary = summaryText,
                    hasNotReportedWeekly = unreport,
                    lastReportDate = lastReportText
                )
                PatientRowCard(
                    patient = record,
                    onClick = { onPatientClick(user) },
                    onRemindClick = {
                        viewModel.sendReminder(user.id, "Bidan mengingatkan Anda mengisi laporan mingguan") {
                            Toast.makeText(context, "Pengingat dikirim ke ${user.namaLengkap}", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            if (filteredPatients.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tidak ada pasien terdaftar untuk dipantau.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun DashboardPakarScreenPreview() {
    EmbryaTheme {
        // Preview placeholder
    }
}