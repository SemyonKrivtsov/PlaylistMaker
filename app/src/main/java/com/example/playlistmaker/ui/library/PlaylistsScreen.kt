package com.example.playlistmaker.ui.library

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.library.model.Playlist
import com.example.playlistmaker.ui.components.ArtworkImage
import com.example.playlistmaker.ui.components.PlaceholderMessage
import com.example.playlistmaker.ui.components.PrimaryPillButton
import com.example.playlistmaker.ui.components.trackCountText
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme
import java.io.File

@Composable
fun PlaylistsScreen(
    state: PlaylistsState,
    onNewPlaylistClick: () -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PrimaryPillButton(
            text = stringResource(id = R.string.new_playlist),
            onClick = onNewPlaylistClick,
            modifier = Modifier.padding(top = 24.dp),
        )

        when (state) {
            is PlaylistsState.Empty -> {
                PlaceholderMessage(
                    iconRes = R.drawable.ic_not_found_120,
                    message = stringResource(id = R.string.empty_playlists_msg),
                    modifier = Modifier.padding(top = 46.dp),
                )
            }

            is PlaylistsState.Content -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    items(
                        items = state.playlists,
                        key = { it.id },
                    ) { playlist ->
                        PlaylistGridItem(
                            playlist = playlist,
                            onClick = { onPlaylistClick(playlist) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistGridItem(
    playlist: Playlist,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlaylistMakerTheme.colors
    val tracksCountText = trackCountText(playlist.trackIds.size)
    val coverFile = remember(playlist.coverPath) {
        playlist.coverPath?.let { File(it) }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        ArtworkImage(
            model = coverFile,
            placeholderRes = R.drawable.ic_playlist_placeholder,
            contentDescription = stringResource(id = R.string.playlist_cover),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp)),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = playlist.title,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textFieldText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = tracksCountText,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textFieldText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PlaylistsScreenPreview() {
    PlaylistMakerTheme {
        PlaylistsScreen(
            state = PlaylistsState.Empty,
            onNewPlaylistClick = {},
            onPlaylistClick = {},
        )
    }
}
