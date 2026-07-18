package com.olipite.aquatrack.feature.profile.domain.model

/**
 * Nivel de visibilidad de las marcas del usuario (docs/05_profile_settings
 * §5.3, resuelto 2026-07-08: se mantiene el selector de 3 niveles, no se
 * degrada a `Boolean`). Lo consumirá `team` en Fase 5 para las reglas de
 * acceso a marcas de un integrante.
 */
enum class ShowTimesMode { PUBLIC, TEAM_ONLY, PRIVATE }
