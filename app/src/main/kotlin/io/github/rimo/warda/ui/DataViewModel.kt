package io.github.rimo.warda.ui

import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.rimo.warda.core.SavedVideo
import io.github.rimo.warda.core.VideoRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class DataViewModel @Inject constructor(
    private val repository: VideoRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {
    val videos: StateFlow<List<SavedVideo>> = repository.observeVideos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun delete(id: String) {
        viewModelScope.launch { repository.delete(id) }
    }

    fun deleteEverything() {
        viewModelScope.launch { repository.deleteAll() }
        // What the embedded player left in the WebView.
        CookieManager.getInstance().run {
            removeAllCookies(null)
            flush()
        }
        WebStorage.getInstance().deleteAllData()
        WebView(context).run {
            clearCache(true)
            destroy()
        }
    }
}
