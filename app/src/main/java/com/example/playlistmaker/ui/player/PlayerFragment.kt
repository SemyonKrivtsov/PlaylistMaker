package com.example.playlistmaker.ui.player

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.ui.player.service.MusicService
import com.example.playlistmaker.ui.player.view_model.PlayerViewModel
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class PlayerFragment : Fragment() {

    private val args: PlayerFragmentArgs by navArgs()
    private val track: Track get() = args.track
    private val viewModel by viewModel<PlayerViewModel> {
        parametersOf(track)
    }

    private val isPlaylistsSheetVisible = MutableStateFlow(false)

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val activityLifecycleObserver = LifecycleEventObserver { _, event ->
        when (event) {
            Lifecycle.Event.ON_START -> viewModel.onUiStarted()
            Lifecycle.Event.ON_STOP -> {
                val activity = requireActivity()
                if (!activity.isChangingConfigurations && !activity.isFinishing) {
                    viewModel.onUiStopped()
                }
            }

            else -> Unit
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null && !hasNotificationPermission()) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (!viewModel.isServiceBound) {
            bindMusicService()
        }
        requireActivity().lifecycle.addObserver(activityLifecycleObserver)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        id = R.id.compose_view
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            PlaylistMakerTheme {
                PlayerScreen(
                    track = track,
                    viewModel = viewModel,
                    isPlaylistsSheetVisibleFlow = isPlaylistsSheetVisible,
                    onPlaylistsSheetVisibilityChange = { isPlaylistsSheetVisible.value = it },
                    onNavigateBack = { findNavController().navigateUp() },
                    onNewPlaylistClick = {
                        findNavController().navigate(
                            PlayerFragmentDirections.actionPlayerFragmentToNewPlaylistFragment()
                        )
                    },
                )
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeAddTrackResult().observe(viewLifecycleOwner) { result ->
            renderAddTrackResult(result)
        }

        viewModel.onViewCreated()
    }

    override fun onDestroy() {
        requireActivity().lifecycle.removeObserver(activityLifecycleObserver)

        if (!requireActivity().isChangingConfigurations) {
            unbindMusicService()
        }
        super.onDestroy()
    }

    private fun bindMusicService() {
        val intent = Intent(requireContext(), MusicService::class.java).apply {
            putExtra(MusicService.EXTRA_TRACK_URL, track.previewUrl)
            putExtra(MusicService.EXTRA_ARTIST_NAME, track.artistName)
            putExtra(MusicService.EXTRA_TRACK_NAME, track.trackName)
        }

        viewModel.isServiceBound = requireContext().applicationContext.bindService(
            intent,
            viewModel.serviceConnection,
            Context.BIND_AUTO_CREATE
        )
    }

    private fun unbindMusicService() {
        if (!viewModel.isServiceBound) return
        requireContext().applicationContext.unbindService(viewModel.serviceConnection)
        viewModel.isServiceBound = false
    }

    private fun hasNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

    private fun renderAddTrackResult(result: AddTrackResult) {
        val message = when (result) {
            is AddTrackResult.Added -> {
                isPlaylistsSheetVisible.value = false
                getString(R.string.added_to_playlist, result.playlistTitle)
            }

            is AddTrackResult.AlreadyAdded ->
                getString(R.string.already_in_playlist, result.playlistTitle)
        }
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}
