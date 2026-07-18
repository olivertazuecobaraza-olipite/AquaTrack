package com.olipite.aquatrack.core.common

/**
 * Genera un identificador único aleatorio en formato UUID v4 (comportamiento,
 * no implementación: cada plataforma usa su fuente de aleatoriedad nativa).
 *
 * Se resuelve con `expect/actual` (rules.md §2.8) por ser lo mínimo dependiente
 * de plataforma; no añade dependencias fuera del stack.
 */
expect fun randomUuid(): String
