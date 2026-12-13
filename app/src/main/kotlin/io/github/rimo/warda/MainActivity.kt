package io.github.rimo.warda

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import io.github.rimo.warda.ui.OpenLinkViewModel
import io.github.rimo.warda.ui.WardaApp
import io.github.rimo.warda.ui.WardaTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val openLinkViewModel: OpenLinkViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Not after recreation: the link was already handled then.
        if (savedInstanceState == null) handle(intent)
        setContent {
            WardaTheme {
                WardaApp(openLinkViewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent) {
        // Reopening from the recent apps list replays the original intent.
        if (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) return
        val text = when (intent.action) {
            Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)
            Intent.ACTION_VIEW -> intent.dataString
            else -> null
        }
        if (!text.isNullOrBlank()) openLinkViewModel.open(text)
    }
}
