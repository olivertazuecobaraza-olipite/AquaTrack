package com.olipite.aquatrack.core.navigation

/**
 * Clave en `NavBackStackEntry.savedStateHandle` usada para señalizar un re-tap sobre la
 * pestaña ya activa de la barra de navegación (ver `AquaTrackScaffold.onSelect`). El valor
 * es un contador que se incrementa en cada re-tap; cada `*Route` lo observa para refrescar
 * sus datos y subir el scroll arriba del todo, en vez de navegar/animar una page nueva.
 */
const val TAB_RESELECTED_KEY = "tabReselected"
