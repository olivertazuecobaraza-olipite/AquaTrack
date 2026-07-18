package com.olipite.aquatrack.feature.profile.di

import com.olipite.aquatrack.feature.profile.data.repository.GoalsRepositoryImpl
import com.olipite.aquatrack.feature.profile.data.repository.ProfileRepositoryImpl
import com.olipite.aquatrack.feature.profile.data.repository.SettingsRepositoryImpl
import com.olipite.aquatrack.feature.profile.domain.repository.GoalsRepository
import com.olipite.aquatrack.feature.profile.domain.repository.ProfileRepository
import com.olipite.aquatrack.feature.profile.domain.repository.SettingsRepository
import com.olipite.aquatrack.feature.profile.domain.usecase.ObserveProfileDashboard
import com.olipite.aquatrack.feature.profile.domain.usecase.UpdateProfile
import com.olipite.aquatrack.feature.profile.domain.usecase.UpdateSettings
import com.olipite.aquatrack.feature.profile.presentation.ProfileViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Módulo Koin de la feature profile (arquitectura.md §4). `SettingsRepository`
 * lo consumirá `timer` (poolSize/filtro favorito) en un futuro cambio de
 * reconexión, como ya se hizo con `ProfileRepository` en `times` (Fase 1).
 */
val profileModule: Module = module {
    single<ProfileRepository> { ProfileRepositoryImpl(get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    single<GoalsRepository> { GoalsRepositoryImpl() }
    factory { ObserveProfileDashboard(get(), get(), get(), get(), get()) }
    factory { UpdateProfile(get(), get()) }
    factory { UpdateSettings(get(), get()) }
    viewModelOf(::ProfileViewModel)
}
