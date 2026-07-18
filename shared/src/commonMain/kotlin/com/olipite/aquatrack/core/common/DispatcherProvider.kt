package com.olipite.aquatrack.core.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Proveedor de [CoroutineDispatcher] inyectable. Se usa en lugar de referenciar
 * `Dispatchers.IO`/`Default` directamente (rules.md §2.5) para que los tests
 * sustituyan los dispatchers por `TestDispatcher` y sean deterministas.
 */
interface DispatcherProvider {

    /** Hilo principal; para actualizar estado observado por la UI. */
    val main: CoroutineDispatcher

    /** Operaciones de E/S (BD, settings, red futura). */
    val io: CoroutineDispatcher

    /** Trabajo intensivo de CPU (cálculos de estadísticas, etc.). */
    val default: CoroutineDispatcher
}

/**
 * Implementación por defecto respaldada por [Dispatchers]. En `commonMain` no
 * existe `Dispatchers.IO`; se mapea a [Dispatchers.Default], que es el
 * comportamiento multiplataforma esperado para trabajo de E/S en KMP.
 */
class DefaultDispatcherProvider : DispatcherProvider {
    override val main: CoroutineDispatcher = Dispatchers.Main
    override val io: CoroutineDispatcher = Dispatchers.Default
    override val default: CoroutineDispatcher = Dispatchers.Default
}
