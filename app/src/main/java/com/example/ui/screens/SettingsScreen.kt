package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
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
import com.example.data.TtsUiState
import com.example.data.formatBytesFa
import com.example.engine3d.SignAvatar3DStage
import com.example.model.AppAccentTheme
import com.example.model.AppSettings
import com.example.model.AvatarHeadStyle
import com.example.model.AvatarOutfitTheme
import com.example.model.CameraPreset
import com.example.model.CharacterGender
import com.example.model.CharacterPreset
import com.example.model.CharacterRenderPipeline
import com.example.model.CharacterVisualStyle
import com.example.model.EyeColor
import com.example.model.HairColor
import com.example.model.LightingMood
import com.example.model.SignWord
import com.example.model.SkinTone
import com.example.model.StudioBackdropStyle
import com.example.model.TextScaleOption
import com.example.model.TtsMode
import com.example.ui.components.CharacterPresetGallery
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    activeSign: SignWord,
    progress: Float,
    cameraPreset: CameraPreset,
    settings: AppSettings,
    onDarkThemeChanged: (Boolean) -> Unit,
    onAppAccentChanged: (AppAccentTheme) -> Unit,
    onTextScaleChanged: (TextScaleOption) -> Unit,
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
    onClearRecentSearches: () -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var statusBanner by remember { mutableStateOf<String?>(null) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val wideLayout = maxWidth >= 700.dp

        if (wideLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SignAvatar3DStage(
                    activeSign = activeSign,
                    progress = progress,
                    settings = settings,
                    cameraPreset = cameraPreset,
                    onResetCamera = onResetCamera,
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight(),
                )
                SettingsControlsList(
                    settings = settings,
                    statusBanner = statusBanner,
                    onDarkThemeChanged = onDarkThemeChanged,
                    onAppAccentChanged = onAppAccentChanged,
                    onTextScaleChanged = onTextScaleChanged,
                    onSpeedChanged = onSpeedChanged,
                    onAnimationSmoothnessChanged = onAnimationSmoothnessChanged,
                    onLoopChanged = onLoopChanged,
                    onMirrorModeChanged = onMirrorModeChanged,
                    onMotionTrailsChanged = onMotionTrailsChanged,
                    onTrailIntensityChanged = onTrailIntensityChanged,
                    onStudioGridChanged = onStudioGridChanged,
                    onHudLabelsChanged = onHudLabelsChanged,
                    onHighQualityChanged = onHighQualityChanged,
                    onSelectCharacterPreset = onSelectCharacterPreset,
                    onCharacterGenderChanged = onCharacterGenderChanged,
                    onCharacterStyleChanged = onCharacterStyleChanged,
                    onRenderPipelineChanged = onRenderPipelineChanged,
                    ttsState = ttsState,
                    onTtsModeChanged = onTtsModeChanged,
                    onTtsAutoSpeakChanged = onTtsAutoSpeakChanged,
                    onTtsSpeechRateChanged = onTtsSpeechRateChanged,
                    onTestSpeakPersian = onTestSpeakPersian,
                    onStopSpeaking = onStopSpeaking,
                    playUpdateState = playUpdateState,
                    onAutoCheckPlayUpdatesChanged = onAutoCheckPlayUpdatesChanged,
                    onCheckPlayUpdates = onCheckPlayUpdates,
                    onStartPlayUpdate = onStartPlayUpdate,
                    onCompletePlayUpdate = onCompletePlayUpdate,
                    onCameraFrontDefaultChanged = onCameraFrontDefaultChanged,
                    onCameraAutoScanIntervalChanged = onCameraAutoScanIntervalChanged,
                    onVideoMaxKeyframesChanged = onVideoMaxKeyframesChanged,
                    onOpenCameraGallery = onOpenCameraGallery,
                    onOutfitThemeChanged = onOutfitThemeChanged,
                    onSkinToneChanged = onSkinToneChanged,
                    onHairColorChanged = onHairColorChanged,
                    onEyeColorChanged = onEyeColorChanged,
                    onHeadStyleChanged = onHeadStyleChanged,
                    onLightingMoodChanged = onLightingMoodChanged,
                    onBackdropStyleChanged = onBackdropStyleChanged,
                    onCameraPresetChanged = onCameraPresetChanged,
                    onClearRecentSearches = {
                        onClearRecentSearches()
                        statusBanner = "تاریخچه جست‌وجوهای اخیر پاک شد."
                    },
                    onResetDefaults = {
                        onResetDefaults()
                        statusBanner = "همه تنظیمات به حالت پیش‌فرض بازگشت."
                    },
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight(),
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                // Live persistent 3D preview right above controls so every change reflects immediately
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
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

                SettingsControlsList(
                    settings = settings,
                    statusBanner = statusBanner,
                    onDarkThemeChanged = onDarkThemeChanged,
                    onAppAccentChanged = onAppAccentChanged,
                    onTextScaleChanged = onTextScaleChanged,
                    onSpeedChanged = onSpeedChanged,
                    onAnimationSmoothnessChanged = onAnimationSmoothnessChanged,
                    onLoopChanged = onLoopChanged,
                    onMirrorModeChanged = onMirrorModeChanged,
                    onMotionTrailsChanged = onMotionTrailsChanged,
                    onTrailIntensityChanged = onTrailIntensityChanged,
                    onStudioGridChanged = onStudioGridChanged,
                    onHudLabelsChanged = onHudLabelsChanged,
                    onHighQualityChanged = onHighQualityChanged,
                    onSelectCharacterPreset = onSelectCharacterPreset,
                    onCharacterGenderChanged = onCharacterGenderChanged,
                    onCharacterStyleChanged = onCharacterStyleChanged,
                    onRenderPipelineChanged = onRenderPipelineChanged,
                    ttsState = ttsState,
                    onTtsModeChanged = onTtsModeChanged,
                    onTtsAutoSpeakChanged = onTtsAutoSpeakChanged,
                    onTtsSpeechRateChanged = onTtsSpeechRateChanged,
                    onTestSpeakPersian = onTestSpeakPersian,
                    onStopSpeaking = onStopSpeaking,
                    playUpdateState = playUpdateState,
                    onAutoCheckPlayUpdatesChanged = onAutoCheckPlayUpdatesChanged,
                    onCheckPlayUpdates = onCheckPlayUpdates,
                    onStartPlayUpdate = onStartPlayUpdate,
                    onCompletePlayUpdate = onCompletePlayUpdate,
                    onCameraFrontDefaultChanged = onCameraFrontDefaultChanged,
                    onCameraAutoScanIntervalChanged = onCameraAutoScanIntervalChanged,
                    onVideoMaxKeyframesChanged = onVideoMaxKeyframesChanged,
                    onOpenCameraGallery = onOpenCameraGallery,
                    onOutfitThemeChanged = onOutfitThemeChanged,
                    onSkinToneChanged = onSkinToneChanged,
                    onHairColorChanged = onHairColorChanged,
                    onEyeColorChanged = onEyeColorChanged,
                    onHeadStyleChanged = onHeadStyleChanged,
                    onLightingMoodChanged = onLightingMoodChanged,
                    onBackdropStyleChanged = onBackdropStyleChanged,
                    onCameraPresetChanged = onCameraPresetChanged,
                    onClearRecentSearches = {
                        onClearRecentSearches()
                        statusBanner = "تاریخچه جست‌وجوهای اخیر پاک شد."
                    },
                    onResetDefaults = {
                        onResetDefaults()
                        statusBanner = "همه تنظیمات به حالت پیش‌فرض بازگشت."
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun SettingsControlsList(
    settings: AppSettings,
    statusBanner: String?,
    onDarkThemeChanged: (Boolean) -> Unit,
    onAppAccentChanged: (AppAccentTheme) -> Unit,
    onTextScaleChanged: (TextScaleOption) -> Unit,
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
    onClearRecentSearches: () -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "تنظیمات شخصی‌سازی",
                            style = MaterialTheme.typography.headlineSmall,
                        )
                    }
                    Text(
                        text = "دوربین و گالری هوشمند، کاراکتر، شیدر MetaHuman/HDRP، نرمی حرکت، صوت فارسی و آپدیت کم‌حجم گوگل پلی (نسخه ${BuildConfig.VERSION_NAME})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (statusBanner != null) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(
                                text = statusBanner,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }

            // 0. 4-Character Dual-Style Gallery Card
            item {
                SettingsCard(title = "انتخاب کاراکتر سه‌بعدی (انسانی واقعی / انیمیشنی ۳D)") {
                    CharacterPresetGallery(
                        selectedGender = settings.characterGender,
                        selectedStyle = settings.characterStyle,
                        onSelectPreset = onSelectCharacterPreset,
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionLabel(Icons.Rounded.People, "جنسیت کاراکتر")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CharacterGender.entries.forEach { gender ->
                                FilterChip(
                                    selected = settings.characterGender == gender,
                                    onClick = { onCharacterGenderChanged(gender) },
                                    label = { Text(gender.labelFa, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier.testTag("gender_${gender.name.lowercase()}"),
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionLabel(Icons.Rounded.Style, "سبک گرافیکی مدل")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CharacterVisualStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = settings.characterStyle == style,
                                    onClick = { onCharacterStyleChanged(style) },
                                    label = { Text(style.labelFa, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                                    ),
                                    modifier = Modifier.testTag("visual_style_${style.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }
            }

            // 0.5 Character Render Shader Pipeline Card (Honest GPU Shader Profiles inspired by UE5 MetaHuman & Unity HDRP)
            item {
                SettingsCard(title = "موتور و پروفایل رندر گرافیکی کاراکترها") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CharacterRenderPipeline.entries.forEach { pipeline ->
                            val selected = settings.renderPipeline == pipeline
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                    },
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onRenderPipelineChanged(pipeline) }
                                    .testTag("pipeline_${pipeline.name.lowercase()}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = if (selected) Icons.Rounded.Check else Icons.Rounded.HighQuality,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = pipeline.labelFa,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = pipeline.subtitleFa,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "نکته فنی: هسته‌های سنگین بومی Unreal Engine و Unity به‌طور مستقیم در این برنامه اندرویدی سبک قابل تعبیه نیستند؛ بنابراین پروفایل‌های واقعی GLSL روی موتور OpenGL ES 2.0 پیاده‌سازی شده‌اند تا سبک نورپردازی، پوست SSS، بازتاب دوقلوی مو و رنگ‌بندی ACES MetaHuman و HDRP را تنها روی کاراکترها شبیه‌سازی کنند.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            // 1. Avatar Appearance Personalization Card
            item {
                SettingsCard(title = "شخصی‌سازی چهره و پوشش مدل سه‌بعدی") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionLabel(Icons.Rounded.FaceRetouchingNatural, "سبک مو یا پوشش سر")
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AvatarHeadStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = settings.headStyle == style,
                                    onClick = { onHeadStyleChanged(style) },
                                    label = { Text(style.labelFa, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier.testTag("head_style_${style.name.lowercase()}"),
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionLabel(Icons.Rounded.ColorLens, "رنگ پوست طبیعی (SSS)")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            SkinTone.entries.forEach { tone ->
                                val swatch = when (tone) {
                                    SkinTone.WARM_IVORY -> Color(0xFFF1C6A8)
                                    SkinTone.GOLDEN_OLIVE -> Color(0xFFDEB084)
                                    SkinTone.HONEY_BRONZE -> Color(0xFFC08659)
                                    SkinTone.DEEP_ESPRESSO -> Color(0xFF7D5037)
                                }
                                ColorSwatchItem(
                                    label = tone.labelFa,
                                    color = swatch,
                                    selected = settings.skinTone == tone,
                                    onClick = { onSkinToneChanged(tone) },
                                    tag = "skin_${tone.name.lowercase()}",
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionLabel(Icons.Rounded.Palette, "رنگ مو و ابرو")
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            HairColor.entries.forEach { hc ->
                                ColorSwatchItem(
                                    label = hc.labelFa,
                                    color = Color(hc.darkHex),
                                    selected = settings.hairColor == hc,
                                    onClick = { onHairColorChanged(hc) },
                                    tag = "hair_${hc.name.lowercase()}",
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionLabel(Icons.Rounded.RemoveRedEye, "رنگ عنبیه چشم")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            EyeColor.entries.forEach { ec ->
                                ColorSwatchItem(
                                    label = ec.labelFa,
                                    color = Color(ec.innerHex),
                                    selected = settings.eyeColor == ec,
                                    onClick = { onEyeColorChanged(ec) },
                                    tag = "eye_${ec.name.lowercase()}",
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionLabel(Icons.Rounded.Palette, "رنگ لباس استودیویی")
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AvatarOutfitTheme.entries.forEach { theme ->
                                FilterChip(
                                    selected = settings.outfitTheme == theme,
                                    onClick = { onOutfitThemeChanged(theme) },
                                    label = { Text(theme.labelFa, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    ),
                                    modifier = Modifier.testTag("outfit_${theme.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }
            }

            // 2. Studio Lighting, Backdrop & Camera Card
            item {
                SettingsCard(title = "استودیو، نورپردازی و دوربین") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionLabel(Icons.Rounded.LightMode, "حالت نورپردازی سه‌نقطه‌ای")
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            LightingMood.entries.forEach { mood ->
                                FilterChip(
                                    selected = settings.lightingMood == mood,
                                    onClick = { onLightingMoodChanged(mood) },
                                    label = { Text(mood.labelFa, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier.testTag("lighting_${mood.name.lowercase()}"),
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionLabel(Icons.Rounded.Wallpaper, "پس‌زمینه استودیو (Cyclorama)")
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            StudioBackdropStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = settings.backdropStyle == style,
                                    onClick = { onBackdropStyleChanged(style) },
                                    label = { Text(style.labelFa, style = MaterialTheme.typography.labelMedium) },
                                    modifier = Modifier.testTag("backdrop_${style.name.lowercase()}"),
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionLabel(Icons.Rounded.Videocam, "زاویه دوربین پیش‌فرض")
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CameraPreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = settings.cameraPreset == preset,
                                    onClick = { onCameraPresetChanged(preset) },
                                    label = { Text(preset.labelFa, style = MaterialTheme.typography.labelMedium) },
                                    modifier = Modifier.testTag("cam_preset_${preset.name.lowercase()}"),
                                )
                            }
                        }
                    }

                    SettingToggleRow(
                        icon = Icons.Rounded.Flip,
                        title = "حالت آینه‌ای برای تمرین",
                        subtitle = "تصویر به‌صورت افقی قرینه می‌شود تا دست خود را مانند آینه هماهنگ کنید",
                        checked = settings.mirrorMode,
                        onCheckedChange = onMirrorModeChanged,
                        tag = "setting_mirror_mode",
                    )
                    SettingToggleRow(
                        icon = Icons.Rounded.Timeline,
                        title = "نمایش رد نورانی حرکت دست‌ها",
                        subtitle = "ردیابی مسیر سه‌بعدی دست در فضا",
                        checked = settings.showMotionTrails,
                        onCheckedChange = onMotionTrailsChanged,
                        tag = "setting_trails",
                    )

                    if (settings.showMotionTrails) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("شدت درخشش و ضخامت مسیر حرکت", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "${(settings.trailIntensity * 100).roundToInt()}٪",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                            Slider(
                                value = settings.trailIntensity,
                                onValueChange = onTrailIntensityChanged,
                                valueRange = 0.25f..1.5f,
                                modifier = Modifier.testTag("setting_trail_intensity"),
                            )
                        }
                    }

                    SettingToggleRow(Icons.Rounded.GridOn, "نمایش حلقه‌های کف استودیو", "کمک به درک عمق هنگام چرخش ۳۶۰ درجه", settings.showStudioGrid, onStudioGridChanged, "setting_grid")
                    SettingToggleRow(Icons.Rounded.Label, "نمایش برچسب‌های روی صحنه", "واژه فعال، حالت چهره و راهنمای زوم", settings.showHudLabels, onHudLabelsChanged, "setting_hud")
                    SettingToggleRow(Icons.Rounded.HighQuality, "جزئیات میکرو-بافت پوست و لباس", "منافذ پوست و بافت پارچه (روی دستگاه‌های ضعیف می‌توانید خاموش کنید)", settings.highQualityShading, onHighQualityChanged, "setting_hq")
                }
            }

            // 3. App Theme, Accessibility & Playback Card
            item {
                SettingsCard(title = "ظاهر برنامه، دسترس‌پذیری و پخش") {
                    SettingToggleRow(
                        icon = Icons.Rounded.DarkMode,
                        title = "حالت تیره برنامه",
                        subtitle = "پوسته تیره برای کاهش خستگی چشم در محیط کم‌نور",
                        checked = settings.darkTheme,
                        onCheckedChange = onDarkThemeChanged,
                        tag = "setting_dark_theme",
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionLabel(Icons.Rounded.ColorLens, "رنگ اصلی رابط کاربری")
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AppAccentTheme.entries.forEach { accent ->
                                FilterChip(
                                    selected = settings.appAccentTheme == accent,
                                    onClick = { onAppAccentChanged(accent) },
                                    label = { Text(accent.labelFa, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier.testTag("app_accent_${accent.name.lowercase()}"),
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionLabel(Icons.Rounded.FormatSize, "اندازه نوشته‌های برنامه")
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TextScaleOption.entries.forEach { scale ->
                                FilterChip(
                                    selected = settings.textScale == scale,
                                    onClick = { onTextScaleChanged(scale) },
                                    label = { Text(scale.labelFa, style = MaterialTheme.typography.labelMedium) },
                                    modifier = Modifier.testTag("text_scale_${scale.name.lowercase()}"),
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionLabel(Icons.Rounded.Speed, "سرعت اجرای انیمیشن")
                            Text(
                                text = "${((settings.playbackSpeed * 100).roundToInt() / 100f)}×",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        Slider(
                            value = settings.playbackSpeed,
                            onValueChange = onSpeedChanged,
                            valueRange = 0.3f..1.4f,
                            steps = 10,
                            modifier = Modifier.testTag("setting_playback_speed"),
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionLabel(Icons.Rounded.Timeline, "نرمی و اینرسی حرکت دست‌ها")
                            Text(
                                text = "${(settings.animationSmoothness * 100).roundToInt()}٪",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Slider(
                            value = settings.animationSmoothness,
                            onValueChange = onAnimationSmoothnessChanged,
                            valueRange = 0.5f..1.5f,
                            modifier = Modifier.testTag("setting_anim_smoothness"),
                        )
                    }

                    SettingToggleRow(Icons.Rounded.Repeat, "تکرار خودکار انیمیشن", "پخش پیوسته پس از پایان هر واژه یا جمله", settings.loopEnabled, onLoopChanged, "setting_loop")
                }
            }

            // 3.5 Persian Online & Offline TTS Card
            item {
                SettingsCard(title = "خوانش صوتی فارسی (TTS آنلاین و آفلاین)") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TtsMode.entries.forEach { mode ->
                            val selected = settings.ttsMode == mode
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onTtsModeChanged(mode) }
                                    .testTag("setting_tts_${mode.name.lowercase()}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = if (selected) Icons.Rounded.Check else Icons.Rounded.RecordVoiceOver,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = mode.labelFa,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = mode.subtitleFa,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    SettingToggleRow(
                        icon = Icons.Rounded.VolumeUp,
                        title = "خوانش خودکار پس از ترجمه",
                        subtitle = "بلافاصله پس از وارد کردن کلمه یا جمله، تلفظ فارسی پخش می‌شود",
                        checked = settings.ttsAutoSpeak,
                        onCheckedChange = onTtsAutoSpeakChanged,
                        tag = "setting_tts_auto_speak",
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionLabel(Icons.Rounded.Speed, "سرعت خوانش فارسی")
                            Text(
                                text = "${((settings.ttsSpeechRate * 100).roundToInt() / 100f)}×",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        Slider(
                            value = settings.ttsSpeechRate,
                            onValueChange = onTtsSpeechRateChanged,
                            valueRange = 0.6f..1.3f,
                            modifier = Modifier.testTag("setting_tts_rate"),
                        )
                    }

                    val isBusy = ttsState is TtsUiState.Speaking || ttsState is TtsUiState.Synthesizing
                    OutlinedButton(
                        onClick = if (isBusy) onStopSpeaking else onTestSpeakPersian,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("test_tts_button"),
                    ) {
                        Icon(
                            imageVector = if (isBusy) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            when (ttsState) {
                                is TtsUiState.Synthesizing -> "در حال تولید صدا..."
                                is TtsUiState.Speaking -> "توقف پخش صوتی"
                                else -> "آزمایش خوانش فارسی (${settings.ttsMode.shortBadgeFa})"
                            }
                        )
                    }

                    if (ttsState is TtsUiState.Error) {
                        Text(
                            text = ttsState.messageFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            // 3.7 Google Play Lightweight In-App Updates Card
            item {
                SettingsCard(title = "آپدیت کم‌حجم گوگل پلی (In-App Update)") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionLabel(Icons.Rounded.SystemUpdate, "نسخه فعلی نصب‌شده")
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50.dp),
                        ) {
                            Text(
                                text = "نسخه ${BuildConfig.VERSION_NAME} (کد ${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Text(
                        text = "به‌کمک ساختار App Bundle و آپدیت منعطف Google Play، در نسخه‌های منتشرشده فقط بخش‌های تغییرکرده به‌صورت کم‌حجم و در پس‌زمینه بدون خروج از برنامه دانلود می‌شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    SettingToggleRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "بررسی خودکار هنگام باز شدن برنامه",
                        subtitle = "اعلام آرام در صورت وجود آپدیت کم‌حجم جدید در گوگل پلی",
                        checked = settings.autoCheckPlayUpdates,
                        onCheckedChange = onAutoCheckPlayUpdatesChanged,
                        tag = "setting_auto_check_play_updates",
                    )

                    when (playUpdateState) {
                        is PlayUpdateUiState.Checking -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text(
                                    text = "در حال بررسی آخرین نسخه در گوگل پلی...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        is PlayUpdateUiState.UpToDate -> {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "برنامه به‌روز است (نسخه ${playUpdateState.currentVersionName} • کد ${playUpdateState.currentVersionCode}).",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                        is PlayUpdateUiState.Available -> {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "آپدیت کم‌حجم جدید در دسترس است (کد نسخه ${playUpdateState.availableVersionCode}).",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                    Button(
                                        onClick = onStartPlayUpdate,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_start_update_button"),
                                    ) {
                                        Text("دانلود آپدیت کم‌حجم در پس‌زمینه")
                                    }
                                }
                            }
                        }
                        is PlayUpdateUiState.Downloading -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                val pct = (playUpdateState.progressFraction * 100).toInt()
                                Text(
                                    text = if (playUpdateState.totalBytesToDownload > 0L) {
                                        "در حال دانلود: $pct٪ (${formatBytesFa(playUpdateState.bytesDownloaded)} از ${formatBytesFa(playUpdateState.totalBytesToDownload)})"
                                    } else {
                                        "در حال دانلود آپدیت از گوگل پلی..."
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                if (playUpdateState.totalBytesToDownload > 0L) {
                                    LinearProgressIndicator(
                                        progress = { playUpdateState.progressFraction },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                } else {
                                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                        is PlayUpdateUiState.Downloaded -> {
                            Button(
                                onClick = onCompletePlayUpdate,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_install_update_button"),
                            ) {
                                Text("نصب آپدیت دانلودشده و راه‌اندازی مجدد")
                            }
                        }
                        is PlayUpdateUiState.Installed -> {
                            Text(
                                text = "آپدیت با موفقیت نصب شد.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        is PlayUpdateUiState.Unavailable -> {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = playUpdateState.reasonFa,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }
                        is PlayUpdateUiState.Error -> {
                            Text(
                                text = playUpdateState.messageFa,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                        PlayUpdateUiState.Idle -> Unit
                    }

                    OutlinedButton(
                        onClick = onCheckPlayUpdates,
                        enabled = playUpdateState !is PlayUpdateUiState.Checking && playUpdateState !is PlayUpdateUiState.Downloading,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("check_play_update_button"),
                    ) {
                        Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("بررسی آپدیت کم‌حجم گوگل پلی")
                    }
                }
            }

            // 3.5. AI Vision Camera & Gallery Recognition
            item {
                SettingsCard(title = "تشخیص دوربین و گالری (بینایی هوش مصنوعی)") {
                    Text(
                        text = "تنظیمات پیش‌فرض تشخیص زنده حرکات چهره، دست و بدن با دوربین و تحلیل عکس و فیلم از گالری (با انتخابگر امن اندروید و بدون مجوز دسترسی به حافظه).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("شروع پیش‌فرض با دوربین جلو (سلفی)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "مناسب تمرین روبه‌روی دوربین؛ در حین اجرا هم قابل جابه‌جایی است.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = settings.cameraFrontDefault,
                            onCheckedChange = onCameraFrontDefaultChanged,
                            modifier = Modifier.testTag("camera_front_default_switch"),
                        )
                    }

                    SectionLabel(Icons.Rounded.Timer, "بازه اسکن خودکار دوربین زنده")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(3, 4, 6, 8).forEach { seconds ->
                            val selected = settings.cameraAutoScanIntervalSec == seconds
                            FilterChip(
                                selected = selected,
                                onClick = { onCameraAutoScanIntervalChanged(seconds) },
                                label = { Text("هر $seconds ثانیه") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                                modifier = Modifier.testTag("autoscan_interval_${seconds}s"),
                            )
                        }
                    }

                    SectionLabel(Icons.Rounded.PhotoLibrary, "تعداد فریم کلیدی برای ترجمه فیلم‌های گالری")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(4, 6, 8).forEach { count ->
                            val selected = settings.videoMaxKeyframes == count
                            FilterChip(
                                selected = selected,
                                onClick = { onVideoMaxKeyframesChanged(count) },
                                label = { Text("$count فریم") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                ),
                                modifier = Modifier.testTag("video_keyframes_$count"),
                            )
                        }
                    }

                    Button(
                        onClick = onOpenCameraGallery,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_open_camera_gallery_button"),
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("باز کردن دوربین و گالری هوشمند")
                    }
                }
            }

            // 4. Offline Info & Management Actions
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text(
                            text = "تمام تنظیمات شخصی‌سازی شما به‌صورت کاملاً آفلاین و دائمی روی گوشی ذخیره می‌شوند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onClearRecentSearches,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("clear_history_button"),
                    ) {
                        Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("پاک کردن تاریخچه جست‌وجوهای اخیر")
                    }

                    OutlinedButton(
                        onClick = onResetDefaults,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_settings_button"),
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("بازنشانی همه تنظیمات به حالت پیش‌فرض")
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
            content()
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
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Text(text, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun ColorSwatchItem(
    label: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(tag),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(color)
                .border(
                    width = if (selected) 3.dp else 1.2.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "انتخاب شده",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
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
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(tag))
    }
}
