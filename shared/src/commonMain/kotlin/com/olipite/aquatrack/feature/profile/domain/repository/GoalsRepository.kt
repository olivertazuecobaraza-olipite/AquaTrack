package com.olipite.aquatrack.feature.profile.domain.repository

import com.olipite.aquatrack.feature.profile.domain.model.Goal
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acceso a los objetivos del nadador. Solo lectura en esta
 * pantalla (docs/05_profile_settings §7.3, resuelto): no existe ninguna
 * feature de creación de objetivos en el proyecto, así que la implementación
 * de esta fase siempre observa una lista vacía. La interfaz queda lista para
 * cuando exista esa feature, sin tocar dominio ni presentación.
 */
interface GoalsRepository {
    fun observeGoals(userId: String): Flow<List<Goal>>
}
