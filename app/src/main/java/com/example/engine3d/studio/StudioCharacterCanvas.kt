package com.example.engine3d.studio

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.engine3d.AvatarPalette
import com.example.engine3d.SignMath3D
import com.example.model.AppSettings
import com.example.model.AvatarOutfitTheme
import com.example.model.CameraPreset
import com.example.model.CharacterRenderPipeline
import com.example.model.FacialExpression
import com.example.model.HandPose
import com.example.model.LightingMood
import com.example.model.SignKeyframe
import com.example.model.SignWord
import com.example.model.Vec3
import com.example.model.lerpAngle
import com.example.model.lerpFloat
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * High-resolution 2.5D Studio Articulated Character Stage.
 * Renders the EXACT character portraits from Settings (Realistic Man/Woman & Pixar-3D Man/Woman)
 * seamlessly composited onto a richly shaded, breathing upper body with smoothly articulated
 * IK sleeves and anatomically sculpted 5-finger signing hands — completely eliminating the old
 * low-poly procedural mannequin.
 */
@Composable
fun StudioCharacterStage(
    activeSign: SignWord,
    progress: Float,
    settings: AppSettings,
    palette: AvatarPalette,
    cameraPreset: CameraPreset,
    dragYawOffset: Float,
    dragPitchOffset: Float,
    pinchZoomFactor: Float,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val targetSpec = remember(settings.characterGender, settings.characterStyle) {
        CharacterRigRepository.specFor(settings.characterGender, settings.characterStyle)
    }
    var activeRig by remember(targetSpec.preset) {
        mutableStateOf(CharacterRigRepository.getCached(targetSpec.preset))
    }

    LaunchedEffect(targetSpec.preset) {
        if (activeRig == null || activeRig?.spec?.preset != targetSpec.preset) {
            activeRig = CharacterRigRepository.loadRig(context, targetSpec.preset)
        }
    }

    // Continuous 60fps animation clock for natural breathing, blinking, idle sway, and smooth IK damping
    var frameNanos by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { nanos ->
                frameNanos = nanos
            }
        }
    }

    val animState = remember { SmoothRigState() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val rig = activeRig ?: return@Canvas
        val spec = rig.spec

        val nowSec = if (frameNanos == 0L) 0f else (frameNanos / 1_000_000_000.0).toFloat()
        val dt = if (animState.lastSec <= 0f) 0.016f else (nowSec - animState.lastSec).coerceIn(0.004f, 0.05f)
        animState.lastSec = nowSec

        val w = size.width
        val h = size.height
        val minDim = min(w, h)

        // Smooth camera damping (independent of frame rate)
        val targetYaw = (cameraPreset.yawDeg * 0.42f + dragYawOffset * 0.35f).coerceIn(-34f, 34f)
        val targetPitch = (cameraPreset.pitchDeg * 0.35f + dragPitchOffset * 0.30f).coerceIn(-16f, 20f)
        val targetZoom = (cameraPreset.zoom * pinchZoomFactor).coerceIn(0.76f, 2.35f)
        val camAlpha = 1f - exp(-dt * 9.5f)
        animState.curYaw += (targetYaw - animState.curYaw) * camAlpha
        animState.curPitch += (targetPitch - animState.curPitch) * camAlpha
        animState.curZoom += (targetZoom - animState.curZoom) * camAlpha

        val yawNorm = animState.curYaw / 34f
        val pitchNorm = animState.curPitch / 20f

        // Smooth exponential damping on signing keyframes so hand transitions stay ultra-fluid
        val rawKf = SignMath3D.sampleKeyframes(activeSign.keyframes, progress)
        val mirroredKf = if (settings.mirrorMode) mirrorKeyframe(rawKf) else rawKf
        val smoothness = settings.animationSmoothness.coerceIn(0.25f, 1.6f)
        val dampRate = (16f / (0.65f + smoothness * 0.85f)).coerceIn(5.5f, 24f)
        val kfAlpha = 1f - exp(-dt * dampRate)
        val kf = animState.smooth(mirroredKf, kfAlpha)

        // Natural breathing & micro-sway
        val breath = sin(nowSec * 1.65f)
        val microSway = sin(nowSec * 0.85f) * 0.5f + cos(nowSec * 1.35f) * 0.5f

        // Periodic natural eye blink (~every 4.2s, crisp 0.16s close-open curve)
        val blinkPhase = (nowSec + 1.1f) % 4.3f
        val blinkAmount = when {
            blinkPhase < 0.08f -> blinkPhase / 0.08f
            blinkPhase < 0.17f -> 1f - ((blinkPhase - 0.08f) / 0.09f)
            else -> 0f
        }.coerceIn(0f, 1f)

        // Resolve rendering shader profile aesthetics
        val pipeline = settings.renderPipeline
        val lightingMood = settings.lightingMood
        val rimColor = when (pipeline) {
            CharacterRenderPipeline.UNREAL_METAHUMAN -> Color(0xFFFFCF91)
            CharacterRenderPipeline.UNITY_HDRP -> Color(0xFF7CF7FF)
            CharacterRenderPipeline.STANDARD_GL -> palette.rimGlow
        }
        val keyTint = when (lightingMood) {
            LightingMood.STUDIO_SOFT -> Color(0xFFFFF4E6)
            LightingMood.DRAMATIC_RIM -> Color(0xFFFFDFB8)
            LightingMood.DAYLIGHT_CLEAN -> Color(0xFFF6FAFF)
        }

        // Preserve each portrait's exact iconic outfit colors when default studio theme is active
        val outfitBlend = if (settings.outfitTheme == AvatarOutfitTheme.TURQUOISE_STUDIO) 0f else 0.52f
        val garmentBase = blendIntColor(rig.garmentBase, palette.outfitBase, outfitBlend)
        val garmentLight = blendIntColor(rig.garmentLight, palette.outfitLight, outfitBlend)
        val garmentShadow = blendIntColor(rig.garmentShadow, palette.outfitShadow, outfitBlend)

        // 1. Studio Backdrop with parallax bokeh & volumetric softbox glow
        drawStudioBackdrop(
            w = w,
            h = h,
            palette = palette,
            pipeline = pipeline,
            lightingMood = lightingMood,
            rimColor = rimColor,
            keyTint = keyTint,
            showGrid = settings.showStudioGrid,
            parallaxX = -yawNorm * w * 0.045f,
            parallaxY = -pitchNorm * h * 0.03f,
            timeSec = nowSec,
        )

        // Character Anchor & Adaptive Framing (zoomable, works seamlessly in compact 230dp & tall stages)
        val baseScale = min(w * 0.90f, h * 0.94f)
        val stageCenterX = w * 0.5f + yawNorm * w * 0.025f
        val stageFocusShiftY = if (cameraPreset == CameraPreset.HANDS_CLOSE) 0.055f else 0.0f
        val stageCenterY = h * (0.61f + stageFocusShiftY) + pitchNorm * h * 0.025f + breath * minDim * 0.0045f

        withTransform({
            scale(
                scaleX = animState.curZoom,
                scaleY = animState.curZoom,
                pivot = Offset(stageCenterX, stageCenterY - baseScale * 0.04f),
            )
        }) {
            val torsoWidth = baseScale * 0.52f * spec.shoulderWidthRatio
            val shoulderHalfW = torsoWidth * 0.52f
            val shoulderY = stageCenterY - baseScale * 0.095f + breath * baseScale * 0.006f
            val waistY = stageCenterY + baseScale * 0.64f

            // Subtle torso sway & yaw shift from signing keyframe
            val torsoLeanX = (kf.torsoYaw * 0.0022f + microSway * 0.004f) * baseScale
            val chestCenterX = stageCenterX + torsoLeanX

            val portraitDrawSize = baseScale * 0.59f * spec.headScaleFactor
            val portraitTopLeftX = chestCenterX - portraitDrawSize * 0.50f + yawNorm * baseScale * 0.014f
            val portraitTopY = shoulderY + baseScale * 0.072f - portraitDrawSize * spec.shoulderLineY + breath * baseScale * 0.004f

            // Soft studio halo behind character silhouette
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        rimColor.copy(alpha = when (pipeline) {
                            CharacterRenderPipeline.UNREAL_METAHUMAN -> 0.20f
                            CharacterRenderPipeline.UNITY_HDRP -> 0.22f
                            CharacterRenderPipeline.STANDARD_GL -> 0.13f
                        }),
                        Color.Transparent,
                    ),
                    center = Offset(chestCenterX, shoulderY - baseScale * 0.12f),
                    radius = baseScale * 0.68f,
                ),
                radius = baseScale * 0.68f,
                center = Offset(chestCenterX, shoulderY - baseScale * 0.12f),
            )

            // Back-layer motion trails (if hands sweep behind)
            val rightArmGeom = solveArmScreenSpace(
                isRight = true,
                shoulderScreen = Offset(chestCenterX + shoulderHalfW * 0.90f, shoulderY + baseScale * 0.015f),
                handPose = kf.rightHand,
                stageCenterX = chestCenterX,
                stageCenterY = stageCenterY,
                baseScale = baseScale,
                yawRad = animState.curYaw * (PI / 180.0).toFloat() * 0.55f,
            )
            val leftArmGeom = solveArmScreenSpace(
                isRight = false,
                shoulderScreen = Offset(chestCenterX - shoulderHalfW * 0.90f, shoulderY + baseScale * 0.015f),
                handPose = kf.leftHand,
                stageCenterX = chestCenterX,
                stageCenterY = stageCenterY,
                baseScale = baseScale,
                yawRad = animState.curYaw * (PI / 180.0).toFloat() * 0.55f,
            )

            // 2. Sculpted Upper Torso & Garment Continuation (matches exact portrait shirt/sweater/shawl!)
            drawSculptedTorso(
                centerX = chestCenterX,
                shoulderY = shoulderY,
                waistY = waistY,
                shoulderHalfW = shoulderHalfW,
                garmentLight = garmentLight,
                garmentBase = garmentBase,
                garmentShadow = garmentShadow,
                shawlBase = rig.shawlBase,
                shawlShadow = rig.shawlShadow,
                rimColor = rimColor,
                spec = spec,
                pipeline = pipeline,
                isMaleShirt = !spec.isFemale && !spec.isStylizedPixar,
                isMaleTurtleneck = !spec.isFemale && spec.isStylizedPixar,
            )

            // 3. Soft Ambient Occlusion shadows cast by arms/hands onto the torso
            drawArmCastShadow(rightArmGeom, baseScale, spec.armThicknessRatio, Offset(-baseScale * 0.018f, baseScale * 0.020f))
            drawArmCastShadow(leftArmGeom, baseScale, spec.armThicknessRatio, Offset(-baseScale * 0.010f, baseScale * 0.020f))

            // 4. Portrait Head, Hair, Hijab, Neck & Exact Authentic Face (Animated tilt + blink + expression!)
            val headPivotX = chestCenterX + yawNorm * baseScale * 0.012f
            val headPivotY = portraitTopY + portraitDrawSize * spec.neckPivotY
            val headTiltDeg = (kf.headRoll * 0.45f + kf.headYaw * 0.14f + microSway * 0.8f).coerceIn(-12f, 12f)
            val headNodY = (kf.headPitch * 0.0012f + breath * 0.003f) * baseScale
            val headShiftX = (kf.headYaw * 0.0011f) * baseScale

            withTransform({
                translate(left = headShiftX, top = headNodY)
                rotate(degrees = headTiltDeg, pivot = Offset(headPivotX, headPivotY))
            }) {
                // Soft rim aura directly hugging the head/hair silhouette
                val hairHaloRadius = portraitDrawSize * 0.44f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            rimColor.copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                        center = Offset(headPivotX - portraitDrawSize * 0.06f, portraitTopY + portraitDrawSize * 0.34f),
                        radius = hairHaloRadius,
                    ),
                    radius = hairHaloRadius,
                    center = Offset(headPivotX - portraitDrawSize * 0.06f, portraitTopY + portraitDrawSize * 0.34f),
                )

                drawImage(
                    image = rig.headCutout,
                    dstOffset = IntOffset(portraitTopLeftX.roundToInt(), portraitTopY.roundToInt()),
                    dstSize = IntSize(portraitDrawSize.roundToInt(), portraitDrawSize.roundToInt()),
                )

                // Soft expression-reactive lighting tint (warm cheek glow for smile/warm, subtle cool for sad)
                drawExpressionLightingOverlay(
                    expression = kf.expression,
                    portraitTopLeftX = portraitTopLeftX,
                    portraitTopY = portraitTopY,
                    portraitSize = portraitDrawSize,
                    spec = spec,
                )

                // Smooth natural blinking eyelids accurately mapped over the portrait's real eyes
                if (blinkAmount > 0.02f) {
                    drawNaturalBlinkingEyelids(
                        portraitTopLeftX = portraitTopLeftX,
                        portraitTopY = portraitTopY,
                        portraitSize = portraitDrawSize,
                        spec = spec,
                        rig = rig,
                        blinkAmount = blinkAmount,
                    )
                }
            }

            // Re-blend lower shawl drape neatly over chest center for realistic woman (keeps scarf flowing!)
            if (spec.hasShawl) {
                drawFrontShawlDrape(
                    centerX = chestCenterX,
                    shoulderY = shoulderY,
                    waistY = waistY,
                    shoulderHalfW = shoulderHalfW,
                    shawlBase = rig.shawlBase,
                    shawlShadow = rig.shawlShadow,
                    rimColor = rimColor,
                )
            }

            // 5. Optional 3D-style glowing motion trajectory ribbon trails
            if (settings.showMotionTrails && settings.trailIntensity > 0.05f) {
                if (activeSign.trailRight) {
                    drawMotionTrail(
                        keyframes = activeSign.keyframes,
                        progress = progress,
                        isRight = true,
                        mirror = settings.mirrorMode,
                        stageCenterX = chestCenterX,
                        stageCenterY = stageCenterY,
                        baseScale = baseScale,
                        yawRad = animState.curYaw * (PI / 180.0).toFloat() * 0.55f,
                        color = palette.rimGlow,
                        intensity = settings.trailIntensity,
                    )
                }
                if (activeSign.trailLeft) {
                    drawMotionTrail(
                        keyframes = activeSign.keyframes,
                        progress = progress,
                        isRight = false,
                        mirror = settings.mirrorMode,
                        stageCenterX = chestCenterX,
                        stageCenterY = stageCenterY,
                        baseScale = baseScale,
                        yawRad = animState.curYaw * (PI / 180.0).toFloat() * 0.55f,
                        color = palette.warmAccent,
                        intensity = settings.trailIntensity,
                    )
                }
            }

            // 6. Articulated Sleeves + Sculpted 5-Finger Signing Hands (sorted by depth!)
            val armsOrdered = if (rightArmGeom.depth <= leftArmGeom.depth) {
                listOf(rightArmGeom to kf.rightHand, leftArmGeom to kf.leftHand)
            } else {
                listOf(leftArmGeom to kf.leftHand, rightArmGeom to kf.rightHand)
            }

            armsOrdered.forEach { (geom, handPose) ->
                drawSculptedArmSleeve(
                    geom = geom,
                    baseScale = baseScale,
                    thicknessRatio = spec.armThicknessRatio,
                    garmentLight = garmentLight,
                    garmentBase = garmentBase,
                    garmentShadow = garmentShadow,
                    rimColor = rimColor,
                    skinBase = rig.skinBase,
                    skinShadow = rig.skinShadow,
                    isStylizedPixar = spec.isStylizedPixar,
                    isFemale = spec.isFemale,
                    hasRolledCuff = !spec.isFemale && !spec.isStylizedPixar,
                )
                drawSculptedSigningHand(
                    geom = geom,
                    pose = handPose,
                    baseScale = baseScale * spec.handScaleRatio,
                    rig = rig,
                    rimColor = rimColor,
                    pipeline = pipeline,
                    highQuality = settings.highQualityShading,
                )
            }
        }

        // Subtle cinematic vignette & lens grading matching Unreal / Unity shader profiles
        drawCinematicVignette(w, h, pipeline)
    }
}

