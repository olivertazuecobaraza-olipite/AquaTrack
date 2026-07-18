package com.olipite.aquatrack

import android.app.Application
import com.olipite.aquatrack.core.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

/**
 * Application de Android. Arranca Koin una sola vez (antes de que se cree
 * cualquier Activity), inyectando el `Context` de aplicación y el logger de
 * Android. `initKoin` es idempotente, por lo que una recreación no lo duplica.
 */
class AquaTrackApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidLogger()
            androidContext(this@AquaTrackApplication)
        }
    }
}
