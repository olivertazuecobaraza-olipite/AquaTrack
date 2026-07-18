package com.olipite.aquatrack.feature.team.domain.model

import kotlin.time.Duration

/** Una posición del ranking (docs/04_team §2.3): integrante + su mejor tiempo. */
data class RankingEntry(
    val memberId: String,
    val displayName: String,
    val bestTime: Duration,
)
