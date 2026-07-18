# Diseño de página: timer (Cronómetro)

**Basado en:** [`../DESIGN.md`](../DESIGN.md) (estilo hand-drawn / doodle)
**Spec funcional:** [`../../docs/03_timer/03_timer_page.md`](../../docs/03_timer/03_timer_page.md)

> Todos los valores visuales se expresan como **tokens de `../DESIGN.md`** (`--color-*`, `--radius-doodle`, `--space-*`…), nunca valores sueltos.

---

## 1. Propósito visual

Pantalla de acción con tres "momentos" claramente distintos sobre el mismo fondo papel: **preparación** (elegir modalidad, tono tranquilo), **listo** (pausa de confirmación antes de nadar) y **cronometraje** (tiempo protagonista, botones de colores tipo caja de rotuladores). La jerarquía en cada fase: título → (contexto) → foco de la fase → acciones → navegación.

## 2. Layout general (de arriba abajo)

### Fase PREPARACIÓN (imagen 1)
1. **Encabezado de página** — "CRONÓMETRO ⏱" en fuente marker + subtítulo "Prepara tu sesión antes de nadar". → `common_encabezado_pagina`
2. **Selector de modalidad** — card blanca tipo nota con dos filas separadas por línea discontinua: *🏊 Estilo* + selector "Libre ▾" y *📏 Distancia* + selector "100m ▾". → `comp_selector_modalidad` (contiene dos `common_selector_desplegable`).
3. **Botón "✅ Listo para nadar"** — botón sticker ancho en `--color-success`. → `common_boton_primario` (variante *éxito*).
4. **Barra de navegación inferior** fija, pestaña *Cronómetro* activa. → `common_barra_navegacion`

### Fase LISTO (resuelto 2026-07-09)
1. **Encabezado de página** — mismo componente; subtítulo cambia a "Pulsa Iniciar cuando estés en el agua". → `common_encabezado_pagina`
2. **Chip de modalidad** — píldora centrada "🏊 Libre · 100m" (mismo componente que en CRONOMETRANDO). → `comp_chip_modalidad`
3. **Display del cronómetro** — mismo componente que en CRONOMETRANDO, pero en reposo: tiempo en `00:00` sin animación de conteo. → `comp_display_cronometro`
4. **Botón "▶️ Iniciar"** — botón sticker ancho en `--color-success` (mismo tratamiento visual que "Listo para nadar"). → `common_boton_primario` (variante *éxito*).
5. **Barra de navegación inferior** fija, pestaña *Cronómetro* activa. → `common_barra_navegacion`

### Fase CRONOMETRANDO / PAUSADO (imagen 2)
1. **Encabezado de página** — mismo componente; subtítulo cambia a "Registra tu sesión de entrenamiento". → `common_encabezado_pagina`
2. **Chip de modalidad** — píldora centrada "🏊 Libre · 100m". → `comp_chip_modalidad`
3. **Display del cronómetro** — card blanca tipo nota con el tiempo grande escrito a mano (`5.44s`, `--color-accent`) y subtexto "Largo actual: 5.44s". → `comp_display_cronometro`
4. **Rejilla de acciones 2×2** — cuatro botones sticker: *⏸ Pausar* (`--color-warning`), *🏊 Largo* (`--color-marker-purple`), *✅ Guardar* (`--color-success`), *↻ Reiniciar* (`--color-danger`). → `common_boton_primario` (variantes de acción).
5. **Barra de navegación inferior** fija, pestaña *Cronómetro* activa. → `common_barra_navegacion`

- Fondo global: `--color-bg` con líneas de cuaderno (`--color-paper-line`) muy sutiles.
- Espaciado entre bloques: `--space-3`; padding lateral de pantalla: `--space-2`/`--space-3`.
- Inclinación orgánica: cada card/botón varía levemente su rotación (-1° a 1°) y su `--radius-doodle`; no todas idénticas (regla de `DESIGN.md` §9).

## 3. Tabla de componentes

