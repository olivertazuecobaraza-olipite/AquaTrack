package com.olipite.aquatrack.core.common

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * Formato canónico de tiempo (docs/01_my_times §4 y criterio §7.3). Casos borde
 * alrededor del minuto, cero, negativos y truncado de centésimas.
 */
class TimeFormatterTest {

    @Test
    fun menos_de_un_minuto_usa_SS_CCs() {
        assertEquals("27.60s", TimeFormatter.format(27.seconds + 600.milliseconds))
    }

    @Test
    fun cero_se_muestra_con_dos_digitos() {
        assertEquals("00.00s", TimeFormatter.format(Duration.ZERO))
    }

    @Test
    fun justo_por_debajo_del_minuto() {
        assertEquals("59.99s", TimeFormatter.format(59.seconds + 990.milliseconds))
    }

    @Test
    fun exactamente_un_minuto_cambia_a_M_SS_CC() {
        assertEquals("1:00.00", TimeFormatter.format(1.minutes))
    }

    @Test
    fun mayor_de_un_minuto_usa_M_SS_CC() {
        assertEquals("2:28.60", TimeFormatter.format(2.minutes + 28.seconds + 600.milliseconds))
    }

    @Test
    fun trunca_a_la_centesima() {
        // 1.234 s → 1.23 s (los milisegundos sobrantes se truncan).
        assertEquals("01.23s", TimeFormatter.format(1234.milliseconds))
    }

    @Test
    fun negativo_se_trata_como_cero() {
        assertEquals("00.00s", TimeFormatter.format((-5).seconds))
    }
}
