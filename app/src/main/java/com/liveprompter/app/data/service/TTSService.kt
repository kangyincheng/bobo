package com.liveprompter.app.data.service

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.liveprompter.app.domain.model.VoiceType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TTSService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private var currentPitch = 1f
    private var currentSpeed = 1f
    private var currentVoiceType = VoiceType.ORIGINAL

    init {
        initTTS()
    }

    private fun initTTS() {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.CHINESE
                isInitialized = true
                _isReady.value = true
            }
        }

        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isPlaying.value = true
            }

            override fun onDone(utteranceId: String?) {
                _isPlaying.value = false
            }

            override fun onError(utteranceId: String?) {
                _isPlaying.value = false
            }
        })
    }

    fun speak(text: String) {
        if (!isInitialized) return

        stop()

        val params = applyVoiceEffect(text)
        tts?.setSpeechRate(currentSpeed)
        tts?.setPitch(calculatePitch())
        tts?.speak(params, TextToSpeech.QUEUE_FLUSH, null, "tts_utterance")
    }

    fun stop() {
        tts?.stop()
        _isPlaying.value = false
    }

    fun pause() {
        tts?.stop()
        _isPlaying.value = false
    }

    fun setSpeed(speed: Float) {
        currentSpeed = speed.coerceIn(0.5f, 2f)
        tts?.setSpeechRate(currentSpeed)
    }

    fun setPitch(pitch: Float) {
        currentPitch = pitch.coerceIn(0.5f, 2f)
        tts?.setPitch(calculatePitch())
    }

    fun setVoiceType(voiceType: VoiceType) {
        currentVoiceType = voiceType
    }

    private fun applyVoiceEffect(text: String): String {
        return when (currentVoiceType) {
            VoiceType.ORIGINAL -> text
            VoiceType.DEEP -> "低沉音: $text"
            VoiceType.HIGH -> "高亢音: $text"
            VoiceType.ROBOT -> "机器人音: $text"
        }
    }

    private fun calculatePitch(): Float {
        return when (currentVoiceType) {
            VoiceType.ORIGINAL -> currentPitch
            VoiceType.DEEP -> currentPitch * 0.7f
            VoiceType.HIGH -> currentPitch * 1.3f
            VoiceType.ROBOT -> currentPitch * 0.8f
        }
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
        _isReady.value = false
    }
}
