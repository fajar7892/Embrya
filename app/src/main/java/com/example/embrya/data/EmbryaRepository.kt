package com.example.embrya.data

import androidx.compose.runtime.mutableStateListOf
import com.example.embrya.model.PatientRecord
import com.example.embrya.model.RiskLevel

object EmbryaRepository {
    val patients = mutableStateListOf(
        PatientRecord(
            id = "1",
            name = "Ibu Siti Aminah",
            pregnancyAgeWeeks = 28,
            riskLevel = RiskLevel.GREEN,
            summary = "Tidak ada tanda bahaya tercatat",
            hasNotReportedWeekly = false,
            lastReportDate = "Hari ini, 08:30",
            weightKg = 65.4f,
            bpSystolic = 118,
            bpDiastolic = 76,
            hbGdl = 11.2f,
            symptoms = listOf("Tidak ada keluhan")
        ),
        PatientRecord(
            id = "2",
            name = "Ibu Ratna Dewi",
            pregnancyAgeWeeks = 34,
            riskLevel = RiskLevel.RED,
            summary = "TD 145/95 mmHg (Hipertensi Kehamilan)",
            hasNotReportedWeekly = false,
            lastReportDate = "Kemarin",
            weightKg = 70.1f,
            bpSystolic = 145,
            bpDiastolic = 95,
            hbGdl = 10.8f,
            symptoms = listOf("Tekanan darah tinggi", "Lemas berat")
        ),
        PatientRecord(
            id = "3",
            name = "Ibu Maya Putri",
            pregnancyAgeWeeks = 22,
            riskLevel = RiskLevel.YELLOW,
            summary = "Mual berulang & lemas",
            hasNotReportedWeekly = true,
            lastReportDate = "5 hari lalu",
            weightKg = 58.2f,
            bpSystolic = 112,
            bpDiastolic = 74,
            hbGdl = 11.5f,
            symptoms = listOf("Mual muntah berlebih")
        ),
        PatientRecord(
            id = "4",
            name = "Ibu Nurul Hidayah",
            pregnancyAgeWeeks = 19,
            riskLevel = RiskLevel.GREEN,
            summary = "Kondisi stabil, pemeriksaan normal",
            hasNotReportedWeekly = false,
            lastReportDate = "Hari ini",
            weightKg = 55.0f,
            bpSystolic = 118,
            bpDiastolic = 76,
            hbGdl = 12.1f,
            symptoms = emptyList()
        )
    )

    fun updatePatientReport(
        patientId: String,
        riskLevel: RiskLevel,
        summary: String,
        weightKg: Float? = null,
        bpSystolic: Int? = null,
        bpDiastolic: Int? = null,
        hbGdl: Float? = null,
        symptoms: List<String> = emptyList()
    ) {
        val index = patients.indexOfFirst { it.id == patientId }
        if (index != -1) {
            val current = patients[index]
            patients[index] = current.copy(
                riskLevel = riskLevel,
                summary = summary,
                hasNotReportedWeekly = false,
                lastReportDate = "Baru saja",
                weightKg = weightKg ?: current.weightKg,
                bpSystolic = bpSystolic ?: current.bpSystolic,
                bpDiastolic = bpDiastolic ?: current.bpDiastolic,
                hbGdl = hbGdl ?: current.hbGdl,
                symptoms = symptoms.ifEmpty { current.symptoms }
            )
        }
    }
}
