package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "SignVisionRecognizer"
private const val PRIMARY_TIMEOUT_MS = 28_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_IMAGE_EDGE = 1024
private const val MAX_VIDEO_FRAME_EDGE = 768

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class VisionMediaSource(val labelFa: String) {
    LIVE_CAMERA("دوربین زنده"),
    LIVE_BURST("دنباله حرکات دوربین"),
    GALLERY_PHOTO("عکس گالری"),
    GALLERY_VIDEO("ویدیوی گالری"),
}

data class SignRecognitionRecord(
    val id: String = UUID.randomUUID().toString(),
    val recognizedText: String,
    val glossSequence: String,
    val confidenceLevelFa: String,
    val confidencePercent: Int,
    val facialExpressionFa: String,
    val handGestureFa: String,
    val bodyMotionFa: String,
    val explanationFa: String,
    val source: VisionMediaSource,
    val framesAnalyzed: Int,
    val isSignDetected: Boolean,
    val timestampMs: Long = System.currentTimeMillis(),
)

sealed interface VisionUiState {
    data object Idle : VisionUiState
    data class PreparingMedia(val labelFa: String) : VisionUiState
    data class Analyzing(val source: VisionMediaSource, val framesCount: Int) : VisionUiState
    data class Success(val result: SignRecognitionRecord) : VisionUiState
    data class Error(val messageFa: String) : VisionUiState
}

/**
 * Multimodal Persian Sign Language (زبان اشاره ایرانی - زاا) vision recognizer powered by
 * Firebase AI Logic (`gemini-4-hydrogen` with automatic failover to `gemini-3.5-flash-lite`).
 *
 * Inspects face/non-manual signals, handshapes/orientation, and body posture/movement across
 * live camera snapshots, camera motion bursts, gallery photos, and evenly sampled video frames.
 */
class SignVisionRecognizer(private val context: Context) {

    private val recognitionSchema = Schema.obj(
        properties = mapOf(
            "isSignDetected" to Schema.boolean(
                description = "True if at least one person performing a recognizable hand sign, gesture, or meaningful facial expression is visible."
            ),
            "recognizedText" to Schema.string(
                description = "Natural Persian word or full sentence that the signer is expressing. If no sign is clear, briefly describe what is seen in Persian."
            ),
            "glossSequence" to Schema.string(
                description = "Detected Persian Sign Language gloss tokens separated by « • »."
            ),
            "confidenceLevelFa" to Schema.enumeration(
                values = listOf("بالا", "متوسط", "کم"),
                description = "Overall recognition confidence level in Persian.",
            ),
            "confidencePercent" to Schema.integer(
                description = "Estimated confidence integer from 0 to 100."
            ),
            "facialExpressionFa" to Schema.string(
                description = "Persian analysis of facial cues / non-manual signals: eyebrows, eyes, mouth/lip shape, smile or tension."
            ),
            "handGestureFa" to Schema.string(
                description = "Persian analysis of handshape, fingers, palm orientation, and location relative to head/chest."
            ),
            "bodyMotionFa" to Schema.string(
                description = "Persian analysis of head tilt, torso lean, shoulders, and motion trajectory across the provided frame(s)."
            ),
            "explanationFa" to Schema.string(
                description = "Concise Persian explanation connecting the observed cues to the translated meaning, plus a helpful note if the angle/lighting could be improved."
            ),
        ),
    )

