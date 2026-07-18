package com.olipite.aquatrack.feature.times.domain.model

/**
 * Estilo de nado de una marca. Modelo central de dominio, reutilizado por las
 * features stats / timer / team (ver docs/01_my_times §3).
 *
 * El nombre de cada constante (`name`/`valueOf`) es el valor canónico que se
 * persiste en la BD (columna `estilo`); no cambiar sin una migración.
 */
enum class Estilo {
    LIBRE,
    ESPALDA,
    BRAZA,
    MARIPOSA,
    ESTILOS,
}
