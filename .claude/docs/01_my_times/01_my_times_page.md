# Página: my_times (Mis Tiempos)

> Este documento define **qué hace y cómo se comporta** la pantalla. **NO define diseño**; el cómo se ve vive en [`../../design/pages/design_page_my_times.md`](../../design/pages/design_page_my_times.md).
> Reglas del proyecto: [`../../rules/rules.md`](../../rules/rules.md).

**Ruta de flujo:** `01` · Pantalla de inicio de la app autenticada (pestaña por defecto de la barra inferior: *Mis Tiempos*).

---

## 1. Objetivos

- Ser el **home** de la sesión autenticada: lo primero que ve el usuario tras entrar.
- Dar un vistazo rápido a su rendimiento: **mejor tiempo** y **nº de sesiones del mes** (KPIs).
- Ofrecer **accesos rápidos** a las dos acciones principales: cronometrar una marca nueva (*Iniciar sesión*) y ver estadísticas (*Ver progreso*).
- Mostrar las **sesiones recientes** (marcas registradas) de forma escaneable.
- Ser el punto de navegación a las demás pestañas (stats, timer, team, settings).

### Terminología

Una **sesión** = **una marca cronometrada** de una modalidad (estilo + distancia), no un entrenamiento completo. Ej.: `200 m Estilos · 8 largos → 2:28.60`. Coincide con el concepto del proyecto (se guardan marcas sueltas, no entrenos). "Largos" es la distancia expresada en piscina (200 m = 8 largos de 25 m).

---

## 2. Flujo

```mermaid
flowchart TD
    A[Entrar autenticado] --> B[Cargar usuario + KPIs + sesiones recientes]
    B -->|OK con datos| C[Render dashboard]
    B -->|OK sin sesiones| D[Estado vacío en 'Sesiones recientes']
    B -->|Error de carga| E[Estado de error con reintentar]
    C --> F{Interacción}
    F -->|Iniciar sesión| G[Navega a timer]
    F -->|Ver progreso| H[Navega a stats]
    F -->|Tap en sesión reciente| I[Detalle de la marca]
    F -->|Barra inferior| J[Cambia de pestaña: stats/timer/team/settings]
    F -->|Swipe lateral en sesión| K[Confirmar eliminación]
    K -->|Confirmar| L[Elimina la marca — la lista y los KPIs se recalculan]
    K -->|Cancelar| C
```

---

## 3. Modelos / estado de datos

Expresados en Kotlin (stack del proyecto; ver [`../../rules/stack.md`](../../rules/stack.md)). Ubicación de capa según [`../../rules/arquitectura.md`](../../rules/arquitectura.md).

```kotlin
enum class Estilo { LIBRE, ESPALDA, BRAZA, MARIPOSA, ESTILOS }

/** Una marca cronometrada = una "sesión". */
data class Marca(
    val id: String,
    val estilo: Estilo,
    val distanciaMetros: Int,     // 50, 100, 200…
    val largos: Int,              // distanciaMetros / longitudPiscina
    val fecha: LocalDate,
    val tiempo: Duration,         // p. ej. 27.60s, 2:28.60
    val esPersonalBest: Boolean   // marca de referencia de su modalidad
)

data class KpiResumen(
    val mejorTiempo: Marca?,      // mejor marca global o de la modalidad mostrada
    val sesionesEsteMes: Int
)

data class MyTimesUiState(
    val nombreUsuario: String,
    val equipo: String?,          // null si el usuario no tiene equipo
    val kpis: KpiResumen,
    val sesionesRecientes: List<Marca>,
    val carga: EstadoCarga        // Cargando | Ok | Vacio | Error
)
```

- **Modo invitado:** `equipo` puede ser `null`; los KPIs y sesiones salen del almacenamiento local. Ver [`../../rules/rules.md`](../../rules/rules.md) sobre persistencia.

---

## 4. Lógica y validaciones

- **Saludo:** "Hola, {nombreUsuario}!". Si hay equipo, se muestra "Equipo: {equipo}"; si `equipo == null`, se oculta esa línea.
- **KPI Mejor tiempo:** muestra `mejorTiempo.tiempo` formateado y su modalidad (`{distancia}m {estilo}`). Si no hay ninguna marca aún → placeholder ("—").
- **KPI Sesiones:** `sesionesEsteMes`, entero ≥ 0, con subtexto "este mes".
- **Sesiones recientes:** lista ordenada por `fecha` descendente; se muestran las **N más recientes** (N a fijar en implementación; prototipo muestra 4). Cada ítem: badge de estilo, fecha legible (`Mié 2 Jul`), `{distancia}m · {largos} largos` y el `tiempo` formateado.
- **Formato de tiempo:** `< 60 s` → `SS.CCs` (`27.60s`); `≥ 60 s` → `M:SS.CC` (`2:28.60`).

### Resolución: semántica del color de tarjeta (decidido 2026-07-08)

El color del **badge y del tiempo** de cada tarjeta es **semántico** (opción (b)):
- Si la marca es **Personal Best** de su modalidad (`esPersonalBest == true`) → se pinta en **rojo** (`--color-marker-red`), resaltando el récord.
- El resto de marcas → color **por estilo** (cada `Estilo` tiene su color fijo de la caja de rotuladores, según [`common_badge_estilo`](../../design/common/common_badge_estilo.md)). Dos marcas del mismo estilo comparten color.

