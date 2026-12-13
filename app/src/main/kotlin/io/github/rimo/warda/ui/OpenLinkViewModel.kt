package io.github.rimo.warda.ui

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.rimo.warda.R
import io.github.rimo.warda.core.OpenLink
import io.github.rimo.warda.core.OpenResult
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OpenLinkState(
    val loading: Boolean = false,
    @StringRes val error: Int? = null,
    /** Set when a video is ready; cleared once the UI has navigated to it. */
    val videoToShow: String? = null,
)

@HiltViewModel
class OpenLinkViewModel @Inject constructor(private val openLink: OpenLink) : ViewModel() {
    private val mutableState = MutableStateFlow(OpenLinkState())
    val state: StateFlow<OpenLinkState> = mutableState.asStateFlow()
    private var job: Job? = null

    fun open(text: String) {
        job?.cancel()
        mutableState.value = OpenLinkState(loading = true)
        job = viewModelScope.launch {
            mutableState.value = when (val result = openLink(text)) {
                is OpenResult.Opened -> OpenLinkState(videoToShow = result.videoId)
                OpenResult.Unsupported -> OpenLinkState(error = R.string.error_unsupported)
                OpenResult.NetworkError -> OpenLinkState(error = R.string.error_network)
                OpenResult.Unavailable -> OpenLinkState(error = R.string.error_unavailable)
            }
        }
    }

    fun onVideoShown() {
        mutableState.update { it.copy(videoToShow = null) }
    }
}
