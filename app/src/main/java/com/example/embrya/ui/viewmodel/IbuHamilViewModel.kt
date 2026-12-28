package com.example.embrya.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.embrya.data.local.DailyCheckEntity
import com.example.embrya.data.local.EmbryaDao
import com.example.embrya.data.local.InstruksiMedisEntity
import com.example.embrya.data.local.PhotoAttachmentEntity
import com.example.embrya.data.local.ReminderEntity
import com.example.embrya.data.local.SupplementLogEntity
import com.example.embrya.data.local.UserEntity
import com.example.embrya.data.local.WeeklyRecapEntity
import com.example.embrya.model.SpkkEngine
import com.example.embrya.model.SymptomChecklist
import com.example.embrya.util.PregnancyUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

class IbuHamilViewModel(
    private val dao: EmbryaDao,
    private val userId: Long
) : ViewModel() {

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _latestDailyCheck = MutableStateFlow<DailyCheckEntity?>(null)
    val latestDailyCheck: StateFlow<DailyCheckEntity?> = _latestDailyCheck.asStateFlow()

    private val _supplementTakenToday = MutableStateFlow(false)
    val supplementTakenToday: StateFlow<Boolean> = _supplementTakenToday.asStateFlow()

    private val _weeklyRecapStatus = MutableStateFlow<WeeklyRecapEntity?>(null)
    val weeklyRecapStatus: StateFlow<WeeklyRecapEntity?> = _weeklyRecapStatus.asStateFlow()

    private val _photos = MutableStateFlow<List<PhotoAttachmentEntity>>(emptyList())
    val photos: StateFlow<List<PhotoAttachmentEntity>> = _photos.asStateFlow()

    private val _reminders = MutableStateFlow<List<ReminderEntity>>(emptyList())
    val reminders: StateFlow<List<ReminderEntity>> = _reminders.asStateFlow()

    private val _instruksiList = MutableStateFlow<List<InstruksiMedisEntity>>(emptyList())
    val instruksiList: StateFlow<List<InstruksiMedisEntity>> = _instruksiList.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            val user = dao.getUserById(userId)
            _currentUser.value = user

            val checks = dao.getDailyChecksForUser(userId)
            val todayEpoch = System.currentTimeMillis() / 86400000L
            _latestDailyCheck.value = checks.firstOrNull { it.tanggal == todayEpoch } ?: checks.firstOrNull()

            val suppLog = dao.getSupplementLog(userId, todayEpoch)
            _supplementTakenToday.value = suppLog?.sudahDiminum ?: false

            val currentWeek = if (user?.hpht != null) PregnancyUtils.pregnancyWeeks(user.hpht) else 28
            _weeklyRecapStatus.value = dao.getWeeklyRecap(userId, currentWeek)

            _photos.value = dao.getPhotosForUser(userId)
            _reminders.value = dao.getRemindersForUser(userId)
            _instruksiList.value = dao.getInstruksiForPatient(userId)
        }
    }

    fun markSupplementToday(taken: Boolean) {
        viewModelScope.launch {
            val todayEpoch = System.currentTimeMillis() / 86400000L
            dao.insertSupplementLog(
                SupplementLogEntity(
                    userId = userId,
                    tanggal = todayEpoch,
                    sudahDiminum = taken
                )
            )
            _supplementTakenToday.value = taken
        }
    }

    fun sendWeeklyRecap() {
        viewModelScope.launch {
            val user = _currentUser.value
            val currentWeek = if (user?.hpht != null) PregnancyUtils.pregnancyWeeks(user.hpht) else 28
            dao.insertWeeklyRecap(
                WeeklyRecapEntity(
                    userId = userId,
                    mingguKe = currentWeek,
                    status = "TERKIRIM",
                    dikirimPada = System.currentTimeMillis()
                )
            )
            _weeklyRecapStatus.value = dao.getWeeklyRecap(userId, currentWeek)
        }
    }

    fun saveDailyCheck(
        checklist: SymptomChecklist,
        weightKg: Float?,
        sistolik: Int?,
        diastolik: Int?,
        selectedWeek: Int? = null,
        onSaved: (DailyCheckEntity) -> Unit
    ) {
        viewModelScope.launch {
            val user = _currentUser.value
            val currentWeek = if (user?.hpht != null) PregnancyUtils.pregnancyWeeks(user.hpht) else 28
            val risk = SpkkEngine.evaluateSymptoms(checklist, sistolik ?: 118, diastolik ?: 76)
            val todayEpoch = System.currentTimeMillis() / 86400000L

            val symptomsList = mutableListOf<String>()
            if (checklist.mualMuntah) symptomsList.add("Mual muntah terus-menerus")
            if (checklist.pusingHebat) symptomsList.add("Pusing hebat")
            if (checklist.pandanganKabur) symptomsList.add("Pandangan kabur")
            if (checklist.bengkakWajahJari) symptomsList.add("Bengkak wajah/jari")
            if (checklist.gerakanJaninBerkurang) symptomsList.add("Gerakan janin berkurang")
            if (checklist.perdarahanFlek) symptomsList.add("Perdarahan/flek")
            if (checklist.lemasBerat) symptomsList.add("Lemas berat")

            val entity = DailyCheckEntity(
                userId = userId,
                tanggal = todayEpoch,
                mingguKehamilan = selectedWeek ?: currentWeek,
                gejala = symptomsList,
                minumSuplemen = checklist.minumTtdHariIni,
                polaMakan = checklist.makanGiziSeimbang,
                catatan = checklist.catatanTambahan,
                beratBadanKg = weightKg,
                sistolik = sistolik,
                diastolik = diastolik,
                risiko = risk.name
            )
            val id = dao.insertDailyCheck(entity)
            val saved = entity.copy(id = id)
            _latestDailyCheck.value = saved
            onSaved(saved)
        }
    }

    fun savePhoto(jenis: String, label: String, sourceFilePath: String, context: android.content.Context, complete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val photosDir = File(context.filesDir, "photos").apply { mkdirs() }
                val destFile = File(photosDir, "${UUID.randomUUID()}.jpg")
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val uri = android.net.Uri.parse(sourceFilePath)
                    require(uri.scheme == "content")
                    requireNotNull(context.contentResolver.openInputStream(uri)).use { input ->
                        destFile.outputStream().use { output -> input.copyTo(output) }
                    }
                }

                dao.insertPhoto(
                    PhotoAttachmentEntity(
                        userId = userId,
                        jenis = jenis,
                        label = label,
                        filePath = destFile.absolutePath
                    )
                )
                _photos.value = dao.getPhotosForUser(userId)
                complete(true)
            } catch (_: Exception) { complete(false) }
        }
    }

    fun deletePhoto(photoId: Long) {
        viewModelScope.launch {
            val photo = dao.getPhotoById(photoId)
            if (photo != null) {
                try {
                    val file = File(photo.filePath)
                    if (file.exists()) file.delete()
                } catch (_: Exception) {}
                dao.deletePhotoById(photoId)
                _photos.value = dao.getPhotosForUser(userId)
            }
        }
    }

    fun markInstruksiRead(instruksiId: Long) {
        viewModelScope.launch {
            val item = _instruksiList.value.firstOrNull { it.id == instruksiId }
            if (item != null && !item.sudahDibaca) {
                dao.updateInstruksi(item.copy(sudahDibaca = true))
                _instruksiList.value = dao.getInstruksiForPatient(userId)
            }
        }
    }

    companion object {
        fun provideFactory(dao: EmbryaDao, userId: Long): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                IbuHamilViewModel(dao, userId)
            }
        }
    }
}
