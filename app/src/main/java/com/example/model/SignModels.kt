package com.example.model

import kotlin.math.sqrt

data class Vec3(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
) {
    operator fun plus(other: Vec3) = Vec3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vec3) = Vec3(x - other.x, y - other.y, z - other.z)
    operator fun times(scalar: Float) = Vec3(x * scalar, y * scalar, z * scalar)
    operator fun div(scalar: Float) = Vec3(x / scalar, y / scalar, z / scalar)

    fun dot(other: Vec3): Float = x * other.x + y * other.y + z * other.z

    fun cross(other: Vec3): Vec3 = Vec3(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x,
    )

    fun length(): Float = sqrt(x * x + y * y + z * z)

    fun normalized(): Vec3 {
        val len = length()
        return if (len > 1e-5f) this / len else Vec3(0f, 1f, 0f)
    }

    companion object {
        val Zero = Vec3(0f, 0f, 0f)

        fun lerp(a: Vec3, b: Vec3, t: Float): Vec3 = Vec3(
            x = a.x + (b.x - a.x) * t,
            y = a.y + (b.y - a.y) * t,
            z = a.z + (b.z - a.z) * t,
        )
    }
}

/**
 * Defines a 3D target pose for one hand in signer-centered space:
 * - X: +right of viewport (signer's left hand rests near -X when facing camera)
 * - Y: +up relative to sternum/chest center (head ~ +0.44, shoulders ~ +0.18, waist ~ -0.25)
 * - Z: +forward toward the viewer
 *
 * [fingerCurls]: 5 floats [thumb, index, middle, ring, pinky], 0f = extended, 1f = fully curled.
 */