Badge y tiempo de una misma tarjeta usan **el mismo color**. No se introducen colores fuera de la paleta de rotuladores.

### Eliminar una marca (resuelto 2026-07-10)

- Cada tarjeta de "Sesiones recientes" es **desplazable lateralmente** (swipe-to-delete, ver [`common_swipe_eliminar`](../../design/common/common_swipe_eliminar.md)): al deslizarla (en cualquier dirección) revela un fondo de aviso y, al completar el gesto, se abre un **diálogo de confirmación** — el borrado NO ocurre con el swipe solo.
- El usuario siempre es dueño de sus propias marcas: no hay comprobación de permisos en esta pantalla (a diferencia del borrado de la marca de un nadador desde `team`, ver [`04_team_page.md`](../04_team/04_team_page.md)).
- Confirmado el borrado: la marca se elimina de forma **definitiva** (sin papelera). La lista, los KPIs (`mejorTiempo`, `sesionesEsteMes`) y el Personal Best de la modalidad se recalculan solos porque la fuente es reactiva (`Flow`) — no hace falta refrescar a mano.
- Cancelado el diálogo: la tarjeta vuelve a su posición, sin cambios.

---

## 5. Contratos de datos / API

- `getMyTimesDashboard(userId): MyTimesUiState` — devuelve usuario, KPIs y sesiones recientes en una sola carga.
- `eliminarMarca(id)` — borra una marca por id; reactivo (no requiere recarga manual del dashboard).
- Fuente: repositorio de marcas (local en modo invitado; remoto + caché si hay cuenta). Definir en la capa de datos según arquitectura.
- Navegación expuesta al llamador: `onIniciarSesion()` → timer, `onVerProgreso()` → stats, `onAbrirMarca(id)` → detalle, `onCambiarPestaña(destino)`, `onEliminarMarca(id)` → borra tras confirmar.

---

## 6. Estados no felices

| Estado | Condición | Comportamiento |
|---|---|---|
| **Cargando** | Datos en tránsito | Placeholders/skeleton en KPIs y lista. |
| **Vacío** | `sesionesRecientes` vacía | Bloque "Sesiones recientes" muestra **estado vacío con borde discontinuo** (ver `common_estado_vacio`) invitando a *Iniciar sesión*. KPIs muestran "—". |
| **Error** | Fallo de carga | Mensaje de error con acción *Reintentar*; KPIs y lista no se renderizan a medias. |
| **Sin equipo** | `equipo == null` (p. ej. invitado) | Se oculta la línea "Equipo: …"; el resto funciona igual. |
| **Offline** | Sin red y sin caché | Se muestran datos locales si existen; si no, estado vacío/erroneo según el caso. |

---

## 7. Criterios de aceptación (verificables)

1. Al entrar autenticado con datos, se ven: saludo con nombre, KPIs (mejor tiempo + sesiones del mes) y lista de sesiones recientes ordenada por fecha desc.
2. Si el usuario tiene equipo, aparece "Equipo: {equipo}"; si no, esa línea no se renderiza.
3. Tiempos < 60 s se muestran como `SS.CCs`; ≥ 60 s como `M:SS.CC`.
4. Pulsar **Iniciar sesión** navega a la pestaña **timer**; **Ver progreso** navega a **stats**.
5. La barra inferior marca **Mis Tiempos** como activa y permite ir a stats/timer/team/settings.
6. Sin marcas registradas, "Sesiones recientes" muestra el estado vacío (no una lista en blanco) y los KPIs muestran "—".
7. Ante fallo de carga se muestra el estado de error con *Reintentar*, sin datos parciales.
8. Ningún valor visual está fijado en esta spec: todo color/tipografía/espaciado se toma de [`../../design/DESIGN.md`](../../design/DESIGN.md).
9. Deslizar lateralmente una tarjeta de sesión abre un diálogo de confirmación; solo tras confirmar desaparece la marca de la lista y se recalculan KPIs/PB. Cancelar el diálogo deja la tarjeta intacta.
10. La barra de navegación inferior nunca oculta la última tarjeta de la lista al hacer scroll hasta el final.

---

## 8. Componentes de la pantalla

| Componente | Tipo | Ficha |
|---|---|---|
| Encabezado de saludo | Propio | [`comp_encabezado_saludo`](../../design/components/comp_encabezado_saludo.md) |
| Encabezado de sección ("Sesiones recientes") | Propio | [`comp_encabezado_seccion`](../../design/components/comp_encabezado_seccion.md) |
| Tarjeta de sesión reciente | Propio | [`comp_tarjeta_sesion`](../../design/components/comp_tarjeta_sesion.md) |
| Tarjeta KPI (Mejor tiempo / Sesiones) | Común | [`common_tarjeta_kpi`](../../design/common/common_tarjeta_kpi.md) |
| Botón de acción (Iniciar sesión / Ver progreso) | Común | [`common_boton_primario`](../../design/common/common_boton_primario.md) |
| Badge de estilo | Común | [`common_badge_estilo`](../../design/common/common_badge_estilo.md) |
| Estado vacío (borde discontinuo) | Común | [`common_estado_vacio`](../../design/common/common_estado_vacio.md) |
| Barra de navegación inferior | Común | [`common_barra_navegacion`](../../design/common/common_barra_navegacion.md) |
| Swipe-to-delete (borrar sesión) | Común | [`common_swipe_eliminar`](../../design/common/common_swipe_eliminar.md) |
