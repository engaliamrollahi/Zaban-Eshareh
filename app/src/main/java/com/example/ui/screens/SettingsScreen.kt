package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.PlayUpdateUiState
import com.example.data.SaveProgressManager
import com.example.data.TtsUiState
import com.example.data.formatBytesFa
import com.example.engine3d.SignAvatar3DStage
import com.example.model.AppAccentTheme
import com.example.model.AppSaveData
import com.example.model.AppSettings
import com.example.model.AvatarHeadStyle
import com.example.model.AvatarOutfitTheme
import com.example.model.CameraPreset
import com.example.model.CharacterGender
import com.example.model.CharacterPreset
import com.example.model.CharacterRenderPipeline
import com.example.model.CharacterVisualStyle
import com.example.model.EyeColor
import com.example.model.GraphicsQualityTier
import com.example.model.HairColor
import com.example.model.LightingMood
import com.example.model.SignWord
import com.example.model.SkinTone
import com.example.model.StudioBackdropStyle
import com.example.model.TextScaleOption
import com.example.model.TtsMode
import com.example.ui.components.CharacterPresetGallery
import kotlin.math.roundToInt

private enum class SettingsFolder {
    THEME,
    GRAPHICS_CHARACTER,
    PLAYBACK_CAMERA,
    TTS_VOICE,
    SAVE_BACKUP,
    UPDATES_SYSTEM,
}

