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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CameraGalleryScreen
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TranslatorScreen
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

private data class NavTabSpec(
    val tab: MainTab,
    val labelRes: Int,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
)

private val navTabs = listOf(
    NavTabSpec(MainTab.TRANSLATOR, R.string.tab_translator, Icons.Rounded.Translate, Icons.Outlined.Translate),
    NavTabSpec(MainTab.DICTIONARY, R.string.tab_dictionary, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    NavTabSpec(MainTab.GUIDE, R.string.tab_guide, Icons.Rounded.School, Icons.Outlined.School),
    NavTabSpec(MainTab.SETTINGS, R.string.tab_settings, Icons.Rounded.Settings, Icons.Outlined.Settings),
    NavTabSpec(MainTab.ABOUT, R.string.tab_about, Icons.Rounded.Info, Icons.Outlined.Info),
)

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

    val updateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        viewModel.playUpdateManager.onUpdateResult(result.resultCode)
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

    // Support system back button returning to Translator from secondary tabs
    BackHandler(enabled = !state.isCameraGalleryOpen && state.currentTab != MainTab.TRANSLATOR) {
        viewModel.selectTab(MainTab.TRANSLATOR)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val showChrome = !state.isCameraGalleryOpen

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail && showChrome) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        navTabs.forEach { spec ->
                            val selected = state.currentTab == spec.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(spec.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) spec.activeIcon else spec.inactiveIcon,
                                        contentDescription = stringResource(spec.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(spec.labelRes),
                                        maxLines = 1,
                                    )
                                },
                                modifier = Modifier.testTag("nav_${spec.tab.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail && showChrome) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        navTabs.forEach { spec ->
                            val selected = state.currentTab == spec.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(spec.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) spec.activeIcon else spec.inactiveIcon,
                                        contentDescription = stringResource(spec.labelRes),
                                    )
                                },
                                label = { Text(stringResource(spec.labelRes)) },
                                modifier = Modifier.testTag("nav_rail_${spec.tab.route}"),
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    if (showChrome) {
                        PlayUpdateFloatingBanner(
                            updateState = playUpdateState,
                            onStartUpdate = { viewModel.playUpdateManager.startUpdate(updateLauncher) },
                            onCompleteUpdate = viewModel::completePlayUpdate,
                        )
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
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
                            )
                        } else {
                        Crossfade(
                            targetState = state.currentTab,
                            label = "main_tab_crossfade",
                        ) { tab ->
                        when (tab) {
                            MainTab.TRANSLATOR -> TranslatorScreen(
                                state = state,
                                settings = settings,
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
                            )
                            MainTab.GUIDE -> GuideScreen()
                            MainTab.SETTINGS -> SettingsScreen(
                                activeSign = state.activeSign,
                                progress = state.progress,
                                cameraPreset = state.cameraPreset,
                                settings = settings,
                                onDarkThemeChanged = viewModel::setDarkTheme,
                                onAppAccentChanged = viewModel::setAppAccentTheme,
                                onTextScaleChanged = viewModel::setTextScale,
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
                                onClearRecentSearches = viewModel::clearRecentSearches,
                                onResetDefaults = viewModel::resetAllSettings,
                            )
                            MainTab.ABOUT -> AboutScreen()
                        }
                        }
                        }
                    }
                }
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
                                    text = "کد نسخه ${updateState.availableVersionCode} • دریافت پس‌زمینه بدون خروج از برنامه",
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
                        is PlayUpdateUiState.Available -> {
                            TextButton(
                                onClick = onStartUpdate,
                                modifier = Modifier.testTag("banner_start_update_button"),
                            ) {
                                Text("دانلود")
                            }
                        }
                        is PlayUpdateUiState.Downloaded -> {
                            Button(
                                onClick = onCompleteUpdate,
                                modifier = Modifier.testTag("banner_install_update_button"),
                            ) {
                                Text("نصب")
                            }
                        }
                        else -> Unit
                    }
                }
                if (updateState is PlayUpdateUiState.Downloading) {
                    if (updateState.totalBytesToDownload > 0L) {
                        LinearProgressIndicator(
                            progress = { updateState.progressFraction },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}
