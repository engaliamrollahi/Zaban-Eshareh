package com.example.data

import android.content.Context
import android.net.Uri
import com.example.model.AppSaveData
import com.example.model.AppSettings
import com.example.model.AvatarOutfitTheme
import com.example.model.CameraPreset
import com.example.model.CharacterGender
import com.example.model.CharacterRenderPipeline
import com.example.model.CharacterVisualStyle
import com.example.model.ChatMessage
import com.example.model.GraphicsQualityTier
import com.example.model.LightingMood
import com.example.model.TextScaleOption
import com.example.model.TtsMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SaveSnapshot(
    val saveData: AppSaveData,
    val settings: AppSettings,
    val chatMessages: List<ChatMessage>,
)

/**
 * Zero-permission Storage Access Framework JSON exporter/importer for game save progress,
 * learning level/XP, favorites, chat history, and personalization settings.
 */
object SaveProgressManager {

    private const val SAVE_FORMAT_VERSION = 1

    fun todayIsoDate(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date())
    }

    fun formatSavedTimeFa(epochMs: Long): String {
        if (epochMs <= 0L) return "هنوز ذخیره دستی انجام نشده"
        val fmt = SimpleDateFormat("yyyy/MM/dd - HH:mm", Locale.getDefault())
        return fmt.format(Date(epochMs))
    }

    fun serializeChatMessages(messages: List<ChatMessage>): String {
        val arr = JSONArray()
        messages.takeLast(24).forEach { msg ->
            arr.put(
                JSONObject().apply {
                    put("id", msg.id)
                    put("isUser", msg.isUser)
                    put("text", msg.text)
                    put("subtitle", msg.subtitle)
                    put("queryToReplay", msg.queryToReplay)
                    put("timestampMs", msg.timestampMs)
                    put("liked", msg.liked)
                }
            )
        }
        return arr.toString()
    }

    fun deserializeChatMessages(raw: String?): List<ChatMessage> {
        if (raw.isNullOrBlank()) return defaultChatMessages()
        return runCatching {
            val arr = JSONArray(raw)
            val list = ArrayList<ChatMessage>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val text = obj.optString("text").trim()
                if (text.isEmpty()) continue
                list.add(
                    ChatMessage(
                        id = obj.optLong("id", i.toLong() + 1L),
                        isUser = obj.optBoolean("isUser", false),
                        text = text,
                        subtitle = obj.optString("subtitle", ""),
                        queryToReplay = obj.optString("queryToReplay", text),
                        timestampMs = obj.optLong("timestampMs", System.currentTimeMillis()),
                        liked = obj.optInt("liked", 0).coerceIn(-1, 1),
                    )
                )
            }
            if (list.isEmpty()) defaultChatMessages() else list
        }.getOrElse { defaultChatMessages() }
    }

    fun defaultChatMessages(): List<ChatMessage> = listOf(
        ChatMessage(
            id = 1L,
            isUser = false,
            text = "سلام! چه کلمه یا جمله‌ای را با زبان اشاره نمایش دهم؟",
            subtitle = "آماده ترجمه، آموزش و تشخیص با دوربین",
            queryToReplay = "سلام",
        ),
        ChatMessage(
            id = 2L,
            isUser = true,
            text = "سلام",
            queryToReplay = "سلام",
        ),
        ChatMessage(
            id = 3L,
            isUser = false,
            text = "دست راست را از کنار شقیقه با قوس نرم باز کنید و لبخند بزنید.",
            subtitle = "اشاره استاندارد • سلام",
            queryToReplay = "سلام",
        ),
    )

    fun toJson(snapshot: SaveSnapshot): String {
        val root = JSONObject()
        root.put("formatVersion", SAVE_FORMAT_VERSION)
        root.put("exportedAtMs", System.currentTimeMillis())

        val s = snapshot.saveData
        root.put(
            "saveData",
            JSONObject().apply {
                put("level", s.level)
                put("xp", s.xp)
                put("practicedCount", s.practicedCount)
                put("streakDays", s.streakDays)
                put("lastPracticeDate", s.lastPracticeDate)
                put("autoSaveEnabled", s.autoSaveEnabled)
                put("favorites", JSONArray(s.favoriteWords.toList()))
            }
        )

        val st = snapshot.settings
        root.put(
            "settings",
            JSONObject().apply {
                put("darkTheme", st.darkTheme)
                put("textScale", st.textScale.name)
                put("playbackSpeed", st.playbackSpeed.toDouble())
                put("animationSmoothness", st.animationSmoothness.toDouble())
                put("loopEnabled", st.loopEnabled)
                put("mirrorMode", st.mirrorMode)
                put("showMotionTrails", st.showMotionTrails)
                put("graphicsQuality", st.graphicsQuality.name)
                put("ttsMode", st.ttsMode.name)
                put("ttsAutoSpeak", st.ttsAutoSpeak)
                put("ttsSpeechRate", st.ttsSpeechRate.toDouble())
                put("characterGender", st.characterGender.name)
                put("characterStyle", st.characterStyle.name)
                put("renderPipeline", st.renderPipeline.name)
                put("outfitTheme", st.outfitTheme.name)
                put("lightingMood", st.lightingMood.name)
                put("cameraPreset", st.cameraPreset.name)
                put("recentSearches", JSONArray(st.recentSearches))
            }
        )

        root.put("chatMessages", JSONArray(serializeChatMessages(snapshot.chatMessages)))
        return root.toString(2)
    }

    fun fromJson(rawJson: String): Result<SaveSnapshot> = runCatching {
        val root = JSONObject(rawJson)
        val saveObj = root.optJSONObject("saveData") ?: JSONObject()
        val favArr = saveObj.optJSONArray("favorites")
        val favorites = mutableSetOf<String>()
        if (favArr != null) {
            for (i in 0 until favArr.length()) {
                val word = favArr.optString(i).trim()
                if (word.isNotEmpty()) favorites.add(word)
            }
        }
        val xp = saveObj.optInt("xp", 0).coerceAtLeast(0)
        val level = (xp / 100) + 1
        val saveData = AppSaveData(
            level = level,
            xp = xp,
            practicedCount = saveObj.optInt("practicedCount", 0).coerceAtLeast(0),
            streakDays = saveObj.optInt("streakDays", 1).coerceAtLeast(1),
            lastPracticeDate = saveObj.optString("lastPracticeDate", todayIsoDate()),
            favoriteWords = favorites,
            lastSavedMs = System.currentTimeMillis(),
            autoSaveEnabled = saveObj.optBoolean("autoSaveEnabled", true),
        )

        val stObj = root.optJSONObject("settings") ?: JSONObject()
        val recentArr = stObj.optJSONArray("recentSearches")
        val recents = if (recentArr != null) {
            buildList {
                for (i in 0 until recentArr.length()) {
                    val w = recentArr.optString(i).trim()
                    if (w.isNotEmpty()) add(w)
                }
            }.distinct().take(8)
        } else {
            listOf("سلام", "دوستت دارم", "ممنون", "آب", "کمک")
        }

        val settings = AppSettings(
            darkTheme = stObj.optBoolean("darkTheme", true),
            textScale = TextScaleOption.entries.firstOrNull { it.name == stObj.optString("textScale") }
                ?: TextScaleOption.NORMAL,
            playbackSpeed = stObj.optDouble("playbackSpeed", 0.75).toFloat().coerceIn(0.3f, 1.4f),
            animationSmoothness = stObj.optDouble("animationSmoothness", 1.0).toFloat().coerceIn(0.5f, 1.5f),
            loopEnabled = stObj.optBoolean("loopEnabled", true),
            mirrorMode = stObj.optBoolean("mirrorMode", false),
            showMotionTrails = stObj.optBoolean("showMotionTrails", true),
            graphicsQuality = GraphicsQualityTier.entries.firstOrNull { it.name == stObj.optString("graphicsQuality") }
                ?: GraphicsQualityTier.HIGH,
            ttsMode = TtsMode.entries.firstOrNull { it.name == stObj.optString("ttsMode") } ?: TtsMode.ONLINE,
            ttsAutoSpeak = stObj.optBoolean("ttsAutoSpeak", false),
            ttsSpeechRate = stObj.optDouble("ttsSpeechRate", 0.90).toFloat().coerceIn(0.6f, 1.3f),
            characterGender = CharacterGender.entries.firstOrNull { it.name == stObj.optString("characterGender") }
                ?: CharacterGender.MALE,
            characterStyle = CharacterVisualStyle.entries.firstOrNull { it.name == stObj.optString("characterStyle") }
                ?: CharacterVisualStyle.REALISTIC,
            renderPipeline = CharacterRenderPipeline.entries.firstOrNull { it.name == stObj.optString("renderPipeline") }
                ?: CharacterRenderPipeline.UNREAL_METAHUMAN,
            outfitTheme = AvatarOutfitTheme.entries.firstOrNull { it.name == stObj.optString("outfitTheme") }
                ?: AvatarOutfitTheme.TURQUOISE_STUDIO,
            lightingMood = LightingMood.entries.firstOrNull { it.name == stObj.optString("lightingMood") }
                ?: LightingMood.STUDIO_SOFT,
            cameraPreset = CameraPreset.entries.firstOrNull { it.name == stObj.optString("cameraPreset") }
                ?: CameraPreset.FRONT,
            recentSearches = recents.ifEmpty { listOf("سلام", "ممنون") },
        )

        val chatRaw = root.optJSONArray("chatMessages")?.toString()
        val messages = deserializeChatMessages(chatRaw)
        SaveSnapshot(saveData = saveData, settings = settings, chatMessages = messages)
    }

    suspend fun exportToUri(context: Context, uri: Uri, snapshot: SaveSnapshot): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val json = toJson(snapshot)
                val stream = context.contentResolver.openOutputStream(uri)
                    ?: error("امکان باز کردن مسیر ذخیره فایل وجود ندارد.")
                stream.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                    out.flush()
                }
            }
        }

    suspend fun importFromUri(context: Context, uri: Uri): Result<SaveSnapshot> =
        withContext(Dispatchers.IO) {
            runCatching {
                val stream = context.contentResolver.openInputStream(uri)
                    ?: error("امکان خواندن فایل پشتیبان وجود ندارد.")
                val raw = stream.use { it.bufferedReader(Charsets.UTF_8).readText() }
                fromJson(raw).getOrThrow()
            }
        }
}
