package com.example.embrya.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.embrya.data.local.EmbryaDao
import com.example.embrya.data.local.InstruksiMedisEntity
import com.example.embrya.data.local.PatientWithHealthData
import com.example.embrya.data.local.ReminderEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PakarViewModel(
    private val dao: EmbryaDao,
    private val pakarId: Long
) : ViewModel() {

    private val _patients = MutableStateFlow<List<PatientWithHealthData>>(emptyList())
    val patients: StateFlow<List<PatientWithHealthData>> = _patients.asStateFlow()

    init {
        loadPatients()
    }

    fun loadPatients() {
        viewModelScope.launch {
            try {
                _patients.value = dao.getPatientsWithHealthDataByPakarId(pakarId)
            } catch (_: Exception) {}
        }
    }

    fun sendReminder(pasienId: Long, pesan: String, onDone: () -> Unit) {
        viewModelScope.launch {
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
