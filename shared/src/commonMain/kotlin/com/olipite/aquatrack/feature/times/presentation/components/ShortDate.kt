package com.olipite.aquatrack.feature.times.presentation.components

import androidx.compose.runtime.Composable
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.date_short_format
import aquatrack.shared.generated.resources.dow_fri
import aquatrack.shared.generated.resources.dow_mon
import aquatrack.shared.generated.resources.dow_sat
import aquatrack.shared.generated.resources.dow_sun
import aquatrack.shared.generated.resources.dow_thu
import aquatrack.shared.generated.resources.dow_tue
import aquatrack.shared.generated.resources.dow_wed
import aquatrack.shared.generated.resources.month_apr
import aquatrack.shared.generated.resources.month_aug
import aquatrack.shared.generated.resources.month_dec
import aquatrack.shared.generated.resources.month_feb
import aquatrack.shared.generated.resources.month_jan
import aquatrack.shared.generated.resources.month_jul
import aquatrack.shared.generated.resources.month_jun
import aquatrack.shared.generated.resources.month_mar
import aquatrack.shared.generated.resources.month_may
import aquatrack.shared.generated.resources.month_nov
import aquatrack.shared.generated.resources.month_oct
import aquatrack.shared.generated.resources.month_sep
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

/**
 * Formatea una fecha corta legible tipo "Mié 2 Jul" (docs/01_my_times §4), multiplataforma y sin
 * dependencias nuevas: día de la semana y mes se resuelven por `ordinal` del enum (MONDAY=0…,
 * JANUARY=0…) contra las cadenas localizadas, evitando API de formato específica de plataforma.
 */
@Composable
fun shortDate(date: LocalDate): String {
    val dow = stringResource(
        when (date.dayOfWeek.ordinal) {
            0 -> Res.string.dow_mon
            1 -> Res.string.dow_tue
            2 -> Res.string.dow_wed
            3 -> Res.string.dow_thu
            4 -> Res.string.dow_fri
            5 -> Res.string.dow_sat
            else -> Res.string.dow_sun
        },
    )
    val month = stringResource(
        when (date.month.ordinal) {
            0 -> Res.string.month_jan
            1 -> Res.string.month_feb
            2 -> Res.string.month_mar
            3 -> Res.string.month_apr
            4 -> Res.string.month_may
            5 -> Res.string.month_jun
            6 -> Res.string.month_jul
            7 -> Res.string.month_aug
            8 -> Res.string.month_sep
            9 -> Res.string.month_oct
            10 -> Res.string.month_nov
            else -> Res.string.month_dec
        },
    )
    return stringResource(Res.string.date_short_format, dow, date.day, month)
}
