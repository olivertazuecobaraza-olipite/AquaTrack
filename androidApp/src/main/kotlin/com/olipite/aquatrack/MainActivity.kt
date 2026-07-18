package com.olipite.aquatrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.olipite.aquatrack.core.app.AppRoot
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme

/**
 * Entry point de la UI en Android. Koin ya está arrancado en
 * [AquaTrackApplication]; aquí solo se fija el contenido Compose bajo el theme.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            AquaTrackTheme {
                AppRoot()
            }
        }
    }
}
