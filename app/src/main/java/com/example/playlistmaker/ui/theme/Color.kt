package com.example.playlistmaker.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val YpBlack = Color(0xFF1A1B22)
val YpDarkBlack = Color(0xFF000000)
val YpWhite = Color(0xFFFFFFFF)
val YpBlue = Color(0xFF3772E7)
val YpBlueLight = Color(0xFF9FBBF3)
val YpGreen = Color(0xFF00D6C3)
val YpGreenLight = Color(0xFF76EAE0)
val YpGray = Color(0xFFAEAFB4)
val YpLightGray = Color(0xFFE6E8EB)
val YpRoundButtonLight = Color(0xFFC6C6C8)
val YpRoundButtonDark = Color(0xFF535459)
val YpLikeActive = Color(0xFFF56B6C)
val YpBottomSheetOverlay = Color(0x99000000)

@Immutable
data class PlaylistMakerColors(
    val background: Color,
    val onBackground: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val searchBackground: Color,
    val searchHint: Color,
    val searchText: Color,
    val messageText: Color,
    val primaryButtonBackground: Color,
    val primaryButtonText: Color,
    val backButtonTint: Color,
    val roundButtonBackground: Color,
    val accentBlue: Color,
    val likeActive: Color,
    val switchThumbChecked: Color,
    val switchThumbUnchecked: Color,
    val switchTrackChecked: Color,
    val switchTrackUnchecked: Color,
    val addImageBorder: Color,
    val textFieldText: Color,
    val bottomSheetHandle: Color,
    val bottomSheetOverlay: Color,
    val playlistRowSubtitle: Color,
    val playlistScreenBackground: Color,
    val playlistScreenText: Color,
)

val LightPlaylistMakerColors = PlaylistMakerColors(
    background = YpWhite,
    onBackground = YpDarkBlack,
    textPrimary = YpDarkBlack,
    textSecondary = YpGray,
    searchBackground = YpLightGray,
    searchHint = YpGray,
    searchText = YpBlack,
    messageText = YpBlack,
    primaryButtonBackground = YpBlack,
    primaryButtonText = YpWhite,
    backButtonTint = YpBlack,
    roundButtonBackground = YpRoundButtonLight,
    accentBlue = YpBlue,
    likeActive = YpLikeActive,
    switchThumbChecked = YpGreen,
    switchThumbUnchecked = YpWhite,
    switchTrackChecked = YpGreenLight.copy(alpha = 0.48f),
    switchTrackUnchecked = YpGray,
    addImageBorder = YpGray,
    textFieldText = YpBlack,
    bottomSheetHandle = YpLightGray,
    bottomSheetOverlay = YpBottomSheetOverlay,
    playlistRowSubtitle = YpGray,
    playlistScreenBackground = YpLightGray,
    playlistScreenText = YpBlack,
)

val DarkPlaylistMakerColors = PlaylistMakerColors(
    background = YpBlack,
    onBackground = YpWhite,
    textPrimary = YpWhite,
    textSecondary = YpGray,
    searchBackground = YpWhite,
    searchHint = YpBlack,
    searchText = YpBlack,
    messageText = YpWhite,
    primaryButtonBackground = YpWhite,
    primaryButtonText = YpBlack,
    backButtonTint = YpWhite,
    roundButtonBackground = YpRoundButtonDark,
    accentBlue = YpBlue,
    likeActive = YpLikeActive,
    switchThumbChecked = YpBlue,
    switchThumbUnchecked = YpRoundButtonDark,
    switchTrackChecked = YpBlueLight.copy(alpha = 0.48f),
    switchTrackUnchecked = YpGray,
    addImageBorder = YpGray,
    textFieldText = YpWhite,
    bottomSheetHandle = YpWhite,
    bottomSheetOverlay = YpBottomSheetOverlay,
    playlistRowSubtitle = YpWhite,
    playlistScreenBackground = YpLightGray,
    playlistScreenText = YpBlack,
)

val LocalPlaylistMakerColors = staticCompositionLocalOf { LightPlaylistMakerColors }
