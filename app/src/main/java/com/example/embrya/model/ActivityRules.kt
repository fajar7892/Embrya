package com.example.embrya.model

val activityPoints = linkedMapOf("Jalan kaki" to 1, "Kerja rumah" to 2, "Kerja" to 2,
    "Olahraga ringan" to 1, "Angkat berat" to 3, "Perjalanan jauh" to 2, "Istirahat" to 0)
val durations = listOf("≤15 mnt", "16–30 mnt", "31–60 mnt", ">60 mnt")

fun activityLevel(type: String, points: Int, duration: Int, fatigue: Int, medium: Int = 3, heavy: Int = 5): String {
    require(duration in durations.indices && fatigue in 1..5 && points in 0..3 && medium in 1 until heavy && heavy <= 7)
    val score = points + minOf(duration, 2) + when (fatigue) {
        1, 2 -> 0
        3 -> 1
        else -> 2
    }
    return when {
        type == "Angkat berat" || score >= heavy -> "Berat"
        score >= medium -> "Sedang"
        else -> "Ringan"
    }
}

fun validTime(value: String) = Regex("([01][0-9]|2[0-3]):[0-5][0-9]").matches(value)
fun validPhone(value: String) = Regex("(0|[+]62|62)[1-9][0-9]{7,12}").matches(value)
