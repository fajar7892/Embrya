package com.example.embrya.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Image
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.embrya.model.RiskLevel
import com.example.embrya.ui.components.EmbryaCard
import com.example.embrya.ui.components.EmbryaTopBar
import com.example.embrya.ui.components.PrimaryButton
import com.example.embrya.ui.components.RiskBadge
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.TealPrimary

data class HistoryItem(
    val title: String,
    val date: String,
    val location: String,
    val weight: String,
    val bp: String,
    val hb: String,
    val riskLevel: RiskLevel,
    val notes: String
)

@Composable
fun KontrolRutinScreen(
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    onProfileClick: (() -> Unit)? = null
) {
    var weightInput by remember { mutableStateOf("64.5") }
    var hbInput by remember { mutableStateOf("11.4") }
    var bpInput by remember { mutableStateOf("118/76") }

    var isPhotoAttached by remember { mutableStateOf(false) }
    var showSavedDialog by remember { mutableStateOf(false) }
    var selectedHistoryDetail by remember { mutableStateOf<HistoryItem?>(null) }

    val historyList = remember {
        listOf(
            HistoryItem(
                title = "Kontrol Bulanan Des",
                date = "5 Desember 2026",
                location = "ANC Puskesmas Melati",
                weight = "64.5 kg",
                bp = "118/76 mmHg",
                hb = "11.4 g/dL",
                riskLevel = RiskLevel.GREEN,
                notes = "Kondisi ibu dan janin stabil. Pertahankan asupan TTD."
            ),
            HistoryItem(
                title = "Evaluasi Keluhan Pusing",
                date = "28 November 2026",
                location = "Puskesmas Melati",
                weight = "63.8 kg",
                bp = "135/85 mmHg",
                hb = "11.0 g/dL",
                riskLevel = RiskLevel.YELLOW,
                notes = "Keluhan mual ringan & pusing. Disarankan istirahat cukup."
            ),
            HistoryItem(
                title = "Pemeriksaan USG Trimester 2",
                date = "10 November 2026",
                location = "Klinik Sp.OG dr. Andini",
                weight = "62.0 kg",
                bp = "120/80 mmHg",
                hb = "11.8 g/dL",
                riskLevel = RiskLevel.GREEN,
                notes = "Hasil USG normal, DJJ 142x/mnt."
            )
        )
    }

    val scrollState = rememberScrollState()

    if (showSavedDialog) {
        AlertDialog(
            onDismissRequest = { showSavedDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Tersimpan",
                    tint = TealPrimary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "Kontrol Disimpan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Text(
                    text = "Data kontrol pemeriksaan klinik/puskesmas berhasil dicatat ke dalam riwayat pemantauan.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showSavedDialog = false }) {
                    Text("OK", fontWeight = FontWeight.Bold, color = TealPrimary)
                }
            }
        )
    }

    if (selectedHistoryDetail != null) {
        val detail = selectedHistoryDetail!!
        AlertDialog(
            onDismissRequest = { selectedHistoryDetail = null },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = detail.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    RiskBadge(level = detail.riskLevel)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Tanggal: ${detail.date}", fontSize = 13.sp)
                    Text(text = "Fasilitas: ${detail.location}", fontSize = 13.sp)
                    Text(text = "BB: ${detail.weight} · TD: ${detail.bp} · Hb: ${detail.hb}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Catatan: ${detail.notes}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedHistoryDetail = null }) {
                    Text("Tutup", fontWeight = FontWeight.Bold, color = TealPrimary)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            EmbryaTopBar(
                title = "Kontrol Rutin & Riwayat",
                subtitle = "Pencatatan pemeriksaan ANC & foto USG",
                onBackClick = onBackClick,
                onProfileClick = onProfileClick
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
                        text = "Simpan Kontrol",
                        onClick = { showSavedDialog = true }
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
            // Form "Catat Kontrol Klinik / Puskesmas"
            EmbryaCard {
                Text(
                    text = "Catat Kontrol Klinik / Puskesmas",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Isi data pemeriksaan ANC terbaru dari Buku KIA.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = { Text("BB (kg)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = hbInput,
                        onValueChange = { hbInput = it },
                        label = { Text("Kadar Hb (g/dL)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = bpInput,
                    onValueChange = { bpInput = it },
                    label = { Text("Tekanan Darah (mmHg)") },
                    placeholder = { Text("Misal: 118/76") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Foto Buku Kontrol / USG Upload Simulation
                Text(
                    text = "Foto Buku Kontrol / USG",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { isPhotoAttached = !isPhotoAttached },
                    color = if (isPhotoAttached) TealPrimary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = if (isPhotoAttached) TealPrimary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isPhotoAttached) Icons.Default.Image else Icons.Default.CameraAlt,
                            contentDescription = "Lampiran Foto",
                            tint = if (isPhotoAttached) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isPhotoAttached) "Foto USG Terlampir (Ketuk untuk ganti)" else "Ambil Foto Buku KIA / USG (Kamera / Galeri)",
                            fontSize = 13.sp,
                            fontWeight = if (isPhotoAttached) FontWeight.Bold else FontWeight.Medium,
                            color = if (isPhotoAttached) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Daftar Kronologis "Riwayat Pemantauan"
            EmbryaCard {
                Text(
                    text = "Riwayat Pemantauan",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Daftar kronologis riwayat kontrol dan analisis kondisi.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                historyList.forEach { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedHistoryDetail = item },
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Event,
                                contentDescription = "Riwayat",
                                tint = TealPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.title,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    RiskBadge(level = item.riskLevel)
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${item.date} — ${item.location}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "BB ${item.weight} · TD ${item.bp} · Hb ${item.hb}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun KontrolRutinScreenPreview() {
    EmbryaTheme {
        KontrolRutinScreen()
    }
}
