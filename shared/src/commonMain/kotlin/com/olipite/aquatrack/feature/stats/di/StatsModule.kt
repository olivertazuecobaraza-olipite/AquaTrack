package com.olipite.aquatrack.feature.stats.di

import com.olipite.aquatrack.feature.stats.domain.usecase.CalcularEstadisticas
import com.olipite.aquatrack.feature.stats.domain.usecase.ObserveMarcasDeSesion
import com.olipite.aquatrack.feature.stats.presentation.MyStatsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Módulo Koin de la feature stats (arquitectura.md §4). Reutiliza
 * `TimesRepository` (times) y `SessionRepository` (auth) ya registrados por sus
 * propios módulos.
 */
val statsModule: Module = module {
    factory { ObserveMarcasDeSesion(get(), get()) }
    factory { CalcularEstadisticas() }
    viewModelOf(::MyStatsViewModel)
}
