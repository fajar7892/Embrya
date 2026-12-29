package com.example.embrya.model

/**
 * Mesin SPKK (Sistem Pendukung Keputusan Klinis) untuk evaluasi risiko kesehatan ibu hamil.
 */
object SpkkEngine {
    data class Result(val riskLevel: RiskLevel, val matchedRules: List<String>)

    fun evaluate(checklist: SymptomChecklist, systolic: Int?, diastolic: Int?, today: Long,
                 history: Map<Long, List<String>>, rules: List<SpkkRule>): Result {
        val base = evaluateSymptoms(checklist, systolic ?: 0, diastolic ?: 0)
        val symptoms = Gejala.dari(checklist)
        val matches = rules.filter { rule ->
            rule.hari in 1..294 &&
                (rule.gejala.isNotEmpty() || rule.minSistolik != null || rule.minDiastolik != null) &&
                (rule.minSistolik == null || systolic != null && systolic >= rule.minSistolik) &&
                (rule.minDiastolik == null || diastolic != null && diastolic >= rule.minDiastolik) &&
                symptoms.containsAll(rule.gejala) &&
                (1 until rule.hari).all { history[today - it]?.containsAll(rule.gejala) == true }
        }
        return Result(maxOf(base, matches.maxOfOrNull { it.riskLevel } ?: base), matches.map { it.name })
    }


    // Simulasi expo. Aturan tambahan tidak dapat menurunkan prioritas.
    fun evaluateSymptoms(
        checklist: SymptomChecklist,
        bpSystolic: Int = 118,
        bpDiastolic: Int = 76,
        isConsecutiveDanger3Days: Boolean = false,
        isConsecutiveSymptoms2Days: Boolean = false
    ): RiskLevel {
        if (highPressure(bpSystolic, bpDiastolic) || isConsecutiveDanger3Days ||
            checklist.pusingHebat || checklist.pandanganKabur || checklist.perdarahanFlek ||
            checklist.gerakanJaninBerkurang || checklist.mualMuntah || checklist.lemasBerat ||
            checklist.bengkakBerat) return RiskLevel.RED
        if (isConsecutiveSymptoms2Days || Gejala.dari(checklist).any {
                it !in setOf(Gejala.RINGAN, Gejala.KEMBUNG, Gejala.SENDAWA)
            }) return RiskLevel.YELLOW
        return RiskLevel.GREEN
    }

    fun highPressure(top: Int?, bottom: Int?) = (top ?: 0) >= 140 || (bottom ?: 0) >= 90
}
