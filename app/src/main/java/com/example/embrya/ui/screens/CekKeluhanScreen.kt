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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.embrya.data.AppContainer
import com.example.embrya.data.local.UserEntity
import com.example.embrya.data.local.DailyCheckEntity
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
    optional: () -> Unit = {},
    onAnalyzeResult: (DailyCheckEntity) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val userId = currentUser?.id ?: 0L
    val viewModel: IbuHamilViewModel = viewModel(
        key = "ibu-$userId", factory = IbuHamilViewModel.provideFactory(appContainer.dao, userId)
    )

    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = androidx.compose.ui.platform.LocalContext.current.getSharedPreferences("routine_$userId", 0)
    val mealToday = prefs.getBoolean(mealKey(), false)
    val hpht = currentUser?.hpht
    val defaultWeek = if (hpht != null) PregnancyUtils.pregnancyWeeks(hpht) else 28

    val selectedWeek = initialWeek ?: defaultWeek

    var feelingWell by remember { mutableStateOf(false) }
    var bloating by remember { mutableStateOf(false) }
    var burping by remember { mutableStateOf(false) }
    var mild by remember { mutableStateOf(false) }
    var other by remember { mutableStateOf(false) }
    var severeSwelling by remember { mutableStateOf(false) }
    var mualMuntah by remember { mutableStateOf(false) }
    var pusingHebat by remember { mutableStateOf(false) }
    var pandanganKabur by remember { mutableStateOf(false) }
    var bengkakWajahJari by remember { mutableStateOf(false) }
    var gerakanJaninBerkurang by remember { mutableStateOf(false) }
    var perdarahanFlek by remember { mutableStateOf(false) }
    var lemasBerat by remember { mutableStateOf(false) }

    val taken by viewModel.supplementTakenToday.collectAsState()
    val minumTtd = taken
    var makanGiziSeimbang by remember { mutableStateOf(mealToday) }

    var beratBadanInput by remember { mutableStateOf("") }
    var sistolikInput by remember { mutableStateOf("") }
    var diastolikInput by remember { mutableStateOf("") }
    var catatanTambahan by remember { mutableStateOf("") }
    val selected = bloating || burping || mild || other || severeSwelling || mualMuntah || pusingHebat ||
        pandanganKabur || bengkakWajahJari || gerakanJaninBerkurang || perdarahanFlek || lemasBerat
    val ready = (feelingWell && !selected) || (!feelingWell && selected && (!other || catatanTambahan.isNotBlank()))

    val scrollState = rememberScrollState()

    var history by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    if (history) {
        androidx.activity.compose.BackHandler { history = false }
        val checks by remember(userId) { appContainer.dao.observeDailyChecksForUser(userId) }.collectAsState(emptyList())
        Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            androidx.compose.material3.TextButton(onClick = { history = false }) { Text("← Kembali ke cek harian") }
            Text("Riwayat cek keluhan", style = MaterialTheme.typography.titleLarge)
            ComplaintHistory(checks)
        }
        return
    }
    Scaffold(
        topBar = {
            EmbryaTopBar(
                title = "Cek Keluhan Harian",
                subtitle = "Pilih keluhan yang dirasakan hari ini",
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
                        text = "Lihat hasil pemeriksaan",
                        enabled = !saving && ready,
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
                                catatanTambahan = when {
                                    feelingWell -> WELL_CONFIRMATION
                                    other -> catatanTambahan.trim()
                                    else -> ""
                                },
                                kembungRingan = bloating, sendawa = burping,
                                lainnya = other, mualRingan = mild, bengkakBerat = severeSwelling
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
                            val rules = com.example.embrya.data.DemoRules(context, userId).read()
                            saving = true
                            viewModel.saveDailyCheck(checklist, bb, sist, diast, selectedWeek, rules) { saved ->
                                prefs.edit().putBoolean(mealKey(), makanGiziSeimbang).apply()
                                onAnalyzeResult(saved)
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
            Text("Kehamilan minggu ke-$selectedWeek", fontWeight = FontWeight.Bold)
            Action("Riwayat cek keluhan", blush) { history = true }
            EmbryaCard {
                Text("Bagaimana kondisi Ibu hari ini?", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("Centang kondisi yang sesuai. Keluhan boleh lebih dari satu.", fontSize = 13.sp)
                SymptomChecklistItem(WELL_CONFIRMATION, "Pilih jika tidak ada keluhan yang dirasakan.",
                    feelingWell, { checked ->
                        feelingWell = checked
                        if (checked) {
                            bloating = false
                            burping = false
                            mild = false
                            mualMuntah = false
                            pusingHebat = false
                            pandanganKabur = false
                            bengkakWajahJari = false
                            severeSwelling = false
                            gerakanJaninBerkurang = false
                            perdarahanFlek = false
                            lemasBerat = false
                            other = false
                        }
                    })
                SymptomChecklistItem("Mual ringan", "Sesekali dan masih bisa makan dan minum", mild,
                    { feelingWell = false; mild = it; if (it) mualMuntah = false })
                SymptomChecklistItem("Kembung ringan setelah makan", "Terasa penuh sebentar dan tidak nyeri", bloating,
                    { feelingWell = false; bloating = it })
                SymptomChecklistItem("Sering bersendawa setelah makan", "Tidak disertai nyeri dan tidak mengganggu aktivitas", burping,
                    { feelingWell = false; burping = it })
                SymptomChecklistItem("Sakit kepala hebat", "Menetap atau makin berat", pusingHebat, { feelingWell = false; pusingHebat = it })
                SymptomChecklistItem("Pandangan kabur", "Penglihatan buram atau berkilat", pandanganKabur, { feelingWell = false; pandanganKabur = it })
                SymptomChecklistItem("Mual muntah terus-menerus", "Sulit menahan makanan atau minuman", mualMuntah,
                    { feelingWell = false; mualMuntah = it; if (it) mild = false })
                SymptomChecklistItem("Bengkak ringan pada wajah atau jari", "Tidak muncul mendadak", bengkakWajahJari,
                    { feelingWell = false; bengkakWajahJari = it; if (it) severeSwelling = false })
                SymptomChecklistItem("Bengkak berat atau mendadak", "Pada wajah atau tangan", severeSwelling,
                    { feelingWell = false; severeSwelling = it; if (it) bengkakWajahJari = false })
                SymptomChecklistItem("Gerakan janin berkurang", "Lebih sedikit dari biasanya atau berhenti", gerakanJaninBerkurang, { feelingWell = false; gerakanJaninBerkurang = it })
                SymptomChecklistItem("Perdarahan atau flek", "Keluar darah dari vagina", perdarahanFlek, { feelingWell = false; perdarahanFlek = it })
                SymptomChecklistItem("Lemas berat", "Sangat lemas hingga sulit beraktivitas", lemasBerat, { feelingWell = false; lemasBerat = it })
                SymptomChecklistItem("Keluhan lainnya", "Tuliskan keluhan yang belum tercantum", other, { feelingWell = false; other = it })
                androidx.compose.animation.AnimatedVisibility(visible = other) {
                    OutlinedTextField(catatanTambahan, { feelingWell = false; catatanTambahan = it },
                        label = { Text("Keluhan lain (wajib diisi)") }, modifier = Modifier.fillMaxWidth())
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
                DecimalMeasurement("Berat badan", "kg", "62,5", beratBadanInput) { beratBadanInput = it }
                Spacer(Modifier.height(14.dp))
                PressureFields(sistolikInput, diastolikInput, { sistolikInput = it }, { diastolikInput = it })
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
                    title = "Pola makan gizi seimbang",
                    subtitle = "Makan karbohidrat, protein (ikan/telur/tahu), serta sayur buah",
                    isChecked = makanGiziSeimbang,
                    onCheckedChange = { makanGiziSeimbang = it }
                )
            }


            androidx.compose.material3.TextButton(onClick = optional) { Text("Gerakan janin dan aktivitas") }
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
