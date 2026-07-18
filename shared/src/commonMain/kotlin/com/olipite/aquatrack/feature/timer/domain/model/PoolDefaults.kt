package com.olipite.aquatrack.feature.timer.domain.model

/**
 * Longitud de piscina por defecto hasta que exista el ajuste real de
 * Configuración Deportiva (Fase 4, profile/settings). Placeholder honesto,
 * análogo al `nombreUsuario` placeholder de Fase 1: se sustituye sin tocar
 * dominio ni presentación cuando `SettingsRepository` exista.
 */
const val DEFAULT_POOL_LENGTH_METERS: Int = 25
