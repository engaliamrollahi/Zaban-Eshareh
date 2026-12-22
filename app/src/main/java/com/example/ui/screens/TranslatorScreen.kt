package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.TtsUiState
import com.example.engine3d.SignAvatar3DStage
import com.example.model.AppSettings
import com.example.model.CameraPreset
import com.example.model.CharacterPreset
import com.example.model.CharacterRenderPipeline
import com.example.model.SignSource
import com.example.model.TtsMode
import com.example.ui.SignStageState
import com.example.ui.TranslationUiState
import com.example.ui.components.CharacterQuickStrip

@Composable
fun TranslatorScreen(
    state: SignStageState,
    settings: AppSettings,
    onInputChanged: (String) -> Unit,
    onTranslate: (String) -> Unit,
    onFingerspell: (String) -> Unit,
    onTogglePlay: () -> Unit,
    onReplay: () -> Unit,
    onStepSign: (Int) -> Unit,
    onJumpToSign: (Int) -> Unit,
    onSeek: (Float) -> Unit,
    onToggleLoop: (Boolean) -> Unit,
    onSpeedChanged: (Float) -> Unit,
    onCameraPreset: (CameraPreset) -> Unit,
    onResetCamera: () -> Unit,
    onSelectCharacterPreset: (CharacterPreset) -> Unit,
    onRenderPipelineChanged: (CharacterRenderPipeline) -> Unit,
    ttsState: TtsUiState,
    onToggleSpeak: () -> Unit,
    onTtsModeChanged: (TtsMode) -> Unit,
    onDismissTtsError: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenGallery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeSign = state.activeSign

    // Adaptive layout: persistent top 3D viewport on compact phones, side-by-side studio on tablets!
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SignAvatar3DStage(
                    activeSign = activeSign,
                    progress = state.progress,
                    settings = settings,
                    cameraPreset = state.cameraPreset,
                    onResetCamera = onResetCamera,
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight(),
                )
                TranslatorControlDeck(
                    state = state,
                    settings = settings,
                    onInputChanged = onInputChanged,
                    onTranslate = onTranslate,
                    onFingerspell = onFingerspell,
                    onTogglePlay = onTogglePlay,
                    onReplay = onReplay,
                    onStepSign = onStepSign,
                    onJumpToSign = onJumpToSign,
                    onSeek = onSeek,
                    onToggleLoop = onToggleLoop,
                    onSpeedChanged = onSpeedChanged,
                    onCameraPreset = onCameraPreset,
                    onSelectCharacterPreset = onSelectCharacterPreset,
                    onRenderPipelineChanged = onRenderPipelineChanged,
                    ttsState = ttsState,
                    onToggleSpeak = onToggleSpeak,
                    onTtsModeChanged = onTtsModeChanged,
                    onDismissTtsError = onDismissTtsError,
                    onOpenCamera = onOpenCamera,
                    onOpenGallery = onOpenGallery,
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight(),
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(50.dp),
                    ) {
                        Text(
                            text = "نسخه ${BuildConfig.VERSION_NAME} • ${settings.renderPipeline.shortBadgeFa}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                // Persistent Hardware-Accelerated 3D Human Studio Viewport (never clipped while scrolling!)
                SignAvatar3DStage(
                    activeSign = activeSign,
                    progress = state.progress,
                    settings = settings,
                    cameraPreset = state.cameraPreset,
                    onResetCamera = onResetCamera,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.50f)
                        .padding(horizontal = 12.dp),
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Scrollable input, transport controls, camera presets, and step-by-step guide
                TranslatorControlDeck(
                    state = state,
                    settings = settings,
                    onInputChanged = onInputChanged,
                    onTranslate = onTranslate,
                    onFingerspell = onFingerspell,
                    onTogglePlay = onTogglePlay,
                    onReplay = onReplay,
                    onStepSign = onStepSign,
                    onJumpToSign = onJumpToSign,
                    onSeek = onSeek,
                    onToggleLoop = onToggleLoop,
                    onSpeedChanged = onSpeedChanged,
                    onCameraPreset = onCameraPreset,
                    onSelectCharacterPreset = onSelectCharacterPreset,
                    onRenderPipelineChanged = onRenderPipelineChanged,
                    ttsState = ttsState,
                    onToggleSpeak = onToggleSpeak,
                    onTtsModeChanged = onTtsModeChanged,
                    onDismissTtsError = onDismissTtsError,
                    onOpenCamera = onOpenCamera,
                    onOpenGallery = onOpenGallery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.50f),
                )
            }
        }
    }
}

