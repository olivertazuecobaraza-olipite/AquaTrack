package com.olipite.aquatrack.feature.timer.domain.model

import com.olipite.aquatrack.feature.times.domain.model.Estilo
import kotlin.test.Test
import kotlin.test.assertEquals

class SeleccionModalidadTest {

    @Test
    fun valores_por_defecto_son_libre_100m() {
        val modalidad = SeleccionModalidad()
        assertEquals(Estilo.LIBRE, modalidad.estilo)
        assertEquals(100, modalidad.distanciaMetros)
    }

    @Test
    fun largosObjetivo_divide_distancia_entre_longitud_piscina() {
        assertEquals(4, SeleccionModalidad(distanciaMetros = 100).largosObjetivo(poolLengthMeters = 25))
        assertEquals(2, SeleccionModalidad(distanciaMetros = 100).largosObjetivo(poolLengthMeters = 50))
        assertEquals(1, SeleccionModalidad(distanciaMetros = 25).largosObjetivo())
    }

    @Test
    fun distanciasDisponibles_son_todas_multiplo_de_25_por_defecto() {
        val distancias = distanciasDisponibles()
        assertEquals(listOf(25, 50, 100, 200, 400, 800, 1500), distancias)
    }

    @Test
    fun distanciasDisponibles_filtra_por_longitud_de_piscina() {
        // Con piscina de 50m, solo las distancias múltiplo de 50 son válidas.
        val distancias = distanciasDisponibles(poolLengthMeters = 50)
        assertEquals(listOf(50, 100, 200, 400, 800, 1500), distancias)
    }
}
