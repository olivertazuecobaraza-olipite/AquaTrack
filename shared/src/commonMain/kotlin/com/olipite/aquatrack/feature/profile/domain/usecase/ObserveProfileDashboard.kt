package com.olipite.aquatrack.feature.profile.domain.usecase

import com.olipite.aquatrack.feature.auth.domain.repository.SessionRepository
import com.olipite.aquatrack.feature.profile.domain.model.ProfileDashboard
import com.olipite.aquatrack.feature.profile.domain.model.QuickHistory
import com.olipite.aquatrack.feature.profile.domain.repository.GoalsRepository
import com.olipite.aquatrack.feature.profile.domain.repository.ProfileRepository
import com.olipite.aquatrack.feature.profile.domain.repository.SettingsRepository
import com.olipite.aquatrack.feature.times.domain.model.Marca
import com.olipite.aquatrack.feature.times.domain.repository.TimesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest

/**
 * Combina perfil, ajustes, objetivos e historial de marcas de la sesión local
 * vigente en un único [ProfileDashboard] (docs/05_profile_settings §6).
 * `quickHistory` se deriva de [TimesRepository] (reutilización cross-feature,
 * mismo patrón que `timer`/`stats` con `times`), no de un origen propio.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ObserveProfileDashboard(
    private val sessionRepository: SessionRepository,
    private val profileRepository: ProfileRepository,
    private val settingsRepository: SettingsRepository,
    private val goalsRepository: GoalsRepository,
    private val timesRepository: TimesRepository,
) {
    operator fun invoke(): Flow<ProfileDashboard> =
        sessionRepository.observeSession()
            .filterNotNull()
            .flatMapLatest { session ->
                combine(
                    profileRepository.observeProfile(session.userId),
                    settingsRepository.observeSettings(session.userId),
                    goalsRepository.observeGoals(session.userId),
                    timesRepository.observeMarcas(session.userId),
                ) { profile, settings, goals, marcas ->
                    ProfileDashboard(
                        user = profile,
                        quickHistory = quickHistoryOf(marcas),
                        goals = goals,
                        settings = settings,
                    )
                }
            }

    private fun quickHistoryOf(marcas: List<Marca>): QuickHistory = QuickHistory(
        sessions = marcas.size,
        bestTime = marcas.minOfOrNull { it.tiempo },
        strokes = marcas.map { it.estilo }.distinct().size,
    )
}
