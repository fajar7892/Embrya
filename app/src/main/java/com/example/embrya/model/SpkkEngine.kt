package com.example.embrya.model

object SpkkEngine {
    fun evaluateSymptoms(
        checklist: SymptomChecklist,
        bpSystolic: Int = 118,
        bpDiastolic: Int = 76,
        isConsecutiveDanger3Days: Boolean = false,
        isConsecutiveSymptoms2Days: Boolean = false
    ): RiskLevel {
        // Aturan MERAH:
        // pusing hebat + pandangan kabur, ATAU TD ≥ 140/90, ATAU perdarahan/flek,
        // ATAU gerakan janin berkurang, ATAU tanda bahaya berulang 3 hari.
        val isHighBp = bpSystolic >= 140 || bpDiastolic >= 90
        val isPusingDanKabur = checklist.pusingHebat && checklist.pandanganKabur

        if (isPusingDanKabur || isHighBp || checklist.perdarahanFlek || checklist.gerakanJaninBerkurang || isConsecutiveDanger3Days) {
            return RiskLevel.RED
        }

        // Aturan KUNING:
        // mual muntah terus-menerus, bengkak wajah/jari, lemas berat, pusing hebat saja, pandangan kabur saja,
        // atau keluhan menetap 2 hari.
        if (checklist.mualMuntah || checklist.bengkakWajahJari || checklist.lemasBerat || checklist.pusingHebat || checklist.pandanganKabur || isConsecutiveSymptoms2Days) {
            return RiskLevel.YELLOW
        }

        // Aturan HIJAU: tidak ada gejala bahaya
        return RiskLevel.GREEN
    }
}
