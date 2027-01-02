package com.example.embrya.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ActivityDurationTest {
    @Test fun missingFatigueDoesNotLookLikeAScore() {
        assertEquals("Belum diisi", fatigueLabel(0))
        assertEquals("Belum diisi", fatigueLabel(6))
        assertEquals("2/5", fatigueLabel(2))
    }

    @Test fun currentChoicesAreStable() {
        durations.forEachIndexed { index, label ->
            assertEquals(index, durationChoice(index))
            assertEquals(label, durationLabel(index))
        }
    }

    @Test fun oldMinutesAreReadableAndEditable() {
        assertEquals("20 menit", durationLabel(20))
        for ((raw, choice) in mapOf(4 to 0, 15 to 0, 16 to 1, 20 to 1, 30 to 1,
            31 to 2, 60 to 2, 61 to 3, Int.MAX_VALUE to 3)) {
            assertEquals(choice, durationChoice(raw))
            activityLevel("Jalan kaki", 1, durationChoice(raw), 2)
        }
    }

    @Test fun negativeDurationIsUnknown() {
        assertEquals(-1, durationChoice(-1))
        assertEquals("Durasi tidak tersedia", durationLabel(-1))
    }
}
