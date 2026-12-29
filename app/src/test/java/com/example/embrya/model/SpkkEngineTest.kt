package com.example.embrya.model

import org.junit.Assert.assertEquals
import org.junit.Test

class SpkkEngineTest {

    @Test
    fun mildSymptomsRespectHigherPriority() {
        val mild = SymptomChecklist(mualRingan = true, kembungRingan = true, sendawa = true)
        assertEquals(RiskLevel.GREEN, SpkkEngine.evaluateSymptoms(mild))
        assertEquals(RiskLevel.YELLOW, SpkkEngine.evaluateSymptoms(mild.copy(lainnya = true)))
        assertEquals(RiskLevel.RED, SpkkEngine.evaluateSymptoms(mild.copy(pandanganKabur = true)))
        assertEquals(RiskLevel.RED, SpkkEngine.evaluateSymptoms(mild, 140, 80))
        assertEquals(RiskLevel.YELLOW, SpkkEngine.evaluateSymptoms(mild, isConsecutiveSymptoms2Days = true))
        assertEquals(RiskLevel.YELLOW, SpkkEngine.evaluateSymptoms(SymptomChecklist(lainnya = true)))
        assertEquals(RiskLevel.RED, SpkkEngine.evaluateSymptoms(SymptomChecklist(bengkakBerat = true)))
    }
    @Test
    fun evaluateSymptoms_noSymptomsAndNormalBp_returnsGreen() {
        val checklist = SymptomChecklist()
        val result = SpkkEngine.evaluateSymptoms(
            checklist = checklist,
            bpSystolic = 118,
            bpDiastolic = 76
        )
        assertEquals(RiskLevel.GREEN, result)
    }

    @Test
    fun evaluateSymptoms_pusingAndKabur_returnsRed() {
        val checklist = SymptomChecklist(pusingHebat = true, pandanganKabur = true)
        val result = SpkkEngine.evaluateSymptoms(checklist)
        assertEquals(RiskLevel.RED, result)
    }

    @Test
    fun evaluateSymptoms_exactBp140_90_returnsRed() {
        val checklist = SymptomChecklist()
        val resultSystolicBoundary = SpkkEngine.evaluateSymptoms(checklist, bpSystolic = 140, bpDiastolic = 80)
        val resultDiastolicBoundary = SpkkEngine.evaluateSymptoms(checklist, bpSystolic = 120, bpDiastolic = 90)
        val resultBothBoundary = SpkkEngine.evaluateSymptoms(checklist, bpSystolic = 140, bpDiastolic = 90)

        assertEquals(RiskLevel.RED, resultSystolicBoundary)
        assertEquals(RiskLevel.RED, resultDiastolicBoundary)
        assertEquals(RiskLevel.RED, resultBothBoundary)
    }

    @Test
    fun evaluateSymptoms_perdarahanFlek_returnsRed() {
        val checklist = SymptomChecklist(perdarahanFlek = true)
        val result = SpkkEngine.evaluateSymptoms(checklist)
        assertEquals(RiskLevel.RED, result)
    }

    @Test
    fun evaluateSymptoms_gerakanJaninBerkurang_returnsRed() {
        val checklist = SymptomChecklist(gerakanJaninBerkurang = true)
        val result = SpkkEngine.evaluateSymptoms(checklist)
        assertEquals(RiskLevel.RED, result)
    }

    @Test
    fun evaluateSymptoms_consecutiveDanger3Days_returnsRed() {
        val checklist = SymptomChecklist()
        val result = SpkkEngine.evaluateSymptoms(
            checklist = checklist,
            isConsecutiveDanger3Days = true
        )
        assertEquals(RiskLevel.RED, result)
    }

    @Test
    fun evaluateSymptoms_mualMuntah_returnsRed() {
        val checklist = SymptomChecklist(mualMuntah = true)
        val result = SpkkEngine.evaluateSymptoms(checklist)
        assertEquals(RiskLevel.RED, result)
    }

    @Test
    fun evaluateSymptoms_bengkakWajahJari_returnsYellow() {
        val checklist = SymptomChecklist(bengkakWajahJari = true)
        val result = SpkkEngine.evaluateSymptoms(checklist)
        assertEquals(RiskLevel.YELLOW, result)
    }

    @Test
    fun evaluateSymptoms_lemasBerat_returnsRed() {
        val checklist = SymptomChecklist(lemasBerat = true)
        val result = SpkkEngine.evaluateSymptoms(checklist)
        assertEquals(RiskLevel.RED, result)
    }

    @Test
    fun evaluateSymptoms_consecutiveSymptoms2Days_returnsYellow() {
        val checklist = SymptomChecklist()
        val result = SpkkEngine.evaluateSymptoms(
            checklist = checklist,
            isConsecutiveSymptoms2Days = true
        )
        assertEquals(RiskLevel.YELLOW, result)
    }

    @Test
    fun evaluateSymptoms_pusingHebatOnly_returnsRed() {
        val checklist = SymptomChecklist(pusingHebat = true, pandanganKabur = false)
        val result = SpkkEngine.evaluateSymptoms(checklist)
        assertEquals(RiskLevel.RED, result)
    }

    @Test
    fun evaluateSymptoms_pandanganKaburOnly_returnsRed() {
        val checklist = SymptomChecklist(pusingHebat = false, pandanganKabur = true)
        val result = SpkkEngine.evaluateSymptoms(checklist)
        assertEquals(RiskLevel.RED, result)
    }

    @Test
    fun evaluateSymptoms_redOverridesYellow_returnsRed() {
        // Gabungan gejala kuning (mual, bengkak) dan merah (perdarahan) -> harus MERAH
        val checklist = SymptomChecklist(
            mualMuntah = true,
            bengkakWajahJari = true,
            perdarahanFlek = true
        )
        val result = SpkkEngine.evaluateSymptoms(checklist)
        assertEquals(RiskLevel.RED, result)
    }

    @Test
    fun evaluateSymptoms_bp139_89_returnsGreen() {
        val checklist = SymptomChecklist()
        val result = SpkkEngine.evaluateSymptoms(
            checklist = checklist,
            bpSystolic = 139,
            bpDiastolic = 89
        )
        assertEquals(RiskLevel.GREEN, result)
    }
}
