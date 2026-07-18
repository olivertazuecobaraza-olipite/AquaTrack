# Especificación Funcional: Team Page (AquaTrack)

Este documento define la arquitectura de membresías, el control de acceso basado en roles (RBAC) y el filtrado de privacidad de la pantalla **Team** (Equipo) de **AquaTrack**.

> **Diseño y UI:** este documento NO define aspecto visual. Todo lo relativo a componentes, colores y estética de esta pantalla está en [`design/pages/design_page_team.md`](../../design/pages/design_page_team.md), que a su vez sigue el sistema de diseño de [`design/DESIGN.md`](../../design/DESIGN.md).
>
> **Stack y arquitectura:** el código sigue las reglas de [`rules/rules.md`](../../rules/rules.md) (KMP + Compose Multiplatform, Clean Architecture).

---

## 1. Objetivos de la Página

1. **Gestión de Membresía (Sin Equipo):** formularios para unirse a un equipo con código de invitación o crear un equipo nuevo.
2. **Matriz de Roles Dinámica:**
   * Al unirse vía código: el usuario ingresa como **Nadador** (`Swimmer`).
   * Al crear un equipo: el usuario adquiere los roles de **Creador/Owner**, **Entrenador** (`Coach`) y **Nadador** (`Swimmer`) simultáneamente.
   * El Owner puede promover a un miembro añadiéndole el rol de **Entrenador** sin quitarle el de nadador.
3. **Conmutación de Vistas (Con Equipo):** alternar mediante pestañas entre el **Ranking del Equipo** y la lista de **Integrantes**.
4. **Protección de Privacidad en Ranking y Tiempos:**
   * El ranking filtra automáticamente a los miembros según su configuración de privacidad.
   * El acceso a las marcas individuales está regulado por permisos jerárquicos (el entrenador tiene acceso total; los compañeros, acceso restringido).

> **Resolución de alcance (2026-07-08, decidida con el programador):** esta spec, tal como está escrita, presupone un **backend real**: un código de invitación que conecta con un equipo creado por **otra persona/dispositivo**, y roles que "asigna el servidor". AquaTrack hoy es **local-first de un solo usuario invitado por dispositivo** (`docs/00_auth`), sin backend. Se implementa el **modelo "papel y boli"** que ya describe `rules/stack.md` (contexto de producto): *"el entrenador crea un equipo en local, añade nadadores (registros sin cuenta real) y les anota tiempos"*. Consecuencias concretas, con su justificación:
> 1. **El modo invitado SÍ accede a esta pantalla** (contradice la frase original de abajo, que queda anulada): con el modelo local, el invitado es quien crea y gestiona su propio equipo, actuando de owner/coach. Resuelve la contradicción anotada desde `docs/00_auth` §9 (team §1 "invitado no accede" vs. team §3 "`teamId==null` muestra Unirse/Crear", precisamente el caso del invitado). Sin esta resolución, `team` quedaría implementada pero inalcanzable en la app real.
> 2. **"Unirse a equipo con código" queda fuera de esta fase**: presupone un equipo ajeno ya existente, imposible de verificar sin backend. Solo se implementa "crear equipo". El código de invitación se sigue generando y mostrando (para cuando exista el modo online), pero ningún flujo lo consume todavía.
> 3. **Los "nadadores" del equipo son registros locales sin cuenta**: el owner los añade con solo un nombre (`TeamMember.displayName`), no un `userId` de sesión real ni un login.
> 4. **Las marcas de esos nadadores se anotan a mano**: no existe cronómetro remoto para ellos. Se añade un formulario de "anotar tiempo" (estilo + distancia + tiempo) que el owner rellena para cualquier nadador de su equipo, incluido él mismo. Reutiliza `Estilo`/`Marca` y el propio `TimesRepository` de Fase 1: cada `TeamMember.id` (el `userId` real de sesión para el owner; un UUID local para el resto) actúa como la clave `userId` bajo la que se guardan sus marcas — sin tabla ni repositorio nuevo para las marcas en sí, solo para `Team`/`TeamMember`.
>
> Esto es una **reinterpretación deliberada del alcance**, no un incumplimiento silencioso: la lógica de dominio de la spec original (RBAC, `CanViewTimeRecordsUseCase`, criterios de inclusión en ranking) se implementa **fielmente y de forma pura/testeable** tal como está descrita, para que el salto al modo online futuro sea aditivo (arquitectura.md §5) — solo cambia **de dónde vienen** los `TeamMember` (hoy: locales; mañana: sincronizados), no la lógica que opera sobre ellos.
> ~~El **modo invitado** no tiene acceso a esta pantalla (ver `01_init_page.md`)~~ — ver resolución de alcance arriba.

