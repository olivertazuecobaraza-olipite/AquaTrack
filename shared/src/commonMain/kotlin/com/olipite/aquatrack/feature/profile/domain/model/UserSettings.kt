package com.olipite.aquatrack.feature.profile.domain.model

import com.olipite.aquatrack.feature.times.domain.model.Estilo

/**
 * Matriz de ajustes del usuario (docs/05_profile_settings §5), persistida vía
 * multiplatform-settings. Valores por defecto razonables para un usuario
 * recién creado (notificaciones activas, ranking visible, sesión mantenida,
 * piscina de 25 m — mismo valor que
 * [com.olipite.aquatrack.feature.timer.domain.model.DEFAULT_POOL_LENGTH_METERS]
 * usaba como constante fija hasta ahora).
 */
data class UserSettings(
    val notifyTrainingReminder: Boolean = true,
    val notifyTeamRecord: Boolean = true,
    val notifyCoachMessages: Boolean = true,
    val showTimesMode: ShowTimesMode = ShowTimesMode.TEAM_ONLY,
    val appearInRanking: Boolean = true,
    val keepLoggedIn: Boolean = true,
    val poolSize: Int = 25,
    val defaultStroke: Estilo? = null,
    val defaultDistance: Int? = null,
)
