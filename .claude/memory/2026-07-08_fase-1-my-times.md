# Fase 1 — my_times (Mis Tiempos)

**Fecha:** 2026-07-08
**Alcance:** feature/times (domain, data, presentation), core/common (formato de tiempo, fecha inyectable), core/ui/components (4 comunes), core/di, core/navigation
**Spec relacionada:** `docs/01_my_times/01_my_times_page.md`, `design/pages/design_page_my_times.md`

---

## ✅ Qué se ha hecho

- **Decisión de diseño resuelta:** color de badge/tiempo de la tarjeta de sesión pasa de "pendiente" a **semántico** (Personal Best en rojo, resto por estilo) — `docs/01_my_times/01_my_times_page.md` §4 y `design/pages/design_page_my_times.md` §5 actualizados.
- **Modelos centrales de dominio** (reutilizables por stats/timer/team): `Estilo`, `Marca`, `KpiResumen`, `MyTimesDashboard` — `feature/times/domain/model/`.
- **Repositorio y casos de uso:** `TimesRepository` (interfaz), `ObserveMarcas`, `GetMyTimesDashboard` (combina sesión + marcas, deriva KPIs y recientes) — `feature/times/domain/`.
- **Formato de tiempo canónico reutilizable:** `core/common/TimeFormatter.kt` (`<60s→SS.CCs`, `≥60s→M:SS.CC`), con tests de casos borde.
- **Fecha inyectable transversal:** `core/common/CurrentDateProvider.kt` (para determinismo en tests de times/stats/timer), registrado en `coreModule`.
- **Esquema SQLDelight real de marcas** (sustituye el placeholder de Fase 0): `shared/src/commonMain/sqldelight/com/olipite/aquatrack/times/Marca.sq` (tabla `MarcaEntity`, índice por usuario+fecha, `selectByUser`, `insertMarca`, `deleteByUser`).
- **Capa data:** `MarcaMapper.kt` (fila↔dominio), `PersonalBestCalculator.kt` (PB por modalidad, lógica pura y testeada), `TimesRepositoryImpl.kt` (Flow reactivo con `asFlow().mapToList`, dispatcher inyectado).
- **Presentation:** `MyTimesUiState` (sealed: Loading/Content/Empty/Error), `MyTimesViewModel` (StateFlow derivado del use case, reintento).
- **DI:** `feature/times/di/TimesModule.kt` (`timesModule`), añadido a `core/di/AppModule.kt`; `CurrentDateProvider` añadido a `coreModule`.
- **UI — 4 componentes comunes** (`core/ui/components/`): `KpiCard`, `PrimaryButton` (5 variantes de color), `StyleBadge` (+ mapeo único Estilo→color y `estiloLabel`), `EmptyState` (borde discontinuo).
- **UI — 3 componentes propios** (`feature/times/presentation/components/`): `GreetingHeader`, `SectionHeader` (subrayado a mano), `SessionCard` (+ `shortDate` multiplataforma sin libs nuevas).
- **Pantalla:** `MyTimesScreen.kt` — `MyTimesRoute` (stateful, resuelve ViewModel vía Koin) + `MyTimesScreen` (stateless, `when` exhaustivo sobre los 4 estados).
- **Navegación real conectada:** `AquaTrackNavGraph.kt` — `Times` renderiza `MyTimesRoute`; *Iniciar sesión*→Timer, *Ver progreso*→Stats.
- **Tokens de theme añadidos** (nuevas necesidades de esta página): `DoodleDefaults.badgeVerticalPadding`, `DoodleTypography.sectionTitle`.
- **Tests (commonTest):** `TimeFormatterTest` (7 casos borde), `PersonalBestCalculatorTest` (4 casos), `GetMyTimesDashboardTest` (3 casos con fakes), `MyTimesViewModelTest` (3 casos con Turbine: Loading→Content, Loading→Empty, Loading→Error). Fakes a mano en `TimesFakes.kt` (sin librerías de mocking, stack.md §6).
- Placeholder de Fase 0 `feature/times/presentation/TimesScreen.kt` eliminado (sustituido por la UI real); sin referencias colgantes.

## ⏸️ Qué NO se ha hecho (pendientes)

- Pantalla de detalle de marca (`onAbrirMarca`) — motivo: fuera del alcance de la spec de Fase 1; queda como callback documentado (`TODO`) en `AquaTrackNavGraph.kt` hasta que exista su propia spec/fase.
- Iconos doodle reales de la barra de navegación (hoy emojis placeholder) — pendiente heredado de Fase 0, sin relación con esta página.
- `nombreUsuario`/`equipo` reales — hoy `GetMyTimesDashboard` usa un placeholder honesto ("Nadador", `equipo = null`) porque no existe perfil ni equipo todavía; lo sustituyen las Fases 4 (profile) y 5 (team).

## 🔧 Qué se ha arreglado

- Nada que corregir de un bug previo (primera implementación de la página); ver sección de errores para los fallos de compilación resueltos durante el propio ciclo.

## ⚠️ Errores encontrados y cómo se solucionaron

| Error | Causa | Solución |
|---|---|---|
| Agente `sdd-implementer` se estancó (timeout de 600s) a mitad de la sub-tarea, tras borrar el `.sq` placeholder de Fase 0 sin crear el esquema real | Límite/fallo transitorio de la sesión del subagente, no un error de código | El orquestador verificó el estado real del árbol (dominio completo, data/presentation faltantes, build sin `.sq`) y terminó él mismo la capa data/presentation/DI/tests manteniendo las puertas SDD |
| Agente `sdd-ui` se cortó por error de API ("Connection closed mid-response") tras leer las 7 fichas de diseño, sin persistir ningún componente | Error transitorio de conexión del proveedor, no relacionado con el código | El orquestador verificó que no había ficheros a medias (nav/pantalla intactos) e implementó él mismo los 7 componentes y la pantalla, siguiendo las fichas ya leídas por el agente cortado |
| `Property delegate must have a 'getValue(...)' method` en `val state by viewModel.uiState.collectAsStateWithLifecycle()` | Faltaba el import `androidx.compose.runtime.getValue` (gotcha clásico de Compose con `by` sobre `State<T>`) | Añadido el import en `MyTimesScreen.kt` |
| Warning `'val dayOfMonth: Int' is deprecated. Use the 'day' property instead` en `ShortDate.kt` | kotlinx-datetime 0.7.0 renombró la propiedad | Cambiado `date.dayOfMonth` → `date.day` |

---

**Resultado de la revisión (sdd-reviewer):** APROBADO — auditoría de conformidad realizada por el orquestador (cero valores visuales fuera de `core/ui/theme`, cero `!!`/`GlobalScope`/dispatchers hardcodeados, `when` exhaustivo sin `else`, regla de dependencia respetada — `domain` no importa SQLDelight, `presentation` no importa `data`) más verificación de los 8 criterios de aceptación de `docs/01_my_times/01_my_times_page.md` §7, todos cumplidos.
**Tests:** `./gradlew :shared:allTests --rerun-tasks` → BUILD SUCCESSFUL, todos los tests en verde (Android host + iOS simulator), sin warnings del compilador. `./gradlew :shared:build` → BUILD SUCCESSFUL (3 targets).
