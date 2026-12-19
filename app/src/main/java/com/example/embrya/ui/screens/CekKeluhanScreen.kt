package com.example.embrya.ui.screens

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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.embrya.model.SpkkEngine
import com.example.embrya.model.SymptomChecklist
import com.example.embrya.ui.components.EmbryaCard
import com.example.embrya.ui.components.EmbryaTopBar
import com.example.embrya.ui.components.PrimaryButton
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.TealPrimary

@Composable
fun CekKeluhanScreen(
    onAnalyzeResult: (RiskLevel, SymptomChecklist) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedWeek by remember { mutableIntStateOf(28) }
    var showWeekDropdown by remember { mutableStateOf(false) }

    var mualMuntah by remember { mutableStateOf(false) }
    var pusingHebat by remember { mutableStateOf(false) }
    var pandanganKabur by remember { mutableStateOf(false) }
    var bengkakWajahJari by remember { mutableStateOf(false) }
    var gerakanJaninBerkurang by remember { mutableStateOf(false) }
    var perdarahanFlek by remember { mutableStateOf(false) }
    var lemasBerat by remember { mutableStateOf(false) }

    var minumTtd by remember { mutableStateOf(true) }
    var makanGiziSeimbang by remember { mutableStateOf(true) }

    var catatanTambahan by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            EmbryaTopBar(
                title = "Cek Keluhan Harian",
                subtitle = "Pilih gejala & asupan untuk analisis SPKK",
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
                        text = "ANALISIS KONDISI →",
                        onClick = {
                            val checklist = SymptomChecklist(
                                mualMuntah = mualMuntah,
                                pusingHebat = pusingHebat,
                                pandanganKabur = pandanganKabur,
                                bengkakWajahJari = bengkakWajahJari,
                                gerakanJaninBerkurang = gerakanJaninBerkurang,
                                perdarahanFlek = perdarahanFlek,
                                lemasBerat = lemasBerat,
                                minumTtdHariIni = minumTtd,
                                makanGiziSeimbang = makanGiziSeimbang,
                                catatanTambahan = catatanTambahan
                            )
                            val risk = SpkkEngine.evaluateSymptoms(checklist)
                            onAnalyzeResult(risk, checklist)
                        }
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
            // Pemilih Minggu Kehamilan
            EmbryaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Usia Kehamilan",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Pilih minggu usia kehamilan saat ini",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = TealPrimary.copy(alpha = 0.1f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, TealPrimary),
                            modifier = Modifier.clickable { showWeekDropdown = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$selectedWeek Mg",
                                    fontWeight = FontWeight.Bold,
                                    color = TealPrimary,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Pilih Minggu",
                                    tint = TealPrimary
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showWeekDropdown,
                            onDismissRequest = { showWeekDropdown = false }
                        ) {
                            (4..42).forEach { week ->
                                DropdownMenuItem(
                                    text = { Text("Minggu ke-$week") },
                                    onClick = {
                                        selectedWeek = week
                                        showWeekDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Checklist Gejala Harian
            EmbryaCard {
                Text(
                    text = "Checklist Gejala Harian",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Ketuk keluhan yang dirasakan ibu hari ini.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                SymptomChecklistItem(
                    title = "Mual muntah terus-menerus",
                    subtitle = "Muntah berulang lebih dari 4-5 kali sehari",
                    isChecked = mualMuntah,
                    onCheckedChange = { mualMuntah = it }
                )
                SymptomChecklistItem(
                    title = "Pusing / sakit kepala hebat",
                    subtitle = "Sakit kepala berdenyut atau tidak hilang dengan istirahat",
                    isChecked = pusingHebat,
                    onCheckedChange = { pusingHebat = it },
                    isDanger = true
                )
                SymptomChecklistItem(
                    title = "Pandangan kabur",
                    subtitle = "Pandangan berkunang-kunang atau buram mendadak",
                    isChecked = pandanganKabur,
                    onCheckedChange = { pandanganKabur = it },
                    isDanger = true
                )
                SymptomChecklistItem(
                    title = "Bengkak pada wajah atau jari",
                    subtitle = "Edema pada muka, mata, atau jari tangan",
                    isChecked = bengkakWajahJari,
                    onCheckedChange = { bengkakWajahJari = it }
                )
                SymptomChecklistItem(
                    title = "Gerakan janin berkurang",
                    subtitle = "Janin bergerak < 10 kali dalam 12 jam",
                    isChecked = gerakanJaninBerkurang,
                    onCheckedChange = { gerakanJaninBerkurang = it },
                    isDanger = true
                )
                SymptomChecklistItem(
                    title = "Perdarahan / flek",
                    subtitle = "Keluar darah dari jalan lahir sekecil apapun",
                    isChecked = perdarahanFlek,
                    onCheckedChange = { perdarahanFlek = it },
                    isDanger = true
                )
                SymptomChecklistItem(
                    title = "Lemas berat",
                    subtitle = "Badan sangat lemas hingga tidak bisa beraktivitas",
                    isChecked = lemasBerat,
                    onCheckedChange = { lemasBerat = it }
                )
            }

            // Checklist Asupan Harian
            EmbryaCard {
                Text(
                    text = "Checklist Asupan Harian",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))

                SymptomChecklistItem(
                    title = "Sudah minum suplemen / TTD hari ini",
                    subtitle = "Konsumsi Tablet Tambah Darah sesuai anjuran bidan/dokter",
                    isChecked = minumTtd,
                    onCheckedChange = { minumTtd = it }
                )
                SymptomChecklistItem(
                    title = "Pola makan gizi seimbang",
                    subtitle = "Makan karbohidrat, protein (ikan/telur/tahu), serta sayur buah",
                    isChecked = makanGiziSeimbang,
                    onCheckedChange = { makanGiziSeimbang = it }
                )
            }

            // Catatan Tambahan
            EmbryaCard {
                Text(
                    text = "Catatan Tambahan",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = catatanTambahan,
                    onValueChange = { catatanTambahan = it },
                    placeholder = { Text("Tuliskan keluhan lain jika ada (misal: nyeri punggung, demam, dll)...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun SymptomChecklistItem(
    title: String,
    subtitle: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    isDanger: Boolean = false
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!isChecked) },
        color = if (isChecked) {
            if (isDanger) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            else TealPrimary.copy(alpha = 0.08f)
        } else Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        border = if (isChecked) {
            androidx.compose.foundation.BorderStroke(
                1.dp,
                if (isDanger) MaterialTheme.colorScheme.error else TealPrimary
            )
        } else null
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isChecked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = if (isDanger) MaterialTheme.colorScheme.error else TealPrimary
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDanger && isChecked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                    if (isDanger) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "Bahaya",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun CekKeluhanScreenPreview() {
    EmbryaTheme {
        CekKeluhanScreen(
            onAnalyzeResult = { _, _ -> },
            onBackClick = {}
        )
    }
}
