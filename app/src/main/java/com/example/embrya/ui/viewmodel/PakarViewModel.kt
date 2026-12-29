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
import com.example.embrya.data.local.UserEntity
import com.example.embrya.data.local.WeeklyRecapEntity
import com.example.embrya.model.PatientRecord
import com.example.embrya.model.RiskLevel
import com.example.embrya.util.PregnancyUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PatientItem(
    val user: UserEntity,
    val record: PatientRecord,
    val dailyChecks: List<DailyCheckEntity>,
    val weeklyRecaps: List<WeeklyRecapEntity>,
    val photos: List<PhotoAttachmentEntity>
)

class PakarViewModel(
    private val dao: EmbryaDao,
    private var pakarId: Long
) : ViewModel() {

    private val _patientItems = MutableStateFlow<List<PatientItem>>(emptyList())
    val patientItems: StateFlow<List<PatientItem>> = _patientItems.asStateFlow()

    init {
        if (pakarId > 0L) {
            loadPatients(pakarId)
        }
    }

    fun loadPatients(targetPakarId: Long = pakarId) {
        if (targetPakarId <= 0L) return
        pakarId = targetPakarId
        viewModelScope.launch {
            try {
                val users = dao.getPatientsByPakarId(pakarId)
                val items = users.map { user ->
                    val checks = dao.getDailyChecksForUser(user.id)
                    val latest = checks.firstOrNull()
                    val hpht = user.hpht
                    val weeks = if (hpht != null) PregnancyUtils.pregnancyWeeks(hpht) else 28
                    val weeklyRecap = dao.getWeeklyRecap(user.id, weeks)
                    val hasNotReported = weeklyRecap == null || weeklyRecap.status == "BELUM_DIKIRIM"

                    val risk = when (latest?.risiko) {
                        "RED" -> RiskLevel.RED
                        "YELLOW" -> RiskLevel.YELLOW
                        else -> RiskLevel.GREEN
                    }

                    val summary = when {
                        latest == null -> "Belum ada pemeriksaan"
                        latest.gejala.isEmpty() -> "Tidak ada keluhan tercatat"
                        else -> latest.gejala.joinToString()
                    }

                    val record = PatientRecord(
                        id = user.id.toString(),
                        name = user.namaLengkap,
                        pregnancyAgeWeeks = weeks,
                        riskLevel = risk,
                        summary = summary,
                        hasNotReportedWeekly = hasNotReported,
                        lastReportDate = if (latest != null) com.example.embrya.util.DateUtils.format(latest.tanggal) else "Belum ada",
                        weightKg = latest?.beratBadanKg ?: 0f,
                        bpSystolic = latest?.sistolik ?: 0,
                        bpDiastolic = latest?.diastolik ?: 0,
                        symptoms = latest?.gejala ?: emptyList()
                    )

                    PatientItem(
                        user = user,
                        record = record,
                        dailyChecks = checks,
                        weeklyRecaps = dao.getAllWeeklyRecaps(user.id),
                        photos = dao.getPhotosForUser(user.id)
                    )
                }
                _patientItems.value = items
            } catch (_: Exception) {}
        }
    }

    fun sendReminder(pasienId: Long, pesan: String, onDone: () -> Unit) {
        viewModelScope.launch {
            if (dao.getUserById(pasienId)?.pakarId != pakarId) return@launch
            dao.insertReminder(
                ReminderEntity(
                    userId = pasienId,
                    pesan = pesan
                )
            )
            onDone()
        }
    }

    fun sendInstruksiMedis(pasienId: Long, isi: String, onDone: () -> Unit) {
        viewModelScope.launch {
            if (dao.getUserById(pasienId)?.pakarId != pakarId || isi.isBlank()) return@launch
            dao.insertInstruksi(
                InstruksiMedisEntity(
                    pakarId = pakarId,
                    pasienId = pasienId,
                    isi = isi
                )
            )
            onDone()
        }
    }

    companion object {
        fun provideFactory(dao: EmbryaDao, pakarId: Long): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                PakarViewModel(dao, pakarId)
            }
        }
    }
}
