# Fix: navegación (tab Times no clicable + re-tap), scroll ausente y flujo Listo/Iniciar del timer

**Fecha:** 2026-07-09
**Alcance:** `core/navigation`, `core/ui/components/BottomNavBar`, y las 5 pages autenticadas (`times`, `stats`, `timer`, `team`, `profile`)
**Spec relacionada:** `docs/03_timer/03_timer_page.md`, `design/pages/design_page_timer.md`

---

## ✅ Qué se ha hecho

1. **Tab "Times" no clicable** (hitbox + insets):
   - `core/ui/components/BottomNavBar.kt` — `BottomNavItem` ahora fuerza también `widthIn(min = DoodleDefaults.minTouchTarget)` (antes solo forzaba altura mínima; un ítem inactivo, sin etiqueta, tenía un ancho de toque muy por debajo de los 48dp exigidos por las reglas de accesibilidad del proyecto).
   - `core/navigation/AquaTrackScaffold.kt` — el inset aplicado a la barra pasa de `WindowInsetsSides.Bottom` a `Bottom + Horizontal`, para que el primer/último ítem no queden dentro de la franja de gesto "atrás" de Android (`enableEdgeToEdge()` sin inset horizontal previo).

2. **Re-tap en la pestaña activa = refrescar + scroll to top** (todas las pages, en vez de navegar/animar una page nueva):
   - Nuevo `core/navigation/TabReselection.kt` con la clave `TAB_RESELECTED_KEY`.
   - `AquaTrackScaffold.onSelect` ahora comprueba si el destino ya es el activo; si lo es, en vez de `navController.navigate(...)` incrementa un contador en el `savedStateHandle` de la entry actual (patrón estándar de Navigation Compose para señalizar una entry ya existente).
   - `AquaTrackNavGraph.kt` pasa `entry.savedStateHandle` a cada `*Route`.
   - Cada `*Route` (`MyTimesRoute`, `MyStatsRoute`, `TeamRoute`, `ProfileRoute`) observa ese contador vía `getStateFlow` + `LaunchedEffect`, y en cada re-tap llama a `viewModel.onRetry()` (patrón `retryTrigger` ya existente en los 4 ViewModels) y hace scroll a top de su `LazyListState`/`ScrollState`.
   - `TeamRoute`: además de refrescar, cierra el detalle de integrante si estaba abierto (`onCerrarDetalleIntegrante()`) — decisión confirmada con el programador: re-tap en Team siempre vuelve al listado.
   - `TimerRoute`: **solo** sube el scroll; deliberadamente NO refresca datos ni toca el estado del cronómetro (evita interferir con un cronometraje en curso si el usuario re-toca el icono sin querer).

3. **Scroll ausente en varias pages:**
   - `MyStatsScreen.kt` y `TimerScreen.kt` — `Column` raíz envuelto en `Modifier.verticalScroll(rememberScrollState())`.
   - `team/presentation/components/MemberDetailView.kt` — el listado de marcas (`marks.forEach`) pasa a `LazyColumn`, mismo patrón que el resto de listas de la app. La raíz de `TeamScreen.PanelContent` **no** se envuelve en `verticalScroll` porque ya contiene `LazyColumn`s internos por pestaña (Ranking/Members) — anidar scrolls del mismo eje rompe con "infinite height constraints".
   - `MyTimesScreen.kt` y `ProfileScreen.kt` ya tenían `LazyColumn`; solo se les añadió `state: LazyListState` hospedado en su `*Route` para el punto 2.

4. **Timer: separar "Listo para nadar" de "Iniciar"** (antes, "Listo para nadar" arrancaba el cronómetro al instante):
   - `feature/timer/domain/model/FaseCronometro.kt` — nueva fase `LISTO` entre `PREPARACION` y `CRONOMETRANDO`.
   - `TimerViewModel.onListoParaNadar()` ahora solo transiciona a `LISTO` y resetea contadores a 0, **sin** arrancar el ticker.
   - Nueva `TimerViewModel.onIniciarCronometro()`: arranca el ticker desde `LISTO` (es exactamente lo que antes hacía la segunda mitad de `onListoParaNadar()`).
   - `TimerScreen.kt` — nueva rama `FaseCronometro.LISTO` con el composable `ListoContent` (chip de modalidad + `TimerDisplay` en 0 + botón "▶️ Iniciar", reutilizando componentes existentes).
   - Nuevas strings `timer_action_start` / `timer_action_start_emoji` / `timer_subtitle_listo` en `strings.xml`.
   - Spec y diseño actualizados en el mismo cambio: `docs/03_timer/03_timer_page.md` (§1, §2, §3, §4, §5, §7, §8) y `design/pages/design_page_timer.md` (§1, §2, §4) documentan la fase `LISTO`.

## ⏸️ Qué NO se ha hecho (pendientes)

- No se añadió botón de "volver/cancelar" desde la fase `LISTO` a `PREPARACIÓN` — fuera del alcance pedido por el programador (el único camino hacia adelante es "Iniciar").
- No se verificó en dispositivo/emulador real el fix del tab "Times" (bug de hit-testing en Android con navegación gestual): el diagnóstico se basó en revisión de código (falta de inset horizontal + hitbox por debajo de 48dp), no se pudo reproducir/confirmar en un dispositivo real durante este ciclo.
- No se probó en iOS (todo el código tocado es `commonMain`, pero no hay entorno iOS disponible en este ciclo para verificarlo visualmente).

## 🔧 Qué se ha arreglado

- Bug: tab "Times" de la barra de navegación no respondía al toque — ver punto 1.
- Bug: re-tap en la pestaña activa apilaba/animaba una page nueva en vez de refrescar — ver punto 2.
- Bug: `stats`, `timer` y el detalle de integrante de `team` no permitían hacer scroll con contenido largo — ver punto 3.
- Bug corregido con test de regresión: `TimerViewModel.onListoParaNadar()` ya no arranca el cronómetro solo. `TimerViewModelTest.kt` se actualizó — todos los tests que dependían del comportamiento antiguo ahora insertan `vm.onIniciarCronometro()` tras `onListoParaNadar()`, y se añadieron 3 tests nuevos: `listo_para_nadar_pasa_a_listo_en_cero_sin_arrancar`, `iniciar_cronometro_fuera_de_listo_no_hace_nada`, `iniciar_cronometro_pasa_a_cronometrando_en_cero`.

## ⚠️ Errores encontrados y cómo se solucionaron

Sin errores durante el ciclo (compilación y tests en verde a la primera tras los ajustes de imports).

---

**Resultado de la revisión (sdd-reviewer):** No ejecutado como subagente independiente en este ciclo; verificado directamente por el implementador con `./gradlew :shared:compileAndroidMain` y `./gradlew :shared:testAndroidHostTest` (ambos en verde). Pendiente de revisión manual en dispositivo (ver "Qué NO se ha hecho").
**Tests:** `./gradlew :shared:testAndroidHostTest` → BUILD SUCCESSFUL, sin fallos (incluye `TimerViewModelTest` actualizado con 3 tests nuevos).
