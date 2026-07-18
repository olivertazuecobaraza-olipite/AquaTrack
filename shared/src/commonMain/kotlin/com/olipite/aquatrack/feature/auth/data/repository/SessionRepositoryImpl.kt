package com.olipite.aquatrack.feature.auth.data.repository

import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.core.common.DomainError
import com.olipite.aquatrack.core.common.randomUuid
import com.olipite.aquatrack.core.common.runCatchingStorage
import com.olipite.aquatrack.feature.auth.domain.model.Session
import com.olipite.aquatrack.feature.auth.domain.repository.SessionRepository
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Implementación local de [SessionRepository] sobre multiplatform-settings
 * (clave-valor). Ver spec docs/00_auth §4.3.
 *
 * Frontera de errores: cualquier excepción de settings se captura aquí y se
 * traduce a un [DomainError]; nunca se propaga como excepción de control de
 * flujo. Ante un fallo de lectura/escritura se degrada a **sesión efímera**
 * en memoria (spec §6), de modo que la app nunca crashea por la persistencia.
 *
 * La lectura reactiva se expone como [MutableStateFlow]: el estado inicial se
 * siembra desde settings y cada operación de sesión lo actualiza (fuente única
 * de verdad en memoria mientras no exista el data source coroutines-settings).
 */
internal class SessionRepositoryImpl(
    private val settings: Settings,
) : SessionRepository {

    private val sessionState: MutableStateFlow<Session?> =
        MutableStateFlow(readPersistedSessionOrNull())

    override fun observeSession(): Flow<Session?> = sessionState.asStateFlow()

    override suspend fun getOrCreateGuest(): Session {
        // 1. Reutilizar la sesión persistida si existe (idempotencia).
        when (val read = readPersistedSession()) {
            is AppResult.Success -> read.data?.let { existing ->
                sessionState.value = existing
                return existing
            }
            // Fallo al leer settings: degradar a sesión efímera (spec §6).
            is AppResult.Failure -> return emitEphemeral()
        }

        // 2. No hay sesión: crear invitado y persistir.
        val created = Session(userId = randomUuid(), isGuest = true, teamId = null)
        return when (persist(created)) {
            is AppResult.Success -> {
                sessionState.value = created
                created
            }
            // Fallo al escribir settings: sesión efímera para esta ejecución.
            is AppResult.Failure -> emitEphemeral(created)
        }
    }

    override suspend fun setTeamId(teamId: String?): AppResult<Session> {
        val current = sessionState.value
            ?: return AppResult.Failure(DomainError.Validation("No hay sesión activa"))
        val updated = current.copy(teamId = teamId)

        return when (
            val result = runCatchingStorage {
                if (teamId != null) settings.putString(KEY_TEAM_ID, teamId) else settings.remove(KEY_TEAM_ID)
            }
        ) {
            is AppResult.Success -> {
                sessionState.value = updated
                AppResult.Success(updated)
            }
            is AppResult.Failure -> result
        }
    }

    /**
     * Publica una sesión efímera (en memoria, no persistida). Reutiliza [base]
     * si ya se generó una, o genera un nuevo `userId` cuando ni siquiera se pudo
     * leer settings.
     */
    private fun emitEphemeral(base: Session? = null): Session {
        val session = base ?: Session(userId = randomUuid(), isGuest = true, teamId = null)
        sessionState.value = session
        return session
    }

    private fun readPersistedSessionOrNull(): Session? =
        (readPersistedSession() as? AppResult.Success)?.data

    private fun readPersistedSession(): AppResult<Session?> = runCatchingStorage {
        val userId = settings.getStringOrNull(KEY_USER_ID)
        if (userId.isNullOrEmpty()) {
            null
        } else {
            Session(
                userId = userId,
                isGuest = settings.getBoolean(KEY_IS_GUEST, defaultValue = true),
                teamId = settings.getStringOrNull(KEY_TEAM_ID),
            )
        }
    }

    private fun persist(session: Session): AppResult<Unit> = runCatchingStorage {
        settings.putString(KEY_USER_ID, session.userId)
        settings.putBoolean(KEY_IS_GUEST, session.isGuest)
        session.teamId?.let { settings.putString(KEY_TEAM_ID, it) }
    }

    private companion object {
        const val KEY_USER_ID = "session.userId"
        const val KEY_IS_GUEST = "session.isGuest"
        const val KEY_TEAM_ID = "session.teamId"
    }
}
