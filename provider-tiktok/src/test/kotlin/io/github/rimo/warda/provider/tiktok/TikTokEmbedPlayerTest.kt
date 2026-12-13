package io.github.rimo.warda.provider.tiktok

import io.github.rimo.warda.core.PlayerEvent
import io.github.rimo.warda.core.PlayerState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class TikTokEmbedPlayerTest {
    private val player = TikTokEmbedPlayer()

    private fun message(type: String, value: String? = null) =
        """{"x-tiktok-player":true,"type":"$type"${value?.let { ""","value":$it""" }.orEmpty()}}"""

    @Test
    fun parsesDocumentedEvents() {
        assertEquals(PlayerEvent.Ready, player.parseEvent(message("onPlayerReady")))
        assertEquals(
            PlayerEvent.StateChanged(PlayerState.PLAYING),
            player.parseEvent(message("onStateChange", "1")),
        )
        assertEquals(
            PlayerEvent.Progress(1.5, 10.0),
            player.parseEvent(message("onCurrentTime", """{"currentTime":1.5,"duration":10}""")),
        )
        assertEquals(PlayerEvent.Muted(true), player.parseEvent(message("onMute", "true")))
        assertEquals(
            PlayerEvent.Error(1001, "INVALID_VIDEO"),
            player.parseEvent(
                message("onPlayerError", """{"errorCode":1001,"errorType":"INVALID_VIDEO"}"""),
            ),
        )
    }

    @Test
    fun ignoresForeignOrMalformedMessages() {
        listOf(
            "not json",
            "[1,2]",
            """{"type":"onPlayerReady"}""",
            message("somethingElse"),
            message("onStateChange", "42"),
            message("onCurrentTime", "3"),
        ).forEach { assertNull(it, player.parseEvent(it)) }
    }

    @Test
    fun pageEmbedsOnlyNumericIds() {
        assertTrue(player.page("1234567").contains("https://www.tiktok.com/player/v1/1234567?rel=0"))
        listOf("", "12a", "1\"><script>").forEach {
            assertThrows(IllegalArgumentException::class.java) { player.page(it) }
        }
    }
}
