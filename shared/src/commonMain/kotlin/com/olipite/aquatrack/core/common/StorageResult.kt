package com.olipite.aquatrack.core.common

/**
 * Ejecuta [block] capturando cualquier excepción de persistencia (SQLDelight,
 * multiplatform-settings) y traduciéndola a [DomainError.Storage] (rules.md
 * §2.3: las excepciones se capturan en la frontera `data`, nunca se propagan
 * como control de flujo). Compartido por los repositorios sobre
 * multiplatform-settings (sesión, perfil, ajustes) para no repetir el mismo
 * `try/catch` en cada uno.
 */
inline fun <T> runCatchingStorage(block: () -> T): AppResult<T> =
    try {
        AppResult.Success(block())
    } catch (e: Exception) {
        AppResult.Failure(DomainError.Storage(e.message))
    }
