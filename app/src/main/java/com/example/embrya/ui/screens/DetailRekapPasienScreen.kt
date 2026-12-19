package com.example.embrya.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.embrya.model.PatientRecord
import com.example.embrya.model.RiskLevel
import com.example.embrya.ui.components.EmbryaCard
import com.example.embrya.ui.components.EmbryaTopBar
import com.example.embrya.ui.components.PrimaryButton
import com.example.embrya.ui.components.RiskBadge
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.LocalRiskColors
import com.example.embrya.ui.theme.NavyPrimary
import com.example.embrya.ui.theme.TealPrimary

@Composable
fun DetailRekapPasienScreen(
    patient: PatientRecord,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var feedbackText by remember { mutableStateOf("") }
    var selectedPhotoZoom by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val riskColors = LocalRiskColors.current
    val scrollState = rememberScrollState()

    if (selectedPhotoZoom != null) {
        AlertDialog(
            onDismissRequest = { selectedPhotoZoom = null },
            title = {
                Text(
                    text = selectedPhotoZoom!!,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "Pratinjau Foto",
                            tint = TealPrimary,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Pratinjau Foto Lampiran Medis",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedPhotoZoom = null }) {
                    Text("Tutup", fontWeight = FontWeight.Bold, color = TealPrimary)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            EmbryaTopBar(
                title = "Detail Rekap Pasien",
                subtitle = "${patient.name} · ${patient.pregnancyAgeWeeks} minggu",
                isNavy = true,
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            Surface(
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    PrimaryButton(
                        text = "Kirim Instruksi Medis",
                        onClick = {
                            Toast.makeText(
                                context,
                                "Instruksi tercatat. Simulasi · Tidak ada pesan yang dikirim.",
                                Toast.LENGTH_LONG
                            ).show()
                            feedbackText = ""
                        },
                        containerColor = NavyPrimary
                    )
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
            // Header Pasien Card
            EmbryaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = patient.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Usia Kehamilan: ${patient.pregnancyAgeWeeks} Minggu (Trimester 3)",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Laporan Terakhir: ${patient.lastReportDate}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    RiskBadge(level = patient.riskLevel)
                }
            }

            // Grafik Tren Berat Badan & Tekanan Darah (Canvas Compose)
            EmbryaCard {
                Text(
                    text = "Grafik Tren Kesehatan (Minggu 25 - 28)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Ringkasan: ${patient.weightKg} kg · ${patient.bpSystolic}/${patient.bpDiastolic} mmHg",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyPrimary
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Canvas Chart Compose
                TrendCanvasChart(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Legenda Grafik
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(TealPrimary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Berat Badan (kg)", fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(riskColors.red)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Sistolik (mmHg)", fontSize = 12.sp)
                    }
                }
            }

            // Keluhan Harian (7 Hari Terakhir)
            EmbryaCard {
                Text(
                    text = "Keluhan Harian (7 Hari Terakhir)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(10.dp))

                SymptomHistoryRow("Hari Ini (08:30)", "Pusing hebat & pandangan kabur", RiskLevel.RED)
                SymptomHistoryRow("Kemarin", "Pusing hebat", RiskLevel.YELLOW)
                SymptomHistoryRow("3 Hari Lalu", "Mual berulang", RiskLevel.YELLOW)
            }

            // Lampiran Foto Lab / USG
            EmbryaCard {
                Text(
                    text = "Lampiran Foto Lab / USG",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Ketuk gambar untuk memperbesar.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PhotoThumbnailCard(
                        title = "USG Mg 28 • 05 Des",
                        subtitle = "Hasil USG Fetal",
                        onClick = { selectedPhotoZoom = "USG Mg 28 • 05 Des 2026" },
                        modifier = Modifier.weight(1f)
                    )
                    PhotoThumbnailCard(
                        title = "Buku KIA • Lab Hb",
                        subtitle = "Hasil Darah Rutin",
                        onClick = { selectedPhotoZoom = "Buku KIA • Lab Hb 11.2 g/dL" },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Umpan Balik / Instruksi Medis
            EmbryaCard {
                Text(
                    text = "Umpan Balik / Instruksi Medis",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tulis instruksi medis untuk bidan atau pasien.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = feedbackText,
                    onValueChange = { feedbackText = it },
                    placeholder = { Text("Tuliskan evaluasi & arahan dokter (misal: Rujuk ke RS, evaluasi ulang TD 2 jam lagi)...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun TrendCanvasChart(modifier: Modifier = Modifier) {
    val riskColors = LocalRiskColors.current
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // Background lines
        for (i in 1..3) {
            val y = height * (i / 4f)
            drawLine(
                color = Color.LightGray.copy(alpha = 0.5f),
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Seri 1: Weight (Teal)
        val weightPoints = listOf(
            Offset(0f, height * 0.75f),
            Offset(width * 0.33f, height * 0.65f),
            Offset(width * 0.66f, height * 0.55f),
            Offset(width, height * 0.45f)
        )

        val weightPath = Path().apply {
            moveTo(weightPoints[0].x, weightPoints[0].y)
            weightPoints.forEach { lineTo(it.x, it.y) }
        }

        drawPath(
            path = weightPath,
            color = TealPrimary,
            style = Stroke(width = 3.dp.toPx())
        )
        weightPoints.forEach { drawCircle(color = TealPrimary, radius = 5.dp.toPx(), center = it) }

        // Seri 2: BP Systolic (Red)
        val bpPoints = listOf(
            Offset(0f, height * 0.6f),
            Offset(width * 0.33f, height * 0.5f),
            Offset(width * 0.66f, height * 0.35f),
            Offset(width, height * 0.2f)
        )

        val bpPath = Path().apply {
            moveTo(bpPoints[0].x, bpPoints[0].y)
            bpPoints.forEach { lineTo(it.x, it.y) }
        }

        drawPath(
            path = bpPath,
            color = riskColors.red,
            style = Stroke(width = 3.dp.toPx())
        )
        bpPoints.forEach { drawCircle(color = riskColors.red, radius = 5.dp.toPx(), center = it) }
    }
}

@Composable
private fun SymptomHistoryRow(
    dateText: String,
    symptomText: String,
    riskLevel: RiskLevel
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = dateText, fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                Text(text = symptomText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            }
            RiskBadge(level = riskLevel)
        }
    }
}

@Composable
private fun PhotoThumbnailCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Image,
                contentDescription = title,
                tint = TealPrimary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(text = subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun DetailRekapPasienScreenPreview() {
    val dummyPatient = PatientRecord(
        id = "1",
        name = "Ibu Siti Aminah",
        pregnancyAgeWeeks = 28,
        riskLevel = RiskLevel.RED,
        summary = "Pusing & bengkak",
        lastReportDate = "Hari ini, 08:30",
        weightKg = 65.4f,
        bpSystolic = 142,
        bpDiastolic = 92,
        hbGdl = 11.2f
    )
    EmbryaTheme {
        DetailRekapPasienScreen(
            patient = dummyPatient,
            onBackClick = {}
        )
    }
}
