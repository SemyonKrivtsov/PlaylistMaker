package com.example.playlistmaker.ui.player

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.annotation.DrawableRes
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.library.model.Playlist
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.ui.components.AppTopBar
import com.example.playlistmaker.ui.components.ArtworkImage
import com.example.playlistmaker.ui.components.BottomSheetDragHandle
import com.example.playlistmaker.ui.components.PlaylistRowItem
import com.example.playlistmaker.ui.components.PrimaryPillButton
import com.example.playlistmaker.ui.player.view_model.PlayerViewModel
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme
import com.example.playlistmaker.ui.theme.YpWhite
import com.example.playlistmaker.utils.TimeFormatter
import kotlinx.coroutines.flow.StateFlow

@Composable
fun PlayerScreen(
    track: Track,
    viewModel: PlayerViewModel,
    isPlaylistsSheetVisibleFlow: StateFlow<Boolean>,
    onPlaylistsSheetVisibilityChange: (Boolean) -> Unit,
    onNavigateBack: () -> Unit,
    onNewPlaylistClick: () -> Unit,
) {
    val playerState by viewModel.observePlayerState().observeAsState(PlayerState.Default)
    val isFavourite by viewModel.observeFavourite().observeAsState(false)
    val playlists by viewModel.observePlaylists().observeAsState(emptyList())
    val isPlaylistsSheetVisible by isPlaylistsSheetVisibleFlow.collectAsState()

    PlayerScreenContent(
        track = track,
        playerState = playerState,
        isFavourite = isFavourite,
        playlists = playlists,
        isPlaylistsSheetVisible = isPlaylistsSheetVisible,
        onNavigateBack = onNavigateBack,
        onPlayPauseClick = viewModel::onPlayButtonClicked,
        onFavouriteClick = viewModel::onFavouriteClicked,
        onOpenPlaylistsSheet = { onPlaylistsSheetVisibilityChange(true) },
        onDismissPlaylistsSheet = { onPlaylistsSheetVisibilityChange(false) },
        onPlaylistClick = viewModel::onPlaylistClicked,
        onNewPlaylistClick = {
            onPlaylistsSheetVisibilityChange(false)
            onNewPlaylistClick()
        },
    )
}

@Composable
fun PlayerScreenContent(
    track: Track,
    playerState: PlayerState,
    isFavourite: Boolean,
    playlists: List<Playlist>,
    isPlaylistsSheetVisible: Boolean,
    onNavigateBack: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onFavouriteClick: () -> Unit,
    onOpenPlaylistsSheet: () -> Unit,
    onDismissPlaylistsSheet: () -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    onNewPlaylistClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlaylistMakerTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        AppTopBar(onNavigateBack = onNavigateBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            PlayerTrackHeader(track = track)

            PlayerControls(
                playerState = playerState,
                isFavourite = isFavourite,
                onOpenPlaylistsSheet = onOpenPlaylistsSheet,
                onPlayPauseClick = onPlayPauseClick,
                onFavouriteClick = onFavouriteClick,
            )

            PlayerTrackMetadata(track = track)
        }
    }

    if (isPlaylistsSheetVisible) {
        AddToPlaylistBottomSheet(
            playlists = playlists,
            onDismiss = onDismissPlaylistsSheet,
            onPlaylistClick = onPlaylistClick,
            onNewPlaylistClick = onNewPlaylistClick,
        )
    }
}

@Composable
private fun PlayerTrackHeader(
    track: Track,
) {
    val colors = PlaylistMakerTheme.colors
    val coverArtwork = remember(track.artworkUrl100) {
        track.getCoverArtwork()
    }

    ArtworkImage(
        model = coverArtwork,
        placeholderRes = R.drawable.ic_track_placeholder,
        contentDescription = track.trackName,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, top = 26.dp, end = 24.dp)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp)),
    )

    Text(
        text = track.trackName,
        style = MaterialTheme.typography.titleLarge,
        color = colors.textPrimary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, top = 24.dp, end = 24.dp),
    )

    Text(
        text = track.artistName,
        style = MaterialTheme.typography.labelLarge,
        color = colors.textPrimary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, top = 12.dp, end = 24.dp),
    )
}

