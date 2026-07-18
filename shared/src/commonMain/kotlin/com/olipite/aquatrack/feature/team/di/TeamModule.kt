package com.olipite.aquatrack.feature.team.di

import com.olipite.aquatrack.feature.team.data.repository.TeamRepositoryImpl
import com.olipite.aquatrack.feature.team.domain.repository.TeamRepository
import com.olipite.aquatrack.feature.team.domain.usecase.AddTeamMember
import com.olipite.aquatrack.feature.team.domain.usecase.CanViewTimeRecordsUseCase
import com.olipite.aquatrack.feature.team.domain.usecase.CreateTeam
import com.olipite.aquatrack.feature.team.domain.usecase.DeleteMemberMark
import com.olipite.aquatrack.feature.team.domain.usecase.GetTeamRanking
import com.olipite.aquatrack.feature.team.domain.usecase.ObserveTeamMembers
import com.olipite.aquatrack.feature.team.domain.usecase.ObserveTeamMembership
import com.olipite.aquatrack.feature.team.domain.usecase.RecordMemberMark
import com.olipite.aquatrack.feature.team.presentation.TeamViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Módulo Koin de la feature team (arquitectura.md §4). Reutiliza
 * `SessionRepository` (auth), `ProfileRepository` (profile) y
 * `TimesRepository`+`ObserveMarcas` (times) ya registrados por sus módulos.
 */
val teamModule: Module = module {
    single<TeamRepository> { TeamRepositoryImpl(get(), get()) }
    factory { ObserveTeamMembership(get(), get()) }
    factory { ObserveTeamMembers(get()) }
    factory { CreateTeam(get(), get(), get()) }
    factory { AddTeamMember(get()) }
    factory { CanViewTimeRecordsUseCase() }
    factory { GetTeamRanking(get(), get()) }
    factory { RecordMemberMark(get(), get()) }
    factory { DeleteMemberMark(get()) }
    viewModelOf(::TeamViewModel)
}
