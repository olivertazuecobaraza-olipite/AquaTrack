# Fondo global tipo "papel de cuaderno" en todas las páginas

**Fecha:** 2026-07-09
**Alcance:** `core/ui/theme`, `core/navigation` (`AquaTrackScaffold`), `core/app` (`AppRoot`/`BootstrapLoading`), pantallas de las 5 features (`times`, `stats`, `timer`, `team`, `profile`)
**Spec relacionada:** `.claude/design/common/common_fondo_cuaderno.md` (ficha nueva, creada en la fase de spec de este mismo ciclo)

---

## ✅ Qué se ha hecho

- Ficha de diseño nueva `common_fondo_cuaderno.md` en `.claude/design/common/` describiendo el patrón "papel de cuaderno" (color base + líneas horizontales sutiles).
- `core/ui/theme/DoodleStyle.kt`:
  - Nueva constante `DoodleDefaults.notebookLineSpacing = 32.dp` (espaciado propio, no reutiliza `Spacing` porque tiene otro propósito semántico: separación de líneas de cuaderno, no espaciado de layout).
  - `Modifier.notebookLines(...)`: función `drawBehind` pura que dibuja las líneas horizontales.
  - `@Composable Modifier.notebookBackground()`: wrapper que aplica color base (`colors.background`) + líneas (`colors.paperLine`) leyendo los tokens del theme. Sigue el patrón ya existente de `sketchShadow`/`doodleShadow`.
- `core/navigation/AquaTrackScaffold.kt`: `Box` raíz cambiado de `.background(colors.background)` a `.notebookBackground()`. El patrón se aplica **una sola vez**, en el contenedor raíz, para que quede fijo mientras el contenido con scroll se desplaza por encima (mismo principio de capas que la barra de navegación flotante).
- `core/app/AppRoot.kt`: `BootstrapLoading` (pantalla de carga inicial antes de montar `AquaTrackScaffold`) también recibe `.notebookBackground()`, para que no haya parpadeo de color al pasar del arranque a la app.
- Limpieza de fondos redundantes en 5 pantallas de feature — quitadas 17 llamadas `.background(AquaTrackTheme.colors.background)` en total, que de mantenerse taparían el patrón dibujado en el contenedor raíz:
  - `MyTimesScreen.kt` — 4 llamadas quitadas.
  - `MyStatsScreen.kt` — 4 llamadas quitadas.
  - `TimerScreen.kt` — 2 llamadas quitadas.
  - `TeamScreen.kt` — 4 llamadas quitadas.
  - `ProfileScreen.kt` — 3 llamadas quitadas.

## ⏸️ Qué NO se ha hecho (pendientes)

- Corregir la inconsistencia en `common_fondo_cuaderno.md` (línea 30) que afirma que `doodleDashedBorder` usa `--color-paper-line` — motivo: es documentación preexistente ya inconsistente con `common_estado_vacio.md` y con la implementación real (ambas usan `--color-ink` por defecto), no introducida por este cambio; se deja como cambio de documentación aparte para no mezclar con este ciclo.

## 🔧 Qué se ha arreglado

- Nada (no era un bug, era una feature de diseño visual nueva sin comportamiento previo que corregir).

## ⚠️ Errores encontrados y cómo se solucionaron

Sin errores durante el ciclo. Aprobado a la primera ronda de revisión, sin rechazos — cambio mecánico de "crear modifier + aplicar en raíz + quitar redundancias", sin física de layout competitiva (a diferencia de los otros 2 fixes de UI de esta misma sesión).

**Hallazgo menor detectado en revisión (no bloqueante, deuda preexistente):** `common_fondo_cuaderno.md` (línea 30) documenta que los bordes discontinuos (`doodleDashedBorder`) usan `--color-paper-line`, pero la implementación real y `common_estado_vacio.md` usan `--color-ink` por defecto. Inconsistencia entre fichas de diseño ya existente antes de este cambio; queda pendiente (ver sección anterior).

---

## Contexto de sesión

Este es el tercer y último de 3 fixes de UI pedidos en la misma sesión. Los otros dos ya tienen su propio registro:
- `2026-07-09_fix-bottom-nav-overflow-quinto-icono.md`
- `2026-07-09_fix-alturas-kpirow-actionrow-mytimes.md`

**Resultado de la revisión (sdd-reviewer):** APROBADO (primera ronda, sin rechazos). El reviewer confirmó explícitamente que no queda ningún fondo opaco intermedio (Surface, Box, otro background) entre el contenido de cada pantalla y el patrón del contenedor raíz — el patrón es realmente visible, no solo teóricamente.
**Tests:** `compileCommonMainKotlinMetadata` + `compileAndroidMain` (compilación limpia) y `:shared:allTests` — 172 tests, 0 fallos, sin regresiones.
