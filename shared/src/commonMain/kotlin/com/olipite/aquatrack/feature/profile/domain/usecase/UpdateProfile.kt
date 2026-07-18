package com.olipite.aquatrack.feature.profile.domain.usecase

import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.core.common.DomainError
import com.olipite.aquatrack.feature.auth.domain.repository.SessionRepository
import com.olipite.aquatrack.feature.profile.domain.model.UserProfile
import com.olipite.aquatrack.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/**
 * Resultado de [UpdateProfile]. `DomainError.message` está documentado como
 * "no es texto de UI" (core/common/DomainError.kt), así que la validación de
 * cada campo se modela aquí como variantes propias en vez de sobrecargar ese
 * mensaje: la UI necesita saber **qué** campo falló para marcar el
 * `comp_campo_texto` correspondiente (ficha: "Error: línea y mensaje... p.ej.
 * username ya existente, campo vacío").
 */
sealed interface UpdateProfileResult {
    data class Success(val profile: UserProfile) : UpdateProfileResult
    data object InvalidFullName : UpdateProfileResult
    data object InvalidUsername : UpdateProfileResult
    data class PersistenceFailed(val error: DomainError) : UpdateProfileResult
}

/**
 * Valida y persiste la edición de nombre/username (docs/05_profile_settings
 * §4). Unicidad de `username` (resuelto §7.7): sin backend y con un único
 * usuario local por dispositivo, es trivialmente cierta; solo se valida
 * longitud/formato.
 */
class UpdateProfile(
    private val sessionRepository: SessionRepository,
    private val profileRepository: ProfileRepository,
) {
    suspend operator fun invoke(fullName: String, username: String): UpdateProfileResult {
        val trimmedName = fullName.trim()
        val trimmedUsername = username.trim()

        if (trimmedName.length !in FULL_NAME_LENGTH_RANGE) return UpdateProfileResult.InvalidFullName
        if (trimmedUsername.length !in USERNAME_LENGTH_RANGE) return UpdateProfileResult.InvalidUsername

        val session = sessionRepository.observeSession().filterNotNull().first()
        return when (val result = profileRepository.updateProfile(session.userId, trimmedName, trimmedUsername)) {
            is AppResult.Success -> UpdateProfileResult.Success(result.data)
            is AppResult.Failure -> UpdateProfileResult.PersistenceFailed(result.error)
        }
    }

    private companion object {
        val FULL_NAME_LENGTH_RANGE = 2..60
        val USERNAME_LENGTH_RANGE = 3..20
    }
}
