package com.olipite.aquatrack.feature.times.domain.model

import kotlinx.datetime.LocalDate
import kotlin.time.Duration

/**
 * Una marca cronometrada = una "sesión" (docs/01_my_times §3 y terminología).
 * Es la unidad de dato del proyecto: una modalidad (estilo + distancia) con su
 * tiempo, no un entrenamiento completo.
 *
 * Modelo central de dominio: lo reutilizan stats / timer / team. Se mantiene
 * limpio (solo tipos de Kotlin + kotlinx-datetime, sin nada de framework).
 *
 * @property id Identificador único de la marca (UUID v4 local).
 * @property estilo Estilo de nado.
 * @property distanciaMetros Distancia nadada en metros (50, 100, 200…).
 * @property largos Distancia expresada en largos de piscina.
 * @property fecha Día en que se registró la marca.
 * @property tiempo Duración cronometrada de la marca.
 * @property esPersonalBest `true` si es la mejor marca (menor tiempo) de su
 *   modalidad (estilo + distancia). Lo calcula la capa `data` al leer, no se
 *   persiste (ver [com.olipite.aquatrack.feature.times.data.mapper]).
 */
data class Marca(
    val id: String,
    val estilo: Estilo,
    val distanciaMetros: Int,
    val largos: Int,
    val fecha: LocalDate,
    val tiempo: Duration,
    val esPersonalBest: Boolean,
)
