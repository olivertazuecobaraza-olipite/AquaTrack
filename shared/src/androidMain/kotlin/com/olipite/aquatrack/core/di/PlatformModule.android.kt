package com.olipite.aquatrack.core.di

import android.content.Context
import com.olipite.aquatrack.core.database.DriverFactory
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Android: `Settings` respaldado por `SharedPreferences` y `DriverFactory` con
 * el `Context` de aplicación que inyecta `androidContext()` (arranque en
 * `AquaTrackApplication`).
 */
actual fun platformModule(): Module = module {
    single<Settings> {
        val prefs = androidContext()
            .getSharedPreferences(SETTINGS_NAME, Context.MODE_PRIVATE)
        SharedPreferencesSettings(prefs)
    }
    single { DriverFactory(androidContext()) }
}

private const val SETTINGS_NAME = "aquatrack.settings"
