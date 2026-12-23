package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TtsUiState
import com.example.engine3d.SignAvatar3DStage
import com.example.model.AppSaveData
import com.example.model.AppSettings
import com.example.model.CameraPreset
import com.example.model.CharacterPreset
import com.example.model.CharacterRenderPipeline
import com.example.model.ChatMessage
import com.example.model.GraphicsQualityTier
import com.example.model.SignSource
import com.example.model.TtsMode
import com.example.ui.SignStageState
import com.example.ui.TranslationUiState
import com.example.ui.components.CharacterPresetGallery
import com.example.ui.theme.CanvasDarkBottom
import com.example.ui.theme.CanvasDarkBubbleBot
import com.example.ui.theme.CanvasDarkBubbleUser
import com.example.ui.theme.CanvasDarkInputBg
import com.example.ui.theme.CanvasDarkMid
import com.example.ui.theme.CanvasDarkTop
import com.example.ui.theme.CanvasLightBottom
import com.example.ui.theme.CanvasLightBubbleBot
import com.example.ui.theme.CanvasLightBubbleUser
import com.example.ui.theme.CanvasLightInputBg
import com.example.ui.theme.CanvasLightMid
import com.example.ui.theme.CanvasLightTop
import com.example.ui.theme.LevelPillEnd
import com.example.ui.theme.LevelPillStart
import com.example.ui.theme.LevelPillTrack
import kotlin.math.abs

