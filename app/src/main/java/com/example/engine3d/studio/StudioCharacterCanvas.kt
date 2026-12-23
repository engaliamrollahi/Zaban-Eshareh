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
import kotlin.math.sqrt

/**
 * High-resolution 2.5D Studio Articulated Character Stage (v2.0).
 * Draws the EXACT character portraits from Settings seamlessly integrated onto a breathing torso
 * with SINGLE-PATH continuous organic sleeves (zero broken boxes/seams/elbow circles) and
 * smooth curved 5-finger articulated hands with matched portrait skin tone.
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
    transparentBackdrop: Boolean = false,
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

        val targetYaw = (cameraPreset.yawDeg * 0.40f + dragYawOffset * 0.34f).coerceIn(-30f, 30f)
        val targetPitch = (cameraPreset.pitchDeg * 0.32f + dragPitchOffset * 0.28f).coerceIn(-14f, 18f)
        val targetZoom = (cameraPreset.zoom * pinchZoomFactor).coerceIn(0.78f, 2.35f)
        val camAlpha = 1f - exp(-dt * 9.5f)
        animState.curYaw += (targetYaw - animState.curYaw) * camAlpha
        animState.curPitch += (targetPitch - animState.curPitch) * camAlpha
        animState.curZoom += (targetZoom - animState.curZoom) * camAlpha

        val yawNorm = animState.curYaw / 30f
        val pitchNorm = animState.curPitch / 18f

        val quality = settings.graphicsQuality
        val rawKf = SignMath3D.sampleKeyframes(activeSign.keyframes, progress)
        val mirroredKf = if (settings.mirrorMode) mirrorKeyframe(rawKf) else rawKf
        val smoothness = (settings.animationSmoothness * quality.motionSmoothingBoost).coerceIn(0.25f, 1.9f)
        val dampRate = (14f / (0.65f + smoothness * 0.85f)).coerceIn(4.5f, 22f)
        val kfAlpha = 1f - exp(-dt * dampRate)
        val kf = animState.smooth(mirroredKf, kfAlpha)

        val breath = sin(nowSec * 1.55f)
        val microSway = sin(nowSec * 0.82f) * 0.5f + cos(nowSec * 1.28f) * 0.5f

        val blinkPhase = (nowSec + 1.1f) % 4.3f
        val blinkAmount = when {
            blinkPhase < 0.08f -> blinkPhase / 0.08f
            blinkPhase < 0.17f -> 1f - ((blinkPhase - 0.08f) / 0.09f)
            else -> 0f
        }.coerceIn(0f, 1f)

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

        val outfitBlend = if (settings.outfitTheme == AvatarOutfitTheme.TURQUOISE_STUDIO) 0f else 0.48f
        val garmentBase = blendIntColor(rig.garmentBase, palette.outfitBase, outfitBlend)
        val garmentLight = blendIntColor(rig.garmentLight, palette.outfitLight, outfitBlend)
        val garmentShadow = blendIntColor(rig.garmentShadow, palette.outfitShadow, outfitBlend)

        if (!transparentBackdrop) {
            drawStudioBackdrop(
                w = w,
                h = h,
                palette = palette,
                pipeline = pipeline,
                lightingMood = lightingMood,
                rimColor = rimColor,
                keyTint = keyTint,
                showGrid = settings.showStudioGrid && quality.enableGrid,
                showBokeh = quality.enableBokeh,
                parallaxX = -yawNorm * w * 0.04f,
                parallaxY = -pitchNorm * h * 0.025f,
                timeSec = nowSec,
            )
        } else if (quality.enableBokeh) {
            // Subtle floating ambient light orbs directly on the full-screen blue Replika canvas
            val bokehSeeds = listOf(
                Triple(0.18f, 0.24f, 0.14f),
                Triple(0.84f, 0.26f, 0.12f),
                Triple(0.50f, 0.42f, 0.22f),
            )
            bokehSeeds.forEachIndexed { idx, (bx, by, br) ->
                val drift = sin(nowSec * (0.35f + idx * 0.1f) + idx * 1.4f) * h * 0.01f
                val center = Offset(w * bx + (-yawNorm * w * 0.02f), h * by + drift)
                val radius = min(w, h) * br
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (settings.darkTheme) 0.055f else 0.09f),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                    center = center,
                )
            }
        }

        val baseScale = min(w * 0.90f, h * (if (transparentBackdrop) 0.94f else 0.92f))
        val stageCenterX = w * 0.50f + yawNorm * w * 0.022f
        val stageFocusShiftY = if (cameraPreset == CameraPreset.HANDS_CLOSE) 0.055f else 0.0f
        val baseCenterYFrac = if (transparentBackdrop) 0.65f else 0.61f
        val stageCenterY = h * (baseCenterYFrac + stageFocusShiftY) + pitchNorm * h * 0.022f + breath * minDim * 0.004f

        withTransform({
            scale(
                scaleX = animState.curZoom,
                scaleY = animState.curZoom,
                pivot = Offset(stageCenterX, stageCenterY - baseScale * 0.04f),
            )
        }) {
            val torsoWidth = baseScale * 0.50f * spec.shoulderWidthRatio
            val shoulderHalfW = torsoWidth * 0.52f
            val shoulderY = stageCenterY - baseScale * 0.095f + breath * baseScale * 0.005f
            val waistY = stageCenterY + baseScale * 0.68f

            val torsoLeanX = (kf.torsoYaw * 0.002f + microSway * 0.0035f) * baseScale
            val chestCenterX = stageCenterX + torsoLeanX

            val portraitDrawSize = baseScale * 0.58f * spec.headScaleFactor
            val portraitTopLeftX = chestCenterX - portraitDrawSize * 0.50f + yawNorm * baseScale * 0.012f
            val portraitTopY = shoulderY + baseScale * 0.068f - portraitDrawSize * spec.shoulderLineY + breath * baseScale * 0.004f

            // Ambient soft halo behind character (controlled by graphics quality tier)
            if (quality.enableRimLight) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            rimColor.copy(alpha = when (pipeline) {
                                CharacterRenderPipeline.UNREAL_METAHUMAN -> if (transparentBackdrop) 0.16f else 0.19f
                                CharacterRenderPipeline.UNITY_HDRP -> if (transparentBackdrop) 0.18f else 0.21f
                                CharacterRenderPipeline.STANDARD_GL -> 0.12f
                            }),
                            Color.Transparent,
                        ),
                        center = Offset(chestCenterX, shoulderY - baseScale * 0.12f),
                        radius = baseScale * 0.68f,
                    ),
                    radius = baseScale * 0.68f,
                    center = Offset(chestCenterX, shoulderY - baseScale * 0.12f),
                )
            }

            // Shoulders tucked firmly INSIDE the torso capsule so arms emerge seamlessly with ZERO gap!
            val rightShoulderAnchor = Offset(
                x = chestCenterX + shoulderHalfW * 0.72f,
                y = shoulderY + baseScale * 0.085f,
            )
            val leftShoulderAnchor = Offset(
                x = chestCenterX - shoulderHalfW * 0.72f,
                y = shoulderY + baseScale * 0.085f,
            )

            val yawRad = animState.curYaw * (PI / 180.0).toFloat() * 0.45f
            val rightArmGeom = solveArmScreenSpace(
                isRight = true,
                shoulderScreen = rightShoulderAnchor,
                handPose = kf.rightHand,
                stageCenterX = chestCenterX,
                stageCenterY = stageCenterY,
                baseScale = baseScale,
                yawRad = yawRad,
            )
            val leftArmGeom = solveArmScreenSpace(
                isRight = false,
                shoulderScreen = leftShoulderAnchor,
                handPose = kf.leftHand,
                stageCenterX = chestCenterX,
                stageCenterY = stageCenterY,
                baseScale = baseScale,
                yawRad = yawRad,
            )

            // 1. Torso garment (drawn cleanly behind head/portrait collar AND beneath arm cast shadows)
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
                enableClothWeave = quality.enableClothWeave,
                enableRimLight = quality.enableRimLight,
            )

            // Soft continuous contact shadow under each moving arm so depth reads immediately
            if (quality.enableArmShadow) {
                drawContinuousArmShadow(rightArmGeom, baseScale, spec.armThicknessRatio)
                drawContinuousArmShadow(leftArmGeom, baseScale, spec.armThicknessRatio)
            }

            // 2. Portrait Head & Authentic Collar/Neck (blends smoothly into torso below)
            val headPivotX = chestCenterX + yawNorm * baseScale * 0.01f
            val headPivotY = portraitTopY + portraitDrawSize * spec.neckPivotY
            val headTiltDeg = (kf.headRoll * 0.42f + kf.headYaw * 0.12f + microSway * 0.7f).coerceIn(-11f, 11f)
            val headNodY = (kf.headPitch * 0.001f + breath * 0.0028f) * baseScale
            val headShiftX = (kf.headYaw * 0.001f) * baseScale

            withTransform({
                translate(left = headShiftX, top = headNodY)
                rotate(degrees = headTiltDeg, pivot = Offset(headPivotX, headPivotY))
            }) {
                drawImage(
                    image = rig.headCutout,
                    dstOffset = IntOffset(portraitTopLeftX.roundToInt(), portraitTopY.roundToInt()),
                    dstSize = IntSize(portraitDrawSize.roundToInt(), portraitDrawSize.roundToInt()),
                )

                if (quality.enableExpressionBlush) {
                    drawExpressionLightingOverlay(
                        expression = kf.expression,
                        portraitTopLeftX = portraitTopLeftX,
                        portraitTopY = portraitTopY,
                        portraitSize = portraitDrawSize,
                        spec = spec,
                    )
                }

                if (quality.enableEyelidDetail && blinkAmount > 0.02f) {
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

            // 3. Soft glowing hand trajectory motion trails
            if (settings.showMotionTrails && quality.enableTrails && settings.trailIntensity > 0.05f) {
                if (activeSign.trailRight) {
                    drawMotionTrail(
                        keyframes = activeSign.keyframes,
                        progress = progress,
                        isRight = true,
                        mirror = settings.mirrorMode,
                        stageCenterX = chestCenterX,
                        stageCenterY = stageCenterY,
                        baseScale = baseScale,
                        yawRad = yawRad,
                        color = if (transparentBackdrop) Color(0xFF8BE5FF) else palette.rimGlow,
                        intensity = settings.trailIntensity,
                        samplesCount = quality.trailSamples.coerceAtLeast(6),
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
                        yawRad = yawRad,
                        color = if (transparentBackdrop) Color(0xFFFFD18A) else palette.warmAccent,
                        intensity = settings.trailIntensity,
                        samplesCount = quality.trailSamples.coerceAtLeast(6),
                    )
                }
            }

            // 4. SINGLE-PATH continuous organic sleeves + seamlessly connected sculpted hands
            val armsOrdered = if (rightArmGeom.depth <= leftArmGeom.depth) {
                listOf(rightArmGeom to kf.rightHand, leftArmGeom to kf.leftHand)
            } else {
                listOf(leftArmGeom to kf.leftHand, rightArmGeom to kf.rightHand)
            }

            armsOrdered.forEach { (geom, handPose) ->
                drawSeamlessContinuousArmAndHand(
                    geom = geom,
                    pose = handPose,
                    baseScale = baseScale,
                    thicknessRatio = spec.armThicknessRatio,
                    handScaleRatio = spec.handScaleRatio,
                    garmentLight = garmentLight,
                    garmentBase = garmentBase,
                    garmentShadow = garmentShadow,
                    rimColor = rimColor,
                    rig = rig,
                    pipeline = pipeline,
                    highQuality = settings.highQualityShading && quality.enablePalmCreases,
                    hasRolledCuff = !spec.isFemale && !spec.isStylizedPixar,
                )
            }
        }

        if (!transparentBackdrop && quality.enableVignette) {
            drawCinematicVignette(w, h, pipeline)
        }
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
    val wx = handPose.wrist.x
    val wy = handPose.wrist.y
    val wz = handPose.wrist.z

    val rx = wx * cos(yawRad) + wz * sin(yawRad)
    val rz = -wx * sin(yawRad) + wz * cos(yawRad)
    val perspective = (1.0f + rz * 0.48f).coerceIn(0.86f, 1.24f)

    // Anatomical comfortable signing envelope around face/chest/waist
    val rawWrist = Offset(
        x = stageCenterX + rx * baseScale * 0.90f * perspective,
        y = stageCenterY - (wy - 0.04f) * baseScale * 0.88f * perspective,
    )

    val upperLen = baseScale * 0.235f
    val lowerLen = baseScale * 0.215f
    val maxReach = (upperLen + lowerLen) * 0.93f
    val dx = rawWrist.x - shoulderScreen.x
    val dy = rawWrist.y - shoulderScreen.y
    val d = hypot(dx, dy).coerceAtLeast(1f)
    val wristScreen = if (d > maxReach) {
        Offset(
            x = shoulderScreen.x + (dx / d) * maxReach,
            y = shoulderScreen.y + (dy / d) * maxReach,
        )
    } else {
        rawWrist
    }

    val elbow = solveRelaxedElbowIK(
        shoulder = shoulderScreen,
        wrist = wristScreen,
        upperLen = upperLen,
        lowerLen = lowerLen,
        outwardSign = if (isRight) 1f else -1f,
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

/**
 * Natural relaxed human elbow IK: prefers elbows dropping gently downward close to the torso
 * rather than jutting sharply outward like robotic angles.
 */
