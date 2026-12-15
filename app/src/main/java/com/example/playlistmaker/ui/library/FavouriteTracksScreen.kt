package com.example.playlistmaker.ui.library

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.ui.components.PlaceholderMessage
import com.example.playlistmaker.ui.components.TrackListItem
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme

@Composable
fun FavouriteTracksScreen(
    state: FavouriteTracksState,
    onTrackClick: (Track) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        is FavouriteTracksState.Empty -> {
            Box(modifier = modifier.fillMaxSize()) {
                PlaceholderMessage(
                    iconRes = R.drawable.ic_not_found_120,
                    message = stringResource(id = R.string.empty_favourites_msg),
                    modifier = Modifier.padding(top = 106.dp),
                )
            }
        }

        is FavouriteTracksState.Content -> {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(top = 16.dp),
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
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FavouriteTracksScreenPreview() {
    PlaylistMakerTheme {
        FavouriteTracksScreen(
            state = FavouriteTracksState.Empty,
            onTrackClick = {},
        )
    }
}
