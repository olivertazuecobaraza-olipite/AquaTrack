package com.olipite.aquatrack.feature.times.data.mapper

import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.times.MarcaEntity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/**
 * Reproduce el crash reportado en iOS (2026-07-09): una fila de `MarcaEntity`
 * con contenido corrupto tumbaba la pantalla `timer` al abrir, porque
 * `toDomain()` propagaba la excepción de `Estilo.valueOf`/`LocalDate.parse` sin
 * que nada la capturase (violaba el contrato documentado en `TimerUiState.kt`).
 */
class MarcaMapperTest {

    private fun entity(
        estilo: String = Estilo.LIBRE.name,
        fechaIso: String = "2026-07-01",
    ) = MarcaEntity(
        id = "m1",
        userId = "u1",
        estilo = estilo,
        distanciaMetros = 100L,
        largos = 4L,
        fechaIso = fechaIso,
        tiempoMillis = 65_000L,
    )

    @Test
    fun toDomain_mapea_una_fila_valida() {
        val marca = entity().toDomain()
        assertEquals(Estilo.LIBRE, marca.estilo)
        assertEquals(100, marca.distanciaMetros)
    }

    @Test
    fun toDomain_lanza_si_el_estilo_persistido_ya_no_existe() {
        assertFailsWith<IllegalArgumentException> { entity(estilo = "MARIPOSA_ANTIGUO").toDomain() }
    }

    @Test
    fun toDomain_lanza_si_la_fecha_persistida_no_es_valida() {
        assertFailsWith<IllegalArgumentException> { entity(fechaIso = "no-es-una-fecha").toDomain() }
    }

    @Test
    fun toDomainOrNull_degrada_a_null_en_vez_de_propagar() {
        assertNull(entity(estilo = "MARIPOSA_ANTIGUO").toDomainOrNull())
        assertNull(entity(fechaIso = "no-es-una-fecha").toDomainOrNull())
    }

    @Test
    fun toDomainOrNull_mapea_igual_que_toDomain_cuando_la_fila_es_valida() {
        assertEquals(entity().toDomain(), entity().toDomainOrNull())
    }
}
