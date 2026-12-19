package com.example.embrya.ui.screens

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.embrya.model.RiskLevel
import com.example.embrya.ui.components.EmbryaCard
import com.example.embrya.ui.components.EmbryaTopBar
import com.example.embrya.ui.components.PrimaryButton
import com.example.embrya.ui.components.RiskBadge
import com.example.embrya.ui.components.SecondaryButton
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.LocalRiskColors
import com.example.embrya.ui.theme.TealPrimary

@Composable
fun BerandaIbuHamilScreen(
    onNavigateToCekKeluhan: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    lastRiskLevel: RiskLevel = RiskLevel.GREEN
) {
    var showProfileDialog by remember { mutableStateOf(false) }
    var isSupplementTaken by remember { mutableStateOf(false) }
    var isWeeklyReportSent by remember { mutableStateOf(false) }

    val riskColors = LocalRiskColors.current
    val scrollState = rememberScrollState()

    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Profil",
                    tint = TealPrimary,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = {
                Text(
                    text = "Profil Ibu Hamil",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Nama: Ibu Siti Aminah",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Usia Kehamilan: 28 Minggu (Trimester 3)",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Puskesmas Pendamping: Puskesmas Melati",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showProfileDialog = false
                        onLogout()
                    }
                ) {
                    Text("Keluar dari akun", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) {
                    Text("Tutup", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            EmbryaTopBar(
                title = "Halo, Ibu Siti (28 Mg)",
                subtitle = "Usia Kehamilan: 28 Minggu",
                onProfileClick = { showProfileDialog = true }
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
            // Kartu "Status Risiko Terakhir"
            EmbryaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Status Risiko Terakhir",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Pemantauan hari ini",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    RiskBadge(level = lastRiskLevel)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Panel Status Banner
                val (bannerBg, bannerFg, statusText) = when (lastRiskLevel) {
                    RiskLevel.GREEN -> Triple(
                        riskColors.greenContainer,
                        riskColors.green,
                        "STATUS HARI INI: AMAN — Tidak ada tanda bahaya tercatat. Lanjutkan pemantauan harian."
                    )
                    RiskLevel.YELLOW -> Triple(
                        riskColors.yellowContainer,
                        riskColors.yellow,
                        "STATUS HARI INI: WASPADA — Terdapat keluhan yang perlu diperhatikan. Pantau perubahan."
                    )
                    RiskLevel.RED -> Triple(
                        riskColors.redContainer,
                        riskColors.red,
                        "STATUS HARI INI: DARURAT — Tanda bahaya terdeteksi! Segera periksakan ke IGD terdekat."
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bannerBg)
                        .padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Status Ikon",
                            tint = bannerFg,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = statusText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = bannerFg,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tombol + CEK KELUHAN
                PrimaryButton(
                    text = "+ CEK KELUHAN",
                    onClick = onNavigateToCekKeluhan
                )
            }

            // Kartu "Pengingat Suplemen"
            EmbryaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Medication,
                            contentDescription = "Suplemen",
                            tint = TealPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Pengingat Suplemen",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Status Badge
                    Surface(
                        color = if (isSupplementTaken) riskColors.greenContainer else riskColors.yellowContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isSupplementTaken) "Sudah dicatat" else "Belum Diminum",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSupplementTaken) riskColors.green else riskColors.yellow,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Jadwal Tablet Tambah Darah (TTD) — Malam ini pukul 20.00",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (isSupplementTaken) {
                    SecondaryButton(
                        text = "✓ Sudah dicatat",
                        onClick = { isSupplementTaken = false },
                        borderColor = riskColors.green,
                        contentColor = riskColors.green
                    )
                } else {
                    SecondaryButton(
                        text = "Tandai Sudah Diminum",
                        onClick = { isSupplementTaken = true }
                    )
                }
            }

            // Kartu "Rekap Mingguan"
            EmbryaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Rekap",
                            tint = TealPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Rekap Mingguan",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Surface(
                        color = if (isWeeklyReportSent) riskColors.greenContainer else riskColors.yellowContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isWeeklyReportSent) "Terkirim" else "Belum Melapor",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isWeeklyReportSent) riskColors.green else riskColors.yellow,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isWeeklyReportSent) "Rekap minggu ke-28 telah terkirim." else "Rekap minggu ke-28 belum dikirim",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Rekap sebelumnya diterima bidan dan dr. Andini, Sp.OG pada 10 Des 2026.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (!isWeeklyReportSent) {
                    PrimaryButton(
                        text = "Kirim Rekap Sekarang",
                        onClick = { isWeeklyReportSent = true }
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(riskColors.greenContainer)
                            .padding(vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Terkirim",
                            tint = riskColors.green,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Rekap Minggu Ini Terkirim",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = riskColors.green
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun BerandaIbuHamilScreenPreview() {
    EmbryaTheme {
        BerandaIbuHamilScreen(
            onNavigateToCekKeluhan = {},
            onLogout = {}
        )
    }
}