private fun solveRelaxedElbowIK(
    shoulder: Offset,
    wrist: Offset,
    upperLen: Float,
    lowerLen: Float,
    outwardSign: Float,
): Offset {
    val dx = wrist.x - shoulder.x
    val dy = wrist.y - shoulder.y
    val rawDist = hypot(dx, dy).coerceAtLeast(1f)
    val maxReach = (upperLen + lowerLen) * 0.96f
    val minReach = abs(upperLen - lowerLen) + 12f
    val dist = rawDist.coerceIn(minReach, maxReach)

    val ux = dx / rawDist
    val uy = dy / rawDist

    val cosA = ((upperLen * upperLen + dist * dist - lowerLen * lowerLen) / (2f * upperLen * dist))
        .coerceIn(-1f, 1f)
    val sinA = sqrt((1f - cosA * cosA).coerceAtLeast(0f))

    val px1 = -uy
    val py1 = ux
    val px2 = uy
    val py2 = -ux

    // Strong downward weight keeps elbows relaxed and natural like a real human signer
    val score1 = px1 * outwardSign * 0.56f + py1 * 0.94f
    val score2 = px2 * outwardSign * 0.56f + py2 * 0.94f
    val px = if (score1 >= score2) px1 else px2
    val py = if (score1 >= score2) py1 else py2

    return Offset(
        x = shoulder.x + ux * (upperLen * cosA) + px * (upperLen * sinA),
        y = shoulder.y + uy * (upperLen * cosA) + py * (upperLen * sinA),
    )
}

