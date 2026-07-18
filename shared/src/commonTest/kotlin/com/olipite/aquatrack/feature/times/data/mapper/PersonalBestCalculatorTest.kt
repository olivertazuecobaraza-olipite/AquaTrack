package com.olipite.aquatrack.feature.times.data.mapper

import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.domain.model.Marca
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class PersonalBestCalculatorTest {

    private fun marca(id: String, estilo: Estilo, dist: Int, segundos: Int) = Marca(
        id = id,
        estilo = estilo,
        distanciaMetros = dist,
        largos = dist / 25,
        fecha = LocalDate(2026, 7, 1),
        tiempo = segundos.seconds,
        esPersonalBest = false,
    )

    @Test
    fun marca_como_pb_la_menor_de_cada_modalidad() {
        val out = PersonalBestCalculator.mark(
            listOf(
                marca("a", Estilo.LIBRE, 100, 70),
                marca("b", Estilo.LIBRE, 100, 65), // menor en LIBRE 100 → PB
                marca("c", Estilo.ESPALDA, 100, 80), // única en su modalidad → PB
            ),
        )
        assertFalse(out.first { it.id == "a" }.esPersonalBest)
        assertTrue(out.first { it.id == "b" }.esPersonalBest)
        assertTrue(out.first { it.id == "c" }.esPersonalBest)
    }

    @Test
    fun distinta_distancia_es_distinta_modalidad() {
        val out = PersonalBestCalculator.mark(
            listOf(
                marca("a", Estilo.LIBRE, 50, 30),
                marca("b", Estilo.LIBRE, 100, 65),
            ),
        )
        // Cada marca es la mejor de su propia modalidad.
        assertTrue(out.all { it.esPersonalBest })
    }

    @Test
    fun empate_en_el_minimo_marca_ambas() {
        val out = PersonalBestCalculator.mark(
            listOf(
                marca("a", Estilo.BRAZA, 100, 90),
                marca("b", Estilo.BRAZA, 100, 90),
            ),
        )
        assertTrue(out.all { it.esPersonalBest })
    }

    @Test
    fun lista_vacia_devuelve_vacia() {
        assertEquals(emptyList(), PersonalBestCalculator.mark(emptyList()))
    }
}
