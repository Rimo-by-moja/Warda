package io.github.rimo.warda.player

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.rimo.warda.R
import io.github.rimo.warda.core.EmbeddedPlayer
import io.github.rimo.warda.core.PlaybackTracker
import io.github.rimo.warda.core.PlayerEvent
import io.github.rimo.warda.core.PlayerState
import io.github.rimo.warda.core.SavedVideo
import io.github.rimo.warda.core.VideoRepository
import io.github.rimo.warda.di.ApplicationScope
import io.github.rimo.warda.ui.VIDEO_ID_ARGUMENT
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlayerUiState(
    val video: SavedVideo? = null,
    val playing: Boolean = false,
    val muted: Boolean = false,
    @StringRes val error: Int? = null,
)

@HiltViewModel
class PlayerViewModel @Inject constructor(
    savedState: SavedStateHandle,
    val player: EmbeddedPlayer,
    private val repository: VideoRepository,
    @ApplicationScope private val writeScope: CoroutineScope,
) : ViewModel() {
    val videoId: String = checkNotNull(savedState[VIDEO_ID_ARGUMENT])

    private val mutableState = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = mutableState.asStateFlow()

    private val tracker = PlaybackTracker(videoId, System.currentTimeMillis())
    private var savedMillis = 0L

    init {
        viewModelScope.launch {
            val video = repository.find(videoId) ?: return@launch
            repository.save(video.ref, video.metadata, System.currentTimeMillis())
            mutableState.update { it.copy(video = video) }
        }
    }

    fun onMessage(message: String) {
        val event = player.parseEvent(message) ?: return
        tracker.onEvent(event)
        when (event) {
            is PlayerEvent.StateChanged -> {
                mutableState.update { it.copy(playing = event.state == PlayerState.PLAYING) }
                if (event.state == PlayerState.PAUSED || event.state == PlayerState.ENDED) save()
            }
            is PlayerEvent.Muted -> mutableState.update { it.copy(muted = event.muted) }
            is PlayerEvent.Error -> mutableState.update { it.copy(error = messageFor(event)) }
            // Save now and then so little is lost if the process is killed.
            is PlayerEvent.Progress -> {
                val watched = tracker.snapshot()?.watchedMillis ?: 0
                if (watched - savedMillis >= SAVE_EVERY_MILLIS) save()
            }
            PlayerEvent.Ready -> Unit
        }
    }

    fun onPlayerUnsupported() {
        mutableState.update { it.copy(error = R.string.player_error_unsupported) }
    }

    fun onPlayerCrashed() {
        mutableState.update { it.copy(error = R.string.player_error_generic) }
    }

    fun save() {
        val record = tracker.snapshot() ?: return
        savedMillis = record.watchedMillis
        writeScope.launch { repository.recordPlayback(record) }
    }

    override fun onCleared() = save()

    // Codes 1000 to 1099 mean the post itself cannot be shown.
    @StringRes
    private fun messageFor(error: PlayerEvent.Error): Int =
        if (error.code in 1000..1099) R.string.player_error_invalid else R.string.player_error_generic

    private companion object {
        const val SAVE_EVERY_MILLIS = 5_000L
    }
}
