package com.example.playlistmaker.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.library.model.Playlist
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme
import java.io.File

@Composable
fun PlaylistRowItem(
    playlist: Playlist,
    modifier: Modifier = Modifier,
    tracksCountOverride: Int? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = PlaylistMakerTheme.colors
    val count = tracksCountOverride ?: playlist.trackIds.size
    val tracksCountText = trackCountText(count)
    val coverFile = remember(playlist.coverPath) {
        playlist.coverPath?.let { File(it) }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ArtworkImage(
            model = coverFile,
            placeholderRes = R.drawable.ic_track_placeholder,
            contentDescription = stringResource(id = R.string.playlist_cover),
            modifier = Modifier
                .size(45.dp)
                .clip(RoundedCornerShape(2.dp)),
        )

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = playlist.title,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = tracksCountText,
                style = MaterialTheme.typography.labelSmall,
                color = colors.playlistRowSubtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
