package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BurstMode
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.SignRecognitionRecord
import com.example.data.TtsUiState
import com.example.data.VisionUiState
import com.example.model.AppSettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

private const val TAG = "CameraGalleryScreen"

@Composable
fun CameraGalleryScreen(
    initialMode: Int,
    settings: AppSettings,
    visionState: VisionUiState,
    previewFrames: List<Bitmap>,
    history: List<SignRecognitionRecord>,
    ttsState: TtsUiState,
    onBack: () -> Unit,
    onCaptureFrame: (Bitmap) -> Unit,
    onCaptureBurst: (List<Bitmap>) -> Unit,
    onPickGalleryUri: (Uri) -> Unit,
    onPlayIn3D: (String) -> Unit,
    onSpeakText: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onClearError: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedMode by remember(initialMode) { mutableIntStateOf(initialMode.coerceIn(0, 1)) }
    var useFrontCamera by remember(settings.cameraFrontDefault) { mutableStateOf(settings.cameraFrontDefault) }
    var autoScanEnabled by remember { mutableStateOf(false) }
    var isCapturingBurst by remember { mutableStateOf(false) }
    var captureErrorFa by remember { mutableStateOf<String?>(null) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            autoScanEnabled = false
        }
    }

    // Zero-permission Android Photo Picker launchers (Play Policy compliant!)
    val mixedMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedMode = 1
            onPickGalleryUri(uri)
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedMode = 1
            onPickGalleryUri(uri)
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedMode = 1
            onPickGalleryUri(uri)
        }
    }

    val imageCaptureRef = remember { arrayOfNulls<ImageCapture>(1) }
    val isBusy = visionState is VisionUiState.PreparingMedia ||
        visionState is VisionUiState.Analyzing ||
        isCapturingBurst

    // Hands-free continuous auto-scan loop when enabled on live camera mode
    LaunchedEffect(autoScanEnabled, selectedMode, hasCameraPermission, settings.cameraAutoScanIntervalSec) {
        if (!autoScanEnabled || selectedMode != 0 || !hasCameraPermission) return@LaunchedEffect
        val intervalMs = settings.cameraAutoScanIntervalSec.coerceIn(3, 10) * 1000L
        while (isActive && autoScanEnabled && selectedMode == 0) {
            val capture = imageCaptureRef[0]
            if (capture != null &&
                visionState !is VisionUiState.Analyzing &&
                visionState !is VisionUiState.PreparingMedia &&
                !isCapturingBurst
            ) {
                val bmp = captureBitmapOnce(context, capture, useFrontCamera)
                if (bmp != null) {
                    captureErrorFa = null
                    onCaptureFrame(bmp)
                }
            }
            delay(intervalMs)
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("camera_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "بازگشت",
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "دوربین و گالری هوشمند",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = "تشخیص چهره، دست‌ها و حرکات بدن و ترجمه به فارسی",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Mode switcher chips (Live Camera / Gallery)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = selectedMode == 0,
                        onClick = { selectedMode = 0 },
                        leadingIcon = { Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        label = { Text("دوربین زنده") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.weight(1f).testTag("vision_mode_camera"),
                    )
                    FilterChip(
                        selected = selectedMode == 1,
                        onClick = {
                            autoScanEnabled = false
                            selectedMode = 1
                        },
                        leadingIcon = { Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        label = { Text("گالری عکس و فیلم") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondary,
                        ),
                        modifier = Modifier.weight(1f).testTag("vision_mode_gallery"),
                    )
                }
            }

            // Live Camera Viewport OR Gallery Picker Panel
            item {
                if (selectedMode == 0) {
                    LiveCameraCard(
                        hasPermission = hasCameraPermission,
                        useFrontCamera = useFrontCamera,
                        autoScanEnabled = autoScanEnabled,
                        autoIntervalSec = settings.cameraAutoScanIntervalSec,
                        isBusy = isBusy,
                        isCapturingBurst = isCapturingBurst,
                        onRequestPermission = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                        onToggleCamera = { useFrontCamera = !useFrontCamera },
                        onToggleAutoScan = { autoScanEnabled = it },
                        onCaptureReady = { imageCaptureRef[0] = it },
                        onCaptureSingle = {
                            val capture = imageCaptureRef[0] ?: return@LiveCameraCard
                            scope.launch {
                                captureErrorFa = null
                                val bmp = captureBitmapOnce(context, capture, useFrontCamera)
                                if (bmp != null) {
                                    onCaptureFrame(bmp)
                                } else {
                                    captureErrorFa = "ثبت عکس از دوربین ناموفق بود. لطفاً دوباره تلاش کنید."
                                }
                            }
                        },
                        onCaptureBurst = {
                            val capture = imageCaptureRef[0] ?: return@LiveCameraCard
                            scope.launch {
                                captureErrorFa = null
                                isCapturingBurst = true
                                val frames = mutableListOf<Bitmap>()
                                for (i in 0 until 3) {
                                    val bmp = captureBitmapOnce(context, capture, useFrontCamera)
                                    if (bmp != null) frames.add(bmp)
                                    if (i < 2) delay(450L)
                                }
                                isCapturingBurst = false
                                if (frames.isNotEmpty()) {
                                    onCaptureBurst(frames)
                                } else {
                                    captureErrorFa = "ثبت دنباله حرکات از دوربین ناموفق بود."
                                }
                            }
                        },
                    )
                } else {
                    GalleryPickerCard(
                        videoMaxKeyframes = settings.videoMaxKeyframes,
                        isBusy = isBusy,
                        onPickPhoto = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        onPickVideo = {
                            videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                        },
                        onPickAny = {
                            mixedMediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                        },
                    )
                }
            }

            // Preview strip of last analyzed photo / video keyframes
            if (previewFrames.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (previewFrames.size > 1) {
                                "فریم‌های استخراج‌شده برای تحلیل (${previewFrames.size} فریم)"
                            } else {
                                "تصویر ارسال‌شده برای تحلیل"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            previewFrames.forEachIndexed { idx, bmp ->
                                Box(
                                    modifier = Modifier
                                        .size(width = 104.dp, height = 104.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
                                ) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "فریم ${idx + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp),
                                    ) {
                                        Text(
                                            text = "${idx + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Capture / Analysis Status Banner
            if (captureErrorFa != null) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Text(captureErrorFa.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }
            }

            item {
                when (visionState) {
                    is VisionUiState.PreparingMedia -> {
                        LoadingStatusCard(visionState.labelFa)
                    }
                    is VisionUiState.Analyzing -> {
                        LoadingStatusCard(
                            "در حال تحلیل چهره، دست‌ها و بدن (${visionState.framesCount} فریم از ${visionState.source.labelFa})..."
                        )
                    }
                    is VisionUiState.Error -> {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Text(
                                    text = visionState.messageFa,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedButton(onClick = onClearError) { Text("باشه") }
                            }
                        }
                    }
                    is VisionUiState.Success -> {
                        RecognitionResultCard(
                            record = visionState.result,
                            ttsState = ttsState,
                            onPlayIn3D = { onPlayIn3D(visionState.result.recognizedText) },
                            onSpeak = { onSpeakText(visionState.result.recognizedText) },
                            onStopSpeaking = onStopSpeaking,
                        )
                    }
                    VisionUiState.Idle -> Unit
                }
            }

            // Session History
            if (history.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Text(
                                text = "تاریخچه تشخیص‌های این نشست",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                        IconButton(onClick = onClearHistory) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "پاک کردن تاریخچه")
                        }
                    }
                }
                items(history, key = { it.id }) { item ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.recognizedText,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${item.source.labelFa} • ${item.framesAnalyzed} فریم • اطمینان ${item.confidenceLevelFa}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { onSpeakText(item.recognizedText) }) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = "خواندن صوتی", tint = MaterialTheme.colorScheme.secondary)
                            }
                            IconButton(onClick = { onPlayIn3D(item.recognizedText) }) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "پخش سه‌بعدی", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun LiveCameraCard(
    hasPermission: Boolean,
    useFrontCamera: Boolean,
    autoScanEnabled: Boolean,
    autoIntervalSec: Int,
    isBusy: Boolean,
    isCapturingBurst: Boolean,
    onRequestPermission: () -> Unit,
    onToggleCamera: () -> Unit,
    onToggleAutoScan: (Boolean) -> Unit,
    onCaptureReady: (ImageCapture?) -> Unit,
    onCaptureSingle: () -> Unit,
    onCaptureBurst: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
    ) {
        if (!hasPermission) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(64.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                    }
                }
                Text(
                    text = "دسترسی دوربین لازم است",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "برای تشخیص چهره، دست‌ها و حرکات بدن به‌صورت زنده، اجازه استفاده از دوربین را بدهید. همچنین بدون مجوز دوربین می‌توانید از تب «گالری عکس و فیلم» استفاده کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = onRequestPermission,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("request_camera_permission_button"),
                ) {
                    Text("اجازه دسترسی به دوربین")
                }
            }
        } else {
            val context = LocalContext.current
            val lifecycleOwner = LocalLifecycleOwner.current
            val previewView = remember {
                PreviewView(context).apply {
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
            }

            DisposableEffect(lifecycleOwner, useFrontCamera) {
                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                val executor = ContextCompat.getMainExecutor(context)
                var boundProvider: ProcessCameraProvider? = null
                var disposed = false
                cameraProviderFuture.addListener({
                    if (disposed) return@addListener
                    runCatching {
                        val provider = cameraProviderFuture.get()
                        if (disposed) return@runCatching
                        boundProvider = provider
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        val imageCapture = ImageCapture.Builder()
                            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                            .build()
                        val selector = if (useFrontCamera) {
                            CameraSelector.DEFAULT_FRONT_CAMERA
                        } else {
                            CameraSelector.DEFAULT_BACK_CAMERA
                        }
                        provider.unbindAll()
                        provider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
                        onCaptureReady(imageCapture)
                    }.onFailure {
                        Log.e(TAG, "CameraX bind failed", it)
                        if (!disposed) onCaptureReady(null)
                    }
                }, executor)
                onDispose {
                    disposed = true
                    runCatching { boundProvider?.unbindAll() }
                    onCaptureReady(null)
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                        .background(Color.Black),
                ) {
                    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

                    // Subtle framing hint for face + hands + upper body
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                            .border(1.5.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                    )

                    Surface(
                        color = Color.Black.copy(alpha = 0.58f),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
                    ) {
                        Text(
                            text = if (isCapturingBurst) "در حال ثبت ۳ فریم حرکت..." else "سر، دست‌ها و بالاتنه در کادر باشند",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }

                    IconButton(
                        onClick = onToggleCamera,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.58f), CircleShape)
                            .testTag("switch_camera_button"),
                    ) {
                        Icon(Icons.Rounded.Cameraswitch, contentDescription = "تغییر دوربین جلو/عقب", tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onCaptureSingle,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("capture_single_sign_button"),
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تشخیص لحظه‌ای")
                        }
                        OutlinedButton(
                            onClick = onCaptureBurst,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("capture_burst_sign_button"),
                        ) {
                            Icon(Icons.Rounded.BurstMode, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("حرکت ۳ فریم")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("اسکن خودکار پیوسته (هر $autoIntervalSec ثانیه)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "پس از پایان هر تحلیل، فریم جدید به‌طور خودکار بررسی می‌شود",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = autoScanEnabled,
                            onCheckedChange = onToggleAutoScan,
                            modifier = Modifier.testTag("camera_auto_scan_switch"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GalleryPickerCard(
    videoMaxKeyframes: Int,
    isBusy: Boolean,
    onPickPhoto: () -> Unit,
    onPickVideo: () -> Unit,
    onPickAny: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("ترجمه کامل عکس و ویدیو از گالری", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = "بدون نیاز به مجوز حافظه (Android Photo Picker)؛ برای ویدیوها $videoMaxKeyframes فریم کلیدی از ابتدا تا انتها استخراج و تحلیل می‌شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Button(
                onClick = onPickAny,
                enabled = !isBusy,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_gallery_any_button"),
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("انتخاب عکس یا ویدیو از گالری")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onPickVideo,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("pick_gallery_video_button"),
                ) {
                    Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("فقط ویدیو")
                }
                OutlinedButton(
                    onClick = onPickPhoto,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("pick_gallery_photo_button"),
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("فقط عکس")
                }
            }
        }
    }
}

@Composable
private fun LoadingStatusCard(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
            Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}

@Composable
private fun RecognitionResultCard(
    record: SignRecognitionRecord,
    ttsState: TtsUiState,
    onPlayIn3D: () -> Unit,
    onSpeak: () -> Unit,
    onStopSpeaking: () -> Unit,
) {
    val isSpeaking = ttsState is TtsUiState.Speaking || ttsState is TtsUiState.Synthesizing

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (record.isSignDetected) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth().testTag("vision_result_card"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        imageVector = if (record.isSignDetected) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = if (record.isSignDetected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "${record.source.labelFa} • ${record.framesAnalyzed} فریم",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50.dp),
                ) {
                    Text(
                        text = "اطمینان ${record.confidenceLevelFa} (${record.confidencePercent}٪)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            Text(
                text = record.recognizedText,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (record.glossSequence.isNotBlank() && record.glossSequence != record.recognizedText) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "توالی اشاره‌ها: ${record.glossSequence}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            VisionCueRow(Icons.Rounded.Face, "چهره و حالت صورت", record.facialExpressionFa)
            VisionCueRow(Icons.Rounded.PanTool, "فرم و حرکت دست‌ها", record.handGestureFa)
            VisionCueRow(Icons.Rounded.AccessibilityNew, "وضعیت بدن و مسیر", record.bodyMotionFa)

            AnimatedVisibility(visible = record.explanationFa.isNotBlank()) {
                Text(
                    text = record.explanationFa,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onPlayIn3D,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("vision_play_3d_button"),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("پخش سه‌بعدی")
                }
                OutlinedButton(
                    onClick = if (isSpeaking) onStopSpeaking else onSpeak,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("vision_speak_button"),
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isSpeaking) "توقف صدا" else "خواندن صوتی")
                }
            }
        }
    }
}

@Composable
private fun VisionCueRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.size(34.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private suspend fun captureBitmapOnce(
    context: android.content.Context,
    imageCapture: ImageCapture,
    mirrorForFront: Boolean,
): Bitmap? = suspendCancellableCoroutine { cont ->
    val executor = ContextCompat.getMainExecutor(context)
    imageCapture.takePicture(
        executor,
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val bmp = runCatching {
                    val raw = image.toBitmap()
                    val rotation = image.imageInfo.rotationDegrees.toFloat()
                    if (rotation == 0f && !mirrorForFront) {
                        raw
                    } else {
                        val matrix = Matrix().apply {
                            if (rotation != 0f) postRotate(rotation)
                            if (mirrorForFront) postScale(-1f, 1f)
                        }
                        Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
                    }
                }.onFailure {
                    Log.e(TAG, "Failed to convert ImageProxy to Bitmap", it)
                }.getOrNull()
                image.close()
                if (cont.isActive) cont.resume(bmp)
            }

            override fun onError(exception: ImageCaptureException) {
                Log.e(TAG, "ImageCapture failed", exception)
                if (cont.isActive) cont.resume(null)
            }
        },
    )
}
