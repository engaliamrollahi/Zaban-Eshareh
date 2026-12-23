package com.example.engine3d.studio

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import com.example.R
import com.example.model.CharacterGender
import com.example.model.CharacterPreset
import com.example.model.CharacterVisualStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Exact normalized anchor points measured directly from the 4 high-resolution studio portraits
 * in `res/drawable/img_char_*.jpg` so the animated body, sleeves, blinking eyelids, and skin
 * shading align 1:1 with each character's real face and clothing.
 */
data class CharacterPortraitSpec(
    val preset: CharacterPreset,
    @DrawableRes val drawableRes: Int,
    val eyeLeftX: Float,
    val eyeLeftY: Float,
    val eyeRightX: Float,
    val eyeRightY: Float,
    val eyeWidth: Float,
    val eyeHeight: Float,
    val chinY: Float,
    val neckPivotY: Float,
    val shoulderLineY: Float,
    val torsoBlendStartY: Float,
    val cheekLeftX: Float,
    val cheekLeftY: Float,
    val cheekRightX: Float,
    val cheekRightY: Float,
    val garmentSampleX: Float,
    val garmentSampleY: Float,
    val fallbackSkinHex: Long,
    val fallbackGarmentHex: Long,
    val hasShawl: Boolean = false,
    val shawlSampleX: Float = 0.48f,
    val shawlSampleY: Float = 0.85f,
    val fallbackShawlHex: Long = 0xFFE8DCCB,
    val isStylizedPixar: Boolean = false,
    val isFemale: Boolean = false,
    val headScaleFactor: Float = 1.0f,
    val bgFloodTolerance: Float = 54f,
    val bgFeatherSoftness: Float = 26f,
    val cutoutTopCropY: Float = 0.0f,
    val cutoutBottomY: Float = 0.96f,
    val headWidthFactor: Float = 1.0f,
    val shoulderWidthRatio: Float = 1.0f,
    val armThicknessRatio: Float = 1.0f,
    val handScaleRatio: Float = 1.0f,
)

data class PreparedCharacterRig(
    val spec: CharacterPortraitSpec,
    val headCutout: ImageBitmap,
    val skinLight: Color,
    val skinBase: Color,
    val skinShadow: Color,
    val skinSss: Color,
    val garmentLight: Color,
    val garmentBase: Color,
    val garmentShadow: Color,
    val shawlBase: Color,
    val shawlShadow: Color,
    val hairRimTint: Color,
)

object CharacterRigRepository {

    private val cache = ConcurrentHashMap<CharacterPreset, PreparedCharacterRig>()

    fun specFor(gender: CharacterGender, style: CharacterVisualStyle): CharacterPortraitSpec {
        val preset = when {
            gender == CharacterGender.MALE && style == CharacterVisualStyle.REALISTIC -> CharacterPreset.MALE_REALISTIC
            gender == CharacterGender.FEMALE && style == CharacterVisualStyle.REALISTIC -> CharacterPreset.FEMALE_REALISTIC
            gender == CharacterGender.MALE && style == CharacterVisualStyle.ANIMATED_PIXAR -> CharacterPreset.MALE_ANIMATED
            else -> CharacterPreset.FEMALE_ANIMATED
        }
        return specFor(preset)
    }

