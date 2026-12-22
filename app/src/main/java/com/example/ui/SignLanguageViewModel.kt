package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiTranslationResult
import com.example.data.PersianAlphabetSigns
import com.example.data.PersianSignDictionary
import com.example.data.SignAiTranslator
import com.example.data.SignPreferencesRepository
import com.example.model.AppAccentTheme
import com.example.model.AppSettings
import com.example.model.AvatarHeadStyle
import com.example.model.AvatarOutfitTheme
import com.example.model.CameraPreset
import com.example.model.EyeColor
import com.example.model.HairColor
import com.example.model.LightingMood
import com.example.model.SignSequence
import com.example.model.SignSource
import com.example.model.SignWord
import com.example.model.SkinTone
import com.example.model.StudioBackdropStyle
import com.example.model.TextScaleOption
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
) {
    val activeSign: SignWord
        get() = activeSequence.signs.getOrElse(activeSignIndex) {
            activeSequence.signs.firstOrNull() ?: PersianSignDictionary.commonSigns.first()
        }
}

class SignLanguageViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = SignPreferencesRepository(application.applicationContext)
    private val aiTranslator = SignAiTranslator()

    val settings: StateFlow<AppSettings> = prefsRepo.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings(),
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
                }
            }
        }
        startPlaybackLoop()
    }

    fun selectTab(tab: MainTab) {
        _state.update { it.copy(currentTab = tab) }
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
                val speed = settings.value.playbackSpeed
                val loop = settings.value.loopEnabled
                val duration = st.activeSign.durationMs.coerceAtLeast(600L).toFloat()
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

    // Settings mutators persisted via DataStore
    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkTheme(enabled) }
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
            _state.update { it.copy(cameraPreset = CameraPreset.FRONT) }
        }
    }

    override fun onCleared() {
        playbackJob?.cancel()
        translateJob?.cancel()
        super.onCleared()
    }
}