@Composable
private fun TranslatorControlDeck(
    state: SignStageState,
    settings: AppSettings,
    onInputChanged: (String) -> Unit,
    onTranslate: (String) -> Unit,
    onFingerspell: (String) -> Unit,
    onTogglePlay: () -> Unit,
    onReplay: () -> Unit,
    onStepSign: (Int) -> Unit,
    onJumpToSign: (Int) -> Unit,
    onSeek: (Float) -> Unit,
    onToggleLoop: (Boolean) -> Unit,
    onSpeedChanged: (Float) -> Unit,
    onCameraPreset: (CameraPreset) -> Unit,
    onSelectCharacterPreset: (CharacterPreset) -> Unit,
    onRenderPipelineChanged: (CharacterRenderPipeline) -> Unit,
    ttsState: TtsUiState,
    onToggleSpeak: () -> Unit,
    onTtsModeChanged: (TtsMode) -> Unit,
    onDismissTtsError: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenGallery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val activeSign = state.activeSign

    Box(modifier = modifier, contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Instant Live Camera & Gallery Sign-to-Persian Launcher Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onOpenCamera,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("open_live_camera_button"),
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("دوربین زنده", maxLines = 1, style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onOpenGallery,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("open_gallery_button"),
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("گالری عکس/فیلم", maxLines = 1, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Instant 4-Character Quick Switcher (Male/Female × Realistic/Animated)
            item {
                CharacterQuickStrip(
                    selectedGender = settings.characterGender,
                    selectedStyle = settings.characterStyle,
                    onSelectPreset = onSelectCharacterPreset,
                )
            }

            // Instant Character Render Shader Profile + Online/Offline Persian TTS Mode Strip
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CharacterRenderPipeline.entries.forEach { pipeline ->
                        val selected = settings.renderPipeline == pipeline
                        FilterChip(
                            selected = selected,
                            onClick = { onRenderPipelineChanged(pipeline) },
                            label = {
                                Text(
                                    text = pipeline.shortBadgeFa,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                            ),
                            modifier = Modifier.testTag("quick_pipeline_${pipeline.name.lowercase()}"),
                        )
                    }
                    TtsMode.entries.forEach { mode ->
                        val selected = settings.ttsMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { onTtsModeChanged(mode) },
                            label = {
                                Text(
                                    text = mode.shortBadgeFa,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier.testTag("quick_tts_${mode.name.lowercase()}"),
                        )
                    }
                }
            }

            // Inline TTS Status / Error feedback banner
            item {
                AnimatedVisibility(visible = ttsState is TtsUiState.Error) {
                    val err = ttsState as? TtsUiState.Error
                    if (err != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                Text(
                                    text = err.messageFa,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(onClick = onDismissTtsError) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "بستن", tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Compact Transport + Scrubber + Camera Strip right under 3D viewport
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (state.activeSequence.signs.size > 1) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                state.activeSequence.signs.forEachIndexed { idx, s ->
                                    FilterChip(
                                        selected = idx == state.activeSignIndex,
                                        onClick = { onJumpToSign(idx) },
                                        label = {
                                            Text(
                                                text = s.word,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            IconButton(onClick = { onToggleLoop(!settings.loopEnabled) }, modifier = Modifier.testTag("loop_toggle_button")) {
                                Icon(
                                    imageVector = Icons.Rounded.Repeat,
                                    contentDescription = stringResource(R.string.loop_cd),
                                    tint = if (settings.loopEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            IconButton(onClick = { onStepSign(-1) }, modifier = Modifier.testTag("prev_sign_button")) {
                                Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = stringResource(R.string.prev_sign_cd), modifier = Modifier.size(22.dp))
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { onTogglePlay() }
                                    .testTag("play_pause_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = stringResource(if (state.isPlaying) R.string.pause_cd else R.string.play_cd),
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                            IconButton(onClick = { onStepSign(1) }, modifier = Modifier.testTag("next_sign_button")) {
                                Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.next_sign_cd), modifier = Modifier.size(22.dp))
                            }
                            IconButton(onClick = onReplay, modifier = Modifier.testTag("replay_button")) {
                                Icon(imageVector = Icons.Rounded.Replay, contentDescription = stringResource(R.string.replay_cd), modifier = Modifier.size(20.dp))
                            }
                            IconButton(
                                onClick = onToggleSpeak,
                                modifier = Modifier.testTag("tts_speak_button"),
                            ) {
                                when (ttsState) {
                                    is TtsUiState.Synthesizing -> CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.secondary,
                                    )
                                    is TtsUiState.Speaking -> Icon(
                                        imageVector = Icons.Rounded.Stop,
                                        contentDescription = "توقف خوانش صوتی",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    else -> Icon(
                                        imageVector = Icons.Rounded.VolumeUp,
                                        contentDescription = "خواندن صوتی فارسی (${settings.ttsMode.shortBadgeFa})",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "${settings.playbackSpeed}×",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "${(state.progress * 100).toInt()}٪",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Slider(
                                value = state.progress,
                                onValueChange = onSeek,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                ),
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            CameraPreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = state.cameraPreset == preset,
                                    onClick = { onCameraPreset(preset) },
                                    label = { Text(preset.labelFa, style = MaterialTheme.typography.labelSmall) },
                                )
                            }
                            listOf(0.4f to "۰.۴×", 0.6f to "۰.۶×", 0.75f to "۰.۷۵×", 1.0f to "۱×").forEach { (spd, label) ->
                                val selected = kotlin.math.abs(settings.playbackSpeed - spd) < 0.05f
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSpeedChanged(spd) },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            // Input Composer Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = state.inputText,
                            onValueChange = onInputChanged,
                            placeholder = { Text(stringResource(R.string.input_placeholder), style = MaterialTheme.typography.bodyMedium) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            trailingIcon = {
                                if (state.inputText.isNotEmpty()) {
                                    IconButton(onClick = { onInputChanged("") }, modifier = Modifier.testTag("clear_input_button")) {
                                        Icon(Icons.Rounded.Clear, contentDescription = stringResource(R.string.clear_input_cd), modifier = Modifier.size(18.dp))
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                focusManager.clearFocus()
                                onTranslate(state.inputText)
                            }),
                            modifier = Modifier.fillMaxWidth().testTag("persian_word_input"),
                        )

                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                onTranslate(state.inputText)
                            },
                            enabled = state.translationState !is TranslationUiState.Loading,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("translate_button"),
                        ) {
                            if (state.translationState is TranslationUiState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(stringResource(R.string.translating_label), style = MaterialTheme.typography.labelLarge)
                            } else {
                                Icon(Icons.Rounded.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(stringResource(R.string.translate_button), style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            settings.recentSearches.forEach { chip ->
                                Surface(
                                    shape = RoundedCornerShape(50.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                    modifier = Modifier.clip(RoundedCornerShape(50.dp)).clickable {
                                        focusManager.clearFocus()
                                        onTranslate(chip)
                                    },
                                ) {
                                    Text(
                                        text = chip,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Transparent AI Error Banner
            item {
                AnimatedVisibility(visible = state.translationState is TranslationUiState.Error) {
                    val err = state.translationState as? TranslationUiState.Error
                    if (err != null) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                    Text(err.messageFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                                }
                                if (err.failedQuery.isNotBlank()) {
                                    OutlinedButton(onClick = { onFingerspell(err.failedQuery) }, shape = RoundedCornerShape(12.dp)) {
                                        Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text("نمایش با انگشت‌نگاری فارسی", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Detailed Persian Sign Execution Guide Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.TipsAndUpdates, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                                Text("آموزش اجرای «${activeSign.word}»", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Surface(
                                color = if (activeSign.source == SignSource.AI_GENERATED) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50.dp),
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (activeSign.source == SignSource.AI_GENERATED) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(12.dp))
                                    }
                                    Text(
                                        text = activeSign.source.labelFa,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (activeSign.source == SignSource.AI_GENERATED) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                        if (state.activeSequence.signs.size > 1) {
                            Box(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(
                                    Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f), MaterialTheme.colorScheme.surfaceContainerLow))
                                ).padding(10.dp),
                            ) {
                                Text("ساختار جمله: ${state.activeSequence.glossSummary}\n${state.activeSequence.explanationFa}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        SignDetailRow(Icons.Rounded.PanTool, "شکل دست", activeSign.handshapeDesc)
                        SignDetailRow(Icons.Rounded.Place, "محل اجرا", activeSign.locationDesc)
                        SignDetailRow(Icons.Rounded.Timeline, "مسیر حرکت", activeSign.movementDesc)
                        SignDetailRow(Icons.Rounded.Face, "حالت چهره", activeSign.expressionDesc)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun SignDetailRow(icon: ImageVector, title: String, content: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(34.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            Text(content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
