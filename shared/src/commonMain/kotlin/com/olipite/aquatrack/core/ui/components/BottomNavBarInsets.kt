package com.olipite.aquatrack.core.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults

/**
 * Hueco inferior que debe reservar cualquier contenedor con scroll para que su
 * último elemento no quede oculto tras `BottomNavBar` (flota sin reservar espacio
 * de layout, ver `AquaTrackScaffold` y `common_barra_navegacion.md`). Suma el alto
 * visual fijo de la barra, el inset `safeDrawing` real del dispositivo (gesto/home
 * indicator, la misma fuente que usa la propia barra para posicionarse) y un
 * margen de respiro [extra] antes del primer elemento tapado.
 *
 * Toda pantalla nueva con scroll debe usar este helper como `bottom` de su
 * `contentPadding`/`padding`, en vez de reinventar la fórmula.
 */
@Composable
fun bottomNavBarContentPadding(extra: Dp = AquaTrackTheme.spacing.s3): Dp =
    DoodleDefaults.bottomNavBarHeight +
        WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding() +
        extra
