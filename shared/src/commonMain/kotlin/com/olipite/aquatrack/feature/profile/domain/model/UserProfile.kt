package com.olipite.aquatrack.feature.profile.domain.model

/**
 * Perfil del usuario local (docs/05_profile_settings §2). `licenseNumber` y
 * `teamName` son datos federativos/de equipo: hoy siempre `null` en modo
 * invitado (no hay backend ni feature `team` todavía, Fase 5). `role` es un
 * texto fijo mientras no exista un sistema de roles multi-usuario (ese llega
 * con `team`); no se modela como enum para no anticipar `TeamRole`.
 */
data class UserProfile(
    val fullName: String,
    val username: String,
    val role: String,
    val licenseNumber: String?,
    val teamName: String?,
    val avatarUrl: String?,
)