    fun specFor(preset: CharacterPreset): CharacterPortraitSpec = when (preset) {
        CharacterPreset.MALE_REALISTIC -> CharacterPortraitSpec(
            preset = CharacterPreset.MALE_REALISTIC,
            drawableRes = R.drawable.img_char_male_real,
            eyeLeftX = 0.415f,
            eyeLeftY = 0.365f,
            eyeRightX = 0.585f,
            eyeRightY = 0.365f,
            eyeWidth = 0.088f,
            eyeHeight = 0.036f,
            chinY = 0.705f,
            neckPivotY = 0.76f,
            shoulderLineY = 0.87f,
            torsoBlendStartY = 0.72f,
            cheekLeftX = 0.385f,
            cheekLeftY = 0.475f,
            cheekRightX = 0.615f,
            cheekRightY = 0.475f,
            garmentSampleX = 0.24f,
            garmentSampleY = 0.90f,
            fallbackSkinHex = 0xFFD9AE8E,
            fallbackGarmentHex = 0xFF333A3F,
            isStylizedPixar = false,
            isFemale = false,
            headScaleFactor = 1.00f,
            bgFloodTolerance = 31f,
            bgFeatherSoftness = 18f,
            cutoutBottomY = 0.90f,
            shoulderWidthRatio = 1.04f,
            armThicknessRatio = 1.02f,
            handScaleRatio = 0.96f,
        )
        CharacterPreset.FEMALE_REALISTIC -> CharacterPortraitSpec(
            preset = CharacterPreset.FEMALE_REALISTIC,
            drawableRes = R.drawable.img_char_female_real,
            eyeLeftX = 0.425f,
            eyeLeftY = 0.365f,
            eyeRightX = 0.580f,
            eyeRightY = 0.365f,
            eyeWidth = 0.080f,
            eyeHeight = 0.034f,
            chinY = 0.640f,
            neckPivotY = 0.71f,
            shoulderLineY = 0.84f,
            torsoBlendStartY = 0.74f,
            cheekLeftX = 0.395f,
            cheekLeftY = 0.455f,
            cheekRightX = 0.605f,
            cheekRightY = 0.455f,
            garmentSampleX = 0.14f,
            garmentSampleY = 0.92f,
            fallbackSkinHex = 0xFFE2B89A,
            fallbackGarmentHex = 0xFF145660,
            hasShawl = true,
            shawlSampleX = 0.48f,
            shawlSampleY = 0.86f,
            fallbackShawlHex = 0xFFEDE2CE,
            isStylizedPixar = false,
            isFemale = true,
            headScaleFactor = 0.98f,
            bgFloodTolerance = 30f,
            bgFeatherSoftness = 18f,
            cutoutBottomY = 0.91f,
            shoulderWidthRatio = 0.92f,
            armThicknessRatio = 0.88f,
            handScaleRatio = 0.88f,
        )
        CharacterPreset.MALE_ANIMATED -> CharacterPortraitSpec(
            preset = CharacterPreset.MALE_ANIMATED,
            drawableRes = R.drawable.img_char_male_anim,
            eyeLeftX = 0.415f,
            eyeLeftY = 0.425f,
            eyeRightX = 0.585f,
            eyeRightY = 0.425f,
            eyeWidth = 0.105f,
            eyeHeight = 0.068f,
            chinY = 0.725f,
            neckPivotY = 0.78f,
            shoulderLineY = 0.89f,
            torsoBlendStartY = 0.76f,
            cheekLeftX = 0.365f,
            cheekLeftY = 0.545f,
            cheekRightX = 0.635f,
            cheekRightY = 0.545f,
            garmentSampleX = 0.28f,
            garmentSampleY = 0.92f,
            fallbackSkinHex = 0xFFE1B28F,
            fallbackGarmentHex = 0xFF3E4246,
            isStylizedPixar = true,
            isFemale = false,
            headScaleFactor = 1.07f,
            bgFloodTolerance = 35f,
            bgFeatherSoftness = 20f,
            cutoutBottomY = 0.92f,
            shoulderWidthRatio = 0.98f,
            armThicknessRatio = 0.96f,
            handScaleRatio = 1.00f,
        )
        CharacterPreset.FEMALE_ANIMATED -> CharacterPortraitSpec(
            preset = CharacterPreset.FEMALE_ANIMATED,
            drawableRes = R.drawable.img_char_female_anim,
            eyeLeftX = 0.415f,
            eyeLeftY = 0.455f,
            eyeRightX = 0.585f,
            eyeRightY = 0.455f,
            eyeWidth = 0.110f,
            eyeHeight = 0.072f,
            chinY = 0.705f,
            neckPivotY = 0.76f,
            shoulderLineY = 0.88f,
            torsoBlendStartY = 0.77f,
            cheekLeftX = 0.355f,
            cheekLeftY = 0.555f,
            cheekRightX = 0.645f,
            cheekRightY = 0.555f,
            garmentSampleX = 0.28f,
            garmentSampleY = 0.93f,
            fallbackSkinHex = 0xFFE6B698,
            fallbackGarmentHex = 0xFFE2D8C7,
            isStylizedPixar = true,
            isFemale = true,
            headScaleFactor = 1.06f,
            bgFloodTolerance = 35f,
            bgFeatherSoftness = 20f,
            cutoutBottomY = 0.92f,
            shoulderWidthRatio = 0.88f,
            armThicknessRatio = 0.84f,
            handScaleRatio = 0.92f,
        )
    }

    fun getCached(preset: CharacterPreset): PreparedCharacterRig? = cache[preset]

