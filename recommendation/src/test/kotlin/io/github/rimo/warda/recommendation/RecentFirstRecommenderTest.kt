package io.github.rimo.warda.recommendation

import io.github.rimo.warda.core.PostKind
import io.github.rimo.warda.core.SavedVideo
import io.github.rimo.warda.core.VideoMetadata
import io.github.rimo.warda.core.VideoRef
import org.junit.Assert.assertEquals
import org.junit.Test

class RecentFirstRecommenderTest {
    private fun video(id: String, opened: Long) =
        SavedVideo(VideoRef(id, PostKind.VIDEO, ""), VideoMetadata(), opened)

    @Test
    fun mostRecentFirst() {
        val ranked = RecentFirstRecommender().rank(listOf(video("a", 1), video("b", 3), video("c", 2)))
        assertEquals(listOf("b", "c", "a"), ranked.map { it.ref.id })
    }
}
