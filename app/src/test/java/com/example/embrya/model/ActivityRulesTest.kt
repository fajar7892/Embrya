package com.example.embrya.model

import org.junit.Assert.*
import org.junit.Test

class ActivityRulesTest {
    @Test fun intensityThresholds() {
        assertEquals("Ringan", activityLevel("Jalan kaki",1,0,2))
        assertEquals("Sedang", activityLevel("Kerja",2,1,2))
        assertEquals("Berat", activityLevel("Kerja",2,2,3))
        assertEquals("Berat", activityLevel("Angkat berat",0,0,1))
        assertEquals("Sedang", activityLevel("Kerja",2,3,3,2,6))
    }

    @Test fun timeAndPhoneFormats() {
        assertTrue(validTime("00:00") && validTime("23:59"))
        assertFalse(validTime("24:00") || validTime("11:60") || validTime("7:15"))
        assertTrue(validPhone("0221234567") && validPhone("+62221234567"))
        assertFalse(validPhone("123") || validPhone("08123456789#"))
    }
}