/**
 * Draws the ENTIRE arm (Shoulder → Elbow → Forearm → Cuff) as a SINGLE smooth continuous
 * cubic/quadratic Bézier cloth silhouette with zero rectangular seams or joint balls, then
 * seamlessly attaches the wrist skin neck and organically curved 5-finger articulated hand.
 */
private fun DrawScope.drawSeamlessContinuousArmAndHand(
    geom: ArmScreenGeometry,
    pose: HandPose,
    baseScale: Float,
    thicknessRatio: Float,
    handScaleRatio: Float,
    garmentLight: Color,
    garmentBase: Color,
    garmentShadow: Color,
    rimColor: Color,
    rig: PreparedCharacterRig,
    pipeline: CharacterRenderPipeline,
    highQuality: Boolean,
    hasRolledCuff: Boolean,
) {
    val s = geom.shoulder
    val e = geom.elbow
    val w = geom.wrist

    val v1x = e.x - s.x
    val v1y = e.y - s.y
    val l1 = hypot(v1x, v1y).coerceAtLeast(1f)
    val u1x = v1x / l1
    val u1y = v1y / l1
    val n1x = -u1y
    val n1y = u1x

    val v2x = w.x - e.x
    val v2y = w.y - e.y
    val l2 = hypot(v2x, v2y).coerceAtLeast(1f)
    val u2x = v2x / l2
    val u2y = v2y / l2
    val n2x = -u2y
    val n2y = u2x

    // Pull cuff slightly behind wrist so wrist skin merges smoothly into palm base
    val cuffBack = baseScale * 0.032f
    val cuffPt = Offset(w.x - u2x * cuffBack, w.y - u2y * cuffBack)

    val rShoulder = baseScale * 0.064f * thicknessRatio
    val rElbow = baseScale * 0.049f * thicknessRatio
    val rCuff = baseScale * 0.036f * thicknessRatio

    // Smoothly bisected miter normal at elbow so outer/inner contours curve seamlessly with zero seam!
    var bx = n1x + n2x
    var by = n1y + n2y
    val bLen = hypot(bx, by)
    if (bLen < 0.05f) {
        bx = n1x; by = n1y
    } else {
        bx /= bLen; by /= bLen
    }
    val dotBisect = (bx * n1x + by * n1y).coerceAtLeast(0.55f)
    val miterScale = (1f / dotBisect).coerceIn(1f, 1.42f)

    // Pre-elbow and post-elbow curve anchor points for silky rounded cloth bending
    val bendInset1 = min(l1 * 0.36f, rElbow * 1.15f)
    val bendInset2 = min(l2 * 0.36f, rElbow * 1.15f)

    val aShoulder = Offset(s.x + n1x * rShoulder, s.y + n1y * rShoulder)
    val bShoulder = Offset(s.x - n1x * rShoulder, s.y - n1y * rShoulder)

    val aPreElbow = Offset(e.x - u1x * bendInset1 + n1x * rElbow * 1.04f, e.y - u1y * bendInset1 + n1y * rElbow * 1.04f)
    val aMidElbow = Offset(e.x + bx * rElbow * miterScale * 0.96f, e.y + by * rElbow * miterScale * 0.96f)
    val aPostElbow = Offset(e.x + u2x * bendInset2 + n2x * rElbow * 0.98f, e.y + u2y * bendInset2 + n2y * rElbow * 0.98f)

    val bPreElbow = Offset(e.x - u1x * bendInset1 - n1x * rElbow * 1.04f, e.y - u1y * bendInset1 - n1y * rElbow * 1.04f)
    val bMidElbow = Offset(e.x - bx * rElbow * miterScale * 0.96f, e.y - by * rElbow * miterScale * 0.96f)
    val bPostElbow = Offset(e.x + u2x * bendInset2 - n2x * rElbow * 0.98f, e.y + u2y * bendInset2 - n2y * rElbow * 0.98f)

    val aCuff = Offset(cuffPt.x + n2x * rCuff, cuffPt.y + n2y * rCuff)
    val bCuff = Offset(cuffPt.x - n2x * rCuff, cuffPt.y - n2y * rCuff)

    // ONE SINGLE continuous arm silhouette path (zero gaps, zero joint lines, zero rectangular ends!)
    val armPath = Path().apply {
        moveTo(aShoulder.x, aShoulder.y)
        // Upper-arm slight organic taper to pre-elbow
        lineTo(aPreElbow.x, aPreElbow.y)
        // Smooth rounded elbow curve on side A
        quadraticTo(aMidElbow.x, aMidElbow.y, aPostElbow.x, aPostElbow.y)
        // Subtle forearm curve to cuff
        lineTo(aCuff.x, aCuff.y)
        // Gently rounded cuff mouth
        quadraticTo(
            cuffPt.x + u2x * rCuff * 0.25f,
            cuffPt.y + u2y * rCuff * 0.25f,
            bCuff.x,
            bCuff.y,
        )
        lineTo(bPostElbow.x, bPostElbow.y)
        // Smooth rounded elbow curve on side B
        quadraticTo(bMidElbow.x, bMidElbow.y, bPreElbow.x, bPreElbow.y)
        lineTo(bShoulder.x, bShoulder.y)
        // Rounded deltoid shoulder cap tucked smoothly inside torso
        quadraticTo(
            s.x - u1x * rShoulder * 0.85f,
            s.y - u1y * rShoulder * 0.85f,
            aShoulder.x,
            aShoulder.y,
        )
        close()
    }

    // Soft continuous sleeve shading gradient flowing across the cloth
    val sideGradientStart = Offset(s.x - n1x * rShoulder * 0.9f, s.y - n1y * rShoulder * 0.9f)
    val sideGradientEnd = Offset(e.x + n2x * rElbow * 1.4f, e.y + n2y * rElbow * 1.4f)
    drawPath(
        path = armPath,
        brush = Brush.linearGradient(
            colors = listOf(garmentLight, garmentBase, garmentShadow),
            start = sideGradientStart,
            end = sideGradientEnd,
        ),
    )

    // Subtle fabric crease lines & cylindrical sheen inside the continuous sleeve
    clipPath(armPath) {
        val midSpine = Path().apply {
            moveTo(s.x, s.y)
            quadraticTo(e.x, e.y, cuffPt.x, cuffPt.y)
        }
        drawPath(
            path = midSpine,
            color = Color.White.copy(alpha = if (pipeline == CharacterRenderPipeline.UNITY_HDRP) 0.11f else 0.075f),
            style = Stroke(width = rElbow * 0.65f, cap = StrokeCap.Round),
        )
        // Delicate fabric fold creases tucked at inner elbow bend
        val crossProduct = u1x * u2y - u1y * u2x
        val bendAmount = abs(crossProduct)
        if (bendAmount > 0.22f) {
            val foldSide = if (crossProduct > 0f) 1f else -1f
            val innerOrigin = Offset(e.x - bx * foldSide * rElbow * 0.20f, e.y - by * foldSide * rElbow * 0.20f)
            drawLine(
                color = Color.Black.copy(alpha = 0.20f * bendAmount.coerceAtMost(0.8f)),
                start = Offset(innerOrigin.x - bx * foldSide * rElbow * 0.72f, innerOrigin.y - by * foldSide * rElbow * 0.72f),
                end = Offset(innerOrigin.x + bx * foldSide * rElbow * 0.15f, innerOrigin.y + by * foldSide * rElbow * 0.15f),
                strokeWidth = 2.2f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color.Black.copy(alpha = 0.12f * bendAmount.coerceAtMost(0.8f)),
                start = Offset(innerOrigin.x - u1x * rElbow * 0.35f - bx * foldSide * rElbow * 0.60f, innerOrigin.y - u1y * rElbow * 0.35f - by * foldSide * rElbow * 0.60f),
                end = Offset(innerOrigin.x - u1x * rElbow * 0.10f, innerOrigin.y - u1y * rElbow * 0.10f),
                strokeWidth = 1.6f,
                cap = StrokeCap.Round,
            )
        }
    }

    // Subtle soft continuous edge highlight matching active render profile (zero lines crossing elbow!)
    drawPath(
        path = armPath,
        color = rimColor.copy(alpha = when (pipeline) {
            CharacterRenderPipeline.UNREAL_METAHUMAN -> 0.14f
            CharacterRenderPipeline.UNITY_HDRP -> 0.20f
            CharacterRenderPipeline.STANDARD_GL -> 0.08f
        }),
        style = Stroke(width = 1.4f, join = StrokeJoin.Round),
    )

    // Soft tailored sleeve cuff band overlapping the wrist opening
    val cuffWidth = rCuff * 0.62f
    val cuffBand = Path().apply {
        moveTo(cuffPt.x + n2x * rCuff * 1.03f - u2x * cuffWidth * 0.6f, cuffPt.y + n2y * rCuff * 1.03f - u2y * cuffWidth * 0.6f)
        lineTo(cuffPt.x - n2x * rCuff * 1.03f - u2x * cuffWidth * 0.6f, cuffPt.y - n2y * rCuff * 1.03f - u2y * cuffWidth * 0.6f)
        lineTo(cuffPt.x - n2x * rCuff * 0.99f + u2x * cuffWidth * 0.45f, cuffPt.y - n2y * rCuff * 0.99f + u2y * cuffWidth * 0.45f)
        lineTo(cuffPt.x + n2x * rCuff * 0.99f + u2x * cuffWidth * 0.45f, cuffPt.y + n2y * rCuff * 0.99f + u2y * cuffWidth * 0.45f)
        close()
    }
    drawPath(
        path = cuffBand,
        color = if (hasRolledCuff) garmentLight.darker(0.90f) else garmentShadow.lighter(1.18f),
    )

    // Seamless wrist skin neck emerging right out from under cuff shadow
    val wristNeckR0 = rCuff * 0.72f
    val wristNeckR1 = rCuff * 0.68f
    val skinNeckStart = Offset(cuffPt.x + u2x * cuffWidth * 0.25f, cuffPt.y + u2y * cuffWidth * 0.25f)
    val skinNeckEnd = Offset(w.x + u2x * baseScale * 0.012f, w.y + u2y * baseScale * 0.012f)
    val neckPath = Path().apply {
        moveTo(skinNeckStart.x + n2x * wristNeckR0, skinNeckStart.y + n2y * wristNeckR0)
        lineTo(skinNeckEnd.x + n2x * wristNeckR1, skinNeckEnd.y + n2y * wristNeckR1)
        lineTo(skinNeckEnd.x - n2x * wristNeckR1, skinNeckEnd.y - n2y * wristNeckR1)
        lineTo(skinNeckStart.x - n2x * wristNeckR0, skinNeckStart.y - n2y * wristNeckR0)
        close()
    }
    drawPath(
        path = neckPath,
        brush = Brush.linearGradient(
            colors = listOf(rig.skinLight, rig.skinBase, rig.skinShadow),
            start = Offset(skinNeckStart.x - n2x * wristNeckR0, skinNeckStart.y - n2y * wristNeckR0),
            end = Offset(skinNeckStart.x + n2x * wristNeckR0, skinNeckStart.y + n2y * wristNeckR0),
        ),
    )
    // Soft cuff drop shadow on wrist skin
    drawLine(
        color = Color.Black.copy(alpha = 0.24f),
        start = Offset(skinNeckStart.x + n2x * wristNeckR0, skinNeckStart.y + n2y * wristNeckR0),
        end = Offset(skinNeckStart.x - n2x * wristNeckR0, skinNeckStart.y - n2y * wristNeckR0),
        strokeWidth = 3.0f,
        cap = StrokeCap.Round,
    )

    // Seamlessly joined anatomical 5-finger hand
    drawOrganicSigningHand(
        geom = geom,
        pose = pose,
        baseScale = baseScale * handScaleRatio,
        wristBaseRadius = wristNeckR1,
        rig = rig,
        highQuality = highQuality,
    )
}

