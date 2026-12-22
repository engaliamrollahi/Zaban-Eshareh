package com.example.engine3d

import android.opengl.GLSurfaceView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.engine3d.gl.SignGlRenderState
import com.example.engine3d.gl.SignGlRenderer
import com.example.model.AppSettings
import com.example.model.CameraPreset
import com.example.model.SignSource
import com.example.model.SignWord

@Composable
fun SignAvatar3DStage(
    activeSign: SignWord,
    progress: Float,
    settings: AppSettings,
    cameraPreset: CameraPreset,
    onResetCamera: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = remember(settings.outfitTheme, settings.skinTone, settings.hairColor, settings.eyeColor, settings.backdropStyle) {
        buildAvatarPalette(
            outfitTheme = settings.outfitTheme,
            skinTone = settings.skinTone,
            hairColor = settings.hairColor,
            eyeColor = settings.eyeColor,
            backdropStyle = settings.backdropStyle,
        )
    }

    val renderState = remember { SignGlRenderState() }
    val glRenderer = remember { SignGlRenderer(renderState) }

    // Synchronize Compose state directly to GL render thread
    SideEffect {
        renderState.activeSign = activeSign
        renderState.progress = progress
        renderState.settings = settings
        renderState.cameraPreset = cameraPreset
    }

    LaunchedEffect(cameraPreset) {
        renderState.dragYawOffset = 0f
        renderState.dragPitchOffset = 0f
        renderState.pinchZoomFactor = 1.0f
    }

    val sampledKeyframe = remember(activeSign, progress) {
        SignMath3D.sampleKeyframes(activeSign.keyframes, progress)
    }

    val glViewRef = remember { arrayOfNulls<GLSurfaceView>(1) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glViewRef[0]?.onResume()
                Lifecycle.Event.ON_PAUSE -> glViewRef[0]?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val stageDescription = stringResource(R.string.avatar_stage_cd)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(palette.studioBgTop)
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.rimGlow.copy(alpha = 0.45f),
                        palette.gridColor.copy(alpha = 0.28f),
                        palette.warmAccent.copy(alpha = 0.24f),
                    )
                ),
                shape = RoundedCornerShape(24.dp),
            )
            .semantics { contentDescription = stageDescription }
            .testTag("avatar_3d_stage"),
    ) {
        AndroidView(
            factory = { ctx ->
                GLSurfaceView(ctx).apply {
                    setEGLContextClientVersion(2)
                    setEGLConfigChooser(8, 8, 8, 8, 16, 0)
                    preserveEGLContextOnPause = true
                    setRenderer(glRenderer)
                    renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                    glViewRef[0] = this
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        // Transparent gesture overlay capturing 1-finger orbit, 2-finger pinch-zoom, double-tap reset
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        renderState.dragYawOffset = (renderState.dragYawOffset - pan.x * 0.30f).coerceIn(-120f, 120f)
                        renderState.dragPitchOffset = (renderState.dragPitchOffset + pan.y * 0.20f).coerceIn(-22f, 34f)
                        if (zoom != 1f) {
                            renderState.pinchZoomFactor = (renderState.pinchZoomFactor * zoom).coerceIn(0.72f, 2.2f)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            renderState.dragYawOffset = 0f
                            renderState.dragPitchOffset = 0f
                            renderState.pinchZoomFactor = 1.0f
                            onResetCamera()
                        }
                    )
                },
        )

        // Top Floating HUD Overlay
        AnimatedVisibility(
            visible = settings.showHudLabels,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = Color(0xFF06131C).copy(alpha = 0.72f),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.border(
                        width = 1.dp,
                        color = palette.rimGlow.copy(alpha = 0.40f),
                        shape = RoundedCornerShape(50.dp),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = when (activeSign.source) {
                                SignSource.AI_GENERATED -> Icons.Rounded.AutoAwesome
                                SignSource.FINGERSPELL -> Icons.Rounded.TouchApp
                                SignSource.DICTIONARY -> Icons.Rounded.MenuBook
                            },
                            contentDescription = null,
                            tint = when (activeSign.source) {
                                SignSource.AI_GENERATED -> palette.warmAccent
                                else -> palette.rimGlow
                            },
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (settings.mirrorMode) "${activeSign.word} • آینه‌ای" else activeSign.word,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                }

                IconButton(
                    onClick = {
                        renderState.dragYawOffset = 0f
                        renderState.dragPitchOffset = 0f
                        renderState.pinchZoomFactor = 1.0f
                        onResetCamera()
                    },
                    modifier = Modifier
                        .background(Color(0xFF06131C).copy(alpha = 0.68f), CircleShape)
                        .testTag("reset_camera_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cameraswitch,
                        contentDescription = stringResource(R.string.reset_camera_cd),
                        tint = palette.rimGlow,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        // Bottom Floating HUD Overlay
        AnimatedVisibility(
            visible = settings.showHudLabels,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = Color(0xFF06131C).copy(alpha = 0.66f),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(
                            text = sampledKeyframe.expression.labelFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.warmAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                    Surface(
                        color = Color(0xFF06131C).copy(alpha = 0.72f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.border(
                            width = 0.8.dp,
                            color = palette.rimGlow.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                        ),
                    ) {
                        Text(
                            text = settings.renderPipeline.shortBadgeFa,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.rimGlow,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        )
                    }
                }

                Surface(
                    color = Color(0xFF06131C).copy(alpha = 0.62f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Swipe,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "چرخش ۳۶۰° و زوم",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        }
    }
}