data class HandPose(
    val wrist: Vec3,
    val palmPitch: Float = 0f,
    val palmYaw: Float = 0f,
    val palmRoll: Float = 0f,
    val fingerCurls: List<Float> = listOf(0.15f, 0.1f, 0.1f, 0.12f, 0.15f),
    val fingerSpread: Float = 0.25f,
) {
    companion object {
        val RestRight = HandPose(
            wrist = Vec3(0.24f, -0.22f, 0.11f),
            palmPitch = -18f,
            palmYaw = -22f,
            palmRoll = 12f,
            fingerCurls = listOf(0.3f, 0.28f, 0.32f, 0.36f, 0.42f),
            fingerSpread = 0.12f,
        )

        val RestLeft = HandPose(
            wrist = Vec3(-0.24f, -0.22f, 0.11f),
            palmPitch = -18f,
            palmYaw = 22f,
            palmRoll = -12f,
            fingerCurls = listOf(0.3f, 0.28f, 0.32f, 0.36f, 0.42f),
            fingerSpread = 0.12f,
        )

        fun openPalm(
            wrist: Vec3,
            palmPitch: Float = 0f,
            palmYaw: Float = 0f,
            palmRoll: Float = 0f,
            spread: Float = 0.4f,
        ) = HandPose(
            wrist = wrist,
            palmPitch = palmPitch,
            palmYaw = palmYaw,
            palmRoll = palmRoll,
            fingerCurls = listOf(0.08f, 0.04f, 0.04f, 0.05f, 0.08f),
            fingerSpread = spread,
        )

        fun fist(
            wrist: Vec3,
            palmPitch: Float = 0f,
            palmYaw: Float = 0f,
            palmRoll: Float = 0f,
            thumbOut: Boolean = false,
        ) = HandPose(
            wrist = wrist,
            palmPitch = palmPitch,
            palmYaw = palmYaw,
            palmRoll = palmRoll,
            fingerCurls = listOf(if (thumbOut) 0.1f else 0.78f, 0.96f, 0.98f, 0.98f, 0.95f),
            fingerSpread = 0.05f,
        )

        fun pointIndex(
            wrist: Vec3,
            palmPitch: Float = 0f,
            palmYaw: Float = 0f,
            palmRoll: Float = 0f,
        ) = HandPose(
            wrist = wrist,
            palmPitch = palmPitch,
            palmYaw = palmYaw,
            palmRoll = palmRoll,
            fingerCurls = listOf(0.65f, 0.02f, 0.95f, 0.97f, 0.96f),
            fingerSpread = 0.12f,
        )

        fun victoryV(
            wrist: Vec3,
            palmPitch: Float = 0f,
            palmYaw: Float = 0f,
            palmRoll: Float = 0f,
        ) = HandPose(
            wrist = wrist,
            palmPitch = palmPitch,
            palmYaw = palmYaw,
            palmRoll = palmRoll,
            fingerCurls = listOf(0.7f, 0.02f, 0.02f, 0.96f, 0.96f),
            fingerSpread = 0.65f,
        )

        fun iLoveYou(
            wrist: Vec3,
            palmPitch: Float = 0f,
            palmYaw: Float = 0f,
            palmRoll: Float = 0f,
        ) = HandPose(
            wrist = wrist,
            palmPitch = palmPitch,
            palmYaw = palmYaw,
            palmRoll = palmRoll,
            fingerCurls = listOf(0.05f, 0.03f, 0.95f, 0.96f, 0.04f),
            fingerSpread = 0.72f,
        )

        fun pinchO(
            wrist: Vec3,
            palmPitch: Float = 0f,
            palmYaw: Float = 0f,
            palmRoll: Float = 0f,
        ) = HandPose(
            wrist = wrist,
            palmPitch = palmPitch,
            palmYaw = palmYaw,
            palmRoll = palmRoll,
            fingerCurls = listOf(0.55f, 0.65f, 0.62f, 0.62f, 0.65f),
            fingerSpread = 0.15f,
        )

        fun cupped(
            wrist: Vec3,
            palmPitch: Float = 0f,
            palmYaw: Float = 0f,
            palmRoll: Float = 0f,
        ) = HandPose(
            wrist = wrist,
            palmPitch = palmPitch,
            palmYaw = palmYaw,
            palmRoll = palmRoll,
            fingerCurls = listOf(0.45f, 0.48f, 0.48f, 0.5f, 0.52f),
            fingerSpread = 0.18f,
        )

        fun lerp(a: HandPose, b: HandPose, t: Float): HandPose {
            val curls = List(5) { idx ->
                val ca = a.fingerCurls.getOrElse(idx) { 0.2f }
                val cb = b.fingerCurls.getOrElse(idx) { 0.2f }
                ca + (cb - ca) * t
            }
            return HandPose(
                wrist = Vec3.lerp(a.wrist, b.wrist, t),
                palmPitch = lerpAngle(a.palmPitch, b.palmPitch, t),
                palmYaw = lerpAngle(a.palmYaw, b.palmYaw, t),
                palmRoll = lerpAngle(a.palmRoll, b.palmRoll, t),
                fingerCurls = curls,
                fingerSpread = a.fingerSpread + (b.fingerSpread - a.fingerSpread) * t,
            )
        }
    }
}

fun lerpFloat(a: Float, b: Float, t: Float): Float = a + (b - a) * t

fun lerpAngle(a: Float, b: Float, t: Float): Float {
    var diff = ((b - a + 540f) % 360f) - 180f
    if (diff < -180f) diff += 360f
    return a + diff * t
}

enum class FacialExpression(val labelFa: String) {
    NEUTRAL("خنثی و آرام"),
    SMILE("لبخند گرم"),
    WARM("مهربان و صمیمی"),
    QUESTION("پرسشی (ابرو بالا)"),
    SERIOUS("جدی و تأکیدی"),
    SURPRISED("متعجب"),
    SAD("ناراحت و همدلانه"),
    MOUTH_O("گرد کردن لب"),
}

