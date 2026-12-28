package com.example.embrya.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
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
import com.example.embrya.ui.theme.TealPrimary
import com.example.embrya.ui.viewmodel.IbuHamilViewModel
import com.example.embrya.util.PhotoUtils
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.example.embrya.data.local.JournalEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class HistoryItem(
    val title: String,
    val date: String,
    val location: String,
    val weight: String,
    val bp: String,
    val hb: String,

    val notes: String
)

enum class PhotoFlowState {
    AWAL,
    PRATINJAU,
    TERLAMPIR
}

@Composable
fun KontrolRutinScreen(
    currentUser: UserEntity?,
    appContainer: AppContainer,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    onProfileClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val userId = currentUser?.id ?: 0L
    val viewModel: IbuHamilViewModel = viewModel(
        factory = IbuHamilViewModel.provideFactory(appContainer.dao, userId)
    )

    val photos by viewModel.photos.collectAsState()

    var weightInput by remember { mutableStateOf("") }
    var hbInput by remember { mutableStateOf("") }
    var bpInput by remember { mutableStateOf("") }

    var photoFlowState by rememberSaveable { mutableStateOf(PhotoFlowState.AWAL) }
    var currentPhotoUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var tempCameraUriString by rememberSaveable { mutableStateOf<String?>(null) }

    var showSourceDialog by remember { mutableStateOf(false) }
    var showSavedDialog by remember { mutableStateOf(false) }
    var selectedHistoryDetail by remember { mutableStateOf<HistoryItem?>(null) }

    val scope = rememberCoroutineScope()
    val journal by remember(userId) { appContainer.dao.journal(userId) }.collectAsState(emptyList())
    val historyList = journal.filter { it.kind == "control" }.map {
        val data = org.json.JSONObject(it.note)
        HistoryItem("Kontrol rutin", stamp(it.timestamp), data.getString("location"),
            data.getString("weight"), data.getString("bp"), data.getString("hb"), data.getString("notes"))
    }
    var location by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            currentPhotoUriString = uri.toString()
            photoFlowState = PhotoFlowState.PRATINJAU
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uriStr = tempCameraUriString
        if (success && uriStr != null) {
            currentPhotoUriString = uriStr
            photoFlowState = PhotoFlowState.PRATINJAU
        } else {
            PhotoUtils.deleteIfAppCacheFile(context, uriStr)
        }
        tempCameraUriString = null
    }

    if (showSourceDialog) {
        AlertDialog(
            onDismissRequest = { showSourceDialog = false },
            title = {
                Text(text = "Pilih Sumber Foto", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Ambil foto baru dari kamera atau pilih dari galeri perangkat.", fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSourceDialog = false
                        try {
                            val photosDir = File(context.cacheDir, "photos").apply { mkdirs() }
                            val photoFile = File.createTempFile("JPEG_", ".jpg", photosDir)
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                photoFile
                            )
                            tempCameraUriString = uri.toString()
                            cameraLauncher.launch(uri)
                        } catch (_: Exception) {
                            Toast.makeText(context, "Kamera tidak dapat dibuka.", Toast.LENGTH_SHORT).show()
                            tempCameraUriString?.let {
                                PhotoUtils.deleteIfAppCacheFile(context, it)
                            }
                            tempCameraUriString = null
                        }
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                ) {
                    Text("Kamera", fontWeight = FontWeight.Bold, color = TealPrimary)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSourceDialog = false
                        galleryLauncher.launch(
                            androidx.activity.result.PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                ) {
                    Text("Galeri", fontWeight = FontWeight.Bold, color = TealPrimary)
                }
            }
        )
    }

    if (showSavedDialog) {
        InfoDialog(
            title = "Kontrol Disimpan",
            onDismiss = {
                showSavedDialog = false
                PhotoUtils.deleteIfAppCacheFile(context, currentPhotoUriString)
                currentPhotoUriString = null
                photoFlowState = PhotoFlowState.AWAL
            },
            icon = Icons.Default.CheckCircle,
            dismissText = "OK",
            bodyText = "Data kontrol pemeriksaan klinik/puskesmas berhasil dicatat ke dalam riwayat pemantauan."
        )
    }

    if (selectedHistoryDetail != null) {
        val detail = selectedHistoryDetail!!
        InfoDialog(
            title = detail.title,
            onDismiss = { selectedHistoryDetail = null },
            icon = Icons.Default.Event,
            dismissText = "Tutup",
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Tanggal: ${detail.date}", fontSize = 13.sp)

                    }
                    Text(text = "Fasilitas: ${detail.location}", fontSize = 13.sp)
                    Text(text = "BB: ${detail.weight} · TD: ${detail.bp} · Hb: ${detail.hb}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Catatan: ${detail.notes}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                        enabled = !saving && photoFlowState != PhotoFlowState.PRATINJAU,
                        onClick = {
                            val weight = weightInput.replace(',', '.').toFloatOrNull()
                            val hb = hbInput.replace(',', '.').toFloatOrNull()
                            val pressure = bpInput.split("/").map { it.trim().toIntOrNull() ?: 0 }
                            if (weight == null || !weight.isFinite() || weight <= 0 ||
                                (hbInput.isNotBlank() && (hb == null || !hb.isFinite() || hb <= 0)) ||
                                pressure.size != 2 || pressure[0] <= pressure[1] || pressure[1] <= 0) {
                                android.widget.Toast.makeText(context,"Periksa BB, Hb dan tekanan darah (contoh 118/76).", android.widget.Toast.LENGTH_LONG).show()
                                return@PrimaryButton
                            }
                            saving = true
                            val data = org.json.JSONObject().put("weight","$weight kg").put("bp",bpInput)
                                .put("hb",hb?.let { "$it g/dL" } ?: "-").put("location",location.ifBlank { "-" }).put("notes",notes)
                            val entry = JournalEntry(userId,"control","Kontrol · BB $weight kg · TD $bpInput · Hb ${data.getString("hb")}",data.toString())
                            scope.launch {
                                appContainer.dao.saveEntry(entry)
                                saving = false
                                showSavedDialog = true
                                weightInput = ""
                                hbInput = ""
                                bpInput = ""
                                location = ""
                                notes = ""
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

                OutlinedTextField(location, { location = it }, Modifier.fillMaxWidth(), label = { Text("Fasilitas kesehatan") })
                OutlinedTextField(notes, { notes = it }, Modifier.fillMaxWidth(), label = { Text("Catatan") })
                Text(
                    text = "Foto Buku Kontrol / USG",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                when (photoFlowState) {
                    PhotoFlowState.AWAL -> {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showSourceDialog = true },
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                androidx.compose.material3.Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Ikon Ambil Foto Kamera",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Ambil Foto Buku KIA / USG (Kamera / Galeri)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    PhotoFlowState.PRATINJAU -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Pratinjau Foto",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            if (currentPhotoUriString != null) {
                                DecodedCachedImage(
                                    uriString = currentPhotoUriString!!,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SecondaryButton(
                                    text = "Ulangi",
                                    onClick = {
                                        PhotoUtils.deleteIfAppCacheFile(context, currentPhotoUriString)
                                        currentPhotoUriString = null
                                        photoFlowState = PhotoFlowState.AWAL
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                PrimaryButton(
                                    text = "Gunakan Foto",
                                    onClick = {
                                        if (currentPhotoUriString != null) {
                                            viewModel.savePhoto("USG", "Buku Kontrol / USG", currentPhotoUriString!!, context) { success ->
                                                if (success) photoFlowState = PhotoFlowState.TERLAMPIR
                                                else android.widget.Toast.makeText(context, "Foto gagal disimpan", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    PhotoFlowState.TERLAMPIR -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showSourceDialog = true },
                                color = TealPrimary.copy(alpha = 0.08f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, TealPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    androidx.compose.material3.Icon(
                                        imageVector = Icons.Default.Image,
                                        contentDescription = "Ikon Foto Terlampir",
                                        tint = TealPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Foto Terlampir (Ketuk untuk ganti)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TealPrimary
                                    )
                                }
                            }

                            // Tampilkan daftar foto tersimpan di DB
                            photos.forEach { p ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "• ${p.label}", fontSize = 12.sp)
                                    TextButton(onClick = { viewModel.deletePhoto(p.id) }) {
                                        Text("Hapus", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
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
                            .defaultMinSize(minHeight = 44.dp)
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
                            androidx.compose.material3.Icon(
                                imageVector = Icons.Default.Event,
                                contentDescription = "Ikon Riwayat Kontrol",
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

@Composable
private fun DecodedCachedImage(
    uriString: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var bitmap by remember(uriString) { mutableStateOf<android.graphics.Bitmap?>(null) }

    LaunchedEffect(uriString) {
        withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse(uriString)
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val options = BitmapFactory.Options().apply {
                        inSampleSize = 2
                    }
                    bitmap = BitmapFactory.decodeStream(inputStream, null, options)
                }
            } catch (_: Exception) {}
        }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap!!.asImageBitmap(),
            contentDescription = "Pratinjau Foto Buku Kontrol atau USG",
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text("Memuat gambar...", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun KontrolRutinScreenPreview() {
    EmbryaTheme {
        KontrolRutinScreen(
            currentUser = null,
            appContainer = null as AppContainer
        )
    }
}
