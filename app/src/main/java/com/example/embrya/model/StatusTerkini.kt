package com.example.embrya.model

import com.example.embrya.data.local.DailyCheckEntity
import com.example.embrya.data.local.KontrolEntity

object StatusTerkini {
    /**
     * Risiko terkini dari cek harian dan kontrol klinik terakhir. Catatan yang lebih baru menang;
     * pada hari yang sama diambil yang paling berat.
     */
    fun risiko(check: DailyCheckEntity?, kontrol: KontrolEntity?): RiskLevel {
        val a = check?.let { RiskLevel.valueOf(it.risiko) }
        val b = kontrol?.let { RiskLevel.valueOf(it.risiko) }
        return when {
            check == null || a == null -> b ?: RiskLevel.GREEN
            kontrol == null || b == null -> a
            check.tanggal > kontrol.tanggal -> a
            kontrol.tanggal > check.tanggal -> b
            else -> maxOf(a, b)
        }
    }
}
