package com.example.embrya.model

data class SymptomChecklist(
    val mualMuntah: Boolean = false,
    val pusingHebat: Boolean = false,
    val pandanganKabur: Boolean = false,
    val bengkakWajahJari: Boolean = false,
    val gerakanJaninBerkurang: Boolean = false,
    val perdarahanFlek: Boolean = false,
    val lemasBerat: Boolean = false,
    val minumTtdHariIni: Boolean = true,
    val makanGiziSeimbang: Boolean = true,
    val catatanTambahan: String = "",
    val kembungRingan: Boolean = false,
    val sendawa: Boolean = false,
    val mualRingan: Boolean = false,
    val bengkakBerat: Boolean = false,
    val lainnya: Boolean = false
)

data class PatientRecord(
    val id: String,
    val name: String,
    val pregnancyAgeWeeks: Int,
    val riskLevel: RiskLevel,
    val summary: String,
    val hasNotReportedWeekly: Boolean = false,
    val lastReportDate: String = "",
    val weightKg: Float = 0f,
    val bpSystolic: Int = 0,
    val bpDiastolic: Int = 0,
    val hbGdl: Float = 0f,
    val symptoms: List<String> = emptyList()
)

data class SpkkRule(
    val id: String,
    val name: String,
    val condition: String,
    val riskLevel: RiskLevel,
    val gejala: List<String> = listOf(condition),
    val minSistolik: Int? = null,
    val minDiastolik: Int? = null,
    val hari: Int = 1
) {
    constructor(name: String, gejala: List<String>, minSistolik: Int?, minDiastolik: Int?,
                hari: Int, risk: RiskLevel) :
        this(name, name, gejala.joinToString(" + "), risk, gejala, minSistolik, minDiastolik, hari)
}
