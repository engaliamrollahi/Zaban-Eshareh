package com.example.data

import android.util.Log
import com.example.model.FacialExpression
import com.example.model.HandPose
import com.example.model.SignKeyframe
import com.example.model.SignSequence
import com.example.model.SignSource
import com.example.model.SignWord
import com.example.model.Vec3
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
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "SignAiTranslator"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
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

sealed interface AiTranslationResult {
    data class Success(val sequence: SignSequence) : AiTranslationResult
    data class Error(val messageFa: String) : AiTranslationResult
}

class SignAiTranslator {

    private val handPoseSchema = Schema.obj(
        properties = mapOf(
            "x" to Schema.double(description = "Wrist X coordinate in meters, range -0.35 to 0.35. Right hand usually positive."),
            "y" to Schema.double(description = "Wrist Y coordinate relative to chest, range -0.18 to 0.50 (chin ~ 0.30, forehead ~ 0.45, chest ~ 0.14)."),
            "z" to Schema.double(description = "Wrist Z forward toward camera, range 0.10 to 0.38."),
            "pitch" to Schema.double(description = "Palm pitch degrees (-85 to 85)."),
            "yaw" to Schema.double(description = "Palm yaw degrees (-85 to 85)."),
            "roll" to Schema.double(description = "Palm roll degrees (-180 to 180)."),
            "curls" to Schema.array(
                items = Schema.double(),
                description = "Exactly 5 floats [thumb, index, middle, ring, pinky] from 0.0 (open) to 1.0 (closed fist).",
            ),
            "spread" to Schema.double(description = "Finger spread 0.0 (together) to 1.0 (wide)."),
        ),
    )

    private val keyframeSchema = Schema.obj(
        properties = mapOf(
            "progress" to Schema.double(description = "Normalized time from 0.0 to 1.0."),
            "rightHand" to handPoseSchema,
            "leftHand" to handPoseSchema,
            "headPitch" to Schema.double(description = "Head nod degrees (-18 to 18)."),
            "headYaw" to Schema.double(description = "Head turn degrees (-22 to 22)."),
            "headRoll" to Schema.double(description = "Head tilt degrees (-18 to 18)."),
            "expression" to Schema.enumeration(
                values = FacialExpression.entries.map { it.name },
                description = "Facial expression / non-manual marker.",
            ),
        ),
    )

    private val signWordSchema = Schema.obj(
        properties = mapOf(
            "word" to Schema.string(description = "Persian gloss word or short phrase."),
            "category" to Schema.string(description = "Short Persian category label."),
            "handshapeDesc" to Schema.string(description = "Clear Persian description of the handshape."),
            "locationDesc" to Schema.string(description = "Clear Persian description of where near the body the sign happens."),
            "movementDesc" to Schema.string(description = "Clear Persian description of the movement."),
            "expressionDesc" to Schema.string(description = "Clear Persian description of facial expression / non-manual signal."),
            "tip" to Schema.string(description = "Helpful short Persian learning tip."),
            "durationMs" to Schema.integer(description = "Duration in milliseconds (1300 to 2500)."),
            "trailRight" to Schema.boolean(description = "True if right hand moves prominently."),
            "trailLeft" to Schema.boolean(description = "True if left hand moves prominently."),
            "keyframes" to Schema.array(
                items = keyframeSchema,
                description = "3 to 4 sequential 3D keyframes from progress 0.0 to 1.0.",
            ),
        ),
    )

    private val sequenceSchema = Schema.obj(
        properties = mapOf(
            "glossSummary" to Schema.string(description = "Persian Sign Language gloss order separated by « • »."),
            "explanationFa" to Schema.string(description = "Short Persian explanation of how the phrase is structured in Persian Sign Language (زبان اشاره ایرانی)."),
            "signs" to Schema.array(
                items = signWordSchema,
                description = "1 to 5 sequential signs representing the input Persian word or sentence.",
            ),
        ),
    )

