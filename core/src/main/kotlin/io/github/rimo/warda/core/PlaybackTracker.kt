package io.github.rimo.warda.core

import kotlin.math.roundToLong

/**
 * Measures how much of a video was really watched during one visit.
 * Seeks and loop restarts are not counted as watching.
 */
class PlaybackTracker(
    private val videoId: String,
    private val startedAtMillis: Long,
) {
    private var lastPosition: Double? = null
    private var watchedSeconds = 0.0
    private var durationSeconds = 0.0
    private var ended = false

    fun onEvent(event: PlayerEvent) {
        when (event) {
            is PlayerEvent.Progress -> {
                if (!event.positionSeconds.isFinite() || !event.durationSeconds.isFinite()) return
                val step = event.positionSeconds - (lastPosition ?: event.positionSeconds)
                if (step > 0 && step <= MAX_STEP_SECONDS) watchedSeconds += step
                lastPosition = event.positionSeconds
                durationSeconds = event.durationSeconds
            }
            is PlayerEvent.StateChanged -> if (event.state == PlayerState.ENDED) ended = true
            else -> Unit
        }
    }

    /**
     * Cumulative totals for this visit, or null if nothing was watched yet.
     * Saving it repeatedly is safe: a visit is identified by video and start time.
     */
    fun snapshot(): PlaybackRecord? {
        if (watchedSeconds <= 0) return null
        return PlaybackRecord(
            videoId = videoId,
            startedAtMillis = startedAtMillis,
            watchedMillis = (watchedSeconds * 1000).roundToLong(),
            durationMillis = (durationSeconds.coerceAtLeast(0.0) * 1000).roundToLong(),
            completed = ended ||
                (durationSeconds > 0 && watchedSeconds >= durationSeconds * COMPLETION_RATIO),
        )
    }

    private companion object {
        const val MAX_STEP_SECONDS = 2.0
        const val COMPLETION_RATIO = 0.9
    }
}
