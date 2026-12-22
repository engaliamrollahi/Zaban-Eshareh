package com.example.engine3d.gl

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import androidx.compose.ui.graphics.Color
import com.example.engine3d.AvatarPalette
import com.example.engine3d.SignMath3D
import com.example.engine3d.buildAvatarPalette
import com.example.model.AppSettings
import com.example.model.AvatarHeadStyle
import com.example.model.CameraPreset
import com.example.model.CharacterGender
import com.example.model.CharacterVisualStyle
import com.example.model.FacialExpression
import com.example.model.HandPose
import com.example.model.LightingMood
import com.example.model.SignKeyframe
import com.example.model.SignWord
import com.example.model.Vec3
import com.example.model.lerpAngle
import com.example.model.lerpFloat
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

class SignGlRenderState {
    @Volatile var activeSign: SignWord? = null
    @Volatile var progress: Float = 0f
    @Volatile var settings: AppSettings = AppSettings()
    @Volatile var cameraPreset: CameraPreset = CameraPreset.FRONT
    @Volatile var dragYawOffset: Float = 0f
    @Volatile var dragPitchOffset: Float = 0f
    @Volatile var pinchZoomFactor: Float = 1.0f
}

class SignGlRenderer(
    private val renderState: SignGlRenderState,
) : GLSurfaceView.Renderer {

    private var humanProg = 0
    private var backdropProg = 0
    private var lineProg = 0

    // Uniform/Attrib locations for human shader
    private var hMvp = 0
    private var hModel = 0
    private var hBaseColor = 0
    private var hShadowColor = 0
    private var hSssColor = 0
    private var hCamPos = 0
    private var hKeyDir = 0
    private var hKeyCol = 0
    private var hFillDir = 0
    private var hFillCol = 0
    private var hRimDir = 0
    private var hRimCol = 0
    private var hAmbient = 0
    private var hMatType = 0
    private var hHighQ = 0
    private var hHeadCenter = 0
    private var hEyeGaze = 0
    private var hIrisInner = 0
    private var hIrisOuter = 0
    private var hHasBeard = 0
    private var hIsAnimatedStyle = 0
    private var hBeardColor = 0
    private var hRenderPipeline = 0
    private var hPos = 0
    private var hNorm = 0
    private var hUv = 0
    private var hAo = 0

    // Backdrop locations
    private var bPos = 0
    private var bTop = 0
    private var bMid = 0
    private var bBot = 0
    private var bSpot = 0
    private var bAccent = 0
    private var bTime = 0
    private var bRenderPipeline = 0
    private lateinit var quadBuffer: FloatBuffer

    // Line/trail locations
    private var lMvp = 0
    private var lPos = 0
    private var lAlpha = 0
    private var lColor = 0
    private var lOpacity = 0

    // Cached static sculpted meshes
    private lateinit var neckMesh: GlMesh
    private lateinit var torsoMesh: GlMesh
    private lateinit var collarMesh: GlMesh
    private lateinit var eyeMesh: GlMesh
    private lateinit var earMesh: GlMesh
    private lateinit var palmRightMesh: GlMesh
    private lateinit var palmLeftMesh: GlMesh
    private lateinit var nailMesh: GlMesh
    private lateinit var floorDiscMesh: GlMesh
    private lateinit var upperLips: Map<FacialExpression, GlMesh>
    private lateinit var lowerLips: Map<FacialExpression, GlMesh>
    private lateinit var topknotBunMesh: GlMesh
    private lateinit var rightLashRealMesh: GlMesh
    private lateinit var leftLashRealMesh: GlMesh
    private lateinit var rightLashAnimMesh: GlMesh
    private lateinit var leftLashAnimMesh: GlMesh
    private val headMeshCache = HashMap<Triple<FacialExpression, CharacterGender, CharacterVisualStyle>, GlMesh>()
    private val rightBrowCache = HashMap<Triple<FacialExpression, CharacterGender, CharacterVisualStyle>, GlMesh>()
    private val leftBrowCache = HashMap<Triple<FacialExpression, CharacterGender, CharacterVisualStyle>, GlMesh>()
    private val headCoveringCache = HashMap<Triple<AvatarHeadStyle, CharacterGender, CharacterVisualStyle>, GlMesh>()

    // Reusable matrices
    private val viewMat = FloatArray(16)
    private val projMat = FloatArray(16)
    private val vpMat = FloatArray(16)
    private val modelMat = FloatArray(16)
    private val mvpMat = FloatArray(16)

    // Smooth damped camera state
    private var curYaw = 0f
    private var curPitch = 5f
    private var curZoom = 1f
    private var curFocusY = 0.16f
    private var startTimeMs = System.currentTimeMillis()
    private var lastFrameMs = System.currentTimeMillis()
    private var smoothedKf: SignKeyframe? = null
    private var aspect = 1f
    private val lineBuffer: FloatBuffer = ByteBuffer.allocateDirect(64 * 4 * 4)
        .order(ByteOrder.nativeOrder()).asFloatBuffer()

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.04f, 0.08f, 0.12f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthFunc(GLES20.GL_LEQUAL)
        GLES20.glDisable(GLES20.GL_CULL_FACE)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        humanProg = SignGlShaders.compileProgram(
            SignGlShaders.HUMAN_VERTEX_SHADER,
            SignGlShaders.HUMAN_FRAGMENT_SHADER,
        )
        backdropProg = SignGlShaders.compileProgram(
            SignGlShaders.BACKDROP_VERTEX_SHADER,
            SignGlShaders.BACKDROP_FRAGMENT_SHADER,
        )
        lineProg = SignGlShaders.compileProgram(
            SignGlShaders.LINE_VERTEX_SHADER,
            SignGlShaders.LINE_FRAGMENT_SHADER,
        )

        cacheLocations()
        initStaticMeshes()
        startTimeMs = System.currentTimeMillis()
        lastFrameMs = startTimeMs
        smoothedKf = null
    }

    private fun cacheLocations() {
        hMvp = GLES20.glGetUniformLocation(humanProg, "uMvpMatrix")
        hModel = GLES20.glGetUniformLocation(humanProg, "uModelMatrix")
        hBaseColor = GLES20.glGetUniformLocation(humanProg, "uBaseColor")
        hShadowColor = GLES20.glGetUniformLocation(humanProg, "uShadowColor")
        hSssColor = GLES20.glGetUniformLocation(humanProg, "uSssColor")
        hCamPos = GLES20.glGetUniformLocation(humanProg, "uCameraPos")
        hKeyDir = GLES20.glGetUniformLocation(humanProg, "uKeyLightDir")
        hKeyCol = GLES20.glGetUniformLocation(humanProg, "uKeyLightColor")
        hFillDir = GLES20.glGetUniformLocation(humanProg, "uFillLightDir")
        hFillCol = GLES20.glGetUniformLocation(humanProg, "uFillLightColor")
        hRimDir = GLES20.glGetUniformLocation(humanProg, "uRimLightDir")
        hRimCol = GLES20.glGetUniformLocation(humanProg, "uRimLightColor")
        hAmbient = GLES20.glGetUniformLocation(humanProg, "uAmbientColor")
        hMatType = GLES20.glGetUniformLocation(humanProg, "uMaterialType")
        hHighQ = GLES20.glGetUniformLocation(humanProg, "uHighQuality")
        hHeadCenter = GLES20.glGetUniformLocation(humanProg, "uHeadCenter")
        hEyeGaze = GLES20.glGetUniformLocation(humanProg, "uEyeGaze")
        hIrisInner = GLES20.glGetUniformLocation(humanProg, "uIrisInner")
        hIrisOuter = GLES20.glGetUniformLocation(humanProg, "uIrisOuter")
        hHasBeard = GLES20.glGetUniformLocation(humanProg, "uHasBeard")
        hIsAnimatedStyle = GLES20.glGetUniformLocation(humanProg, "uIsAnimatedStyle")
        hBeardColor = GLES20.glGetUniformLocation(humanProg, "uBeardColor")
        hRenderPipeline = GLES20.glGetUniformLocation(humanProg, "uRenderPipeline")
        hPos = GLES20.glGetAttribLocation(humanProg, "aPosition")
        hNorm = GLES20.glGetAttribLocation(humanProg, "aNormal")
        hUv = GLES20.glGetAttribLocation(humanProg, "aTexCoord")
        hAo = GLES20.glGetAttribLocation(humanProg, "aAo")

        bPos = GLES20.glGetAttribLocation(backdropProg, "aPos")
        bTop = GLES20.glGetUniformLocation(backdropProg, "uTopColor")
        bMid = GLES20.glGetUniformLocation(backdropProg, "uMidColor")
        bBot = GLES20.glGetUniformLocation(backdropProg, "uBotColor")
        bSpot = GLES20.glGetUniformLocation(backdropProg, "uSpotColor")
        bAccent = GLES20.glGetUniformLocation(backdropProg, "uAccentColor")
        bTime = GLES20.glGetUniformLocation(backdropProg, "uTime")
        bRenderPipeline = GLES20.glGetUniformLocation(backdropProg, "uRenderPipeline")

        lMvp = GLES20.glGetUniformLocation(lineProg, "uMvpMatrix")
        lPos = GLES20.glGetAttribLocation(lineProg, "aPosition")
        lAlpha = GLES20.glGetAttribLocation(lineProg, "aAlpha")
        lColor = GLES20.glGetUniformLocation(lineProg, "uColor")
        lOpacity = GLES20.glGetUniformLocation(lineProg, "uOpacity")

        val quad = floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f)
        quadBuffer = ByteBuffer.allocateDirect(quad.size * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
                put(quad)
                position(0)
            }
    }

    private fun initStaticMeshes() {
        neckMesh = HumanMeshBuilder.buildNeckMesh()
        torsoMesh = HumanMeshBuilder.buildSculptedTorsoMesh()
        collarMesh = HumanMeshBuilder.buildCollarMesh()
        eyeMesh = HumanMeshBuilder.buildSphereMesh(radius = 0.0155f, rings = 16, slices = 20, uvFacingFront = true)
        earMesh = HumanMeshBuilder.buildSphereMesh(radius = 0.020f, rings = 12, slices = 14)
        palmRightMesh = HumanMeshBuilder.buildSculptedPalmMesh(isRightHand = true)
        palmLeftMesh = HumanMeshBuilder.buildSculptedPalmMesh(isRightHand = false)
        nailMesh = HumanMeshBuilder.buildFingernailMesh()
        floorDiscMesh = HumanMeshBuilder.buildDiscMesh(radius = 0.62f, slices = 44)
        topknotBunMesh = HumanMeshBuilder.buildTopknotBunMesh()
        rightLashRealMesh = HumanMeshBuilder.buildEyelashMesh(isRight = true, isAnimated = false)
        leftLashRealMesh = HumanMeshBuilder.buildEyelashMesh(isRight = false, isAnimated = false)
        rightLashAnimMesh = HumanMeshBuilder.buildEyelashMesh(isRight = true, isAnimated = true)
        leftLashAnimMesh = HumanMeshBuilder.buildEyelashMesh(isRight = false, isAnimated = true)

        headMeshCache.clear()
        rightBrowCache.clear()
        leftBrowCache.clear()
        headCoveringCache.clear()
        upperLips = FacialExpression.entries.associateWith { HumanMeshBuilder.buildLipsMesh(it, isUpper = true) }
        lowerLips = FacialExpression.entries.associateWith { HumanMeshBuilder.buildLipsMesh(it, isUpper = false) }
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        aspect = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projMat, 0, 34f, aspect, 0.1f, 12f)
    }

    override fun onDrawFrame(gl: GL10?) {
        if (humanProg == 0 || backdropProg == 0 || lineProg == 0) return
        val sign = renderState.activeSign ?: return
        val settings = renderState.settings
        val preset = renderState.cameraPreset
        val palette = buildAvatarPalette(
            outfitTheme = settings.outfitTheme,
            skinTone = settings.skinTone,
            hairColor = settings.hairColor,
            eyeColor = settings.eyeColor,
            backdropStyle = settings.backdropStyle,
        )
        val elapsedSec = (System.currentTimeMillis() - startTimeMs) / 1000f

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // 1. Studio Cyclorama Backdrop
        drawBackdrop(palette, settings.lightingMood, elapsedSec, settings.renderPipeline.shaderId)

        // 2. Frame-rate-independent delta time
        val nowMs = System.currentTimeMillis()
        val dtSec = ((nowMs - lastFrameMs) / 1000f).coerceIn(0.004f, 0.06f)
        lastFrameMs = nowMs

        // Smooth camera damping toward user gesture / preset target (frame-rate independent)
        val camAlpha = (1f - exp(-8.5f * dtSec)).coerceIn(0.05f, 1f)
        val zoomAlpha = (1f - exp(-10f * dtSec)).coerceIn(0.05f, 1f)
        val targetYaw = preset.yawDeg + renderState.dragYawOffset
        val targetPitch = (preset.pitchDeg + renderState.dragPitchOffset).coerceIn(-18f, 34f)
        val targetZoom = (preset.zoom * renderState.pinchZoomFactor).coerceIn(0.72f, 2.2f)
        val targetFocusY = preset.focusY
        curYaw += (targetYaw - curYaw) * camAlpha
        curPitch += (targetPitch - curPitch) * camAlpha
        curZoom += (targetZoom - curZoom) * zoomAlpha
        curFocusY += (targetFocusY - curFocusY) * camAlpha

        val camDistUpdated = 1.56f / curZoom
        val yawRadUpdated = curYaw * (PI / 180.0).toFloat()
        val pitchRadUpdated = curPitch * (PI / 180.0).toFloat()
        val camX = camDistUpdated * cos(pitchRadUpdated) * sin(yawRadUpdated)
        val camY = curFocusY + camDistUpdated * sin(pitchRadUpdated)
        val camZ = camDistUpdated * cos(pitchRadUpdated) * cos(yawRadUpdated)
        Matrix.setLookAtM(viewMat, 0, camX, camY, camZ, 0f, curFocusY, 0.04f, 0f, 1f, 0f)
        val renderProj = projMat.clone()
        if (settings.mirrorMode) {
            Matrix.scaleM(renderProj, 0, -1f, 1f, 1f)
        }
        Matrix.multiplyMM(vpMat, 0, renderProj, 0, viewMat, 0)

        val targetKf = SignMath3D.sampleKeyframes(sign.keyframes, renderState.progress)
        val smoothness = settings.animationSmoothness.coerceIn(0.5f, 1.5f)
        val handRate = 9.5f / smoothness
        val bodyRate = 6.2f / smoothness
        val handAlpha = (1f - exp(-handRate * dtSec)).coerceIn(0.04f, 1f)
        val bodyAlpha = (1f - exp(-bodyRate * dtSec)).coerceIn(0.03f, 1f)
        val prevKf = smoothedKf
        val kf = if (prevKf == null) {
            targetKf
        } else {
            SignKeyframe(
                progress = targetKf.progress,
                rightHand = HandPose.lerp(prevKf.rightHand, targetKf.rightHand, handAlpha),
                leftHand = HandPose.lerp(prevKf.leftHand, targetKf.leftHand, handAlpha),
                headPitch = lerpAngle(prevKf.headPitch, targetKf.headPitch, bodyAlpha),
                headYaw = lerpAngle(prevKf.headYaw, targetKf.headYaw, bodyAlpha),
                headRoll = lerpAngle(prevKf.headRoll, targetKf.headRoll, bodyAlpha),
                torsoPitch = lerpFloat(prevKf.torsoPitch, targetKf.torsoPitch, bodyAlpha),
                torsoYaw = lerpFloat(prevKf.torsoYaw, targetKf.torsoYaw, bodyAlpha),
                expression = targetKf.expression,
            )
        }
        smoothedKf = kf

        val breath = sin(elapsedSec * 1.15f) * 0.0040f
        val headSwayYaw = sin(elapsedSec * 0.42f) * 1.4f
        val blinkWave = (elapsedSec % 4.1f)
        val blinkFactor = when {
            blinkWave in 3.85f..3.97f -> (blinkWave - 3.85f) / 0.12f
            blinkWave in 3.97f..4.09f -> 1f - (blinkWave - 3.97f) / 0.12f
            else -> 0f
        }

        val headCenter = Vec3(0f, 0.415f + breath * 0.6f, 0.015f)
        val gazeDir = (kf.rightHand.wrist - headCenter).normalized()

        val gender = settings.characterGender
        val visualStyle = settings.characterStyle
        val isMale = gender == CharacterGender.MALE
        val isAnim = visualStyle == CharacterVisualStyle.ANIMATED_PIXAR
        val beardStrength = when {
            isMale && !isAnim -> 0.92f
            isMale && isAnim -> 0.36f
            else -> 0.0f
        }

        // 3. Configure 3-point PBR/SSS studio lighting mood + character shader params
        GLES20.glUseProgram(humanProg)
        GLES20.glUniform3f(hCamPos, camX, camY, camZ)
        GLES20.glUniform1f(hHighQ, if (settings.highQualityShading) 1f else 0f)
        GLES20.glUniform3f(hHeadCenter, headCenter.x, headCenter.y, headCenter.z)
        GLES20.glUniform3f(hEyeGaze, gazeDir.x.coerceIn(-0.45f, 0.45f), gazeDir.y.coerceIn(-0.35f, 0.35f), 0f)
        GLES20.glUniform3f(hIrisInner, palette.irisInner.red, palette.irisInner.green, palette.irisInner.blue)
        GLES20.glUniform3f(hIrisOuter, palette.irisOuter.red, palette.irisOuter.green, palette.irisOuter.blue)
        GLES20.glUniform1f(hHasBeard, beardStrength)
        GLES20.glUniform1f(hIsAnimatedStyle, if (isAnim) 1f else 0f)
        GLES20.glUniform3f(hBeardColor, palette.hairDark.red, palette.hairDark.green, palette.hairDark.blue)
        GLES20.glUniform1i(hRenderPipeline, settings.renderPipeline.shaderId)
        applyLightingMood(settings.lightingMood, palette)

        // 4. Subtle grounded studio pedestal ring
        GLES20.glUniform1f(hHasBeard, 0f)
        if (settings.showStudioGrid) {
            drawStudioFloorRings(palette)
            Matrix.setIdentityM(modelMat, 0)
            Matrix.translateM(modelMat, 0, 0f, -0.355f, 0f)
            drawMesh(floorDiscMesh, palette.studioBgBottom, palette.studioBgTop, palette.studioBgMid, matType = 2)
        }

        // 5. Torso sweater/shirt + Collar + Neck (subtle masculine vs feminine shoulder width)
        val torsoScaleX = if (isMale) 1.04f else 0.90f
        val shoulderX = if (isMale) 0.198f else 0.178f
        val outfitBase = if (isAnim && !isMale) Color(0xFFEBE4D8) else palette.outfitBase
        val outfitShadow = if (isAnim && !isMale) Color(0xFFB5AA98) else palette.outfitShadow
        val outfitLight = if (isAnim && !isMale) Color(0xFFFBF7F0) else palette.outfitLight

        Matrix.setIdentityM(modelMat, 0)
        Matrix.translateM(modelMat, 0, 0f, breath * 0.4f, 0f)
        Matrix.rotateM(modelMat, 0, kf.torsoYaw * 0.7f, 0f, 1f, 0f)
        Matrix.rotateM(modelMat, 0, kf.torsoPitch * 0.5f, 1f, 0f, 0f)
        val torsoMat = modelMat.clone()
        Matrix.scaleM(modelMat, 0, torsoScaleX, 1f, if (isMale) 1.02f else 0.96f)
        drawMesh(torsoMesh, outfitBase, outfitShadow, outfitLight, matType = 2)

        System.arraycopy(torsoMat, 0, modelMat, 0, 16)
        if (isMale && !isAnim) {
            // Crisp dark shirt collar framing neck
            drawMesh(collarMesh, Color(0xFF1A2028), Color(0xFF0A0D12), Color(0xFF34404E), matType = 2)
        } else {
            // Cozy fitted turtleneck / crewneck collar
            Matrix.scaleM(modelMat, 0, 1.0f, if (isAnim && isMale) 1.18f else 0.95f, 1.0f)
            drawMesh(collarMesh, outfitShadow, outfitShadow, outfitLight, matType = 2)
        }
        System.arraycopy(torsoMat, 0, modelMat, 0, 16)
        drawMesh(neckMesh, palette.skinBase, palette.skinShadow, palette.skinSubsurface, matType = 0)

        // 6. Sculpted Head, Ears, Lips, Eyebrows, 3D Eyeballs + Blinking Eyelids + Eyelashes, Hair/Bun/Shawl
        Matrix.setIdentityM(modelMat, 0)
        Matrix.translateM(modelMat, 0, headCenter.x, headCenter.y, headCenter.z)
        Matrix.rotateM(modelMat, 0, kf.headYaw + headSwayYaw, 0f, 1f, 0f)
        Matrix.rotateM(modelMat, 0, kf.headPitch, 1f, 0f, 0f)
        Matrix.rotateM(modelMat, 0, kf.headRoll, 0f, 0f, 1f)

        val headTransform = modelMat.clone()
        val headKey = Triple(kf.expression, gender, visualStyle)
        val headMesh = headMeshCache.getOrPut(headKey) {
            HumanMeshBuilder.buildSculptedHeadMesh(kf.expression, gender, visualStyle)
        }
        GLES20.glUniform1f(hHasBeard, beardStrength)
        drawMesh(headMesh, palette.skinBase, palette.skinShadow, palette.skinSubsurface, matType = 0)

        // Lips (rose-natural subsurface — slightly warmer coral-rose for female characters)
        val lipBase = if (isMale) {
            Color(
                red = (palette.skinSubsurface.red * 0.78f + 0.14f).coerceIn(0f, 1f),
                green = (palette.skinSubsurface.green * 0.50f).coerceIn(0f, 1f),
                blue = (palette.skinSubsurface.blue * 0.52f).coerceIn(0f, 1f),
            )
        } else {
            Color(
                red = (palette.skinSubsurface.red * 0.65f + 0.28f).coerceIn(0f, 1f),
                green = (palette.skinSubsurface.green * 0.44f + 0.04f).coerceIn(0f, 1f),
                blue = (palette.skinSubsurface.blue * 0.46f + 0.06f).coerceIn(0f, 1f),
            )
        }
        // Keep beard off lips/eyes/ears
        GLES20.glUniform1f(hHasBeard, 0f)
        val uLip = upperLips[kf.expression] ?: upperLips.values.first()
        val lLip = lowerLips[kf.expression] ?: lowerLips.values.first()
        drawMesh(uLip, lipBase, palette.skinShadow, Color(0.90f, 0.36f, 0.40f), matType = 4)
        drawMesh(lLip, lipBase, palette.skinShadow, Color(0.94f, 0.40f, 0.44f), matType = 4)

        // Gender & Style sculpted eyebrows
        val rightBrowMesh = rightBrowCache.getOrPut(headKey) {
            HumanMeshBuilder.buildEyebrowMesh(true, kf.expression, gender, visualStyle)
        }
        val leftBrowMesh = leftBrowCache.getOrPut(headKey) {
            HumanMeshBuilder.buildEyebrowMesh(false, kf.expression, gender, visualStyle)
        }
        drawMesh(rightBrowMesh, palette.hairDark, Color(0.05f, 0.05f, 0.06f), palette.hairHighlight, matType = 1)
        drawMesh(leftBrowMesh, palette.hairDark, Color(0.05f, 0.05f, 0.06f), palette.hairHighlight, matType = 1)

        // Left & Right 3D Eyeballs (bigger expressive eyes in Pixar animated mode!) + Skin Eyelids
        val eyeScale = if (isAnim) 1.38f else 1.0f
        val eyeX = if (isAnim) 0.033f else 0.031f
        val eyeZ = if (isAnim) 0.078f else 0.075f
        for (side in listOf(-1f, 1f)) {
            System.arraycopy(headTransform, 0, modelMat, 0, 16)
            Matrix.translateM(modelMat, 0, side * eyeX, 0.011f, eyeZ)
            Matrix.scaleM(modelMat, 0, eyeScale, eyeScale, eyeScale)
            drawMesh(eyeMesh, Color.White, Color.Gray, Color.White, matType = 3)

            // Smooth blinking upper eyelid shell
            System.arraycopy(headTransform, 0, modelMat, 0, 16)
            Matrix.translateM(
                modelMat,
                0,
                side * eyeX,
                (if (isAnim) 0.0285f else 0.024f) - blinkFactor * (if (isAnim) 0.016f else 0.013f),
                eyeZ + 0.001f,
            )
            Matrix.scaleM(modelMat, 0, 1.06f * eyeScale, (0.34f + blinkFactor * 0.68f) * eyeScale, 0.96f * eyeScale)
            drawMesh(earMesh, palette.skinBase, palette.skinShadow, palette.skinSubsurface, matType = 0)
        }

        // Curved dark upper eyelashes for female characters
        if (!isMale) {
            System.arraycopy(headTransform, 0, modelMat, 0, 16)
            val rLash = if (isAnim) rightLashAnimMesh else rightLashRealMesh
            val lLash = if (isAnim) leftLashAnimMesh else leftLashRealMesh
            drawMesh(rLash, Color(0xFF141112), Color.Black, palette.hairHighlight, matType = 1)
            drawMesh(lLash, Color(0xFF141112), Color.Black, palette.hairHighlight, matType = 1)
        }

        // Sculpted ears (hidden smoothly inside shawl if Shawl style selected)
        if (settings.headStyle != AvatarHeadStyle.SHAWL_SCARF) {
            for (side in listOf(-1f, 1f)) {
                System.arraycopy(headTransform, 0, modelMat, 0, 16)
                Matrix.translateM(modelMat, 0, side * (if (isAnim) 0.086f else 0.079f), -0.004f, -0.006f)
                Matrix.scaleM(modelMat, 0, 0.45f, 1.18f, 0.72f)
                drawMesh(earMesh, palette.skinBase, palette.skinShadow, palette.skinSubsurface, matType = 0)
            }
        }

        // Hair (fade pompadour / Pixar waves / high topknot bun / layered female) or Persian Studio Shawl
        System.arraycopy(headTransform, 0, modelMat, 0, 16)
        val coverKey = Triple(settings.headStyle, gender, visualStyle)
        val covering = headCoveringCache.getOrPut(coverKey) {
            HumanMeshBuilder.buildHeadCoveringMesh(settings.headStyle, gender, visualStyle)
        }
        if (settings.headStyle == AvatarHeadStyle.SHAWL_SCARF) {
            drawMesh(covering, palette.outfitAccent, palette.outfitShadow, palette.outfitLight, matType = 2)
        } else {
            drawMesh(covering, palette.hairDark, Color(0.04f, 0.04f, 0.05f), palette.hairHighlight, matType = 1)
            if (!isMale && isAnim) {
                drawMesh(topknotBunMesh, palette.hairDark, Color(0.04f, 0.04f, 0.05f), palette.hairHighlight, matType = 1)
            }
        }

        // 7. Seamless Skinned Muscular Arms + Cuffs + Sculpted Palms + 30-Bone Fingers + Glossy Nails
        drawArmAndHand(
            shoulder = Vec3(shoulderX, 0.175f + breath * 0.4f, -0.012f),
            pose = kf.rightHand.copy(wrist = kf.rightHand.wrist + Vec3(0f, breath * 0.25f, 0f)),
            isRight = true,
            palette = palette,
            outfitBaseOverride = outfitBase,
            outfitShadowOverride = outfitShadow,
            outfitLightOverride = outfitLight,
        )
        drawArmAndHand(
            shoulder = Vec3(-shoulderX, 0.175f + breath * 0.4f, -0.012f),
            pose = kf.leftHand.copy(wrist = kf.leftHand.wrist + Vec3(0f, breath * 0.25f, 0f)),
            isRight = false,
            palette = palette,
            outfitBaseOverride = outfitBase,
            outfitShadowOverride = outfitShadow,
            outfitLightOverride = outfitLight,
        )

        // 8. Luminous 3D Motion-Trail Ribbons
        if (settings.showMotionTrails) {
            val intensity = settings.trailIntensity.coerceIn(0.2f, 1.5f)
            if (sign.trailRight) {
                drawMotionTrail(sign, renderState.progress, isRight = true, color = palette.rimGlow, intensity = intensity)
            }
            if (sign.trailLeft) {
                drawMotionTrail(sign, renderState.progress, isRight = false, color = palette.warmAccent, intensity = intensity)
            }
        }
    }

    private fun drawArmAndHand(
        shoulder: Vec3,
        pose: HandPose,
        isRight: Boolean,
        palette: AvatarPalette,
        outfitBaseOverride: Color = palette.outfitBase,
        outfitShadowOverride: Color = palette.outfitShadow,
        outfitLightOverride: Color = palette.outfitLight,
    ) {
        val elbow = SignMath3D.solveElbowIK(shoulder, pose.wrist, 0.265f, 0.245f, isRightArm = isRight)
        val cuffPoint = Vec3.lerp(elbow, pose.wrist, 0.80f)
        val cuffEnd = Vec3.lerp(elbow, pose.wrist, 0.86f)

        // Smooth subdivided arm sleeve spine (zero gaps or ugly ball seams!)
        val sleevePoints = listOf(
            shoulder + Vec3(if (isRight) -0.025f else 0.025f, 0.005f, 0f),
            shoulder,
            Vec3.lerp(shoulder, elbow, 0.35f),
            Vec3.lerp(shoulder, elbow, 0.72f),
            elbow,
            Vec3.lerp(elbow, cuffPoint, 0.45f),
            cuffPoint,
        )
        val sleeveRadii = listOf(0.068f, 0.062f, 0.056f, 0.050f, 0.047f, 0.042f, 0.036f)
        val sleeveMesh = HumanMeshBuilder.buildSkinnedTubeMesh(
            spinePoints = sleevePoints,
            radii = sleeveRadii,
            radialSlices = 18,
            capStart = true,
            capEnd = true,
        )
        Matrix.setIdentityM(modelMat, 0)
        drawMesh(sleeveMesh, outfitBaseOverride, outfitShadowOverride, outfitLightOverride, matType = 2)

        // Satin cuff accent ring
        val cuffMesh = HumanMeshBuilder.buildSkinnedTubeMesh(
            spinePoints = listOf(cuffPoint, cuffEnd),
            radii = listOf(0.0375f, 0.036f),
            radialSlices = 18,
            capStart = false,
            capEnd = false,
        )
        drawMesh(cuffMesh, palette.outfitAccent, palette.outfitShadow, palette.warmAccent, matType = 6)

        // Exposed anatomical skin wrist connecting cuff seamlessly into palm
        val wristMesh = HumanMeshBuilder.buildSkinnedTubeMesh(
            spinePoints = listOf(cuffEnd, Vec3.lerp(cuffEnd, pose.wrist, 0.55f), pose.wrist + Vec3(0f, 0.012f, 0f)),
            radii = listOf(0.031f, 0.027f, 0.025f),
            radialSlices = 16,
            capStart = true,
            capEnd = true,
        )
        drawMesh(wristMesh, palette.skinBase, palette.skinShadow, palette.skinSubsurface, matType = 0)

        // Hand coordinate matrix anchored at wrist
        Matrix.setIdentityM(modelMat, 0)
        Matrix.translateM(modelMat, 0, pose.wrist.x, pose.wrist.y, pose.wrist.z)
        Matrix.rotateM(modelMat, 0, pose.palmYaw, 0f, 1f, 0f)
        Matrix.rotateM(modelMat, 0, pose.palmPitch, 1f, 0f, 0f)
        Matrix.rotateM(modelMat, 0, pose.palmRoll, 0f, 0f, 1f)
        val handMat = modelMat.clone()

        val palmMesh = if (isRight) palmRightMesh else palmLeftMesh
        drawMesh(palmMesh, palette.skinBase, palette.skinShadow, palette.skinSubsurface, matType = 0)

        val mirror = if (isRight) 1f else -1f
        val fingerSpecs = listOf(
            // (baseX, baseY, spreadMult, l1, l2, l3, rBase)
            Triple(Vec3(-0.025f * mirror, 0.078f, 0f), -1.0f * mirror, floatArrayOf(0.030f, 0.022f, 0.017f, 0.0086f)),
            Triple(Vec3(-0.008f * mirror, 0.083f, 0f), -0.25f * mirror, floatArrayOf(0.034f, 0.025f, 0.018f, 0.0089f)),
            Triple(Vec3(0.010f * mirror, 0.080f, 0f), 0.35f * mirror, floatArrayOf(0.031f, 0.023f, 0.017f, 0.0084f)),
            Triple(Vec3(0.027f * mirror, 0.072f, 0f), 1.0f * mirror, floatArrayOf(0.024f, 0.018f, 0.015f, 0.0074f)),
        )

        val nailColor = Color(
            red = (palette.skinLight.red * 0.85f + 0.14f).coerceIn(0f, 1f),
            green = (palette.skinLight.green * 0.78f + 0.13f).coerceIn(0f, 1f),
            blue = (palette.skinLight.blue * 0.78f + 0.14f).coerceIn(0f, 1f),
        )

        for (i in 0 until 4) {
            val (base, spreadMult, dims) = fingerSpecs[i]
            val curl = pose.fingerCurls.getOrElse(i + 1) { 0.12f }.coerceIn(0f, 1f)
            val spreadDeg = spreadMult * pose.fingerSpread * 20f

            val a1 = curl * 84f
            val a2 = a1 + curl * 86f
            val a3 = a2 + curl * 52f

            val d1 = SignMath3D.rotateEuler(Vec3(0f, dims[0], 0f), a1, 0f, -spreadDeg)
            val d2 = SignMath3D.rotateEuler(Vec3(0f, dims[1], 0f), a2, 0f, -spreadDeg * 0.5f)
            val d3 = SignMath3D.rotateEuler(Vec3(0f, dims[2], 0f), a3, 0f, -spreadDeg * 0.2f)

            val p0 = base
            val p1 = base + d1
            val p2 = p1 + d2
            val p3 = p2 + d3

            val fMesh = HumanMeshBuilder.buildSkinnedTubeMesh(
                spinePoints = listOf(p0, Vec3.lerp(p0, p1, 0.5f), p1, p2, p3),
                radii = listOf(dims[3] * 1.05f, dims[3] * 0.96f, dims[3] * 0.92f, dims[3] * 0.82f, dims[3] * 0.70f),
                radialSlices = 10,
                capStart = true,
                capEnd = true,
            )
            System.arraycopy(handMat, 0, modelMat, 0, 16)
            drawMesh(fMesh, palette.skinBase, palette.skinShadow, palette.skinSubsurface, matType = 0)

            // Glossy curved fingernail seated on dorsal tip
            val tipCenter = Vec3.lerp(p2, p3, 0.58f)
            System.arraycopy(handMat, 0, modelMat, 0, 16)
            Matrix.translateM(modelMat, 0, tipCenter.x, tipCenter.y, tipCenter.z)
            Matrix.rotateM(modelMat, 0, -spreadDeg * 0.2f, 0f, 0f, 1f)
            Matrix.rotateM(modelMat, 0, a3, 1f, 0f, 0f)
            Matrix.translateM(modelMat, 0, 0f, 0f, -dims[3] * 0.62f)
            drawMesh(nailMesh, nailColor, palette.skinBase, Color.White, matType = 5)
        }

        // Anatomical Thumb radiating from thenar mound
        val thumbCurl = pose.fingerCurls.getOrElse(0) { 0.15f }.coerceIn(0f, 1f)
        val tb = Vec3(-0.026f * mirror, 0.028f, 0.010f)
        val td1 = SignMath3D.rotateEuler(Vec3(0f, 0.028f, 0f), thumbCurl * 48f, 0f, (42f - thumbCurl * 26f) * mirror)
        val td2 = SignMath3D.rotateEuler(Vec3(0f, 0.024f, 0f), thumbCurl * 74f, 0f, (26f - thumbCurl * 42f) * mirror)
        val tp1 = tb + td1
        val tp2 = tp1 + td2

        val thumbMesh = HumanMeshBuilder.buildSkinnedTubeMesh(
            spinePoints = listOf(tb, Vec3.lerp(tb, tp1, 0.5f), tp1, tp2),
            radii = listOf(0.0135f, 0.0115f, 0.0102f, 0.0086f),
            radialSlices = 10,
            capStart = true,
            capEnd = true,
        )
        System.arraycopy(handMat, 0, modelMat, 0, 16)
        drawMesh(thumbMesh, palette.skinBase, palette.skinShadow, palette.skinSubsurface, matType = 0)
    }

    private fun applyLightingMood(mood: LightingMood, palette: AvatarPalette) {
        when (mood) {
            LightingMood.STUDIO_SOFT -> {
                GLES20.glUniform3f(hKeyDir, 0.45f, 0.68f, 0.62f)
                GLES20.glUniform3f(hKeyCol, 1.18f, 1.12f, 1.04f)
                GLES20.glUniform3f(hFillDir, -0.65f, 0.25f, 0.52f)
                GLES20.glUniform3f(hFillCol, palette.rimGlow.red * 0.52f + 0.16f, palette.rimGlow.green * 0.52f + 0.18f, palette.rimGlow.blue * 0.55f + 0.22f)
                GLES20.glUniform3f(hRimDir, -0.58f, 0.45f, -0.72f)
                GLES20.glUniform3f(hRimCol, palette.rimGlow.red * 1.1f, palette.rimGlow.green * 1.1f, palette.rimGlow.blue * 1.1f)
                GLES20.glUniform3f(hAmbient, 0.18f, 0.21f, 0.25f)
            }
            LightingMood.DRAMATIC_RIM -> {
                GLES20.glUniform3f(hKeyDir, 0.72f, 0.55f, 0.35f)
                GLES20.glUniform3f(hKeyCol, 1.35f, 1.16f, 0.94f)
                GLES20.glUniform3f(hFillDir, -0.75f, 0.12f, 0.28f)
                GLES20.glUniform3f(hFillCol, 0.16f, 0.24f, 0.34f)
                GLES20.glUniform3f(hRimDir, -0.50f, 0.50f, -0.80f)
                GLES20.glUniform3f(hRimCol, palette.rimGlow.red * 1.55f, palette.rimGlow.green * 1.55f, palette.rimGlow.blue * 1.55f)
                GLES20.glUniform3f(hAmbient, 0.09f, 0.11f, 0.15f)
            }
            LightingMood.DAYLIGHT_CLEAN -> {
                GLES20.glUniform3f(hKeyDir, 0.28f, 0.78f, 0.65f)
                GLES20.glUniform3f(hKeyCol, 1.25f, 1.23f, 1.20f)
                GLES20.glUniform3f(hFillDir, -0.52f, 0.42f, 0.62f)
                GLES20.glUniform3f(hFillCol, 0.62f, 0.68f, 0.74f)
                GLES20.glUniform3f(hRimDir, -0.35f, 0.60f, -0.68f)
                GLES20.glUniform3f(hRimCol, 0.72f, 0.80f, 0.90f)
                GLES20.glUniform3f(hAmbient, 0.32f, 0.35f, 0.38f)
            }
        }
    }

    private fun drawMesh(
        mesh: GlMesh,
        base: Color,
        shadow: Color,
        sss: Color,
        matType: Int,
    ) {
        Matrix.multiplyMM(mvpMat, 0, vpMat, 0, modelMat, 0)
        GLES20.glUniformMatrix4fv(hMvp, 1, false, mvpMat, 0)
        GLES20.glUniformMatrix4fv(hModel, 1, false, modelMat, 0)
        GLES20.glUniform3f(hBaseColor, base.red, base.green, base.blue)
        GLES20.glUniform3f(hShadowColor, shadow.red, shadow.green, shadow.blue)
        GLES20.glUniform3f(hSssColor, sss.red, sss.green, sss.blue)
        GLES20.glUniform1i(hMatType, matType)

        mesh.vertexBuffer.position(0)
        GLES20.glEnableVertexAttribArray(hPos)
        GLES20.glVertexAttribPointer(hPos, 3, GLES20.GL_FLOAT, false, GlMesh.STRIDE_BYTES, mesh.vertexBuffer)

        mesh.vertexBuffer.position(3)
        GLES20.glEnableVertexAttribArray(hNorm)
        GLES20.glVertexAttribPointer(hNorm, 3, GLES20.GL_FLOAT, false, GlMesh.STRIDE_BYTES, mesh.vertexBuffer)

        mesh.vertexBuffer.position(6)
        GLES20.glEnableVertexAttribArray(hUv)
        GLES20.glVertexAttribPointer(hUv, 2, GLES20.GL_FLOAT, false, GlMesh.STRIDE_BYTES, mesh.vertexBuffer)

        mesh.vertexBuffer.position(8)
        GLES20.glEnableVertexAttribArray(hAo)
        GLES20.glVertexAttribPointer(hAo, 1, GLES20.GL_FLOAT, false, GlMesh.STRIDE_BYTES, mesh.vertexBuffer)

        mesh.indexBuffer.position(0)
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, mesh.indexCount, GLES20.GL_UNSIGNED_SHORT, mesh.indexBuffer)

        GLES20.glDisableVertexAttribArray(hPos)
        GLES20.glDisableVertexAttribArray(hNorm)
        GLES20.glDisableVertexAttribArray(hUv)
        GLES20.glDisableVertexAttribArray(hAo)
    }

    private fun drawBackdrop(palette: AvatarPalette, mood: LightingMood, elapsedSec: Float, pipelineId: Int) {
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glUseProgram(backdropProg)

        val brighten = if (mood == LightingMood.DAYLIGHT_CLEAN) 0.14f else 0f
        val top = Color(
            red = (palette.studioBgTop.red + brighten).coerceIn(0f, 1f),
            green = (palette.studioBgTop.green + brighten).coerceIn(0f, 1f),
            blue = (palette.studioBgTop.blue + brighten).coerceIn(0f, 1f),
        )
        val mid = Color(
            red = (palette.studioBgMid.red + brighten).coerceIn(0f, 1f),
            green = (palette.studioBgMid.green + brighten).coerceIn(0f, 1f),
            blue = (palette.studioBgMid.blue + brighten).coerceIn(0f, 1f),
        )
        val bot = Color(
            red = (palette.studioBgBottom.red + brighten).coerceIn(0f, 1f),
            green = (palette.studioBgBottom.green + brighten).coerceIn(0f, 1f),
            blue = (palette.studioBgBottom.blue + brighten).coerceIn(0f, 1f),
        )

        GLES20.glUniform3f(bTop, top.red, top.green, top.blue)
        GLES20.glUniform3f(bMid, mid.red, mid.green, mid.blue)
        GLES20.glUniform3f(bBot, bot.red, bot.green, bot.blue)
        GLES20.glUniform3f(bSpot, palette.rimGlow.red, palette.rimGlow.green, palette.rimGlow.blue)
        GLES20.glUniform3f(bAccent, palette.warmAccent.red, palette.warmAccent.green, palette.warmAccent.blue)
        GLES20.glUniform1f(bTime, elapsedSec)
        GLES20.glUniform1i(bRenderPipeline, pipelineId)

        quadBuffer.position(0)
        GLES20.glEnableVertexAttribArray(bPos)
        GLES20.glVertexAttribPointer(bPos, 2, GLES20.GL_FLOAT, false, 0, quadBuffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        GLES20.glDisableVertexAttribArray(bPos)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    }

    private fun drawStudioFloorRings(palette: AvatarPalette) {
        GLES20.glUseProgram(lineProg)
        GLES20.glUniformMatrix4fv(lMvp, 1, false, vpMat, 0)
        for (ringIdx in 0..1) {
            val rad = if (ringIdx == 0) 0.42f else 0.64f
            val segs = 48
            val arr = FloatArray((segs + 1) * 4)
            for (s in 0..segs) {
                val a = (s.toFloat() / segs) * 2f * PI.toFloat()
                arr[s * 4 + 0] = cos(a) * rad
                arr[s * 4 + 1] = -0.352f
                arr[s * 4 + 2] = sin(a) * rad
                arr[s * 4 + 3] = if (ringIdx == 0) 0.45f else 0.22f
            }
            drawLineStrip(arr, palette.rimGlow, opacity = 0.65f, lineWidth = if (ringIdx == 0) 2.5f else 1.5f)
        }
        GLES20.glUseProgram(humanProg)
    }

    private fun drawMotionTrail(
        sign: SignWord,
        progress: Float,
        isRight: Boolean,
        color: Color,
        intensity: Float = 0.85f,
    ) {
        val steps = 20
        val startP = (progress - 0.30f).coerceAtLeast(0f)
        if (progress - startP < 0.01f) return
        val arr = FloatArray((steps + 1) * 4)
        for (i in 0..steps) {
            val frac = i.toFloat() / steps
            val p = startP + (progress - startP) * frac
            val kf = SignMath3D.sampleKeyframes(sign.keyframes, p)
            val wrist = if (isRight) kf.rightHand.wrist else kf.leftHand.wrist
            val tip = wrist + Vec3(0f, 0.065f, 0.01f)
            arr[i * 4 + 0] = tip.x
            arr[i * 4 + 1] = tip.y
            arr[i * 4 + 2] = tip.z
            arr[i * 4 + 3] = frac * frac
        }
        GLES20.glUseProgram(lineProg)
        GLES20.glUniformMatrix4fv(lMvp, 1, false, vpMat, 0)
        drawLineStrip(arr, color, opacity = (0.85f * intensity).coerceIn(0.15f, 1.0f), lineWidth = 4.5f + intensity * 3.0f)
        drawLineStrip(arr, Color.White, opacity = (0.45f * intensity).coerceIn(0.1f, 0.8f), lineWidth = 1.6f + intensity * 1.1f)
    }

    private fun drawLineStrip(xyzAlpha: FloatArray, color: Color, opacity: Float, lineWidth: Float) {
        val fb = if (xyzAlpha.size <= lineBuffer.capacity()) {
            lineBuffer.clear()
            lineBuffer.put(xyzAlpha)
            lineBuffer.position(0)
            lineBuffer
        } else {
            ByteBuffer.allocateDirect(xyzAlpha.size * 4)
                .order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
                    put(xyzAlpha)
                    position(0)
                }
        }
        GLES20.glLineWidth(lineWidth)
        GLES20.glUniform3f(lColor, color.red, color.green, color.blue)
        GLES20.glUniform1f(lOpacity, opacity)

        fb.position(0)
        GLES20.glEnableVertexAttribArray(lPos)
        GLES20.glVertexAttribPointer(lPos, 3, GLES20.GL_FLOAT, false, 16, fb)

        fb.position(3)
        GLES20.glEnableVertexAttribArray(lAlpha)
        GLES20.glVertexAttribPointer(lAlpha, 1, GLES20.GL_FLOAT, false, 16, fb)

        GLES20.glDrawArrays(GLES20.GL_LINE_STRIP, 0, xyzAlpha.size / 4)
        GLES20.glDisableVertexAttribArray(lPos)
        GLES20.glDisableVertexAttribArray(lAlpha)
    }
}
