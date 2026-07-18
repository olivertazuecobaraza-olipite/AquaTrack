package com.olipite.aquatrack.feature.profile.data.repository

import com.olipite.aquatrack.feature.profile.domain.model.Goal
import com.olipite.aquatrack.feature.profile.domain.repository.GoalsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Implementación trivial de [GoalsRepository] (docs/05_profile_settings §7.3,
 * resuelto): no existe ninguna feature de creación de objetivos en el
 * proyecto, así que siempre observa una lista vacía. Sustituir por una
 * implementación real (SQLDelight) cuando esa feature exista, sin tocar
 * dominio ni presentación.
 */
internal class GoalsRepositoryImpl : GoalsRepository {
    override fun observeGoals(userId: String): Flow<List<Goal>> = flowOf(emptyList())
}
