package io.github.rimo.warda.provider.tiktok

import io.github.rimo.warda.core.MetadataResult
import io.github.rimo.warda.core.PostKind
import io.github.rimo.warda.core.ResolveResult
import io.github.rimo.warda.core.VideoRef
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TikTokContentProviderTest {
    private val requested = mutableListOf<String>()
    private val ref = VideoRef("1234567", PostKind.VIDEO, "https://www.tiktok.com/@a/video/1234567")

    private fun provider(vararg responses: HttpResponse): TikTokContentProvider {
        val queue = responses.toMutableList()
        return TikTokContentProvider(
            http = { url ->
                requested += url
                queue.removeFirstOrNull() ?: throw IOException("offline")
            },
            logger = { _, _ -> },
        )
    }

    private fun redirect(to: String) = HttpResponse(301, "", to)

    @Test
    fun followsShortLinkToPost() = runBlocking {
        val result = provider(redirect("https://www.tiktok.com/@a/video/1234567?x=1"))
            .resolve("https://vm.tiktok.com/abc/")
        assertEquals(ResolveResult.Success(ref), result)
    }

    @Test
    fun neverFollowsRedirectsOffTikTok() = runBlocking {
        val result = provider(redirect("https://evil.example/@a/video/1234567"))
            .resolve("https://vm.tiktok.com/abc/")
        assertEquals(ResolveResult.Unsupported, result)
        assertEquals(1, requested.size)
    }

    @Test
    fun givesUpOnRedirectLoopsAndReportsOffline() = runBlocking {
        val loop = Array(10) { redirect("https://vm.tiktok.com/abc/") }
        assertEquals(ResolveResult.Unsupported, provider(*loop).resolve("vm.tiktok.com/abc"))
        assertEquals(5, requested.size)
        assertEquals(ResolveResult.NetworkError, provider().resolve("vm.tiktok.com/abc"))
    }

    @Test
    fun readsOEmbedMetadata() = runBlocking {
        val body = """{"title":"Dog #Pets #pets #ñandú","author_name":"A","author_unique_id":"a"}"""
        val result = provider(HttpResponse(200, body, null)).metadata(ref) as MetadataResult.Found
        assertEquals("Dog #Pets #pets #ñandú", result.metadata.caption)
        assertEquals("a", result.metadata.authorHandle)
        assertEquals(listOf("pets", "ñandú"), result.metadata.hashtags)
        assertTrue(requested.single().startsWith("https://www.tiktok.com/oembed?url=https%3A%2F%2F"))
    }

    @Test
    fun mapsOEmbedErrors() = runBlocking {
        assertEquals(MetadataResult.Unavailable, provider(HttpResponse(404, "", null)).metadata(ref))
        assertEquals(MetadataResult.Failed, provider(HttpResponse(500, "", null)).metadata(ref))
        assertEquals(MetadataResult.Failed, provider(HttpResponse(200, "<html>", null)).metadata(ref))
        assertEquals(MetadataResult.Failed, provider().metadata(ref))
    }
}
