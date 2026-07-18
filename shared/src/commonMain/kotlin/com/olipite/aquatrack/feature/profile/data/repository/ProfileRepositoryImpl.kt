package com.olipite.aquatrack.feature.profile.data.repository

import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.core.common.runCatchingStorage
import com.olipite.aquatrack.feature.profile.domain.model.UserProfile
import com.olipite.aquatrack.feature.profile.domain.repository.ProfileRepository
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Implementación local de [ProfileRepository] sobre multiplatform-settings.
 * El perfil es un único registro por dispositivo (no hay multi-cuenta
 * todavía): las claves no se namespacean por `userId`, igual que la sesión
 * invitado en sí misma no lo hace.
 *
 * `role` es un texto fijo (sin sistema de roles todavía, Fase 5) y
 * `licenseNumber`/`teamName` siempre `null` (datos federativos/de equipo
 * inexistentes en modo invitado, docs/05_profile_settings §2).
 */
internal class ProfileRepositoryImpl(
    private val settings: Settings,
) : ProfileRepository {

    private val profileState: MutableStateFlow<UserProfile> = MutableStateFlow(readProfile())

    override fun observeProfile(userId: String): Flow<UserProfile> = profileState.asStateFlow()

    override suspend fun updateProfile(userId: String, fullName: String, username: String): AppResult<UserProfile> =
        runCatchingStorage {
            settings.putString(KEY_FULL_NAME, fullName)
            settings.putString(KEY_USERNAME, username)
            profileState.value.copy(fullName = fullName, username = username).also { profileState.value = it }
        }

    private fun readProfile(): UserProfile = UserProfile(
        fullName = settings.getStringOrNull(KEY_FULL_NAME) ?: DEFAULT_FULL_NAME,
        username = settings.getStringOrNull(KEY_USERNAME) ?: DEFAULT_USERNAME,
        role = FIXED_ROLE,
        licenseNumber = null,
        teamName = null,
        avatarUrl = settings.getStringOrNull(KEY_AVATAR_URL),
    )

    private companion object {
        const val KEY_FULL_NAME = "profile.fullName"
        const val KEY_USERNAME = "profile.username"
        const val KEY_AVATAR_URL = "profile.avatarUrl"
        const val DEFAULT_FULL_NAME = "Nadador"
        const val DEFAULT_USERNAME = "invitado"
        const val FIXED_ROLE = "Nadador"
    }
}
