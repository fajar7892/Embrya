package com.example.embrya.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.embrya.data.AppContainer
import com.example.embrya.data.local.UserEntity
import com.example.embrya.model.RiskLevel
import com.example.embrya.model.SymptomChecklist
import com.example.embrya.ui.components.EmbryaCard
import com.example.embrya.ui.components.EmbryaTopBar
import com.example.embrya.ui.components.PrimaryButton
import com.example.embrya.ui.components.SymptomChecklistItem
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.TealPrimary
import com.example.embrya.ui.viewmodel.IbuHamilViewModel
import com.example.embrya.util.PregnancyUtils

@Composable
fun CekKeluhanScreen(
    currentUser: UserEntity?,
    appContainer: AppContainer,
    initialWeek: Int? = null,
    onAnalyzeResult: (RiskLevel, SymptomChecklist) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val userId = currentUser?.id ?: 0L
    val viewModel: IbuHamilViewModel = viewModel(
        factory = IbuHamilViewModel.provideFactory(appContainer.dao, userId)
    )

    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = androidx.compose.ui.platform.LocalContext.current.getSharedPreferences("routine_$userId", 0)
    val mealToday = prefs.getBoolean(mealKey(), false)
    val hpht = currentUser?.hpht
    val defaultWeek = if (hpht != null) PregnancyUtils.pregnancyWeeks(hpht) else 28

    var selectedWeek by remember { mutableIntStateOf(initialWeek ?: defaultWeek) }
    var showWeekDropdown by remember { mutableStateOf(false) }

    var mualMuntah by remember { mutableStateOf(false) }
    var pusingHebat by remember { mutableStateOf(false) }
    var pandanganKabur by remember { mutableStateOf(false) }
    var bengkakWajahJari by remember { mutableStateOf(false) }
    var gerakanJaninBerkurang by remember { mutableStateOf(false) }
    var perdarahanFlek by remember { mutableStateOf(false) }
    var lemasBerat by remember { mutableStateOf(false) }

    val taken by viewModel.supplementTakenToday.collectAsState()
    var minumTtd by remember(taken) { mutableStateOf(taken) }
    var makanGiziSeimbang by remember { mutableStateOf(mealToday) }

    var beratBadanInput by remember { mutableStateOf("") }
    var sistolikInput by remember { mutableStateOf("") }
    var diastolikInput by remember { mutableStateOf("") }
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
                            val bb = beratBadanInput.replace(',', '.').toFloatOrNull()
                            val sist = sistolikInput.toIntOrNull()
                            val diast = diastolikInput.toIntOrNull()

                            if ((beratBadanInput.isNotBlank() && (bb == null || !bb.isFinite() || bb <= 0)) ||
                                ((sistolikInput.isNotBlank() || diastolikInput.isNotBlank()) &&
                                    (sist == null || diast == null || sist <= diast || diast <= 0))) {
                                android.widget.Toast.makeText(context, "Periksa berat badan dan kedua angka tekanan darah.", android.widget.Toast.LENGTH_LONG).show()
                                return@PrimaryButton
                            }
                            viewModel.saveDailyCheck(checklist, bb, sist, diast, selectedWeek) { saved ->
                                prefs.edit().putBoolean(mealKey(), makanGiziSeimbang).apply()
                                viewModel.markSupplementToday(minumTtd)
                                val risk = when (saved.risiko) {
                                    "RED" -> RiskLevel.RED
                                    "YELLOW" -> RiskLevel.YELLOW
                                    else -> RiskLevel.GREEN
                                }
                                onAnalyzeResult(risk, checklist)
                            }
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

            // Optional Vitals: Berat Badan & Tekanan Darah
            EmbryaCard {
                Text(
                    text = "Pemeriksaan Mandiri (Opsional)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = beratBadanInput,
                        onValueChange = { beratBadanInput = it },
                        label = { Text("Berat Badan (kg)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = sistolikInput,
                        onValueChange = { sistolikInput = it },
                        label = { Text("Sistolik (mmHg)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = diastolikInput,
                        onValueChange = { diastolikInput = it },
                        label = { Text("Diastolik (mmHg)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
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

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun CekKeluhanScreenPreview() {
    EmbryaTheme {
        // Preview placeholder
    }
}
