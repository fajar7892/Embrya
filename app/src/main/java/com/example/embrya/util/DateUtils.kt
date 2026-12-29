package com.example.embrya.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

/**
 * "Epoch day" di aplikasi ini = nomor hari menurut tanggal kalender lokal pengguna,
 * bukan menurut jam UTC (agar di WIB hari tidak baru berganti pukul 07.00).
 */
object DateUtils {
    private const val DAY_MILLIS = 86_400_000L
    private val UTC: TimeZone = TimeZone.getTimeZone("UTC")

    /** @param month 0 = Januari, mengikuti [Calendar]. */
    fun epochDayOf(year: Int, month: Int, dayOfMonth: Int): Long {
        val cal = GregorianCalendar(UTC).apply {
            clear()
            set(year, month, dayOfMonth)
        }
        return Math.floorDiv(cal.timeInMillis, DAY_MILLIS)
    }

    fun todayEpochDay(
        nowMillis: Long = System.currentTimeMillis(),
        zone: TimeZone = TimeZone.getDefault()
    ): Long {
        val local = GregorianCalendar(zone).apply { timeInMillis = nowMillis }
        return epochDayOf(
            local.get(Calendar.YEAR),
            local.get(Calendar.MONTH),
            local.get(Calendar.DAY_OF_MONTH)
        )
    }

    /** Kalender berisi tanggal dari [epochDay], untuk mengisi DatePicker. */
    fun calendarOf(epochDay: Long): Calendar =
        GregorianCalendar(UTC).apply { timeInMillis = epochDay * DAY_MILLIS }

    fun format(epochDay: Long, pattern: String = "dd MMM yyyy"): String =
        SimpleDateFormat(pattern, Locale("id", "ID"))
            .apply { timeZone = UTC }
            .format(Date(epochDay * DAY_MILLIS))
}
