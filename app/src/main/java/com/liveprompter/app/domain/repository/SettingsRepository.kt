package com.liveprompter.app.domain.repository

import com.liveprompter.app.domain.model.PrompterSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getSettings(): Flow<PrompterSettings>
    suspend fun updateSettings(settings: PrompterSettings)
}
