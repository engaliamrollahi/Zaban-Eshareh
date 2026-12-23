package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.PlayUpdateUiState
import com.example.data.formatBytesFa
import com.example.ui.MainTab
import com.example.ui.SignLanguageViewModel
import com.example.ui.components.HubMenuOverlay
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CameraGalleryScreen
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TranslatorScreen
import com.example.ui.theme.CanvasDarkTop
import com.example.ui.theme.CanvasLightTop
import com.example.ui.theme.PersianSignTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        // STEP 2: Enable edge-to-edge display and render Compose UI
        enableEdgeToEdge()
        setContent {
            val viewModel: SignLanguageViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val state by viewModel.state.collectAsStateWithLifecycle()

            PersianSignTheme(
                darkTheme = settings.darkTheme,
                accentTheme = settings.appAccentTheme,
                textScale = settings.textScale,
            ) {
                PersianSignApp(
                    viewModel = viewModel,
                    state = state,
                    settings = settings,
                )
            }
        }
    }
}

@Composable
private fun PersianSignApp(
    viewModel: SignLanguageViewModel,
    state: com.example.ui.SignStageState,
    settings: com.example.model.AppSettings,
) {
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val playUpdateState by viewModel.playUpdateState.collectAsStateWithLifecycle()
    val visionState by viewModel.visionState.collectAsStateWithLifecycle()
    val recognitionHistory by viewModel.recognitionHistory.collectAsStateWithLifecycle()
    val lastPreviewFrames by viewModel.lastPreviewFrames.collectAsStateWithLifecycle()
    val saveData by viewModel.saveData.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()

    val updateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        viewModel.playUpdateManager.onUpdateResult(result.resultCode)
    }

    // Zero-permission Storage Access Framework launchers for Game Save JSON export & restore
    val exportSaveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportSaveToUri(uri)
        }
    }

    val importSaveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importSaveFromUri(uri)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, updateLauncher) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.playUpdateManager.checkOnResume(updateLauncher)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Priority back handling: Hub overlay -> Camera/Gallery -> secondary screen back to Translator
    BackHandler(enabled = state.isHubMenuOpen) {
        viewModel.closeHubMenu()
    }
    BackHandler(enabled = !state.isHubMenuOpen && !state.isCameraGalleryOpen && state.currentTab != MainTab.TRANSLATOR) {
        viewModel.selectTab(MainTab.TRANSLATOR)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (state.isCameraGalleryOpen) {
            CameraGalleryScreen(
                initialMode = state.cameraGalleryInitialMode,
                settings = settings,
                visionState = visionState,
                previewFrames = lastPreviewFrames,
                history = recognitionHistory,
                ttsState = ttsState,
                onBack = viewModel::closeCameraGallery,
                onCaptureFrame = viewModel::analyzeCameraFrame,
                onCaptureBurst = viewModel::analyzeCameraBurst,
                onPickGalleryUri = viewModel::analyzeGalleryUri,
                onPlayIn3D = viewModel::sendRecognizedTextTo3D,
                onSpeakText = { viewModel.speakCurrentText(it) },
                onStopSpeaking = viewModel::stopSpeaking,
                onClearError = viewModel::clearVisionError,
                onClearHistory = viewModel::clearRecognitionHistory,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
            ) {
                if (state.currentTab != MainTab.TRANSLATOR) {
                    // Clean blue compact header for secondary screens (Zero bottom/rail tabs!)
                    SecondaryScreenHeader(
                        title = when (state.currentTab) {
                            MainTab.DICTIONARY -> "فرهنگ لغات اشاره"
                            MainTab.GUIDE -> "راهنما و آموزش"
                            MainTab.SETTINGS -> "تنظیمات"
                            MainTab.ABOUT -> "درباره ما"
                            MainTab.TRANSLATOR -> ""
                        },
                        darkTheme = settings.darkTheme,
                        onBack = { viewModel.selectTab(MainTab.TRANSLATOR) },
                        onToggleDarkTheme = viewModel::toggleDarkTheme,
                        onOpenHubMenu = viewModel::openHubMenu,
                    )
                }

                PlayUpdateFloatingBanner(
                    updateState = playUpdateState,
                    onStartUpdate = { viewModel.playUpdateManager.startUpdate(updateLauncher) },
                    onCompleteUpdate = viewModel::completePlayUpdate,
                )

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Crossfade(
                        targetState = state.currentTab,
                        label = "main_screen_crossfade",
                    ) { tab ->
                        when (tab) {
                            MainTab.TRANSLATOR -> TranslatorScreen(
                                state = state,
                                settings = settings,
                                saveData = saveData,
                                chatMessages = chatMessages,
                                onInputChanged = viewModel::onInputChanged,
                                onTranslate = viewModel::translateText,
                                onFingerspell = viewModel::fingerspellText,
                                onTogglePlay = viewModel::togglePlayPause,
                                onReplay = viewModel::replaySequence,
                                onStepSign = viewModel::stepSign,
                                onJumpToSign = viewModel::jumpToSignIndex,
                                onSeek = viewModel::seekToProgress,
                                onToggleLoop = viewModel::setLoopEnabled,
                                onSpeedChanged = viewModel::setPlaybackSpeed,
                                onCameraPreset = viewModel::setCameraPreset,
                                onResetCamera = viewModel::resetCamera,
                                onSelectCharacterPreset = viewModel::setCharacterPreset,
                                onRenderPipelineChanged = viewModel::setRenderPipeline,
                                onGraphicsQualityChanged = viewModel::setGraphicsQuality,
                                onToggleDarkTheme = viewModel::toggleDarkTheme,
                                onOpenHubMenu = viewModel::openHubMenu,
                                onLikeChatMessage = viewModel::setChatMessageLike,
                                ttsState = ttsState,
                                onToggleSpeak = viewModel::toggleSpeakCurrentText,
                                onTtsModeChanged = viewModel::setTtsMode,
                                onDismissTtsError = viewModel::clearTtsError,
                                onOpenCamera = { viewModel.openCameraGallery(0) },
                                onOpenGallery = { viewModel.openCameraGallery(1) },
                            )
                            MainTab.DICTIONARY -> DictionaryScreen(
                                selectedCategory = state.selectedCategory,
                                searchQuery = state.dictionarySearch,
                                onCategorySelected = viewModel::setCategory,
                                onSearchChanged = viewModel::setDictionarySearch,
                                onSignSelected = viewModel::openDictionarySign,
                                modifier = Modifier.navigationBarsPadding(),
                            )
                            MainTab.GUIDE -> GuideScreen(
                                modifier = Modifier.navigationBarsPadding(),
                            )
                            MainTab.SETTINGS -> SettingsScreen(
                                activeSign = state.activeSign,
                                progress = state.progress,
                                cameraPreset = state.cameraPreset,
                                settings = settings,
                                saveData = saveData,
                                saveBannerMessage = state.saveBannerMessage,
                                onDismissSaveBanner = viewModel::clearSaveBanner,
                                onDarkThemeChanged = viewModel::setDarkTheme,
                                onAppAccentChanged = viewModel::setAppAccentTheme,
                                onTextScaleChanged = viewModel::setTextScale,
                                onGraphicsQualityChanged = viewModel::setGraphicsQuality,
                                onSpeedChanged = viewModel::setPlaybackSpeed,
                                onAnimationSmoothnessChanged = viewModel::setAnimationSmoothness,
                                onLoopChanged = viewModel::setLoopEnabled,
                                onMirrorModeChanged = viewModel::setMirrorMode,
                                onMotionTrailsChanged = viewModel::setShowMotionTrails,
                                onTrailIntensityChanged = viewModel::setTrailIntensity,
                                onStudioGridChanged = viewModel::setShowStudioGrid,
                                onHudLabelsChanged = viewModel::setShowHudLabels,
                                onHighQualityChanged = viewModel::setHighQualityShading,
                                onSelectCharacterPreset = viewModel::setCharacterPreset,
                                onCharacterGenderChanged = viewModel::setCharacterGender,
                                onCharacterStyleChanged = viewModel::setCharacterStyle,
                                onRenderPipelineChanged = viewModel::setRenderPipeline,
                                ttsState = ttsState,
                                onTtsModeChanged = viewModel::setTtsMode,
                                onTtsAutoSpeakChanged = viewModel::setTtsAutoSpeak,
                                onTtsSpeechRateChanged = viewModel::setTtsSpeechRate,
                                onTestSpeakPersian = { viewModel.speakCurrentText("سلام، خوش آمدید به برنامه زبان اشاره فارسی.") },
                                onStopSpeaking = viewModel::stopSpeaking,
                                playUpdateState = playUpdateState,
                                onAutoCheckPlayUpdatesChanged = viewModel::setAutoCheckPlayUpdates,
                                onCheckPlayUpdates = { viewModel.checkForPlayUpdates(silent = false) },
                                onStartPlayUpdate = { viewModel.playUpdateManager.startUpdate(updateLauncher) },
                                onCompletePlayUpdate = viewModel::completePlayUpdate,
                                onCameraFrontDefaultChanged = viewModel::setCameraFrontDefault,
                                onCameraAutoScanIntervalChanged = viewModel::setCameraAutoScanInterval,
                                onVideoMaxKeyframesChanged = viewModel::setVideoMaxKeyframes,
                                onOpenCameraGallery = { viewModel.openCameraGallery(0) },
                                onOutfitThemeChanged = viewModel::setOutfitTheme,
                                onSkinToneChanged = viewModel::setSkinTone,
                                onHairColorChanged = viewModel::setHairColor,
                                onEyeColorChanged = viewModel::setEyeColor,
                                onHeadStyleChanged = viewModel::setHeadStyle,
                                onLightingMoodChanged = viewModel::setLightingMood,
                                onBackdropStyleChanged = viewModel::setBackdropStyle,
                                onCameraPresetChanged = viewModel::setDefaultCameraPreset,
                                onResetCamera = viewModel::resetCamera,
                                onAutoSaveChanged = viewModel::setAutoSaveEnabled,
                                onSaveNow = viewModel::saveProgressNow,
                                onExportSaveJson = {
                                    exportSaveLauncher.launch("persian_sign_save_v${BuildConfig.VERSION_NAME}.json")
                                },
                                onImportSaveJson = {
                                    importSaveLauncher.launch(arrayOf("application/json", "*/*"))
                                },
                                onResetSaveProgress = viewModel::resetSaveProgress,
                                onClearRecentSearches = viewModel::clearRecentSearches,
                                onResetDefaults = viewModel::resetAllSettings,
                                modifier = Modifier.navigationBarsPadding(),
                            )
                            MainTab.ABOUT -> AboutScreen(
                                modifier = Modifier.navigationBarsPadding(),
                            )
                        }
                    }
                }
            }
        }

        // Full-Screen Unified 2×3 Icon Hub Menu Overlay (replaces all navigation tabs!)
        HubMenuOverlay(
            visible = state.isHubMenuOpen,
            currentTab = state.currentTab,
            darkTheme = settings.darkTheme,
            saveData = saveData,
            onClose = viewModel::closeHubMenu,
            onSelectTab = viewModel::selectTab,
            onOpenCameraGallery = { viewModel.openCameraGallery(0) },
            onToggleDarkTheme = viewModel::toggleDarkTheme,
            onQuickSave = {
                viewModel.saveProgressNow()
                viewModel.closeHubMenu()
            },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun SecondaryScreenHeader(
    title: String,
    darkTheme: Boolean,
    onBack: () -> Unit,
    onToggleDarkTheme: () -> Unit,
    onOpenHubMenu: () -> Unit,
) {
    val bgBrush = if (darkTheme) {
        Brush.horizontalGradient(listOf(CanvasDarkTop, Color(0xFF19233D)))
    } else {
        Brush.horizontalGradient(listOf(CanvasLightTop, Color(0xFF4358B3)))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgBrush)
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(color = Color.White.copy(alpha = 0.16f), shape = CircleShape) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("secondary_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت به مترجم", tint = Color.White)
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.weight(1f),
        )
        Surface(color = Color.White.copy(alpha = 0.16f), shape = CircleShape) {
            IconButton(onClick = onToggleDarkTheme, modifier = Modifier.testTag("secondary_theme_toggle")) {
                Icon(
                    imageVector = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = "تغییر تم تاریک و روشن",
                    tint = Color.White,
                )
            }
        }
        Surface(color = Color.White.copy(alpha = 0.16f), shape = CircleShape) {
            IconButton(onClick = onOpenHubMenu, modifier = Modifier.testTag("secondary_open_hub_menu")) {
                Icon(Icons.Rounded.Menu, contentDescription = "منوی آیکون‌ها", tint = Color.White)
            }
        }
    }
}

