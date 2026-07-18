package com.olipite.aquatrack.feature.team.domain.repository

import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.feature.team.domain.model.Team
import com.olipite.aquatrack.feature.team.domain.model.TeamMember
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acceso a equipos y su roster (patrón Repository, docs/04_team
 * §2.1). `Team`/`TeamMember` son datos de dominio relacionales (equipos y
 * nadadores, rules.md §4.1) → SQLDelight, a diferencia de perfil/ajustes/sesión
 * (registro único por dispositivo → multiplatform-settings).
 *
 * Las marcas de los integrantes **no** se gestionan aquí: se reutiliza
 * [com.olipite.aquatrack.feature.times.domain.repository.TimesRepository]
 * con `TeamMember.id` como `userId` (ver nota de arquitectura en
 * `docs/04_team`).
 */
interface TeamRepository {

    /** Observa el equipo por id; `null` si no existe (o fue borrado). */
    fun observeTeam(teamId: String): Flow<Team?>

    /** Observa el roster completo del equipo, owner incluido. */
    fun observeMembers(teamId: String): Flow<List<TeamMember>>

    /**
     * Crea un equipo nuevo con [ownerUserId] como único integrante inicial,
     * con roles `{OWNER, COACH, SWIMMER}` (spec §2.1). El `inviteCode` se
     * genera aquí (no se recibe como parámetro: es responsabilidad de la
     * implementación garantizar un formato consistente).
     */
    suspend fun createTeam(name: String, ownerUserId: String, ownerDisplayName: String): AppResult<Team>

    /**
     * Añade un nadador local al roster, sin cuenta real (spec §2.1, resolución
     * de alcance): solo un nombre, rol `{SWIMMER}` por defecto.
     */
    suspend fun addMember(teamId: String, displayName: String): AppResult<TeamMember>
}