private class SmoothRigState {
    var lastSec: Float = 0f
    var curYaw: Float = 0f
    var curPitch: Float = 2f
    var curZoom: Float = 1f
    private var smoothedKf: SignKeyframe? = null

    fun smooth(target: SignKeyframe, alpha: Float): SignKeyframe {
        val prev = smoothedKf ?: run {
            smoothedKf = target
            return target
        }
        val next = SignKeyframe(
            progress = target.progress,
            rightHand = HandPose.lerp(prev.rightHand, target.rightHand, alpha),
            leftHand = HandPose.lerp(prev.leftHand, target.leftHand, alpha),
            headPitch = lerpAngle(prev.headPitch, target.headPitch, alpha),
            headYaw = lerpAngle(prev.headYaw, target.headYaw, alpha),
            headRoll = lerpAngle(prev.headRoll, target.headRoll, alpha),
            torsoPitch = lerpFloat(prev.torsoPitch, target.torsoPitch, alpha),
            torsoYaw = lerpFloat(prev.torsoYaw, target.torsoYaw, alpha),
            expression = target.expression,
        )
        smoothedKf = next
        return next
    }
}

private data class ArmScreenGeometry(
    val isRight: Boolean,
    val shoulder: Offset,
    val elbow: Offset,
    val wrist: Offset,
    val depth: Float,
    val handScale: Float,
)

