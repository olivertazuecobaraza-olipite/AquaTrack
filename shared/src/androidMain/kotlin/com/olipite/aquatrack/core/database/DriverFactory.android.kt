package com.olipite.aquatrack.core.database

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

/**
 * Android: driver respaldado por SQLite del sistema. El [context] lo inyecta
 * Koin (`coreModule`) desde `androidApp` en la Fase 0.7.
 */
actual class DriverFactory(private val context: Context) {

    actual fun createDriver(): SqlDriver =
        AndroidSqliteDriver(
            schema = AquaTrackDatabase.Schema,
            context = context,
            name = AQUATRACK_DB_NAME,
        )
}
