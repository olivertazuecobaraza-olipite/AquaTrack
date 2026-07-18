# Componente común: Barra de navegación inferior

**Usado en:** todas las páginas autenticadas (my_times, my_stats, timer, team, profile/settings)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (secciones 5 y 6)

## Descripción
Barra fija en la parte inferior para cambiar entre las 5 pestañas de la app. Contenedor tipo "nota" flotante con las pestañas dentro; la activa se resalta con una píldora de acento.

## Anatomía
- Contenedor pill/tarjeta (fondo `--color-surface`, borde de rotulador, sombra).
- 5 destinos, de izquierda a derecha, cada uno con un icono vectorial doodle propio (`composeResources/drawable/ic_nav_*.xml`, trazo 2.5, sin relleno — el tinte lo pone `Icon(tint = ...)` en runtime):
  1. **Mis Tiempos** — `ic_nav_times` (olas)
  2. **Stats** — `ic_nav_stats` (barras)
  3. **Timer** — `ic_nav_timer` (cronómetro)
  4. **Team** — `ic_nav_team` (persona+)
  5. **Settings** — `ic_nav_settings` (engranaje)
- Ítem activo: **píldora** `--color-accent` con icono + etiqueta en fuente hand (`Mis Tiempos`). Ítems inactivos: solo icono en `--color-ink`, sin etiqueta.
- La píldora es una capa flotante independiente (no el fondo del propio ítem): al cambiar de pestaña **se desliza** hacia la nueva posición con un spring con ligero rebote (`DoodleDefaults.navPillSpring`), en vez de aparecer/desaparecer de golpe. El icono cambia de tinte (`--color-ink` ↔ `--color-bg`) y la etiqueta aparece/desaparece con fade + expandHorizontally.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo contenedor | `--color-surface` |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Píldora activa | `--color-accent` |
| Texto píldora activa | `--color-bg` + `--font-family-hand` |
| Iconos inactivos | `--color-ink` |
| Separación interior | `--space-2` |

## Estados
- **Activo:** píldora de acento con icono + etiqueta.
- **Inactivo:** solo icono ink.
- **Presionado:** leve `wobble` / rotación (ver `DESIGN.md` §8).

## Notas de comportamiento visual
- Solo **una** pestaña activa a la vez; la etiqueta de texto aparece únicamente en la activa.
- La barra **flota** sobre el contenido (no reserva espacio de layout tipo `Scaffold.bottomBar`): el contenido de la página ocupa toda la pantalla y scrollea por debajo.
- **Regla obligatoria — hueco inferior en todo contenido con scroll (resuelto 2026-07-10):** como la barra no reserva espacio de layout, ninguna página lo hace por sí sola: si una pantalla con scroll no añade su propio hueco, el último elemento queda oculto tras la barra al llegar al final. Toda pantalla/lista con scroll debe usar `bottomNavBarContentPadding()` (`core/ui/components/BottomNavBarInsets.kt`) como `bottom` de su `contentPadding`/`padding`, en vez de reinventar el cálculo. El helper suma el alto visual fijo de la barra (`DoodleDefaults.bottomNavBarHeight` = 80dp) + el inset `safeDrawing` real del dispositivo (gesto/home indicator, la misma fuente que usa la propia barra para posicionarse) + un margen de respiro. Aplica a las 6 pantallas con scroll de la app (my_times, my_stats, timer, team → ranking/integrantes, team → detalle de integrante, profile/settings) y a cualquier pantalla nueva que se añada.
- Mantener áreas de toque cómodas pese al estilo (no sacrificar usabilidad, `DESIGN.md` §9).
- **Reparto de ancho por contenido (no a partes iguales):** los 5 destinos **no** se reparten el ancho del contenedor a partes iguales. Cada ítem mide su ancho por contenido: solo icono si está inactivo; icono + etiqueta si es el activo. El contenedor distribuye el espacio sobrante entre los 5 con `SpaceBetween` (no `weight(1f)` uniforme), de modo que el ítem activo queda visiblemente **más ancho** que los inactivos — así en la referencia visual del programador, donde la pestaña activa no mide lo mismo que las demás. Repartir a partes iguales es incorrecto: deja solo ~13dp para la etiqueta del activo (insuficiente incluso para 2-3 letras) y, al forzar un ancho fijo por slot en el mismo `Row` que posiciona la píldora de acento, la píldora deja de ajustarse al contenido y cubre todo el slot vacío, rompiendo el efecto "píldora" descrito arriba.
  Para que este reparto por contenido **nunca desborde** el ancho disponible (los 5 iconos deben ser siempre visibles, sin overflow ni scroll horizontal, sea cual sea el destino activo): el ancho máximo de la etiqueta del ítem activo se acota **dinámicamente**, no con un valor fijo. Se mide en tiempo real (p. ej. con `BoxWithConstraints` o mecanismo equivalente) el ancho disponible del contenedor, se resta el espacio reservado a los 4 iconos inactivos y al icono/gap/padding del propio ítem activo, y el resultado se aplica a la etiqueta como `widthIn(max = ...)`, combinado con `maxLines = 1`, `softWrap = false` y `overflow = TextOverflow.Ellipsis`. Resultado: en el caso normal (pantalla con espacio suficiente, como la referencia visual) la etiqueta se ve completa; solo en condiciones extremas (pantalla muy estrecha o fuente de accesibilidad muy grande) se recorta con "…" en vez de desbordar y empujar/ocultar al ítem vecino. La garantía de "los 5 iconos siempre visibles" queda así demostrada matemáticamente, no por estimación.
  El padding horizontal de cada ítem usa `--space-1` (no `--space-2`, más generoso) y la etiqueta usa el tamaño pequeño de la fuente hand (`--font-size-sm` + `--font-family-hand`), para maximizar el espacio disponible sin salir de los tokens ya definidos en `DESIGN.md`.
