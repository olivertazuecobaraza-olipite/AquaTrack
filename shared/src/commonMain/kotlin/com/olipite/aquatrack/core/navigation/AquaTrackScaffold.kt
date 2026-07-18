package com.olipite.aquatrack.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.olipite.aquatrack.core.ui.components.BottomNavBar
import com.olipite.aquatrack.core.ui.theme.notebookBackground

/**
 * Composable raíz de la app autenticada: el grafo de navegación de fondo con la barra de
 * navegación inferior **flotando encima** (ficha `design/common/common_barra_navegacion.md`:
 * "la barra permanece fija sobre el contenido; el contenido scrollea por debajo"). Por eso no se
 * usa `Scaffold(bottomBar = ...)` — reservaría espacio y empujaría el contenido en vez de flotar.
 *
 * En Fase 0.7 se invocará desde `MainActivity` (Android) y el `MainViewController` (iOS),
 * envuelto en `AquaTrackTheme { AquaTrackScaffold() }`. Aquí no se arranca Koin ni se toca el
 * entry point.
 */
@Composable
fun AquaTrackScaffold(
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Box(
        modifier = Modifier
            .fillMaxSize()
            .notebookBackground(),
    ) {
        AquaTrackNavGraph(
            navController = navController,
            modifier = Modifier.fillMaxSize(),
        )
        BottomNavBar(
            items = topLevelDestinations,
            isSelected = { destination ->
                currentDestination?.hierarchy?.any { it.hasRoute(destination.routeClass) } == true
            },
            onSelect = { destination ->
                val alreadySelected = currentDestination
                    ?.hierarchy
                    ?.any { it.hasRoute(destination.routeClass) } == true
                if (alreadySelected) {
                    // Re-tap sobre la pestaña activa: no navegar (evitaría apilar/animar una
                    // page "nueva" para el mismo destino). Se señaliza a la entry actual vía su
                    // propio `savedStateHandle` para que refresque sus datos y suba el scroll.
                    val handle = backStackEntry?.savedStateHandle
                    val current = handle?.get<Int>(TAB_RESELECTED_KEY) ?: 0
                    handle?.set(TAB_RESELECTED_KEY, current + 1)
                } else {
                    navController.navigate(destination.route) {
                        // Un solo backstack de nivel superior: volver al inicio guardando estado,
                        // sin apilar duplicados (patrón estándar de bottom navigation).
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                // Insets horizontales además del inferior: sin esto, en Android con
                // enableEdgeToEdge() el primer/último ítem quedan pegados al borde,
                // dentro de la franja de gesto "atrás" del sistema, y pierden toques.
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)),
        )
    }
}
