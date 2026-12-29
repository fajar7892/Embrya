package com.example.embrya.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.embrya.data.EmbryaRepository
import com.example.embrya.model.RiskLevel
import com.example.embrya.ui.components.EmbryaCard
import com.example.embrya.ui.components.EmbryaTopBar
import com.example.embrya.ui.components.InfoDialog
import com.example.embrya.ui.components.PrimaryButton
import com.example.embrya.ui.components.RiskBadge
import com.example.embrya.ui.components.RiskBanner
import com.example.embrya.ui.components.SecondaryButton
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.LocalRiskColors
import com.example.embrya.ui.theme.TealPrimary
import java.net.URLEncoder

@Composable
fun HasilAnalisisScreen(
    riskLevel: RiskLevel,
    check: com.example.embrya.data.local.DailyCheckEntity? = null,
    emergency: () -> Unit = {},
    optional: () -> Unit = {},
    onSaveSuccess: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showWaDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val riskColors = LocalRiskColors.current
    val scrollState = rememberScrollState()

    if (showWaDialog) {
        // Dialog aksi ganda (Buka WhatsApp & Tutup) sesuai spec, memerlukan AlertDialog
        AlertDialog(
            onDismissRequest = { showWaDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = "Ikon WhatsApp",
                    tint = TealPrimary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "Simulasi Kontak WhatsApp",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "Ini simulasi. Tidak ada data kesehatan yang dikirim. Dalam keadaan darurat, jangan menunggu balasan sebelum ke IGD.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWaDialog = false
                        try {
                            val message = "Halo, saya ingin berkonsultasi mengenai kondisi kehamilan saya."
                            val encodedMessage = URLEncoder.encode(message, "UTF-8")
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=$encodedMessage"))
                            context.startActivity(intent)
                        } catch (_: ActivityNotFoundException) {
                            Toast.makeText(context, "WhatsApp atau browser tidak ditemukan.", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Buka WhatsApp", fontWeight = FontWeight.Bold, color = TealPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWaDialog = false }) {
                    Text("Tutup", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            EmbryaTopBar(
                title = "Hasil pemeriksaan",
                subtitle = "Simulasi lokal · Bukan diagnosis medis",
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
                    if (riskLevel == RiskLevel.RED) {
                        PrimaryButton(text = "Bantuan Darurat", onClick = emergency,
                            containerColor = riskColors.red, modifier = Modifier.weight(1f))
                    } else {
                        SecondaryButton(text = "Catatan tambahan", onClick = optional, modifier = Modifier.weight(1f))
                    }
                    PrimaryButton(text = "Selesai", onClick = onSaveSuccess, modifier = Modifier.weight(1f))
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
            // Banner Utama Klasifikasi Risiko Reusable
            RiskBanner(level = riskLevel)
            check?.let { saved ->
                EmbryaCard {
                    Text(saved.displayTime(), fontWeight = FontWeight.Bold)
                    Text(saved.details())
                    ReviewSummary(saved)
                    Spacer(Modifier.height(10.dp))
                    Text("Alasan hasil simulasi", fontWeight = FontWeight.Bold)
                    Text(when {
                        com.example.embrya.model.SpkkEngine.highPressure(saved.sistolik, saved.diastolik) ->
                            "Tekanan darah yang diisi memenuhi aturan merah."
                        riskLevel == RiskLevel.GREEN && saved.gejala.isNotEmpty() ->
                            "Hanya keluhan ringan yang tercatat. Jika keluhan menetap atau memburuk, hubungi Pakar."
                        riskLevel == RiskLevel.GREEN ->
                            "Ibu menyatakan tidak ada keluhan. Tidak ada pemicu risiko dari data yang diisi."
                        riskLevel == RiskLevel.RED ->
                            "Keluhan yang dipilih memenuhi aturan untuk pemeriksaan segera."
                        saved.gejala.contains(com.example.embrya.model.Gejala.LAIN) ->
                            "Keluhan lain perlu ditinjau Pakar. Sistem tidak menilai isi teks bebas."
                        else -> "Keluhan yang dipilih perlu dikonsultasikan dengan Pakar."
                    })
                    if (saved.sistolik == null) Text("Tekanan darah tidak diisi dan tidak dinilai.", fontSize = 13.sp)
                }
            }
            if (riskLevel != RiskLevel.GREEN) {
                SecondaryButton(text = "Hubungi Pakar via WhatsApp", onClick = { showWaDialog = true })
            }
            if (riskLevel == RiskLevel.YELLOW) {
                EmbryaCard(
                    containerColor = riskColors.yellowContainer.copy(alpha = 0.4f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, riskColors.yellow)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Peringatan Waspada",
                            tint = riskColors.yellow,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Tindak lanjut",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = riskColors.yellow
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Hubungi Pakar untuk evaluasi lebih lanjut.",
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
                            contentDescription = "Peringatan Bahaya",
                            tint = riskColors.red,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Tindak lanjut",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = riskColors.red
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Jangan menunggu balasan pesan, segera periksakan ke IGD!",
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
                        NumberedRecommendationItem(1, "Hubungi Pakar untuk membahas keluhan atau hasil pemeriksaan yang tercatat.")
                        NumberedRecommendationItem(2, "Minum sedikit demi sedikit jika mual. Catat perubahan keluhan.")
                        NumberedRecommendationItem(3, "Jika muncul tanda bahaya, segera cari pertolongan; jangan menunggu rekap.")
                    }
                    RiskLevel.GREEN -> {
                        NumberedRecommendationItem(1, "Lanjutkan kontrol sesuai jadwal yang diberikan Pakar.")
                        NumberedRecommendationItem(2, "Konsumsi makanan bergizi seimbang dan minum air yang cukup.")
                        NumberedRecommendationItem(3, "Catat keluhan baru dan pantau gerakan janin sesuai arahan Pakar.")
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
                    contentDescription = "Disclaimer Medis",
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

@Preview(showBackground = true, widthDp = 320, fontScale = 1.5f)
@Composable
fun HasilAnalisisLegendNarrowPreview() {
    EmbryaTheme {
        EmbryaCard {
            Text(
                text = "Legenda Tingkat Risiko SPKK",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RiskBadge(level = RiskLevel.GREEN, customText = "Hijau = Risiko rendah")
                RiskBadge(level = RiskLevel.YELLOW, customText = "Kuning = Waspada")
                RiskBadge(level = RiskLevel.RED, customText = "Merah = Darurat")
            }
        }
    }
}
