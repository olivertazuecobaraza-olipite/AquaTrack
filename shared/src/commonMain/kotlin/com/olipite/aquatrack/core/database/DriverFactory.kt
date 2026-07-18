package com.olipite.aquatrack.core.database

import app.cash.sqldelight.db.SqlDriver

/**
 * Factory `expect/actual` que crea el [SqlDriver] de SQLDelight por plataforma
 * (patrón Factory, rules.md; arquitectura.md §3). Cada `actual` conoce su driver
 * nativo (Android / iOS) sin filtrar ese detalle a `domain` ni `presentation`.
 */
expect class DriverFactory {

    /** Crea el driver ya ligado al esquema de [AquaTrackDatabase]. */
    fun createDriver(): SqlDriver
}

/** Nombre del fichero de base de datos local, común a todas las plataformas. */
internal const val AQUATRACK_DB_NAME = "aquatrack.db"
