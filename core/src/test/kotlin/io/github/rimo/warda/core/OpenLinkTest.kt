package io.github.rimo.warda.core

import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class OpenLinkTest {
    private val ref = VideoRef("123456", PostKind.VIDEO, "https://example.invalid/123456")
    private val saved = mutableListOf<VideoMetadata>()

    private val repository = object : VideoRepository {
        override fun observeVideos() = flowOf(emptyList<SavedVideo>())
        override suspend fun find(id: String): SavedVideo? = null
        override suspend fun save(ref: VideoRef, metadata: VideoMetadata, openedAtMillis: Long) {
            saved += metadata
        }
        override suspend fun recordPlayback(record: PlaybackRecord) = Unit
        override suspend fun delete(id: String) = Unit
        override suspend fun deleteAll() = Unit
    }

    private fun open(resolved: ResolveResult, metadata: MetadataResult): OpenResult {
        val provider = object : ContentProvider {
            override suspend fun resolve(text: String) = resolved
            override suspend fun metadata(ref: VideoRef) = metadata
        }
        return runBlocking { OpenLink(provider, repository, clock = { 1 })("text") }
    }

    @Test
    fun savesVideoWithMetadata() {
        val metadata = VideoMetadata(caption = "hi")
        val result = open(ResolveResult.Success(ref), MetadataResult.Found(metadata))
        assertEquals(OpenResult.Opened("123456", metadataAvailable = true), result)
        assertEquals(listOf(metadata), saved)
    }

    @Test
    fun metadataFailureStillOpens() {
        val result = open(ResolveResult.Success(ref), MetadataResult.Failed)
        assertEquals(OpenResult.Opened("123456", metadataAvailable = false), result)
    }

    @Test
    fun unavailableAndUnsupportedAreNotSaved() {
        assertEquals(
            OpenResult.Unavailable,
            open(ResolveResult.Success(ref), MetadataResult.Unavailable),
        )
        assertEquals(OpenResult.Unsupported, open(ResolveResult.Unsupported, MetadataResult.Failed))
        assertEquals(emptyList<VideoMetadata>(), saved)
    }
}
