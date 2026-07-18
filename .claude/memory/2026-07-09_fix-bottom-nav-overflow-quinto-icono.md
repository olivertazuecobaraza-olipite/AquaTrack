# Fix bottom nav bar: quinto icono (Settings) invisible por overflow en "Mis Tiempos"

**Fecha:** 2026-07-09
**Alcance:** `core/ui/components/BottomNavBar.kt` (página `times` / cualquier página con etiqueta activa larga)
**Spec relacionada:** `.claude/design/common/common_barra_navegacion.md` (actualizada en este mismo cambio)

> Continúa el trabajo de `2026-07-09_bottom-nav-iconos-y-pildora-animada.md` (píldora flotante + `AnimatedVisibility` de la etiqueta), que introdujo el bug corregido aquí.

---

## ✅ Qué se ha hecho

- `BottomNavBar.kt`: el contenedor de los 5 ítems se envolvió en `BoxWithConstraints` para leer el `maxWidth` real disponible en tiempo de layout.
- Se calcula `labelMaxWidth = (maxWidth − anchoItemActivoSinEtiqueta − 4 × anchoItemInactivo).coerceAtLeast(0.dp)` y se aplica como `Modifier.widthIn(max = labelMaxWidth)` al `Text` de la etiqueta del ítem activo (junto con `maxLines = 1`, `softWrap = false` y `overflow = TextOverflow.Ellipsis`, ya presentes de antes).
- Se mantiene `Arrangement.SpaceBetween` con ancho intrínseco por ítem (sin `weight()`), preservando el ajuste de la píldora flotante al contenido real.
- `.claude/design/common/common_barra_navegacion.md` actualizada con la explicación del cálculo dinámico de ancho de etiqueta y la garantía de que los 5 ítems nunca superan el ancho del contenedor.

## ⏸️ Qué NO se ha hecho (pendientes)

- No se verificó visualmente en dispositivo/emulador (sin acceso a UI en este entorno); solo compilación y tests.
- Los otros 2 fixes pedidos originalmente por el programador (alturas de `KpiRow`/`ActionRow`, fondo tipo libreta) quedan **fuera de este registro** — se documentan en ciclos de memoria separados.

## 🔧 Qué se ha arreglado

- Bug: el quinto icono (Settings/Profile) desaparecía del viewport en la página "Mis Tiempos" porque la etiqueta activa más larga ("Mis Tiempos") desbordaba el conjunto de 5 ítems, empujando el último fuera del ancho visible.
- Sin test de regresión automatizado: es un componente de presentación Compose puro sin lógica de dominio, coherente con el resto de `core/ui/components` (ninguno tiene tests unitarios).

## ⚠️ Errores encontrados y cómo se solucionaron

| Error | Causa | Solución |
|---|---|---|
| Ronda 1 rechazada por sdd-reviewer: `weight(1f)` en los 5 items | Los slots iguales rompían el ajuste de la píldora flotante al contenido (cubría espacio vacío del slot); además, con `navIconSize=22dp` y `spacing.s2=16dp` reales, ni el icono solo cabía en 1/5 de un ancho de 360dp | Se revirtió a ancho intrínseco por ítem (`Arrangement.SpaceBetween`, sin `weight`) |
| Ronda 2 rechazada por sdd-reviewer: `TextOverflow.Ellipsis` sin ancho acotado | Compose mide el `Text` a su ancho natural; sin `widthIn`/`weight` real, el `Ellipsis` nunca se activa — el cálculo de "espacio sobrante" vivía solo en un comentario, no en una restricción de layout real | Se acota el ancho con `Modifier.widthIn(max = labelMaxWidth)` calculado dinámicamente |
| Riesgo de desalineación entre cálculo manual y valores reales del theme | Un cálculo aritmético fijo en comentario queda obsoleto silenciosamente si cambian tokens de `spacing`/tipografía | Se usa `BoxWithConstraints` para leer `maxWidth` real en tiempo de layout en vez de asumir un ancho de pantalla fijo; el reviewer verificó la identidad algebraica (confirmando que un ítem inactivo en reposo no reserva el gap icono-etiqueta, por cómo `AnimatedVisibility` omite el nodo cuando está oculto) y comprobó que la suma de anchos de los 5 ítems iguala exactamente `maxWidth` |

**Lección clave:** en Compose, "dar `weight()` a hijos de un `Row` para que quepan" y "poner `TextOverflow.Ellipsis` sin acotar el ancho real" son antipatrones tentadores pero rotos para contenido de ancho variable dentro de un contenedor compartido con elementos de ancho fijo. La única garantía real es calcular el presupuesto de ancho dinámicamente con `BoxWithConstraints` y aplicarlo como límite duro (`widthIn(max = ...)`), nunca confiar en que "el layout ya lo hará caber" ni en aritmética fija en comentarios.

---

**Resultado de la revisión (sdd-reviewer):** RECHAZADO (ronda 1: `weight()` rompe píldora + no cabe) → RECHAZADO (ronda 2: `Ellipsis` sin ancho acotado, no se activa) → APROBADO (ronda 3: `BoxWithConstraints` + `widthIn` calculado dinámicamente, verificado algebraicamente).
**Tests:** `compileCommonMainKotlinMetadata` y `compileAndroidMain` → BUILD SUCCESSFUL. `allTests` → sin regresiones. Sin tests nuevos (componente Compose puro sin lógica de dominio).