private fun mirrorKeyframe(kf: SignKeyframe): SignKeyframe {
    fun mirrorPose(p: HandPose) = p.copy(
        wrist = Vec3(-p.wrist.x, p.wrist.y, p.wrist.z),
        palmYaw = -p.palmYaw,
        palmRoll = -p.palmRoll,
    )
    return kf.copy(
        rightHand = mirrorPose(kf.leftHand),
        leftHand = mirrorPose(kf.rightHand),
        headYaw = -kf.headYaw,
        headRoll = -kf.headRoll,
        torsoYaw = -kf.torsoYaw,
    )
}

private fun solveArmScreenSpace(
    isRight: Boolean,
    shoulderScreen: Offset,
    handPose: HandPose,
    stageCenterX: Float,
    stageCenterY: Float,
    baseScale: Float,
    yawRad: Float,
): ArmScreenGeometry {
    // Map world-space signing coordinates (meters-like) neatly onto 2.5D studio canvas coordinates
    val wx = handPose.wrist.x
    val wy = handPose.wrist.y
    val wz = handPose.wrist.z

    // Slight perspective projection with camera yaw
    val rx = wx * cos(yawRad) + wz * sin(yawRad)
    val rz = -wx * sin(yawRad) + wz * cos(yawRad)
    val perspective = (1.0f + rz * 0.62f).coerceIn(0.82f, 1.32f)

    // NOTE: In SignModels.kt signer faces viewer:
    //   +X is viewer's right (signer's left visually if facing, wait: RestRight is +0.24f so viewer's right!)
    //   +Y is UP (head ~ +0.44, shoulder ~ +0.18, waist ~ -0.25)
    val wristScreen = Offset(
        x = stageCenterX + rx * baseScale * 0.98f * perspective,
        y = stageCenterY - (wy - 0.02f) * baseScale * 0.94f * perspective,
    )

    val upperLen = baseScale * 0.255f
    val lowerLen = baseScale * 0.245f
    val elbow = solve2DIkElbow(
        shoulder = shoulderScreen,
        wrist = wristScreen,
        upperLen = upperLen,
        lowerLen = lowerLen,
        bendOutwardSign = if (isRight) 1f else -1f,
    )

    return ArmScreenGeometry(
        isRight = isRight,
        shoulder = shoulderScreen,
        elbow = elbow,
        wrist = wristScreen,
        depth = rz,
        handScale = perspective,
    )
}

private fun solve2DIkElbow(
    shoulder: Offset,
    wrist: Offset,
    upperLen: Float,
    lowerLen: Float,
    bendOutwardSign: Float,
): Offset {
    val dx = wrist.x - shoulder.x
    val dy = wrist.y - shoulder.y
    val rawDist = hypot(dx, dy).coerceAtLeast(1f)
    val maxReach = (upperLen + lowerLen) * 0.985f
    val minReach = abs(upperLen - lowerLen) + 6f
    val dist = rawDist.coerceIn(minReach, maxReach)

    val ux = dx / rawDist
    val uy = dy / rawDist

    val cosA = ((upperLen * upperLen + dist * dist - lowerLen * lowerLen) / (2f * upperLen * dist))
        .coerceIn(-1f, 1f)
    val sinA = kotlin.math.sqrt((1f - cosA * cosA).coerceAtLeast(0f))

    // Two candidate perpendiculars; pick the natural outward/downward elbow bend
    val px1 = -uy
    val py1 = ux
    val px2 = uy
    val py2 = -ux

    val score1 = px1 * bendOutwardSign * 0.90f + py1 * 0.65f
    val score2 = px2 * bendOutwardSign * 0.90f + py2 * 0.65f
    val px = if (score1 >= score2) px1 else px2
    val py = if (score1 >= score2) py1 else py2

    return Offset(
        x = shoulder.x + ux * (upperLen * cosA) + px * (upperLen * sinA),
        y = shoulder.y + uy * (upperLen * cosA) + py * (upperLen * sinA),
    )
}

