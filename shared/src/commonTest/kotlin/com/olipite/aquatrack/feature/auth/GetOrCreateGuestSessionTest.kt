package com.olipite.aquatrack.feature.auth

import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.core.common.randomUuid
import com.olipite.aquatrack.feature.auth.domain.model.Session
import com.olipite.aquatrack.feature.auth.domain.repository.SessionRepository
import com.olipite.aquatrack.feature.auth.domain.usecase.GetOrCreateGuestSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Fake escrito a mano (stack.md §6, sin mocking). Reproduce el contrato de la
 * spec docs/00_auth: idempotencia y sesión invitado por defecto.
 */
private class FakeSessionRepository : SessionRepository {

    private val state = MutableStateFlow<Session?>(null)

    override fun observeSession(): Flow<Session?> = state.asStateFlow()

    override suspend fun getOrCreateGuest(): Session {
        state.value?.let { return it }
        val created = Session(userId = randomUuid(), isGuest = true, teamId = null)
        state.value = created
        return created
    }

    override suspend fun setTeamId(teamId: String?): AppResult<Session> {
        val updated = (state.value ?: error("no hay sesión")).copy(teamId = teamId)
        state.value = updated
        return AppResult.Success(updated)
    }
}

class GetOrCreateGuestSessionTest {

    @Test
    fun firstLaunch_createsGuestSessionWithValidInvariants() = runTest {
        val useCase = GetOrCreateGuestSession(FakeSessionRepository())

        val session = useCase()

        assertTrue(session.userId.isNotEmpty(), "userId no debe estar vacío")
        assertTrue(session.isGuest, "la sesión inicial es invitado")
        assertNull(session.teamId, "el invitado no tiene teamId")
    }

    @Test
    fun secondLaunch_returnsSameUserId_idempotent() = runTest {
        val useCase = GetOrCreateGuestSession(FakeSessionRepository())

        val first = useCase()
        val second = useCase()

        assertEquals(first.userId, second.userId, "getOrCreateGuest debe ser idempotente")
    }
}
