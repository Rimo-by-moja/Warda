package io.github.rimo.warda.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.rimo.warda.R
import io.github.rimo.warda.core.SavedVideo

@Composable
fun HomeScreen(
    openState: OpenLinkState,
    onOpenLink: (String) -> Unit,
    onSelect: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val videos by viewModel.videos.collectAsStateWithLifecycle()
    var link by rememberSaveable { mutableStateOf("") }
    val submit = { if (link.isNotBlank()) onOpenLink(link) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = link,
            onValueChange = { link = it },
            label = { Text(stringResource(R.string.home_link_label)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { submit() }),
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = submit, enabled = link.isNotBlank() && !openState.loading) {
            Text(stringResource(R.string.home_open))
        }
        if (openState.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        openState.error?.let {
            Text(stringResource(it), color = MaterialTheme.colorScheme.error)
        }
        if (videos.isEmpty()) {
            Text(stringResource(R.string.home_empty), style = MaterialTheme.typography.bodyLarge)
        } else {
            Text(stringResource(R.string.home_recent), style = MaterialTheme.typography.titleMedium)
            LazyColumn(Modifier.weight(1f)) {
                items(videos, key = { it.ref.id }) { video ->
                    ListItem(
                        headlineContent = {
                            Text(video.title(), maxLines = 2, overflow = TextOverflow.Ellipsis)
                        },
                        supportingContent = video.metadata.authorName?.let { name -> { Text(name) } },
                        modifier = Modifier.clickable { onSelect(video.ref.id) },
                    )
                }
            }
        }
    }
}

@Composable
internal fun SavedVideo.title(): String =
    metadata.caption ?: stringResource(R.string.video_untitled, ref.id)
