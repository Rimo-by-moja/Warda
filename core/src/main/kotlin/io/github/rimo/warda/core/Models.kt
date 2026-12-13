package io.github.rimo.warda.core

enum class PostKind { VIDEO, PHOTO }

/** A post identified by a content source, before any metadata is known. */
data class VideoRef(
    val id: String,
    val kind: PostKind,
    /** Canonical web address of the post, used for metadata lookups and "open in browser". */
    val url: String,
)

/** Everything here is optional: a source may expose only some of it. */
data class VideoMetadata(
    val caption: String? = null,
    val authorName: String? = null,
    val authorHandle: String? = null,
    val hashtags: List<String> = emptyList(),
)

data class SavedVideo(
    val ref: VideoRef,
    val metadata: VideoMetadata,
    val lastOpenedAtMillis: Long,
    val totalWatchedMillis: Long = 0,
    val timesPlayed: Int = 0,
)

data class PlaybackRecord(
    val videoId: String,
    val startedAtMillis: Long,
    val watchedMillis: Long,
    val durationMillis: Long,
    val completed: Boolean,
)
