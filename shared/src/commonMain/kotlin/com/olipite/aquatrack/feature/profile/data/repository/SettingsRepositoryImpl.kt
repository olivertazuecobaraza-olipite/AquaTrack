package com.olipite.aquatrack.feature.profile.data.repository

import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.core.common.runCatchingStorage
import com.olipite.aquatrack.feature.profile.domain.model.ShowTimesMode
import com.olipite.aquatrack.feature.profile.domain.model.UserSettings
import com.olipite.aquatrack.feature.profile.domain.repository.SettingsRepository
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Implementación local de [SettingsRepository] sobre multiplatform-settings
 * (docs/05_profile_settings §5). Un único registro por dispositivo, igual que
 * [ProfileRepositoryImpl].
 */
internal class SettingsRepositoryImpl(
    private val settings: Settings,
) : SettingsRepository {

    private val settingsState: MutableStateFlow<UserSettings> = MutableStateFlow(readSettings())

    override fun observeSettings(userId: String): Flow<UserSettings> = settingsState.asStateFlow()

    override suspend fun updateSettings(userId: String, settings: UserSettings): AppResult<UserSettings> =
        runCatchingStorage {
            with(this.settings) {
                putBoolean(KEY_NOTIFY_TRAINING, settings.notifyTrainingReminder)
                putBoolean(KEY_NOTIFY_TEAM_RECORD, settings.notifyTeamRecord)
                putBoolean(KEY_NOTIFY_COACH, settings.notifyCoachMessages)
                putString(KEY_SHOW_TIMES_MODE, settings.showTimesMode.name)
                putBoolean(KEY_APPEAR_IN_RANKING, settings.appearInRanking)
                putBoolean(KEY_KEEP_LOGGED_IN, settings.keepLoggedIn)
                putInt(KEY_POOL_SIZE, settings.poolSize)
                if (settings.defaultStroke != null) putString(KEY_DEFAULT_STROKE, settings.defaultStroke.name) else remove(KEY_DEFAULT_STROKE)
                if (settings.defaultDistance != null) putInt(KEY_DEFAULT_DISTANCE, settings.defaultDistance) else remove(KEY_DEFAULT_DISTANCE)
            }
            settings.also { settingsState.value = it }
        }

    private fun readSettings(): UserSettings {
        val defaults = UserSettings()
        return UserSettings(
            notifyTrainingReminder = settings.getBoolean(KEY_NOTIFY_TRAINING, defaults.notifyTrainingReminder),
            notifyTeamRecord = settings.getBoolean(KEY_NOTIFY_TEAM_RECORD, defaults.notifyTeamRecord),
            notifyCoachMessages = settings.getBoolean(KEY_NOTIFY_COACH, defaults.notifyCoachMessages),
            showTimesMode = settings.getStringOrNull(KEY_SHOW_TIMES_MODE)
                ?.let { runCatching { ShowTimesMode.valueOf(it) }.getOrNull() }
                ?: defaults.showTimesMode,
            appearInRanking = settings.getBoolean(KEY_APPEAR_IN_RANKING, defaults.appearInRanking),
            keepLoggedIn = settings.getBoolean(KEY_KEEP_LOGGED_IN, defaults.keepLoggedIn),
            poolSize = settings.getInt(KEY_POOL_SIZE, defaults.poolSize),
            defaultStroke = settings.getStringOrNull(KEY_DEFAULT_STROKE)
                ?.let { runCatching { Estilo.valueOf(it) }.getOrNull() },
            defaultDistance = settings.getIntOrNull(KEY_DEFAULT_DISTANCE),
        )
    }

    private companion object {
        const val KEY_NOTIFY_TRAINING = "settings.notifyTrainingReminder"
        const val KEY_NOTIFY_TEAM_RECORD = "settings.notifyTeamRecord"
        const val KEY_NOTIFY_COACH = "settings.notifyCoachMessages"
        const val KEY_SHOW_TIMES_MODE = "settings.showTimesMode"
        const val KEY_APPEAR_IN_RANKING = "settings.appearInRanking"
        const val KEY_KEEP_LOGGED_IN = "settings.keepLoggedIn"
        const val KEY_POOL_SIZE = "settings.poolSize"
        const val KEY_DEFAULT_STROKE = "settings.defaultStroke"
        const val KEY_DEFAULT_DISTANCE = "settings.defaultDistance"
    }
}
