# Fase 3 — my_stats (Estadísticas)

**Fecha:** 2026-07-08
**Alcance:** feature/stats (domain, presentation), 3 componentes comunes nuevos/ampliados (`PageHeader`/`DropdownSelector` ya existían de Fase 2; nuevo `DashedRowDivider`; `KpiCard.subtitle` ahora opcional), core/ui/theme (5 tokens de gráfico), core/navigation
**Spec relacionada:** `docs/02_my_stats/02_my_stats_page.md`, `design/pages/design_page_my_stats.md`, `design/components/comp_panel_filtros.md`, `design/components/comp_grafico_evolucion.md`

---

## ✅ Qué se ha hecho

- **Sin decisiones abiertas** (a diferencia de Fases 1 y 2): esta spec estaba completamente resuelta, ninguna pregunta al programador.
- **Consulta a la skill `dataviz`** antes de escribir el gráfico (trigger explícito: "cualquier chart"). El color/trazo ya estaban fijados por `DESIGN.md` (grid discontinua, puntos con contorno ink — decisiones de marca conscientes, no anti-patrones por descuido); se aplicó la guía de FORMA/EJES: eje Y con máximo "redondo" (no el máximo exacto), un solo punto → sin línea (coincide literalmente con spec §6), adelgazado de etiquetas del eje X cuando hay muchos puntos, sin tooltip/hover (fuera de alcance de la spec, evita scope creep).
- **Dominio stats** (puro, sin I/O): `FiltroEstadisticas`, `PuntoEvolucion`, `ResumenEstadisticas`, `MyStatsDashboard` — `feature/stats/domain/model/`. `CalcularEstadisticas` (agregación pura: filtro AND, `distanciasDisponibles` calculado sobre **todas** las marcas no sobre el subconjunto filtrado — spec §4 explícito). `ObserveMarcasDeSesion` (resuelve `userId` de la sesión + observa marcas, mismo patrón que `GetMyTimesDashboard`/timer).
- **`TimesRepository` reutilizado sin tocar** (solo lectura vía `observeMarcas`, ya existente desde Fase 1): stats es 100% consumidor, no añade escrituras.
- **`MyStatsViewModel`:** `combine(marcasFlow, filtro)` para que cualquier cambio de filtro recalcule serie y KPIs **a la vez** sin re-suscribirse a la BD (criterio §7.3). `MyStatsUiState` distingue el vacío **global** (`Empty`, sin ninguna marca, filtros sin opciones reales) del vacío **por filtro** (`Content` con `serie` vacía pero `distanciasDisponibles` no vacía) por la FORMA del estado, no por un estado adicional — capta exactamente la distinción de la spec §6 (selectores deshabilitados vs. activos).
- **UI — `FilterPanel`** (`comp_panel_filtros`): card tintada con opción "Todos" (a diferencia del selector de timer, que no la tiene).
- **UI — `EvolutionChart`** (`comp_grafico_evolucion`): gráfico de líneas real dibujado con `Canvas` + `TextMeasurer` (sin librería de charts). Grid discontinua, línea+puntos accent con contorno ink, caso de un solo punto sin línea, mensaje "Sin marcas para este filtro" dentro del marco cuando la serie está vacía.
- **Componente común promovido:** `DashedRowDivider` — el separador discontinuo "tipo cuaderno" se necesitaba ya en dos páginas (timer y stats), se extrajo a `core/ui/components/` y `ModalitySelectorCard` (timer) se refactorizó para consumirlo en vez de su duplicado privado.
- **5 tokens de theme nuevos** en `DoodleDefaults` (`chartHeight`, `chartPointRadius`, `chartYAxisLabelWidth`, `chartXAxisLabelHeight`, `chartAxisLabelGap`): la ficha del gráfico fija color/trazo pero no dimensiones exactas de layout; se centralizaron en el theme en vez de dejarlas como constantes privadas del componente, por consistencia con el resto del sistema.
- **`KpiCard.subtitle` ahora nullable:** my_stats no tiene subtexto propio por KPI (a diferencia de my_times); se omite la línea en vez de renderizar un hueco vacío reservado. Cambio retrocompatible (parámetros nombrados en todas las llamadas existentes).
- **Navegación real conectada:** `Stats` renderiza `MyStatsRoute` (sustituye el placeholder de Fase 0); subtítulo de la pantalla actualizado a "Tu progreso en el tiempo" para que coincida exactamente con la ficha (el placeholder tenía "Tu evolución").
- **DI:** `feature/stats/di/StatsModule.kt` (`statsModule`), añadido a `AppModule.kt`.
- **Tests (commonTest):** `CalcularEstadisticasTest` (6 casos: orden, filtro AND, distancias sobre conjunto total, resumen min/media, filtro sin coincidencias, lista vacía), `MyStatsViewModelTest` (5 casos con Turbine: vacío global, filtro por defecto, recálculo simultáneo, vacío por filtro con distancias reales, un solo punto).

## ⏸️ Qué NO se ha hecho (pendientes)

- Interacción táctil sobre el gráfico (tap para ver valor exacto de un punto): no está en la spec/ficha, deliberadamente fuera de alcance para no inventar UI no pedida.
- Nada más pendiente propio de esta fase.

## 🔧 Qué se ha arreglado

- Nada que corregir de un bug previo (primera implementación de la página).

## ⚠️ Errores encontrados y cómo se solucionaron

| Error | Causa | Solución |
|---|---|---|
| `Unresolved reference 'drawText'` en `EvolutionChart.kt` (los 3 targets) | Falta el import de la función de extensión `androidx.compose.ui.text.drawText` sobre `DrawScope` (necesaria para pintar las etiquetas de los ejes dentro del `Canvas`) | Añadido el import |

---

**Resultado de la revisión (sdd-reviewer):** APROBADO — auditoría de conformidad (cero valores visuales fuera de `core/ui/theme`, cero `!!`/`GlobalScope`/dispatchers hardcodeados, `when` exhaustivo, regla de dependencia respetada, sin TODOs) + verificación de los 10 criterios de aceptación de `docs/02_my_stats/02_my_stats_page.md` §7, todos cumplidos.
**Tests:** `./gradlew :shared:allTests --rerun-tasks` → BUILD SUCCESSFUL en 11s, 50 tests × 2 targets (Android host + iOS simulator), 0 fallos, 0 errores (11 nuevos de esta fase). `./gradlew :shared:build` → BUILD SUCCESSFUL en los 3 targets, sin warnings propios.