| Componente | Propio/Común | Ficha |
|---|---|---|
| Encabezado de página | Común | [`../common/common_encabezado_pagina.md`](../common/common_encabezado_pagina.md) |
| Selector de modalidad | Propio | [`../components/comp_selector_modalidad.md`](../components/comp_selector_modalidad.md) |
| Chip de modalidad | Propio | [`../components/comp_chip_modalidad.md`](../components/comp_chip_modalidad.md) |
| Display del cronómetro | Propio | [`../components/comp_display_cronometro.md`](../components/comp_display_cronometro.md) |
| Selector desplegable | Común | [`../common/common_selector_desplegable.md`](../common/common_selector_desplegable.md) |
| Botón de acción | Común | [`../common/common_boton_primario.md`](../common/common_boton_primario.md) |
| Barra de navegación | Común | [`../common/common_barra_navegacion.md`](../common/common_barra_navegacion.md) |
| Diálogo de confirmación (Reiniciar) | Propio | [`../components/comp_dialogo_confirmacion.md`](../components/comp_dialogo_confirmacion.md) |

## 4. Estados y jerarquía

- **Preparación:** modalidad + botón único de éxito; el resto de pantalla respira (mucho espacio vacío, coherente con el prototipo).
- **Listo:** mismo chip + display que Cronometrando, pero el tiempo está quieto en `00:00` (sin la sensación de urgencia del conteo activo) y un único botón de éxito ("Iniciar") — pausa deliberada entre "elegir modalidad" y "empezar a nadar", para que el toque que confirma la modalidad no sea el mismo que arranca el cronómetro.
- **Cronometrando:** el display del tiempo es el elemento de mayor jerarquía; los 4 botones de acción reparten color por la caja de rotuladores.
- **Pausado:** mismo layout; *Pausar* pasa a *Reanudar* (mismo componente, otra etiqueta/estado). El display se ve "detenido" sin cambiar de estilo.
- **Guardar deshabilitado:** cuando `tiempoTotal == 0`, el botón *Guardar* usa el estado deshabilitado de `common_boton_primario` (opacidad reducida, sin sombra/rotación).
- **Sin referencia (PB/promedio):** si se muestran, con valor "—" (ver spec §6); su ubicación exacta queda pendiente (ver §5).

## 5. Notas de coherencia

- Los colores de los botones de acción salen todos de la caja de rotuladores y son **semánticos**: éxito (`--color-success`) para confirmar/guardar, aviso (`--color-warning`) para pausar, peligro (`--color-danger`) para reiniciar, y `--color-marker-purple` para *Largo* (acción neutra destacada). Regla de máximo dos colores por *fila* de `DESIGN.md`/`common_boton_primario`: aquí conviven en rejilla 2×2, un color por celda.
- El tiempo grande del display usa `--color-accent` (azul rotulador) en `--font-family-hand`, coherente con los "valores grandes" de `common_tarjeta_kpi`.
- El chip `Libre · 100m` comparte el lenguaje visual del badge sticker (`DESIGN.md` §6), tintado suave y leve rotación; detalle en `comp_chip_modalidad`.
- **PB / promedio de la modalidad (resuelto 2026-07-08):** dos líneas pequeñas de contexto bajo el subtexto "Largo actual" del `comp_display_cronometro`, en `--font-family-base` + `--color-text-secondary` ("PB: {tiempo}" / "Promedio: {tiempo}", o "—" si no hay marcas previas). No compiten visualmente con el tiempo principal (mismo nivel jerárquico que el subtexto de largo actual, no el valor grande).
- **Diálogo de confirmación de Reiniciar (resuelto 2026-07-08):** al pulsar *Reiniciar* con tiempo en curso se muestra un diálogo simple con los tokens del sistema (card tipo nota, borde de tinta, radio doodle) y dos acciones (`common_boton_primario` variantes neutra/peligro). Ficha: [`../components/comp_dialogo_confirmacion.md`](../components/comp_dialogo_confirmacion.md). Al confirmar "Descartar" (resuelto 2026-07-10), la pantalla vuelve al layout de la fase **Listo** (§2), no directamente a Cronometrando: mismo motivo que "Listo para nadar" — el toque que descarta el tiempo no debe ser el mismo que arranca el siguiente.
- El emoji del título y los de las filas/botones son decorativos; no sustituyen a la etiqueta de texto (`DESIGN.md` §9).
