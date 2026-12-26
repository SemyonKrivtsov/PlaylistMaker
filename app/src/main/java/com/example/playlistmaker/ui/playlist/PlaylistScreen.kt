package com.example.playlistmaker.ui.playlist

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.library.model.Playlist
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.ui.components.AppTopBar
import com.example.playlistmaker.ui.components.ArtworkImage
import com.example.playlistmaker.ui.components.BottomSheetDragHandle
import com.example.playlistmaker.ui.components.PlaylistRowItem
import com.example.playlistmaker.ui.components.TrackListItem
import com.example.playlistmaker.ui.components.trackCountText
import com.example.playlistmaker.ui.playlist.view_model.PlaylistViewModel
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme
import java.io.File

@Composable
fun PlaylistScreen(
    viewModel: PlaylistViewModel,
    onNavigateBack: () -> Unit,
    onTrackClick: (Track) -> Unit,
    onEditClick: () -> Unit,
) {
    val state by viewModel.observeState().observeAsState()

    PlaylistScreenContent(
        state = state,
        onNavigateBack = onNavigateBack,
        onShareClick = viewModel::onShareClicked,
        onTrackClick = onTrackClick,
        onDeleteTrack = viewModel::deleteTrack,
        onEditClick = onEditClick,
        onDeletePlaylist = viewModel::deletePlaylist,
    )
}

@Composable
fun PlaylistScreenContent(
    state: PlaylistScreenState?,
    onNavigateBack: () -> Unit,
    onShareClick: () -> Unit,
    onTrackClick: (Track) -> Unit,
    onDeleteTrack: (Track) -> Unit,
    onEditClick: () -> Unit,
    onDeletePlaylist: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state == null) {
        PlaylistLoadingPlaceholder(
            onNavigateBack = onNavigateBack,
            modifier = modifier,
        )
        return
    }

    var isMenuSheetVisible by rememberSaveable { mutableStateOf(false) }
    var trackPendingDelete by rememberSaveable { mutableStateOf<Track?>(null) }
    var showDeletePlaylistDialog by rememberSaveable { mutableStateOf(false) }

    PlaylistDetailsScaffold(
        state = state,
        onNavigateBack = onNavigateBack,
        onShareClick = onShareClick,
        onMenuClick = { isMenuSheetVisible = true },
        onTrackClick = onTrackClick,
        onTrackLongClick = { trackPendingDelete = it },
        modifier = modifier,
    )

    if (isMenuSheetVisible) {
        PlaylistMenuBottomSheet(
            playlist = state.playlist,
            tracksCount = state.tracks.size,
            onDismiss = { isMenuSheetVisible = false },
            onShareClick = {
                isMenuSheetVisible = false
                onShareClick()
            },
            onEditClick = {
                isMenuSheetVisible = false
                onEditClick()
            },
            onDeleteClick = {
                isMenuSheetVisible = false
                showDeletePlaylistDialog = true
            },
        )
    }

    PlaylistDialogs(
        playlistTitle = state.playlist.title,
        trackPendingDelete = trackPendingDelete,
        showDeletePlaylistDialog = showDeletePlaylistDialog,
        onDismissDeleteTrack = { trackPendingDelete = null },
        onConfirmDeleteTrack = { track ->
            trackPendingDelete = null
            onDeleteTrack(track)
        },
        onDismissDeletePlaylist = { showDeletePlaylistDialog = false },
        onConfirmDeletePlaylist = {
            showDeletePlaylistDialog = false
            onDeletePlaylist()
        },
    )
}

