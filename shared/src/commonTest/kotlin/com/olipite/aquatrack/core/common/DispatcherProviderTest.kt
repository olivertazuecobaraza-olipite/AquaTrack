package com.olipite.aquatrack.core.common

import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class DispatcherProviderTest {

    @Test
    fun testDispatcherProvider_routesAllDispatchersToTheSameTestDispatcher() {
        val testDispatcher = StandardTestDispatcher()
        val provider = TestDispatcherProvider(testDispatcher)

        assertSame(testDispatcher, provider.main)
        assertSame(testDispatcher, provider.io)
        assertSame(testDispatcher, provider.default)
    }

    @Test
    fun testDispatcherProvider_executesWorkOnTheInjectedDispatcher() = runTest {
        val provider = TestDispatcherProvider(StandardTestDispatcher(testScheduler))

        var executed = false
        withContext(provider.io) { executed = true }

        assertTrue(executed)
    }

    @Test
    fun defaultDispatcherProvider_exposesNonNullDispatchers() {
        val provider = DefaultDispatcherProvider()
        // io se mapea a Default en KMP (no existe Dispatchers.IO en commonMain).
        assertEquals(provider.default, provider.io)
    }
}
