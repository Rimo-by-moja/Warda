package io.github.rimo.warda.core

enum class PlayerState { INIT, ENDED, PLAYING, PAUSED, BUFFERING }

sealed interface PlayerEvent {
    data object Ready : PlayerEvent
    data class StateChanged(val state: PlayerState) : PlayerEvent
    data class Progress(val positionSeconds: Double, val durationSeconds: Double) : PlayerEvent
    data class Muted(val muted: Boolean) : PlayerEvent
    data class Error(val code: Int?, val type: String?) : PlayerEvent
}

enum class PlayerCommand { PLAY, PAUSE, MUTE, UNMUTE, REPLAY }

/** A web based player supplied by a content source. */
interface EmbeddedPlayer {
    /** HTML document that hosts the player and forwards its messages to `wardaBridge`. */
    fun page(videoId: String): String

    /** JavaScript to run in that document. */
    fun commandScript(command: PlayerCommand): String

    /** Returns null for anything that is not a well-formed, known player message. */
    fun parseEvent(message: String): PlayerEvent?
}