data class SignKeyframe(
    val progress: Float,
    val rightHand: HandPose,
    val leftHand: HandPose = HandPose.RestLeft,
    val headPitch: Float = 0f,
    val headYaw: Float = 0f,
    val headRoll: Float = 0f,
    val torsoPitch: Float = 0f,
    val torsoYaw: Float = 0f,
    val expression: FacialExpression = FacialExpression.NEUTRAL,
)

enum class SignSource(val labelFa: String) {
    DICTIONARY("فرهنگ استاندارد"),
    FINGERSPELL("انگشت‌نگاری فارسی"),
    AI_GENERATED("ترجمه هوشمند"),
}

data class SignWord(
    val id: String,
    val word: String,
    val category: String,
    val handshapeDesc: String,
    val locationDesc: String,
    val movementDesc: String,
    val expressionDesc: String,
    val tip: String,
    val durationMs: Long = 1800L,
    val keyframes: List<SignKeyframe>,
    val source: SignSource = SignSource.DICTIONARY,
    val trailRight: Boolean = true,
    val trailLeft: Boolean = false,
)

data class SignSequence(
    val originalText: String,
    val glossSummary: String,
    val explanationFa: String,
    val signs: List<SignWord>,
    val source: SignSource,
)

enum class AvatarOutfitTheme(val labelFa: String) {
    TURQUOISE_STUDIO("استودیو فیروزه‌ای"),
    ROYAL_INDIGO("لاجوردی سلطنتی"),
    WARM_AMBER("کهربایی گرم"),
}

enum class SkinTone(val labelFa: String) {
    WARM_IVORY("روشن گرم"),
    GOLDEN_OLIVE("گندمی طلایی"),
    HONEY_BRONZE("برنزه عسلی"),
    DEEP_ESPRESSO("سبزه تیره"),
}

enum class HairColor(val labelFa: String, val darkHex: Long, val highlightHex: Long) {
    ESPRESSO_BLACK("مشکی طبیعی", 0xFF1A1E26, 0xFF424E61),
    DARK_CHESTNUT("قهوه‌ای فندقی", 0xFF3A241A, 0xFF704A38),
    WARM_AUBURN("بلوطی گرم", 0xFF5A2A1C, 0xFF9C543A),
    GOLDEN_BROWN("عسلی روشن", 0xFF6B4B2A, 0xFFAE834F),
    SILVER_GRAY("نقره‌ای کلاسیک", 0xFF6C727D, 0xFFB8C0CC),
}

enum class EyeColor(val labelFa: String, val innerHex: Long, val outerHex: Long) {
    HAZEL_AMBER("فندقی گرم", 0xFF6B4524, 0xFF2E1C12),
    DARK_BROWN("قهوه‌ای تیره", 0xFF472A1A, 0xFF1A0F0A),
    EMERALD_GREEN("سبز زمردی", 0xFF3E7A5B, 0xFF193C2C),
    OCEAN_BLUE("آبی اقیانوسی", 0xFF3E72A8, 0xFF18304F),
}

enum class StudioBackdropStyle(val labelFa: String) {
    OBSIDIAN_STUDIO("استودیو تیره"),
    TEAL_CYCLO("فیروزه‌ای عمیق"),
    WARM_SAND("شن گرم"),
    SLATE_LIGHT("روشن و شفاف"),
}

enum class AppAccentTheme(val labelFa: String) {
    TURQUOISE("فیروزه‌ای"),
    SAPPHIRE("لاجوردی"),
    AMBER("کهربایی"),
    EMERALD("زمردی"),
}

enum class TextScaleOption(val labelFa: String, val factor: Float) {
    COMPACT("کوچک", 0.92f),
    NORMAL("استاندارد", 1.0f),
    LARGE("بزرگ", 1.12f),
    XLARGE("خیلی بزرگ", 1.24f),
}

enum class CharacterGender(val labelFa: String) {
    MALE("مرد"),
    FEMALE("زن"),
}

