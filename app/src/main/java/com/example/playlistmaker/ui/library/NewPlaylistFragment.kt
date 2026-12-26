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
import com.example.playlistmaker.R
import com.example.playlistmaker.ui.library.view_model.NewPlaylistViewModel
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

class NewPlaylistFragment : Fragment() {

    private val viewModel: NewPlaylistViewModel by viewModel()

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
                    screenTitleRes = R.string.new_playlist,
                    actionButtonTextRes = R.string.create,
                    confirmExitOnUnsaved = true,
                    onNavigateBack = { findNavController().navigateUp() },
                )
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observePlaylistCreated().observe(viewLifecycleOwner) { name ->
            Toast.makeText(
                requireContext(),
                getString(R.string.dialog_created, name),
                Toast.LENGTH_SHORT
            ).show()
            findNavController().navigateUp()
        }

        viewModel.observeCreateError().observe(viewLifecycleOwner) {
            Toast.makeText(
                requireContext(),
                R.string.create_playlist_error,
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
