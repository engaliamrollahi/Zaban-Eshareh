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
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import com.example.engine3d.SignAvatar3DStage
import com.example.model.AppAccentTheme
import com.example.model.AppSettings
import com.example.model.AvatarHeadStyle
import com.example.model.AvatarOutfitTheme
import com.example.model.CameraPreset
import com.example.model.EyeColor
import com.example.model.HairColor
import com.example.model.LightingMood
import com.example.model.SignWord
import com.example.model.SkinTone
import com.example.model.StudioBackdropStyle
import com.example.model.TextScaleOption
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
    onLoopChanged: (Boolean) -> Unit,
    onMirrorModeChanged: (Boolean) -> Unit,
    onMotionTrailsChanged: (Boolean) -> Unit,
    onTrailIntensityChanged: (Float) -> Unit,
    onStudioGridChanged: (Boolean) -> Unit,
    onHudLabelsChanged: (Boolean) -> Unit,
    onHighQualityChanged: (Boolean) -> Unit,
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
                    onLoopChanged = onLoopChanged,
                    onMirrorModeChanged = onMirrorModeChanged,
                    onMotionTrailsChanged = onMotionTrailsChanged,
                    onTrailIntensityChanged = onTrailIntensityChanged,
                    onStudioGridChanged = onStudioGridChanged,
                    onHudLabelsChanged = onHudLabelsChanged,
                    onHighQualityChanged = onHighQualityChanged,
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
                    onLoopChanged = onLoopChanged,
                    onMirrorModeChanged = onMirrorModeChanged,
                    onMotionTrailsChanged = onMotionTrailsChanged,
                    onTrailIntensityChanged = onTrailIntensityChanged,
                    onStudioGridChanged = onStudioGridChanged,
                    onHudLabelsChanged = onHudLabelsChanged,
                    onHighQualityChanged = onHighQualityChanged,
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
    onLoopChanged: (Boolean) -> Unit,
    onMirrorModeChanged: (Boolean) -> Unit,
    onMotionTrailsChanged: (Boolean) -> Unit,
    onTrailIntensityChanged: (Float) -> Unit,
    onStudioGridChanged: (Boolean) -> Unit,
    onHudLabelsChanged: (Boolean) -> Unit,
    onHighQualityChanged: (Boolean) -> Unit,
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
                        text = "هر تغییر بلافاصله روی مدل انسانی سه‌بعدی بالا و ظاهر کل برنامه اعمال می‌شود (نسخه ${BuildConfig.VERSION_NAME})",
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
                            SectionLabel(Icons.Rounded.Speed, "سرعت اجرای پیش‌فرض")
                            Text(
                                text = "${((settings.playbackSpeed * 100).roundToInt() / 100f)}×",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        Slider(
                            value = settings.playbackSpeed,
                            onValueChange = onSpeedChanged,
                            valueRange = 0.4f..1.6f,
                            steps = 5,
                            modifier = Modifier.testTag("setting_playback_speed"),
                        )
                    }

                    SettingToggleRow(Icons.Rounded.Repeat, "تکرار خودکار انیمیشن", "پخش پیوسته پس از پایان هر واژه یا جمله", settings.loopEnabled, onLoopChanged, "setting_loop")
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