@Composable
private fun PlaylistLoadingPlaceholder(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlaylistMakerTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.playlistScreenBackground),
    ) {
        AppTopBar(
            onNavigateBack = onNavigateBack,
            backgroundColor = Color.Transparent,
            contentColor = colors.playlistScreenText,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaylistDetailsScaffold(
    state: PlaylistScreenState,
    onNavigateBack: () -> Unit,
    onShareClick: () -> Unit,
    onMenuClick: () -> Unit,
    onTrackClick: (Track) -> Unit,
    onTrackLongClick: (Track) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlaylistMakerTheme.colors
    val density = LocalDensity.current
    val windowSize = LocalWindowInfo.current.containerSize

    var containerWidthPx by remember { mutableIntStateOf(0) }
    var containerHeightPx by remember { mutableIntStateOf(0) }
    var headerHeightPx by remember { mutableIntStateOf(0) }

    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberStandardBottomSheetState(
            initialValue = SheetValue.PartiallyExpanded,
            skipHiddenState = true,
        ),
    )

    val playlist = state.playlist
    val hasDescription = !playlist.description.isNullOrBlank()
    val infoText = playlistInfoText(
        durationMinutes = state.durationMinutes,
        tracksCount = state.tracks.size,
    )
    val coverFile = remember(playlist.coverPath) {
        playlist.coverPath?.let { File(it) }
    }

    val containerWidth = with(density) {
        (if (containerWidthPx > 0) containerWidthPx else windowSize.width).toDp()
    }
    val containerHeight = with(density) {
        (if (containerHeightPx > 0) containerHeightPx else windowSize.height).toDp()
    }
    val measuredHeaderHeight = if (headerHeightPx > 0) {
        with(density) { headerHeightPx.toDp() }
    } else {
        containerWidth + if (hasDescription) 172.dp else 140.dp
    }
    val sheetPeekHeight = (containerHeight - measuredHeaderHeight - 24.dp).coerceAtLeast(96.dp)
    val sheetContentHeight = (containerHeight - 16.dp).coerceAtLeast(sheetPeekHeight)

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { size ->
                containerWidthPx = size.width
                containerHeightPx = size.height
            },
    ) {
        BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetPeekHeight = sheetPeekHeight,
            sheetShape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            sheetContainerColor = colors.background,
            sheetDragHandle = { BottomSheetDragHandle() },
            containerColor = colors.playlistScreenBackground,
            sheetContent = {
                PlaylistTracksSheetContent(
                    tracks = state.tracks,
                    onTrackClick = onTrackClick,
                    onTrackLongClick = onTrackLongClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(sheetContentHeight),
                )
            },
        ) {
            PlaylistHeader(
                playlist = playlist,
                coverFile = coverFile,
                infoText = infoText,
                onNavigateBack = onNavigateBack,
                onShareClick = onShareClick,
                onMenuClick = onMenuClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { headerHeightPx = it.height },
            )
        }
    }
}

@Composable
private fun playlistInfoText(
    durationMinutes: Int,
    tracksCount: Int,
): String {
    val trackCountText = trackCountText(tracksCount)
    val minutesText = pluralStringResource(
        id = R.plurals.minutes_count,
        count = durationMinutes,
        durationMinutes,
    )
    return stringResource(id = R.string.playlist_info, minutesText, trackCountText)
}

@Composable
private fun PlaylistDialogs(
    playlistTitle: String,
    trackPendingDelete: Track?,
    showDeletePlaylistDialog: Boolean,
    onDismissDeleteTrack: () -> Unit,
    onConfirmDeleteTrack: (Track) -> Unit,
    onDismissDeletePlaylist: () -> Unit,
    onConfirmDeletePlaylist: () -> Unit,
) {
    if (trackPendingDelete != null) {
        PlaylistConfirmDialog(
            text = stringResource(id = R.string.dialog_delete_track),
            onDismiss = onDismissDeleteTrack,
            onConfirm = { onConfirmDeleteTrack(trackPendingDelete) },
        )
    }

    if (showDeletePlaylistDialog) {
        PlaylistConfirmDialog(
            text = stringResource(id = R.string.dialog_delete_playlist, playlistTitle),
            onDismiss = onDismissDeletePlaylist,
            onConfirm = onConfirmDeletePlaylist,
        )
    }
}

@Composable
private fun PlaylistHeader(
    playlist: Playlist,
    coverFile: File?,
    infoText: String,
    onNavigateBack: () -> Unit,
    onShareClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        PlaylistCoverWithTopBar(
            coverFile = coverFile,
            onNavigateBack = onNavigateBack,
        )
        PlaylistInfoSection(
            title = playlist.title,
            description = playlist.description,
            infoText = infoText,
            onShareClick = onShareClick,
            onMenuClick = onMenuClick,
        )
    }
}

