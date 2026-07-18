package com.olipite.aquatrack.feature.times.domain.usecase

import com.olipite.aquatrack.core.common.CurrentDateProvider
import com.olipite.aquatrack.feature.auth.domain.model.Session
import com.olipite.aquatrack.feature.profile.FakeProfileRepository
import com.olipite.aquatrack.feature.times.FakeSessionRepository
import com.olipite.aquatrack.feature.times.FakeTimesRepository
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.marca
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GetMyTimesDashboardTest {

    private val hoy = LocalDate(2026, 7, 8)
    private val fechaProvider = CurrentDateProvider { hoy }

    private fun useCase(marcas: List<com.olipite.aquatrack.feature.times.domain.model.Marca>) =
        GetMyTimesDashboard(
            sessionRepository = FakeSessionRepository(Session(userId = "u1")),
            timesRepository = FakeTimesRepository(marcas),
            profileRepository = FakeProfileRepository(),
            currentDateProvider = fechaProvider,
        )

    @Test
    fun combina_sesion_y_marcas_en_el_dashboard() = runTest {
        val marcas = listOf(
            marca("a", Estilo.LIBRE, 100, 65, LocalDate(2026, 7, 5)), // este mes
            marca("b", Estilo.LIBRE, 100, 70, LocalDate(2026, 6, 20)), // mes pasado
        )

        val dashboard = useCase(marcas).invoke().first()

        assertEquals("Nadador", dashboard.nombreUsuario)
        assertNull(dashboard.equipo)
        // Solo una marca cae en el mes en curso (julio 2026).
        assertEquals(1, dashboard.kpis.sesionesEsteMes)
        // Mejor tiempo global = menor duración.
        assertEquals("a", dashboard.kpis.mejorTiempo?.id)
        assertEquals(2, dashboard.sesionesRecientes.size)
    }

    @Test
    fun sin_marcas_kpis_vacios() = runTest {
        val dashboard = useCase(emptyList()).invoke().first()

        assertNull(dashboard.kpis.mejorTiempo)
        assertEquals(0, dashboard.kpis.sesionesEsteMes)
        assertEquals(0, dashboard.sesionesRecientes.size)
    }

    @Test
    fun recientes_se_limitan_a_cuatro() = runTest {
        val marcas = (1..6).map { marca("m$it", Estilo.LIBRE, 100, 60 + it, LocalDate(2026, 7, it)) }

        val dashboard = useCase(marcas).invoke().first()

        assertEquals(4, dashboard.sesionesRecientes.size)
    }
}