---

## 2. Modelo de Datos y Seguridad (RBAC)

### 2.1. Estructura de Membresías y Roles

Para que un usuario pueda tener varios roles simultáneos, la membresía guarda un conjunto de roles:

```kotlin
enum class TeamRole { Owner, Coach, Swimmer }

data class TeamMembership(
    val userId: String,
    val teamId: String,
    val roles: Set<TeamRole>, // Permite múltiples roles, ej: {Swimmer, Coach}
    val joinedAt: Instant
)

data class Team(
    val id: String,
    val name: String,
    val inviteCode: String,
    val ownerId: String // userId del creador
)
```

### 2.2. Lógica del Control de Acceso a Marcas Deportivas

Un usuario A (espectador) quiere ver las marcas del usuario B (nadador objetivo). Es lógica de dominio pura (use case):

```kotlin
// domain/usecase/CanViewTimeRecordsUseCase.kt
class CanViewTimeRecordsUseCase {
    operator fun invoke(viewer: User, target: User): Boolean {
        // 1. Si consulta sus propias marcas, acceso concedido.
        if (viewer.id == target.id) return true

        // 2. Si no están en el mismo equipo, acceso denegado.
        if (viewer.teamId != target.teamId) return false

        // 3. Si el espectador es Coach u Owner del equipo, acceso total.
        if (TeamRole.Coach in viewer.roles || TeamRole.Owner in viewer.roles) return true

        // 4. Si es un compañero, depende de los Ajustes de Privacidad del target.
        return target.settings.showTimesToTeam
    }
}
```

### 2.3. Criterios de Inclusión en el Ranking

Para que un nadador aparezca en el ranking de una modalidad (estilo + distancia):
1. Debe tener al menos una marca en esa modalidad.
2. Su ajuste `settings.showTimesToTeam` debe ser `true`.
3. Su ajuste `settings.appearInRanking` debe ser `true`.

El ranking se ordena de mejor a peor tiempo (menor primero) usando el récord personal de cada nadador para el filtro activo:

```kotlin
val ranking = members
    .filter { it.passesPrivacyFilters(viewer) }
    .mapNotNull { member ->
        member.timeRecords
            .filter { it.stroke == filter.stroke && it.distance == filter.distance }
            .minOfOrNull { it.time }
            ?.let { best -> RankingEntry(member.id, member.name, member.avatar, best) }
    }
    .sortedBy { it.bestTime }
```

### 2.4. Borrado de una marca de un nadador (resuelto 2026-07-10)

A diferencia de §2.2 (lectura), **borrar** una marca es una acción destructiva: no basta con ser el propio nadador ni con `showTimesToTeam == true`. Solo quien gestiona el equipo puede hacerlo:

```kotlin
// domain/usecase/DeleteMemberMark.kt
class DeleteMemberMark(private val timesRepository: TimesRepository) {
    suspend operator fun invoke(viewer: TeamMember, markId: String): DeleteMemberMarkResult {
        if (TeamRole.OWNER !in viewer.roles && TeamRole.COACH !in viewer.roles) {
            return DeleteMemberMarkResult.NotAuthorized
        }
        timesRepository.eliminarMarca(markId)
        return DeleteMemberMarkResult.Success
    }
}
```

- Disponible únicamente desde el detalle de un integrante (`MemberDetailView`, tras tocarlo en la pestaña Integrantes): cada tarjeta de marca es desplazable lateralmente (swipe-to-delete, ver [`common_swipe_eliminar`](../../design/common/common_swipe_eliminar.md)) y, al completar el gesto, pide confirmación antes de borrar.
- El gesto de swipe solo está **habilitado** (`enabled`) si el `viewer` (el owner del modelo local, ver resolución de alcance §1) tiene rol `OWNER` o `COACH` — en la práctica, siempre, porque solo el owner tiene equipo en este alcance; la comprobación se repite igualmente en el caso de uso (nunca solo en la UI).
- Borrado definitivo (sin papelera): la lista de marcas del integrante y el ranking se recalculan solos (misma fuente reactiva que §2.2/§2.3).

