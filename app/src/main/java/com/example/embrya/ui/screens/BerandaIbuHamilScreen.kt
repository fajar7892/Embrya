package com.example.embrya.ui.screens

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
    currentUser: UserEntity?,
    appContainer: AppContainer,
    onNavigateToCekKeluhan: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val userId = currentUser?.id ?: 0L
    val viewModel: IbuHamilViewModel = viewModel(
        factory = IbuHamilViewModel.provideFactory(appContainer.dao, userId)
    )

    val latestCheck by viewModel.latestDailyCheck.collectAsState()
    val supplementTaken by viewModel.supplementTakenToday.collectAsState()
    val weeklyRecap by viewModel.weeklyRecapStatus.collectAsState()
    val reminders by viewModel.reminders.collectAsState()

    var showProfileDialog by remember { mutableStateOf(false) }

    val hpht = currentUser?.hpht
    val pregnancyWeeks = if (hpht != null) PregnancyUtils.pregnancyWeeks(hpht) else 28
    val hplEpoch = if (hpht != null) PregnancyUtils.estimatedDueDate(hpht) else 0L
    val hplDateStr = if (hplEpoch > 0) {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = hplEpoch * 86400000L }
        String.format("%02d/%02d/%d", cal.get(java.util.Calendar.DAY_OF_MONTH), cal.get(java.util.Calendar.MONTH) + 1, cal.get(java.util.Calendar.YEAR))
    } else "-"

    val hphtStr = if (hpht != null) {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = hpht * 86400000L }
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

    if (showProfileDialog) {
        InfoDialog(
            title = "Profil Ibu Hamil",
            onDismiss = { showProfileDialog = false },
            icon = Icons.Default.AccountCircle,
            dismissText = "Tutup",
            content = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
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
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = {
                            showProfileDialog = false
                            onLogout()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Keluar dari akun",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        )
    }

    Scaffold(
        topBar = {
            EmbryaTopBar(
                title = "Halo, ${currentUser?.namaLengkap?.substringAfter("Ibu ") ?: "Siti"} ($pregnancyWeeks Mg)",
                subtitle = "Usia Kehamilan: $pregnancyWeeks Minggu",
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
                                text = "Pesan dari Pakar / Bidan",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = riskColors.yellow
                            )
                            Text(
                                text = unreadReminder.pesan,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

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
                            text = "Pemantauan harian",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    RiskBadge(level = riskLevel)
                }

                Spacer(modifier = Modifier.height(14.dp))

                val (bannerBg, bannerFg, statusText) = if (latestCheck == null) {
                    Triple(
                        riskColors.greenContainer,
                        riskColors.green,
                        "Belum ada pemeriksaan hari ini. Silakan ketuk tombol di bawah untuk cek keluhan."
                    )
                } else {
                    when (riskLevel) {
                        RiskLevel.GREEN -> Triple(
                            riskColors.greenContainer,
                            riskColors.green,
                            "STATUS HARI INI: AMAN — ${latestCheck?.catatan ?: "Tidak ada tanda bahaya tercatat"}."
                        )
                        RiskLevel.YELLOW -> Triple(
                            riskColors.yellowContainer,
                            riskColors.yellow,
                            "STATUS HARI INI: WASPADA — ${latestCheck?.catatan ?: "Terdapat keluhan yang perlu diperhatikan"}."
                        )
                        RiskLevel.RED -> Triple(
                            riskColors.redContainer,
                            riskColors.red,
                            "STATUS HARI INI: DARURAT — ${latestCheck?.catatan ?: "Tanda bahaya terdeteksi"}!"
                        )
                    }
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
                            contentDescription = "Status Ikon Hari Ini",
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
                            contentDescription = "Pengingat Suplemen",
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

                    Surface(
                        color = if (supplementTaken) riskColors.greenContainer else riskColors.yellowContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (supplementTaken) "Sudah dicatat" else "Belum Diminum",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (supplementTaken) riskColors.green else riskColors.yellow,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Jadwal Tablet Tambah Darah (TTD) — Hari ini",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (supplementTaken) {
                    SecondaryButton(
                        text = "✓ Sudah dicatat",
                        onClick = { viewModel.markSupplementToday(false) },
                        borderColor = riskColors.green,
                        contentColor = riskColors.green
                    )
                } else {
                    SecondaryButton(
                        text = "Tandai Sudah Diminum",
                        onClick = { viewModel.markSupplementToday(true) }
                    )
                }
            }

            // Kartu "Rekap Mingguan"
            val isSent = weeklyRecap?.status == "TERKIRIM"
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
                            contentDescription = "Rekap Mingguan",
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
                        color = if (isSent) riskColors.greenContainer else riskColors.yellowContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isSent) "Terkirim" else "Belum Melapor",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSent) riskColors.green else riskColors.yellow,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isSent) "Rekap minggu ke-$pregnancyWeeks telah terkirim." else "Rekap minggu ke-$pregnancyWeeks belum dikirim",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(6.dp))

                val recapDateStr = weeklyRecap?.dikirimPada?.let { DateFormat.format("dd MMM yyyy", Date(it)).toString() }
                if (recapDateStr != null) {
                    Text(
                        text = "Rekap sebelumnya diterima bidan dan pakar pada $recapDateStr.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (!isSent) {
                    PrimaryButton(
                        text = "Kirim Rekap Sekarang",
                        onClick = { viewModel.sendWeeklyRecap() }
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
        // Preview placeholder
    }
}