private fun DrawScope.drawStudioBackdrop(
    w: Float,
    h: Float,
    palette: AvatarPalette,
    pipeline: CharacterRenderPipeline,
    lightingMood: LightingMood,
    rimColor: Color,
    keyTint: Color,
    showGrid: Boolean,
    parallaxX: Float,
    parallaxY: Float,
    timeSec: Float,
) {
    val topCol = when (pipeline) {
        CharacterRenderPipeline.UNREAL_METAHUMAN -> blendIntColor(palette.studioBgTop, Color(0xFF0A141C), 0.35f)
        CharacterRenderPipeline.UNITY_HDRP -> blendIntColor(palette.studioBgTop, Color(0xFF132C3B), 0.45f)
        CharacterRenderPipeline.STANDARD_GL -> palette.studioBgTop
    }
    val midCol = when (pipeline) {
        CharacterRenderPipeline.UNREAL_METAHUMAN -> blendIntColor(palette.studioBgMid, Color(0xFF163240), 0.35f)
        CharacterRenderPipeline.UNITY_HDRP -> blendIntColor(palette.studioBgMid, Color(0xFF214E63), 0.45f)
        CharacterRenderPipeline.STANDARD_GL -> palette.studioBgMid
    }
    val botCol = palette.studioBgBottom

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(topCol, midCol, botCol),
            startY = 0f,
            endY = h,
        ),
    )

    // Soft studio key-light spotlight dome behind the signer
    val keyCenter = Offset(w * 0.50f + parallaxX * 0.6f, h * 0.34f + parallaxY * 0.6f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                keyTint.copy(alpha = when (lightingMood) {
                    LightingMood.DAYLIGHT_CLEAN -> 0.22f
                    LightingMood.DRAMATIC_RIM -> 0.12f
                    LightingMood.STUDIO_SOFT -> 0.16f
                }),
                rimColor.copy(alpha = 0.08f),
                Color.Transparent,
            ),
            center = keyCenter,
            radius = max(w, h) * 0.72f,
        ),
        radius = max(w, h) * 0.72f,
        center = keyCenter,
    )

    // Subtle cinematic studio bokeh orbs for depth & premium polish
    val bokehSeeds = listOf(
        Triple(0.18f, 0.24f, 0.13f),
        Triple(0.84f, 0.28f, 0.11f),
        Triple(0.28f, 0.68f, 0.15f),
        Triple(0.76f, 0.72f, 0.14f),
    )
    bokehSeeds.forEachIndexed { idx, (bx, by, br) ->
        val drift = sin(timeSec * (0.35f + idx * 0.1f) + idx * 1.4f) * h * 0.012f
        val center = Offset(w * bx + parallaxX * (0.9f + idx * 0.15f), h * by + parallaxY + drift)
        val radius = min(w, h) * br
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (idx % 2 == 0) rimColor else palette.warmAccent).copy(alpha = 0.065f),
                    Color.Transparent,
                ),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )
    }

    // Optional studio floor perspective grid at the bottom edge
    if (showGrid) {
        val horizonY = h * 0.78f + parallaxY * 0.4f
        val gridCol = palette.gridColor.copy(alpha = 0.22f)
        for (i in 0..4) {
            val t = (i / 4f)
            val y = horizonY + (h - horizonY) * (t * t)
            drawLine(gridCol, Offset(0f, y), Offset(w, y), strokeWidth = 1.2f)
        }
        val vpX = w * 0.5f + parallaxX * 0.35f
        for (i in -4..4) {
            val bx = vpX + i * w * 0.24f
            drawLine(gridCol, Offset(vpX + i * w * 0.05f, horizonY), Offset(bx, h), strokeWidth = 1.2f)
        }
    }
}

private fun DrawScope.drawSculptedTorso(
    centerX: Float,
    shoulderY: Float,
    waistY: Float,
    shoulderHalfW: Float,
    garmentLight: Color,
    garmentBase: Color,
    garmentShadow: Color,
    shawlBase: Color,
    shawlShadow: Color,
    rimColor: Color,
    spec: CharacterPortraitSpec,
    pipeline: CharacterRenderPipeline,
    isMaleShirt: Boolean,
    isMaleTurtleneck: Boolean,
) {
    val waistHalfW = shoulderHalfW * if (spec.isFemale) 0.74f else 0.80f

    val torsoPath = Path().apply {
        moveTo(centerX - shoulderHalfW * 0.42f, shoulderY - (waistY - shoulderY) * 0.06f)
        cubicTo(
            centerX - shoulderHalfW * 0.78f, shoulderY - (waistY - shoulderY) * 0.04f,
            centerX - shoulderHalfW * 1.02f, shoulderY + (waistY - shoulderY) * 0.02f,
            centerX - shoulderHalfW * 0.96f, shoulderY + (waistY - shoulderY) * 0.16f,
        )
        cubicTo(
            centerX - shoulderHalfW * 0.90f, shoulderY + (waistY - shoulderY) * 0.45f,
            centerX - waistHalfW * 1.02f, waistY - (waistY - shoulderY) * 0.15f,
            centerX - waistHalfW, waistY,
        )
        lineTo(centerX + waistHalfW, waistY)
        cubicTo(
            centerX + waistHalfW * 1.02f, waistY - (waistY - shoulderY) * 0.15f,
            centerX + shoulderHalfW * 0.90f, shoulderY + (waistY - shoulderY) * 0.45f,
            centerX + shoulderHalfW * 0.96f, shoulderY + (waistY - shoulderY) * 0.16f,
        )
        cubicTo(
            centerX + shoulderHalfW * 1.02f, shoulderY + (waistY - shoulderY) * 0.02f,
            centerX + shoulderHalfW * 0.78f, shoulderY - (waistY - shoulderY) * 0.04f,
            centerX + shoulderHalfW * 0.42f, shoulderY - (waistY - shoulderY) * 0.06f,
        )
        close()
    }

    // Soft silhouette drop shadow
    drawPath(
        path = torsoPath,
        color = Color.Black.copy(alpha = 0.25f),
    )

    // Volumetric cloth gradient (left-side key light, soft center form, cool shadow edge)
    drawPath(
        path = torsoPath,
        brush = Brush.horizontalGradient(
            colors = listOf(
                garmentLight,
                garmentBase,
                garmentBase,
                garmentShadow,
            ),
            startX = centerX - shoulderHalfW,
            endX = centerX + shoulderHalfW,
        ),
    )

    // Subtle vertical cloth fold & chest sheen
    clipPath(torsoPath) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (pipeline == CharacterRenderPipeline.UNITY_HDRP) 0.14f else 0.09f),
                    Color.Transparent,
                    Color.Black.copy(alpha = 0.26f),
                ),
                startY = shoulderY,
                endY = waistY,
            ),
            topLeft = Offset(centerX - shoulderHalfW, shoulderY - 30f),
            size = Size(shoulderHalfW * 2f, waistY - shoulderY + 30f),
        )

        // Subtle knitted rib texture for animated characters & female realistic sweater
        if (!isMaleShirt) {
            val stripeStep = shoulderHalfW * 0.085f
            var x = centerX - shoulderHalfW
            while (x < centerX + shoulderHalfW) {
                drawLine(
                    color = Color.Black.copy(alpha = if (spec.isStylizedPixar) 0.065f else 0.045f),
                    start = Offset(x, shoulderY),
                    end = Offset(x, waistY),
                    strokeWidth = 2f,
                )
                x += stripeStep
            }
        }

        // Authentic shirt center placket + subtle buttons for realistic male portrait
        if (isMaleShirt) {
            val placketW = shoulderHalfW * 0.11f
            drawRect(
                color = garmentShadow.copy(alpha = 0.35f),
                topLeft = Offset(centerX - placketW * 0.5f, shoulderY + 8f),
                size = Size(placketW, waistY - shoulderY),
            )
            drawLine(
                color = garmentLight.copy(alpha = 0.30f),
                start = Offset(centerX - placketW * 0.5f, shoulderY + 8f),
                end = Offset(centerX - placketW * 0.5f, waistY),
                strokeWidth = 1.6f,
            )
            for (i in 1..4) {
                val by = shoulderY + (waistY - shoulderY) * (i * 0.155f)
                drawCircle(Color(0xFF1A1F24), radius = shoulderHalfW * 0.025f, center = Offset(centerX, by))
                drawCircle(Color.White.copy(alpha = 0.25f), radius = shoulderHalfW * 0.010f, center = Offset(centerX - 1.5f, by - 1.5f))
            }
        }

        // Subtle turtleneck rib shading for animated male
        if (isMaleTurtleneck) {
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(garmentLight.copy(alpha = 0.20f), Color.Transparent),
                ),
                topLeft = Offset(centerX - shoulderHalfW * 0.50f, shoulderY - 12f),
                size = Size(shoulderHalfW, shoulderHalfW * 0.32f),
            )
        }
    }

    // Subtle rim light edge hugging left/top shoulders
    drawPath(
        path = torsoPath,
        color = rimColor.copy(alpha = when (pipeline) {
            CharacterRenderPipeline.UNREAL_METAHUMAN -> 0.28f
            CharacterRenderPipeline.UNITY_HDRP -> 0.34f
            CharacterRenderPipeline.STANDARD_GL -> 0.16f
        }),
        style = Stroke(width = 2.6f),
    )

    // Keep shawl collar softly echoed under neck if female realistic
    if (spec.hasShawl) {
        drawOval(
            color = shawlShadow.copy(alpha = 0.22f),
            topLeft = Offset(centerX - shoulderHalfW * 0.52f, shoulderY - 8f),
            size = Size(shoulderHalfW * 1.04f, shoulderHalfW * 0.42f),
        )
    }
}

