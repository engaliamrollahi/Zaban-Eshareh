package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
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
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainTab
import com.example.ui.SignLanguageViewModel
import com.example.ui.screens.AboutScreen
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
    // Support system back button returning to Translator from secondary tabs
    BackHandler(enabled = state.currentTab != MainTab.TRANSLATOR) {
        viewModel.selectTab(MainTab.TRANSLATOR)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail) {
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
                if (useRail) {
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

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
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
                                onLoopChanged = viewModel::setLoopEnabled,
                                onMirrorModeChanged = viewModel::setMirrorMode,
                                onMotionTrailsChanged = viewModel::setShowMotionTrails,
                                onTrailIntensityChanged = viewModel::setTrailIntensity,
                                onStudioGridChanged = viewModel::setShowStudioGrid,
                                onHudLabelsChanged = viewModel::setShowHudLabels,
                                onHighQualityChanged = viewModel::setHighQualityShading,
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
