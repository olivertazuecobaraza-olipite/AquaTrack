package com.olipite.aquatrack.core.common

import kotlinx.coroutines.CoroutineDispatcher

/**
 * Fake escrito a mano (stack.md §6, sin librerías de mocking) que enruta los
 * tres dispatchers al mismo [CoroutineDispatcher] de test, para ejecuciones
 * deterministas con `runTest`.
 */
class TestDispatcherProvider(
    private val dispatcher: CoroutineDispatcher,
) : DispatcherProvider {
    override val main: CoroutineDispatcher = dispatcher
    override val io: CoroutineDispatcher = dispatcher
    override val default: CoroutineDispatcher = dispatcher
}