    private val systemInstruction = content {
        text(
            """
            You are an expert Persian Sign Language (زبان اشاره ایرانی - زاا) visual interpreter and multimodal linguist.
            Analyze the provided image(s) or chronological video keyframes carefully across ALL THREE channels:
            1. Facial expression & non-manual signals (eyebrows raised=question, frown=negation/serious, smile=warm/thanks/greeting, lip posture).
            2. Handshape, finger configuration, palm orientation, and exact spatial location relative to forehead, chin, cheek, shoulder, and chest.
            3. Body posture, torso lean, head nod/turn, and movement progression across frames (if multiple frames are supplied).

            Important honesty & safety rules:
            - Always respond in clear, respectful, natural Persian.
            - NEVER invent a confident translation if hands/face are missing, blurred, cut off, or ambiguous; set isSignDetected=false or confidenceLevelFa="کم" and clearly explain what needs adjustment (framing, lighting, or showing both hands).
            - When multiple frames are given, treat them in exact chronological order from start to end of the signed word or sentence.
            - Output strictly the requested JSON schema fields.
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = recognitionSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemInstruction,
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemInstruction,
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary vision model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary vision model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun recognizeFrames(
        frames: List<Bitmap>,
        source: VisionMediaSource,
    ): Result<SignRecognitionRecord> {
        if (frames.isEmpty()) {
            return Result.failure(IllegalArgumentException("تصویر یا فریمی برای تحلیل یافت نشد."))
        }

        val scaledFrames = withContext(Dispatchers.Default) {
            frames.map { bmp -> downscaleBitmap(bmp, if (frames.size > 1) MAX_VIDEO_FRAME_EDGE else MAX_IMAGE_EDGE) }
        }

        val introPrompt = when (source) {
            VisionMediaSource.LIVE_CAMERA ->
                "این عکس زنده از دوربین گرفته شده است. چهره، حالت دست‌ها و موقعیت بدن را تحلیل کن و کلمه یا جمله زبان اشاره ایرانی را تشخیص بده."
            VisionMediaSource.LIVE_BURST ->
                "این ${scaledFrames.size} فریم متوالی از دوربین زنده (به ترتیب زمانی) هستند. تغییر حالت چهره، حرکت دست‌ها و وضعیت بدن را بین فریم‌ها بررسی کن و کلمه یا جمله کامل را ترجمه کن."
            VisionMediaSource.GALLERY_PHOTO ->
                "این عکس از گالری انتخاب شده است. حالت چهره، فرم دست‌ها و وضعیت بدن را دقیق بررسی کن و پیام یا اشاره فرد را به فارسی ترجمه کن."
            VisionMediaSource.GALLERY_VIDEO ->
                "این ${scaledFrames.size} فریم کلیدی به ترتیب زمانی از ابتدای ویدیو تا انتهای آن استخراج شده‌اند. کل دنباله حرکات دست، حالات چهره و وضعیت بدن را تحلیل کن و کلمه یا جمله کامل گوینده را به فارسی ترجمه کن."
        }

        val promptContent = content {
            text(introPrompt)
            scaledFrames.forEachIndexed { idx, frame ->
                if (scaledFrames.size > 1) {
                    text("فریم ${idx + 1} از ${scaledFrames.size}:")
                }
                image(frame)
            }
            text("تمام جزئیات چهره، دست‌ها و بدن را فقط مطابق ساختار JSON درخواست‌شده به فارسی برگردان.")
        }

        return try {
            val rawJson = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(promptContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }

            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("پاسخی از سرویس تشخیص تصویری دریافت نشد."))
            }

            val record = parseRecognitionJson(rawJson, source, scaledFrames.size)
            Result.success(record)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Vision recognition timed out", e)
            Result.failure(IllegalStateException("زمان تحلیل تصویر یا ویدیو به پایان رسید. اتصال اینترنت را بررسی کرده و دوباره تلاش کنید."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Vision recognition failed", e)
            val detail = e.localizedMessage?.takeIf { it.isNotBlank() }
            Result.failure(
                IllegalStateException(
                    if (detail != null) "خطا در تشخیص تصویری: $detail"
                    else "امکان تحلیل تصویر یا ویدیو در حال حاضر وجود ندارد."
                )
            )
        }
    }

    /**
     * Loads a gallery photo URI cleanly using the zero-permission Android Photo Picker URI.
     */
    suspend fun decodePhotoFromUri(uri: Uri): Bitmap = withContext(Dispatchers.IO) {
        val rawBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val src = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
                val maxDim = maxOf(info.size.width, info.size.height)
                if (maxDim > MAX_IMAGE_EDGE) {
                    val ratio = MAX_IMAGE_EDGE.toFloat() / maxDim.toFloat()
                    decoder.setTargetSize(
                        (info.size.width * ratio).toInt().coerceAtLeast(1),
                        (info.size.height * ratio).toInt().coerceAtLeast(1),
                    )
                }
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: throw IllegalStateException("فایل عکس قابل خواندن نیست.")
        }
        downscaleBitmap(rawBitmap, MAX_IMAGE_EDGE)
    }

    /**
     * Extracts up to [maxFrames] evenly spaced chronological keyframes from a gallery video URI.
     */
    suspend fun extractVideoKeyframes(uri: Uri, maxFrames: Int): List<Bitmap> = withContext(Dispatchers.IO) {
        val count = maxFrames.coerceIn(3, 8)
        val retriever = MediaMetadataRetriever()
        val frames = mutableListOf<Bitmap>()
        try {
            retriever.setDataSource(context, uri)
            val durationMs = retriever
                .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?.coerceAtLeast(0L) ?: 0L

            if (durationMs <= 400L) {
                retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.let {
                    frames.add(downscaleBitmap(it, MAX_VIDEO_FRAME_EDGE))
                }
            } else {
                val startUs = (durationMs * 80L).coerceAtMost(durationMs * 1000L / 6L)
                val endUs = (durationMs * 920L).coerceAtLeast(startUs)
                val spanUs = (endUs - startUs).coerceAtLeast(1L)
                for (i in 0 until count) {
                    val fraction = if (count == 1) 0.5 else i.toDouble() / (count - 1).toDouble()
                    val timeUs = startUs + (spanUs * fraction).toLong()
                    val bmp = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                        ?: retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST)
                    if (bmp != null) {
                        frames.add(downscaleBitmap(bmp, MAX_VIDEO_FRAME_EDGE))
                    }
                }
            }
        } finally {
            runCatching { retriever.release() }
        }
        frames
    }

    /**
     * Checks MIME type cleanly via ContentResolver for mixed ImageAndVideo photo picker results.
     */
    fun isVideoUri(uri: Uri): Boolean {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
        return mime.startsWith("video/", ignoreCase = true)
    }

    private fun parseRecognitionJson(
        jsonText: String,
        source: VisionMediaSource,
        framesCount: Int,
    ): SignRecognitionRecord {
        val root = JSONObject(jsonText)
        val detected = root.optBoolean("isSignDetected", false)
        val text = root.optString("recognizedText", "").ifBlank {
            if (detected) "اشاره شناسایی شد اما متن واضح نبود." else "اشاره واضحی در تصویر دیده نشد."
        }
        val gloss = root.optString("glossSequence", text)
        val confLevel = root.optString("confidenceLevelFa", "متوسط")
        val confPct = root.optInt("confidencePercent", 50).coerceIn(0, 100)
        return SignRecognitionRecord(
            recognizedText = text,
            glossSequence = gloss,
            confidenceLevelFa = confLevel,
            confidencePercent = confPct,
            facialExpressionFa = root.optString("facialExpressionFa", "حالت چهره مشخصی قابل خواندن نبود."),
            handGestureFa = root.optString("handGestureFa", "فرم دست‌ها واضح ثبت نشده است."),
            bodyMotionFa = root.optString("bodyMotionFa", "وضعیت بدن یا حرکت قابل تشخیص نبود."),
            explanationFa = root.optString("explanationFa", ""),
            source = source,
            framesAnalyzed = framesCount,
            isSignDetected = detected,
        )
    }

    private fun downscaleBitmap(source: Bitmap, maxEdge: Int): Bitmap {
        val w = source.width
        val h = source.height
        val longest = maxOf(w, h)
        if (longest <= maxEdge) {
            return if (source.config == Bitmap.Config.ARGB_8888) source
            else source.copy(Bitmap.Config.ARGB_8888, false)
        }
        val scale = maxEdge.toFloat() / longest.toFloat()
        val matrix = Matrix().apply { postScale(scale, scale) }
        return Bitmap.createBitmap(source, 0, 0, w, h, matrix, true)
    }
}
