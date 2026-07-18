package com.olipite.aquatrack.feature.timer.domain.usecase

import com.olipite.aquatrack.feature.auth.domain.model.Session
import com.olipite.aquatrack.feature.times.FakeSessionRepository
import com.olipite.aquatrack.feature.times.FakeTimesRepository
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.marca
import com.olipite.aquatrack.feature.timer.domain.model.SeleccionModalidad
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds

class GetReferenciaModalidadTest {

    private fun useCase(marcas: List<com.olipite.aquatrack.feature.times.domain.model.Marca>) =
        GetReferenciaModalidad(
            sessionRepository = FakeSessionRepository(Session(userId = "u1")),
            timesRepository = FakeTimesRepository(marcas),
        )

    @Test
    fun sin_marcas_de_la_modalidad_devuelve_nulos() = runTest {
        val referencia = useCase(emptyList())(SeleccionModalidad(Estilo.LIBRE, 100))

        assertNull(referencia.personalBest)
        assertNull(referencia.promedio)
    }

    @Test
    fun calcula_pb_y_promedio_solo_de_la_modalidad_seleccionada() = runTest {
        val marcas = listOf(
            marca("a", Estilo.LIBRE, dist = 100, segundos = 70, fecha = LocalDate(2026, 6, 1)),
            marca("b", Estilo.LIBRE, dist = 100, segundos = 60, fecha = LocalDate(2026, 6, 2)),
            // Otra modalidad: no debe afectar al cálculo.
            marca("c", Estilo.ESPALDA, dist = 100, segundos = 50, fecha = LocalDate(2026, 6, 3)),
        )

        val referencia = useCase(marcas)(SeleccionModalidad(Estilo.LIBRE, 100))

        assertEquals(60.seconds, referencia.personalBest)
        assertEquals(65.seconds, referencia.promedio) // (70+60)/2
    }
}
