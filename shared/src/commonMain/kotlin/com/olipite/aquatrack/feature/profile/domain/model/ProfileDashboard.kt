package com.olipite.aquatrack.feature.profile.domain.model

/** Resultado agregado de la pantalla Perfil (docs/05_profile_settings §6). */
data class ProfileDashboard(
    val user: UserProfile,
    val quickHistory: QuickHistory,
    val goals: List<Goal>,
    val settings: UserSettings,
)