private fun DrawScope.drawContinuousArmShadow(
    geom: ArmScreenGeometry,
    baseScale: Float,
    thicknessRatio: Float,
) {
    val shift = Offset(if (geom.isRight) -baseScale * 0.015f else baseScale * 0.010f, baseScale * 0.022f)
    val path = Path().apply {
        moveTo(geom.shoulder.x + shift.x, geom.shoulder.y + shift.y)
        quadraticTo(
            geom.elbow.x + shift.x,
            geom.elbow.y + shift.y,
            geom.wrist.x + shift.x,
            geom.wrist.y + shift.y,
        )
    }
    drawPath(
        path = path,
        color = Color.Black.copy(alpha = 0.16f),
        style = Stroke(
            width = baseScale * 0.095f * thicknessRatio,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
    )
}

/**
 * Soft, fleshy, organically curved 5-finger hand with seamless wrist bridge, curved phalanges,
 * warm SSS shading, palm lifelines, and zero harsh neon wireframe strokes.
 */
private fun DrawScope.drawOrganicSigningHand(
    geom: ArmScreenGeometry,
    pose: HandPose,
    baseScale: Float,
    wristBaseRadius: Float,
    rig: PreparedCharacterRig,
    highQuality: Boolean,
) {
    val isPixar = rig.spec.isStylizedPixar
    val handSize = baseScale * 0.142f * geom.handScale * (if (isPixar) 1.05f else 1.0f)
    val yawRad = pose.palmYaw * (PI / 180.0).toFloat()
    val facingPalm = cos(yawRad) >= -0.05f
    val palmWidthScale = (0.68f + 0.32f * abs(cos(yawRad))).coerceIn(0.64f, 1.0f)

    // Hand rotation smoothly tracks the natural forearm flow so the wrist never breaks sharply!
    val forearmAngle = atan2(geom.wrist.y - geom.elbow.y, geom.wrist.x - geom.elbow.x) * (180.0 / PI).toFloat() + 90f
    val targetRoll = pose.palmRoll * 0.65f
    val finalRot = lerpAngle(forearmAngle, targetRoll, 0.36f)
    val thumbSide = if (geom.isRight) -1f else 1f
    val flipPalmMirror = if (facingPalm) 1f else -1f
    val sideSign = thumbSide * flipPalmMirror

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
        val palmH = handSize * (if (isPixar) 0.60f else 0.62f)
        val baseHalfW = (wristBaseRadius * 1.08f).coerceAtMost(palmW * 0.44f)

        data class FingerSpec(
            val idx: Int,
            val baseX: Float,
            val baseY: Float,
            val length: Float,
            val width: Float,
            val baseAngleDeg: Float,
            val curveBias: Float,
        )

        val spread = pose.fingerSpread.coerceIn(0f, 1f)
        val fingers = listOf(
            FingerSpec(1, sideSign * palmW * 0.31f, -palmH * 0.88f, handSize * 0.50f, handSize * (if (isPixar) 0.142f else 0.128f), sideSign * (4f + spread * 12f), sideSign * -0.10f),
            FingerSpec(2, sideSign * palmW * 0.08f, -palmH * 0.94f, handSize * 0.56f, handSize * (if (isPixar) 0.146f else 0.130f), sideSign * (spread * 2f), sideSign * -0.04f),
            FingerSpec(3, -sideSign * palmW * 0.14f, -palmH * 0.91f, handSize * 0.51f, handSize * (if (isPixar) 0.140f else 0.124f), -sideSign * (3f + spread * 9f), sideSign * 0.05f),
            FingerSpec(4, -sideSign * palmW * 0.35f, -palmH * 0.83f, handSize * 0.41f, handSize * (if (isPixar) 0.122f else 0.110f), -sideSign * (8f + spread * 15f), sideSign * 0.10f),
        )
        val thumbCurl = pose.fingerCurls.getOrElse(0) { 0.2f }.coerceIn(0f, 1f)

        if (!facingPalm) {
            fingers.forEach { f ->
                val curl = pose.fingerCurls.getOrElse(f.idx) { 0.15f }.coerceIn(0f, 1f)
                drawCurvedOrganicFinger(
                    base = Offset(f.baseX, f.baseY),
                    length = f.length * (1f - curl * 0.50f),
                    width = f.width,
                    angleDeg = f.baseAngleDeg,
                    curveBias = f.curveBias,
                    curl = curl,
                    facingPalm = false,
                    sLight = sLight,
                    sBase = sBase,
                    sShadow = sShadow,
                    sSss = sSss,
                    isPixar = isPixar,
                )
            }
        }

        // Seamless flared wrist-to-palm silhouette
        val palmPath = Path().apply {
            moveTo(-baseHalfW, palmH * 0.10f)
            cubicTo(
                -palmW * 0.52f, -palmH * 0.16f,
                -palmW * 0.55f, -palmH * 0.68f,
                -palmW * 0.42f, -palmH * 0.88f,
            )
            cubicTo(
                -palmW * 0.16f, -palmH * 1.00f,
                palmW * 0.16f, -palmH * 1.00f,
                palmW * 0.42f, -palmH * 0.88f,
            )
            cubicTo(
                palmW * 0.56f, -palmH * 0.68f,
                palmW * 0.54f, -palmH * 0.16f,
                baseHalfW, palmH * 0.10f,
            )
            quadraticTo(0f, palmH * 0.18f, -baseHalfW, palmH * 0.10f)
            close()
        }

        // Subtle soft shadow behind palm
        drawPath(path = palmPath, color = Color.Black.copy(alpha = 0.16f))

        drawPath(
            path = palmPath,
            brush = Brush.radialGradient(
                colors = listOf(
                    sLight,
                    sBase,
                    if (facingPalm) blendIntColor(sBase, sSss, 0.35f) else sShadow.lighter(1.12f),
                ),
                center = Offset(-palmW * 0.16f, -palmH * 0.54f),
                radius = handSize * 0.90f,
            ),
        )

        if (facingPalm) {
            val creaseColor = sShadow.copy(alpha = if (isPixar) 0.22f else 0.30f)
            drawPath(
                path = Path().apply {
                    moveTo(sideSign * palmW * 0.32f, -palmH * 0.56f)
                    quadraticTo(0f, -palmH * 0.50f, -sideSign * palmW * 0.36f, -palmH * 0.62f)
                },
                color = creaseColor,
                style = Stroke(width = 1.5f, cap = StrokeCap.Round),
            )
            drawPath(
                path = Path().apply {
                    moveTo(sideSign * palmW * 0.25f, -palmH * 0.52f)
                    quadraticTo(sideSign * palmW * 0.05f, -palmH * 0.30f, sideSign * palmW * 0.17f, -palmH * 0.08f)
                },
                color = creaseColor.copy(alpha = creaseColor.alpha * 0.8f),
                style = Stroke(width = 1.4f, cap = StrokeCap.Round),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(sSss.copy(alpha = if (isPixar) 0.22f else 0.14f), Color.Transparent),
                    center = Offset(0f, -palmH * 0.42f),
                    radius = palmW * 0.46f,
                ),
                radius = palmW * 0.46f,
                center = Offset(0f, -palmH * 0.42f),
            )
        } else if (highQuality) {
            fingers.forEach { f ->
                drawCircle(
                    color = sLight.copy(alpha = 0.34f),
                    radius = f.width * 0.34f,
                    center = Offset(f.baseX, f.baseY + f.width * 0.15f),
                )
            }
        }

        // Delicate warm edge outline (NO harsh cyan neon!)
        drawPath(
            path = palmPath,
            color = sShadow.copy(alpha = 0.26f),
            style = Stroke(width = 1.1f),
        )

        if (facingPalm) {
            fingers.forEach { f ->
                val curl = pose.fingerCurls.getOrElse(f.idx) { 0.15f }.coerceIn(0f, 1f)
                drawCurvedOrganicFinger(
                    base = Offset(f.baseX, f.baseY),
                    length = f.length * (1f - curl * 0.54f),
                    width = f.width,
                    angleDeg = f.baseAngleDeg,
                    curveBias = f.curveBias,
                    curl = curl,
                    facingPalm = true,
                    sLight = sLight,
                    sBase = sBase,
                    sShadow = sShadow,
                    sSss = sSss,
                    isPixar = isPixar,
                )
            }
        }

        // Soft curved thumb anchored naturally into thenar muscle pad
        val thumbBase = Offset(sideSign * palmW * 0.40f, -palmH * 0.28f)
        val thumbAngle = sideSign * (40f + spread * 12f - thumbCurl * 42f)
        drawCurvedOrganicFinger(
            base = thumbBase,
            length = handSize * 0.38f * (1f - thumbCurl * 0.30f),
            width = handSize * (if (isPixar) 0.162f else 0.146f),
            angleDeg = thumbAngle,
            curveBias = -sideSign * 0.16f,
            curl = thumbCurl * 0.65f,
            facingPalm = facingPalm,
            sLight = sLight,
            sBase = sBase,
            sShadow = sShadow,
            sSss = sSss,
            isPixar = isPixar,
        )
    }
}