enum class CharacterVisualStyle(val labelFa: String) {
    REALISTIC("انسانی واقعی"),
    ANIMATED_PIXAR("انیمیشنی ۳D"),
}

enum class CharacterPreset(
    val labelFa: String,
    val subtitleFa: String,
    val gender: CharacterGender,
    val style: CharacterVisualStyle,
) {
    MALE_REALISTIC("مرد واقعی", "استودیویی • ریش کوتاه و فید", CharacterGender.MALE, CharacterVisualStyle.REALISTIC),
    FEMALE_REALISTIC("زن واقعی", "ایرانی • شال و چهره طبیعی", CharacterGender.FEMALE, CharacterVisualStyle.REALISTIC),
    MALE_ANIMATED("مرد انیمیشنی", "پیکساری • موی موج‌دار و درشت‌چشم", CharacterGender.MALE, CharacterVisualStyle.ANIMATED_PIXAR),
    FEMALE_ANIMATED("زن انیمیشنی", "پیکساری • گوجه بالا و مژه‌دار", CharacterGender.FEMALE, CharacterVisualStyle.ANIMATED_PIXAR),
}

enum class CharacterRenderPipeline(
    val labelFa: String,
    val shortBadgeFa: String,
    val subtitleFa: String,
    val shaderId: Int,
) {
    STANDARD_GL(
        labelFa = "OpenGL استاندارد",
        shortBadgeFa = "GL استاندارد",
        subtitleFa = "تعادل رنگ طبیعی، نور ملایم و مصرف باتری پایین",
        shaderId = 0,
    ),
    UNREAL_METAHUMAN(
        labelFa = "شیدر MetaHuman (سبک Unreal)",
        shortBadgeFa = "Unreal شیدر",
        subtitleFa = "پوست SSS عمیق، منافذ دقیق، بازتاب دوقلوی مو و کنتراست سینمایی ACES",
        shaderId = 1,
    ),
    UNITY_HDRP(
        labelFa = "شیدر HDRP (سبک Unity)",
        shortBadgeFa = "Unity شیدر",
        subtitleFa = "نور لبه‌ای شفاف، چشم درخشان، سایه نرم و رنگ‌بندی تمیز استودیویی",
        shaderId = 2,
    ),
}

enum class TtsMode(
    val labelFa: String,
    val shortBadgeFa: String,
    val subtitleFa: String,
) {
    OFFLINE(
        labelFa = "TTS آفلاین (موتور دستگاه)",
        shortBadgeFa = "صوت آفلاین",
        subtitleFa = "بدون نیاز به اینترنت؛ از صدای فارسی نصب‌شده روی گوشی استفاده می‌کند",
    ),
    ONLINE(
        labelFa = "TTS آنلاین (هوش مصنوعی Gemini)",
        shortBadgeFa = "صوت آنلاین",
        subtitleFa = "تلفظ طبیعی و زنده فارسی معیار با مدل gemini-3.1-flash-tts-preview",
    ),
}

enum class AvatarHeadStyle(val labelFa: String) {
    SHORT_MODERN("مو کوتاه مدرن"),
    WAVY_CLASSIC("مو حالت‌دار کلاسیک"),
    SHAWL_SCARF("شال / حجاب استودیویی"),
}

enum class LightingMood(val labelFa: String) {
    STUDIO_SOFT("نورپردازی نرم استودیو"),
    DRAMATIC_RIM("نور سینمایی لبه‌ای"),
    DAYLIGHT_CLEAN("نور روز شفاف"),
}

enum class CameraPreset(
    val labelFa: String,
    val yawDeg: Float,
    val pitchDeg: Float,
    val zoom: Float,
    val focusY: Float,
) {
    FRONT("تمام‌نما", 0f, 5f, 1.0f, 0.16f),
    HANDS_CLOSE("نمای دست‌ها", 5f, 4f, 1.48f, 0.16f),
    THREE_QUARTER("سه‌رخ", -24f, 8f, 1.08f, 0.17f),
    SIDE("نیم‌رخ", -58f, 5f, 1.02f, 0.17f),
}

