package com.example.playlistmaker.ui.library

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.R
import com.example.playlistmaker.ui.components.AppTopBar
import com.example.playlistmaker.ui.components.ArtworkImage
import com.example.playlistmaker.ui.library.view_model.NewPlaylistViewModel
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme
import com.example.playlistmaker.ui.theme.YpWhite
import java.io.File

@Composable
fun PlaylistEditorScreen(
    viewModel: NewPlaylistViewModel,
    @StringRes screenTitleRes: Int,
    @StringRes actionButtonTextRes: Int,
    confirmExitOnUnsaved: Boolean,
    onNavigateBack: () -> Unit,
) {
    val title by viewModel.observeTitle().observeAsState("")
    val description by viewModel.observeDescription().observeAsState("")
    val coverUri by viewModel.observeCoverUri().observeAsState(null)
    val isSaveEnabled by viewModel.observeCreateAvailable().observeAsState(false)

    var showExitDialog by rememberSaveable { mutableStateOf(false) }

    val pickCoverLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.onCoverSelected(uri.toString())
        }
    }

    val handleBack: () -> Unit = remember(confirmExitOnUnsaved, viewModel, onNavigateBack) {
        {
            if (confirmExitOnUnsaved && viewModel.hasUnsavedData()) {
                showExitDialog = true
            } else {
                onNavigateBack()
            }
        }
    }

    BackHandler(enabled = confirmExitOnUnsaved) {
        handleBack()
    }

    PlaylistEditorScreenContent(
        screenTitle = stringResource(id = screenTitleRes),
        actionButtonText = stringResource(id = actionButtonTextRes),
        title = title,
        description = description,
        coverUri = coverUri,
        isSaveEnabled = isSaveEnabled,
        onNavigateBack = handleBack,
        onPickCoverClick = {
            pickCoverLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        onTitleChange = viewModel::onTitleChanged,
        onDescriptionChange = viewModel::onDescriptionChanged,
        onSaveClick = viewModel::createPlaylist,
    )

    if (showExitDialog) {
        val colors = PlaylistMakerTheme.colors
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = {
                Text(
                    text = stringResource(id = R.string.dialog_finish_creating_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textFieldText,
                )
            },
            text = {
                Text(
                    text = stringResource(id = R.string.dialog_finish_creating_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textFieldText,
                )
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(
                        text = stringResource(id = R.string.cancel),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.accentBlue,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        onNavigateBack()
                    },
                ) {
                    Text(
                        text = stringResource(id = R.string.finish),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.accentBlue,
                    )
                }
            },
        )
    }
}

@Composable
fun PlaylistEditorScreenContent(
    screenTitle: String,
    actionButtonText: String,
    title: String,
    description: String,
    coverUri: String?,
    isSaveEnabled: Boolean,
    onNavigateBack: () -> Unit,
    onPickCoverClick: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlaylistMakerTheme.colors
    val coverModel = remember(coverUri) {
        when {
            coverUri.isNullOrBlank() -> null
            coverUri.startsWith("/") -> File(coverUri)
            else -> coverUri
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding(),
    ) {
        AppTopBar(
            title = screenTitle,
            onNavigateBack = onNavigateBack,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 26.dp, end = 24.dp)
                    .aspectRatio(1f)
                    .then(
                        if (coverModel == null) {
                            Modifier.drawBehind {
                                val strokePx = 1.dp.toPx()
                                val dashPx = 30.dp.toPx()
                                val radiusPx = 8.dp.toPx()
                                drawRoundRect(
                                    color = colors.addImageBorder,
                                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                                    style = Stroke(
                                        width = strokePx,
                                        pathEffect = PathEffect.dashPathEffect(
                                            floatArrayOf(dashPx, dashPx),
                                            0f,
                                        ),
                                    ),
                                )
                            }
                        } else {
                            Modifier
                        }
                    )
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onPickCoverClick),
                contentAlignment = Alignment.Center,
            ) {
                if (coverModel != null) {
                    ArtworkImage(
                        model = coverModel,
                        placeholderRes = R.drawable.ic_add_image_100,
                        contentDescription = stringResource(id = R.string.playlist_cover),
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.ic_add_image_100),
                        contentDescription = stringResource(id = R.string.playlist_cover),
                    )
                }
            }

            PlaylistOutlinedField(
                value = title,
                onValueChange = onTitleChange,
                label = stringResource(id = R.string.name),
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 32.dp, end = 16.dp),
            )

            PlaylistOutlinedField(
                value = description,
                onValueChange = onDescriptionChange,
                label = stringResource(id = R.string.description),
                singleLine = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp),
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        Button(
            onClick = onSaveClick,
            enabled = isSaveEnabled,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp, top = 8.dp)
                .height(54.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.accentBlue,
                contentColor = YpWhite,
                disabledContainerColor = colors.textSecondary,
                disabledContentColor = YpWhite,
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp,
            ),
        ) {
            Text(
                text = actionButtonText,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PlaylistOutlinedField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    singleLine: Boolean,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val colors = PlaylistMakerTheme.colors
    val hasText = value.isNotEmpty()
    val borderColor = if (hasText) colors.accentBlue else colors.textSecondary

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textFieldText),
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
            )
        },
        shape = RoundedCornerShape(4.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.accentBlue,
            unfocusedBorderColor = borderColor,
            focusedLabelColor = colors.accentBlue,
            unfocusedLabelColor = if (hasText) colors.accentBlue else colors.textFieldText,
            cursorColor = colors.accentBlue,
            focusedTextColor = colors.textFieldText,
            unfocusedTextColor = colors.textFieldText,
        ),
    )
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PlaylistEditorScreenPreview() {
    PlaylistMakerTheme {
        PlaylistEditorScreenContent(
            screenTitle = "Новый плейлист",
            actionButtonText = "Создать",
            title = "",
            description = "",
            coverUri = null,
            isSaveEnabled = false,
            onNavigateBack = {},
            onPickCoverClick = {},
            onTitleChange = {},
            onDescriptionChange = {},
            onSaveClick = {},
        )
    }
}
