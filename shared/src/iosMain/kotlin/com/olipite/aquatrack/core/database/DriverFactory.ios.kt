package com.olipite.aquatrack.core.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver

/**
 * iOS: driver nativo de SQLDelight sobre SQLite del sistema. No requiere
 * `context`; el `actual class` no toma parámetros.
 */
actual class DriverFactory {

    actual fun createDriver(): SqlDriver =
        NativeSqliteDriver(
            schema = AquaTrackDatabase.Schema,
            name = AQUATRACK_DB_NAME,
        )
}
