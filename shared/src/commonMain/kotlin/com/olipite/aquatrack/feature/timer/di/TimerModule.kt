package com.olipite.aquatrack.feature.timer.di

import com.olipite.aquatrack.feature.timer.domain.usecase.GetReferenciaModalidad
import com.olipite.aquatrack.feature.timer.domain.usecase.GuardarMarcaCronometrada
import com.olipite.aquatrack.feature.timer.presentation.TimerViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Módulo Koin de la feature timer (arquitectura.md §4). Reutiliza
 * `TimesRepository` (times) y `SessionRepository` (auth) ya registrados por sus
 * propios módulos; aquí solo se declaran los casos de uso propios y el
 * `ViewModel`.
 *
 * `TimerViewModel` se declara con la lambda explícita (no `viewModelOf`) porque
 * su último parámetro (`timeSource: TimeSource`) es un seam de test con valor
 * por defecto (`TimeSource.Monotonic`), no una dependencia de Koin: `viewModelOf`
 * usa la referencia al constructor y resuelve *todos* los parámetros vía `get()`
 * ignorando los valores por defecto de Kotlin, lo que lanzaba
 * `NoDefinitionFoundException` al no existir (ni deber existir) un binding para
 * `TimeSource` en ningún módulo.
 */
val timerModule: Module = module {
    factory { GetReferenciaModalidad(get(), get()) }
    factory { GuardarMarcaCronometrada(get(), get(), get()) }
    viewModel { TimerViewModel(get(), get(), get()) }
}