    private val systemInstruction = content {
        text(
            """
            You are an expert Persian Sign Language (زبان اشاره ایرانی - زاا) linguist and 3D skeletal choreographer.
            Convert the user's Persian word or sentence into realistic, respectful, culturally appropriate Persian Sign Language glosses with 3D body-space keyframes for an animated upper-body signer facing the camera.

            Coordinate system (meters):
            - X: +0.0..+0.35 is right side of screen (signer's right hand), -0.35..0.0 is left side.
            - Y: 0.0 is mid-torso, 0.14 is chest center, 0.30 is chin/mouth, 0.44 is forehead, -0.22 is resting lap.
            - Z: 0.12 is near body, 0.25 is neutral signing space, 0.36 is extended toward viewer.
            - Curls: exactly 5 floats [thumb, index, middle, ring, pinky] in [0.0, 1.0].

            Rules:
            - Always keep ALL text fields in clear, natural, beginner-friendly Persian.
            - Keep each sign's keyframes between 3 and 4 poses, starting at progress 0.0 and ending at 1.0.
            - Ensure movements are anatomically comfortable and avoid clipping behind the body (z >= 0.12).
            - Keep single-handed signs with leftHand near resting pose (-0.23, -0.20, 0.12).
            - Use authentic facial expressions (QUESTION for questions, SMILE/WARM for greetings/thanks, SERIOUS for negation/warnings, SAD for apologies/sorrow).
            - Note clearly if a word is best represented as a conceptual gesture or combination of signs.
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = sequenceSchema
        maxOutputTokens = 8192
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

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun translateTo3DSigns(persianText: String): AiTranslationResult {
        val cleanInput = persianText.trim()
        if (cleanInput.isEmpty()) {
            return AiTranslationResult.Error("لطفاً یک کلمه یا جمله فارسی وارد کنید.")
        }

        val prompt = """
            عبارت فارسی زیر را به توالی حرکات سه‌بعدی زبان اشاره ایرانی (زاا) تبدیل کن و مختصات مچ، زاویه کف دست، میزان خمیدگی ۵ انگشت، حرکت سر و حالت چهره را دقیق برگردان:
            «$cleanInput»
        """.trimIndent()

        return try {
            val rawJson = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }

            if (rawJson.isBlank()) {
                return AiTranslationResult.Error("پاسخی از سرویس ترجمه هوشمند دریافت نشد. لطفاً دوباره تلاش کنید.")
            }

            val sequence = parseSequenceJson(cleanInput, rawJson)
            if (sequence.signs.isEmpty()) {
                AiTranslationResult.Error("توالی حرکتی معتبری برای این عبارت تولید نشد.")
            } else {
                AiTranslationResult.Success(sequence)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI translation timed out after fallback", e)
            AiTranslationResult.Error("زمان پاسخ‌گویی به پایان رسید. اتصال اینترنت را بررسی کرده و دوباره تلاش کنید.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI sign translation failed", e)
            val detail = e.localizedMessage?.takeIf { it.isNotBlank() }
            AiTranslationResult.Error(
                if (detail != null) "خطا در ترجمه هوشمند: $detail"
                else "امکان اتصال به سرویس ترجمه هوشمند در حال حاضر وجود ندارد."
            )
        }
    }

    private fun parseSequenceJson(originalText: String, jsonText: String): SignSequence {
        val root = JSONObject(jsonText)
        val glossSummary = root.optString("glossSummary", originalText)
        val explanationFa = root.optString("explanationFa", "حرکت‌های این عبارت به ترتیب معنایی در زبان اشاره ایرانی اجرا می‌شوند.")
        val signsArr = root.optJSONArray("signs") ?: JSONArray()

        val parsedSigns = mutableListOf<SignWord>()
        for (i in 0 until signsArr.length()) {
            val sObj = signsArr.getJSONObject(i)
            val word = sObj.optString("word", "").ifBlank { continue }
            val kfsArr = sObj.optJSONArray("keyframes") ?: JSONArray()
            val keyframes = mutableListOf<SignKeyframe>()
            for (k in 0 until kfsArr.length()) {
                val kObj = kfsArr.getJSONObject(k)
                val progress = kObj.optDouble("progress", k.toDouble() / maxOf(1, kfsArr.length() - 1))
                    .toFloat().coerceIn(0f, 1f)
                val rh = parseHandPose(kObj.optJSONObject("rightHand"), isRight = true)
                val lh = parseHandPose(kObj.optJSONObject("leftHand"), isRight = false)
                val exprName = kObj.optString("expression", "NEUTRAL")
                val expr = FacialExpression.entries.firstOrNull { it.name == exprName }
                    ?: FacialExpression.NEUTRAL

                keyframes.add(
                    SignKeyframe(
                        progress = progress,
                        rightHand = rh,
                        leftHand = lh,
                        headPitch = kObj.optDouble("headPitch", 0.0).toFloat().coerceIn(-20f, 20f),
                        headYaw = kObj.optDouble("headYaw", 0.0).toFloat().coerceIn(-24f, 24f),
                        headRoll = kObj.optDouble("headRoll", 0.0).toFloat().coerceIn(-20f, 20f),
                        expression = expr,
                    )
                )
            }

            if (keyframes.size >= 2) {
                parsedSigns.add(
                    SignWord(
                        id = "ai_${originalText.hashCode()}_$i",
                        word = word,
                        category = sObj.optString("category", "ترجمه هوشمند"),
                        handshapeDesc = sObj.optString("handshapeDesc", "شکل دست متناسب با مفهوم واژه"),
                        locationDesc = sObj.optString("locationDesc", "روبه‌روی سینه در فضای استاندارد اشاره"),
                        movementDesc = sObj.optString("movementDesc", "حرکت نرم و پیوسته دست‌ها"),
                        expressionDesc = sObj.optString("expressionDesc", "حالت چهره هماهنگ با معنای جمله"),
                        tip = sObj.optString("tip", "این حرکت توسط موتور هوشمند برای عبارت ورودی شما طراحی شده است."),
                        durationMs = sObj.optLong("durationMs", 1850L).coerceIn(1200L, 3000L),
                        keyframes = keyframes.sortedBy { it.progress },
                        source = SignSource.AI_GENERATED,
                        trailRight = sObj.optBoolean("trailRight", true),
                        trailLeft = sObj.optBoolean("trailLeft", false),
                    )
                )
            }
        }

        return SignSequence(
            originalText = originalText,
            glossSummary = glossSummary,
            explanationFa = explanationFa,
            signs = parsedSigns,
            source = SignSource.AI_GENERATED,
        )
    }

    private fun parseHandPose(obj: JSONObject?, isRight: Boolean): HandPose {
        if (obj == null) return if (isRight) HandPose.RestRight else HandPose.RestLeft
        val curlsArr = obj.optJSONArray("curls")
        val curls = if (curlsArr != null && curlsArr.length() >= 5) {
            List(5) { idx -> curlsArr.optDouble(idx, 0.2).toFloat().coerceIn(0f, 1f) }
        } else {
            listOf(0.2f, 0.2f, 0.2f, 0.2f, 0.2f)
        }
        return HandPose(
            wrist = Vec3(
                x = obj.optDouble("x", if (isRight) 0.22 else -0.22).toFloat().coerceIn(-0.38f, 0.38f),
                y = obj.optDouble("y", 0.14).toFloat().coerceIn(-0.24f, 0.52f),
                z = obj.optDouble("z", 0.22).toFloat().coerceIn(0.10f, 0.40f),
            ),
            palmPitch = obj.optDouble("pitch", 0.0).toFloat().coerceIn(-90f, 90f),
            palmYaw = obj.optDouble("yaw", 0.0).toFloat().coerceIn(-90f, 90f),
            palmRoll = obj.optDouble("roll", 0.0).toFloat().coerceIn(-180f, 180f),
            fingerCurls = curls,
            fingerSpread = obj.optDouble("spread", 0.25).toFloat().coerceIn(0f, 1f),
        )
    }
}