enum class GraphicsQualityTier(
    val labelFa: String,
    val shortBadgeFa: String,
    val subtitleFa: String,
    val levelIndex: Int,
    val enableBokeh: Boolean,
    val enableGrid: Boolean,
    val enableVignette: Boolean,
    val enableRimLight: Boolean,
    val enableArmShadow: Boolean,
    val enableClothWeave: Boolean,
    val enableExpressionBlush: Boolean,
    val enableTrails: Boolean,
    val trailSamples: Int,
    val enableEyelidDetail: Boolean,
    val enablePalmCreases: Boolean,
    val motionSmoothingBoost: Float,
) {
    VERY_LOW(
        labelFa = "خیلی پایین",
        shortBadgeFa = "خیلی پایین",
        subtitleFa = "حداکثر سرعت و کمترین مصرف باتری؛ مناسب گوشی‌های قدیمی",
        levelIndex = 0,
        enableBokeh = false,
        enableGrid = false,
        enableVignette = false,
        enableRimLight = false,
        enableArmShadow = false,
        enableClothWeave = false,
        enableExpressionBlush = false,
        enableTrails = false,
        trailSamples = 0,
        enableEyelidDetail = false,
        enablePalmCreases = false,
        motionSmoothingBoost = 0.72f,
    ),
    LOW(
        labelFa = "پایین",
        shortBadgeFa = "پایین",
        subtitleFa = "سبک و روان با سایه ساده و حذف افکت‌های سنگین صحنه",
        levelIndex = 1,
        enableBokeh = false,
        enableGrid = false,
        enableVignette = false,
        enableRimLight = false,
        enableArmShadow = true,
        enableClothWeave = false,
        enableExpressionBlush = false,
        enableTrails = true,
        trailSamples = 8,
        enableEyelidDetail = true,
        enablePalmCreases = false,
        motionSmoothingBoost = 0.85f,
    ),
    MEDIUM(
        labelFa = "متوسط",
        shortBadgeFa = "متوسط",
        subtitleFa = "تعادل مناسب بین کیفیت بصری و سرعت اجرا",
        levelIndex = 2,
        enableBokeh = false,
        enableGrid = true,
        enableVignette = true,
        enableRimLight = true,
        enableArmShadow = true,
        enableClothWeave = false,
        enableExpressionBlush = true,
        enableTrails = true,
        trailSamples = 12,
        enableEyelidDetail = true,
        enablePalmCreases = true,
        motionSmoothingBoost = 1.0f,
    ),
    HIGH(
        labelFa = "بالا",
        shortBadgeFa = "بالا",
        subtitleFa = "نورپردازی کامل، بوکه نرم، خطوط کف دست و مسیر نورانی دست‌ها",
        levelIndex = 3,
        enableBokeh = true,
        enableGrid = true,
        enableVignette = true,
        enableRimLight = true,
        enableArmShadow = true,
        enableClothWeave = true,
        enableExpressionBlush = true,
        enableTrails = true,
        trailSamples = 16,
        enableEyelidDetail = true,
        enablePalmCreases = true,
        motionSmoothingBoost = 1.08f,
    ),
    ULTRA(
        labelFa = "فوق‌العاده",
        shortBadgeFa = "فوق‌العاده",
        subtitleFa = "بافت کامل لباس، سایه‌های نرم عمیق، درخشش هاله و انیمیشن ابریشمی",
        levelIndex = 4,
        enableBokeh = true,
        enableGrid = true,
        enableVignette = true,
        enableRimLight = true,
        enableArmShadow = true,
        enableClothWeave = true,
        enableExpressionBlush = true,
        enableTrails = true,
        trailSamples = 22,
        enableEyelidDetail = true,
        enablePalmCreases = true,
        motionSmoothingBoost = 1.18f,
    ),
    MAX(
        labelFa = "ماکسیمم",
        shortBadgeFa = "ماکسیمم",
        subtitleFa = "نهایت جزئیات استودیویی، نرم‌ترین رد حرکت و بالاترین کیفیت نور و بافت",
        levelIndex = 5,
        enableBokeh = true,
        enableGrid = true,
        enableVignette = true,
        enableRimLight = true,
        enableArmShadow = true,
        enableClothWeave = true,
        enableExpressionBlush = true,
        enableTrails = true,
        trailSamples = 28,
        enableEyelidDetail = true,
        enablePalmCreases = true,
        motionSmoothingBoost = 1.32f,
    ),
}

