package com.liveprompter.app.ui

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.camera.view.PreviewView
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.liveprompter.app.data.service.RecordingService
import com.liveprompter.app.data.service.TTSService
import com.liveprompter.app.domain.model.PrompterSettings
import com.liveprompter.app.domain.model.VoiceType
import com.liveprompter.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainUiState(
    val scriptText: String = "",
    val isScrolling: Boolean = false,
    val isTtsPlaying: Boolean = false,
    val isRecording: Boolean = false,
    val isPaused: Boolean = false,
    val isFullscreen: Boolean = false,
    val settings: PrompterSettings = PrompterSettings(),
    val scrollPosition: Float = 0f,
    val showSettings: Boolean = false,
    val showEditText: Boolean = false,
    val recordingUri: String? = null
)

@HiltViewModel
class MainViewModel @Inject constructor(
    application: Application,
    private val settingsRepository: SettingsRepository,
    private val ttsService: TTSService
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var recordingService: RecordingService? = null
    private var isBound = false

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as RecordingService.RecordingBinder
            recordingService = binder.getService()
            isBound = true
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            recordingService = null
            isBound = false
        }
    }

    init {
        viewModelScope.launch {
            settingsRepository.getSettings().collect { settings ->
                _uiState.update { it.copy(settings = settings) }
            }
        }

        viewModelScope.launch {
            ttsService.isPlaying.collect { isPlaying ->
                _uiState.update { it.copy(isTtsPlaying = isPlaying) }
            }
        }
    }

    fun bindService(context: Context) {
        Intent(context, RecordingService::class.java).also { intent ->
            context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        }
    }

    fun unbindService(context: Context) {
        if (isBound) {
            context.unbindService(serviceConnection)
            isBound = false
        }
    }

    fun updateScriptText(text: String) {
        _uiState.update { it.copy(scriptText = text) }
    }

    fun toggleScrolling() {
        _uiState.update { it.copy(isScrolling = !it.isScrolling) }
    }

    fun stopScrolling() {
        _uiState.update { it.copy(isScrolling = false) }
    }

    fun updateScrollPosition(position: Float) {
        _uiState.update { it.copy(scrollPosition = position) }
    }

    fun startTts() {
        val text = _uiState.value.scriptText
        if (text.isNotBlank()) {
            ttsService.setSpeed(_uiState.value.settings.ttsSpeed)
            ttsService.setPitch(_uiState.value.settings.ttsPitch)
            ttsService.setVoiceType(_uiState.value.settings.voiceType)
            ttsService.speak(text)
        }
    }

    fun stopTts() {
        ttsService.stop()
    }

    fun toggleTts() {
        if (_uiState.value.isTtsPlaying) {
            stopTts()
        } else {
            startTts()
        }
    }

    fun setTtsSpeed(speed: Float) {
        viewModelScope.launch {
            val newSettings = _uiState.value.settings.copy(ttsSpeed = speed)
            settingsRepository.updateSettings(newSettings)
        }
    }

    fun setTtsPitch(pitch: Float) {
        viewModelScope.launch {
            val newSettings = _uiState.value.settings.copy(ttsPitch = pitch)
            settingsRepository.updateSettings(newSettings)
        }
    }

    fun setScrollSpeed(speed: Float) {
        viewModelScope.launch {
            val newSettings = _uiState.value.settings.copy(scrollSpeed = speed)
            settingsRepository.updateSettings(newSettings)
        }
    }

    fun setFontSize(size: Int) {
        viewModelScope.launch {
            val newSettings = _uiState.value.settings.copy(fontSize = size)
            settingsRepository.updateSettings(newSettings)
        }
    }

    fun setTextColor(color: Long) {
        viewModelScope.launch {
            val newSettings = _uiState.value.settings.copy(textColor = color)
            settingsRepository.updateSettings(newSettings)
        }
    }

    fun setBackgroundColor(color: Long) {
        viewModelScope.launch {
            val newSettings = _uiState.value.settings.copy(backgroundColor = color)
            settingsRepository.updateSettings(newSettings)
        }
    }

    fun setVoiceType(voiceType: VoiceType) {
        viewModelScope.launch {
            val newSettings = _uiState.value.settings.copy(voiceType = voiceType)
            settingsRepository.updateSettings(newSettings)
            ttsService.setVoiceType(voiceType)
        }
    }

    fun toggleFullscreen() {
        _uiState.update { it.copy(isFullscreen = !it.isFullscreen) }
    }

    fun toggleSettings() {
        _uiState.update { it.copy(showSettings = !it.showSettings) }
    }

    fun toggleEditText() {
        _uiState.update { it.copy(showEditText = !it.showEditText) }
    }

    fun initializeCamera(previewView: PreviewView, useFront: Boolean) {
        recordingService?.setPreviewView(previewView)
        recordingService?.initializeCamera(useFront)
    }

    fun switchCamera() {
        recordingService?.switchCamera()
        viewModelScope.launch {
            val newSettings = _uiState.value.settings.copy(
                useFrontCamera = !_uiState.value.settings.useFrontCamera
            )
            settingsRepository.updateSettings(newSettings)
        }
    }

    fun startRecording() {
        recordingService?.startRecording { uri ->
            _uiState.update { it.copy(recordingUri = uri) }
        }
    }

    fun pauseRecording() {
        recordingService?.pauseRecording()
    }

    fun resumeRecording() {
        recordingService?.resumeRecording()
    }

    fun stopRecording() {
        recordingService?.stopRecording()
    }

    fun toggleRecording() {
        if (_uiState.value.isRecording) {
            if (_uiState.value.isPaused) {
                resumeRecording()
            } else {
                pauseRecording()
            }
        } else {
            startRecording()
        }
    }

    fun getRecordingService(): RecordingService? = recordingService

    override fun onCleared() {
        super.onCleared()
        ttsService.release()
    }
}
