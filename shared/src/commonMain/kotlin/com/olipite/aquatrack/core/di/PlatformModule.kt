package com.olipite.aquatrack.core.di

import org.koin.core.module.Module

/**
 * Módulo Koin con los bindings **dependientes de plataforma** (patrón
 * `expect/actual`, arquitectura.md §3): `Settings` y `DriverFactory`, que en
 * Android necesitan `Context` y en iOS no.
 *
 * `coreModule` (común) resuelve el resto (`DispatcherProvider`, la instancia de
 * `AquaTrackDatabase`) apoyándose en lo que aquí se declara.
 */
expect fun platformModule(): Module
