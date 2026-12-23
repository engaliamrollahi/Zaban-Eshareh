package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiTranslationResult
import com.example.data.PersianAlphabetSigns
import com.example.data.PersianSignDictionary
import com.example.data.PersianTtsManager
import com.example.data.PlayInAppUpdateManager
import com.example.data.PlayUpdateUiState
import com.example.data.SignAiTranslator
import com.example.data.SignPreferencesRepository
import com.example.data.SignRecognitionRecord
import com.example.data.SignVisionRecognizer
import com.example.data.TtsUiState
import com.example.data.VisionMediaSource
import com.example.data.VisionUiState
import com.example.model.AppAccentTheme
import com.example.model.AppSaveData
import com.example.model.AppSettings
import com.example.model.AvatarHeadStyle
import com.example.model.AvatarOutfitTheme
import com.example.model.CameraPreset
import com.example.model.CharacterGender
import com.example.model.CharacterPreset
import com.example.model.CharacterRenderPipeline
import com.example.model.CharacterVisualStyle
import com.example.model.ChatMessage
import com.example.model.EyeColor
import com.example.model.GraphicsQualityTier
import com.example.model.HairColor
import com.example.model.LightingMood
import com.example.model.SignSequence
import com.example.model.SignSource
import com.example.model.SignWord
import com.example.model.SkinTone
import com.example.model.StudioBackdropStyle
import com.example.model.TextScaleOption
import com.example.model.TtsMode
import com.example.data.SaveProgressManager
import com.example.data.SaveSnapshot
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class MainTab(val route: String) {
    TRANSLATOR("translator"),
    DICTIONARY("dictionary"),
    GUIDE("guide"),
    SETTINGS("settings"),
    ABOUT("about"),
}

sealed interface TranslationUiState {
    data object Ready : TranslationUiState
    data object Loading : TranslationUiState
    data class Error(val messageFa: String, val failedQuery: String) : TranslationUiState
}

data class SignStageState(
    val currentTab: MainTab = MainTab.TRANSLATOR,
    val inputText: String = "سلام",
    val activeSequence: SignSequence = SignSequence(
        originalText = "سلام",
        glossSummary = "سلام",
        explanationFa = "برای سلام در زبان اشاره ایرانی، دست راست را از کنار شقیقه با یک قوس ملایم رو به بیرون باز کنید و لبخند بزنید.",
        signs = listOf(PersianSignDictionary.commonSigns.first()),
        source = SignSource.DICTIONARY,
    ),
    val activeSignIndex: Int = 0,
    val progress: Float = 0f,
    val isPlaying: Boolean = true,
    val cameraPreset: CameraPreset = CameraPreset.FRONT,
    val translationState: TranslationUiState = TranslationUiState.Ready,
    val selectedCategory: String = "همه",
    val dictionarySearch: String = "",
    val isCameraGalleryOpen: Boolean = false,
    val cameraGalleryInitialMode: Int = 0, // 0 = Camera, 1 = Gallery
    val isHubMenuOpen: Boolean = false,
    val saveBannerMessage: String? = null,
) {
    val activeSign: SignWord
        get() = activeSequence.signs.getOrElse(activeSignIndex) {
            activeSequence.signs.firstOrNull() ?: PersianSignDictionary.commonSigns.first()
        }
}

class SignLanguageViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = SignPreferencesRepository(application.applicationContext)
    private val aiTranslator = SignAiTranslator()
    private val ttsManager = PersianTtsManager(application.applicationContext, viewModelScope)
    val playUpdateManager = PlayInAppUpdateManager(application.applicationContext)
    private val visionRecognizer = SignVisionRecognizer(application.applicationContext)

    val ttsState: StateFlow<TtsUiState> = ttsManager.state
    val playUpdateState: StateFlow<PlayUpdateUiState> = playUpdateManager.state

    private val _visionState = MutableStateFlow<VisionUiState>(VisionUiState.Idle)
    val visionState: StateFlow<VisionUiState> = _visionState.asStateFlow()

    private val _recognitionHistory = MutableStateFlow<List<SignRecognitionRecord>>(emptyList())
    val recognitionHistory: StateFlow<List<SignRecognitionRecord>> = _recognitionHistory.asStateFlow()

    private val _lastPreviewFrames = MutableStateFlow<List<Bitmap>>(emptyList())
    val lastPreviewFrames: StateFlow<List<Bitmap>> = _lastPreviewFrames.asStateFlow()

    private var visionJob: Job? = null

    val settings: StateFlow<AppSettings> = prefsRepo.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings(),
        )

    val saveData: StateFlow<AppSaveData> = prefsRepo.saveDataFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSaveData(),
        )

    val chatMessages: StateFlow<List<ChatMessage>> = prefsRepo.chatHistoryFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SaveProgressManager.defaultChatMessages(),
        )

    private val _state = MutableStateFlow(SignStageState())
    val state: StateFlow<SignStageState> = _state.asStateFlow()

    private var playbackJob: Job? = null
    private var translateJob: Job? = null
    private var hasSyncedInitialCamera = false

    init {
        viewModelScope.launch {
            settings.collect { s ->
                // Sync default camera preset once on startup instead of overriding manual angles
                if (!hasSyncedInitialCamera) {
                    hasSyncedInitialCamera = true
                    _state.update { it.copy(cameraPreset = s.cameraPreset) }
                    if (s.autoCheckPlayUpdates) {
                        playUpdateManager.checkForUpdate(silent = true)
                    }
                }
            }
        }
        startPlaybackLoop()
    }

    fun selectTab(tab: MainTab) {
        _state.update { it.copy(currentTab = tab, isCameraGalleryOpen = false, isHubMenuOpen = false) }
    }

    fun openHubMenu() {
        _state.update { it.copy(isHubMenuOpen = true) }
    }

    fun closeHubMenu() {
        _state.update { it.copy(isHubMenuOpen = false) }
    }

    fun clearSaveBanner() {
        _state.update { it.copy(saveBannerMessage = null) }
    }

    fun openCameraGallery(initialMode: Int = 0) {
        _state.update {
            it.copy(
                isCameraGalleryOpen = true,
                isHubMenuOpen = false,
                cameraGalleryInitialMode = initialMode.coerceIn(0, 1),
            )
        }
    }

    fun closeCameraGallery() {
        visionJob?.cancel()
        _state.update { it.copy(isCameraGalleryOpen = false) }
    }

    fun sendRecognizedTextTo3D(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        _state.update { it.copy(isCameraGalleryOpen = false, isHubMenuOpen = false, currentTab = MainTab.TRANSLATOR, inputText = clean) }
        translateText(clean)
    }

    fun onInputChanged(text: String) {
        _state.update {
            it.copy(
                inputText = text,
                translationState = if (it.translationState is TranslationUiState.Error) {
                    TranslationUiState.Ready
                } else {
                    it.translationState
                },
            )
        }
    }

    fun setCameraPreset(preset: CameraPreset) {
        _state.update { it.copy(cameraPreset = preset) }
    }

    fun resetCamera() {
        _state.update { it.copy(cameraPreset = settings.value.cameraPreset) }
    }

    fun setCategory(category: String) {
        _state.update { it.copy(selectedCategory = category) }
    }

    fun setDictionarySearch(query: String) {
        _state.update { it.copy(dictionarySearch = query) }
    }

    fun openDictionarySign(sign: SignWord) {
        val sequence = SignSequence(
            originalText = sign.word,
            glossSummary = sign.word,
            explanationFa = sign.movementDesc,
            signs = listOf(sign),
            source = sign.source,
        )
        _state.update {
            it.copy(
                currentTab = MainTab.TRANSLATOR,
                inputText = sign.word,
                activeSequence = sequence,
                activeSignIndex = 0,
                progress = 0f,
                isPlaying = true,
                translationState = TranslationUiState.Ready,
            )
        }
        startPlaybackLoop()
        appendChatExchange(sign.word, sign.movementDesc, "فرهنگ استاندارد • ${sign.category}")
        recordPractice(xp = 15, word = sign.word)
        if (settings.value.ttsAutoSpeak) {
            speakCurrentText(sign.word)
        }
    }

    fun translateText(rawInput: String = _state.value.inputText) {
        val query = rawInput.trim()
        if (query.isEmpty()) {
            _state.update {
                it.copy(
                    translationState = TranslationUiState.Error(
                        messageFa = "لطفاً یک کلمه یا جمله فارسی وارد کنید.",
                        failedQuery = "",
                    )
                )
            }
            return
        }

        translateJob?.cancel()
        viewModelScope.launch {
            prefsRepo.pushRecentSearch(query)
        }

        // Instant zero-latency playback if phrase or all tokens exist in built-in dictionary
        val dictMatches = PersianSignDictionary.matchAllDictionaryWords(query)
        if (dictMatches != null && dictMatches.isNotEmpty()) {
            val sequence = SignSequence(
                originalText = query,
                glossSummary = dictMatches.joinToString(" • ") { it.word },
                explanationFa = if (dictMatches.size == 1) {
                    dictMatches.first().tip
                } else {
                    "این عبارت از ${dictMatches.size} اشاره استاندارد تشکیل شده و به صورت پیوسته روی صحنه سه‌بعدی اجرا می‌شود."
                },
                signs = dictMatches,
                source = dictMatches.first().source,
            )
            _state.update {
                it.copy(
                    inputText = query,
                    currentTab = MainTab.TRANSLATOR,
                    activeSequence = sequence,
                    activeSignIndex = 0,
                    progress = 0f,
                    isPlaying = true,
                    translationState = TranslationUiState.Ready,
                )
            }
            startPlaybackLoop()
            appendChatExchange(query, sequence.explanationFa, "فرهنگ استاندارد • ${sequence.glossSummary}")
            recordPractice(xp = 15, word = query)
            if (settings.value.ttsAutoSpeak) {
                speakCurrentText(query)
            }
            return
        }

        // Otherwise call Firebase AI Logic (Gemini) to generate structured 3D sign keyframes
        translateJob = viewModelScope.launch {
            _state.update {
                it.copy(
                    inputText = query,
                    currentTab = MainTab.TRANSLATOR,
                    translationState = TranslationUiState.Loading,
                )
            }
            when (val result = aiTranslator.translateTo3DSigns(query)) {
                is AiTranslationResult.Success -> {
                    _state.update {
                        it.copy(
                            activeSequence = result.sequence,
                            activeSignIndex = 0,
                            progress = 0f,
                            isPlaying = true,
                            translationState = TranslationUiState.Ready,
                        )
                    }
                    startPlaybackLoop()
                    appendChatExchange(query, result.sequence.explanationFa, "ترجمه هوشمند • ${result.sequence.glossSummary}")
                    recordPractice(xp = 25, word = query)
                    if (settings.value.ttsAutoSpeak) {
                        speakCurrentText(query)
                    }
                }
                is AiTranslationResult.Error -> {
                    _state.update {
                        it.copy(
                            translationState = TranslationUiState.Error(
                                messageFa = result.messageFa,
                                failedQuery = query,
                            )
                        )
                    }
                }
            }
        }
    }

    fun fingerspellText(text: String) {
        val letters = PersianAlphabetSigns.fingerspellWord(text)
        if (letters.isEmpty()) {
            _state.update {
                it.copy(
                    translationState = TranslationUiState.Error(
                        messageFa = "حرف فارسی قابل انگشت‌نگاری در این متن پیدا نشد.",
                        failedQuery = text,
                    )
                )
            }
            return
        }
        val sequence = SignSequence(
            originalText = text,
            glossSummary = letters.joinToString(" - ") { it.word },
            explanationFa = "انگشت‌نگاری حرف‌به‌حرف فارسی برای نمایش دقیق املای «$text» در نبود ترجمه مستقیم.",
            signs = letters,
            source = SignSource.FINGERSPELL,
        )
        _state.update {
            it.copy(
                currentTab = MainTab.TRANSLATOR,
                inputText = text,
                activeSequence = sequence,
                activeSignIndex = 0,
                progress = 0f,
                isPlaying = true,
                translationState = TranslationUiState.Ready,
            )
        }
        startPlaybackLoop()
        appendChatExchange(text, sequence.explanationFa, "انگشت‌نگاری فارسی")
        recordPractice(xp = 10, word = text)
    }

    fun togglePlayPause() {
        val nowPlaying = !_state.value.isPlaying
        _state.update { st ->
            val restart = nowPlaying && st.progress >= 0.99f && st.activeSignIndex == st.activeSequence.signs.lastIndex
            st.copy(
                isPlaying = nowPlaying,
                activeSignIndex = if (restart) 0 else st.activeSignIndex,
                progress = if (restart) 0f else st.progress,
            )
        }
        if (nowPlaying) startPlaybackLoop() else playbackJob?.cancel()
    }

    fun replaySequence() {
        _state.update {
            it.copy(activeSignIndex = 0, progress = 0f, isPlaying = true)
        }
        startPlaybackLoop()
    }

    fun seekToProgress(newProgress: Float) {
        _state.update { it.copy(progress = newProgress.coerceIn(0f, 1f)) }
    }

    fun jumpToSignIndex(index: Int) {
        val size = _state.value.activeSequence.signs.size
        if (size == 0) return
        _state.update {
            it.copy(
                activeSignIndex = index.coerceIn(0, size - 1),
                progress = 0f,
                isPlaying = true,
            )
        }
        startPlaybackLoop()
    }

    fun stepSign(delta: Int) {
        val st = _state.value
        val size = st.activeSequence.signs.size
        if (size <= 1) {
            replaySequence()
            return
        }
        val next = (st.activeSignIndex + delta + size) % size
        jumpToSignIndex(next)
    }

    private fun startPlaybackLoop() {
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            var lastTimeMs = System.currentTimeMillis()
            while (isActive && _state.value.isPlaying) {
                delay(16L) // ~60 FPS smooth 3D interpolation
                val now = System.currentTimeMillis()
                val dt = (now - lastTimeMs).coerceIn(0L, 80L)
                lastTimeMs = now

                val st = _state.value
                val speed = settings.value.playbackSpeed.coerceIn(0.3f, 1.4f)
                val loop = settings.value.loopEnabled
                // Unhurried readable human signing tempo (1.85x base keyframe duration)
                val duration = st.activeSign.durationMs.coerceAtLeast(1100L).toFloat() * 1.85f
                val step = (dt * speed) / duration
                val nextP = st.progress + step

                if (nextP >= 1.0f) {
                    val lastIdx = st.activeSequence.signs.lastIndex
                    if (st.activeSignIndex < lastIdx) {
                        _state.update { it.copy(activeSignIndex = st.activeSignIndex + 1, progress = 0f) }
                    } else if (loop) {
                        _state.update { it.copy(activeSignIndex = 0, progress = 0f) }
                    } else {
                        _state.update { it.copy(progress = 1f, isPlaying = false) }
                    }
                } else {
                    _state.update { it.copy(progress = nextP) }
                }
            }
        }
    }

    // Persian Online/Offline TTS controls
    fun speakCurrentText(overrideText: String? = null) {
        val text = (overrideText ?: _state.value.activeSequence.originalText.ifBlank { _state.value.activeSign.word }).trim()
        val s = settings.value
        ttsManager.speak(
            text = text,
            mode = s.ttsMode,
            speechRate = s.ttsSpeechRate,
            characterGender = s.characterGender,
        )
    }

    fun toggleSpeakCurrentText() {
        when (ttsManager.state.value) {
            is TtsUiState.Speaking, is TtsUiState.Synthesizing -> ttsManager.stop()
            else -> speakCurrentText()
        }
    }

    fun stopSpeaking() {
        ttsManager.stop()
    }

    fun clearTtsError() {
        ttsManager.clearError()
    }

    // Settings mutators persisted via DataStore
    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkTheme(enabled) }
    }

    fun toggleDarkTheme() {
        viewModelScope.launch { prefsRepo.setDarkTheme(!settings.value.darkTheme) }
    }

    fun setGraphicsQuality(tier: GraphicsQualityTier) {
        viewModelScope.launch { prefsRepo.setGraphicsQuality(tier) }
    }

    fun setAppAccentTheme(theme: AppAccentTheme) {
        viewModelScope.launch { prefsRepo.setAppAccentTheme(theme) }
    }

    fun setTextScale(scale: TextScaleOption) {
        viewModelScope.launch { prefsRepo.setTextScale(scale) }
    }

    fun setPlaybackSpeed(speed: Float) {
        viewModelScope.launch { prefsRepo.setPlaybackSpeed(speed) }
    }

    fun setAnimationSmoothness(value: Float) {
        viewModelScope.launch { prefsRepo.setAnimationSmoothness(value) }
    }

    fun setLoopEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setLoopEnabled(enabled) }
    }

    fun setMirrorMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setMirrorMode(enabled) }
    }

    fun setShowMotionTrails(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowMotionTrails(enabled) }
    }

    fun setTrailIntensity(value: Float) {
        viewModelScope.launch { prefsRepo.setTrailIntensity(value) }
    }

    fun setShowStudioGrid(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowStudioGrid(enabled) }
    }

    fun setShowHudLabels(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowHudLabels(enabled) }
    }

    fun setHighQualityShading(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHighQualityShading(enabled) }
    }

    fun setTtsMode(mode: TtsMode) {
        ttsManager.clearError()
        viewModelScope.launch { prefsRepo.setTtsMode(mode) }
    }

    fun setTtsAutoSpeak(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setTtsAutoSpeak(enabled) }
    }

    fun setTtsSpeechRate(rate: Float) {
        viewModelScope.launch { prefsRepo.setTtsSpeechRate(rate) }
    }

    fun setAutoCheckPlayUpdates(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoCheckPlayUpdates(enabled) }
    }

    fun setCameraFrontDefault(front: Boolean) {
        viewModelScope.launch { prefsRepo.setCameraFrontDefault(front) }
    }

    fun setCameraAutoScanInterval(seconds: Int) {
        viewModelScope.launch { prefsRepo.setCameraAutoScanInterval(seconds) }
    }

    fun setVideoMaxKeyframes(count: Int) {
        viewModelScope.launch { prefsRepo.setVideoMaxKeyframes(count) }
    }

    // Camera & Gallery Multimodal Sign Recognition
    fun analyzeCameraFrame(bitmap: Bitmap) {
        runVisionAnalysis(listOf(bitmap), VisionMediaSource.LIVE_CAMERA)
    }

    fun analyzeCameraBurst(frames: List<Bitmap>) {
        if (frames.isEmpty()) return
        val source = if (frames.size == 1) VisionMediaSource.LIVE_CAMERA else VisionMediaSource.LIVE_BURST
        runVisionAnalysis(frames, source)
    }

    fun analyzeGalleryUri(uri: Uri) {
        visionJob?.cancel()
        visionJob = viewModelScope.launch {
            try {
                val isVideo = visionRecognizer.isVideoUri(uri)
                if (isVideo) {
                    val maxFrames = settings.value.videoMaxKeyframes.coerceIn(3, 8)
                    _visionState.value = VisionUiState.PreparingMedia("در حال استخراج فریم‌های کلیدی ویدیو...")
                    val frames = visionRecognizer.extractVideoKeyframes(uri, maxFrames)
                    if (frames.isEmpty()) {
                        _visionState.value = VisionUiState.Error("امکان استخراج فریم از این ویدیو وجود نداشت. فرمت یا فایل دیگری را انتخاب کنید.")
                        return@launch
                    }
                    _lastPreviewFrames.value = frames
                    executeVisionModelCall(frames, VisionMediaSource.GALLERY_VIDEO)
                } else {
                    _visionState.value = VisionUiState.PreparingMedia("در حال آماده‌سازی عکس گالری...")
                    val bmp = visionRecognizer.decodePhotoFromUri(uri)
                    _lastPreviewFrames.value = listOf(bmp)
                    executeVisionModelCall(listOf(bmp), VisionMediaSource.GALLERY_PHOTO)
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _visionState.value = VisionUiState.Error(
                    e.localizedMessage?.takeIf { it.isNotBlank() }?.let { "خطا در خواندن فایل گالری: $it" }
                        ?: "خواندن فایل انتخاب‌شده از گالری ناموفق بود."
                )
            }
        }
    }

    private fun runVisionAnalysis(frames: List<Bitmap>, source: VisionMediaSource) {
        visionJob?.cancel()
        _lastPreviewFrames.value = frames
        visionJob = viewModelScope.launch {
            executeVisionModelCall(frames, source)
        }
    }

    private suspend fun executeVisionModelCall(frames: List<Bitmap>, source: VisionMediaSource) {
        _visionState.value = VisionUiState.Analyzing(source, frames.size)
        val result = visionRecognizer.recognizeFrames(frames, source)
        result.onSuccess { record ->
            _visionState.value = VisionUiState.Success(record)
            _recognitionHistory.update { list -> (listOf(record) + list).take(12) }
            if (record.isSignDetected && record.recognizedText.isNotBlank()) {
                recordPractice(xp = 30, word = record.recognizedText)
                appendChatExchange(record.recognizedText, record.explanationFa.ifBlank { "تشخیص هوشمند با دوربین/گالری" }, "تشخیص بینایی هوش مصنوعی")
            }
            if (settings.value.ttsAutoSpeak && record.isSignDetected && record.recognizedText.isNotBlank()) {
                speakCurrentText(record.recognizedText)
            }
        }.onFailure { err ->
            _visionState.value = VisionUiState.Error(
                err.message ?: "تحلیل تصویر با خطا مواجه شد."
            )
        }
    }

    fun clearVisionError() {
        if (_visionState.value is VisionUiState.Error) {
            _visionState.value = VisionUiState.Idle
        }
    }

    fun clearRecognitionHistory() {
        _recognitionHistory.value = emptyList()
    }

    fun checkForPlayUpdates(silent: Boolean = false) {
        playUpdateManager.checkForUpdate(silent = silent)
    }

    fun completePlayUpdate() {
        playUpdateManager.completeUpdate()
    }

    fun dismissPlayUpdateBanner() {
        playUpdateManager.dismissBanner()
    }

    fun setCharacterPreset(preset: CharacterPreset) {
        viewModelScope.launch {
            prefsRepo.setCharacterPreset(preset.gender, preset.style)
            when (preset) {
                CharacterPreset.MALE_REALISTIC -> {
                    prefsRepo.setHeadStyle(AvatarHeadStyle.SHORT_MODERN)
                    prefsRepo.setHairColor(HairColor.ESPRESSO_BLACK)
                }
                CharacterPreset.FEMALE_REALISTIC -> {
                    prefsRepo.setHeadStyle(AvatarHeadStyle.SHAWL_SCARF)
                    prefsRepo.setHairColor(HairColor.DARK_CHESTNUT)
                }
                CharacterPreset.MALE_ANIMATED -> {
                    prefsRepo.setHeadStyle(AvatarHeadStyle.WAVY_CLASSIC)
                    prefsRepo.setHairColor(HairColor.DARK_CHESTNUT)
                }
                CharacterPreset.FEMALE_ANIMATED -> {
                    prefsRepo.setHeadStyle(AvatarHeadStyle.WAVY_CLASSIC)
                    prefsRepo.setHairColor(HairColor.DARK_CHESTNUT)
                }
            }
        }
    }

    fun setCharacterGender(gender: CharacterGender) {
        viewModelScope.launch { prefsRepo.setCharacterGender(gender) }
    }

    fun setCharacterStyle(style: CharacterVisualStyle) {
        viewModelScope.launch { prefsRepo.setCharacterStyle(style) }
    }

    fun setRenderPipeline(pipeline: CharacterRenderPipeline) {
        viewModelScope.launch { prefsRepo.setRenderPipeline(pipeline) }
    }

    fun setOutfitTheme(theme: AvatarOutfitTheme) {
        viewModelScope.launch { prefsRepo.setOutfitTheme(theme) }
    }

    fun setSkinTone(tone: SkinTone) {
        viewModelScope.launch { prefsRepo.setSkinTone(tone) }
    }

    fun setHairColor(color: HairColor) {
        viewModelScope.launch { prefsRepo.setHairColor(color) }
    }

    fun setEyeColor(color: EyeColor) {
        viewModelScope.launch { prefsRepo.setEyeColor(color) }
    }

    fun setHeadStyle(style: AvatarHeadStyle) {
        viewModelScope.launch { prefsRepo.setHeadStyle(style) }
    }

    fun setLightingMood(mood: LightingMood) {
        viewModelScope.launch { prefsRepo.setLightingMood(mood) }
    }

    fun setBackdropStyle(style: StudioBackdropStyle) {
        viewModelScope.launch { prefsRepo.setBackdropStyle(style) }
    }

    fun setDefaultCameraPreset(preset: CameraPreset) {
        _state.update { it.copy(cameraPreset = preset) }
        viewModelScope.launch { prefsRepo.setCameraPreset(preset) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { prefsRepo.clearRecentSearches() }
    }

    fun resetAllSettings() {
        viewModelScope.launch {
            prefsRepo.resetDefaults()
            _state.update { it.copy(cameraPreset = CameraPreset.FRONT, saveBannerMessage = "همه تنظیمات به پیش‌فرض بازگشت.") }
        }
    }

    // Game Save & Progress + Chat bubble helpers
    fun recordPractice(xp: Int = 15, word: String? = null) {
        viewModelScope.launch { prefsRepo.recordPracticeXp(xp, word) }
    }

    fun toggleFavoriteWord(word: String) {
        viewModelScope.launch { prefsRepo.toggleFavoriteWord(word) }
    }

    fun setAutoSaveEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoSaveEnabled(enabled) }
    }

    fun saveProgressNow() {
        viewModelScope.launch {
            prefsRepo.stampManualSaveNow(chatMessages.value)
            _state.update { it.copy(saveBannerMessage = "پیشرفت و وضعیت بازی با موفقیت روی گوشی ذخیره شد.") }
        }
    }

    fun exportSaveToUri(uri: Uri) {
        viewModelScope.launch {
            val snap = SaveSnapshot(
                saveData = saveData.value,
                settings = settings.value,
                chatMessages = chatMessages.value,
            )
            SaveProgressManager.exportToUri(getApplication(), uri, snap)
                .onSuccess {
                    prefsRepo.stampManualSaveNow(chatMessages.value)
                    _state.update { it.copy(saveBannerMessage = "فایل پشتیبان بازی (JSON) با موفقیت ذخیره شد.") }
                }
                .onFailure { err ->
                    _state.update { it.copy(saveBannerMessage = err.message ?: "خطا در خروجی گرفتن از فایل ذخیره.") }
                }
        }
    }

    fun importSaveFromUri(uri: Uri) {
        viewModelScope.launch {
            SaveProgressManager.importFromUri(getApplication(), uri)
                .onSuccess { snap ->
                    prefsRepo.restoreSaveSnapshot(snap)
                    _state.update {
                        it.copy(
                            cameraPreset = snap.settings.cameraPreset,
                            saveBannerMessage = "ذخیره بازی با موفقیت بازیابی شد (سطح ${snap.saveData.level}).",
                        )
                    }
                }
                .onFailure { err ->
                    _state.update { it.copy(saveBannerMessage = "فایل پشتیبان معتبر نبود: ${err.message ?: "خطای خواندن"}") }
                }
        }
    }

    fun resetSaveProgress() {
        viewModelScope.launch {
            prefsRepo.resetSaveProgress()
            _state.update { it.copy(saveBannerMessage = "امتیاز، سطح و تاریخچه تمرین‌ها بازنشانی شد.") }
        }
    }

    fun setChatMessageLike(id: Long, value: Int) {
        viewModelScope.launch {
            val updated = chatMessages.value.map { msg ->
                if (msg.id == id) msg.copy(liked = if (msg.liked == value) 0 else value) else msg
            }
            prefsRepo.saveChatMessages(updated)
        }
    }

    private fun appendChatExchange(userText: String, replyText: String, subtitle: String) {
        viewModelScope.launch {
            val baseId = System.currentTimeMillis()
            val updated = (chatMessages.value + listOf(
                ChatMessage(
                    id = baseId,
                    isUser = true,
                    text = userText,
                    queryToReplay = userText,
                ),
                ChatMessage(
                    id = baseId + 1L,
                    isUser = false,
                    text = replyText,
                    subtitle = subtitle,
                    queryToReplay = userText,
                ),
            )).takeLast(24)
            prefsRepo.saveChatMessages(updated)
        }
    }

    override fun onCleared() {
        playbackJob?.cancel()
        translateJob?.cancel()
        visionJob?.cancel()
        ttsManager.release()
        playUpdateManager.release()
        super.onCleared()
    }
}
