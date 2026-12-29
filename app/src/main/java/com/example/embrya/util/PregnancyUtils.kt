package com.example.embrya.util

object PregnancyUtils {
    /**
     * Menghitung usia kehamilan dalam minggu berdasarkan HPHT (Hari Pertama Haid Terakhir) dalam epoch day.
     * @param hpht Tanggal HPHT (epoch day).
     * @param today Tanggal referensi (epoch day), default hari ini (com.example.embrya.util.DateUtils.todayEpochDay()).
     */
    fun pregnancyWeeks(hpht: Long, today: Long = com.example.embrya.util.DateUtils.todayEpochDay()): Int {
        val diffDays = today - hpht
        if (diffDays < 0) return 0
        return (diffDays / 7).toInt()
    }

    /**
     * Menghitung Hari Perkiraan Lahir (HPL) berdasarkan HPHT + 280 hari (40 minggu).
     */
    fun estimatedDueDate(hpht: Long): Long {
        return hpht + 280
    }

    /**
     * Menentukan trimester kehamilan berdasarkan usia kehamilan (minggu).
     * Trimester 1: minggu 1 - 13
     * Trimester 2: minggu 14 - 27
     * Trimester 3: minggu 28+
     */
    fun trimester(weeks: Int): Int {
        return when {
            weeks <= 13 -> 1
            weeks <= 27 -> 2
            else -> 3
        }
    }
}
