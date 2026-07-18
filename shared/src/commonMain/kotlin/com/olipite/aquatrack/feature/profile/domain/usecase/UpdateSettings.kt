package com.olipite.aquatrack.feature.profile.domain.usecase

import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.feature.auth.domain.repository.SessionRepository
import com.olipite.aquatrack.feature.profile.domain.model.UserSettings
import com.olipite.aquatrack.feature.profile.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/**
 * Persiste una instantánea de ajustes (docs/05_profile_settings §5/§6). El
 * `ViewModel` aplica el cambio de forma optimista antes de llamar y revierte
 * si el resultado es [AppResult.Failure].
 */
class UpdateSettings(
    private val sessionRepository: SessionRepository,
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(settings: UserSettings): AppResult<UserSettings> {
        val session = sessionRepository.observeSession().filterNotNull().first()
        return settingsRepository.updateSettings(session.userId, settings)
    }
}
