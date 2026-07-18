package com.olipite.aquatrack.feature.profile

import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.core.common.DomainError
import com.olipite.aquatrack.feature.profile.domain.model.Goal
import com.olipite.aquatrack.feature.profile.domain.model.UserProfile
import com.olipite.aquatrack.feature.profile.domain.model.UserSettings
import com.olipite.aquatrack.feature.profile.domain.repository.GoalsRepository
import com.olipite.aquatrack.feature.profile.domain.repository.ProfileRepository
import com.olipite.aquatrack.feature.profile.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow

/**
 * Fakes escritos a mano (stack.md §6) para los tests de `profile`, y para
 * `GetMyTimesDashboardTest` (times), que ahora depende de [ProfileRepository]
 * (Fase 4, reconexión del nombre de usuario).
 */
internal fun defaultTestProfile(
    fullName: String = "Nadador",
    username: String = "invitado",
) = UserProfile(
    fullName = fullName,
    username = username,
    role = "Nadador",
    licenseNumber = null,
    teamName = null,
    avatarUrl = null,
)

internal class FakeProfileRepository(
    profile: UserProfile = defaultTestProfile(),
    private val error: Throwable? = null,
) : ProfileRepository {
    private val state = MutableStateFlow(profile)

    override fun observeProfile(userId: String): Flow<UserProfile> =
        if (error != null) flow { throw error } else state

    override suspend fun updateProfile(userId: String, fullName: String, username: String): AppResult<UserProfile> {
        val updated = state.value.copy(fullName = fullName, username = username)
        state.value = updated
        return AppResult.Success(updated)
    }
}

internal class FakeSettingsRepository(
    settings: UserSettings = UserSettings(),
    private val failNextUpdate: Boolean = false,
) : SettingsRepository {
    private val state = MutableStateFlow(settings)

    override fun observeSettings(userId: String): Flow<UserSettings> = state

    override suspend fun updateSettings(userId: String, settings: UserSettings): AppResult<UserSettings> {
        if (failNextUpdate) {
            return AppResult.Failure(DomainError.Storage("fake failure"))
        }
        state.value = settings
        return AppResult.Success(settings)
    }
}

internal class FakeGoalsRepository(
    private val goals: List<Goal> = emptyList(),
) : GoalsRepository {
    override fun observeGoals(userId: String): Flow<List<Goal>> = MutableStateFlow(goals)
}