private enum class StageQuickPanel {
    CHARACTER,
    PLAYBACK,
    SHADER_CAMERA,
    TTS,
    GUIDE_HISTORY,
    MORE_ACTIONS,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TranslatorScreen(
    state: SignStageState,
    settings: AppSettings,
    saveData: AppSaveData,
    chatMessages: List<ChatMessage>,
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
    onGraphicsQualityChanged: (GraphicsQualityTier) -> Unit,
    onToggleDarkTheme: () -> Unit,
    onOpenHubMenu: () -> Unit,
    onLikeChatMessage: (Long, Int) -> Unit,
    ttsState: TtsUiState,
    onToggleSpeak: () -> Unit,
    onTtsModeChanged: (TtsMode) -> Unit,
    onDismissTtsError: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenGallery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeSign = state.activeSign
    val focusManager = LocalFocusManager.current
    var activePanel by remember { mutableStateOf<StageQuickPanel?>(null) }

    val darkTheme = settings.darkTheme
    val bgColors = if (darkTheme) {
        listOf(CanvasDarkTop, CanvasDarkMid, CanvasDarkBottom)
    } else {
        listOf(CanvasLightTop, CanvasLightMid, CanvasLightBottom)
    }
    val botBubbleColor = if (darkTheme) CanvasDarkBubbleBot.copy(alpha = 0.90f) else CanvasLightBubbleBot
    val botBubbleText = if (darkTheme) Color.White else Color(0xFF141D35)
    val userBubbleColor = if (darkTheme) CanvasDarkBubbleUser.copy(alpha = 0.90f) else CanvasLightBubbleUser
    val userBubbleText = if (darkTheme) Color.White else Color(0xFF141D35)
    val inputBarColor = if (darkTheme) CanvasDarkInputBg.copy(alpha = 0.94f) else CanvasLightInputBg.copy(alpha = 0.90f)

    // Keep the most recent 2 messages (user + bot reply) floating lightly above the input bar
    val visibleMessages = remember(chatMessages) { chatMessages.takeLast(2) }
    val latestBotMessage = visibleMessages.lastOrNull { !it.isUser }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(bgColors)),
    ) {
        // 1. Frameless Character floating directly INSIDE the full-screen blue canvas!
        SignAvatar3DStage(
            activeSign = activeSign,
            progress = state.progress,
            settings = settings,
            cameraPreset = state.cameraPreset,
            onResetCamera = onResetCamera,
            transparentBackdrop = true,
            hideHudChrome = true,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 56.dp, bottom = 158.dp),
        )

        // 2. Top Bar matching reference screenshots: Level/XP Pill + Theme Toggle + Circular Hamburger Menu (≡)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Level Progress Pill ("سطح X") matching top-left pill in screenshots
            LevelProgressPill(
                level = saveData.level,
                progress = saveData.progressToNextLevel,
                darkTheme = darkTheme,
                onClick = { activePanel = StageQuickPanel.GUIDE_HISTORY },
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = Color.White.copy(alpha = if (darkTheme) 0.14f else 0.22f),
                    shape = CircleShape,
                    modifier = Modifier.testTag("main_theme_toggle_surface"),
                ) {
                    IconButton(
                        onClick = onToggleDarkTheme,
                        modifier = Modifier.testTag("main_theme_toggle"),
                    ) {
                        Icon(
                            imageVector = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = if (darkTheme) "تغییر به تم روشن" else "تغییر به تم تاریک",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                // Circular Menu Button (≡) opening full-screen unified 2×3 Hub overlay
                Surface(
                    color = Color.White.copy(alpha = if (darkTheme) 0.14f else 0.22f),
                    shape = CircleShape,
                ) {
                    IconButton(
                        onClick = onOpenHubMenu,
                        modifier = Modifier.testTag("open_hub_menu_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "منوی اصلی برنامه",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }

        // 3. Subtle compact vertical floating tool icons tucked neatly on the edge of the blue canvas
        Surface(
            color = if (darkTheme) Color(0xFF10182B).copy(alpha = 0.48f) else Color(0xFF1D2C6E).copy(alpha = 0.36f),
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 10.dp, bottom = 140.dp)
                .testTag("stage_tool_rail"),
        ) {
            Column(
                modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                EdgeIconBtn(Icons.Rounded.Face, "انتخاب کاراکتر", activePanel == StageQuickPanel.CHARACTER, "rail_character_button") {
                    activePanel = StageQuickPanel.CHARACTER
                }
                EdgeIconBtn(
                    icon = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    desc = "پخش و توقف",
                    highlighted = state.isPlaying,
                    accent = Color(0xFF6EF5E0),
                    tag = "play_pause_button",
                    onClick = onTogglePlay,
                )
                EdgeIconBtn(Icons.Rounded.Tune, "سرعت و کنترل پخش", activePanel == StageQuickPanel.PLAYBACK, "rail_playback_button") {
                    activePanel = StageQuickPanel.PLAYBACK
                }
                EdgeIconBtn(Icons.Rounded.AutoAwesome, "کیفیت گرافیک و شیدر", activePanel == StageQuickPanel.SHADER_CAMERA, "rail_shader_button") {
                    activePanel = StageQuickPanel.SHADER_CAMERA
                }
                EdgeIconBtn(
                    icon = if (ttsState is TtsUiState.Speaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                    desc = "صوت فارسی",
                    highlighted = activePanel == StageQuickPanel.TTS || ttsState is TtsUiState.Speaking,
                    accent = if (ttsState is TtsUiState.Speaking) Color(0xFFFF8686) else Color(0xFF8BE5FF),
                    isLoading = ttsState is TtsUiState.Synthesizing,
                    tag = "rail_tts_button",
                    onClick = { activePanel = StageQuickPanel.TTS },
                )
            }
        }

        // 4. Lower floating chat bubbles + mini action bar + sleek pill input bar (matching screenshots!)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Compact error banners only when needed
            AnimatedVisibility(visible = state.translationState is TranslationUiState.Error) {
                val err = state.translationState as? TranslationUiState.Error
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
                                maxLines = 2,
                            )
                            if (err.failedQuery.isNotBlank()) {
                                OutlinedButton(onClick = { onFingerspell(err.failedQuery) }, shape = RoundedCornerShape(10.dp)) {
                                    Text("الفبا", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = ttsState is TtsUiState.Error) {
                val err = ttsState as? TtsUiState.Error
                if (err != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            Text(
                                text = err.messageFa,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f),
                                maxLines = 2,
                            )
                            IconButton(onClick = onDismissTtsError) {
                                Icon(Icons.Rounded.Clear, contentDescription = "بستن", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // "امروز" subtle pill
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                    color = Color.White.copy(alpha = if (darkTheme) 0.16f else 0.30f),
                    shape = RoundedCornerShape(50.dp),
                ) {
                    Text(
                        text = if (state.activeSign.word.isNotBlank()) "امروز • ${state.activeSign.word}" else "امروز",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                    )
                }
            }

            // Floating User & Signer Bubbles (matching screenshots!)
            visibleMessages.forEach { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.Start else Arrangement.End,
                ) {
                    Surface(
                        color = if (msg.isUser) userBubbleColor else botBubbleColor,
                        shape = RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp,
                            bottomStart = if (msg.isUser) 6.dp else 20.dp,
                            bottomEnd = if (msg.isUser) 20.dp else 6.dp,
                        ),
                        shadowElevation = if (darkTheme) 0.dp else 2.dp,
                        modifier = Modifier
                            .widthIn(max = 300.dp)
                            .clickable {
                                if (msg.queryToReplay.isNotBlank()) {
                                    onTranslate(msg.queryToReplay)
                                }
                            },
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (msg.isUser) FontWeight.SemiBold else FontWeight.Normal,
                                    lineHeight = 18.sp,
                                ),
                                color = if (msg.isUser) userBubbleText else botBubbleText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (msg.subtitle.isNotBlank() && !msg.isUser) {
                                Text(
                                    text = msg.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (darkTheme) Color(0xFFB7C7EE) else Color(0xFF5A688A),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // Mini Action Reaction Pill below response bubble (thumbs up, down, more, replay!)
            if (latestBotMessage != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = Color(0xFF10182B).copy(alpha = if (darkTheme) 0.52f else 0.34f),
                        shape = RoundedCornerShape(50.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(0.dp),
                        ) {
                            MiniBubbleAction(
                                icon = Icons.Rounded.ThumbUp,
                                desc = "پسندیدن",
                                tint = if (latestBotMessage.liked == 1) Color(0xFFFFD86B) else Color.White.copy(alpha = 0.78f),
                                onClick = { onLikeChatMessage(latestBotMessage.id, 1) },
                            )
                            MiniBubbleAction(
                                icon = Icons.Rounded.ThumbDown,
                                desc = "نیاز به بهبود",
                                tint = if (latestBotMessage.liked == -1) Color(0xFFFF9090) else Color.White.copy(alpha = 0.78f),
                                onClick = { onLikeChatMessage(latestBotMessage.id, -1) },
                            )
                            MiniBubbleAction(
                                icon = Icons.Rounded.MoreHoriz,
                                desc = "جزئیات حرکت",
                                tint = Color.White.copy(alpha = 0.85f),
                                onClick = { activePanel = StageQuickPanel.GUIDE_HISTORY },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = Color(0xFF10182B).copy(alpha = if (darkTheme) 0.52f else 0.34f),
                        shape = CircleShape,
                    ) {
                        IconButton(
                            onClick = onReplay,
                            modifier = Modifier.testTag("bubble_replay_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = "پخش مجدد اشاره",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            // Sleek Bottom Pill Input Bar (matching Replika screenshots!)
            val isTranslating = state.translationState is TranslationUiState.Loading
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Circular quick Live Camera button on start (matches circular call button in screenshots)
                Surface(
                    color = inputBarColor,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.size(52.dp),
                ) {
                    IconButton(
                        onClick = onOpenCamera,
                        modifier = Modifier.fillMaxSize().testTag("open_live_camera_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "تشخیص زنده با دوربین",
                            tint = Color(0xFFCFD9F5),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                // Main Rounded Translucent Input Pill
                Surface(
                    color = inputBarColor,
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 6.dp, end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IconButton(
                            onClick = { activePanel = StageQuickPanel.MORE_ACTIONS },
                            modifier = Modifier.testTag("input_plus_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "گالری و انگشت‌نگاری",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(22.dp),
                            )
                        }

                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (state.inputText.isEmpty()) {
                                Text(
                                    text = "شروع به نوشتن…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.52f),
                                    maxLines = 1,
                                )
                            }
                            BasicTextField(
                                value = state.inputText,
                                onValueChange = onInputChanged,
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontFamily = MaterialTheme.typography.bodyMedium.fontFamily,
                                ),
                                cursorBrush = SolidColor(Color(0xFF8BE5FF)),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(
                                    onSend = {
                                        focusManager.clearFocus()
                                        onTranslate(state.inputText)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("translator_input_field"),
                            )
                        }

                        if (state.inputText.isNotBlank() && !isTranslating) {
                            IconButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    onTranslate(state.inputText)
                                },
                                modifier = Modifier.testTag("translate_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "ترجمه به زبان اشاره",
                                    tint = Color(0xFF7CF7DE),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        } else if (isTranslating) {
                            Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(
                                    color = Color(0xFF7CF7DE),
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        } else {
                            IconButton(
                                onClick = onToggleSpeak,
                                modifier = Modifier.testTag("input_tts_quick_button"),
                            ) {
                                Icon(
                                    imageVector = if (ttsState is TtsUiState.Speaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                    contentDescription = "خواندن صوتی فارسی",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Compact On-Demand Modal Bottom Sheets for Edge Tool Icons
    if (activePanel != null) {
        ModalBottomSheet(
            onDismissRequest = { activePanel = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            when (activePanel) {
                StageQuickPanel.CHARACTER -> CharacterQuickSheet(
                    settings = settings,
                    onSelectCharacterPreset = onSelectCharacterPreset,
                    onClose = { activePanel = null },
                )
                StageQuickPanel.PLAYBACK -> PlaybackQuickSheet(
                    state = state,
                    settings = settings,
                    onTogglePlay = onTogglePlay,
                    onReplay = onReplay,
                    onStepSign = onStepSign,
                    onJumpToSign = onJumpToSign,
                    onSeek = onSeek,
                    onToggleLoop = onToggleLoop,
                    onSpeedChanged = onSpeedChanged,
                )
                StageQuickPanel.SHADER_CAMERA -> ShaderCameraQuickSheet(
                    state = state,
                    settings = settings,
                    onRenderPipelineChanged = onRenderPipelineChanged,
                    onGraphicsQualityChanged = onGraphicsQualityChanged,
                    onCameraPreset = onCameraPreset,
                    onResetCamera = onResetCamera,
                )
                StageQuickPanel.TTS -> TtsQuickSheet(
                    settings = settings,
                    ttsState = ttsState,
                    onToggleSpeak = onToggleSpeak,
                    onTtsModeChanged = onTtsModeChanged,
                )
                StageQuickPanel.GUIDE_HISTORY -> GuideHistoryQuickSheet(
                    state = state,
                    settings = settings,
                    saveData = saveData,
                    onSelectWord = { word ->
                        activePanel = null
                        onTranslate(word)
                    },
                    onFingerspell = {
                        activePanel = null
                        onFingerspell(state.inputText)
                    },
                )
                StageQuickPanel.MORE_ACTIONS -> MoreInputActionsSheet(
                    onOpenGallery = {
                        activePanel = null
                        onOpenGallery()
                    },
                    onOpenCamera = {
                        activePanel = null
                        onOpenCamera()
                    },
                    onFingerspell = {
                        activePanel = null
                        onFingerspell(state.inputText.ifBlank { state.activeSign.word })
                    },
                )
                null -> Unit
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun LevelProgressPill(
    level: Int,
    progress: Float,
    darkTheme: Boolean,
    onClick: () -> Unit,
) {
    val trackCol = if (darkTheme) LevelPillTrack.copy(alpha = 0.85f) else Color(0xFF28397A).copy(alpha = 0.65f)
    Surface(
        color = trackCol,
        shape = RoundedCornerShape(50.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(38.dp)
            .width(136.dp)
            .clip(RoundedCornerShape(50.dp))
            .clickable(onClick = onClick)
            .testTag("level_progress_pill"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0.28f, 1f))
                    .background(Brush.horizontalGradient(listOf(LevelPillStart, LevelPillEnd))),
            )
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "سطح $level",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun EdgeIconBtn(
    icon: ImageVector,
    desc: String,
    highlighted: Boolean,
    tag: String,
    accent: Color = Color.White,
    isLoading: Boolean = false,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag(tag),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (highlighted) accent.copy(alpha = 0.24f) else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = accent, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = desc,
                    tint = if (highlighted) accent else Color.White.copy(alpha = 0.90f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun MiniBubbleAction(
    icon: ImageVector,
    desc: String,
    tint: Color,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = tint,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun CharacterQuickSheet(
    settings: AppSettings,
    onSelectCharacterPreset: (CharacterPreset) -> Unit,
    onClose: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("انتخاب کاراکتر استودیویی", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        Text(
            "کاراکتر واقعی یا انیمیشنی پیکساری را با دست‌ها و بازوهای پیوسته انتخاب کنید.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CharacterPresetGallery(
            selectedGender = settings.characterGender,
            selectedStyle = settings.characterStyle,
            onSelectPreset = {
                onSelectCharacterPreset(it)
                onClose()
            },
        )
    }
}

@Composable
private fun PlaybackQuickSheet(
    state: SignStageState,
    settings: AppSettings,
    onTogglePlay: () -> Unit,
    onReplay: () -> Unit,
    onStepSign: (Int) -> Unit,
    onJumpToSign: (Int) -> Unit,
    onSeek: (Float) -> Unit,
    onToggleLoop: (Boolean) -> Unit,
    onSpeedChanged: (Float) -> Unit,
) {
    val activeSign = state.activeSign
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("کنترل پخش و سرعت", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(50.dp)) {
                Text(
                    text = activeSign.word,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
        }

        if (state.activeSequence.signs.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.activeSequence.signs.forEachIndexed { idx, sign ->
                    FilterChip(
                        selected = idx == state.activeSignIndex,
                        onClick = { onJumpToSign(idx) },
                        label = { Text(sign.word, maxLines = 1) },
                    )
                }
            }
        }

        Slider(
            value = state.progress,
            onValueChange = onSeek,
            modifier = Modifier.fillMaxWidth().testTag("sign_timeline_slider"),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onStepSign(-1) }) { Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "قبلی") }
            IconButton(onClick = onReplay) { Icon(Icons.Rounded.Replay, contentDescription = "تکرار") }
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = CircleShape,
                modifier = Modifier.size(54.dp),
            ) {
                IconButton(onClick = onTogglePlay, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "پخش و توقف",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            IconButton(onClick = { onToggleLoop(!settings.loopEnabled) }) {
                Icon(
                    Icons.Rounded.Repeat,
                    contentDescription = "تکرار خودکار",
                    tint = if (settings.loopEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = { onStepSign(1) }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بعدی") }
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(0.4f to "خیلی آهسته", 0.55f to "آهسته", 0.75f to "طبیعی", 1.0f to "تند").forEach { (spd, lbl) ->
                val selected = abs(settings.playbackSpeed - spd) < 0.08f
                FilterChip(
                    selected = selected,
                    onClick = { onSpeedChanged(spd) },
                    label = { Text(lbl, maxLines = 1, softWrap = false) },
                )
            }
        }
    }
}

@Composable
private fun ShaderCameraQuickSheet(
    state: SignStageState,
    settings: AppSettings,
    onRenderPipelineChanged: (CharacterRenderPipeline) -> Unit,
    onGraphicsQualityChanged: (GraphicsQualityTier) -> Unit,
    onCameraPreset: (CameraPreset) -> Unit,
    onResetCamera: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("کیفیت گرافیک، شیدر و دوربین", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

        Text("سطح کیفیت گرافیک", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GraphicsQualityTier.entries.forEach { tier ->
                FilterChip(
                    selected = settings.graphicsQuality == tier,
                    onClick = { onGraphicsQualityChanged(tier) },
                    label = { Text(tier.shortBadgeFa, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
        }

        Text("پروفایل شیدر و نور", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CharacterRenderPipeline.entries.forEach { pipe ->
                FilterChip(
                    selected = settings.renderPipeline == pipe,
                    onClick = { onRenderPipelineChanged(pipe) },
                    label = { Text(pipe.shortBadgeFa, maxLines = 1) },
                )
            }
        }

        Text("زاویه دوربین", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CameraPreset.entries.forEach { preset ->
                FilterChip(
                    selected = state.cameraPreset == preset,
                    onClick = { onCameraPreset(preset) },
                    label = { Text(preset.labelFa, maxLines = 1) },
                )
            }
        }

        OutlinedButton(onClick = onResetCamera, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("بازنشانی دوربین به نمای اصلی")
        }
    }
}

@Composable
private fun TtsQuickSheet(
    settings: AppSettings,
    ttsState: TtsUiState,
    onToggleSpeak: () -> Unit,
    onTtsModeChanged: (TtsMode) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("خوانش صوتی فارسی (TTS)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TtsMode.entries.forEach { mode ->
                FilterChip(
                    selected = settings.ttsMode == mode,
                    onClick = { onTtsModeChanged(mode) },
                    label = { Text(mode.shortBadgeFa, maxLines = 1) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Button(
            onClick = onToggleSpeak,
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            Icon(
                imageVector = if (ttsState is TtsUiState.Speaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                contentDescription = null,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                when (ttsState) {
                    is TtsUiState.Synthesizing -> "در حال تولید صدا..."
                    is TtsUiState.Speaking -> "توقف خوانش"
                    else -> "پخش صوتی متن فعلی"
                }
            )
        }
    }
}

@Composable
private fun GuideHistoryQuickSheet(
    state: SignStageState,
    settings: AppSettings,
    saveData: AppSaveData,
    onSelectWord: (String) -> Unit,
    onFingerspell: () -> Unit,
) {
    val activeSign = state.activeSign
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("راهنمای اجرای اشاره «${activeSign.word}»", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(50.dp)) {
                Text(
                    "سطح ${saveData.level} • ${saveData.xp} XP",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniCueRow(Icons.Rounded.PanTool, "فرم دست: ${activeSign.handshapeDesc}")
                MiniCueRow(Icons.Rounded.Place, "موقعیت: ${activeSign.locationDesc}")
                MiniCueRow(Icons.Rounded.TipsAndUpdates, "نکته: ${activeSign.tip}")
            }
        }
        Text("جست‌وجوهای اخیر", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            settings.recentSearches.forEach { w ->
                FilterChip(
                    selected = false,
                    onClick = { onSelectWord(w) },
                    label = { Text(w, maxLines = 1) },
                )
            }
        }
        OutlinedButton(onClick = onFingerspell, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Icon(Icons.Rounded.TouchApp, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("انگشت‌نگاری الفبایی فارسی")
        }
    }
}

@Composable
private fun MoreInputActionsSheet(
    onOpenGallery: () -> Unit,
    onOpenCamera: () -> Unit,
    onFingerspell: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("ابزارهای سریع ورودی", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        Button(onClick = onOpenCamera, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Icon(Icons.Rounded.CameraAlt, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("دوربین زنده (تشخیص چهره و دست)")
        }
        OutlinedButton(onClick = onOpenGallery, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("انتخاب عکس یا فیلم از گالری")
        }
        OutlinedButton(onClick = onFingerspell, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Icon(Icons.Rounded.TouchApp, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("انگشت‌نگاری حرف‌به‌حرف متن فعلی")
        }
    }
}

@Composable
private fun MiniCueRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
    }
}