@Composable
private fun PlaylistCoverWithTopBar(
    coverFile: File?,
    onNavigateBack: () -> Unit,
) {
    val colors = PlaylistMakerTheme.colors

    Box(modifier = Modifier.fillMaxWidth()) {
        ArtworkImage(
            model = coverFile,
            placeholderRes = R.drawable.ic_playlist_placeholder,
            contentDescription = stringResource(id = R.string.playlist_cover),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
        )
        AppTopBar(
            onNavigateBack = onNavigateBack,
            backgroundColor = Color.Transparent,
            contentColor = colors.playlistScreenText,
        )
    }
}

@Composable
private fun PlaylistInfoSection(
    title: String,
    description: String?,
    infoText: String,
    onShareClick: () -> Unit,
    onMenuClick: () -> Unit,
) {
    val colors = PlaylistMakerTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.playlistScreenText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 24.dp),
        )

        if (!description.isNullOrBlank()) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                color = colors.playlistScreenText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        Text(
            text = infoText,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
            color = colors.playlistScreenText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp),
        )

        Row(
            modifier = Modifier.padding(top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_share_24),
                contentDescription = stringResource(id = R.string.share),
                tint = colors.playlistScreenText,
                modifier = Modifier.clickable(
                    role = Role.Button,
                    onClick = onShareClick,
                ),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Icon(
                painter = painterResource(id = R.drawable.ic_more_24),
                contentDescription = stringResource(id = R.string.playlist_menu),
                tint = colors.playlistScreenText,
                modifier = Modifier.clickable(
                    role = Role.Button,
                    onClick = onMenuClick,
                ),
            )
        }
    }
}

@Composable
private fun PlaylistTracksSheetContent(
    tracks: List<Track>,
    onTrackClick: (Track) -> Unit,
    onTrackLongClick: (Track) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlaylistMakerTheme.colors

    Column(modifier = modifier) {
        if (tracks.isEmpty()) {
            Text(
                text = stringResource(id = R.string.playlist_empty),
                style = MaterialTheme.typography.titleMedium,
                color = colors.messageText,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, start = 16.dp, end = 16.dp),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 12.dp),
            ) {
                items(
                    items = tracks,
                    key = { it.trackId },
                ) { track ->
                    TrackListItem(
                        track = track,
                        onClick = { onTrackClick(track) },
                        onLongClick = { onTrackLongClick(track) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaylistMenuBottomSheet(
    playlist: Playlist,
    tracksCount: Int,
    onDismiss: () -> Unit,
    onShareClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val colors = PlaylistMakerTheme.colors
    val menuSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = menuSheetState,
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
        containerColor = colors.background,
        scrimColor = colors.bottomSheetOverlay,
        dragHandle = { BottomSheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
        ) {
            PlaylistRowItem(
                playlist = playlist,
                tracksCountOverride = tracksCount,
                modifier = Modifier.padding(top = 12.dp),
            )

            Spacer(modifier = Modifier.height(8.dp))

            PlaylistMenuAction(
                text = stringResource(id = R.string.share),
                onClick = onShareClick,
            )
            PlaylistMenuAction(
                text = stringResource(id = R.string.edit_info),
                onClick = onEditClick,
            )
            PlaylistMenuAction(
                text = stringResource(id = R.string.delete_playlist),
                onClick = onDeleteClick,
            )
        }
    }
}

@Composable
private fun PlaylistConfirmDialog(
    text: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val colors = PlaylistMakerTheme.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textFieldText,
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(id = R.string.no),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.accentBlue,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(id = R.string.yes),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.accentBlue,
                )
            }
        },
    )
}

@Composable
private fun PlaylistMenuAction(
    text: String,
    onClick: () -> Unit,
) {
    val colors = PlaylistMakerTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(61.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onBackground,
        )
    }
}

@Preview(showBackground = true, locale = "ru")
@Preview(showBackground = true, locale = "ru", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PlaylistScreenPreview() {
    PlaylistMakerTheme {
        PlaylistScreenContent(
            state = PlaylistScreenState(
                playlist = Playlist(
                    id = 1L,
                    title = "Best songs 2021",
                    description = "Любимые треки",
                    coverPath = null,
                    trackIds = emptyList(),
                ),
                tracks = emptyList(),
                durationMinutes = 0,
            ),
            onNavigateBack = {},
            onShareClick = {},
            onTrackClick = {},
            onDeleteTrack = {},
            onEditClick = {},
            onDeletePlaylist = {},
        )
    }
}
