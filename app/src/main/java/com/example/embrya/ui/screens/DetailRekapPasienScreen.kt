package com.example.embrya.ui.screens

import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.embrya.data.AppContainer
import com.example.embrya.data.local.DailyCheckEntity
import com.example.embrya.data.local.PhotoAttachmentEntity
import com.example.embrya.data.local.UserEntity
import com.example.embrya.data.local.WeeklyRecapEntity
import com.example.embrya.model.RiskLevel
import com.example.embrya.ui.components.EmbryaCard
import com.example.embrya.ui.components.EmbryaTopBar
import com.example.embrya.ui.components.InfoDialog
import com.example.embrya.ui.components.PrimaryButton
import com.example.embrya.ui.components.RiskBadge
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.LocalRiskColors
import com.example.embrya.ui.theme.NavyPrimary
import com.example.embrya.ui.theme.TealPrimary
import com.example.embrya.ui.viewmodel.PakarViewModel
import com.example.embrya.util.PregnancyUtils

@Composable
fun DetailRekapPasienScreen(
    patientUser: UserEntity,
    pakarId: Long,
    appContainer: AppContainer,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var feedbackText by remember { mutableStateOf("") }
    var selectedPhotoZoom by remember { mutableStateOf<PhotoAttachmentEntity?>(null) }
    var patientPhotos by remember { mutableStateOf<List<PhotoAttachmentEntity>>(emptyList()) }
    val dailyChecks by remember(patientUser.id) {
        appContainer.dao.observeDailyChecksForUser(patientUser.id)
    }.collectAsState(emptyList())
    val journal by remember(patientUser.id) {
        appContainer.dao.journal(patientUser.id)
    }.collectAsState(emptyList())
    var weeklyRecaps by remember { mutableStateOf<List<WeeklyRecapEntity>>(emptyList()) }

    val sendScope = androidx.compose.runtime.rememberCoroutineScope()
    if (patientUser.id !in appContainer.cloud.team.collectAsState().value.patients) { Text("Akses pasien ditolak"); return }
    val viewModel: PakarViewModel = viewModel(
        key = "pakar-$pakarId", factory = PakarViewModel.provideFactory(appContainer.dao, pakarId)
    )

    val context = LocalContext.current
    val riskColors = LocalRiskColors.current
    val scrollState = rememberScrollState()

    LaunchedEffect(patientUser.id, appContainer.cloud.generation.collectAsState().value) {
        patientPhotos = appContainer.dao.getPhotosForUser(patientUser.id)
        weeklyRecaps = appContainer.dao.getAllWeeklyRecaps(patientUser.id)
    }

    val hpht = patientUser.hpht
    val weeks = if (hpht != null) PregnancyUtils.pregnancyWeeks(hpht) else 28
    val latestCheck = dailyChecks.firstOrNull()
    val riskLevel = when (latestCheck?.risiko) {
        "RED" -> RiskLevel.RED
        "YELLOW" -> RiskLevel.YELLOW
        else -> RiskLevel.GREEN
    }

    val isAuthorized = patientUser.pakarId == pakarId

    if (selectedPhotoZoom != null) {
        val photo = selectedPhotoZoom!!
        InfoDialog(
            title = photo.label,
            onDismiss = { selectedPhotoZoom = null },
            icon = Icons.Default.Image,
            content = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    com.example.embrya.ui.components.PhotoImage(
                        source = photo.filePath,
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit
                    )
                }
            }
        )
    }

    Scaffold(
        topBar = {
            EmbryaTopBar(
                title = "Detail Rekap Pasien",
                subtitle = "${patientUser.namaLengkap} · $weeks minggu",
                isNavy = true,
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            if (isAuthorized) {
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
                                if (feedbackText.isNotBlank()) {
                                    sendScope.launch {
                                        if (!appContainer.cloud.event(patientUser.id,"instructions",feedbackText)) {
                                            Toast.makeText(context,"Gagal mengirim. Periksa izin dan koneksi.",Toast.LENGTH_SHORT).show()
                                            return@launch
                                        }
                                        Toast.makeText(
                                            context,
                                            "Instruksi terkirim ke pasien.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        feedbackText = ""
                                    }
                                }
                            },
                            containerColor = NavyPrimary
                        )
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        if (!isAuthorized) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Akses ditolak: Pasien ini bukan wewenang pakar Anda.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            var section by androidx.compose.runtime.saveable.rememberSaveable(patientUser.id) {
                mutableStateOf(0)
            }
            LaunchedEffect(section) { scrollState.scrollTo(0) }
            Choices(listOf("Ringkasan", "Cek keluhan", "Aktivitas"), section) { section = it }
            // Header Pasien Card
            EmbryaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = patientUser.namaLengkap,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Usia Kehamilan: $weeks Minggu (Trimester ${PregnancyUtils.trimester(weeks)})",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Email: ${patientUser.email}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    if (latestCheck == null) Text("Belum diperiksa") else RiskBadge(level = riskLevel)
                }
            }

            if (section == 1) {
                Text("Riwayat cek keluhan", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                ComplaintHistory(dailyChecks) { check, level, note, version ->
                    appContainer.cloud.event(patientUser.id,"reviews",note,check.id,level,version)
                }
            } else if (section == 2) {
                PatientJournal(patientUser, appContainer)
            } else {
                EmbryaCard {
                    Text("Cek keluhan terakhir", fontWeight = FontWeight.Bold)
                    if (latestCheck == null) Text("Belum ada cek keluhan.")
                    else {
                        Text(latestCheck.displayTime(), fontSize = 13.sp)
                        Text(latestCheck.details())
                        ReviewSummary(latestCheck)
                        androidx.compose.material3.TextButton(onClick = { section = 1 }) {
                            Text("Lihat riwayat cek keluhan")
                        }
                    }
                }
                EmbryaCard {
                    Text("Riwayat kontrol", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    val controls = journal.filter { it.kind == "control" }
                    if (controls.isEmpty()) Text("Belum ada kontrol tercatat.")
                    controls.forEach { entry ->
                        Spacer(Modifier.height(12.dp))
                        Text(stamp(entry.timestamp, "d MMM yyyy · HH:mm"), fontSize = 13.sp)
                        Text(entry.title.removePrefix("Kontrol · "), fontWeight = FontWeight.SemiBold)
                    }
                }
                // Grafik Tren Kesehatan Dinamis (Room Data)
                EmbryaCard {
                    Text(
                        text = "Tren cek harian",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = latestCheck?.measurements()?.ifBlank { "Cek terakhir tanpa pengukuran" }
                            ?: "Belum ada cek harian",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    TrendCanvasChart(
                        dailyChecks = dailyChecks.filter { it.beratBadanKg != null || it.sistolik != null },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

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

                // Rekap Mingguan Pasien dari Room
                EmbryaCard {
                    Text(
                        text = "Rekap Mingguan Pasien",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (weeklyRecaps.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada rekap mingguan yang dikirim oleh pasien.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    } else {
                        weeklyRecaps.forEach { recap ->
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
                                        Text(
                                            text = "Minggu Ke-${recap.mingguKe}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Status: ${recap.status}",
                                            fontSize = 11.sp,
                                            color = if (recap.status == "TERKIRIM") TealPrimary else riskColors.yellow
                                        )
                                    }
                                    Surface(
                                        color = if (recap.status == "TERKIRIM") TealPrimary.copy(alpha = 0.1f) else riskColors.yellowContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = recap.status,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (recap.status == "TERKIRIM") TealPrimary else riskColors.yellow,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Lampiran Foto Lab / USG Dari Database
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

                    if (patientPhotos.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada lampiran foto dari pasien.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            patientPhotos.forEach { photo ->
                                PhotoThumbnailCard(
                                    title = photo.jenis,
                                    subtitle = photo.label,
                                    onClick = { selectedPhotoZoom = photo },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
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
                    text = "Tulis instruksi medis untuk pasien (akan disimpan ke database).",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = feedbackText,
                    onValueChange = { feedbackText = it },
                    placeholder = { Text("Tuliskan evaluasi & arahan Pakar...") },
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
private fun TrendCanvasChart(
    dailyChecks: List<DailyCheckEntity>,
    modifier: Modifier = Modifier
) {
    val riskColors = LocalRiskColors.current
    if (dailyChecks.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(text = "Belum ada pengukuran harian", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
        }
        return
    }

    val sortedChecks = dailyChecks.sortedBy { it.createdAt }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        for (i in 1..3) {
            val y = height * (i / 4f)
            drawLine(
                color = Color.LightGray.copy(alpha = 0.5f),
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        if (sortedChecks.size == 1) {
            val cx = width / 2f
            val cy = height / 2f
            drawCircle(color = TealPrimary, radius = 6.dp.toPx(), center = Offset(cx, cy))
            return@Canvas
        }

        val maxWeight = sortedChecks.mapNotNull { it.beratBadanKg }.maxOrNull() ?: 70f
        val minWeight = sortedChecks.mapNotNull { it.beratBadanKg }.minOrNull() ?: 50f
        val weightRange = if (maxWeight == minWeight) 10f else (maxWeight - minWeight)

        val weightPoints = sortedChecks.mapIndexedNotNull { index, check ->
            val x = (index.toFloat() / (sortedChecks.size - 1).coerceAtLeast(1)) * width
            val weight = check.beratBadanKg ?: return@mapIndexedNotNull null
            val y = height - ((weight - minWeight) / weightRange * (height * 0.8f) + height * 0.1f)
            Offset(x, y)
        }

        if (weightPoints.size > 1) {
            val weightPath = Path().apply {
                moveTo(weightPoints[0].x, weightPoints[0].y)
                weightPoints.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(
                path = weightPath,
                color = TealPrimary,
                style = Stroke(width = 3.dp.toPx())
            )
        }
        weightPoints.forEach { drawCircle(color = TealPrimary, radius = 4.dp.toPx(), center = it) }

        val bpPoints = sortedChecks.mapIndexedNotNull { index, check ->
            val x = (index.toFloat() / (sortedChecks.size - 1).coerceAtLeast(1)) * width
            val systolic = check.sistolik?.toFloat() ?: return@mapIndexedNotNull null
            val y = height - ((systolic - 80f) / 80f * (height * 0.8f) + height * 0.1f).coerceIn(0f, height)
            Offset(x, y)
        }

        if (bpPoints.size > 1) {
            val bpPath = Path().apply {
                moveTo(bpPoints[0].x, bpPoints[0].y)
                bpPoints.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(
                path = bpPath,
                color = riskColors.red,
                style = Stroke(width = 3.dp.toPx())
            )
        }
        bpPoints.forEach { drawCircle(color = riskColors.red, radius = 4.dp.toPx(), center = it) }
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
