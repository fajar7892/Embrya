package com.example.embrya.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.embrya.model.RiskLevel
import com.example.embrya.model.SpkkRule

/** Aturan tambahan milik seorang Pakar; berlaku untuk pasien Pakar tersebut. */
@Entity(tableName = "spkk_rules", indices = [Index(value = ["pakarId"])])
data class SpkkRuleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val pakarId: Long,
    val nama: String,
    val gejala: List<String>,
    val minSistolik: Int? = null,
    val minDiastolik: Int? = null,
    val hari: Int = 1,
    val risiko: String // "YELLOW", "RED"
) {
    fun toRule() = SpkkRule(
        id = id.toString(),
        name = nama,
        condition = buildList {
            addAll(gejala)
            minSistolik?.let { add("Sistolik ≥ $it mmHg") }
            minDiastolik?.let { add("Diastolik ≥ $it mmHg") }
        }.joinToString(" + ") + if (hari > 1) " selama $hari hari" else "",
        riskLevel = RiskLevel.valueOf(risiko),
        gejala = gejala, minSistolik = minSistolik, minDiastolik = minDiastolik, hari = hari
    )
}
