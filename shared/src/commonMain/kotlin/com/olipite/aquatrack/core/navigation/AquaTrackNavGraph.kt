package com.olipite.aquatrack.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.olipite.aquatrack.feature.profile.presentation.ProfileRoute
import com.olipite.aquatrack.feature.stats.presentation.MyStatsRoute
import com.olipite.aquatrack.feature.team.presentation.TeamRoute
import com.olipite.aquatrack.feature.timer.presentation.TimerRoute
import com.olipite.aquatrack.feature.times.presentation.MyTimesRoute

/**
 * Grafo de navegación raíz de AquaTrack. Rutas type-safe (destinos `@Serializable` +
 * `composable<T>` de Navigation Compose MP 2.9.2). Inicio en [Times].
 *
 * Las 5 páginas del plan maestro (`Times`, `Timer`, `Stats`, `Team`, `Profile`)
 * usan ya su UI real.
 */
@Composable
fun AquaTrackNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Times,
        modifier = modifier,
    ) {
        composable<Times> { entry ->
            MyTimesRoute(
                onIniciarSesion = { navController.navigate(Timer) },
                onVerProgreso = { navController.navigate(Stats) },
                // Sin pantalla de detalle de marca todavía (fuera de alcance de Fase 1).
                onAbrirMarca = { /* TODO: detalle de marca, fase futura */ },
                savedStateHandle = entry.savedStateHandle,
            )
        }
        composable<Stats> { entry -> MyStatsRoute(savedStateHandle = entry.savedStateHandle) }
        composable<Timer> { entry -> TimerRoute(savedStateHandle = entry.savedStateHandle) }
        composable<Team> { entry -> TeamRoute(savedStateHandle = entry.savedStateHandle) }
        composable<Profile> { entry -> ProfileRoute(savedStateHandle = entry.savedStateHandle) }
    }
}
