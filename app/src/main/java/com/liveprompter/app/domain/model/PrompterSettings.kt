package com.liveprompter.app.domain.model

enum class VoiceType {
    ORIGINAL,
    DEEP,
    HIGH,
    ROBOT
}

data class PrompterSettings(
    val scrollSpeed: Float = 1f,
    val fontSize: Int = 32,
    val textColor: Long = 0xFFFFFFFF,
    val backgroundColor: Long = 0xFF000000,
    val ttsSpeed: Float = 1f,
    val ttsPitch: Float = 1f,
    val voiceType: VoiceType = VoiceType.ORIGINAL,
    val useFrontCamera: Boolean = true
)
