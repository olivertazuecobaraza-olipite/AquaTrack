package com.olipite.aquatrack.core.di

import com.olipite.aquatrack.core.app.AppViewModel
import com.olipite.aquatrack.core.common.CurrentDateProvider
import com.olipite.aquatrack.core.common.DefaultDispatcherProvider
import com.olipite.aquatrack.core.common.DispatcherProvider
import com.olipite.aquatrack.core.common.SystemCurrentDateProvider
import com.olipite.aquatrack.core.database.AquaTrackDatabase
import com.olipite.aquatrack.core.database.DriverFactory
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Módulo Koin transversal (core). Provee lo compartido por todas las features:
 * el [DispatcherProvider], la base de datos [AquaTrackDatabase] y el
 * [AppViewModel] de arranque. Los bindings dependientes de plataforma
 * (`Settings`, [DriverFactory]) los aporta [platformModule].
 */
val coreModule: Module = module {
    single<DispatcherProvider> { DefaultDispatcherProvider() }

    // Fecha actual inyectable (determinismo en tests); la comparten times/stats/timer.
    single<CurrentDateProvider> { SystemCurrentDateProvider() }

    // Fuente única de la BD: un driver por app (arquitectura.md §4).
    single { AquaTrackDatabase(get<DriverFactory>().createDriver()) }

    // ViewModel de arranque (bootstrap de sesión invitado).
    viewModelOf(::AppViewModel)
}
