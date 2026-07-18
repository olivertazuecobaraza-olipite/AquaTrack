package com.olipite.aquatrack.feature.times.domain.usecase

import com.olipite.aquatrack.feature.times.FakeTimesRepository
import com.olipite.aquatrack.feature.times.marca
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DeleteMarcaTest {

    @Test
    fun elimina_la_marca_indicada_y_deja_el_resto() = runTest {
        val timesRepository = FakeTimesRepository(listOf(marca("a"), marca("b")))
        val deleteMarca = DeleteMarca(timesRepository)

        deleteMarca("a")

        val restantes = timesRepository.observeMarcas("u1").first()
        assertEquals(1, restantes.size)
        assertEquals("b", restantes.first().id)
    }

    @Test
    fun eliminar_un_id_inexistente_no_afecta_al_resto() = runTest {
        val timesRepository = FakeTimesRepository(listOf(marca("a")))
        val deleteMarca = DeleteMarca(timesRepository)

        deleteMarca("no-existe")

        assertTrue(timesRepository.observeMarcas("u1").first().any { it.id == "a" })
    }
}
