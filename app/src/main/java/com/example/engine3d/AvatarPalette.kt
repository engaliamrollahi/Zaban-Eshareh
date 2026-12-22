package com.example.engine3d

import androidx.compose.ui.graphics.Color
import com.example.model.AvatarOutfitTheme
import com.example.model.EyeColor
import com.example.model.HairColor
import com.example.model.SkinTone
import com.example.model.StudioBackdropStyle

data class AvatarPalette(
    val skinLight: Color,
    val skinBase: Color,
    val skinShadow: Color,
    val skinSubsurface: Color,
    val hairDark: Color,
    val hairHighlight: Color,
    val irisInner: Color,
    val irisOuter: Color,
    val outfitLight: Color,
    val outfitBase: Color,
    val outfitShadow: Color,
    val outfitAccent: Color,
    val innerShirt: Color,
    val studioBgTop: Color,
    val studioBgMid: Color,
    val studioBgBottom: Color,
    val rimGlow: Color,
    val warmAccent: Color,
    val gridColor: Color,
)

fun buildAvatarPalette(
    outfitTheme: AvatarOutfitTheme,
    skinTone: SkinTone,
    hairColor: HairColor = HairColor.ESPRESSO_BLACK,
    eyeColor: EyeColor = EyeColor.HAZEL_AMBER,
    backdropStyle: StudioBackdropStyle = StudioBackdropStyle.OBSIDIAN_STUDIO,
): AvatarPalette {
    val (skinLight, skinBase, skinShadow, skinSub) = when (skinTone) {
        SkinTone.WARM_IVORY -> listOf(
            Color(0xFFFFE7D5),
            Color(0xFFF1C6A8),
            Color(0xFFB98265),
            Color(0xFFE99E86),
        )
        SkinTone.GOLDEN_OLIVE -> listOf(
            Color(0xFFF7D7B5),
            Color(0xFFDEB084),
            Color(0xFF9B6A44),
            Color(0xFFD58A69),
        )
        SkinTone.HONEY_BRONZE -> listOf(
            Color(0xFFE3B186),
            Color(0xFFC08659),
            Color(0xFF7B4D2E),
            Color(0xFFB36C48),
        )
        SkinTone.DEEP_ESPRESSO -> listOf(
            Color(0xFFA97553),
            Color(0xFF7D5037),
            Color(0xFF47291A),
            Color(0xFF834832),
        )
    }

    val hairDark = Color(hairColor.darkHex)
    val hairHighlight = Color(hairColor.highlightHex)
    val irisInner = Color(eyeColor.innerHex)
    val irisOuter = Color(eyeColor.outerHex)

    val basePalette = when (outfitTheme) {
        AvatarOutfitTheme.TURQUOISE_STUDIO -> AvatarPalette(
            skinLight = skinLight,
            skinBase = skinBase,
            skinShadow = skinShadow,
            skinSubsurface = skinSub,
            hairDark = hairDark,
            hairHighlight = hairHighlight,
            irisInner = irisInner,
            irisOuter = irisOuter,
            outfitLight = Color(0xFF2FA3A8),
            outfitBase = Color(0xFF116D74),
            outfitShadow = Color(0xFF073A42),
            outfitAccent = Color(0xFFF4B65B),
            innerShirt = Color(0xFFE8F4F5),
            studioBgTop = Color(0xFF07131D),
            studioBgMid = Color(0xFF102A3B),
            studioBgBottom = Color(0xFF081620),
            rimGlow = Color(0xFF47ECE4),
            warmAccent = Color(0xFFF8BA62),
            gridColor = Color(0xFF28596D),
        )
        AvatarOutfitTheme.ROYAL_INDIGO -> AvatarPalette(
            skinLight = skinLight,
            skinBase = skinBase,
            skinShadow = skinShadow,
            skinSubsurface = skinSub,
            hairDark = hairDark,
            hairHighlight = hairHighlight,
            irisInner = irisInner,
            irisOuter = irisOuter,
            outfitLight = Color(0xFF5A7FD4),
            outfitBase = Color(0xFF2B4B92),
            outfitShadow = Color(0xFF14244C),
            outfitAccent = Color(0xFF70E8E2),
            innerShirt = Color(0xFFEDF2FC),
            studioBgTop = Color(0xFF080E1E),
            studioBgMid = Color(0xFF152546),
            studioBgBottom = Color(0xFF091224),
            rimGlow = Color(0xFF76B4FF),
            warmAccent = Color(0xFF6AE5DA),
            gridColor = Color(0xFF2E4978),
        )
        AvatarOutfitTheme.WARM_AMBER -> AvatarPalette(
            skinLight = skinLight,
            skinBase = skinBase,
            skinShadow = skinShadow,
            skinSubsurface = skinSub,
            hairDark = hairDark,
            hairHighlight = hairHighlight,
            irisInner = irisInner,
            irisOuter = irisOuter,
            outfitLight = Color(0xFFE39E4D),
            outfitBase = Color(0xFFA9621C),
            outfitShadow = Color(0xFF532C09),
            outfitAccent = Color(0xFF6AE4D8),
            innerShirt = Color(0xFFFCF4E8),
            studioBgTop = Color(0xFF17110B),
            studioBgMid = Color(0xFF2B2118),
            studioBgBottom = Color(0xFF140F0A),
            rimGlow = Color(0xFFFFC872),
            warmAccent = Color(0xFF5CE0D6),
            gridColor = Color(0xFF5B4732),
        )
    }

    return when (backdropStyle) {
        StudioBackdropStyle.OBSIDIAN_STUDIO -> basePalette
        StudioBackdropStyle.TEAL_CYCLO -> basePalette.copy(
            studioBgTop = Color(0xFF07252B),
            studioBgMid = Color(0xFF0F4C58),
            studioBgBottom = Color(0xFF061E24),
            gridColor = Color(0xFF39A0AA),
        )
        StudioBackdropStyle.WARM_SAND -> basePalette.copy(
            studioBgTop = Color(0xFF2C231A),
            studioBgMid = Color(0xFF594635),
            studioBgBottom = Color(0xFF241B14),
            gridColor = Color(0xFFC4A176),
        )
        StudioBackdropStyle.SLATE_LIGHT -> basePalette.copy(
            studioBgTop = Color(0xFF354B5A),
            studioBgMid = Color(0xFF5E7B8C),
            studioBgBottom = Color(0xFF2A3D4A),
            gridColor = Color(0xFFA5C2D1),
        )
    }
}

fun blendColor(a: Color, b: Color, t: Float): Color {
    val c = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * c,
        green = a.green + (b.green - a.green) * c,
        blue = a.blue + (b.blue - a.blue) * c,
        alpha = a.alpha + (b.alpha - a.alpha) * c,
    )
}
