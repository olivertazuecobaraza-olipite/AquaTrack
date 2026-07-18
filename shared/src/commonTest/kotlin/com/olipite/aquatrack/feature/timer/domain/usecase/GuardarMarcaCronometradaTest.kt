package com.olipite.aquatrack.feature.timer.domain.usecase

import com.olipite.aquatrack.core.common.CurrentDateProvider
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
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class GuardarMarcaCronometradaTest {

    private val hoy = LocalDate(2026, 7, 8)
    private val fechaProvider = CurrentDateProvider { hoy }

    @Test
    fun crea_marca_con_los_campos_de_la_modalidad_y_largos_estructural() = runTest {
        val timesRepository = FakeTimesRepository()
        val useCase = GuardarMarcaCronometrada(
            sessionRepository = FakeSessionRepository(Session(userId = "u1")),
            timesRepository = timesRepository,
            currentDateProvider = fechaProvider,
        )
        val modalidad = SeleccionModalidad(estilo = Estilo.ESPALDA, distanciaMetros = 100)

        val guardada = useCase(modalidad, 65.seconds)

        assertEquals(Estilo.ESPALDA, guardada.estilo)
        assertEquals(100, guardada.distanciaMetros)
        assertEquals(4, guardada.largos) // 100/25, estructural, no cuenta de "Largo" pulsados
        assertEquals(hoy, guardada.fecha)
        assertEquals(65.seconds, guardada.tiempo)
    }

    @Test
    fun primera_marca_de_la_modalidad_es_personal_best() = runTest {
        val useCase = GuardarMarcaCronometrada(
            sessionRepository = FakeSessionRepository(Session(userId = "u1")),
            timesRepository = FakeTimesRepository(),
            currentDateProvider = fechaProvider,
        )

        val guardada = useCase(SeleccionModalidad(Estilo.LIBRE, 100), 70.seconds)

        assertTrue(guardada.esPersonalBest)
    }

    @Test
    fun marca_peor_que_el_pb_existente_no_es_personal_best() = runTest {
        val existente = marca("previa", Estilo.LIBRE, dist = 100, segundos = 60, fecha = LocalDate(2026, 6, 1))
        val timesRepository = FakeTimesRepository(listOf(existente))
        val useCase = GuardarMarcaCronometrada(
            sessionRepository = FakeSessionRepository(Session(userId = "u1")),
            timesRepository = timesRepository,
            currentDateProvider = fechaProvider,
        )

        val guardada = useCase(SeleccionModalidad(Estilo.LIBRE, 100), 70.seconds)

        assertEquals(false, guardada.esPersonalBest)
    }
}
