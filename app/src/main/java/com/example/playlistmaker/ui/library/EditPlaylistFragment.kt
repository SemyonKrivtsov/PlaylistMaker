package com.example.playlistmaker.ui.library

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
import com.example.playlistmaker.ui.library.view_model.EditPlaylistViewModel
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class EditPlaylistFragment : Fragment() {

    private val args: EditPlaylistFragmentArgs by navArgs()

    private val viewModel: EditPlaylistViewModel by viewModel { parametersOf(args.playlistId) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        id = R.id.compose_view
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            PlaylistMakerTheme {
                PlaylistEditorScreen(
                    viewModel = viewModel,
                    screenTitleRes = R.string.edit,
                    actionButtonTextRes = R.string.save,
                    confirmExitOnUnsaved = false,
                    onNavigateBack = { findNavController().navigateUp() },
                )
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observePlaylistCreated().observe(viewLifecycleOwner) {
            findNavController().navigateUp()
        }

        viewModel.observeCreateError().observe(viewLifecycleOwner) {
            Toast.makeText(
                requireContext(),
                R.string.create_playlist_error,
                Toast.LENGTH_SHORT
            ).show()
        }

        viewModel.loadPlaylist()
    }
}
