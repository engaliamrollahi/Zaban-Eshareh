package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppAccentTheme
import com.example.model.AppSettings
import com.example.model.AvatarHeadStyle
import com.example.model.AvatarOutfitTheme
import com.example.model.CameraPreset
import com.example.model.CharacterGender
import com.example.model.CharacterRenderPipeline
import com.example.model.CharacterVisualStyle
import com.example.model.EyeColor
import com.example.model.HairColor
import com.example.model.LightingMood
import com.example.model.SkinTone
import com.example.model.StudioBackdropStyle
import com.example.model.TextScaleOption
import com.example.model.TtsMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.signDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "persian_sign_settings"
)

class SignPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val APP_ACCENT = stringPreferencesKey("app_accent_theme")
        val TEXT_SCALE = stringPreferencesKey("text_scale")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val ANIMATION_SMOOTHNESS = floatPreferencesKey("animation_smoothness")
        val LOOP_ENABLED = booleanPreferencesKey("loop_enabled")
        val MIRROR_MODE = booleanPreferencesKey("mirror_mode")
        val SHOW_TRAILS = booleanPreferencesKey("show_motion_trails")
        val TRAIL_INTENSITY = floatPreferencesKey("trail_intensity")
        val SHOW_GRID = booleanPreferencesKey("show_studio_grid")
        val SHOW_HUD_LABELS = booleanPreferencesKey("show_hud_labels")
        val HIGH_QUALITY = booleanPreferencesKey("high_quality_shading")
        val TTS_MODE = stringPreferencesKey("tts_mode")
        val TTS_AUTO_SPEAK = booleanPreferencesKey("tts_auto_speak")
        val TTS_SPEECH_RATE = floatPreferencesKey("tts_speech_rate")
        val AUTO_CHECK_PLAY_UPDATES = booleanPreferencesKey("auto_check_play_updates")
        val CAMERA_FRONT_DEFAULT = booleanPreferencesKey("camera_front_default")
        val CAMERA_AUTO_SCAN_INTERVAL = intPreferencesKey("camera_auto_scan_interval_sec")
        val VIDEO_MAX_KEYFRAMES = intPreferencesKey("video_max_keyframes")
        val CHARACTER_GENDER = stringPreferencesKey("character_gender")
        val CHARACTER_STYLE = stringPreferencesKey("character_style")
        val RENDER_PIPELINE = stringPreferencesKey("render_pipeline")
        val OUTFIT_THEME = stringPreferencesKey("outfit_theme")
        val SKIN_TONE = stringPreferencesKey("skin_tone")
        val HAIR_COLOR = stringPreferencesKey("hair_color")
        val EYE_COLOR = stringPreferencesKey("eye_color")
        val HEAD_STYLE = stringPreferencesKey("head_style")
        val LIGHTING_MOOD = stringPreferencesKey("lighting_mood")
        val BACKDROP_STYLE = stringPreferencesKey("backdrop_style")
        val CAMERA_PRESET = stringPreferencesKey("camera_preset")
        val RECENT_SEARCHES = stringPreferencesKey("recent_searches")
    }

    val settingsFlow: Flow<AppSettings> = context.signDataStore.data.map { prefs ->
        val accentName = prefs[Keys.APP_ACCENT]
        val textScaleName = prefs[Keys.TEXT_SCALE]
        val genderName = prefs[Keys.CHARACTER_GENDER]
        val styleName = prefs[Keys.CHARACTER_STYLE]
        val pipelineName = prefs[Keys.RENDER_PIPELINE]
        val outfitName = prefs[Keys.OUTFIT_THEME]
        val skinName = prefs[Keys.SKIN_TONE]
        val hairName = prefs[Keys.HAIR_COLOR]
        val eyeName = prefs[Keys.EYE_COLOR]
        val headName = prefs[Keys.HEAD_STYLE]
        val lightingName = prefs[Keys.LIGHTING_MOOD]
        val backdropName = prefs[Keys.BACKDROP_STYLE]
        val camName = prefs[Keys.CAMERA_PRESET]
        val ttsModeName = prefs[Keys.TTS_MODE]
        val recentRaw = prefs[Keys.RECENT_SEARCHES]
        val recents = if (recentRaw.isNullOrBlank()) {
            listOf("سلام", "دوستت دارم", "ممنون", "آب", "کمک")
        } else {
            recentRaw.split("|").map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(10)
        }

        AppSettings(
            darkTheme = prefs[Keys.DARK_THEME] ?: false,
            appAccentTheme = AppAccentTheme.entries.firstOrNull { it.name == accentName }
                ?: AppAccentTheme.TURQUOISE,
            textScale = TextScaleOption.entries.firstOrNull { it.name == textScaleName }
                ?: TextScaleOption.NORMAL,
            playbackSpeed = prefs[Keys.PLAYBACK_SPEED] ?: 0.75f,
            animationSmoothness = prefs[Keys.ANIMATION_SMOOTHNESS] ?: 1.0f,
            loopEnabled = prefs[Keys.LOOP_ENABLED] ?: true,
            mirrorMode = prefs[Keys.MIRROR_MODE] ?: false,
            showMotionTrails = prefs[Keys.SHOW_TRAILS] ?: true,
            trailIntensity = prefs[Keys.TRAIL_INTENSITY] ?: 0.85f,
            showStudioGrid = prefs[Keys.SHOW_GRID] ?: true,
            showHudLabels = prefs[Keys.SHOW_HUD_LABELS] ?: true,
            highQualityShading = prefs[Keys.HIGH_QUALITY] ?: true,
            ttsMode = TtsMode.entries.firstOrNull { it.name == ttsModeName } ?: TtsMode.ONLINE,
            ttsAutoSpeak = prefs[Keys.TTS_AUTO_SPEAK] ?: false,
            ttsSpeechRate = prefs[Keys.TTS_SPEECH_RATE] ?: 0.90f,
            autoCheckPlayUpdates = prefs[Keys.AUTO_CHECK_PLAY_UPDATES] ?: true,
            cameraFrontDefault = prefs[Keys.CAMERA_FRONT_DEFAULT] ?: false,
            cameraAutoScanIntervalSec = (prefs[Keys.CAMERA_AUTO_SCAN_INTERVAL] ?: 4).coerceIn(3, 10),
            videoMaxKeyframes = (prefs[Keys.VIDEO_MAX_KEYFRAMES] ?: 6).coerceIn(3, 8),
            characterGender = CharacterGender.entries.firstOrNull { it.name == genderName }
                ?: CharacterGender.MALE,
            characterStyle = CharacterVisualStyle.entries.firstOrNull { it.name == styleName }
                ?: CharacterVisualStyle.REALISTIC,
            renderPipeline = CharacterRenderPipeline.entries.firstOrNull { it.name == pipelineName }
                ?: CharacterRenderPipeline.UNREAL_METAHUMAN,
            outfitTheme = AvatarOutfitTheme.entries.firstOrNull { it.name == outfitName }
                ?: AvatarOutfitTheme.TURQUOISE_STUDIO,
            skinTone = SkinTone.entries.firstOrNull { it.name == skinName }
                ?: SkinTone.GOLDEN_OLIVE,
            hairColor = HairColor.entries.firstOrNull { it.name == hairName }
                ?: HairColor.ESPRESSO_BLACK,
            eyeColor = EyeColor.entries.firstOrNull { it.name == eyeName }
                ?: EyeColor.HAZEL_AMBER,
            headStyle = AvatarHeadStyle.entries.firstOrNull { it.name == headName }
                ?: AvatarHeadStyle.SHORT_MODERN,
            lightingMood = LightingMood.entries.firstOrNull { it.name == lightingName }
                ?: LightingMood.STUDIO_SOFT,
            backdropStyle = StudioBackdropStyle.entries.firstOrNull { it.name == backdropName }
                ?: StudioBackdropStyle.OBSIDIAN_STUDIO,
            cameraPreset = CameraPreset.entries.firstOrNull { it.name == camName }
                ?: CameraPreset.FRONT,
            recentSearches = recents,
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.signDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setAppAccentTheme(theme: AppAccentTheme) {
        context.signDataStore.edit { it[Keys.APP_ACCENT] = theme.name }
    }

    suspend fun setTextScale(scale: TextScaleOption) {
        context.signDataStore.edit { it[Keys.TEXT_SCALE] = scale.name }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.signDataStore.edit { it[Keys.PLAYBACK_SPEED] = speed.coerceIn(0.3f, 1.4f) }
    }

    suspend fun setAnimationSmoothness(value: Float) {
        context.signDataStore.edit { it[Keys.ANIMATION_SMOOTHNESS] = value.coerceIn(0.5f, 1.5f) }
    }

    suspend fun setLoopEnabled(enabled: Boolean) {
        context.signDataStore.edit { it[Keys.LOOP_ENABLED] = enabled }
    }

    suspend fun setMirrorMode(enabled: Boolean) {
        context.signDataStore.edit { it[Keys.MIRROR_MODE] = enabled }
    }

    suspend fun setShowMotionTrails(enabled: Boolean) {
        context.signDataStore.edit { it[Keys.SHOW_TRAILS] = enabled }
    }

    suspend fun setTrailIntensity(value: Float) {
        context.signDataStore.edit { it[Keys.TRAIL_INTENSITY] = value.coerceIn(0.25f, 1.5f) }
    }

    suspend fun setShowStudioGrid(enabled: Boolean) {
        context.signDataStore.edit { it[Keys.SHOW_GRID] = enabled }
    }

    suspend fun setShowHudLabels(enabled: Boolean) {
        context.signDataStore.edit { it[Keys.SHOW_HUD_LABELS] = enabled }
    }

    suspend fun setHighQualityShading(enabled: Boolean) {
        context.signDataStore.edit { it[Keys.HIGH_QUALITY] = enabled }
    }

    suspend fun setTtsMode(mode: TtsMode) {
        context.signDataStore.edit { it[Keys.TTS_MODE] = mode.name }
    }

    suspend fun setTtsAutoSpeak(enabled: Boolean) {
        context.signDataStore.edit { it[Keys.TTS_AUTO_SPEAK] = enabled }
    }

    suspend fun setTtsSpeechRate(rate: Float) {
        context.signDataStore.edit { it[Keys.TTS_SPEECH_RATE] = rate.coerceIn(0.6f, 1.3f) }
    }

    suspend fun setAutoCheckPlayUpdates(enabled: Boolean) {
        context.signDataStore.edit { it[Keys.AUTO_CHECK_PLAY_UPDATES] = enabled }
    }

    suspend fun setCameraFrontDefault(front: Boolean) {
        context.signDataStore.edit { it[Keys.CAMERA_FRONT_DEFAULT] = front }
    }

    suspend fun setCameraAutoScanInterval(seconds: Int) {
        context.signDataStore.edit { it[Keys.CAMERA_AUTO_SCAN_INTERVAL] = seconds.coerceIn(3, 10) }
    }

    suspend fun setVideoMaxKeyframes(count: Int) {
        context.signDataStore.edit { it[Keys.VIDEO_MAX_KEYFRAMES] = count.coerceIn(3, 8) }
    }

    suspend fun setCharacterGender(gender: CharacterGender) {
        context.signDataStore.edit { it[Keys.CHARACTER_GENDER] = gender.name }
    }

    suspend fun setCharacterStyle(style: CharacterVisualStyle) {
        context.signDataStore.edit { it[Keys.CHARACTER_STYLE] = style.name }
    }

    suspend fun setCharacterPreset(gender: CharacterGender, style: CharacterVisualStyle) {
        context.signDataStore.edit {
            it[Keys.CHARACTER_GENDER] = gender.name
            it[Keys.CHARACTER_STYLE] = style.name
        }
    }

    suspend fun setRenderPipeline(pipeline: CharacterRenderPipeline) {
        context.signDataStore.edit { it[Keys.RENDER_PIPELINE] = pipeline.name }
    }

    suspend fun setOutfitTheme(theme: AvatarOutfitTheme) {
        context.signDataStore.edit { it[Keys.OUTFIT_THEME] = theme.name }
    }

    suspend fun setSkinTone(tone: SkinTone) {
        context.signDataStore.edit { it[Keys.SKIN_TONE] = tone.name }
    }

    suspend fun setHairColor(color: HairColor) {
        context.signDataStore.edit { it[Keys.HAIR_COLOR] = color.name }
    }

    suspend fun setEyeColor(color: EyeColor) {
        context.signDataStore.edit { it[Keys.EYE_COLOR] = color.name }
    }

    suspend fun setHeadStyle(style: AvatarHeadStyle) {
        context.signDataStore.edit { it[Keys.HEAD_STYLE] = style.name }
    }

    suspend fun setLightingMood(mood: LightingMood) {
        context.signDataStore.edit { it[Keys.LIGHTING_MOOD] = mood.name }
    }

    suspend fun setBackdropStyle(style: StudioBackdropStyle) {
        context.signDataStore.edit { it[Keys.BACKDROP_STYLE] = style.name }
    }

    suspend fun setCameraPreset(preset: CameraPreset) {
        context.signDataStore.edit { it[Keys.CAMERA_PRESET] = preset.name }
    }

    suspend fun pushRecentSearch(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        context.signDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCHES]
                ?.split("|")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?: listOf("سلام", "دوستت دارم", "ممنون", "آب", "کمک")
            val updated = (listOf(clean) + current.filterNot { it == clean }).take(8)
            prefs[Keys.RECENT_SEARCHES] = updated.joinToString("|")
        }
    }

    suspend fun clearRecentSearches() {
        context.signDataStore.edit { prefs ->
            prefs.remove(Keys.RECENT_SEARCHES)
        }
    }

    suspend fun resetDefaults() {
        context.signDataStore.edit { it.clear() }
    }
}
