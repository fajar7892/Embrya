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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.text.style.TextAlign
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
fun HasilAnalisisScreen(
    riskLevel: RiskLevel,
    onSaveSuccess: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showWaDialog by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }

    val riskColors = LocalRiskColors.current
    val scrollState = rememberScrollState()

    val (bannerBg, bannerFg, icon, titleText, descText) = when (riskLevel) {
        RiskLevel.GREEN -> Quintet(
            riskColors.greenContainer,
            riskColors.green,
            Icons.Default.CheckCircle,
            "KONDISI AMAN",
            "KLASIFIKASI RISIKO: HIJAU — Tidak ada tanda bahaya tercatat."
        )
        RiskLevel.YELLOW -> Quintet(
            riskColors.yellowContainer,
            riskColors.yellow,
            Icons.Default.Warning,
            "WASPADA",
            "KLASIFIKASI RISIKO: KUNING — Terdeteksi gejala yang memerlukan perhatian dan konsultasi."
        )
        RiskLevel.RED -> Quintet(
            riskColors.redContainer,
            riskColors.red,
            Icons.Default.Error,
            "SEGERA KE IGD",
            "KLASIFIKASI RISIKO: MERAH — Terdeteksi tanda bahaya kehamilan yang membutuhkan tindakan darurat!"
        )
    }

    if (showWaDialog) {
        AlertDialog(
            onDismissRequest = { showWaDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = "WhatsApp",
                    tint = TealPrimary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "Simulasi Kontak WhatsApp Nakes",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = "Ini adalah simulasi. Tidak ada data kesehatan yang dikirim ke pihak luar.\n\nDalam keadaan darurat (Risiko Merah/Kuning), jangan menunggu balasan pesan sebelum memeriksakan diri ke IGD terdekat.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showWaDialog = false }) {
                    Text("Buka WhatsApp (Simulasi wa.me)", fontWeight = FontWeight.Bold, color = TealPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWaDialog = false }) {
                    Text("Tutup", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = "Hasil Tersimpan",
                    tint = TealPrimary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "Hasil Tersimpan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Text(
                    text = "Hasil analisis terbaru telah disimpan secara lokal dan tersedia di bagian Riwayat Pemantauan.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                PrimaryButton(
                    text = "Buka pemeriksaan dan riwayat",
                    onClick = {
                        showSaveDialog = false
                        onSaveSuccess()
                    }
                )
            }
        )
    }

    Scaffold(
        topBar = {
            EmbryaTopBar(
                title = "Hasil Analisis SPKK",
                subtitle = "Hasil klasifikasi kondisi kesehatan harian",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            Surface(
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (riskLevel == RiskLevel.RED || riskLevel == RiskLevel.YELLOW) {
                        val waText = if (riskLevel == RiskLevel.RED) "WA Nakes" else "WA Bidan"
                        SecondaryButton(
                            text = waText,
                            onClick = { showWaDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                        PrimaryButton(
                            text = "Simpan Rekap",
                            onClick = { showSaveDialog = true },
                            modifier = Modifier.weight(1f),
                            containerColor = if (riskLevel == RiskLevel.RED) riskColors.red else TealPrimary
                        )
                    } else {
                        PrimaryButton(
                            text = "Simpan Riwayat",
                            onClick = { showSaveDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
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
            // Banner Utama Klasifikasi Risiko
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(bannerBg)
                    .padding(20.dp)
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = descText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = bannerFg.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = icon,
                            contentDescription = titleText,
                            tint = bannerFg,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = titleText,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = bannerFg
                        )
                    }
                }
            }

            // Legenda 3 Tingkat Risiko
            EmbryaCard {
                Text(
                    text = "Legenda Tingkat Risiko SPKK",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    RiskBadge(level = RiskLevel.GREEN, customText = "Hijau = Aman")
                    RiskBadge(level = RiskLevel.YELLOW, customText = "Kuning = Waspada")
                    RiskBadge(level = RiskLevel.RED, customText = "Merah = Darurat")
                }
            }

            // Peringatan Tren Otomatis (jika Kuning/Merah)
            if (riskLevel == RiskLevel.YELLOW) {
                EmbryaCard(
                    containerColor = riskColors.yellowContainer.copy(alpha = 0.4f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, riskColors.yellow)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Peringatan Tren",
                            tint = riskColors.yellow,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Peringatan Tren Otomatis",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = riskColors.yellow
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Contoh tren 2 hari: keluhan menetap. Hubungi bidan untuk evaluasi lebih lanjut.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            } else if (riskLevel == RiskLevel.RED) {
                EmbryaCard(
                    containerColor = riskColors.redContainer.copy(alpha = 0.4f),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, riskColors.red)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = "Peringatan Tren Bahaya",
                            tint = riskColors.red,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Peringatan Tren Otomatis",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = riskColors.red
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Contoh tren 3 hari: tanda bahaya berulang. Jangan menunggu balasan pesan, segera periksakan ke IGD!",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Kartu "Langkah Berikutnya" Bernomor
            EmbryaCard {
                val stepTitle = if (riskLevel == RiskLevel.GREEN) "Tips Pemantauan Mandiri" else "Langkah Berikutnya"
                Text(
                    text = stepTitle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                when (riskLevel) {
                    RiskLevel.RED -> {
                        NumberedRecommendationItem(1, "Segera ke IGD terdekat untuk pemeriksaan; jangan menunggu hasil rekap.")
                        NumberedRecommendationItem(2, "Minta keluarga atau pendamping mengantar. Jangan berkendara sendiri.")
                        NumberedRecommendationItem(3, "Jika mudah dijangkau, bawa Buku KIA atau hasil kontrol terakhir.")
                    }
                    RiskLevel.YELLOW -> {
                        NumberedRecommendationItem(1, "Hubungi bidan untuk membahas keluhan atau hasil pemeriksaan yang tercatat.")
                        NumberedRecommendationItem(2, "Minum sedikit demi sedikit jika mual. Catat perubahan keluhan.")
                        NumberedRecommendationItem(3, "Jika muncul tanda bahaya, segera cari pertolongan; jangan menunggu rekap.")
                    }
                    RiskLevel.GREEN -> {
                        NumberedRecommendationItem(1, "Lanjutkan kontrol sesuai jadwal yang diberikan bidan atau dokter.")
                        NumberedRecommendationItem(2, "Konsumsi makanan bergizi seimbang dan minum air yang cukup.")
                        NumberedRecommendationItem(3, "Catat keluhan baru dan pantau gerakan janin sesuai arahan tenaga kesehatan.")
                    }
                }
            }

            // Disclaimer Simulasi
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Disclaimer",
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Keterangan hasil simulasi (bukan diagnosis medis).",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun NumberedRecommendationItem(
    number: Int,
    text: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(TealPrimary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toString(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TealPrimary
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 18.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

private data class Quintet<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun HasilAnalisisScreenPreview() {
    EmbryaTheme {
        HasilAnalisisScreen(
            riskLevel = RiskLevel.RED,
            onSaveSuccess = {},
            onBackClick = {}
        )
    }
}
