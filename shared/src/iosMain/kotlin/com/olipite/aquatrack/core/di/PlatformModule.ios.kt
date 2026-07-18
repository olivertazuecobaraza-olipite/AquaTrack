package com.olipite.aquatrack.core.di

import com.olipite.aquatrack.core.database.DriverFactory
import com.russhwolf.settings.NSUserDefaultsSettings
import com.russhwolf.settings.Settings
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSUserDefaults

/**
 * iOS: `Settings` respaldado por `NSUserDefaults` y `DriverFactory` nativo
 * (sin `Context`).
 */
actual fun platformModule(): Module = module {
    single<Settings> { NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults) }
    single { DriverFactory() }
}