---

## 3. Flujos de Navegación y Vistas

```mermaid
graph TD
    A[Cargar TeamScreen] --> B{¿Usuario tiene teamId?}

    B -- No --> C[Vista: Unirse / Crear]
    C --> C1[Formulario: Unirse con Código -> Rol: Swimmer]
    C --> C2[Formulario: Crear Equipo -> Roles: Owner, Coach, Swimmer]

    B -- Sí --> D[Vista: Panel de Equipo]
    D --> E[Conmutador de Pestañas]

    E -- Pestaña 1 --> F[Ranking de Equipo]
    F --> F1[Aplicar filtros: Estilo + Distancia]
    F --> F2[Filtrar privacidad: appearInRanking && showTimesToTeam]
    F --> F3[Lista ordenada de mejor a peor]

    E -- Pestaña 2 --> G[Integrantes del Equipo]
    G --> G1[Lista con avatares, nombres y roles]
    G --> G2[Toque en integrante] --> G3{¿Tiene permisos para ver sus marcas?}
    G3 -- Sí --> G4[Ver marcas filtradas del miembro]
    G3 -- No --> G5[Mostrar: Perfil Privado]
    G4 --> G6{Swipe en una marca}
    G6 --> G7{¿Owner/Coach?}
    G7 -- Sí --> G8[Confirmar y eliminar la marca]
    G7 -- No --> G4
```

### 3.1. Estado de la pantalla

```kotlin
enum class TeamTab { RANKING, MEMBERS }

data class TeamUiState(
    val team: Team? = null,                 // null => vista Unirse/Crear
    val members: List<TeamMemberUi> = emptyList(),
    val activeTab: TeamTab = TeamTab.RANKING,
    val filter: MyTimesFilter = MyTimesFilter("Libre", 100),
    val ranking: List<RankingEntry> = emptyList(),
    val selectedMemberId: String? = null,   // integrante inspeccionado
    val inviteCodeInput: String = "",
    val newTeamNameInput: String = "",
    val isLoading: Boolean = false
)
```

Validaciones de los formularios: el código de invitación requiere una longitud mínima (≥ 4) y se normaliza a mayúsculas; el nombre del equipo no puede estar vacío.

### 3.2. Selector de rol del prototipo (reconciliación)

El prototipo de la vista **Unirse/Crear** muestra, sobre el campo de código, un selector **"¿Cuál es tu rol?"** con dos opciones: **Nadador** y **Entrenador**. Su significado funcional:

- **Nadador (por defecto):** el usuario se une con el código y entra con `roles = {Swimmer}` (flujo estándar de §2.1).
- **Entrenador:** el usuario declara intención de gestionar un equipo. Esta elección **no otorga por sí sola** el rol `Coach` (que solo se obtiene al **crear** un equipo, o cuando el Owner promueve —§2.1—). En la práctica actúa como atajo hacia el flujo de **crear equipo**; la asignación real de `Coach`/`Owner` la decide siempre el servidor según el método (código vs. creación).

> **Regla de seguridad:** el rol nunca lo fija el cliente. La UI solo expresa **intención**; el backend asigna el `Set<TeamRole>` según §2.1. Un cliente que envíe "quiero ser Coach" al unirse por código **no** recibe ese rol.

---

## 4. Diseño de Interfaz

Ver [`design/pages/design_page_team.md`](../../design/pages/design_page_team.md). Requisitos funcionales que condicionan el diseño:

1. **Vista sin equipo:** selector de rol (Nadador/Entrenador), formulario de código de invitación + acción secundaria "crear un equipo nuevo" (con confirmación/cancelación).
2. **Cabecera del equipo:** nombre, código de invitación visible (para compartir) y número de miembros.
3. **Conmutador de pestañas:** "Ranking" e "Integrantes", con estado activo claramente diferenciado.
4. **Ranking:** posición (1º, 2º, 3º destacados), avatar, nombre y récord personal del filtro activo.
5. **Integrantes:** lista scrollable con avatar, nombre, username y rol visible (Owner / Entrenador / Nadador); toque para inspeccionar.
6. **Vista de marcas de un integrante:** con retorno a la lista y estado "Perfil Privado" cuando no hay permisos; cada marca es desplazable lateralmente para eliminarla (solo owner/entrenador, con confirmación).

