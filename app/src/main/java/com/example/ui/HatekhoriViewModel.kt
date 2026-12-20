package com.example.ui

import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.VoiceAudioManager
import com.example.data.AdSettings
import com.example.data.LearningRepository
import com.example.model.DEFAULT_DIRECTIONS
import com.example.model.LearningCategory
import com.example.model.LearningItem
import com.example.model.NormPoint
import com.example.model.PRAISE_MESSAGES
import com.example.ui.theme.BrushColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DrawnStroke(
    val points: List<NormPoint>,
    val color: Color,
    val strokeWidthDp: Float,
    val isEraser: Boolean
)

data class DirectionInfo(
    val strokes: List<List<NormPoint>>,
    val isCustom: Boolean
)

data class HatekhoriUiState(
    val currentCategory: LearningCategory = LearningCategory.SHORO,
    val currentIndex: Int = 0,
    val brushColor: Color = BrushColors.first(),
    val brushSizeDp: Float = 22f,
    val isEraser: Boolean = false,
    val drawnStrokes: List<DrawnStroke> = emptyList(),
    val customDirections: Map<String, List<List<NormPoint>>> = emptyMap(),
    val customVoices: Map<String, String> = emptyMap(),
    val isEditDirectionMode: Boolean = false,
    val editorStrokes: List<List<NormPoint>> = emptyList(),
    val demoTriggerId: Long = 0L,
    val isCelebrationVisible: Boolean = false,
    val praiseText: String = PRAISE_MESSAGES.first(),
    val toastMessage: String? = null,
    // Voice Modal
    val showVoiceModal: Boolean = false,
    val isRecording: Boolean = false,
    val recordingSeconds: Int = 0,
    val pendingVoicePath: String? = null,
    val isPreviewPlaying: Boolean = false,
    // Admin / Ad settings
    val adSettings: AdSettings = AdSettings(),
    val isAdminAuthenticated: Boolean = false,
    val showAdminLoginModal: Boolean = false,
    val adminLoginError: String? = null,
    val showAdminPanelModal: Boolean = false,
    val showPopupAdModal: Boolean = false,
    val popupPreviewTitle: String? = null,
    val popupPreviewMessage: String? = null
) {
    val activeList: List<LearningItem> get() = currentCategory.items
    val currentItem: LearningItem get() = activeList[currentIndex.coerceIn(activeList.indices)]
    val hasCustomVoice: Boolean get() = customVoices.containsKey(currentItem.char)

    val currentDirectionInfo: DirectionInfo
        get() {
            val charKey = currentItem.char
            val custom = customDirections[charKey]
            if (!custom.isNullOrEmpty()) {
                return DirectionInfo(custom, true)
            }
            val defaults = DEFAULT_DIRECTIONS[charKey]
            if (!defaults.isNullOrEmpty()) {
                return DirectionInfo(defaults, false)
            }
            return DirectionInfo(emptyList(), false)
        }
}

