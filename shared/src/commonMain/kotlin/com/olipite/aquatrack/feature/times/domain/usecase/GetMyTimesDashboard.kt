package com.olipite.aquatrack.feature.times.domain.usecase

import com.olipite.aquatrack.core.common.CurrentDateProvider
import com.olipite.aquatrack.feature.auth.domain.repository.SessionRepository
import com.olipite.aquatrack.feature.profile.domain.model.UserProfile
import com.olipite.aquatrack.feature.profile.domain.repository.ProfileRepository
import com.olipite.aquatrack.feature.times.domain.model.KpiResumen
import com.olipite.aquatrack.feature.times.domain.model.Marca
import com.olipite.aquatrack.feature.times.domain.model.MyTimesDashboard
import com.olipite.aquatrack.feature.times.domain.repository.TimesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest

/**
 * Construye el dashboard de Mis Tiempos (docs/01_my_times §5): combina la sesión
 * local (de dónde sale el `userId`, feature auth) con las marcas del usuario y
 * deriva el saludo, los KPIs y las sesiones recientes.
 *
 * El `userId` se toma de [SessionRepository]; se espera a que exista una sesión
 * (el arranque crea la de invitado de forma idempotente). `nombreUsuario` y
 * `equipo` salen de [ProfileRepository] (Fase 4, reconexión del placeholder
 * "Nadador"/`null` de Fase 1): `equipo` sigue siendo `null` en la práctica
 * hasta que exista `team` (Fase 5), que es quien rellenará
 * `UserProfile.teamName`; esta clase no necesitará cambiar cuando eso ocurra.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GetMyTimesDashboard(
    private val sessionRepository: SessionRepository,
    private val timesRepository: TimesRepository,
    private val profileRepository: ProfileRepository,
    private val currentDateProvider: CurrentDateProvider,
) {
    operator fun invoke(): Flow<MyTimesDashboard> =
        sessionRepository.observeSession()
            .filterNotNull()
            .flatMapLatest { session ->
                combine(
                    timesRepository.observeMarcas(session.userId),
                    profileRepository.observeProfile(session.userId),
                ) { marcas, profile -> buildDashboard(profile, marcas) }
            }

    private fun buildDashboard(profile: UserProfile, marcas: List<Marca>): MyTimesDashboard {
        val today = currentDateProvider.today()
        val sesionesEsteMes = marcas.count {
            it.fecha.year == today.year && it.fecha.month == today.month
        }
        // Mejor marca global = menor tiempo entre todas las registradas.
        val mejorTiempo = marcas.minByOrNull { it.tiempo }

        return MyTimesDashboard(
            nombreUsuario = profile.fullName,
            equipo = profile.teamName,
            kpis = KpiResumen(mejorTiempo = mejorTiempo, sesionesEsteMes = sesionesEsteMes),
            sesionesRecientes = marcas.take(RECENT_MARKS_COUNT),
        )
    }

    private companion object {
        /** Nº de sesiones recientes mostradas en el home (el prototipo usa 4). */
        const val RECENT_MARKS_COUNT = 4
    }
}
