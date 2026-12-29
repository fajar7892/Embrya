package com.example.embrya.model

import org.junit.Assert.assertEquals
import org.junit.Test

class SpkkRuleTest {
    private fun evaluate(
        checklist: SymptomChecklist,
        history: Map<Long, List<String>> = emptyMap(),
        rules: List<SpkkRule> = emptyList(),
        sistolik: Int? = null
    ) = SpkkEngine.evaluate(
        checklist, sistolik, null, 10L, history + (10L to Gejala.dari(checklist)), rules
    ).riskLevel

    private val bengkakDuaHari = SpkkRule("Bengkak menetap", listOf(Gejala.BENGKAK), null, null, 2, RiskLevel.RED)

    @Test
    fun customRuleRaisesRiskOnlyWhenAllDaysMatch() {
        val today = SymptomChecklist(bengkakWajahJari = true)

        assertEquals(RiskLevel.YELLOW, evaluate(today, rules = listOf(bengkakDuaHari)))
        assertEquals(RiskLevel.RED, evaluate(today, mapOf(9L to listOf(Gejala.BENGKAK)), listOf(bengkakDuaHari)))
    }

    @Test
    fun customBloodPressureRule() {
        val rule = SpkkRule("Tensi naik", emptyList(), 130, null, 1, RiskLevel.YELLOW)

        assertEquals(RiskLevel.GREEN, evaluate(SymptomChecklist(), sistolik = 129, rules = listOf(rule)))
        assertEquals(RiskLevel.YELLOW, evaluate(SymptomChecklist(), sistolik = 130, rules = listOf(rule)))
    }

    @Test
    fun customRuleNeverLowersBuiltInRisk() {
        val rule = SpkkRule("Flek ringan", listOf(Gejala.PERDARAHAN), null, null, 1, RiskLevel.YELLOW)

        assertEquals(RiskLevel.RED, evaluate(SymptomChecklist(perdarahanFlek = true), rules = listOf(rule)))
    }
}