@Composable
fun SettingsScreen(
    activeSign: SignWord,
    progress: Float,
    cameraPreset: CameraPreset,
    settings: AppSettings,
    saveData: AppSaveData,
    saveBannerMessage: String?,
    onDismissSaveBanner: () -> Unit,
    onDarkThemeChanged: (Boolean) -> Unit,
    onAppAccentChanged: (AppAccentTheme) -> Unit,
    onTextScaleChanged: (TextScaleOption) -> Unit,
    onGraphicsQualityChanged: (GraphicsQualityTier) -> Unit,
    onSpeedChanged: (Float) -> Unit,
    onAnimationSmoothnessChanged: (Float) -> Unit,
    onLoopChanged: (Boolean) -> Unit,
    onMirrorModeChanged: (Boolean) -> Unit,
    onMotionTrailsChanged: (Boolean) -> Unit,
    onTrailIntensityChanged: (Float) -> Unit,
    onStudioGridChanged: (Boolean) -> Unit,
    onHudLabelsChanged: (Boolean) -> Unit,
    onHighQualityChanged: (Boolean) -> Unit,
    onSelectCharacterPreset: (CharacterPreset) -> Unit,
    onCharacterGenderChanged: (CharacterGender) -> Unit,
    onCharacterStyleChanged: (CharacterVisualStyle) -> Unit,
    onRenderPipelineChanged: (CharacterRenderPipeline) -> Unit,
    ttsState: TtsUiState,
    onTtsModeChanged: (TtsMode) -> Unit,
    onTtsAutoSpeakChanged: (Boolean) -> Unit,
    onTtsSpeechRateChanged: (Float) -> Unit,
    onTestSpeakPersian: () -> Unit,
    onStopSpeaking: () -> Unit,
    playUpdateState: PlayUpdateUiState,
    onAutoCheckPlayUpdatesChanged: (Boolean) -> Unit,
    onCheckPlayUpdates: () -> Unit,
    onStartPlayUpdate: () -> Unit,
    onCompletePlayUpdate: () -> Unit,
    onCameraFrontDefaultChanged: (Boolean) -> Unit,
    onCameraAutoScanIntervalChanged: (Int) -> Unit,
    onVideoMaxKeyframesChanged: (Int) -> Unit,
    onOpenCameraGallery: () -> Unit,
    onOutfitThemeChanged: (AvatarOutfitTheme) -> Unit,
    onSkinToneChanged: (SkinTone) -> Unit,
    onHairColorChanged: (HairColor) -> Unit,
    onEyeColorChanged: (EyeColor) -> Unit,
    onHeadStyleChanged: (AvatarHeadStyle) -> Unit,
    onLightingMoodChanged: (LightingMood) -> Unit,
    onBackdropStyleChanged: (StudioBackdropStyle) -> Unit,
    onCameraPresetChanged: (CameraPreset) -> Unit,
    onResetCamera: () -> Unit,
    onAutoSaveChanged: (Boolean) -> Unit,
    onSaveNow: () -> Unit,
    onExportSaveJson: () -> Unit,
    onImportSaveJson: () -> Unit,
    onResetSaveProgress: () -> Unit,
    onClearRecentSearches: () -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Keep one clean folder open by default (Graphics & Character) for tidy folder browsing
    var expandedFolder by remember { mutableStateOf<SettingsFolder?>(SettingsFolder.GRAPHICS_CHARACTER) }
    var localBanner by remember { mutableStateOf<String?>(null) }
    val activeBanner = saveBannerMessage ?: localBanner

    val toggleFolder: (SettingsFolder) -> Unit = { folder ->
        expandedFolder = if (expandedFolder == folder) null else folder
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val wideLayout = maxWidth >= 700.dp

        val controlsContent: @Composable (Modifier) -> Unit = { mod ->
            LazyColumn(
                modifier = mod.widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("تنظیمات پوشه‌بندی‌شده", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
                        }
                        Text(
                            text = "تم تاریک/روشن، گرافیک ۶ سطحی، کاراکتر، ذخیره بازی و آپدیت گوگل پلی — نسخه ${BuildConfig.VERSION_NAME} (کد ${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (activeBanner != null) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    localBanner = null
                                    onDismissSaveBanner()
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Text(
                                    text = activeBanner,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                // Folder 1: ظاهر و تم
                item {
                    FolderAccordionCard(
                        icon = Icons.Rounded.Palette,
                        accentColor = Color(0xFF637BF0),
                        title = "ظاهر و تم (تاریک / روشن)",
                        subtitle = "${if (settings.darkTheme) "تم تاریک" else "تم روشن"} • ${settings.appAccentTheme.labelFa} • متن ${settings.textScale.labelFa}",
                        expanded = expandedFolder == SettingsFolder.THEME,
                        tag = "folder_theme",
                        onToggle = { toggleFolder(SettingsFolder.THEME) },
                    ) {
                        SettingToggleRow(
                            icon = if (settings.darkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                            title = "تم تاریک برنامه",
                            subtitle = "تغییر رنگ پس‌زمینه آبی اصلی و تمام صفحات به حالت شب یا روز",
                            checked = settings.darkTheme,
                            onCheckedChange = onDarkThemeChanged,
                            tag = "setting_dark_theme",
                        )

                        SectionLabel(Icons.Rounded.ColorLens, "رنگ اصلی رابط کاربری")
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AppAccentTheme.entries.forEach { accent ->
                                FilterChip(
                                    selected = settings.appAccentTheme == accent,
                                    onClick = { onAppAccentChanged(accent) },
                                    label = { Text(accent.labelFa) },
                                    modifier = Modifier.testTag("app_accent_${accent.name.lowercase()}"),
                                )
                            }
                        }

                        SectionLabel(Icons.Rounded.FormatSize, "اندازه نوشته‌های برنامه")
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TextScaleOption.entries.forEach { scale ->
                                FilterChip(
                                    selected = settings.textScale == scale,
                                    onClick = { onTextScaleChanged(scale) },
                                    label = { Text(scale.labelFa) },
                                    modifier = Modifier.testTag("text_scale_${scale.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }

                // Folder 2: کیفیت گرافیک و کاراکتر
                item {
                    FolderAccordionCard(
                        icon = Icons.Rounded.Face,
                        accentColor = Color(0xFF1BBFA6),
                        title = "کیفیت گرافیک و کاراکتر",
                        subtitle = "گرافیک: ${settings.graphicsQuality.labelFa} • ${settings.characterStyle.labelFa}",
                        expanded = expandedFolder == SettingsFolder.GRAPHICS_CHARACTER,
                        tag = "folder_graphics_character",
                        onToggle = { toggleFolder(SettingsFolder.GRAPHICS_CHARACTER) },
                    ) {
                        // 6-Level Graphics Quality Tier Selector (خیلی پایین → ماکسیمم)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                SectionLabel(Icons.Rounded.HighQuality, "کیفیت گرافیک صحنه")
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(50.dp),
                                ) {
                                    Text(
                                        text = settings.graphicsQuality.labelFa,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    )
                                }
                            }
                            Slider(
                                value = settings.graphicsQuality.levelIndex.toFloat(),
                                onValueChange = { raw ->
                                    val idx = raw.roundToInt().coerceIn(0, GraphicsQualityTier.entries.lastIndex)
                                    onGraphicsQualityChanged(GraphicsQualityTier.entries[idx])
                                },
                                valueRange = 0f..GraphicsQualityTier.entries.lastIndex.toFloat(),
                                steps = GraphicsQualityTier.entries.size - 2,
                                modifier = Modifier.testTag("graphics_quality_slider"),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                GraphicsQualityTier.entries.forEach { tier ->
                                    FilterChip(
                                        selected = settings.graphicsQuality == tier,
                                        onClick = { onGraphicsQualityChanged(tier) },
                                        label = { Text(tier.shortBadgeFa, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                        modifier = Modifier.testTag("quality_${tier.name.lowercase()}"),
                                    )
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = settings.graphicsQuality.subtitleFa,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }

                        SectionLabel(Icons.Rounded.People, "انتخاب کاراکتر (واقعی / انیمیشنی ۳D)")
                        CharacterPresetGallery(
                            selectedGender = settings.characterGender,
                            selectedStyle = settings.characterStyle,
                            onSelectPreset = onSelectCharacterPreset,
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CharacterGender.entries.forEach { gender ->
                                FilterChip(
                                    selected = settings.characterGender == gender,
                                    onClick = { onCharacterGenderChanged(gender) },
                                    label = { Text(gender.labelFa) },
                                    modifier = Modifier.testTag("gender_${gender.name.lowercase()}"),
                                )
                            }
                            CharacterVisualStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = settings.characterStyle == style,
                                    onClick = { onCharacterStyleChanged(style) },
                                    label = { Text(style.labelFa) },
                                    modifier = Modifier.testTag("visual_style_${style.name.lowercase()}"),
                                )
                            }
                        }

                        SectionLabel(Icons.Rounded.Style, "پروفایل شیدر و نور کاراکتر")
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            CharacterRenderPipeline.entries.forEach { pipeline ->
                                val selected = settings.renderPipeline == pipeline
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(
                                        width = if (selected) 1.8.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onRenderPipelineChanged(pipeline) }
                                        .testTag("pipeline_${pipeline.name.lowercase()}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (selected) Icons.Rounded.Check else Icons.Rounded.HighQuality,
                                            contentDescription = null,
                                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(pipeline.labelFa, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                            Text(pipeline.subtitleFa, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }

                        SectionLabel(Icons.Rounded.Palette, "تم رنگ لباس استودیویی")
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AvatarOutfitTheme.entries.forEach { theme ->
                                FilterChip(
                                    selected = settings.outfitTheme == theme,
                                    onClick = { onOutfitThemeChanged(theme) },
                                    label = { Text(theme.labelFa) },
                                    modifier = Modifier.testTag("outfit_${theme.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }

                // Folder 3: پخش، انیمیشن و دوربین
                item {
                    FolderAccordionCard(
                        icon = Icons.Rounded.PlayCircle,
                        accentColor = Color(0xFFE04885),
                        title = "پخش، انیمیشن و دوربین",
                        subtitle = "سرعت ${((settings.playbackSpeed * 100).roundToInt() / 100f)}× • دوربین ${settings.cameraPreset.labelFa}",
                        expanded = expandedFolder == SettingsFolder.PLAYBACK_CAMERA,
                        tag = "folder_playback_camera",
                        onToggle = { toggleFolder(SettingsFolder.PLAYBACK_CAMERA) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionLabel(Icons.Rounded.Speed, "سرعت اجرای انیمیشن")
                            Text("${((settings.playbackSpeed * 100).roundToInt() / 100f)}×", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = settings.playbackSpeed,
                            onValueChange = onSpeedChanged,
                            valueRange = 0.3f..1.4f,
                            steps = 10,
                            modifier = Modifier.testTag("setting_playback_speed"),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionLabel(Icons.Rounded.Timeline, "نرمی و پیوستگی حرکت دست‌ها")
                            Text("${(settings.animationSmoothness * 100).roundToInt()}٪", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = settings.animationSmoothness,
                            onValueChange = onAnimationSmoothnessChanged,
                            valueRange = 0.5f..1.5f,
                            modifier = Modifier.testTag("setting_anim_smoothness"),
                        )

                        SettingToggleRow(Icons.Rounded.Repeat, "تکرار خودکار انیمیشن", "پخش پیوسته اشاره پس از پایان", settings.loopEnabled, onLoopChanged, "setting_loop")
                        SettingToggleRow(Icons.Rounded.Flip, "حالت آینه‌ای برای تمرین", "قرینه افقی جهت هماهنگی آسان‌تر دست", settings.mirrorMode, onMirrorModeChanged, "setting_mirror_mode")
                        SettingToggleRow(Icons.Rounded.Timeline, "رد نورانی حرکت دست‌ها", "نمایش قوس حرکت دست در فضا", settings.showMotionTrails, onMotionTrailsChanged, "setting_trails")

                        if (settings.showMotionTrails) {
                            Slider(
                                value = settings.trailIntensity,
                                onValueChange = onTrailIntensityChanged,
                                valueRange = 0.25f..1.5f,
                                modifier = Modifier.testTag("setting_trail_intensity"),
                            )
                        }

                        SettingToggleRow(Icons.Rounded.GridOn, "شبکه کف استودیو (پیش‌نمایش)", "کمک به درک عمق در پیش‌نمایش تنظیمات", settings.showStudioGrid, onStudioGridChanged, "setting_grid")
                        SettingToggleRow(Icons.Rounded.Label, "برچسب‌های روی پیش‌نمایش", "نام اشاره و حالت چهره روی کادر پیش‌نمایش", settings.showHudLabels, onHudLabelsChanged, "setting_hud")
                        SettingToggleRow(Icons.Rounded.HighQuality, "جزئیات میکرو-بافت دست و لباس", "خطوط کف دست و سایه‌زنی بافت پارچه", settings.highQualityShading, onHighQualityChanged, "setting_hq")

                        SectionLabel(Icons.Rounded.LightMode, "حالت نورپردازی")
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            LightingMood.entries.forEach { mood ->
                                FilterChip(
                                    selected = settings.lightingMood == mood,
                                    onClick = { onLightingMoodChanged(mood) },
                                    label = { Text(mood.labelFa) },
                                )
                            }
                        }

                        SectionLabel(Icons.Rounded.Wallpaper, "پس‌زمینه پیش‌نمایش استودیو")
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            StudioBackdropStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = settings.backdropStyle == style,
                                    onClick = { onBackdropStyleChanged(style) },
                                    label = { Text(style.labelFa) },
                                )
                            }
                        }

                        SectionLabel(Icons.Rounded.Videocam, "زاویه دوربین پیش‌فرض")
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CameraPreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = settings.cameraPreset == preset,
                                    onClick = { onCameraPresetChanged(preset) },
                                    label = { Text(preset.labelFa) },
                                )
                            }
                        }

                        SettingToggleRow(Icons.Rounded.CameraAlt, "شروع با دوربین جلو (سلفی)", "مناسب تمرین روبه‌روی دوربین زنده", settings.cameraFrontDefault, onCameraFrontDefaultChanged, "camera_front_default_switch")

                        SectionLabel(Icons.Rounded.Timer, "بازه اسکن خودکار دوربین")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(3, 4, 6, 8).forEach { sec ->
                                FilterChip(
                                    selected = settings.cameraAutoScanIntervalSec == sec,
                                    onClick = { onCameraAutoScanIntervalChanged(sec) },
                                    label = { Text("$sec ثانیه") },
                                )
                            }
                        }

                        SectionLabel(Icons.Rounded.PhotoLibrary, "فریم کلیدی ویدیوهای گالری")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(4, 6, 8).forEach { count ->
                                FilterChip(
                                    selected = settings.videoMaxKeyframes == count,
                                    onClick = { onVideoMaxKeyframesChanged(count) },
                                    label = { Text("$count فریم") },
                                )
                            }
                        }

                        Button(
                            onClick = onOpenCameraGallery,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_open_camera_gallery_button"),
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("باز کردن دوربین و گالری هوشمند")
                        }
                    }
                }

                // Folder 4: صوت فارسی (TTS)
                item {
                    FolderAccordionCard(
                        icon = Icons.Rounded.RecordVoiceOver,
                        accentColor = Color(0xFF21A4E3),
                        title = "صوت فارسی (TTS آنلاین و آفلاین)",
                        subtitle = settings.ttsMode.shortBadgeFa,
                        expanded = expandedFolder == SettingsFolder.TTS_VOICE,
                        tag = "folder_tts",
                        onToggle = { toggleFolder(SettingsFolder.TTS_VOICE) },
                    ) {
                        TtsMode.entries.forEach { mode ->
                            val selected = settings.ttsMode == mode
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(if (selected) 1.8.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onTtsModeChanged(mode) }
                                    .testTag("setting_tts_${mode.name.lowercase()}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = if (selected) Icons.Rounded.Check else Icons.Rounded.RecordVoiceOver,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(mode.labelFa, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text(mode.subtitleFa, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                        SettingToggleRow(Icons.Rounded.VolumeUp, "خوانش خودکار پس از ترجمه", "پخش تلفظ فارسی بلافاصله بعد از نمایش اشاره", settings.ttsAutoSpeak, onTtsAutoSpeakChanged, "setting_tts_auto_speak")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionLabel(Icons.Rounded.Speed, "سرعت خوانش فارسی")
                            Text("${((settings.ttsSpeechRate * 100).roundToInt() / 100f)}×", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(value = settings.ttsSpeechRate, onValueChange = onTtsSpeechRateChanged, valueRange = 0.6f..1.3f, modifier = Modifier.testTag("setting_tts_rate"))

                        val isBusy = ttsState is TtsUiState.Speaking || ttsState is TtsUiState.Synthesizing
                        OutlinedButton(
                            onClick = if (isBusy) onStopSpeaking else onTestSpeakPersian,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("test_tts_button"),
                        ) {
                            Icon(if (isBusy) Icons.Rounded.Stop else Icons.Rounded.VolumeUp, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(if (isBusy) "توقف پخش صوتی" else "آزمایش خوانش فارسی (${settings.ttsMode.shortBadgeFa})")
                        }
                    }
                }

                // Folder 5: ذخیره و پشتیبان‌گیری بازی (Game Save System!)
                item {
                    FolderAccordionCard(
                        icon = Icons.Rounded.Save,
                        accentColor = Color(0xFF47B86E),
                        title = "ذخیره بازی و پیشرفت یادگیری",
                        subtitle = "سطح ${saveData.level} • ${saveData.xp} امتیاز • ${saveData.practicedCount} تمرین",
                        expanded = expandedFolder == SettingsFolder.SAVE_BACKUP,
                        tag = "folder_save_backup",
                        onToggle = { toggleFolder(SettingsFolder.SAVE_BACKUP) },
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("سطح یادگیری ${saveData.level}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                    Text("${saveData.xpInCurrentLevel} / ${saveData.xpPerLevel} XP", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                }
                                LinearProgressIndicator(
                                    progress = { saveData.progressToNextLevel },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("تمرین‌ها: ${saveData.practicedCount}", style = MaterialTheme.typography.labelSmall)
                                    Text("استمرار روزانه: ${saveData.streakDays} روز", style = MaterialTheme.typography.labelSmall)
                                    Text("کل امتیاز: ${saveData.xp}", style = MaterialTheme.typography.labelSmall)
                                }
                                Text(
                                    text = "آخرین ذخیره: ${SaveProgressManager.formatSavedTimeFa(saveData.lastSavedMs)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                )
                            }
                        }

                        SettingToggleRow(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "ذخیره خودکار پیشرفت",
                            subtitle = "امتیاز، سطح، تنظیمات و تاریخچه گفتگو خودکار ذخیره می‌شوند",
                            checked = saveData.autoSaveEnabled,
                            onCheckedChange = onAutoSaveChanged,
                            tag = "setting_auto_save",
                        )

                        Button(
                            onClick = onSaveNow,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_progress_now_button"),
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("ذخیره فوری پیشرفت")
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = onExportSaveJson,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("export_save_button"),
                            ) {
                                Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("خروجی فایل")
                            }
                            OutlinedButton(
                                onClick = onImportSaveJson,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("import_save_button"),
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("بازیابی فایل")
                            }
                        }

                        OutlinedButton(
                            onClick = onResetSaveProgress,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_save_progress_button"),
                        ) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("بازنشانی امتیاز و پیشرفت بازی")
                        }
                    }
                }

                // Folder 6: به‌روزرسانی و سیستم
                item {
                    FolderAccordionCard(
                        icon = Icons.Rounded.SystemUpdate,
                        accentColor = Color(0xFFF5B627),
                        title = "به‌روزرسانی و سیستم",
                        subtitle = "نسخه ${BuildConfig.VERSION_NAME} (کد ${BuildConfig.VERSION_CODE})",
                        expanded = expandedFolder == SettingsFolder.UPDATES_SYSTEM,
                        tag = "folder_updates_system",
                        onToggle = { toggleFolder(SettingsFolder.UPDATES_SYSTEM) },
                    ) {
                        SettingToggleRow(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "بررسی خودکار آپدیت گوگل پلی",
                            subtitle = "دانلود کم‌حجم تغییرات در پس‌زمینه بدون خروج از برنامه",
                            checked = settings.autoCheckPlayUpdates,
                            onCheckedChange = onAutoCheckPlayUpdatesChanged,
                            tag = "setting_auto_check_play_updates",
                        )

                        when (playUpdateState) {
                            is PlayUpdateUiState.Checking -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text("در حال بررسی آپدیت...", style = MaterialTheme.typography.bodySmall)
                            }
                            is PlayUpdateUiState.UpToDate -> Text(
                                "برنامه به‌روز است (نسخه ${playUpdateState.currentVersionName}).",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            is PlayUpdateUiState.Available -> Button(
                                onClick = onStartPlayUpdate,
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                            ) { Text("دانلود آپدیت کم‌حجم (کد ${playUpdateState.availableVersionCode})") }
                            is PlayUpdateUiState.Downloading -> {
                                val pct = (playUpdateState.progressFraction * 100).toInt()
                                Text("در حال دانلود: $pct٪ (${formatBytesFa(playUpdateState.bytesDownloaded)})", style = MaterialTheme.typography.labelSmall)
                                LinearProgressIndicator(progress = { playUpdateState.progressFraction }, modifier = Modifier.fillMaxWidth())
                            }
                            is PlayUpdateUiState.Downloaded -> Button(
                                onClick = onCompletePlayUpdate,
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                            ) { Text("نصب آپدیت و بازآغاز") }
                            is PlayUpdateUiState.Unavailable -> Text(playUpdateState.reasonFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            is PlayUpdateUiState.Error -> Text(playUpdateState.messageFa, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                            else -> Unit
                        }

                        OutlinedButton(
                            onClick = onCheckPlayUpdates,
                            enabled = playUpdateState !is PlayUpdateUiState.Checking && playUpdateState !is PlayUpdateUiState.Downloading,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("check_play_update_button"),
                        ) {
                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("بررسی آپدیت کم‌حجم گوگل پلی")
                        }

                        OutlinedButton(
                            onClick = {
                                onClearRecentSearches()
                                localBanner = "تاریخچه جست‌وجوهای اخیر پاک شد."
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("clear_history_button"),
                        ) {
                            Icon(Icons.Rounded.CleaningServices, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("پاک کردن تاریخچه جست‌وجوها")
                        }

                        OutlinedButton(
                            onClick = {
                                onResetDefaults()
                                localBanner = "همه تنظیمات به پیش‌فرض بازگشت."
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_settings_button"),
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("بازنشانی همه تنظیمات به پیش‌فرض")
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }

        if (wideLayout) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SignAvatar3DStage(
                    activeSign = activeSign,
                    progress = progress,
                    settings = settings,
                    cameraPreset = cameraPreset,
                    onResetCamera = onResetCamera,
                    modifier = Modifier.weight(0.95f).fillMaxHeight(),
                )
                controlsContent(Modifier.weight(1.1f).fillMaxHeight())
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    SignAvatar3DStage(
                        activeSign = activeSign,
                        progress = progress,
                        settings = settings,
                        cameraPreset = cameraPreset,
                        onResetCamera = onResetCamera,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                controlsContent(Modifier.weight(1f).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun FolderAccordionCard(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    expanded: Boolean,
    tag: String,
    onToggle: () -> Unit,
    content: @Composable () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (expanded) 1.6.dp else 1.dp,
            color = if (expanded) accentColor.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (expanded) 2.dp else 0.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag(tag),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "بستن پوشه" else "باز کردن پوشه",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(
    icon: ImageVector,
    text: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(tag))
    }
}
