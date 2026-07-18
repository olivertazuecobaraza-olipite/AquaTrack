package com.olipite.aquatrack.core.navigation

import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.ic_nav_settings
import aquatrack.shared.generated.resources.ic_nav_stats
import aquatrack.shared.generated.resources.ic_nav_team
import aquatrack.shared.generated.resources.ic_nav_times
import aquatrack.shared.generated.resources.ic_nav_timer
import aquatrack.shared.generated.resources.nav_settings
import aquatrack.shared.generated.resources.nav_stats
import aquatrack.shared.generated.resources.nav_team
import aquatrack.shared.generated.resources.nav_times
import aquatrack.shared.generated.resources.nav_timer
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import kotlin.reflect.KClass

/**
 * Descriptor de un destino de la barra de navegación inferior (ficha
 * `design/common/common_barra_navegacion.md`).
 *
 * @param route      objeto `@Serializable` para `navigate(route)`.
 * @param routeClass clase de la ruta, para detectar el destino activo con `NavDestination.hasRoute`.
 * @param labelRes   etiqueta visible (solo en el destino activo).
 * @param iconRes    icono doodle (Android Vector Drawable compartido vía Compose Resources).
 */
data class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    val labelRes: StringResource,
    val iconRes: DrawableResource,
)

/** Orden fijo de izquierda a derecha según la ficha de la barra de navegación. */
val topLevelDestinations: List<TopLevelDestination> = listOf(
    TopLevelDestination(Times, Times::class, Res.string.nav_times, Res.drawable.ic_nav_times),
    TopLevelDestination(Stats, Stats::class, Res.string.nav_stats, Res.drawable.ic_nav_stats),
    TopLevelDestination(Timer, Timer::class, Res.string.nav_timer, Res.drawable.ic_nav_timer),
    TopLevelDestination(Team, Team::class, Res.string.nav_team, Res.drawable.ic_nav_team),
    TopLevelDestination(Profile, Profile::class, Res.string.nav_settings, Res.drawable.ic_nav_settings),
)
