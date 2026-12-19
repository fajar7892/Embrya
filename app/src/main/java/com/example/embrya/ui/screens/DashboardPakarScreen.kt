package com.example.embrya.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.embrya.model.PatientRecord
import com.example.embrya.model.RiskLevel
import com.example.embrya.ui.components.EmbryaCard
import com.example.embrya.ui.components.EmbryaTopBar
import com.example.embrya.ui.components.RiskBadge
import com.example.embrya.ui.components.SecondaryButton
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.LocalRiskColors
import com.example.embrya.ui.theme.NavyPrimary

enum class PatientFilter {
    SEMUA,
    MERAH,
    KUNING,
    HIJAU,
    BELUM_LAPOR
}

@Composable
fun DashboardPakarScreen(
    onPatientClick: (PatientRecord) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(PatientFilter.SEMUA) }
    val context = LocalContext.current
    val riskColors = LocalRiskColors.current

    val patients = remember {
        listOf(
            PatientRecord(
                id = "1",
                name = "Ibu Siti Aminah",
                pregnancyAgeWeeks = 28,
                riskLevel = RiskLevel.RED,
                summary = "Pusing & bengkak wajah/jari",
                hasNotReportedWeekly = false,
                lastReportDate = "Hari ini, 08:30",
                weightKg = 65.4f,
                bpSystolic = 142,
                bpDiastolic = 92,
                hbGdl = 11.2f,
                symptoms = listOf("Pusing hebat", "Pandangan kabur", "Bengkak wajah & jari")
            ),
            PatientRecord(
                id = "2",
                name = "Ibu Ratna Dewi",
                pregnancyAgeWeeks = 34,
                riskLevel = RiskLevel.RED,
                summary = "TD 145/95 mmHg (Hipertensi Kehamilan)",
                hasNotReportedWeekly = false,
                lastReportDate = "Kemarin",
                weightKg = 70.1f,
                bpSystolic = 145,
                bpDiastolic = 95,
                hbGdl = 10.8f,
                symptoms = listOf("Tekanan darah tinggi", "Lemas berat")
            ),
            PatientRecord(
                id = "3",
                name = "Ibu Maya Putri",
                pregnancyAgeWeeks = 22,
                riskLevel = RiskLevel.YELLOW,
                summary = "Mual berulang & lemas",
                hasNotReportedWeekly = true,
                lastReportDate = "5 hari lalu",
                weightKg = 58.2f,
                bpSystolic = 112,
                bpDiastolic = 74,
                hbGdl = 11.5f,
                symptoms = listOf("Mual muntah berlebih")
            ),
            PatientRecord(
                id = "4",
                name = "Ibu Nurul Hidayah",
                pregnancyAgeWeeks = 19,
                riskLevel = RiskLevel.GREEN,
                summary = "Kondisi stabil, pemeriksaan normal",
                hasNotReportedWeekly = false,
                lastReportDate = "Hari ini",
                weightKg = 55.0f,
                bpSystolic = 118,
                bpDiastolic = 76,
                hbGdl = 12.1f,
                symptoms = emptyList()
            )
        )
    }

    val filteredPatients = remember(selectedFilter, patients) {
        when (selectedFilter) {
            PatientFilter.SEMUA -> patients
            PatientFilter.MERAH -> patients.filter { it.riskLevel == RiskLevel.RED }
            PatientFilter.KUNING -> patients.filter { it.riskLevel == RiskLevel.YELLOW }
            PatientFilter.HIJAU -> patients.filter { it.riskLevel == RiskLevel.GREEN }
            PatientFilter.BELUM_LAPOR -> patients.filter { it.hasNotReportedWeekly }
        }
    }

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            EmbryaTopBar(
                title = "EMBRYA KLINIS",
                subtitle = "Dashboard Pakar — dr. Andini, Sp.OG",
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
            // StatCards Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Total Dipantau",
                    value = "24",
                    subtitle = "Pasien aktif",
                    containerColor = NavyPrimary.copy(alpha = 0.08f),
                    contentColor = NavyPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Risiko Tinggi",
                    value = "2",
                    subtitle = "Perlu tindakan",
                    containerColor = riskColors.redContainer,
                    contentColor = riskColors.red,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Belum Lapor",
                    value = "3",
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
                PatientFilter.values().forEach { filter ->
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
            filteredPatients.forEach { patient ->
                PatientRowCard(
                    patient = patient,
                    onClick = { onPatientClick(patient) },
                    onRemindClick = {
                        Toast.makeText(
                            context,
                            "Pengingat simulasi telah dikirim ke ${patient.name}",
                            Toast.LENGTH_SHORT
                        ).show()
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
                        text = "Tidak ada pasien dalam kategori filter ini.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = contentColor.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = contentColor.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun PatientRowCard(
    patient: PatientRecord,
    onClick: () -> Unit,
    onRemindClick: () -> Unit
) {
    val riskColors = LocalRiskColors.current

    EmbryaCard(
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = patient.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${patient.pregnancyAgeWeeks} Mg",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = patient.summary,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Laporan: ${patient.lastReportDate}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            RiskBadge(level = patient.riskLevel)
        }

        if (patient.hasNotReportedWeekly) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = riskColors.yellowContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Belum mengisi laporan mingguan",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = riskColors.yellow,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                SecondaryButton(
                    text = "Ingatkan Pasien",
                    onClick = onRemindClick,
                    modifier = Modifier.width(130.dp),
                    borderColor = riskColors.yellow,
                    contentColor = riskColors.yellow
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun DashboardPakarScreenPreview() {
    EmbryaTheme {
        DashboardPakarScreen(
            onPatientClick = {},
            onLogout = {}
        )
    }
}