private fun DrawScope.drawCurvedOrganicFinger(
    base: Offset,
    length: Float,
    width: Float,
    angleDeg: Float,
    curveBias: Float,
    curl: Float,
    facingPalm: Boolean,
    sLight: Color,
    sBase: Color,
    sShadow: Color,
    sSss: Color,
    isPixar: Boolean,
) {
    val rad = angleDeg * (PI / 180.0).toFloat()
    val dx = sin(rad)
    val dy = -cos(rad)
    val nx = -dy
    val ny = dx

    val bendOffset = length * curveBias
    val ctrl = Offset(base.x + dx * length * 0.52f + nx * bendOffset, base.y + dy * length * 0.52f + ny * bendOffset)
    val tip = Offset(base.x + dx * length + nx * bendOffset * 0.55f, base.y + dy * length + ny * bendOffset * 0.55f)

    // Subtle soft ambient occlusion beneath curled fingers
    if (curl > 0.25f) {
        drawPath(
            path = Path().apply {
                moveTo(base.x, base.y + width * 0.18f)
                quadraticTo(ctrl.x, ctrl.y + width * 0.28f, tip.x, tip.y + width * 0.35f)
            },
            color = Color.Black.copy(alpha = 0.18f * curl),
            style = Stroke(width = width * 0.94f, cap = StrokeCap.Round),
        )
    }

    // Soft rounded flesh contour (zero hard borders!)
    val fingerPath = Path().apply {
        moveTo(base.x + nx * width * 0.50f, base.y + ny * width * 0.50f)
        quadraticTo(
            ctrl.x + nx * width * 0.45f,
            ctrl.y + ny * width * 0.45f,
            tip.x + nx * width * 0.38f,
            tip.y + ny * width * 0.38f,
        )
        quadraticTo(
            tip.x + dx * width * 0.42f,
            tip.y + dy * width * 0.42f,
            tip.x - nx * width * 0.38f,
            tip.y - ny * width * 0.38f,
        )
        quadraticTo(
            ctrl.x - nx * width * 0.45f,
            ctrl.y - ny * width * 0.45f,
            base.x - nx * width * 0.50f,
            base.y - ny * width * 0.50f,
        )
        close()
    }

    drawPath(
        path = fingerPath,
        brush = Brush.linearGradient(
            colors = listOf(sLight, sBase, sShadow),
            start = Offset(ctrl.x - nx * width * 0.5f, ctrl.y - ny * width * 0.5f),
            end = Offset(ctrl.x + nx * width * 0.5f, ctrl.y + ny * width * 0.5f),
        ),
    )

    // Delicate joint crease lines
    drawLine(
        color = sShadow.copy(alpha = if (isPixar) 0.20f else 0.30f),
        start = Offset(ctrl.x - nx * width * 0.30f, ctrl.y - ny * width * 0.30f),
        end = Offset(ctrl.x + nx * width * 0.30f, ctrl.y + ny * width * 0.30f),
        strokeWidth = 1.2f,
        cap = StrokeCap.Round,
    )

    if (curl > 0.55f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(sSss.copy(alpha = 0.40f), sShadow.copy(alpha = 0.26f)),
                center = tip,
                radius = width * 0.52f,
            ),
            radius = width * 0.40f,
            center = tip,
        )
    } else if (!facingPalm) {
        drawRoundRect(
            color = Color(0xFFFFF0EB).copy(alpha = 0.68f),
            topLeft = Offset(tip.x - width * 0.24f, tip.y - width * 0.28f),
            size = Size(width * 0.48f, width * 0.56f),
            cornerRadius = CornerRadius(width * 0.22f, width * 0.22f),
        )
    } else {
        drawCircle(
            color = sSss.copy(alpha = if (isPixar) 0.20f else 0.12f),
            radius = width * 0.34f,
            center = tip,
        )
    }

    drawPath(
        path = fingerPath,
        color = sShadow.copy(alpha = 0.20f),
        style = Stroke(width = 0.85f),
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
    showBokeh: Boolean = true,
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

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(topCol, midCol, palette.studioBgBottom),
            startY = 0f,
            endY = h,
        ),
    )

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

    if (showBokeh) {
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
                        (if (idx % 2 == 0) rimColor else palette.warmAccent).copy(alpha = 0.06f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = radius,
                ),
                radius = radius,
                center = center,
            )
        }
    }

    if (showGrid) {
        val horizonY = h * 0.78f + parallaxY * 0.4f
        val gridCol = palette.gridColor.copy(alpha = 0.18f)
        for (i in 0..4) {
            val t = i / 4f
            val y = horizonY + (h - horizonY) * (t * t)
            drawLine(gridCol, Offset(0f, y), Offset(w, y), strokeWidth = 1.1f)
        }
        val vpX = w * 0.5f + parallaxX * 0.35f
        for (i in -4..4) {
            val bx = vpX + i * w * 0.24f
            drawLine(gridCol, Offset(vpX + i * w * 0.05f, horizonY), Offset(bx, h), strokeWidth = 1.1f)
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
    enableClothWeave: Boolean = true,
    enableRimLight: Boolean = true,
) {
    val waistHalfW = shoulderHalfW * if (spec.isFemale) 0.74f else 0.80f
    val torsoH = waistY - shoulderY

    val torsoPath = Path().apply {
        // Gentle sloped trapezius curve tucked seamlessly under portrait neck/collar
        moveTo(centerX - shoulderHalfW * 0.36f, shoulderY - torsoH * 0.045f)
        cubicTo(
            centerX - shoulderHalfW * 0.72f, shoulderY - torsoH * 0.02f,
            centerX - shoulderHalfW * 0.96f, shoulderY + torsoH * 0.03f,
            centerX - shoulderHalfW * 0.92f, shoulderY + torsoH * 0.18f,
        )
        cubicTo(
            centerX - shoulderHalfW * 0.86f, shoulderY + torsoH * 0.45f,
            centerX - waistHalfW * 1.00f, waistY - torsoH * 0.15f,
            centerX - waistHalfW, waistY,
        )
        lineTo(centerX + waistHalfW, waistY)
        cubicTo(
            centerX + waistHalfW * 1.00f, waistY - torsoH * 0.15f,
            centerX + shoulderHalfW * 0.86f, shoulderY + torsoH * 0.45f,
            centerX + shoulderHalfW * 0.92f, shoulderY + torsoH * 0.18f,
        )
        cubicTo(
            centerX + shoulderHalfW * 0.96f, shoulderY + torsoH * 0.03f,
            centerX + shoulderHalfW * 0.72f, shoulderY - torsoH * 0.02f,
            centerX + shoulderHalfW * 0.36f, shoulderY - torsoH * 0.045f,
        )
        close()
    }

    drawPath(path = torsoPath, color = Color.Black.copy(alpha = 0.22f))

    drawPath(
        path = torsoPath,
        brush = Brush.horizontalGradient(
            colors = listOf(garmentLight, garmentBase, garmentBase, garmentShadow),
            startX = centerX - shoulderHalfW,
            endX = centerX + shoulderHalfW,
        ),
    )

    clipPath(torsoPath) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (pipeline == CharacterRenderPipeline.UNITY_HDRP) 0.12f else 0.08f),
                    Color.Transparent,
                    Color.Black.copy(alpha = 0.26f),
                ),
                startY = shoulderY,
                endY = waistY,
            ),
            topLeft = Offset(centerX - shoulderHalfW, shoulderY - 30f),
            size = Size(shoulderHalfW * 2f, torsoH + 30f),
        )

        if (enableClothWeave && !isMaleShirt) {
            val stripeStep = shoulderHalfW * 0.085f
            var x = centerX - shoulderHalfW
            while (x < centerX + shoulderHalfW) {
                drawLine(
                    color = Color.Black.copy(alpha = if (spec.isStylizedPixar) 0.055f else 0.04f),
                    start = Offset(x, shoulderY),
                    end = Offset(x, waistY),
                    strokeWidth = 2f,
                )
                x += stripeStep
            }
        }

        if (isMaleShirt) {
            val placketW = shoulderHalfW * 0.11f
            drawRect(
                color = garmentShadow.copy(alpha = 0.32f),
                topLeft = Offset(centerX - placketW * 0.5f, shoulderY + 8f),
                size = Size(placketW, torsoH),
            )
            drawLine(
                color = garmentLight.copy(alpha = 0.28f),
                start = Offset(centerX - placketW * 0.5f, shoulderY + 8f),
                end = Offset(centerX - placketW * 0.5f, waistY),
                strokeWidth = 1.5f,
            )
            for (i in 1..4) {
                val by = shoulderY + torsoH * (i * 0.16f)
                drawCircle(Color(0xFF1A1F24), radius = shoulderHalfW * 0.025f, center = Offset(centerX, by))
                drawCircle(Color.White.copy(alpha = 0.22f), radius = shoulderHalfW * 0.01f, center = Offset(centerX - 1.5f, by - 1.5f))
            }
        }

        if (isMaleTurtleneck) {
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(garmentLight.copy(alpha = 0.18f), Color.Transparent),
                ),
                topLeft = Offset(centerX - shoulderHalfW * 0.48f, shoulderY - 12f),
                size = Size(shoulderHalfW * 0.96f, shoulderHalfW * 0.30f),
            )
        }
    }

    if (enableRimLight) {
        drawPath(
            path = torsoPath,
            color = rimColor.copy(alpha = when (pipeline) {
                CharacterRenderPipeline.UNREAL_METAHUMAN -> 0.20f
                CharacterRenderPipeline.UNITY_HDRP -> 0.26f
                CharacterRenderPipeline.STANDARD_GL -> 0.12f
            }),
            style = Stroke(width = 2.0f),
        )
    }

    if (spec.hasShawl) {
        drawOval(
            color = shawlShadow.copy(alpha = 0.22f),
            topLeft = Offset(centerX - shoulderHalfW * 0.50f, shoulderY - 8f),
            size = Size(shoulderHalfW * 1.00f, shoulderHalfW * 0.40f),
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
    val drape = Path().apply {
        moveTo(centerX - shoulderHalfW * 0.44f, shoulderY - shoulderHalfW * 0.06f)
        cubicTo(
            centerX - shoulderHalfW * 0.10f, shoulderY + shoulderHalfW * 0.40f,
            centerX + shoulderHalfW * 0.30f, shoulderY + shoulderHalfW * 0.36f,
            centerX + shoulderHalfW * 0.48f, shoulderY - shoulderHalfW * 0.04f,
        )
        cubicTo(
            centerX + shoulderHalfW * 0.56f, shoulderY + shoulderHalfW * 0.18f,
            centerX + shoulderHalfW * 0.36f, shoulderY + shoulderHalfW * 0.62f,
            centerX + shoulderHalfW * 0.18f, waistY,
        )
        lineTo(centerX - shoulderHalfW * 0.12f, waistY)
        cubicTo(
            centerX - shoulderHalfW * 0.08f, shoulderY + shoulderHalfW * 0.54f,
            centerX - shoulderHalfW * 0.40f, shoulderY + shoulderHalfW * 0.30f,
            centerX - shoulderHalfW * 0.52f, shoulderY + shoulderHalfW * 0.04f,
        )
        close()
    }
    drawPath(path = drape, color = Color.Black.copy(alpha = 0.14f))
    drawPath(
        path = drape,
        brush = Brush.verticalGradient(
            colors = listOf(shawlBase.copy(alpha = 0.96f), shawlBase.copy(alpha = 0.88f), shawlShadow.copy(alpha = 0.82f)),
            startY = shoulderY - shoulderHalfW * 0.06f,
            endY = waistY,
        ),
    )
    drawPath(path = drape, color = rimColor.copy(alpha = 0.12f), style = Stroke(width = 1.4f))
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
            val blushCol = Color(0xFFFF8C7C).copy(alpha = if (spec.isStylizedPixar) 0.15f else 0.10f)
            drawCircle(brush = Brush.radialGradient(listOf(blushCol, Color.Transparent), leftCheek, r), radius = r, center = leftCheek)
            drawCircle(brush = Brush.radialGradient(listOf(blushCol, Color.Transparent), rightCheek, r), radius = r, center = rightCheek)
        }
        FacialExpression.QUESTION -> {
            val browPt = Offset(portraitTopLeftX + portraitSize * 0.5f, portraitTopY + portraitSize * (spec.eyeLeftY - 0.09f))
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFFF4D2).copy(alpha = 0.12f), Color.Transparent), browPt, portraitSize * 0.16f),
                radius = portraitSize * 0.16f,
                center = browPt,
            )
        }
        FacialExpression.SAD -> {
            val center = Offset(portraitTopLeftX + portraitSize * 0.5f, portraitTopY + portraitSize * 0.45f)
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFF3E658C).copy(alpha = 0.14f), Color.Transparent), center, portraitSize * 0.30f),
                radius = portraitSize * 0.30f,
                center = center,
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
    samplesCount: Int = 18,
) {
    val samples = samplesCount.coerceIn(6, 30)
    val span = 0.34f
    val pts = ArrayList<Offset>(samples)
    for (i in 0 until samples) {
        val t = (progress - span * (1f - i.toFloat() / (samples - 1))).coerceIn(0f, 1f)
        val raw = SignMath3D.sampleKeyframes(keyframes, t)
        val kf = if (mirror) mirrorKeyframe(raw) else raw
        val wrist = (if (isRight) kf.rightHand else kf.leftHand).wrist
        val rx = wrist.x * cos(yawRad) + wrist.z * sin(yawRad)
        val rz = -wrist.x * sin(yawRad) + wrist.z * cos(yawRad)
        val persp = (1f + rz * 0.48f).coerceIn(0.86f, 1.24f)
        pts.add(
            Offset(
                x = stageCenterX + rx * baseScale * 0.90f * persp,
                y = stageCenterY - (wrist.y - 0.04f) * baseScale * 0.88f * persp,
            )
        )
    }
    for (i in 1 until pts.size) {
        val f = i.toFloat() / pts.lastIndex
        drawLine(
            color = color.copy(alpha = f * f * 0.58f * intensity.coerceIn(0f, 1f)),
            start = pts[i - 1],
            end = pts[i],
            strokeWidth = (2.0f + f * 5.5f),
            cap = StrokeCap.Round,
        )
    }
    pts.lastOrNull()?.let { tip ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = 0.38f * intensity), Color.Transparent),
                center = tip,
                radius = 16f,
            ),
            radius = 16f,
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
        CharacterRenderPipeline.UNREAL_METAHUMAN -> 0.38f
        CharacterRenderPipeline.UNITY_HDRP -> 0.22f
        CharacterRenderPipeline.STANDARD_GL -> 0.26f
    }
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = alpha)),
            center = Offset(w * 0.5f, h * 0.46f),
            radius = max(w, h) * 0.78f,
        ),
    )
}
