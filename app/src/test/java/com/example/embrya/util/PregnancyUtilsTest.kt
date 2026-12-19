package com.example.embrya.util

import org.junit.Assert.assertEquals
import org.junit.Test

class PregnancyUtilsTest {

    @Test
    fun pregnancyWeeks_calculatesCorrectly() {
        val today = 20000L
        val hpht = today - (28 * 7) // 28 minggu lalu
        val weeks = PregnancyUtils.pregnancyWeeks(hpht, today)
        assertEquals(28, weeks)
    }

    @Test
    fun estimatedDueDate_adds280Days() {
        val hpht = 10000L
        val hpl = PregnancyUtils.estimatedDueDate(hpht)
        assertEquals(10280L, hpl)
    }

    @Test
    fun trimester_categorizesCorrectly() {
        assertEquals(1, PregnancyUtils.trimester(5))
        assertEquals(1, PregnancyUtils.trimester(13))
        assertEquals(2, PregnancyUtils.trimester(14))
        assertEquals(2, PregnancyUtils.trimester(27))
        assertEquals(3, PregnancyUtils.trimester(28))
        assertEquals(3, PregnancyUtils.trimester(40))
    }
}
