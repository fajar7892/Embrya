package com.example.embrya.model

/** Nama gejala yang disimpan di database dan dipakai aturan SPKK. */
object Gejala {
    const val MUAL_MUNTAH = "Mual muntah terus-menerus"
    const val PUSING_HEBAT = "Pusing hebat"
    const val PANDANGAN_KABUR = "Pandangan kabur"
    const val BENGKAK = "Bengkak wajah/jari"
    const val GERAKAN_JANIN = "Gerakan janin berkurang"
    const val PERDARAHAN = "Perdarahan/flek"
    const val LEMAS_BERAT = "Lemas berat"

    const val RINGAN = "Mual ringan"
    const val BENGKAK_BERAT = "Bengkak berat atau mendadak pada wajah atau tangan"
    const val LAIN = "Keluhan lainnya"
    const val KEMBUNG = "Kembung ringan setelah makan"
    const val SENDAWA = "Sering bersendawa setelah makan"
    val SEMUA = listOf(KEMBUNG, SENDAWA, RINGAN, BENGKAK_BERAT, LAIN, MUAL_MUNTAH, PUSING_HEBAT, PANDANGAN_KABUR, BENGKAK, GERAKAN_JANIN, PERDARAHAN, LEMAS_BERAT)

    fun dari(checklist: SymptomChecklist): List<String> = listOfNotNull(
        KEMBUNG.takeIf { checklist.kembungRingan },
        SENDAWA.takeIf { checklist.sendawa },
        RINGAN.takeIf { checklist.mualRingan },
        BENGKAK_BERAT.takeIf { checklist.bengkakBerat },
        LAIN.takeIf { checklist.lainnya },
        MUAL_MUNTAH.takeIf { checklist.mualMuntah },
        PUSING_HEBAT.takeIf { checklist.pusingHebat },
        PANDANGAN_KABUR.takeIf { checklist.pandanganKabur },
        BENGKAK.takeIf { checklist.bengkakWajahJari },
        GERAKAN_JANIN.takeIf { checklist.gerakanJaninBerkurang },
        PERDARAHAN.takeIf { checklist.perdarahanFlek },
        LEMAS_BERAT.takeIf { checklist.lemasBerat }
    )
}
