package com.liveprompter.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.liveprompter.app.domain.model.PrompterSettings
import com.liveprompter.app.domain.model.VoiceType
import com.liveprompter.app.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : SettingsRepository {

    private object Keys {
        val SCROLL_SPEED = floatPreferencesKey("scroll_speed")
        val FONT_SIZE = intPreferencesKey("font_size")
        val TEXT_COLOR = longPreferencesKey("text_color")
        val BACKGROUND_COLOR = longPreferencesKey("background_color")
        val TTS_SPEED = floatPreferencesKey("tts_speed")
        val TTS_PITCH = floatPreferencesKey("tts_pitch")
        val VOICE_TYPE = stringPreferencesKey("voice_type")
        val USE_FRONT_CAMERA = booleanPreferencesKey("use_front_camera")
    }

    override fun getSettings(): Flow<PrompterSettings> {
        return context.dataStore.data.map { preferences ->
            PrompterSettings(
                scrollSpeed = preferences[Keys.SCROLL_SPEED] ?: 1f,
                fontSize = preferences[Keys.FONT_SIZE] ?: 32,
                textColor = preferences[Keys.TEXT_COLOR] ?: 0xFFFFFFFF,
                backgroundColor = preferences[Keys.BACKGROUND_COLOR] ?: 0xFF000000,
                ttsSpeed = preferences[Keys.TTS_SPEED] ?: 1f,
                ttsPitch = preferences[Keys.TTS_PITCH] ?: 1f,
                voiceType = preferences[Keys.VOICE_TYPE]?.let { VoiceType.valueOf(it) } ?: VoiceType.ORIGINAL,
                useFrontCamera = preferences[Keys.USE_FRONT_CAMERA] ?: true
            )
        }
    }

    override suspend fun updateSettings(settings: PrompterSettings) {
        context.dataStore.edit { preferences ->
            preferences[Keys.SCROLL_SPEED] = settings.scrollSpeed
            preferences[Keys.FONT_SIZE] = settings.fontSize
            preferences[Keys.TEXT_COLOR] = settings.textColor
            preferences[Keys.BACKGROUND_COLOR] = settings.backgroundColor
            preferences[Keys.TTS_SPEED] = settings.ttsSpeed
            preferences[Keys.TTS_PITCH] = settings.ttsPitch
            preferences[Keys.VOICE_TYPE] = settings.voiceType.name
            preferences[Keys.USE_FRONT_CAMERA] = settings.useFrontCamera
        }
    }
}
