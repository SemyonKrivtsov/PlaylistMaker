package com.example.playlistmaker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

private val LightMaterialColorScheme = lightColorScheme(
    primary = YpBlue,
    onPrimary = YpWhite,
    background = YpWhite,
    onBackground = YpDarkBlack,
    surface = YpWhite,
    onSurface = YpBlack,
    surfaceVariant = YpLightGray,
    onSurfaceVariant = YpGray,
)

private val DarkMaterialColorScheme = darkColorScheme(
    primary = YpBlue,
    onPrimary = YpWhite,
    background = YpBlack,
    onBackground = YpWhite,
    surface = YpBlack,
    onSurface = YpWhite,
    surfaceVariant = YpRoundButtonDark,
    onSurfaceVariant = YpGray,
)

object PlaylistMakerTheme {
    val colors: PlaylistMakerColors
        @Composable
        @ReadOnlyComposable
        get() = LocalPlaylistMakerColors.current
}

@Composable
fun PlaylistMakerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val customColors = if (darkTheme) DarkPlaylistMakerColors else LightPlaylistMakerColors
    val materialColors = if (darkTheme) DarkMaterialColorScheme else LightMaterialColorScheme

    CompositionLocalProvider(LocalPlaylistMakerColors provides customColors) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = PlaylistMakerTypography,
            content = content,
        )
    }
}
