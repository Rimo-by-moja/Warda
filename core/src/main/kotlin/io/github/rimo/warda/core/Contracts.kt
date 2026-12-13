package io.github.rimo.warda.core

import kotlinx.coroutines.flow.Flow

sealed interface ResolveResult {
    data class Success(val ref: VideoRef) : ResolveResult
    /** The text holds no link this provider understands. */
    data object Unsupported : ResolveResult
    data object NetworkError : ResolveResult
}

sealed interface MetadataResult {
    data class Found(val metadata: VideoMetadata) : MetadataResult
    /** The source says the post is private, deleted or restricted. */
    data object Unavailable : MetadataResult
    data object Failed : MetadataResult
}

/** A source of content. Implementations must not leak source-specific types to callers. */
interface ContentProvider {
    suspend fun resolve(text: String): ResolveResult
    suspend fun metadata(ref: VideoRef): MetadataResult
}

/** Local storage. Nothing behind this interface may leave the device. */
interface VideoRepository {
    fun observeVideos(): Flow<List<SavedVideo>>
    suspend fun find(id: String): SavedVideo?
    /** Inserts or refreshes a video. Empty metadata never overwrites known values. */
    suspend fun save(ref: VideoRef, metadata: VideoMetadata, openedAtMillis: Long)
    /** Replaces any earlier record of the same visit (same video and start time). */
    suspend fun recordPlayback(record: PlaybackRecord)
    suspend fun delete(id: String)
    suspend fun deleteAll()
}

/** Orders candidate videos for display. Knows nothing about the UI or the content source. */
fun interface Recommender {
    fun rank(candidates: List<SavedVideo>): List<SavedVideo>
}

fun interface Logger {
    /** Never pass URLs, captions or anything else that describes what the user watches. */
    fun warn(message: String, error: Throwable?)
}