private fun DrawScope.drawFrontShawlDrape(
    centerX: Float,
    shoulderY: Float,
    waistY: Float,
    shoulderHalfW: Float,
    shawlBase: Color,
    shawlShadow: Color,
    rimColor: Color,
) {
    // Graceful soft draped scarf fold falling lightly over chest center (matching img_char_female_real.jpg)
    val drape = Path().apply {
        moveTo(centerX - shoulderHalfW * 0.46f, shoulderY - shoulderHalfW * 0.08f)
        cubicTo(
            centerX - shoulderHalfW * 0.12f, shoulderY + shoulderHalfW * 0.42f,
            centerX + shoulderHalfW * 0.32f, shoulderY + shoulderHalfW * 0.38f,
            centerX + shoulderHalfW * 0.52f, shoulderY - shoulderHalfW * 0.04f,
        )
        cubicTo(
            centerX + shoulderHalfW * 0.60f, shoulderY + shoulderHalfW * 0.18f,
            centerX + shoulderHalfW * 0.38f, shoulderY + shoulderHalfW * 0.62f,
            centerX + shoulderHalfW * 0.18f, waistY,
        )
        lineTo(centerX - shoulderHalfW * 0.12f, waistY)
        cubicTo(
            centerX - shoulderHalfW * 0.08f, shoulderY + shoulderHalfW * 0.54f,
            centerX - shoulderHalfW * 0.42f, shoulderY + shoulderHalfW * 0.30f,
            centerX - shoulderHalfW * 0.56f, shoulderY + shoulderHalfW * 0.04f,
        )
        close()
    }
    drawPath(
        path = drape,
        color = Color.Black.copy(alpha = 0.16f),
    )
    drawPath(
        path = drape,
        brush = Brush.verticalGradient(
            colors = listOf(
                shawlBase.copy(alpha = 0.96f),
                shawlBase.copy(alpha = 0.88f),
                shawlShadow.copy(alpha = 0.82f),
            ),
            startY = shoulderY - shoulderHalfW * 0.08f,
            endY = waistY,
        ),
    )
    drawPath(
        path = drape,
        color = rimColor.copy(alpha = 0.14f),
        style = Stroke(width = 1.6f),
    )
}

private fun DrawScope.drawExpressionLightingOverlay(
    expression: FacialExpression,
    portraitTopLeftX: Float,
    portraitTopY: Float,
    portraitSize: Float,
    spec: CharacterPortraitSpec,
) {
    val cheekY = portraitTopY + portraitSize * ((spec.cheekLeftY + spec.cheekRightY) * 0.5f)
    val leftCheek = Offset(portraitTopLeftX + portraitSize * spec.cheekLeftX, cheekY)
    val rightCheek = Offset(portraitTopLeftX + portraitSize * spec.cheekRightX, cheekY)
    val r = portraitSize * 0.085f

    when (expression) {
        FacialExpression.SMILE, FacialExpression.WARM -> {
            val blushCol = Color(0xFFFF8C7C).copy(alpha = if (spec.isStylizedPixar) 0.16f else 0.11f)
            drawCircle(
                brush = Brush.radialGradient(listOf(blushCol, Color.Transparent), leftCheek, r),
                radius = r,
                center = leftCheek,
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(blushCol, Color.Transparent), rightCheek, r),
                radius = r,
                center = rightCheek,
            )
        }
        FacialExpression.QUESTION -> {
            val browPt = Offset(portraitTopLeftX + portraitSize * 0.5f, portraitTopY + portraitSize * (spec.eyeLeftY - 0.09f))
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFFF4D2).copy(alpha = 0.14f), Color.Transparent), browPt, portraitSize * 0.16f),
                radius = portraitSize * 0.16f,
                center = browPt,
            )
        }
        FacialExpression.SAD -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF3E658C).copy(alpha = 0.14f), Color.Transparent),
                    Offset(portraitTopLeftX + portraitSize * 0.5f, portraitTopY + portraitSize * 0.45f),
                    portraitSize * 0.30f,
                ),
                radius = portraitSize * 0.30f,
                center = Offset(portraitTopLeftX + portraitSize * 0.5f, portraitTopY + portraitSize * 0.45f),
            )
        }
        else -> Unit
    }
}

