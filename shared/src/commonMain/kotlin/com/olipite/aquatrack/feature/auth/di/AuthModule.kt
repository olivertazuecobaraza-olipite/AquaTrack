package com.olipite.aquatrack.feature.auth.di

import com.olipite.aquatrack.feature.auth.data.repository.SessionRepositoryImpl
import com.olipite.aquatrack.feature.auth.domain.repository.SessionRepository
import com.olipite.aquatrack.feature.auth.domain.usecase.GetOrCreateGuestSession
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Módulo Koin de la feature auth (un módulo por feature, arquitectura.md §4).
 *
 * Liga la interfaz de dominio a su implementación de datos. La dependencia
 * `Settings` la proveerá `coreModule` en la Fase 0.7; aquí se asume resoluble
 * por Koin (`get()`).
 */
val authModule: Module = module {
    single<SessionRepository> { SessionRepositoryImpl(get()) }
    factory { GetOrCreateGuestSession(get()) }
}