---

## 5. Estados no felices

| Situación | Comportamiento esperado |
|---|---|
| **Código inválido / equipo inexistente** | El campo muestra error inline ("Código no encontrado"); no se navega. No revela si el código existe pero está lleno vs. no existe (privacidad). |
| **Código con formato incorrecto** (< 4 caracteres) | Botón *Unirse* deshabilitado; mensaje de longitud mínima. |
| **Nombre de equipo vacío** (crear) | Botón *Crear* deshabilitado; el campo indica que es obligatorio. |
| **Sin conexión** | Las acciones de unir/crear quedan deshabilitadas con aviso "Sin conexión"; no se pierde lo tecleado. |
| **Ranking vacío para el filtro** | Estado vacío dentro del panel ("Nadie tiene marcas en esta modalidad todavía"); el resto del panel se mantiene. |
| **Equipo sin más integrantes** | Estado vacío en la pestaña Integrantes invitando a compartir el código. |
| **Sin permisos para ver un integrante** | Se muestra "Perfil Privado" en lugar de sus marcas, con retorno a la lista. |
| **Error de carga del panel** | Card de error con acción *Reintentar*; no se descarta el `teamId` en cache. |

---

## 6. Criterios de Aceptación (verificables)

1. Un usuario **sin `teamId`** ve la vista Unirse/Crear; uno **con `teamId`** ve el panel de equipo. (§3)
2. Unirse con un código válido crea una `TeamMembership` con `roles == {Swimmer}`. (§2.1)
3. Crear un equipo crea una `TeamMembership` con `roles == {Owner, Coach, Swimmer}` y un `Team` con `ownerId == user.id`. (§2.1)
4. `CanViewTimeRecordsUseCase` devuelve `true` para: uno mismo, un Coach/Owner del mismo equipo; y depende de `showTimesToTeam` para un compañero. Devuelve `false` si no comparten `teamId`. (§2.2)
5. El ranking **excluye** a todo miembro con `appearInRanking == false` **o** `showTimesToTeam == false`, y a quien no tenga marca en la modalidad del filtro. (§2.3)
6. El ranking aparece **ordenado ascendente** por el récord personal del filtro activo (menor tiempo = 1º). (§2.3)
7. ~~El código de invitación se normaliza a mayúsculas y exige longitud ≥ 4 antes de habilitar la acción.~~ **Fuera de alcance** (resolución 2026-07-08 §1): sin flujo de "unirse por código" en esta fase, no hay nada que validar. El código se sigue generando y mostrando en la cabecera del equipo para uso futuro.
8. Tocar un integrante sin permisos muestra "Perfil Privado", nunca sus marcas. (§3, §5) — en el modelo local esto se puede verificar de verdad marcando a un nadador del roster con `showTimesToTeam = false` (control disponible al añadirlo/editarlo).
9. El cliente **no** puede autoasignarse `Coach`/`Owner` **desde un flujo de unión externo** (que no existe en esta fase). Al **crear** un equipo, el propio dispositivo/owner SÍ recibe `{Owner, Coach, Swimmer}` por diseño (§2.1) — es la única vía de alta en este alcance, y es intencional, no una brecha de seguridad (no hay ningún otro dispositivo al que "atacar").
10. ~~El modo invitado no puede alcanzar esta pantalla.~~ **Invertido** (resolución 2026-07-08 §1): el invitado SÍ accede y gestiona su equipo local.
11. `DeleteMemberMark` devuelve `NotAuthorized` (y no borra nada) si `viewer` no tiene rol `OWNER` ni `COACH`; devuelve `Success` (y borra) en caso contrario, incluso si `viewer` no es el propio nadador. (§2.4)
12. En el detalle de un integrante, el swipe-to-delete de una marca solo está habilitado si `canDeleteSelectedMemberMarks` es `true`; al confirmar el diálogo, la marca desaparece de la lista y del ranking sin recargar la pantalla. (§2.4)

### Pendiente explícito (no bloquea el cierre de esta fase)
- **Promoción a Coach** (§1.2 "el Owner puede promover a un miembro"): la lógica de dominio (`TeamMember.roles` como `Set`) lo soporta, pero no se añade una acción de UI dedicada en esta fase (no está en la lista de criterios verificables de arriba). Queda para una iteración de pulido.