@Composable
private fun PlayerControls(
    playerState: PlayerState,
    isFavourite: Boolean,
    onOpenPlaylistsSheet: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onFavouriteClick: () -> Unit,
) {
    val colors = PlaylistMakerTheme.colors
    val isPlaying = playerState is PlayerState.Playing
    val isPlayEnabled = playerState !is PlayerState.Default
    val favouriteDescription = stringResource(
        id = if (isFavourite) R.string.remove_from_favourites else R.string.add_to_favourites,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, top = 30.dp, end = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayerCircleActionButton(
            iconRes = R.drawable.ic_add_favourite_23,
            iconTint = YpWhite,
            contentDescription = stringResource(id = R.string.add_to_playlist_title),
            onClick = onOpenPlaylistsSheet,
        )

        Image(
            painter = painterResource(
                id = if (isPlaying) R.drawable.ic_pause_100 else R.drawable.ic_play_100,
            ),
            contentDescription = stringResource(
                id = if (isPlaying) R.string.playback_pause else R.string.playback_play,
            ),
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .clickable(
                    enabled = isPlayEnabled,
                    role = Role.Button,
                    onClick = onPlayPauseClick,
                ),
        )

        PlayerCircleActionButton(
            iconRes = if (isFavourite) R.drawable.ic_like_filled_25 else R.drawable.ic_like_25,
            iconTint = if (isFavourite) colors.likeActive else YpWhite,
            contentDescription = favouriteDescription,
            onClick = onFavouriteClick,
        )
    }

    Text(
        text = playerState.progress,
        style = MaterialTheme.typography.labelLarge,
        color = colors.textPrimary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
    )
}

@Composable
private fun PlayerCircleActionButton(
    @DrawableRes iconRes: Int,
    iconTint: Color,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlaylistMakerTheme.colors

    Box(
        modifier = modifier
            .size(51.dp)
            .clip(CircleShape)
            .background(colors.roundButtonBackground)
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = iconTint,
        )
    }
}

@Composable
private fun PlayerTrackMetadata(
    track: Track,
) {
    val formattedDuration = remember(track.trackTimeMillis) {
        TimeFormatter.formatMillis(track.trackTimeMillis)
    }
    val releaseYear = remember(track.releaseDate) {
        track.releaseDate?.take(4).orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 30.dp, end = 16.dp, bottom = 28.dp),
    ) {
        TrackInfoRow(
            label = stringResource(id = R.string.duration),
            value = formattedDuration,
        )
        if (!track.collectionName.isNullOrEmpty()) {
            TrackInfoRow(
                label = stringResource(id = R.string.album_label),
                value = track.collectionName,
            )
        }
        if (releaseYear.isNotEmpty()) {
            TrackInfoRow(
                label = stringResource(id = R.string.year_label),
                value = releaseYear,
            )
        }
        TrackInfoRow(
            label = stringResource(id = R.string.genre_label),
            value = track.primaryGenreName,
        )
        TrackInfoRow(
            label = stringResource(id = R.string.country_label),
            value = track.country,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddToPlaylistBottomSheet(
    playlists: List<Playlist>,
    onDismiss: () -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    onNewPlaylistClick: () -> Unit,
) {
    val colors = PlaylistMakerTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        containerColor = colors.background,
        scrimColor = colors.bottomSheetOverlay,
        dragHandle = { BottomSheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(id = R.string.add_to_playlist_title),
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 15.dp),
            )

            PrimaryPillButton(
                text = stringResource(id = R.string.new_playlist),
                onClick = onNewPlaylistClick,
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(
                    items = playlists,
                    key = { it.id },
                ) { playlist ->
                    PlaylistRowItem(
                        playlist = playlist,
                        onClick = { onPlaylistClick(playlist) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackInfoRow(
    label: String,
    value: String,
) {
    val colors = PlaylistMakerTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 9.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp),
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PlayerScreenPreview() {
    PlaylistMakerTheme {
        PlayerScreenContent(
            track = Track(
                trackId = 1L,
                trackName = "Yesterday (Remastered 2009)",
                artistName = "The Beatles",
                trackTimeMillis = 175000L,
                artworkUrl100 = "",
                collectionName = "Help! (Remastered)",
                releaseDate = "1965-08-06",
                primaryGenreName = "Rock",
                country = "Великобритания",
                previewUrl = null,
            ),
            playerState = PlayerState.Prepared,
            isFavourite = true,
            playlists = emptyList(),
            isPlaylistsSheetVisible = false,
            onNavigateBack = {},
            onPlayPauseClick = {},
            onFavouriteClick = {},
            onOpenPlaylistsSheet = {},
            onDismissPlaylistsSheet = {},
            onPlaylistClick = {},
            onNewPlaylistClick = {},
        )
    }
}
