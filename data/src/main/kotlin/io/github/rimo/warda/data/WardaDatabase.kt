package io.github.rimo.warda.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

private const val SELECT_WITH_STATS = """
    SELECT videos.*,
        COALESCE(SUM(playbacks.watchedMillis), 0) AS totalWatchedMillis,
        COUNT(playbacks.videoId) AS timesPlayed
    FROM videos LEFT JOIN playbacks ON playbacks.videoId = videos.id
"""

@Dao
internal abstract class VideoDao {
    @Query("$SELECT_WITH_STATS GROUP BY videos.id")
    abstract fun observeAll(): Flow<List<VideoWithStats>>

    @Query("$SELECT_WITH_STATS WHERE videos.id = :id GROUP BY videos.id")
    abstract suspend fun findWithStats(id: String): VideoWithStats?

    @Query("SELECT * FROM videos WHERE id = :id")
    abstract suspend fun find(id: String): VideoEntity?

    // Upsert, not REPLACE: replacing a row would cascade-delete its playback history.
    @Upsert
    abstract suspend fun upsert(video: VideoEntity)

    @Upsert
    abstract suspend fun upsert(playback: PlaybackEntity)

    @Query("DELETE FROM videos WHERE id = :id")
    abstract suspend fun delete(id: String)

    @Query("DELETE FROM videos")
    abstract suspend fun deleteAll()

    @Transaction
    open suspend fun merge(incoming: VideoEntity) {
        val known = find(incoming.id)
        upsert(
            incoming.copy(
                caption = incoming.caption ?: known?.caption,
                authorName = incoming.authorName ?: known?.authorName,
                authorHandle = incoming.authorHandle ?: known?.authorHandle,
                hashtags = incoming.hashtags.ifEmpty { known?.hashtags.orEmpty() },
            ),
        )
    }

    /** Ignores playback of a video the user has deleted in the meantime. */
    @Transaction
    open suspend fun recordIfKnown(playback: PlaybackEntity) {
        if (find(playback.videoId) != null) upsert(playback)
    }
}

// Turn on schema export and add migrations before the first public release.
@Database(entities = [VideoEntity::class, PlaybackEntity::class], version = 1, exportSchema = false)
internal abstract class WardaDatabase : RoomDatabase() {
    abstract fun videos(): VideoDao
}
