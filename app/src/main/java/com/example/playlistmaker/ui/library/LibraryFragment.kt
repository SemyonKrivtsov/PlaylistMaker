package com.example.playlistmaker.ui.library

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.library.model.Playlist
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.ui.library.view_model.FavouriteTracksViewModel
import com.example.playlistmaker.ui.library.view_model.PlaylistsViewModel
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

class LibraryFragment : Fragment() {

    private val favouriteTracksViewModel by viewModel<FavouriteTracksViewModel>()
    private val playlistsViewModel by viewModel<PlaylistsViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        id = R.id.compose_view
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            PlaylistMakerTheme {
                LibraryScreen(
                    favouriteTracksViewModel = favouriteTracksViewModel,
                    playlistsViewModel = playlistsViewModel,
                    onTrackClick = ::onTrackClick,
                    onNewPlaylistClick = ::onNewPlaylistClick,
                    onPlaylistClick = ::onPlaylistClick,
                )
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        favouriteTracksViewModel.loadFavouriteTracks()
        playlistsViewModel.loadPlaylists()
    }

    private fun onTrackClick(track: Track) {
        if (favouriteTracksViewModel.clickDebounce()) {
            findNavController().navigate(
                LibraryFragmentDirections.actionLibraryFragmentToPlayerFragment(track)
            )
        }
    }

    private fun onNewPlaylistClick() {
        findNavController().navigate(
            LibraryFragmentDirections.actionLibraryFragmentToNewPlaylistFragment()
        )
    }

    private fun onPlaylistClick(playlist: Playlist) {
        findNavController().navigate(
            LibraryFragmentDirections.actionLibraryFragmentToPlaylistFragment(playlist.id)
        )
    }
}
