package io.github.rimo.warda.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackTrackerTest {
    private val tracker = PlaybackTracker(videoId = "123", startedAtMillis = 50)

    private fun at(vararg positions: Double, duration: Double = 10.0) {
        positions.forEach { tracker.onEvent(PlayerEvent.Progress(it, duration)) }
    }

    @Test
    fun nothingWatchedGivesNoRecord() {
        at(0.0)
        assertNull(tracker.snapshot())
    }

    @Test
    fun countsPlayedTimeButNotSeeks() {
        at(0.0, 1.0, 2.0, 9.0, 9.5)
        val record = tracker.snapshot()!!
        assertEquals(2500, record.watchedMillis)
        assertEquals(10_000, record.durationMillis)
        assertFalse(record.completed)
    }

    @Test
    fun snapshotIsCumulative() {
        at(0.0, 1.0)
        assertEquals(1000, tracker.snapshot()!!.watchedMillis)
        at(2.0)
        assertEquals(2000, tracker.snapshot()!!.watchedMillis)
    }

    @Test
    fun completedByRatioOrEndedState() {
        at(0.0, 1.0, 2.0, 2.9, duration = 3.0)
        assertTrue(tracker.snapshot()!!.completed)

        val other = PlaybackTracker("1", 0)
        other.onEvent(PlayerEvent.Progress(0.0, 100.0))
        other.onEvent(PlayerEvent.Progress(1.0, 100.0))
        other.onEvent(PlayerEvent.StateChanged(PlayerState.ENDED))
        assertTrue(other.snapshot()!!.completed)
    }
}
