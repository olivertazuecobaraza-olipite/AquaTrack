package com.olipite.aquatrack.feature.auth.domain.repository

import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.feature.auth.domain.model.Session
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acceso a la sesión local (patrón Repository). La implementación
 * (capa `data`) persiste con multiplatform-settings; el cableado lo hace Koin.
 * Ver spec docs/00_auth §4.1.
 */
interface SessionRepository {

    /** Observa la sesión local; emite `null` mientras no exista ninguna. */
    fun observeSession(): Flow<Session?>

    /**
     * Devuelve la sesión existente o crea una invitado si no la hay.
     * Idempotente: si ya hay un `userId` persistido, NO genera otro.
     */
    suspend fun getOrCreateGuest(): Session

    /**
     * Fija el `teamId` de la sesión local tras crear un equipo (Fase 5,
     * docs/04_team §1: modelo local, el invitado gestiona su propio equipo).
     * `null` no tiene uso todavía (no hay flujo de "abandonar equipo" en esta
     * fase); se admite por simetría con [Session.teamId].
     */
    suspend fun setTeamId(teamId: String?): AppResult<Session>
}