class HatekhoriViewModel(
    private val repository: LearningRepository,
    private val audioManager: VoiceAudioManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HatekhoriUiState(adSettings = repository.loadAdSettings())
    )
    val uiState: StateFlow<HatekhoriUiState> = _uiState.asStateFlow()

    private var toastJob: Job? = null
    private var celebrationJob: Job? = null
    private var recordingTimerJob: Job? = null
    private var popupStepCounter = 0

    init {
        viewModelScope.launch {
            repository.customDirectionsFlow.collect { map ->
                _uiState.update { it.copy(customDirections = map) }
            }
        }
        viewModelScope.launch {
            repository.customVoicesFlow.collect { map ->
                _uiState.update { it.copy(customVoices = map) }
            }
        }
    }

    fun selectCategory(category: LearningCategory) {
        _uiState.update {
            it.copy(
                currentCategory = category,
                currentIndex = 0,
                drawnStrokes = emptyList(),
                isEditDirectionMode = false,
                editorStrokes = emptyList(),
                demoTriggerId = 0L
            )
        }
        audioManager.stopPlayback()
    }

    fun selectIndex(index: Int) {
        _uiState.update { state ->
            val safe = index.coerceIn(state.activeList.indices)
            state.copy(
                currentIndex = safe,
                drawnStrokes = emptyList(),
                isEditDirectionMode = false,
                editorStrokes = emptyList(),
                demoTriggerId = 0L
            )
        }
        audioManager.stopPlayback()
    }

    fun prevLetter() {
        _uiState.update { state ->
            val size = state.activeList.size
            val nextIdx = (state.currentIndex - 1 + size) % size
            state.copy(
                currentIndex = nextIdx,
                drawnStrokes = emptyList(),
                isEditDirectionMode = false,
                editorStrokes = emptyList(),
                demoTriggerId = 0L
            )
        }
        audioManager.stopPlayback()
    }

    fun nextLetter() {
        _uiState.update { state ->
            val size = state.activeList.size
            val nextIdx = (state.currentIndex + 1) % size
            state.copy(
                currentIndex = nextIdx,
                drawnStrokes = emptyList(),
                isEditDirectionMode = false,
                editorStrokes = emptyList(),
                demoTriggerId = 0L
            )
        }
        audioManager.stopPlayback()
        trackLetterStepForPopup()
    }

    fun selectBrushColor(color: Color) {
        _uiState.update { it.copy(brushColor = color, isEraser = false) }
    }

    fun setBrushSize(sizeDp: Float) {
        _uiState.update { it.copy(brushSizeDp = sizeDp.coerceIn(8f, 40f)) }
    }

    fun toggleEraser() {
        _uiState.update { it.copy(isEraser = !it.isEraser) }
    }

    fun clearDrawing() {
        _uiState.update { it.copy(drawnStrokes = emptyList()) }
    }

    fun commitDrawnStroke(stroke: DrawnStroke) {
        if (stroke.points.isEmpty()) return
        _uiState.update { it.copy(drawnStrokes = it.drawnStrokes + stroke) }
    }

    fun playDirectionDemo() {
        _uiState.update { it.copy(demoTriggerId = System.currentTimeMillis()) }
    }

    fun clearDemoTrigger() {
        _uiState.update { it.copy(demoTriggerId = 0L) }
    }

    // --- Custom Direction Editor ---
    fun toggleEditDirectionMode() {
        val current = _uiState.value
        if (current.isEditDirectionMode) {
            cancelEditDirectionMode()
        } else {
            _uiState.update { state ->
                state.copy(
                    isEditDirectionMode = true,
                    editorStrokes = state.currentDirectionInfo.strokes,
                    drawnStrokes = emptyList(),
                    demoTriggerId = 0L
                )
            }
        }
    }

    fun cancelEditDirectionMode() {
        _uiState.update {
            it.copy(
                isEditDirectionMode = false,
                editorStrokes = emptyList(),
                drawnStrokes = emptyList()
            )
        }
    }

    fun commitEditorStroke(stroke: List<NormPoint>) {
        if (stroke.size < 2) return
        _uiState.update { it.copy(editorStrokes = it.editorStrokes + listOf(stroke)) }
    }

    fun undoEditorStroke() {
        _uiState.update { state ->
            if (state.editorStrokes.isEmpty()) state
            else state.copy(editorStrokes = state.editorStrokes.dropLast(1))
        }
    }

    fun clearEditorStrokes() {
        _uiState.update { it.copy(editorStrokes = emptyList()) }
        showToast("আগের ডিরেকশন মুছে ফেলা হয়েছে। এখন নতুন করে আঁকুন!")
    }

    fun resetToDefaultDirection() {
        val charKey = _uiState.value.currentItem.char
        viewModelScope.launch {
            repository.deleteCustomDirection(charKey)
            val defaults = DEFAULT_DIRECTIONS[charKey] ?: emptyList()
            _uiState.update { it.copy(editorStrokes = defaults) }
            showToast("'$charKey' এর ডিরেকশন ডিফল্টে ফিরিয়ে আনা হয়েছে।")
        }
    }

    fun saveCustomDirection() {
        val state = _uiState.value
        val charKey = state.currentItem.char
        val strokes = state.editorStrokes
        viewModelScope.launch {
            repository.saveCustomDirection(charKey, strokes)
            _uiState.update {
                it.copy(
                    isEditDirectionMode = false,
                    editorStrokes = emptyList(),
                    drawnStrokes = emptyList()
                )
            }
            showToast("ডিরেকশন সফলভাবে সেভ হয়েছে!")
        }
    }

    // --- Audio / Voice Modal ---
    fun speakCurrentLetter() {
        val state = _uiState.value
        val item = state.currentItem
        val customPath = state.customVoices[item.char]
        audioManager.playCustomOrTts(
            charText = item.char,
            word = item.word,
            langTag = item.langTag,
            customFilePath = customPath,
            onFallbackToast = { showToast(it) }
        )
    }

    fun openVoiceModal() {
        audioManager.stopPlayback()
        _uiState.update {
            it.copy(
                showVoiceModal = true,
                isRecording = false,
                recordingSeconds = 0,
                pendingVoicePath = null,
                isPreviewPlaying = false
            )
        }
    }

    fun closeVoiceModal() {
        if (_uiState.value.isRecording) {
            stopRecording(discard = true)
        }
        audioManager.stopPlayback()
        _uiState.value.pendingVoicePath?.let { path ->
            if (path.contains("_temp_")) audioManager.deleteFileQuietly(path)
        }
        _uiState.update {
            it.copy(
                showVoiceModal = false,
                isRecording = false,
                recordingSeconds = 0,
                pendingVoicePath = null,
                isPreviewPlaying = false
            )
        }
    }

    fun startRecording() {
        audioManager.stopPlayback()
        val path = audioManager.startRecording()
        if (path == null) {
            showToast("মাইক্রোফোন চালু করা যায়নি।")
            return
        }
        recordingTimerJob?.cancel()
        _uiState.update {
            it.copy(isRecording = true, recordingSeconds = 0, pendingVoicePath = null, isPreviewPlaying = false)
        }
        recordingTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { it.copy(recordingSeconds = it.recordingSeconds + 1) }
            }
        }
    }

    fun stopRecording(discard: Boolean = false) {
        recordingTimerJob?.cancel()
        recordingTimerJob = null
        val path = audioManager.stopRecording()
        if (discard) {
            audioManager.deleteFileQuietly(path)
            _uiState.update { it.copy(isRecording = false, recordingSeconds = 0) }
        } else {
            _uiState.update { it.copy(isRecording = false, pendingVoicePath = path) }
        }
    }

    fun onMicPermissionDenied() {
        showToast("মাইক্রোফোন ব্যবহারের অনুমতি পাওয়া যায়নি।")
    }

    fun onAudioFilePicked(uri: Uri) {
        viewModelScope.launch {
            val copiedPath = audioManager.copyPickedAudioToInternal(uri)
            if (copiedPath != null) {
                _uiState.value.pendingVoicePath?.let { old ->
                    if (old.contains("_temp_")) audioManager.deleteFileQuietly(old)
                }
                _uiState.update { it.copy(pendingVoicePath = copiedPath, isPreviewPlaying = false) }
            } else {
                showToast("অডিও ফাইল লোড করতে সমস্যা হয়েছে।")
            }
        }
    }

    fun togglePreviewPlayback() {
        val state = _uiState.value
        val path = state.pendingVoicePath ?: state.customVoices[state.currentItem.char] ?: return
        if (state.isPreviewPlaying) {
            audioManager.stopPlayback()
            _uiState.update { it.copy(isPreviewPlaying = false) }
        } else {
            _uiState.update { it.copy(isPreviewPlaying = true) }
            audioManager.playPreview(path) {
                _uiState.update { it.copy(isPreviewPlaying = false) }
            }
        }
    }

    fun savePendingVoice() {
        val state = _uiState.value
        val tempPath = state.pendingVoicePath ?: return
        val charKey = state.currentItem.char
        viewModelScope.launch {
            val savedPath = audioManager.persistVoiceFile(charKey, tempPath)
            if (savedPath != null) {
                repository.saveCustomVoice(charKey, savedPath)
                closeVoiceModal()
                showToast("'$charKey' এর কাস্টম ভয়েস সেভ হয়েছে!")
            } else {
                showToast("ভয়েস সেভ করতে সমস্যা হয়েছে।")
            }
        }
    }

    fun deleteCustomVoice() {
        val state = _uiState.value
        val charKey = state.currentItem.char
        val existingPath = state.customVoices[charKey]
        viewModelScope.launch {
            repository.deleteCustomVoice(charKey)
            audioManager.deleteFileQuietly(existingPath)
            closeVoiceModal()
            showToast("'$charKey' এর কাস্টম ভয়েস মুছে ফেলা হয়েছে।")
        }
    }

    // --- Celebration & Toast ---
    fun celebrate() {
        celebrationJob?.cancel()
        val msg = PRAISE_MESSAGES.random()
        _uiState.update { it.copy(isCelebrationVisible = true, praiseText = msg) }
        celebrationJob = viewModelScope.launch {
            delay(2300L)
            _uiState.update { it.copy(isCelebrationVisible = false) }
        }
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(2600L)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }

    // --- Admin & Ad Settings ---
    fun openAdminAuthOrPanel() {
        if (_uiState.value.isAdminAuthenticated) {
            _uiState.update { it.copy(showAdminPanelModal = true) }
        } else {
            _uiState.update { it.copy(showAdminLoginModal = true, adminLoginError = null) }
        }
    }

    fun closeAdminLoginModal() {
        _uiState.update { it.copy(showAdminLoginModal = false, adminLoginError = null) }
    }

    fun submitAdminLogin(password: String) {
        if (repository.verifyAdminPassword(password)) {
            _uiState.update {
                it.copy(
                    isAdminAuthenticated = true,
                    showAdminLoginModal = false,
                    showAdminPanelModal = true,
                    adminLoginError = null
                )
            }
            showToast("অ্যাডমিন প্যানেলে স্বাগতম!")
        } else {
            _uiState.update {
                it.copy(adminLoginError = "ভুল পাসওয়ার্ড! সাধারণ ইউজারদের প্রবেশ অনুমোদিত নয়।")
            }
        }
    }

    fun logoutAdmin() {
        _uiState.update {
            it.copy(
                isAdminAuthenticated = false,
                showAdminPanelModal = false
            )
        }
        showToast("অ্যাডমিন সেশন লগআউট হয়েছে।")
    }

    fun closeAdminPanel() {
        _uiState.update { it.copy(showAdminPanelModal = false) }
    }

    fun saveAdSettings(settings: AdSettings) {
        if (!_uiState.value.isAdminAuthenticated) return
        repository.saveAdSettings(settings)
        _uiState.update { it.copy(adSettings = settings, showAdminPanelModal = false) }
        showToast("সব অ্যাড সেটিংস সেভ হয়েছে!")
    }

    fun updateAdminPassword(newPassword: String) {
        if (!_uiState.value.isAdminAuthenticated) return
        if (newPassword.length < 6) {
            showToast("কমপক্ষে ৬ অক্ষরের পাসওয়ার্ড দিন।")
            return
        }
        repository.updateAdminPassword(newPassword)
        showToast("নতুন অ্যাডমিন পাসওয়ার্ড সেভ হয়েছে!")
    }

    fun previewPopupAd(title: String, message: String) {
        _uiState.update {
            it.copy(
                showPopupAdModal = true,
                popupPreviewTitle = title.ifBlank { "স্পেশাল বিজ্ঞাপন" },
                popupPreviewMessage = message
            )
        }
    }

    fun closePopupAd() {
        _uiState.update {
            it.copy(
                showPopupAdModal = false,
                popupPreviewTitle = null,
                popupPreviewMessage = null
            )
        }
    }

    private fun trackLetterStepForPopup() {
        val settings = _uiState.value.adSettings
        if (!settings.popupEnabled || settings.popupLetterInterval <= 0) return
        popupStepCounter++
        if (popupStepCounter % settings.popupLetterInterval == 0) {
            _uiState.update {
                it.copy(
                    showPopupAdModal = true,
                    popupPreviewTitle = settings.popupTitle,
                    popupPreviewMessage = settings.popupMessage
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.release()
    }

    class Factory(
        private val repository: LearningRepository,
        private val audioManager: VoiceAudioManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HatekhoriViewModel(repository, audioManager) as T
        }
    }
}
