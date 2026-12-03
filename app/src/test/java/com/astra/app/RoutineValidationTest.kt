package com.astra.app

import com.astra.app.data.model.RoutineSetDraft
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutineValidationTest {

    @Test
    fun blankAndZeroLoadsAreValidNegativeLoadRejected() {
        assertTrue(RoutineSetDraft(clientId = 1L, kg = null, repsMin = 12, repsMax = 12).isValid)
        assertTrue(RoutineSetDraft(clientId = 2L, kg = 0.0, repsMin = 10, repsMax = 10).isValid)
        assertFalse(RoutineSetDraft(clientId = 3L, kg = -2.5, repsMin = 10, repsMax = 10).isValid)
    }

    @Test
    fun repRangesRejectZeroAndReversedBounds() {
        assertTrue(RoutineSetDraft(clientId = 1L, kg = null, repsMin = 8, repsMax = 12).isValid)
        assertTrue(RoutineSetDraft(clientId = 2L, kg = 12.0, repsMin = 10, repsMax = 10).isValid)
        assertFalse(RoutineSetDraft(clientId = 3L, kg = 12.0, repsMin = 12, repsMax = 8).isValid)
        assertFalse(RoutineSetDraft(clientId = 4L, kg = 12.0, repsMin = 0, repsMax = 10).isValid)
    }
}