data class AppSaveData(
    val level: Int = 1,
    val xp: Int = 20,
    val practicedCount: Int = 1,
    val streakDays: Int = 1,
    val lastPracticeDate: String = "",
    val favoriteWords: Set<String> = emptySet(),
    val lastSavedMs: Long = 0L,
    val autoSaveEnabled: Boolean = true,
) {
    val xpPerLevel: Int get() = 100
    val xpInCurrentLevel: Int get() = xp % xpPerLevel
    val progressToNextLevel: Float get() = (xpInCurrentLevel.toFloat() / xpPerLevel.toFloat()).coerceIn(0f, 1f)
}

data class ChatMessage(
    val id: Long,
    val isUser: Boolean,
    val text: String,
    val subtitle: String = "",
    val queryToReplay: String = "",
    val timestampMs: Long = System.currentTimeMillis(),
    val liked: Int = 0, // -1 dislike, 0 none, 1 like
)

data class AppSettings(
    val darkTheme: Boolean = true,
    val appAccentTheme: AppAccentTheme = AppAccentTheme.SAPPHIRE,
    val textScale: TextScaleOption = TextScaleOption.NORMAL,
    val playbackSpeed: Float = 0.75f,
    val animationSmoothness: Float = 1.0f,
    val loopEnabled: Boolean = true,
    val mirrorMode: Boolean = false,
    val showMotionTrails: Boolean = true,
    val trailIntensity: Float = 0.85f,
    val showStudioGrid: Boolean = true,
    val showHudLabels: Boolean = true,
    val highQualityShading: Boolean = true,
    val graphicsQuality: GraphicsQualityTier = GraphicsQualityTier.HIGH,
    val ttsMode: TtsMode = TtsMode.ONLINE,
    val ttsAutoSpeak: Boolean = false,
    val ttsSpeechRate: Float = 0.90f,
    val autoCheckPlayUpdates: Boolean = true,
    val cameraFrontDefault: Boolean = false,
    val cameraAutoScanIntervalSec: Int = 4,
    val videoMaxKeyframes: Int = 6,
    val characterGender: CharacterGender = CharacterGender.MALE,
    val characterStyle: CharacterVisualStyle = CharacterVisualStyle.REALISTIC,
    val renderPipeline: CharacterRenderPipeline = CharacterRenderPipeline.UNREAL_METAHUMAN,
    val outfitTheme: AvatarOutfitTheme = AvatarOutfitTheme.TURQUOISE_STUDIO,
    val skinTone: SkinTone = SkinTone.GOLDEN_OLIVE,
    val hairColor: HairColor = HairColor.ESPRESSO_BLACK,
    val eyeColor: EyeColor = EyeColor.HAZEL_AMBER,
    val headStyle: AvatarHeadStyle = AvatarHeadStyle.SHORT_MODERN,
    val lightingMood: LightingMood = LightingMood.STUDIO_SOFT,
    val backdropStyle: StudioBackdropStyle = StudioBackdropStyle.OBSIDIAN_STUDIO,
    val cameraPreset: CameraPreset = CameraPreset.FRONT,
    val recentSearches: List<String> = listOf("سلام", "دوستت دارم", "ممنون", "آب", "کمک"),
)
