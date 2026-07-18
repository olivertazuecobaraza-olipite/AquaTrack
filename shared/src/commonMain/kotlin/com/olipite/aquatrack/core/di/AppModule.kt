package com.olipite.aquatrack.core.di

import com.olipite.aquatrack.feature.auth.di.authModule
import com.olipite.aquatrack.feature.profile.di.profileModule
import com.olipite.aquatrack.feature.stats.di.statsModule
import com.olipite.aquatrack.feature.team.di.teamModule
import com.olipite.aquatrack.feature.timer.di.timerModule
import com.olipite.aquatrack.feature.times.di.timesModule
import org.koin.core.module.Module

/**
 * Agrega todos los módulos Koin de la app: el módulo de plataforma, el core y
 * los de cada feature. El entry point (`androidApp` / `iosApp`) arranca Koin con
 * esta lista vía [initKoin].
 *
 * `profileModule` se declara antes que `timesModule` en la lista porque
 * `GetMyTimesDashboard` (times) depende de `ProfileRepository` (profile); Koin
 * resuelve el grafo completo de forma perezosa, así que el orden de la lista no
 * es estrictamente necesario, pero se mantiene así por claridad de lectura.
 *
 * Las 5 páginas del plan maestro quedan completas con `teamModule` (Fase 5).
 */
fun appModule(): List<Module> = listOf(
    platformModule(),
    coreModule,
    authModule,
    profileModule,
    timesModule,
    timerModule,
    statsModule,
    teamModule,
)
