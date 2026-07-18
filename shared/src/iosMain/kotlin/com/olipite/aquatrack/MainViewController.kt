package com.olipite.aquatrack

import androidx.compose.ui.window.ComposeUIViewController
import com.olipite.aquatrack.core.app.AppRoot
import com.olipite.aquatrack.core.di.initKoin
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import platform.UIKit.UIViewController

/**
 * Entry point de la UI en iOS. Arranca Koin de forma idempotente (sin `Context`,
 * a diferencia de Android) y devuelve el controlador Compose con la UI raíz.
 */
fun MainViewController(): UIViewController {
    initKoin()
    return ComposeUIViewController {
        AquaTrackTheme {
            AppRoot()
        }
    }
}
