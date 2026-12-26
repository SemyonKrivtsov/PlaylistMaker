package com.example.playlistmaker.ui.library.view_model

import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.library.PlaylistInteractor
import com.example.playlistmaker.domain.library.model.Playlist
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class EditPlaylistViewModel(
    private val playlistId: Long,
    playlistInteractor: PlaylistInteractor,
) : NewPlaylistViewModel(playlistInteractor) {

    private var loadJob: Job? = null
    private var editedPlaylist: Playlist? = null

    fun loadPlaylist() {
        if (loadJob != null) return
        loadJob = viewModelScope.launch {
            val playlist = playlistInteractor.getPlaylistById(playlistId).first() ?: return@launch
            editedPlaylist = playlist
            coverUriLiveData.value = playlist.coverPath
            onTitleChanged(playlist.title)
            onDescriptionChanged(playlist.description.orEmpty())
        }
    }

    override fun createPlaylist() {
        val playlist = editedPlaylist ?: return
        val name = title.trim()
        if (name.isEmpty() || isCreating) return
        isCreating = true

        viewModelScope.launch {
            try {
                playlistInteractor.updatePlaylist(
                    playlist.copy(
                        title = name,
                        description = description.trim().ifEmpty { null },
                        coverPath = coverUriLiveData.value,
                    )
                )
                playlistCreatedLiveData.setEvent(name)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                createErrorLiveData.setEvent(Unit)
            } finally {
                isCreating = false
            }
        }
    }
}
