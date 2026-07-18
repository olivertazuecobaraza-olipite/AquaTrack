package com.olipite.aquatrack.feature.profile.domain.repository

import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.feature.profile.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acceso a la matriz de ajustes (docs/05_profile_settings §5).
 * Persistida con multiplatform-settings (ajustes, no datos de dominio).
 */
interface SettingsRepository {

    fun observeSettings(userId: String): Flow<UserSettings>

    /**
     * Persiste una instantánea completa de [settings]. El `ViewModel` aplica
     * el cambio de forma optimista y revierte si esta llamada falla (spec §6).
     */
    suspend fun updateSettings(userId: String, settings: UserSettings): AppResult<UserSettings>
}
