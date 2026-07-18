package com.olipite.aquatrack.feature.profile.presentation

import com.olipite.aquatrack.feature.profile.domain.model.Goal
import com.olipite.aquatrack.feature.profile.domain.model.ProfileSection
import com.olipite.aquatrack.feature.profile.domain.model.QuickHistory
import com.olipite.aquatrack.feature.profile.domain.model.UserProfile
import com.olipite.aquatrack.feature.profile.domain.model.UserSettings

/**
 * Estado de UI de Perfil (docs/05_profile_settings §6). Como en `timer`, no
 * hay `Empty` de pantalla completa: el perfil siempre existe (valores por
 * defecto locales) y cada dato ausente (avatar/licencia/equipo/objetivos) es
 * inline dentro de `Content`, no un estado de pantalla distinto.
 */
sealed interface ProfileUiState {

    data object Loading : ProfileUiState

    data class Content(
        val user: UserProfile,
        val quickHistory: QuickHistory,
        val goals: List<Goal>,
        val settings: UserSettings,
        val isEditing: Boolean = false,
        val editName: String = "",
        val editUsername: String = "",
        val editFullNameError: Boolean = false,
        val editUsernameError: Boolean = false,
        val isSaving: Boolean = false,
        val showAvatarPreview: Boolean = false,
        val openSections: Set<ProfileSection> = setOf(ProfileSection.OBJECTIVES),
        val settingsErrorVisible: Boolean = false,
    ) : ProfileUiState

    data object Error : ProfileUiState
}
