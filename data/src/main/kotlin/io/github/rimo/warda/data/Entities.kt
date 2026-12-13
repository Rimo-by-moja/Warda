package io.github.rimo.warda.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "videos")
internal data class VideoEntity(
    @PrimaryKey val id: String,
    val kind: String,
    val url: String,
    val caption: String?,
    val authorName: String?,
    val authorHandle: String?,
    /** Space separated; hashtags cannot contain spaces. */
    val hashtags: String,
    val lastOpenedAtMillis: Long,
)

@Entity(
    tableName = "playbacks",
    primaryKeys = ["videoId", "startedAtMillis"],
    foreignKeys = [
        ForeignKey(
            entity = VideoEntity::class,
            parentColumns = ["id"],
            childColumns = ["videoId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
internal data class PlaybackEntity(
    val videoId: String,
    val startedAtMillis: Long,
    val watchedMillis: Long,
    val durationMillis: Long,
    val completed: Boolean,
)

internal data class VideoWithStats(
    @Embedded val video: VideoEntity,
    val totalWatchedMillis: Long,
    val timesPlayed: Int,
)