private fun DrawScope.drawNaturalBlinkingEyelids(
    portraitTopLeftX: Float,
    portraitTopY: Float,
    portraitSize: Float,
    spec: CharacterPortraitSpec,
    rig: PreparedCharacterRig,
    blinkAmount: Float,
) {
    val eyes = listOf(
        Offset(portraitTopLeftX + portraitSize * spec.eyeLeftX, portraitTopY + portraitSize * spec.eyeLeftY),
        Offset(portraitTopLeftX + portraitSize * spec.eyeRightX, portraitTopY + portraitSize * spec.eyeRightY),
    )
    val ew = portraitSize * spec.eyeWidth
    val eh = portraitSize * spec.eyeHeight * blinkAmount.coerceIn(0f, 1f)
    if (eh < 1f) return

    val lidColor = rig.skinBase.darker(0.92f)
    val lashColor = if (spec.isStylizedPixar) Color(0xFF281912) else Color(0xFF1A1412)

    eyes.forEach { center ->
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(rig.skinShadow.copy(alpha = 0.92f), lidColor.copy(alpha = 0.96f)),
                startY = center.y - portraitSize * spec.eyeHeight * 0.5f,
                endY = center.y + eh * 0.5f,
            ),
            topLeft = Offset(center.x - ew * 0.52f, center.y - portraitSize * spec.eyeHeight * 0.50f),
            size = Size(ew * 1.04f, eh * 1.08f),
        )
        // Soft curved eyelash crease line
        val lashY = center.y - portraitSize * spec.eyeHeight * 0.50f + eh * 0.96f
        val lashPath = Path().apply {
            moveTo(center.x - ew * 0.48f, lashY - eh * 0.14f)
            quadraticTo(center.x, lashY + eh * 0.18f, center.x + ew * 0.48f, lashY - eh * 0.14f)
        }
        drawPath(
            path = lashPath,
            color = lashColor.copy(alpha = 0.85f * blinkAmount),
            style = Stroke(width = if (spec.isStylizedPixar) 3.8f else 2.6f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawArmCastShadow(
    geom: ArmScreenGeometry,
    baseScale: Float,
    thicknessRatio: Float,
    shift: Offset,
) {
    val path = Path().apply {
        moveTo(geom.shoulder.x + shift.x, geom.shoulder.y + shift.y)
        quadraticTo(
            geom.elbow.x + shift.x, geom.elbow.y + shift.y,
            geom.wrist.x + shift.x, geom.wrist.y + shift.y,
        )
    }
    drawPath(
        path = path,
        color = Color.Black.copy(alpha = 0.22f),
        style = Stroke(
            width = baseScale * 0.105f * thicknessRatio,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
    )
}

private fun DrawScope.drawSculptedArmSleeve(
    geom: ArmScreenGeometry,
    baseScale: Float,
    thicknessRatio: Float,
    garmentLight: Color,
    garmentBase: Color,
    garmentShadow: Color,
    rimColor: Color,
    skinBase: Color,
    skinShadow: Color,
    isStylizedPixar: Boolean,
    isFemale: Boolean,
    hasRolledCuff: Boolean,
) {
    val upperW = baseScale * 0.098f * thicknessRatio
    val elbowW = baseScale * 0.086f * thicknessRatio
    val cuffW = baseScale * 0.064f * thicknessRatio

    // Smooth upper-arm + forearm tapered filled silhouette (no boxy cylinders!)
    drawTaperedLimbSegment(
        p0 = geom.shoulder,
        p1 = geom.elbow,
        r0 = upperW * 0.56f,
        r1 = elbowW * 0.52f,
        lightColor = garmentLight,
        baseColor = garmentBase,
        shadowColor = garmentShadow,
        rimColor = rimColor,
    )

    // Smooth elbow joint cap bridging upper & lower arm naturally
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(garmentLight, garmentBase, garmentShadow),
            center = Offset(geom.elbow.x - elbowW * 0.15f, geom.elbow.y - elbowW * 0.15f),
            radius = elbowW * 0.58f,
        ),
        radius = elbowW * 0.51f,
        center = geom.elbow,
    )

    // Subtle fabric bend crease inside elbow
    val bendDx = geom.wrist.x - geom.shoulder.x
    val bendDy = geom.wrist.y - geom.shoulder.y
    drawCircle(
        color = Color.Black.copy(alpha = 0.15f),
        radius = elbowW * 0.24f,
        center = Offset(geom.elbow.x + bendDx * 0.015f, geom.elbow.y + bendDy * 0.015f),
    )

    // Forearm sleeve reaching wrist cuff
    val dir = Offset(geom.wrist.x - geom.elbow.x, geom.wrist.y - geom.elbow.y)
    val len = hypot(dir.x, dir.y).coerceAtLeast(1f)
    val ux = dir.x / len
    val uy = dir.y / len
    val cuffPt = Offset(geom.wrist.x - ux * baseScale * 0.036f, geom.wrist.y - uy * baseScale * 0.036f)

    drawTaperedLimbSegment(
        p0 = geom.elbow,
        p1 = cuffPt,
        r0 = elbowW * 0.51f,
        r1 = cuffW * 0.52f,
        lightColor = garmentLight,
        baseColor = garmentBase,
        shadowColor = garmentShadow,
        rimColor = rimColor,
    )

    // Clean wrist skin connector (NO floating golden bangle!)
    drawTaperedLimbSegment(
        p0 = cuffPt,
        p1 = geom.wrist,
        r0 = cuffW * 0.40f,
        r1 = cuffW * 0.36f,
        lightColor = skinBase.lighter(1.08f),
        baseColor = skinBase,
        shadowColor = skinShadow,
        rimColor = rimColor,
    )

    // Tailored fabric cuff edge (buttoned shirt cuff or soft knit ribbed cuff)
    val nx = -uy
    val ny = ux
    val cuffThick = if (hasRolledCuff) cuffW * 0.26f else cuffW * 0.18f
    val cuffHalf = cuffW * 0.53f
    val cuffPath = Path().apply {
        moveTo(cuffPt.x + nx * cuffHalf - ux * cuffThick * 0.5f, cuffPt.y + ny * cuffHalf - uy * cuffThick * 0.5f)
        lineTo(cuffPt.x - nx * cuffHalf - ux * cuffThick * 0.5f, cuffPt.y - ny * cuffHalf - uy * cuffThick * 0.5f)
        lineTo(cuffPt.x - nx * cuffHalf + ux * cuffThick * 0.5f, cuffPt.y - ny * cuffHalf + uy * cuffThick * 0.5f)
        lineTo(cuffPt.x + nx * cuffHalf + ux * cuffThick * 0.5f, cuffPt.y + ny * cuffHalf + uy * cuffThick * 0.5f)
        close()
    }
    drawPath(
        path = cuffPath,
        color = if (isFemale && !isStylizedPixar) garmentLight.darker(0.95f) else garmentLight.darker(0.86f),
    )
    drawPath(
        path = cuffPath,
        color = rimColor.copy(alpha = 0.22f),
        style = Stroke(width = 1.3f),
    )
}

private fun DrawScope.drawTaperedLimbSegment(
    p0: Offset,
    p1: Offset,
    r0: Float,
    r1: Float,
    lightColor: Color,
    baseColor: Color,
    shadowColor: Color,
    rimColor: Color,
) {
    val dx = p1.x - p0.x
    val dy = p1.y - p0.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len

    val path = Path().apply {
        moveTo(p0.x + nx * r0, p0.y + ny * r0)
        lineTo(p1.x + nx * r1, p1.y + ny * r1)
        quadraticTo(p1.x + (dx / len) * r1 * 0.45f, p1.y + (dy / len) * r1 * 0.45f, p1.x - nx * r1, p1.y - ny * r1)
        lineTo(p0.x - nx * r0, p0.y - ny * r0)
        quadraticTo(p0.x - (dx / len) * r0 * 0.45f, p0.y - (dy / len) * r0 * 0.45f, p0.x + nx * r0, p0.y + ny * r0)
        close()
    }

    val mid = Offset((p0.x + p1.x) * 0.5f, (p0.y + p1.y) * 0.5f)
    val avgR = (r0 + r1) * 0.5f
    drawPath(
        path = path,
        brush = Brush.linearGradient(
            colors = listOf(lightColor, baseColor, shadowColor),
            start = Offset(mid.x - nx * avgR, mid.y - ny * avgR),
            end = Offset(mid.x + nx * avgR, mid.y + ny * avgR),
        ),
    )
    // Soft rim edge highlight along lit contour
    drawLine(
        color = rimColor.copy(alpha = 0.24f),
        start = Offset(p0.x - nx * r0 * 0.92f, p0.y - ny * r0 * 0.92f),
        end = Offset(p1.x - nx * r1 * 0.92f, p1.y - ny * r1 * 0.92f),
        strokeWidth = 2.0f,
        cap = StrokeCap.Round,
    )
}

/**
 * Anatomically sculpted, painterly/3D-shaded 5-finger articulating hand with palm vs back view
 * orientation, curved 3-phalanx fingers, warm SSS glow, knuckle/palm creases, and fingernails.
 */
private fun DrawScope.drawSculptedSigningHand(
    geom: ArmScreenGeometry,
    pose: HandPose,
    baseScale: Float,
    rig: PreparedCharacterRig,
    rimColor: Color,
    pipeline: CharacterRenderPipeline,
    highQuality: Boolean,
) {
    val isPixar = rig.spec.isStylizedPixar
    val handSize = baseScale * 0.145f * geom.handScale * (if (isPixar) 1.07f else 1.0f)
    val yawRad = pose.palmYaw * (PI / 180.0).toFloat()
    val facingPalm = cos(yawRad) >= -0.05f
    val palmWidthScale = (0.64f + 0.36f * abs(cos(yawRad))).coerceIn(0.60f, 1.0f)

    // Hand rotation smoothly combines forearm direction + explicit palmRoll tilt
    val baseTilt = pose.palmRoll * 0.85f
    val wristAngle = atan2(geom.wrist.y - geom.elbow.y, geom.wrist.x - geom.elbow.x) * (180.0 / PI).toFloat() + 90f
    val finalRot = (lerpAngle(wristAngle, baseTilt, 0.72f)).coerceIn(-120f, 120f)
    val thumbSide = if (geom.isRight) -1f else 1f
    val flipPalmMirror = if (facingPalm) 1f else -1f

    val sLight = rig.skinLight
    val sBase = rig.skinBase
    val sShadow = rig.skinShadow
    val sSss = rig.skinSss

    withTransform({
        translate(left = geom.wrist.x, top = geom.wrist.y)
        rotate(degrees = finalRot, pivot = Offset.Zero)
        scale(scaleX = palmWidthScale, scaleY = 1f, pivot = Offset.Zero)
    }) {
        val palmW = handSize * (if (isPixar) 0.56f else 0.52f)
        val palmH = handSize * (if (isPixar) 0.62f else 0.64f)

        // Finger anchor positions across rounded metacarpal arch
        data class FingerSpec(val idx: Int, val baseX: Float, val baseY: Float, val length: Float, val width: Float, val baseAngleDeg: Float)

        val spread = pose.fingerSpread.coerceIn(0f, 1f)
        val sideSign = thumbSide * flipPalmMirror

        val fingers = listOf(
            FingerSpec(
                idx = 1, // Index
                baseX = sideSign * palmW * 0.31f,
                baseY = -palmH * 0.90f,
                length = handSize * 0.52f,
                width = handSize * (if (isPixar) 0.145f else 0.130f),
                baseAngleDeg = sideSign * (5f + spread * 14f),
            ),
            FingerSpec(
                idx = 2, // Middle
                baseX = sideSign * palmW * 0.08f,
                baseY = -palmH * 0.95f,
                length = handSize * 0.58f,
                width = handSize * (if (isPixar) 0.148f else 0.132f),
                baseAngleDeg = sideSign * (spread * 3f),
            ),
            FingerSpec(
                idx = 3, // Ring
                baseX = -sideSign * palmW * 0.14f,
                baseY = -palmH * 0.92f,
                length = handSize * 0.53f,
                width = handSize * (if (isPixar) 0.142f else 0.126f),
                baseAngleDeg = -sideSign * (4f + spread * 10f),
            ),
            FingerSpec(
                idx = 4, // Pinky
                baseX = -sideSign * palmW * 0.35f,
                baseY = -palmH * 0.84f,
                length = handSize * 0.42f,
                width = handSize * (if (isPixar) 0.125f else 0.112f),
                baseAngleDeg = -sideSign * (9f + spread * 18f),
            ),
        )

        val thumbCurl = pose.fingerCurls.getOrElse(0) { 0.2f }.coerceIn(0f, 1f)

        // Draw back-side fingers BEFORE palm when curled behind, or front-side after palm
        if (!facingPalm) {
            // Back view: draw slightly curled fingers emerging nicely behind palm edge
            fingers.forEach { f ->
                val curl = pose.fingerCurls.getOrElse(f.idx) { 0.15f }.coerceIn(0f, 1f)
                drawArticulatedFinger(
                    base = Offset(f.baseX, f.baseY),
                    length = f.length * (1f - curl * 0.52f),
                    width = f.width,
                    angleDeg = f.baseAngleDeg,
                    curl = curl,
                    facingPalm = false,
                    sLight = sLight,
                    sBase = sBase,
                    sShadow = sShadow,
                    sSss = sSss,
                    rimColor = rimColor,
                    isPixar = isPixar,
                )
            }
        }

        // Rounded anatomical palm silhouette with thenar pad curve
        val palmPath = Path().apply {
            moveTo(-palmW * 0.38f, palmH * 0.04f)
            cubicTo(
                -palmW * 0.56f, -palmH * 0.28f,
                -palmW * 0.54f, -palmH * 0.72f,
                -palmW * 0.42f, -palmH * 0.88f,
            )
            cubicTo(
                -palmW * 0.18f, -palmH * 1.00f,
                palmW * 0.18f, -palmH * 1.00f,
                palmW * 0.42f, -palmH * 0.88f,
            )
            cubicTo(
                palmW * 0.56f, -palmH * 0.70f,
                palmW * 0.58f, -palmH * 0.28f,
                palmW * 0.38f, palmH * 0.04f,
            )
            quadraticTo(0f, palmH * 0.12f, -palmW * 0.38f, palmH * 0.04f)
            close()
        }

        // Subtle contact AO shadow around hand
        drawPath(path = palmPath, color = Color.Black.copy(alpha = 0.20f))

        drawPath(
            path = palmPath,
            brush = Brush.radialGradient(
                colors = listOf(
                    sLight,
                    sBase,
                    if (facingPalm) sSss.copy(alpha = 0.90f) else sShadow,
                ),
                center = Offset(-palmW * 0.18f, -palmH * 0.58f),
                radius = handSize * 0.85f,
            ),
        )

        // Delicate palm creases (front) OR subtle knuckle/tendon sheen (back)
        if (facingPalm) {
            val creaseColor = sShadow.copy(alpha = if (isPixar) 0.24f else 0.34f)
            drawPath(
                path = Path().apply {
                    moveTo(sideSign * palmW * 0.34f, -palmH * 0.58f)
                    quadraticTo(0f, -palmH * 0.54f, -sideSign * palmW * 0.36f, -palmH * 0.64f)
                },
                color = creaseColor,
                style = Stroke(width = if (isPixar) 1.5f else 1.8f, cap = StrokeCap.Round),
            )
            drawPath(
                path = Path().apply {
                    moveTo(sideSign * palmW * 0.26f, -palmH * 0.54f)
                    quadraticTo(sideSign * palmW * 0.06f, -palmH * 0.32f, sideSign * palmW * 0.18f, -palmH * 0.08f)
                },
                color = creaseColor.copy(alpha = creaseColor.alpha * 0.85f),
                style = Stroke(width = 1.6f, cap = StrokeCap.Round),
            )
            // Soft warm rosy center palm pad glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(sSss.copy(alpha = if (isPixar) 0.26f else 0.16f), Color.Transparent),
                    center = Offset(0f, -palmH * 0.42f),
                    radius = palmW * 0.48f,
                ),
                radius = palmW * 0.48f,
                center = Offset(0f, -palmH * 0.42f),
            )
        } else if (highQuality) {
            // Subtle dorsal knuckle highlights
            fingers.forEach { f ->
                drawCircle(
                    color = sLight.copy(alpha = 0.40f),
                    radius = f.width * 0.38f,
                    center = Offset(f.baseX, f.baseY + f.width * 0.15f),
                )
            }
        }

        // Crisp subtle rim light matching active Unreal / Unity / GL shader
        drawPath(
            path = palmPath,
            color = rimColor.copy(alpha = when (pipeline) {
                CharacterRenderPipeline.UNREAL_METAHUMAN -> 0.28f
                CharacterRenderPipeline.UNITY_HDRP -> 0.34f
                CharacterRenderPipeline.STANDARD_GL -> 0.16f
            }),
            style = Stroke(width = 1.8f),
        )

        // Front view: draw fingers articulating smoothly from metacarpal knuckles
        if (facingPalm) {
            fingers.forEach { f ->
                val curl = pose.fingerCurls.getOrElse(f.idx) { 0.15f }.coerceIn(0f, 1f)
                drawArticulatedFinger(
                    base = Offset(f.baseX, f.baseY),
                    length = f.length * (1f - curl * 0.56f),
                    width = f.width,
                    angleDeg = f.baseAngleDeg,
                    curl = curl,
                    facingPalm = true,
                    sLight = sLight,
                    sBase = sBase,
                    sShadow = sShadow,
                    sSss = sSss,
                    rimColor = rimColor,
                    isPixar = isPixar,
                )
            }
        }

        // Articulated thumb emerging naturally from thenar saddle joint
        val thumbBase = Offset(sideSign * palmW * 0.43f, -palmH * 0.34f)
        val thumbAngle = sideSign * (44f + spread * 14f - thumbCurl * 48f)
        drawArticulatedFinger(
            base = thumbBase,
            length = handSize * 0.38f * (1f - thumbCurl * 0.32f),
            width = handSize * (if (isPixar) 0.168f else 0.152f),
            angleDeg = thumbAngle,
            curl = thumbCurl * 0.7f,
            facingPalm = facingPalm,
            sLight = sLight,
            sBase = sBase,
            sShadow = sShadow,
            sSss = sSss,
            rimColor = rimColor,
            isPixar = isPixar,
        )
    }
}

