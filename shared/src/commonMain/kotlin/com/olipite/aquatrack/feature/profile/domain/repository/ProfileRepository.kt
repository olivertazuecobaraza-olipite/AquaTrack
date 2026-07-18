package com.olipite.aquatrack.feature.profile.domain.repository

import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.feature.profile.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acceso al perfil local (patrón Repository). El perfil es un
 * único registro por dispositivo (nombre/username/avatar del invitado), no un
 * agregado relacional: se persiste con multiplatform-settings, igual que la
 * sesión ([com.olipite.aquatrack.feature.auth.domain.repository.SessionRepository]),
 * no en SQLDelight (rules.md §4.4 — sin consultas/relaciones que lo justifiquen).
 */
interface ProfileRepository {

    /** Observa el perfil local; con valores por defecto si aún no se ha editado nunca. */
    fun observeProfile(userId: String): Flow<UserProfile>

    /**
     * Persiste el nombre y username editados. Devuelve el perfil actualizado
     * o un [com.olipite.aquatrack.core.common.DomainError] si falla la escritura.
     */
    suspend fun updateProfile(userId: String, fullName: String, username: String): AppResult<UserProfile>
}
