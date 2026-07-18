# Barra de navegación: iconos vectoriales reales + píldora animada + flotante

**Fecha:** 2026-07-09
**Alcance:** `core/ui/components/BottomNavBar.kt`, `core/navigation/TopLevelDestinations.kt`, `core/navigation/AquaTrackScaffold.kt`, `core/ui/theme/DoodleStyle.kt`, `composeResources/drawable/`, `composeResources/values/strings.xml`
**Spec relacionada:** `.claude/design/common/common_barra_navegacion.md` (actualizada en este mismo cambio)

---

## ✅ Qué se ha hecho

- Sustituidos los 5 iconos emoji placeholder (`nav_icon_times/stats/timer/team/settings` en `strings.xml`) por Android Vector Drawables reales compartidos vía Compose Resources: `ic_nav_times.xml` (olas), `ic_nav_stats.xml` (barras), `ic_nav_timer.xml` (cronómetro), `ic_nav_team.xml` (persona+), `ic_nav_settings.xml` (engranaje) — trazo 2.5, sin relleno, tinte aplicado en runtime con `Icon(tint = ...)`.
- `TopLevelDestination.iconRes` cambiado de `StringResource` a `DrawableResource`.
- `BottomNavBar` reescrito: la píldora del ítem activo ya no es el fondo del propio ítem, sino una capa flotante independiente que mide la posición real de cada pestaña (`onGloballyPositioned` + `LayoutCoordinates.localPositionOf`) y anima su offset/ancho con un spring con ligero rebote (`DoodleDefaults.navPillSpring`, nuevo) — se desliza entre pestañas en vez de aparecer/desaparecer de golpe. Icono con tinte animado (`animateColorAsState`) y etiqueta con `AnimatedVisibility` (fade + expandHorizontally).
- `AquaTrackScaffold`: se quitó `Scaffold(bottomBar = ...)` (empujaba el contenido) y se sustituyó por un `Box` raíz con el grafo de navegación a pantalla completa y la barra flotando encima (`Alignment.BottomCenter` + `windowInsetsPadding(WindowInsets.safeDrawing.only(Bottom))`). Esto alinea la implementación con lo que la ficha de diseño ya decía ("la barra permanece fija sobre el contenido") pero que la implementación anterior no cumplía.
- Ficha `common_barra_navegacion.md` actualizada: nombres de los assets de icono reales, descripción de la píldora deslizante, aclaración de que la barra flota (no reserva layout).

## ⏸️ Qué NO se ha hecho (pendientes)

- No se verificó visualmente en un dispositivo/emulador Android ni en simulador iOS (sin acceso a UI en este entorno); solo se verificó compilación y tests. Pendiente: comparar el resultado real contra la captura de referencia.
- No se creó un `Shape` elíptico asimétrico nuevo para la píldora ni para el contenedor: se reutilizó `AquaTrackTheme.shapes.pill` (ya existente, `RoundedCornerShape(percent = 50)`) para la píldora y `shapes.doodle` para el contenedor, evitando duplicar el sistema de formas ya establecido en `Shape.kt`.

## 🔧 Qué se ha arreglado

- Bug de layout: la barra empujaba el contenido (`Scaffold.bottomBar`) contradiciendo su propia spec de diseño, que ya especificaba comportamiento flotante.
- Nada de test de regresión aplica (es un componente de presentación sin lógica de dominio; no hay tests unitarios previos para `BottomNavBar`, igual que el resto de componentes de `core/ui/components`).

## ⚠️ Errores encontrados y cómo se solucionaron

| Error | Causa | Solución |
|---|---|---|
| `Unresolved reference 'dp'` en `BottomNavBar.kt` al compilar | Import de `androidx.compose.ui.unit.Dp` en vez de la función de extensión `androidx.compose.ui.unit.dp` | Se corrigió el import |

---

**Resultado de la revisión (sdd-reviewer):** No se ejecutó el subagente `sdd-reviewer` dedicado; se verificó manualmente compilación (`:shared:compileAndroidMain`) y tests (`:shared:testAndroidHostTest`), ambos en verde.
**Tests:** `./gradlew :shared:compileAndroidMain` → BUILD SUCCESSFUL. `./gradlew :shared:testAndroidHostTest` → BUILD SUCCESSFUL (sin tests nuevos requeridos; componente de presentación sin lógica de dominio).
