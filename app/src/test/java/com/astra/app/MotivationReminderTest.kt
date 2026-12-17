package com.astra.app

import com.astra.app.worker.MOTIVATION_MESSAGES
import com.astra.app.worker.MotivationReminderWorker
import com.astra.app.worker.selectNextMotivationIndex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MotivationReminderTest {

    @Test
    fun `motivation pool contains all six reality-check messages and channel constants`() {
        assertEquals("astra_motivation", MotivationReminderWorker.CHANNEL_ID)
        assertEquals("ASTRA Motivation", MotivationReminderWorker.CHANNEL_NAME)
        assertEquals(6, MOTIVATION_MESSAGES.size)

        val pairs = MOTIVATION_MESSAGES.map { it.title to it.body }
        assertEquals(
            listOf(
                "Remember why she left?" to "Make her regret the doubt.",
                "Comfort kills potential." to "Starve the excuses.",
                "Zero motivation today?" to "Execute anyway.",
                "Keep your promise." to "Earn tonight's rest.",
                "Yesterday is gone." to "Attack today's sets.",
                "Your future self is watching." to "Don't fold now."
            ),
            pairs
        )
    }

    @Test
    fun `anti-repeat selector never returns the previous index back-to-back`() {
        for (lastIdx in MOTIVATION_MESSAGES.indices) {
            for (pickPos in 0 until (MOTIVATION_MESSAGES.size - 1)) {
                val nextIdx = selectNextMotivationIndex(
                    lastIndex = lastIdx,
                    poolSize = MOTIVATION_MESSAGES.size,
                    randomInt = { pickPos }
                )
                assertTrue(nextIdx in MOTIVATION_MESSAGES.indices)
                assertNotEquals(lastIdx, nextIdx)
            }
        }

        // Consecutive sequence over 50 iterations never repeats back-to-back
        var current = selectNextMotivationIndex(lastIndex = -1)
        repeat(50) {
            val next = selectNextMotivationIndex(lastIndex = current)
            assertNotEquals(current, next)
            current = next
        }
    }
}
