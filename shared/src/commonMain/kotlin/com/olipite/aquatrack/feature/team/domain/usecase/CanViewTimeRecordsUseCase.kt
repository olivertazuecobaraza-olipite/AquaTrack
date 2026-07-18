package com.olipite.aquatrack.feature.team.domain.usecase

import com.olipite.aquatrack.feature.team.domain.model.TeamMember
import com.olipite.aquatrack.feature.team.domain.model.TeamRole

/**
 * Control de acceso jerárquico a las marcas de un integrante (docs/04_team
 * §2.2). Lógica de dominio pura: sin repositorios, fácil de testear.
 *
 * Adaptada al modelo local (resolución de alcance 2026-07-08): [viewer] y
 * [target] son siempre del **mismo equipo** por construcción (un solo equipo
 * por dispositivo, sin backend que federe varios) — la comprobación
 * `viewer.teamId != target.teamId` de la spec original no aplica aquí y se
 * omite; el resto de la regla se implementa fielmente para que el salto al
 * modo online sea aditivo (arquitectura.md §5).
 */
class CanViewTimeRecordsUseCase {

    operator fun invoke(viewer: TeamMember, target: TeamMember): Boolean {
        // 1. Las marcas propias siempre son visibles.
        if (viewer.id == target.id) return true

        // 2. Coach u Owner del equipo: acceso total.
        if (TeamRole.COACH in viewer.roles || TeamRole.OWNER in viewer.roles) return true

        // 3. Compañero: depende del ajuste de privacidad del target.
        return target.showTimesToTeam
    }
}