    suspend fun loadRig(context: Context, preset: CharacterPreset): PreparedCharacterRig {
        cache[preset]?.let { return it }
        return withContext(Dispatchers.Default) {
            cache[preset]?.let { return@withContext it }
            val spec = specFor(preset)
            val rig = buildRigFromDrawable(context.applicationContext, spec)
            cache[preset] = rig
            rig
        }
    }

    private fun buildRigFromDrawable(
        context: Context,
        spec: CharacterPortraitSpec,
    ): PreparedCharacterRig {
        val opts = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.ARGB_8888
            inScaled = false
        }
        val rawDecoded = BitmapFactory.decodeResource(context.resources, spec.drawableRes, opts)
        val targetSize = 576
        val scaled = if (rawDecoded != null) {
            if (rawDecoded.width != targetSize || rawDecoded.height != targetSize) {
                Bitmap.createScaledBitmap(rawDecoded, targetSize, targetSize, true).also {
                    if (it !== rawDecoded) rawDecoded.recycle()
                }
            } else {
                rawDecoded
            }
        } else {
            Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
        }

        val w = scaled.width
        val h = scaled.height
        val pixels = IntArray(w * h)
        scaled.getPixels(pixels, 0, w, 0, 0, w, h)
        scaled.recycle()

        // Sample dominant face skin & garment tones right from the portrait itself so arms/hands match 1:1
        val skinSample = averageRegion(pixels, w, h, spec.cheekLeftX, spec.cheekLeftY, 0.024f)
            .blendWith(averageRegion(pixels, w, h, spec.cheekRightX, spec.cheekRightY, 0.024f), 0.5f)
            .takeIf { it != Color.Transparent } ?: Color(spec.fallbackSkinHex)

        val garmentSample = averageRegion(pixels, w, h, spec.garmentSampleX, spec.garmentSampleY, 0.036f)
            .takeIf { it != Color.Transparent } ?: Color(spec.fallbackGarmentHex)

        val shawlSample = if (spec.hasShawl) {
            averageRegion(pixels, w, h, spec.shawlSampleX, spec.shawlSampleY, 0.032f)
                .takeIf { it != Color.Transparent } ?: Color(spec.fallbackShawlHex)
        } else {
            Color(spec.fallbackShawlHex)
        }

        val outPixels = createFeatheredCutoutPixels(pixels, w, h, spec)
        val cutoutBmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        cutoutBmp.setPixels(outPixels, 0, w, 0, 0, w, h)

        val skinLight = shiftBrightness(skinSample, if (spec.isStylizedPixar) 1.15f else 1.12f, warmShift = 0.03f)
        val skinShadow = shiftBrightness(skinSample, 0.67f, warmShift = -0.02f)
        val skinSss = Color(
            red = (skinSample.red * 1.06f + 0.08f).coerceIn(0f, 1f),
            green = (skinSample.green * 0.72f).coerceIn(0f, 1f),
            blue = (skinSample.blue * 0.64f).coerceIn(0f, 1f),
            alpha = 1f,
        )

        val garmentLight = shiftBrightness(garmentSample, if (isDarkColor(garmentSample)) 1.38f else 1.12f, warmShift = 0.01f)
        val garmentShadow = shiftBrightness(garmentSample, 0.58f, warmShift = -0.02f)

        val shawlShadow = shiftBrightness(shawlSample, 0.76f, warmShift = -0.01f)

