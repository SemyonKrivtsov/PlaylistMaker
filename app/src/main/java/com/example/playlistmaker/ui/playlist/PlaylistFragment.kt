package com.example.playlistmaker.ui.playlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.ui.playlist.view_model.PlaylistViewModel
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class PlaylistFragment : Fragment() {

    private val args: PlaylistFragmentArgs by navArgs()
    private val viewModel by viewModel<PlaylistViewModel> { parametersOf(args.playlistId) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        id = R.id.compose_view
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            PlaylistMakerTheme {
                PlaylistScreen(
                    viewModel = viewModel,
                    onNavigateBack = { findNavController().navigateUp() },
                    onTrackClick = ::onTrackClick,
                    onEditClick = {
                        findNavController().navigate(
                            PlaylistFragmentDirections
                                .actionPlaylistFragmentToEditPlaylistFragment(args.playlistId)
                        )
                    },
                )
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.loadPlaylist()

        viewModel.observeNothingToShare().observe(viewLifecycleOwner) {
            Toast.makeText(
                requireContext(),
                R.string.playlist_nothing_to_share,
                Toast.LENGTH_SHORT
            ).show()
        }

        viewModel.observePlaylistDeleted().observe(viewLifecycleOwner) {
            findNavController().navigateUp()
        }
    }

    private fun onTrackClick(track: Track) {
        if (viewModel.clickDebounce()) {
            findNavController().navigate(
                PlaylistFragmentDirections.actionPlaylistFragmentToPlayerFragment(track)
            )
        }
    }
}
