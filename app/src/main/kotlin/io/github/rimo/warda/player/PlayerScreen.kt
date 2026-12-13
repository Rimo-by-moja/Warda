package io.github.rimo.warda.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.rimo.warda.R
import io.github.rimo.warda.core.PlayerCommand

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerScreen(onBack: () -> Unit, viewModel: PlayerViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val webView = remember(viewModel.videoId) {
        createPlayerWebView(
            context = context,
            player = viewModel.player,
            videoId = viewModel.videoId,
            onMessage = viewModel::onMessage,
            onUnsupported = viewModel::onPlayerUnsupported,
            onCrashed = viewModel::onPlayerCrashed,
        )
    }
    // Effects are disposed in reverse order: the view is paused before it is destroyed.
    DisposableEffect(webView) {
        onDispose { webView.destroy() }
    }
    LifecycleResumeEffect(webView) {
        webView.onResume()
        onPauseOrDispose {
            webView.onPause()
            viewModel.save()
        }
    }

    fun send(command: PlayerCommand) {
        webView.evaluateJavascript(viewModel.player.commandScript(command), null)
    }

    Column(Modifier.fillMaxSize()) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.player_back)) }
        AndroidView(factory = { webView }, modifier = Modifier.fillMaxWidth().weight(1f))
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            state.error?.let {
                Text(stringResource(it), color = MaterialTheme.colorScheme.error)
            }
            state.video?.metadata?.caption?.let {
                Text(it, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            FlowRow {
                TextButton(
                    onClick = { send(if (state.playing) PlayerCommand.PAUSE else PlayerCommand.PLAY) },
                ) {
                    Text(stringResource(if (state.playing) R.string.player_pause else R.string.player_play))
                }
                TextButton(
                    onClick = { send(if (state.muted) PlayerCommand.UNMUTE else PlayerCommand.MUTE) },
                ) {
                    Text(stringResource(if (state.muted) R.string.player_unmute else R.string.player_mute))
                }
                TextButton(onClick = { send(PlayerCommand.REPLAY) }) {
                    Text(stringResource(R.string.player_replay))
                }
                state.video?.let { video ->
                    TextButton(onClick = { openOutside(context, video.ref.url.toUri()) }) {
                        Text(stringResource(R.string.player_external))
                    }
                }
            }
        }
    }
}
