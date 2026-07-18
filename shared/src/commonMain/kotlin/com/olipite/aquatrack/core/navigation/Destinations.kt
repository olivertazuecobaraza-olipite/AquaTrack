package com.olipite.aquatrack.core.navigation

import kotlinx.serialization.Serializable

/**
 * Destinos de nivel superior de la app, type-safe (Navigation Compose MP 2.9.2).
 *
 * Son objetos `@Serializable` sin parámetros: reglas §3.6 — nunca se pasan objetos de dominio
 * por la ruta, solo identificadores. Cuando una pantalla de detalle necesite un id, se modelará
 * como `@Serializable data class` con ese id primitivo.
 */
@Serializable
object Times

@Serializable
object Stats

@Serializable
object Timer

@Serializable
object Team

@Serializable
object Profile