        return PreparedCharacterRig(
            spec = spec,
            headCutout = cutoutBmp.asImageBitmap(),
            skinLight = skinLight,
            skinBase = skinSample,
            skinShadow = skinShadow,
            skinSss = skinSss,
            garmentLight = garmentLight,
            garmentBase = garmentSample,
            garmentShadow = garmentShadow,
            shawlBase = shawlSample,
            shawlShadow = shawlShadow,
            hairRimTint = if (spec.isStylizedPixar) Color(0xFFFFE5CC) else Color(0xFFCDE9F5),
        )
    }

    /**
     * Border-seeded background matte removal designed specifically for dark teal/slate studio
     * backdrops: removes connected backdrop pixels around the head/hair/hijab/shoulders without
     * eroding dark hair interiors, facial features, or clothing collars, then softly feathers the
     * edge and gently fades the lower shoulder skirt so it merges invisibly into the animated torso.
     */
    private fun createFeatheredCutoutPixels(
        src: IntArray,
        w: Int,
        h: Int,
        spec: CharacterPortraitSpec,
    ): IntArray {
        val out = src.copyOf()
        val n = w * h

        // Build vertical backdrop reference profile along outer left/right border strips
        val refR = FloatArray(h)
        val refG = FloatArray(h)
        val refB = FloatArray(h)
        val stripW = max(6, w / 28)
        for (y in 0 until h) {
            var sr = 0f
            var sg = 0f
            var sb = 0f
            var cnt = 0
            val rowOff = y * w
            for (x in 0 until stripW) {
                val pL = src[rowOff + x]
                sr += AndroidColor.red(pL)
                sg += AndroidColor.green(pL)
                sb += AndroidColor.blue(pL)
                cnt++
                val pR = src[rowOff + (w - 1 - x)]
                sr += AndroidColor.red(pR)
                sg += AndroidColor.green(pR)
                sb += AndroidColor.blue(pR)
                cnt++
            }
            refR[y] = sr / cnt
            refG[y] = sg / cnt
            refB[y] = sb / cnt
        }

        // Smooth vertical reference slightly
        val sRefR = refR.copyOf()
        val sRefG = refG.copyOf()
        val sRefB = refB.copyOf()
        for (y in 2 until h - 2) {
            var tr = 0f; var tg = 0f; var tb = 0f
            for (k in -2..2) {
                tr += refR[y + k]; tg += refG[y + k]; tb += refB[y + k]
            }
            sRefR[y] = tr / 5f; sRefG[y] = tg / 5f; sRefB[y] = tb / 5f
        }

        // Global top-border anchor color for additional robustness on smooth studio gradients
        val topAnchor = averageRegion(src, w, h, 0.08f, 0.06f, 0.03f)
            .blendWith(averageRegion(src, w, h, 0.92f, 0.06f, 0.03f), 0.5f)
        val taR = topAnchor.red * 255f
        val taG = topAnchor.green * 255f
        val taB = topAnchor.blue * 255f

        val bgMask = BooleanArray(n)
        val queue = IntArray(n)
        var head = 0
        var tail = 0

        val tol = spec.bgFloodTolerance
        val tolSq = tol * tol
        val softEdge = spec.bgFeatherSoftness
        val maxYForSideSeed = (h * 0.84f).toInt().coerceIn(1, h - 1)

        fun isBackdropCandidate(idx: Int, x: Int, y: Int): Boolean {
            val p = src[idx]
            val r = AndroidColor.red(p).toFloat()
            val g = AndroidColor.green(p).toFloat()
            val b = AndroidColor.blue(p).toFloat()

            val fx = x.toFloat() / w
            val fy = y.toFloat() / h
            val nx = fx - 0.5f

            // Protect the inner face oval unconditionally so eyes/shadowed skin are never touched
            val nyFace = fy - 0.44f
            if ((nx * nx) / (0.19f * 0.19f) + (nyFace * nyFace) / (0.24f * 0.24f) < 1f) {
                return false
            }

            // Protect the entire hair crown / bun / hijab interior oval so dark hair highlights are never bitten!
            val nyHair = fy - 0.27f
            val hairHalfW = if (spec.isStylizedPixar) 0.25f else 0.21f
            val lum = 0.299f * r + 0.587f * g + 0.114f * b
            if ((nx * nx) / (hairHalfW * hairHalfW) + (nyHair * nyHair) / (0.21f * 0.21f) < 1f) {
                val chromaSpread = max(r, max(g, b)) - min(r, min(g, b))
                if (lum < 72f || chromaSpread < 26f || r > b - 6f) {
                    return false
                }
            }

            // Protect warm skin / cream shawl / warm brown hair hues strongly
            val warmth = r - b
            if (warmth > 20f && fy > 0.10f) {
                return false
            }

            // Protect dark black/charcoal clothing below the neck/shoulder zone
            val blueTint = b - r
            if (fy > 0.70f && abs(nx) < 0.34f && lum < 86f) {
                return false
            }

            val dr1 = r - sRefR[y]
            val dg1 = g - sRefG[y]
            val db1 = b - sRefB[y]
            val dRow = dr1 * dr1 + dg1 * dg1 + db1 * db1

            val dr2 = r - taR
            val dg2 = g - taG
            val db2 = b - taB
            val dTop = dr2 * dr2 + dg2 * dg2 + db2 * db2

            // Reject pixels that lack the backdrop's teal-slate hue signature near the top hair zone
            if (fy < 0.48f && abs(nx) < 0.30f && blueTint < 4f && lum < 64f) {
                return false
            }

            return min(dRow, dTop) <= tolSq
        }

        // Seed flood-fill from top edge and side edges down to shoulders
        for (x in 0 until w) {
            if (!bgMask[x] && isBackdropCandidate(x, x, 0)) {
                bgMask[x] = true
                queue[tail++] = x
            }
        }
        for (y in 0 until maxYForSideSeed) {
            val leftIdx = y * w
            if (!bgMask[leftIdx] && isBackdropCandidate(leftIdx, 0, y)) {
                bgMask[leftIdx] = true
                queue[tail++] = leftIdx
            }
            val rightIdx = y * w + (w - 1)
            if (!bgMask[rightIdx] && isBackdropCandidate(rightIdx, w - 1, y)) {
                bgMask[rightIdx] = true
                queue[tail++] = rightIdx
            }
        }

        // 4-connected BFS flood-fill
        while (head < tail) {
            val cur = queue[head++]
            val cx = cur % w
            val cy = cur / w

            if (cx > 0) {
                val ni = cur - 1
                if (!bgMask[ni] && isBackdropCandidate(ni, cx - 1, cy)) {
                    bgMask[ni] = true; queue[tail++] = ni
                }
            }
            if (cx + 1 < w) {
                val ni = cur + 1
                if (!bgMask[ni] && isBackdropCandidate(ni, cx + 1, cy)) {
                    bgMask[ni] = true; queue[tail++] = ni
                }
            }
            if (cy > 0) {
                val ni = cur - w
                if (!bgMask[ni] && isBackdropCandidate(ni, cx, cy - 1)) {
                    bgMask[ni] = true; queue[tail++] = ni
                }
            }
            if (cy + 1 < h) {
                val ni = cur + w
                if (!bgMask[ni] && isBackdropCandidate(ni, cx, cy + 1)) {
                    bgMask[ni] = true; queue[tail++] = ni
                }
            }
        }

        // Compute alpha map with soft 3px edge feathering & background color decontamination
        val alpha = FloatArray(n) { if (bgMask[it]) 0f else 1f }
        val softAlpha = FloatArray(n)
        val radius = 2
        for (y in 0 until h) {
            val y0 = max(0, y - radius)
            val y1 = min(h - 1, y + radius)
            val ny = y.toFloat() / h
            for (x in 0 until w) {
                val idx = y * w + x
                val baseA = alpha[idx]
                if (baseA == 0f) {
                    softAlpha[idx] = 0f
                    continue
                }
                var zeroCount = 0
                var total = 0
                for (yy in y0..y1) {
                    val ro = yy * w
                    val x0 = max(0, x - radius)
                    val x1 = min(w - 1, x + radius)
                    for (xx in x0..x1) {
                        if (alpha[ro + xx] == 0f) zeroCount++
                        total++
                    }
                }
                var a = if (zeroCount > 0) {
                    val p = src[idx]
                    val r = AndroidColor.red(p).toFloat()
                    val g = AndroidColor.green(p).toFloat()
                    val b = AndroidColor.blue(p).toFloat()
                    val dr = r - sRefR[y]
                    val dg = g - sRefG[y]
                    val db = b - sRefB[y]
                    val dist = sqrt(dr * dr + dg * dg + db * db)
                    val edgeRatio = 1f - (zeroCount.toFloat() / total.toFloat())
                    val colorRamp = ((dist - tol * 0.72f) / softEdge).coerceIn(0f, 1f)
                    (edgeRatio * 0.65f + colorRamp * 0.35f).coerceIn(0f, 1f)
                } else {
                    1f
                }

                // Softly taper the outer left/right lower shoulders into a rounded elliptical collar bust
                // so zero flat horizontal edges ever show across the torso!
                val nx = abs(x.toFloat() / w - 0.5f)
                val shoulderHalfW = if (spec.isFemale) 0.25f else 0.28f
                if (ny > 0.64f) {
                    val tSide = ((nx - shoulderHalfW * 0.52f) / (shoulderHalfW * 0.65f)).coerceIn(0f, 1f)
                    val verticalStrength = ((ny - 0.64f) / 0.16f).coerceIn(0f, 1f)
                    a *= smoothstep(1f - tSide * verticalStrength)
                }

                // Soft vertical fade-out along the lower collar/neck/chest
                val fadeStart = spec.torsoBlendStartY
                val fadeEnd = spec.cutoutBottomY
                if (ny > fadeStart) {
                    val t = 1f - ((ny - fadeStart) / (fadeEnd - fadeStart).coerceAtLeast(0.05f)).coerceIn(0f, 1f)
                    a *= smoothstep(t)
                }

                softAlpha[idx] = a
            }
        }

        // Write clean premult-ready ARGB with subtle teal fringe suppression at border pixels
        for (i in 0 until n) {
            val a = softAlpha[i]
            val ai = (a * 255f).toInt().coerceIn(0, 255)
            val p = src[i]
            if (ai == 0) {
                out[i] = 0
            } else {
                var r = AndroidColor.red(p)
                var g = AndroidColor.green(p)
                var b = AndroidColor.blue(p)
                if (ai < 220) {
                    val y = i / w
                    val spill = (1f - a) * 0.45f
                    r = (r + (r - sRefR[y]) * spill * 0.2f).toInt().coerceIn(0, 255)
                    g = (g - (sRefG[y] * spill * 0.12f)).toInt().coerceIn(0, 255)
                    b = (b - (sRefB[y] * spill * 0.18f)).toInt().coerceIn(0, 255)
                }
                out[i] = AndroidColor.argb(ai, r, g, b)
            }
        }
        return out
    }

    private fun averageRegion(
        pixels: IntArray,
        w: Int,
        h: Int,
        cxNorm: Float,
        cyNorm: Float,
        rNorm: Float,
    ): Color {
        val cx = (cxNorm * w).toInt().coerceIn(0, w - 1)
        val cy = (cyNorm * h).toInt().coerceIn(0, h - 1)
        val rad = max(2, (rNorm * min(w, h)).toInt())
        var sr = 0f
        var sg = 0f
        var sb = 0f
        var count = 0
        for (y in max(0, cy - rad)..min(h - 1, cy + rad)) {
            val ro = y * w
            for (x in max(0, cx - rad)..min(w - 1, cx + rad)) {
                val p = pixels[ro + x]
                sr += AndroidColor.red(p)
                sg += AndroidColor.green(p)
                sb += AndroidColor.blue(p)
                count++
            }
        }
        if (count == 0) return Color.Transparent
        return Color(
            red = (sr / count / 255f).coerceIn(0f, 1f),
            green = (sg / count / 255f).coerceIn(0f, 1f),
            blue = (sb / count / 255f).coerceIn(0f, 1f),
            alpha = 1f,
        )
    }

    private fun isDarkColor(c: Color): Boolean = (0.299f * c.red + 0.587f * c.green + 0.114f * c.blue) < 0.34f

    private fun shiftBrightness(c: Color, factor: Float, warmShift: Float = 0f): Color = Color(
        red = (c.red * factor + warmShift).coerceIn(0f, 1f),
        green = (c.green * factor + warmShift * 0.4f).coerceIn(0f, 1f),
        blue = (c.blue * factor - warmShift * 0.5f).coerceIn(0f, 1f),
        alpha = 1f,
    )

    private fun Color.blendWith(other: Color, t: Float): Color {
        val c = t.coerceIn(0f, 1f)
        return Color(
            red = red + (other.red - red) * c,
            green = green + (other.green - green) * c,
            blue = blue + (other.blue - blue) * c,
            alpha = 1f,
        )
    }

    private fun smoothstep(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return x * x * (3f - 2f * x)
    }
}

/**
 * Helper used to tint the character's garment subtly if the user switches OutfitTheme away from
 * the portrait's default studio outfit, keeping the iconic original portrait colors crisp by default.
 */
fun blendIntColor(a: Color, b: Color, t: Float): Color {
    val c = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * c,
        green = a.green + (b.green - a.green) * c,
        blue = a.blue + (b.blue - a.blue) * c,
        alpha = a.alpha + (b.alpha - a.alpha) * c,
    )
}

fun Color.darker(factor: Float = 0.72f): Color = Color(
    red = (red * factor).coerceIn(0f, 1f),
    green = (green * factor).coerceIn(0f, 1f),
    blue = (blue * factor).coerceIn(0f, 1f),
    alpha = alpha,
)

fun Color.lighter(factor: Float = 1.22f): Color = Color(
    red = (red * factor).coerceIn(0f, 1f),
    green = (green * factor).coerceIn(0f, 1f),
    blue = (blue * factor).coerceIn(0f, 1f),
    alpha = alpha,
)
