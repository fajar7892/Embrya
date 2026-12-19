package com.example.embrya.model

/**
 * Mesin SPKK (Sistem Pendukung Keputusan Klinis) untuk evaluasi risiko kesehatan ibu hamil.
 */
object SpkkEngine {

    /**
     * Mengevaluasi checklist gejala harian dan data tekanan darah untuk menentukan tingkat risiko [RiskLevel].
     *
     * Aturan evaluasi:
     * - **MERAH**:
     *   - Pusing hebat DAN pandangan kabur bersamaan, ATAU
     *   - Tekanan darah sistolik >= 140 mmHg ATAU diastolik >= 90 mmHg, ATAU
     *   - Perdarahan / flek, ATAU
     *   - Gerakan janin berkurang, ATAU
     *   - Tanda bahaya berulang selama 3 hari berturut-turut.
     * - **KUNING**:
     *   - Mual muntah terus-menerus, ATAU
     *   - Bengkak pada wajah atau jari, ATAU
     *   - Lemas berat, ATAU
     *   - Keluhan menetap selama 2 hari, ATAU
     *   - *Catatan Klinis (Penjabaran Spec)*: Pusing hebat saja ATAU pandangan kabur saja dimasukkan ke risiko KUNING
     *     sebagai langkah kewaspadaan klinis mandiri, meskipun teks spec utama tidak mencantumkannya secara eksplisit.
     * - **HIJAU**:
     *   - Tidak ada gejala bahaya yang dicentang / kondisi normal.
     *
     * @param checklist Data checklist gejala dan asupan harian ibu hamil.
     * @param bpSystolic Nilai tekanan darah sistolik (mmHg), default 118.
     * @param bpDiastolic Nilai tekanan darah diastolik (mmHg), default 76.
     * @param isConsecutiveDanger3Days Flag jika tanda bahaya terjadi 3 hari berturut-turut.
     * @param isConsecutiveSymptoms2Days Flag jika keluhan menetap 2 hari berturut-turut.
     * @return [RiskLevel] hasil klasifikasi (RED, YELLOW, atau GREEN).
     */
    fun evaluateSymptoms(
        checklist: SymptomChecklist,
        bpSystolic: Int = 118,
        bpDiastolic: Int = 76,
        isConsecutiveDanger3Days: Boolean = false,
        isConsecutiveSymptoms2Days: Boolean = false
    ): RiskLevel {
        // Aturan MERAH
        val isHighBp = bpSystolic >= 140 || bpDiastolic >= 90
        val isPusingDanKabur = checklist.pusingHebat && checklist.pandanganKabur

        if (isPusingDanKabur || isHighBp || checklist.perdarahanFlek || checklist.gerakanJaninBerkurang || isConsecutiveDanger3Days) {
            return RiskLevel.RED
        }

        // Aturan KUNING
        if (checklist.mualMuntah || checklist.bengkakWajahJari || checklist.lemasBerat || checklist.pusingHebat || checklist.pandanganKabur || isConsecutiveSymptoms2Days) {
            return RiskLevel.YELLOW
        }

        // Aturan HIJAU
        return RiskLevel.GREEN
    }
}
