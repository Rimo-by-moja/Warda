package io.github.rimo.warda.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.rimo.warda.core.Recommender
import io.github.rimo.warda.core.SavedVideo
import io.github.rimo.warda.core.VideoRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class HomeViewModel @Inject constructor(
    repository: VideoRepository,
    recommender: Recommender,
) : ViewModel() {
    val videos: StateFlow<List<SavedVideo>> = repository.observeVideos()
        .map(recommender::rank)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