private fun DrawScope.drawArticulatedFinger(
    base: Offset,
    length: Float,
    width: Float,
    angleDeg: Float,
    curl: Float,
    facingPalm: Boolean,
    sLight: Color,
    sBase: Color,
    sShadow: Color,
    sSss: Color,
    rimColor: Color,
    isPixar: Boolean,
) {
    val rad = angleDeg * (PI / 180.0).toFloat()
    val dx = sin(rad)
    val dy = -cos(rad)
    val tip = Offset(base.x + dx * length, base.y + dy * length)
    val rBase = width * 0.50f
    val rTip = width * (if (isPixar) 0.44f else 0.40f)

    // Soft occlusion shadow directly under curled finger so fists/pinches look genuinely 3D
    if (curl > 0.25f) {
        drawLine(
            color = Color.Black.copy(alpha = 0.22f * curl),
            start = Offset(base.x, base.y + rBase * 0.45f),
            end = Offset(tip.x, tip.y + rTip * 0.65f),
            strokeWidth = width * 0.96f,
            cap = StrokeCap.Round,
        )
    }

    drawTaperedLimbSegment(
        p0 = base,
        p1 = tip,
        r0 = rBase,
        r1 = rTip,
        lightColor = sLight,
        baseColor = sBase,
        shadowColor = sShadow,
        rimColor = rimColor,
    )

    // Warm SSS pink-peach joint crease & fingertip blush
    val midJoint = Offset(base.x + dx * length * 0.52f, base.y + dy * length * 0.52f)
    val nx = -dy
    val ny = dx
    drawLine(
        color = sShadow.copy(alpha = if (isPixar) 0.24f else 0.36f),
        start = Offset(midJoint.x - nx * width * 0.34f, midJoint.y - ny * width * 0.34f),
        end = Offset(midJoint.x + nx * width * 0.34f, midJoint.y + ny * width * 0.34f),
        strokeWidth = 1.3f,
        cap = StrokeCap.Round,
    )

    if (curl > 0.55f) {
        // Curled fingertip pad resting toward palm
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(sSss.copy(alpha = 0.45f), sShadow.copy(alpha = 0.32f)),
                center = tip,
                radius = rTip * 1.15f,
            ),
            radius = rTip * 0.92f,
            center = tip,
        )
    } else if (!facingPalm) {
        // Glossy natural fingernail on dorsal back view
        val nailW = rTip * 1.18f
        val nailH = rTip * 1.35f
        drawRoundRect(
            color = Color(0xFFFFEDE8).copy(alpha = 0.72f),
            topLeft = Offset(tip.x - nailW * 0.5f, tip.y - nailH * 0.5f),
            size = Size(nailW, nailH),
            cornerRadius = CornerRadius(nailW * 0.45f, nailW * 0.45f),
        )
    } else {
        // Delicate warm rosy fingertip glow on palm side
        drawCircle(
            color = sSss.copy(alpha = if (isPixar) 0.24f else 0.14f),
            radius = rTip * 0.85f,
            center = tip,
        )
    }
}

