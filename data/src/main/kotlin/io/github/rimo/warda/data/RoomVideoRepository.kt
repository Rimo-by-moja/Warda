package io.github.rimo.warda.data

import android.content.Context
import androidx.room.Room
import io.github.rimo.warda.core.PlaybackRecord
import io.github.rimo.warda.core.PostKind
import io.github.rimo.warda.core.SavedVideo
import io.github.rimo.warda.core.VideoMetadata
import io.github.rimo.warda.core.VideoRef
import io.github.rimo.warda.core.VideoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The only way into the data module; Room types stay internal. */
fun createVideoRepository(context: Context): VideoRepository {
    val database = Room.databaseBuilder(
        context.applicationContext,
        WardaDatabase::class.java,
        "warda.db",
    ).build()
    return RoomVideoRepository(database.videos())
}

internal class RoomVideoRepository(private val dao: VideoDao) : VideoRepository {
    override fun observeVideos(): Flow<List<SavedVideo>> =
        dao.observeAll().map { rows -> rows.map { it.toModel() } }

    override suspend fun find(id: String): SavedVideo? = dao.findWithStats(id)?.toModel()

    override suspend fun save(ref: VideoRef, metadata: VideoMetadata, openedAtMillis: Long) {
        dao.merge(
            VideoEntity(
                id = ref.id,
                kind = ref.kind.name,
                url = ref.url,
                caption = metadata.caption,
                authorName = metadata.authorName,
                authorHandle = metadata.authorHandle,
                hashtags = metadata.hashtags.joinToString(" "),
                lastOpenedAtMillis = openedAtMillis,
            ),
        )
    }

    override suspend fun recordPlayback(record: PlaybackRecord) {
        dao.recordIfKnown(
            PlaybackEntity(
                videoId = record.videoId,
                startedAtMillis = record.startedAtMillis,
                watchedMillis = record.watchedMillis,
                durationMillis = record.durationMillis,
                completed = record.completed,
            ),
        )
    }

    override suspend fun delete(id: String) = dao.delete(id)

    override suspend fun deleteAll() = dao.deleteAll()

    private fun VideoWithStats.toModel() = SavedVideo(
        ref = VideoRef(video.id, PostKind.valueOf(video.kind), video.url),
        metadata = VideoMetadata(
            caption = video.caption,
            authorName = video.authorName,
            authorHandle = video.authorHandle,
            hashtags = video.hashtags.split(' ').filter { it.isNotEmpty() },
        ),
        lastOpenedAtMillis = video.lastOpenedAtMillis,
        totalWatchedMillis = totalWatchedMillis,
        timesPlayed = timesPlayed,
    )
}
