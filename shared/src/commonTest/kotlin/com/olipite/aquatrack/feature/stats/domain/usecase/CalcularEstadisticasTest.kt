package com.olipite.aquatrack.feature.stats.domain.usecase

import com.olipite.aquatrack.feature.stats.domain.model.FiltroEstadisticas
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.domain.model.Marca
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds

class CalcularEstadisticasTest {

    private val calcular = CalcularEstadisticas()

    private fun marca(id: String, estilo: Estilo, dist: Int, segundos: Int, fecha: LocalDate) = Marca(
        id = id,
        estilo = estilo,
        distanciaMetros = dist,
        largos = dist / 25,
        fecha = fecha,
        tiempo = segundos.seconds,
        esPersonalBest = false,
    )

    @Test
    fun sin_filtro_incluye_todas_las_marcas_ordenadas_por_fecha_asc() {
        val marcas = listOf(
            marca("a", Estilo.LIBRE, 100, 70, LocalDate(2026, 6, 10)),
            marca("b", Estilo.ESPALDA, 50, 40, LocalDate(2026, 6, 1)),
        )

        val dashboard = calcular(marcas, FiltroEstadisticas())

        assertEquals(2, dashboard.serie.size)
        // "b" (1 jun) va antes que "a" (10 jun): orden ascendente por fecha.
        assertEquals(LocalDate(2026, 6, 1), dashboard.serie[0].fecha)
        assertEquals(40.0, dashboard.serie[0].segundos)
        assertEquals(LocalDate(2026, 6, 10), dashboard.serie[1].fecha)
        assertEquals(70.0, dashboard.serie[1].segundos)
    }

    @Test
    fun filtro_distancia_y_estilo_se_aplican_en_and() {
        val marcas = listOf(
            marca("a", Estilo.LIBRE, 100, 70, LocalDate(2026, 6, 1)),
            marca("b", Estilo.LIBRE, 50, 30, LocalDate(2026, 6, 2)),
            marca("c", Estilo.ESPALDA, 100, 80, LocalDate(2026, 6, 3)),
        )

        val dashboard = calcular(marcas, FiltroEstadisticas(distanciaMetros = 100, estilo = Estilo.LIBRE))

        assertEquals(1, dashboard.serie.size)
        assertEquals(70.0, dashboard.serie.first().segundos)
    }

    @Test
    fun distanciasDisponibles_sale_de_todas_las_marcas_no_del_conjunto_filtrado() {
        val marcas = listOf(
            marca("a", Estilo.LIBRE, 100, 70, LocalDate(2026, 6, 1)),
            marca("b", Estilo.ESPALDA, 50, 30, LocalDate(2026, 6, 2)),
        )

        // Filtrar por estilo ESPALDA no debe ocultar la distancia 100 (de otra marca).
        val dashboard = calcular(marcas, FiltroEstadisticas(estilo = Estilo.ESPALDA))

        assertEquals(listOf(50, 100), dashboard.distanciasDisponibles)
    }

    @Test
    fun resumen_es_minimo_y_media_del_conjunto_filtrado() {
        val marcas = listOf(
            marca("a", Estilo.LIBRE, 100, 70, LocalDate(2026, 6, 1)),
            marca("b", Estilo.LIBRE, 100, 60, LocalDate(2026, 6, 2)),
            marca("c", Estilo.LIBRE, 100, 80, LocalDate(2026, 6, 3)),
        )

        val dashboard = calcular(marcas, FiltroEstadisticas(estilo = Estilo.LIBRE))

        assertEquals(60.seconds, dashboard.resumen.mejorTiempo)
        assertEquals(70.seconds, dashboard.resumen.promedio) // (70+60+80)/3
    }

    @Test
    fun filtro_sin_coincidencias_devuelve_serie_vacia_y_resumen_nulo() {
        val marcas = listOf(marca("a", Estilo.LIBRE, 100, 70, LocalDate(2026, 6, 1)))

        val dashboard = calcular(marcas, FiltroEstadisticas(estilo = Estilo.MARIPOSA))

        assertEquals(emptyList(), dashboard.serie)
        assertNull(dashboard.resumen.mejorTiempo)
        assertNull(dashboard.resumen.promedio)
        // Las distancias disponibles siguen reflejando el conjunto total (no vacío).
        assertEquals(listOf(100), dashboard.distanciasDisponibles)
    }

    @Test
    fun lista_vacia_de_marcas() {
        val dashboard = calcular(emptyList(), FiltroEstadisticas())

        assertEquals(emptyList(), dashboard.serie)
        assertEquals(emptyList(), dashboard.distanciasDisponibles)
        assertNull(dashboard.resumen.mejorTiempo)
    }
}
