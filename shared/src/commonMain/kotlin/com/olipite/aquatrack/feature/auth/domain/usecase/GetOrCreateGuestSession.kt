package com.olipite.aquatrack.feature.auth.domain.usecase

import com.olipite.aquatrack.feature.auth.domain.model.Session
import com.olipite.aquatrack.feature.auth.domain.repository.SessionRepository

/**
 * Garantiza una sesión local al arrancar (caso de uso, una intención por clase).
 * Idempotente: reutiliza el `userId` ya persistido y solo genera uno nuevo en el
 * primer arranque. Ver spec docs/00_auth §4.2.
 */
class GetOrCreateGuestSession(
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(): Session = sessionRepository.getOrCreateGuest()
}
