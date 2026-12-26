package com.example.playlistmaker.ui.search

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.ui.components.AppTopBar
import com.example.playlistmaker.ui.components.PlaceholderMessage
import com.example.playlistmaker.ui.components.PrimaryPillButton
import com.example.playlistmaker.ui.components.TrackListItem
import com.example.playlistmaker.ui.search.view_model.SearchViewModel
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onTrackClick: (Track) -> Unit,
) {
    val state by viewModel.observeState().observeAsState(SearchState.Empty)
    val query by viewModel.observeQuery().observeAsState("")

    SearchScreenContent(
        query = query,
        state = state,
        onQueryChange = viewModel::onQueryChanged,
        onClearClick = viewModel::onClearClicked,
        onSearchFocused = viewModel::onSearchFocused,
        onSearchAction = viewModel::searchImmediately,
        onRefreshClick = viewModel::searchImmediately,
        onClearHistoryClick = viewModel::clearHistory,
        onTrackClick = onTrackClick,
    )
}

@Composable
fun SearchScreenContent(
    query: String,
    state: SearchState,
    onQueryChange: (String) -> Unit,
    onClearClick: () -> Unit,
    onSearchFocused: () -> Unit,
    onSearchAction: () -> Unit,
    onRefreshClick: () -> Unit,
    onClearHistoryClick: () -> Unit,
    onTrackClick: (Track) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlaylistMakerTheme.colors
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        AppTopBar(title = stringResource(id = R.string.search))

        SearchInputField(
            query = query,
            onQueryChange = onQueryChange,
            onClearClick = {
                keyboardController?.hide()
                onClearClick()
            },
            onFocused = onSearchFocused,
            onDone = {
                keyboardController?.hide()
                onSearchAction()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        )

        when (state) {
            is SearchState.Empty -> Unit

            is SearchState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 140.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(44.dp),
                        color = colors.accentBlue,
                    )
                }
            }

            is SearchState.Content -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 24.dp),
                ) {
                    itemsIndexed(
                        items = state.tracks,
                        key = { index, track -> "${track.trackId}_$index" },
                    ) { _, track ->
                        TrackListItem(
                            track = track,
                            onClick = { onTrackClick(track) },
                        )
                    }
                }
            }

            is SearchState.History -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(id = R.string.you_search),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.messageText,
                        modifier = Modifier.padding(top = 42.dp, bottom = 20.dp),
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                    ) {
                        items(
                            items = state.tracks,
                            key = { it.trackId },
                        ) { track ->
                            TrackListItem(
                                track = track,
                                onClick = { onTrackClick(track) },
                            )
                        }
                    }
                    PrimaryPillButton(
                        text = stringResource(id = R.string.clear_history),
                        onClick = onClearHistoryClick,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                }
            }

            is SearchState.NothingFound -> {
                PlaceholderMessage(
                    iconRes = R.drawable.ic_not_found_120,
                    message = stringResource(id = R.string.not_found_tracks_msg),
                    modifier = Modifier.padding(top = 102.dp),
                )
            }

            is SearchState.ConnectionError -> {
                PlaceholderMessage(
                    iconRes = R.drawable.ic_network_failed_120,
                    message = stringResource(id = R.string.network_failed_msg),
                    actionText = stringResource(id = R.string.refresh),
                    onActionClick = onRefreshClick,
                    modifier = Modifier.padding(top = 102.dp),
                )
            }
        }
    }
}

@Composable
private fun SearchInputField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClearClick: () -> Unit,
    onFocused: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlaylistMakerTheme.colors

    Row(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(colors.searchBackground)
            .padding(start = 12.dp, end = if (query.isEmpty()) 12.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_search_16),
            contentDescription = null,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.search),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.searchHint,
                    maxLines = 1,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.searchText),
                cursorBrush = SolidColor(colors.accentBlue),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onDone() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focusState ->
                        if (focusState.isFocused) {
                            onFocused()
                        }
                    },
            )
        }
        if (query.isNotEmpty()) {
            Image(
                painter = painterResource(id = R.drawable.ic_clear_36),
                contentDescription = stringResource(id = R.string.clear_search),
                modifier = Modifier.clickable(
                    role = Role.Button,
                    onClick = onClearClick,
                ),
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SearchScreenPreview() {
    PlaylistMakerTheme {
        SearchScreenContent(
            query = "",
            state = SearchState.ConnectionError,
            onQueryChange = {},
            onClearClick = {},
            onSearchFocused = {},
            onSearchAction = {},
            onRefreshClick = {},
            onClearHistoryClick = {},
            onTrackClick = {},
        )
    }
}
