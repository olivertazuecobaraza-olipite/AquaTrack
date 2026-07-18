package com.olipite.aquatrack.core.di

import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import org.koin.mp.KoinPlatform

/**
 * Arranca Koin con [appModule]. Es **idempotente**: si el contenedor ya está
 * iniciado no hace nada, de modo que puede llamarse sin peligro desde ambos
 * entry points (recreación de Activity en Android, reentradas en iOS).
 *
 * @param appDeclaration configuración adicional específica de plataforma
 *   (p. ej. `androidContext` / `androidLogger`), vacía por defecto.
 */
fun initKoin(appDeclaration: KoinAppDeclaration = {}) {
    if (KoinPlatform.getKoinOrNull() != null) return
    startKoin {
        appDeclaration(this)
        modules(appModule())
    }
}
