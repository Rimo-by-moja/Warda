package io.github.rimo.warda.provider.tiktok

import io.github.rimo.warda.core.EmbeddedPlayer
import io.github.rimo.warda.core.PlayerCommand
import io.github.rimo.warda.core.PlayerEvent
import io.github.rimo.warda.core.PlayerState
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull

/**
 * TikTok's official Embed Player (https://developers.tiktok.com/doc/embed-player/).
 * The player is shown unmodified; `rel=0` turns off TikTok's related-video suggestions.
 */
class TikTokEmbedPlayer : EmbeddedPlayer {

    override fun page(videoId: String): String {
        require(videoId.isNotEmpty() && videoId.all { it in '0'..'9' }) { "Invalid video id" }
        val source = "$ORIGIN/player/v1/$videoId" +
            "?rel=0&autoplay=1&fullscreen_button=0&music_info=1&description=1&closed_caption=1"
        return """
            <!doctype html>
            <html>
            <head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <style>
            html, body { margin: 0; height: 100%; background: #000; }
            iframe { border: 0; width: 100%; height: 100%; display: block; }
            </style>
            </head>
            <body>
            <iframe id="player" src="$source" allow="autoplay; encrypted-media" title="TikTok player"></iframe>
            <script>
            const origin = "$ORIGIN";
            const frame = document.getElementById("player");
            window.addEventListener("message", (event) => {
              if (event.origin !== origin || event.source !== frame.contentWindow) return;
              const data = typeof event.data === "string" ? event.data : JSON.stringify(event.data);
              if (window.wardaBridge) window.wardaBridge.postMessage(data);
            });
            function wardaSend(type, value) {
              frame.contentWindow.postMessage({ type: type, value: value, "x-tiktok-player": true }, origin);
            }
            </script>
            </body>
            </html>
        """.trimIndent()
    }

    override fun commandScript(command: PlayerCommand): String = when (command) {
        PlayerCommand.PLAY -> "wardaSend('play');"
        PlayerCommand.PAUSE -> "wardaSend('pause');"
        PlayerCommand.MUTE -> "wardaSend('mute');"
        PlayerCommand.UNMUTE -> "wardaSend('unMute');"
        PlayerCommand.REPLAY -> "wardaSend('seekTo', 0); wardaSend('play');"
    }

    override fun parseEvent(message: String): PlayerEvent? {
        val root = runCatching { Json.parseToJsonElement(message) }.getOrNull() as? JsonObject
            ?: return null
        if ((root["x-tiktok-player"] as? JsonPrimitive)?.booleanOrNull != true) return null
        val value = root["value"]
        val primitive = value as? JsonPrimitive
        val body = value as? JsonObject
        return when ((root["type"] as? JsonPrimitive)?.contentOrNull) {
            "onPlayerReady" -> PlayerEvent.Ready
            "onStateChange" -> state(primitive?.intOrNull)?.let(PlayerEvent::StateChanged)
            "onCurrentTime" -> {
                val position = (body?.get("currentTime") as? JsonPrimitive)?.doubleOrNull
                val duration = (body?.get("duration") as? JsonPrimitive)?.doubleOrNull
                if (position == null || duration == null) {
                    null
                } else {
                    PlayerEvent.Progress(position, duration)
                }
            }
            "onMute" -> primitive?.booleanOrNull?.let(PlayerEvent::Muted)
            "onPlayerError" -> PlayerEvent.Error(
                code = (body?.get("errorCode") as? JsonPrimitive)?.intOrNull,
                type = (body?.get("errorType") as? JsonPrimitive)?.contentOrNull,
            )
            else -> null
        }
    }

    private fun state(code: Int?): PlayerState? = when (code) {
        -1 -> PlayerState.INIT
        0 -> PlayerState.ENDED
        1 -> PlayerState.PLAYING
        2 -> PlayerState.PAUSED
        3 -> PlayerState.BUFFERING
        else -> null
    }

    private companion object {
        const val ORIGIN = "https://www.tiktok.com"
    }
}