private fun DrawScope.drawMotionTrail(
    keyframes: List<SignKeyframe>,
    progress: Float,
    isRight: Boolean,
    mirror: Boolean,
    stageCenterX: Float,
    stageCenterY: Float,
    baseScale: Float,
    yawRad: Float,
    color: Color,
    intensity: Float,
) {
    val samples = 18
    val span = 0.34f
    val pts = ArrayList<Offset>(samples)
    for (i in 0 until samples) {
        val t = (progress - span * (1f - i.toFloat() / (samples - 1))).coerceIn(0f, 1f)
        val raw = SignMath3D.sampleKeyframes(keyframes, t)
        val kf = if (mirror) mirrorKeyframe(raw) else raw
        val wrist = (if (isRight) kf.rightHand else kf.leftHand).wrist
        val rx = wrist.x * cos(yawRad) + wrist.z * sin(yawRad)
        val rz = -wrist.x * sin(yawRad) + wrist.z * cos(yawRad)
        val persp = (1f + rz * 0.62f).coerceIn(0.82f, 1.32f)
        pts.add(
            Offset(
                x = stageCenterX + rx * baseScale * 0.98f * persp,
                y = stageCenterY - (wrist.y - 0.02f) * baseScale * 0.94f * persp,
            )
        )
    }
    for (i in 1 until pts.size) {
        val f = i.toFloat() / pts.lastIndex
        drawLine(
            color = color.copy(alpha = f * f * 0.65f * intensity.coerceIn(0f, 1f)),
            start = pts[i - 1],
            end = pts[i],
            strokeWidth = (2.5f + f * 6.5f),
            cap = StrokeCap.Round,
        )
    }
    pts.lastOrNull()?.let { tip ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = 0.45f * intensity), Color.Transparent),
                center = tip,
                radius = 18f,
            ),
            radius = 18f,
            center = tip,
        )
    }
}

private fun DrawScope.drawCinematicVignette(
    w: Float,
    h: Float,
    pipeline: CharacterRenderPipeline,
) {
    val alpha = when (pipeline) {
        CharacterRenderPipeline.UNREAL_METAHUMAN -> 0.42f
        CharacterRenderPipeline.UNITY_HDRP -> 0.24f
        CharacterRenderPipeline.STANDARD_GL -> 0.28f
    }
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = alpha)),
            center = Offset(w * 0.5f, h * 0.46f),
            radius = max(w, h) * 0.78f,
        ),
    )
}
