package com.olipite.aquatrack.core.common

/**
 * Errores de dominio de AquaTrack. Es la traducción, en la frontera de la capa
 * `data`, de cualquier excepción de infraestructura (BD, settings, etc.) a un
 * valor de negocio (ver rules.md §2.3 y arquitectura.md).
 *
 * Se consume con `when` exhaustivo, sin `else` que oculte casos nuevos.
 */
sealed interface DomainError {

    /** Mensaje técnico opcional, útil para logging; no es texto de UI. */
    val message: String?

    /** Fallo de persistencia local (SQLDelight o multiplatform-settings). */
    data class Storage(override val message: String? = null) : DomainError

    /** Datos de entrada o estado que no cumplen una invariante de negocio. */
    data class Validation(override val message: String? = null) : DomainError

    /** Fallo no clasificado; último recurso al traducir una excepción. */
    data class Unknown(override val message: String? = null) : DomainError
}
