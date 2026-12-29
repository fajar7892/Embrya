package com.example.embrya.util

import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class DateUtilsTest {
    private val wib = TimeZone.getTimeZone("Asia/Jakarta")

    @Test
    fun todayFollowsLocalCalendarDateBeforeSevenAm() {
        // 27 Des 2026 01.00 WIB = 26 Des 2026 18.00 UTC
        val millis = Calendar.getInstance(wib).apply {
            clear()
            set(2026, Calendar.DECEMBER, 27, 1, 0)
        }.timeInMillis

        assertEquals(DateUtils.epochDayOf(2026, Calendar.DECEMBER, 27), DateUtils.todayEpochDay(millis, wib))
    }

    @Test
    fun pickedDateIsFormattedUnchanged() {
        val day = DateUtils.epochDayOf(2026, Calendar.JUNE, 15)

        assertEquals("15/06/2026", DateUtils.format(day, "dd/MM/yyyy"))
        assertEquals(15, DateUtils.calendarOf(day).get(Calendar.DAY_OF_MONTH))
    }
}
