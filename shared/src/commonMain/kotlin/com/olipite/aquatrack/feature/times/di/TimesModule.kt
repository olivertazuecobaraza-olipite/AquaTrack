package com.olipite.aquatrack.feature.times.di

import com.olipite.aquatrack.feature.times.data.repository.TimesRepositoryImpl
import com.olipite.aquatrack.feature.times.domain.repository.TimesRepository
import com.olipite.aquatrack.feature.times.domain.usecase.DeleteMarca
import com.olipite.aquatrack.feature.times.domain.usecase.GetMyTimesDashboard
import com.olipite.aquatrack.feature.times.domain.usecase.ObserveMarcas
import com.olipite.aquatrack.feature.times.presentation.MyTimesViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Módulo Koin de la feature times (un módulo por feature, arquitectura.md §4).
 * Liga la interfaz de dominio a su implementación de datos; los casos de uso son
 * `factory` y el `ViewModel` se resuelve con `viewModelOf`. `AquaTrackDatabase`,
 * `DispatcherProvider`, `SessionRepository`, `CurrentDateProvider` y
 * `ProfileRepository` (Fase 4) los proveen `coreModule`, `authModule` y
 * `profileModule`.
 */
val timesModule: Module = module {
    single<TimesRepository> { TimesRepositoryImpl(get(), get()) }
    factory { ObserveMarcas(get()) }
    factory { DeleteMarca(get()) }
    factory { GetMyTimesDashboard(get(), get(), get(), get()) }
    viewModelOf(::MyTimesViewModel)
}
