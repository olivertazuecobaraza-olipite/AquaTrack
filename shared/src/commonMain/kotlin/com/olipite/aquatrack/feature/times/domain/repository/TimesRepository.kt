package com.olipite.aquatrack.feature.times.domain.repository

import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.domain.model.Marca
import com.olipite.aquatrack.feature.times.domain.model.ReferenciaModalidad
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acceso a las marcas (patrón Repository). Es la única puerta de
 * `domain` a los datos: la implementación local (SQLDelight) vive en `data` y,
 * en el futuro modo online, un `RemoteDataSource` se añadirá detrás de esta
 * misma interfaz sin tocar dominio ni presentación (arquitectura.md §5).
 *
 * No expone tipos de SQLDelight: emite modelos de dominio [Marca]. Es el único
 * repositorio de `Marca` del proyecto: lo consume `times` (lectura, home) y
 * `timer` (escritura, docs/03_timer §5 — "produce" las marcas que times/stats
 * consumen), evitando dos repositorios distintos sobre la misma tabla.
 */
interface TimesRepository {

    /**
     * Observa, de forma reactiva, las marcas del usuario [userId] ordenadas por
     * fecha descendente (la más reciente primero). Fuente única de verdad: cada
     * cambio en la BD reemite la lista completa ya mapeada a dominio.
     */
    fun observeMarcas(userId: String): Flow<List<Marca>>

    /**
     * Persiste [marca] cronometrada por el timer y devuelve la marca guardada
     * con [Marca.esPersonalBest] recalculado frente al resto de marcas de su
     * modalidad (docs/03_timer §5, `guardarMarca`).
     */
    suspend fun guardarMarca(userId: String, marca: Marca): Marca

    /**
     * Referencia de rendimiento (PB + promedio) de una modalidad, para mostrar
     * como contexto mientras se cronometra (docs/03_timer §5,
     * `getReferenciaModalidad`). `null` en ambos campos si la modalidad no tiene
     * marcas todavía.
     */
    suspend fun getReferenciaModalidad(userId: String, estilo: Estilo, distanciaMetros: Int): ReferenciaModalidad

    /**
     * Elimina la marca [id] (swipe-to-delete en my_times / detalle de nadador).
     * Borrado definitivo: no hay papelera ni deshacer. `esPersonalBest` no
     * necesita recalcularse aquí porque es derivado en cada lectura, no
     * persistido (ver [PersonalBestCalculator][com.olipite.aquatrack.feature.times.data.mapper.PersonalBestCalculator]).
     */
    suspend fun eliminarMarca(id: String)
}
