package com.example.playlistmaker.ui.settings

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.settings.model.ThemeSettings
import com.example.playlistmaker.ui.components.AppTopBar
import com.example.playlistmaker.ui.settings.view_model.SettingsViewModel
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onShareClick: () -> Unit,
    onSupportClick: () -> Unit,
    onTermsClick: () -> Unit,
) {
    val themeSettings by viewModel.observeThemeSettings().observeAsState(ThemeSettings(false))

    SettingsScreenContent(
        isDarkThemeEnabled = themeSettings.isDarkThemeEnabled,
        onThemeSwitched = viewModel::switchTheme,
        onShareClick = onShareClick,
        onSupportClick = onSupportClick,
        onTermsClick = onTermsClick,
    )
}

@Composable
fun SettingsScreenContent(
    isDarkThemeEnabled: Boolean,
    onThemeSwitched: (Boolean) -> Unit,
    onShareClick: () -> Unit,
    onSupportClick: () -> Unit,
    onTermsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlaylistMakerTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        AppTopBar(title = stringResource(id = R.string.settings))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(61.dp)
                .padding(start = 16.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(id = R.string.dark_theme),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onBackground,
            )
            Switch(
                checked = isDarkThemeEnabled,
                onCheckedChange = onThemeSwitched,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.switchThumbChecked,
                    checkedTrackColor = colors.switchTrackChecked,
                    checkedBorderColor = Color.Transparent,
                    uncheckedThumbColor = colors.switchThumbUnchecked,
                    uncheckedTrackColor = colors.switchTrackUnchecked,
                    uncheckedBorderColor = Color.Transparent,
                ),
            )
        }

        SettingsActionRow(
            title = stringResource(id = R.string.share_app),
            iconRes = R.drawable.ic_share_24,
            onClick = onShareClick,
        )
        SettingsActionRow(
            title = stringResource(id = R.string.write_support),
            iconRes = R.drawable.ic_support_24,
            onClick = onSupportClick,
        )
        SettingsActionRow(
            title = stringResource(id = R.string.user_agreement),
            iconRes = R.drawable.ic_arrow_forward_24,
            onClick = onTermsClick,
        )
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
) {
    val colors = PlaylistMakerTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(61.dp)
            .clickable(onClick = onClick)
            .padding(start = 16.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onBackground,
        )
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = title,
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsScreenPreview() {
    PlaylistMakerTheme {
        SettingsScreenContent(
            isDarkThemeEnabled = false,
            onThemeSwitched = {},
            onShareClick = {},
            onSupportClick = {},
            onTermsClick = {},
        )
    }
}