@Composable
private fun PlayUpdateFloatingBanner(
    updateState: PlayUpdateUiState,
    onStartUpdate: () -> Unit,
    onCompleteUpdate: () -> Unit,
) {
    val visible = updateState is PlayUpdateUiState.Available ||
        updateState is PlayUpdateUiState.Downloading ||
        updateState is PlayUpdateUiState.Downloaded

    AnimatedVisibility(visible = visible) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .testTag("play_update_banner"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        when (updateState) {
                            is PlayUpdateUiState.Available -> {
                                Text(
                                    text = "آپدیت کم‌حجم گوگل پلی آماده است",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                Text(
                                    text = "کد نسخه ${updateState.availableVersionCode} • دریافت پس‌زمینه",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                                )
                            }
                            is PlayUpdateUiState.Downloading -> {
                                val pct = (updateState.progressFraction * 100).toInt()
                                Text(
                                    text = if (updateState.totalBytesToDownload > 0L) {
                                        "در حال دانلود کم‌حجم ($pct٪)"
                                    } else {
                                        "در حال دریافت آپدیت گوگل پلی..."
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                if (updateState.totalBytesToDownload > 0L) {
                                    Text(
                                        text = "${formatBytesFa(updateState.bytesDownloaded)} از ${formatBytesFa(updateState.totalBytesToDownload)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                                    )
                                }
                            }
                            is PlayUpdateUiState.Downloaded -> {
                                Text(
                                    text = "نسخه جدید آماده نصب است",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                Text(
                                    text = "برای اعمال تغییرات، برنامه را بازآغاز کنید.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                                )
                            }
                            else -> Unit
                        }
                    }
                    when (updateState) {
                        is PlayUpdateUiState.Available -> TextButton(onClick = onStartUpdate) { Text("دانلود") }
                        is PlayUpdateUiState.Downloaded -> Button(onClick = onCompleteUpdate) { Text("نصب") }
                        else -> Unit
                    }
                }
                if (updateState is PlayUpdateUiState.Downloading) {
                    if (updateState.totalBytesToDownload > 0L) {
                        LinearProgressIndicator(progress = { updateState.progressFraction }, modifier = Modifier.fillMaxWidth())
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}
