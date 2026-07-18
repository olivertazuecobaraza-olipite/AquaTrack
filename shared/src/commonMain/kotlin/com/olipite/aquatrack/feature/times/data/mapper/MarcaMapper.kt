package com.olipite.aquatrack.feature.times.data.mapper

import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.domain.model.Marca
import com.olipite.aquatrack.times.MarcaEntity
import kotlinx.datetime.LocalDate
import kotlin.time.Duration.Companion.milliseconds

/**
 * Mapper de la frontera `data`: convierte una fila de SQLDelight ([MarcaEntity])
 * en modelo de dominio ([Marca]). Los tipos generados por SQLDelight NO cruzan a
 * `domain` (rules.md §4.2). `esPersonalBest` se deja en `false`: lo determina
 * [PersonalBestCalculator] sobre el conjunto completo, no fila a fila.
 */
internal fun MarcaEntity.toDomain(): Marca = Marca(
    id = id,
    estilo = Estilo.valueOf(estilo),
    distanciaMetros = distanciaMetros.toInt(),
    largos = largos.toInt(),
    fecha = LocalDate.parse(fechaIso),
    tiempo = tiempoMillis.milliseconds,
    esPersonalBest = false,
)

/**
 * Variante segura de [toDomain] para lecturas masivas: una fila con contenido
 * corrupto (p. ej. `estilo` que ya no es una constante de [Estilo] vigente, o
 * `fechaIso` no parseable) no debe tumbar la lectura de todas las marcas del
 * usuario (rules.md §2.3, "errores como valores"). Se descarta esa fila en vez
 * de propagar la excepción.
 */
internal fun MarcaEntity.toDomainOrNull(): Marca? = runCatching { toDomain() }.getOrNull()
