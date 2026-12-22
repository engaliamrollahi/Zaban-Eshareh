package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.model.CharacterGender
import com.example.model.TtsMode
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

private const val TAG = "PersianTtsManager"
private const val ONLINE_TTS_TIMEOUT_MS = 25_000L
private val PCM_RATE_REGEX = Regex("rate=(\\d+)")

sealed interface TtsUiState {
    data object Idle : TtsUiState
    data class Synthesizing(val mode: TtsMode) : TtsUiState
    data class Speaking(val mode: TtsMode, val text: String) : TtsUiState
    data class Error(val messageFa: String) : TtsUiState
}

/**
 * Dual-mode Persian Text-to-Speech manager supporting:
 * - [TtsMode.ONLINE]: Natural Persian voice synthesis via Firebase AI Logic (`gemini-3.1-flash-tts-preview`)
 * - [TtsMode.OFFLINE]: On-device Android `TextToSpeech` with `fa-IR` offline voice preference
 */
class PersianTtsManager(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow<TtsUiState>(TtsUiState.Idle)
    val state: StateFlow<TtsUiState> = _state.asStateFlow()

    private val persianLocale: Locale = Locale.Builder().setLanguage("fa").setRegion("IR").build()
    private val generationCounter = AtomicInteger(0)

    private var offlineTts: TextToSpeech? = null
    private var offlineReady = false
    @Volatile
    private var pendingOfflineSpeak: Pair<Int, () -> Unit>? = null

    private var onlineJob: Job? = null
    private val activeMediaPlayer = AtomicReference<MediaPlayer?>(null)
    private val activeAudioTrack = AtomicReference<AudioTrack?>(null)
    private val trackLock = Any()

    private fun ensureOfflineTtsInitialized(requestId: Int, onReady: () -> Unit) {
        if (offlineReady && offlineTts != null) {
            if (generationCounter.get() == requestId) onReady()
            return
        }
        pendingOfflineSpeak = requestId to onReady
        if (offlineTts != null) return

        try {
            offlineTts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    offlineReady = true
                    offlineTts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            // Already transitioned to Speaking before enqueue
                        }

                        override fun onDone(utteranceId: String?) {
                            _state.value = TtsUiState.Idle
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _state.value = TtsUiState.Error("خطا در خوانش صوتی آفلاین فارسی.")
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            _state.value = TtsUiState.Error("خطا در خوانش صوتی آفلاین فارسی (کد $errorCode).")
                        }
                    })
                    val pending = pendingOfflineSpeak
                    pendingOfflineSpeak = null
                    if (pending != null && generationCounter.get() == pending.first) {
                        pending.second.invoke()
                    }
                } else {
                    offlineReady = false
                    pendingOfflineSpeak = null
                    _state.value = TtsUiState.Error("موتور صوتی آفلاین روی این دستگاه در دسترس نیست.")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create offline TextToSpeech engine", e)
            offlineReady = false
            pendingOfflineSpeak = null
            _state.value = TtsUiState.Error("امکان راه‌اندازی موتور صوتی آفلاین وجود ندارد.")
        }
    }

    fun speak(
        text: String,
        mode: TtsMode,
        speechRate: Float,
        characterGender: CharacterGender,
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) {
            _state.value = TtsUiState.Error("متنی برای خواندن وارد نشده است.")
            return
        }

        stop()
        val requestId = generationCounter.incrementAndGet()

        when (mode) {
            TtsMode.OFFLINE -> speakOffline(requestId, clean, speechRate, characterGender)
            TtsMode.ONLINE -> speakOnline(requestId, clean, speechRate, characterGender)
        }
    }

    private fun speakOffline(
        requestId: Int,
        text: String,
        speechRate: Float,
        gender: CharacterGender,
    ) {
        _state.value = TtsUiState.Synthesizing(TtsMode.OFFLINE)
        ensureOfflineTtsInitialized(requestId) {
            if (generationCounter.get() != requestId) return@ensureOfflineTtsInitialized
            val engine = offlineTts ?: run {
                _state.value = TtsUiState.Error("موتور صوتی آفلاین آماده نیست.")
                return@ensureOfflineTtsInitialized
            }

            val langResult = engine.setLanguage(persianLocale)
            val faVoices = runCatching {
                engine.voices?.filter { v ->
                    v.locale.language.equals("fa", ignoreCase = true)
                }.orEmpty()
            }.getOrDefault(emptyList())

            val offlineFaVoice = faVoices.firstOrNull { !it.isNetworkConnectionRequired }
            if (offlineFaVoice != null) {
                runCatching { engine.voice = offlineFaVoice }
            }

            if (langResult == TextToSpeech.LANG_MISSING_DATA ||
                langResult == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                if (offlineFaVoice == null) {
                    _state.value = TtsUiState.Error(
                        "بسته صدای آفلاین فارسی روی گوشی نصب نیست. آن را از تنظیمات سیستم ← تبدیل متن به گفتار دانلود کنید یا حالت «TTS آنلاین» را انتخاب نمایید."
                    )
                    return@ensureOfflineTtsInitialized
                }
            }

            engine.setSpeechRate(speechRate.coerceIn(0.6f, 1.3f))
            engine.setPitch(if (gender == CharacterGender.FEMALE) 1.06f else 0.94f)

            val params = Bundle().apply {
                putString(TextToSpeech.Engine.KEY_FEATURE_NETWORK_SYNTHESIS, "false")
            }
            val utteranceId = UUID.randomUUID().toString()
            _state.value = TtsUiState.Speaking(TtsMode.OFFLINE, text)
            val queued = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            if (queued != TextToSpeech.SUCCESS) {
                _state.value = TtsUiState.Error("اجرای صوتی آفلاین فارسی با خطا مواجه شد.")
            }
        }
    }

    @OptIn(PublicPreviewAPI::class)
    private fun speakOnline(
        requestId: Int,
        text: String,
        speechRate: Float,
        gender: CharacterGender,
    ) {
        onlineJob = scope.launch {
            _state.value = TtsUiState.Synthesizing(TtsMode.ONLINE)
            try {
                val voiceName = if (gender == CharacterGender.FEMALE) "Kore" else "Fenrir"
                val rateLabel = when {
                    speechRate <= 0.78f -> "آرام و شمرده"
                    speechRate >= 1.12f -> "کمی تند و روان"
                    else -> "با سرعت طبیعی و واضح"
                }

                val config = generationConfig {
                    responseModalities = listOf(ResponseModality.AUDIO)
                    speechConfig = SpeechConfig(
                        voice = Voice(voiceName),
                        languageCode = "fa-IR",
                    )
                }

                val model = Firebase.ai.generativeModel(
                    modelName = "gemini-3.1-flash-tts-preview",
                    generationConfig = config,
                )

                val prompt = "این عبارت فارسی را $rateLabel و با تلفظ دقیق زبان فارسی معیار بخوان:\n$text"

                val response = withTimeout(ONLINE_TTS_TIMEOUT_MS) {
                    model.generateContent(prompt)
                }

                if (generationCounter.get() != requestId) return@launch

                val audioPart = response.candidates
                    .firstOrNull()
                    ?.content
                    ?.parts
                    ?.filterIsInstance<InlineDataPart>()
                    ?.firstOrNull()

                val bytes = audioPart?.inlineData
                if (bytes == null || bytes.isEmpty()) {
                    _state.value = TtsUiState.Error("فایل صوتی از سرویس آنلاین دریافت نشد. می‌توانید حالت «TTS آفلاین» را امتحان کنید.")
                    return@launch
                }

                val mime = audioPart.mimeType.lowercase(Locale.ROOT)
                _state.value = TtsUiState.Speaking(TtsMode.ONLINE, text)
                if (mime.contains("l16") || mime.contains("pcm")) {
                    val sampleRate = (PCM_RATE_REGEX.find(mime)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 24_000)
                        .coerceIn(8_000, 48_000)
                    playPcmAudio(requestId, bytes, sampleRate)
                } else {
                    playEncodedAudio(requestId, bytes, mime)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Online Gemini TTS timed out", e)
                if (generationCounter.get() == requestId) {
                    _state.value = TtsUiState.Error("زمان پاسخ‌گویی صوت آنلاین به پایان رسید. اتصال اینترنت را بررسی کنید.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Online Gemini TTS failed", e)
                if (generationCounter.get() == requestId) {
                    val msg = e.localizedMessage?.takeIf { it.isNotBlank() }
                    _state.value = TtsUiState.Error(
                        if (msg != null) "خطا در TTS آنلاین: $msg"
                        else "امکان پخش صوت آنلاین در حال حاضر وجود ندارد."
                    )
                }
            }
        }
    }

    private suspend fun playPcmAudio(requestId: Int, bytes: ByteArray, sampleRate: Int) = withContext(Dispatchers.IO) {
        val usableLen = bytes.size - (bytes.size % 2)
        if (usableLen < 2) {
            if (generationCounter.get() == requestId) {
                _state.value = TtsUiState.Error("داده صوتی دریافتی نامعتبر است.")
            }
            return@withContext
        }

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minBuf <= 0) {
            if (generationCounter.get() == requestId) {
                _state.value = TtsUiState.Error("پشتیبانی سخت‌افزاری پخش صوت با این نرخ نمونه‌برداری در دسترس نیست.")
            }
            return@withContext
        }

        val bufferBytes = maxOf(minBuf * 2, 8192).coerceAtMost(65_536)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferBytes)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        synchronized(trackLock) {
            if (generationCounter.get() != requestId) {
                runCatching { track.release() }
                return@withContext
            }
            activeAudioTrack.set(track)
        }

        val totalFrames = (usableLen / 2).toLong()
        val expectedDurationMs = ((totalFrames * 1000L) / sampleRate).coerceIn(150L, 30_000L)

        try {
            track.play()
            var offset = 0
            val chunk = 4096
            while (offset < usableLen && currentCoroutineContext().isActive && generationCounter.get() == requestId) {
                val len = minOf(chunk, usableLen - offset)
                val written = synchronized(trackLock) {
                    if (activeAudioTrack.get() !== track) return@synchronized -1
                    runCatching { track.write(bytes, offset, len) }.getOrDefault(-1)
                }
                if (written <= 0) break
                offset += written
            }

            // Wait until AudioTrack actually finishes draining all written frames
            val waitStart = System.currentTimeMillis()
            val maxWaitMs = expectedDurationMs + 800L
            while (currentCoroutineContext().isActive &&
                generationCounter.get() == requestId &&
                System.currentTimeMillis() - waitStart < maxWaitMs
            ) {
                val head = synchronized(trackLock) {
                    if (activeAudioTrack.get() !== track) return@synchronized totalFrames
                    runCatching { track.playbackHeadPosition.toLong() and 0xFFFFFFFFL }.getOrDefault(totalFrames)
                }
                if (head >= totalFrames) break
                delay(40L)
            }

            if (generationCounter.get() == requestId) {
                _state.value = TtsUiState.Idle
            }
        } finally {
            releaseAudioTrack(track)
        }
    }

    private fun releaseAudioTrack(track: AudioTrack?) {
        if (track == null) return
        synchronized(trackLock) {
            if (activeAudioTrack.get() === track) {
                activeAudioTrack.set(null)
            }
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.pause()
                    track.flush()
                }
            }
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    private suspend fun playEncodedAudio(requestId: Int, bytes: ByteArray, mime: String) = withContext(Dispatchers.IO) {
        val ext = when {
            mime.contains("wav") -> "wav"
            mime.contains("ogg") -> "ogg"
            else -> "mp3"
        }
        val outFile = File(context.cacheDir, "tts_online_playback.$ext")
        outFile.writeBytes(bytes)

        withContext(Dispatchers.Main) {
            if (generationCounter.get() != requestId) return@withContext
            val mp = MediaPlayer()
            activeMediaPlayer.set(mp)
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            mp.setOnPreparedListener { player ->
                if (activeMediaPlayer.get() === player && generationCounter.get() == requestId) {
                    runCatching { player.start() }.onFailure {
                        Log.e(TAG, "MediaPlayer start failed", it)
                        releaseMediaPlayer(player)
                        _state.value = TtsUiState.Error("خطا در شروع پخش فایل صوتی دریافتی.")
                    }
                } else {
                    releaseMediaPlayer(player)
                }
            }
            mp.setOnCompletionListener { player ->
                releaseMediaPlayer(player)
                if (generationCounter.get() == requestId) {
                    _state.value = TtsUiState.Idle
                }
            }
            mp.setOnErrorListener { player, _, _ ->
                releaseMediaPlayer(player)
                if (generationCounter.get() == requestId) {
                    _state.value = TtsUiState.Error("خطا در پخش فایل صوتی دریافتی.")
                }
                true
            }
            runCatching {
                mp.setDataSource(outFile.absolutePath)
                mp.prepareAsync()
            }.onFailure {
                Log.e(TAG, "MediaPlayer prepareAsync failed", it)
                releaseMediaPlayer(mp)
                if (generationCounter.get() == requestId) {
                    _state.value = TtsUiState.Error("خطا در آماده‌سازی فایل صوتی دریافتی.")
                }
            }
        }
    }

    private fun releaseMediaPlayer(player: MediaPlayer?) {
        if (player == null) return
        if (activeMediaPlayer.compareAndSet(player, null) || activeMediaPlayer.get() == null) {
            runCatching { if (player.isPlaying) player.stop() }
            runCatching { player.reset() }
            runCatching { player.release() }
        }
    }

    fun stop() {
        generationCounter.incrementAndGet()
        pendingOfflineSpeak = null

        onlineJob?.cancel()
        onlineJob = null

        runCatching { offlineTts?.stop() }

        val mp = activeMediaPlayer.getAndSet(null)
        if (mp != null) {
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.reset() }
            runCatching { mp.release() }
        }

        releaseAudioTrack(activeAudioTrack.get())

        if (_state.value !is TtsUiState.Idle) {
            _state.value = TtsUiState.Idle
        }
    }

    fun clearError() {
        if (_state.value is TtsUiState.Error) {
            _state.value = TtsUiState.Idle
        }
    }

    fun release() {
        stop()
        runCatching { offlineTts?.shutdown() }
        offlineTts = null
        offlineReady = false
    }
}
