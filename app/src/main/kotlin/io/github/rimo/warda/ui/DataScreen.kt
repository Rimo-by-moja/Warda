package io.github.rimo.warda.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.rimo.warda.R

@Composable
fun DataScreen(viewModel: DataViewModel = hiltViewModel()) {
    val videos by viewModel.videos.collectAsStateWithLifecycle()
    var confirming by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(stringResource(R.string.data_title), style = MaterialTheme.typography.headlineMedium)
        }
        item { Text(stringResource(R.string.data_local)) }
        item { Text(stringResource(R.string.data_tiktok)) }
        item {
            val watchedSeconds = (videos.sumOf { it.totalWatchedMillis } / 1000).toInt()
            Text(
                stringResource(R.string.data_summary, videos.size, watchedSeconds),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        item {
            OutlinedButton(onClick = { confirming = true }) {
                Text(stringResource(R.string.data_delete_all))
            }
        }
        items(videos, key = { it.ref.id }) { video ->
            HorizontalDivider()
            Text(video.title(), maxLines = 2, overflow = TextOverflow.Ellipsis)
            video.metadata.authorName?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            if (video.metadata.hashtags.isNotEmpty()) {
                Text(
                    stringResource(R.string.data_hashtags, video.metadata.hashtags.joinToString()),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text(
                stringResource(
                    R.string.data_entry_stats,
                    (video.totalWatchedMillis / 1000).toInt(),
                    video.timesPlayed,
                ),
                style = MaterialTheme.typography.bodySmall,
            )
            TextButton(onClick = { viewModel.delete(video.ref.id) }) {
                Text(stringResource(R.string.data_delete))
            }
        }
    }

    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            text = { Text(stringResource(R.string.data_delete_all_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteEverything()
                        confirming = false
                    },
                ) { Text(stringResource(R.string.data_delete_all)) }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }) {
                    Text(stringResource(R.string.data_cancel))
                }
            },
        )
    }
}
