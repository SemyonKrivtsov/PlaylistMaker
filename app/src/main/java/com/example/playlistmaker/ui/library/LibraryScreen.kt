package com.example.playlistmaker.ui.library

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.library.model.Playlist
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.ui.components.AppTopBar
import com.example.playlistmaker.ui.library.view_model.FavouriteTracksViewModel
import com.example.playlistmaker.ui.library.view_model.PlaylistsViewModel
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme
import kotlinx.coroutines.launch

@Composable
fun LibraryScreen(
    favouriteTracksViewModel: FavouriteTracksViewModel,
    playlistsViewModel: PlaylistsViewModel,
    onTrackClick: (Track) -> Unit,
    onNewPlaylistClick: () -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
) {
    val favouritesState by favouriteTracksViewModel
        .observeState()
        .observeAsState(FavouriteTracksState.Empty)
    val playlistsState by playlistsViewModel
        .observeState()
        .observeAsState(PlaylistsState.Empty)

    LibraryScreenContent(
        favouritesState = favouritesState,
        playlistsState = playlistsState,
        onTrackClick = onTrackClick,
        onNewPlaylistClick = onNewPlaylistClick,
        onPlaylistClick = onPlaylistClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreenContent(
    favouritesState: FavouriteTracksState,
    playlistsState: PlaylistsState,
    onTrackClick: (Track) -> Unit,
    onNewPlaylistClick: () -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlaylistMakerTheme.colors
    val favouriteTracksTitle = stringResource(id = R.string.favourite_tracks)
    val playlistsTitle = stringResource(id = R.string.playlists)
    val tabs = remember(favouriteTracksTitle, playlistsTitle) {
        listOf(favouriteTracksTitle, playlistsTitle)
    }
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        AppTopBar(title = stringResource(id = R.string.library))

        SecondaryTabRow(
            selectedTabIndex = pagerState.currentPage,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            containerColor = colors.background,
            contentColor = colors.backButtonTint,
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(
                        selectedTabIndex = pagerState.currentPage,
                        matchContentSize = false,
                    ),
                    height = 2.dp,
                    color = colors.backButtonTint,
                )
            },
            divider = {},
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.backButtonTint,
                            maxLines = 1,
                        )
                    },
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) { page ->
            when (page) {
                0 -> FavouriteTracksScreen(
                    state = favouritesState,
                    onTrackClick = onTrackClick,
                )

                else -> PlaylistsScreen(
                    state = playlistsState,
                    onNewPlaylistClick = onNewPlaylistClick,
                    onPlaylistClick = onPlaylistClick,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LibraryScreenPreview() {
    PlaylistMakerTheme {
        LibraryScreenContent(
            favouritesState = FavouriteTracksState.Empty,
            playlistsState = PlaylistsState.Empty,
            onTrackClick = {},
            onNewPlaylistClick = {},
            onPlaylistClick = {},
        )
    }
}
