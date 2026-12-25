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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.embrya.model.RiskLevel
import com.example.embrya.ui.components.EmbryaTopBar
import com.example.embrya.ui.components.PatientRowCard
import com.example.embrya.ui.components.StatCard
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.LocalRiskColors
import com.example.embrya.ui.theme.NavyPrimary
import com.example.embrya.ui.viewmodel.PakarViewModel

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
        factory = PakarViewModel.provideFactory(appContainer.dao, pakarId)
    )

    LaunchedEffect(pakarId) {
        if (pakarId > 0L) {
            viewModel.loadPatients(pakarId)
        }
    }

    val patientItems by viewModel.patientItems.collectAsState()
    var selectedFilter by remember { mutableStateOf(PatientFilter.SEMUA) }
    val context = LocalContext.current
    val riskColors = LocalRiskColors.current

    val totalCount = patientItems.size
    val highRiskCount = patientItems.count { it.record.riskLevel == RiskLevel.RED }
    val unReportedCount = patientItems.count { it.record.hasNotReportedWeekly }

    val filteredItems = remember(patientItems, selectedFilter) {
        when (selectedFilter) {
            PatientFilter.SEMUA -> patientItems
            PatientFilter.MERAH -> patientItems.filter { it.record.riskLevel == RiskLevel.RED }
            PatientFilter.KUNING -> patientItems.filter { it.record.riskLevel == RiskLevel.YELLOW }
            PatientFilter.HIJAU -> patientItems.filter { it.record.riskLevel == RiskLevel.GREEN }
            PatientFilter.BELUM_LAPOR -> patientItems.filter { it.record.hasNotReportedWeekly }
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
            // StatCards Row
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
            filteredItems.forEach { item ->
                PatientRowCard(
                    patient = item.record,
                    onClick = { onPatientClick(item.user) },
                    onRemindClick = {
                        viewModel.sendReminder(item.user.id, "Bidan mengingatkan Anda mengisi laporan mingguan") {
                            Toast.makeText(context, "Pengingat dikirim ke ${item.user.namaLengkap}", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            if (filteredItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (patientItems.isEmpty())
                            "Belum ada pasien terdaftar untuk dipantau."
                        else
                            "Tidak ada pasien dalam kategori filter ini.",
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
    EmbryaToolingPlaceholder()
}

@Composable
fun EmbryaToolingPlaceholder() {
    // Placeholder
}
