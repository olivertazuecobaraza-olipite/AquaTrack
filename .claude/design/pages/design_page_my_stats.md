# Diseño de página: my_stats (Estadísticas)

**Basado en:** [`../DESIGN.md`](../DESIGN.md) (estilo hand-drawn / doodle)
**Spec funcional:** [`../../docs/02_my_stats/02_my_stats_page.md`](../../docs/02_my_stats/02_my_stats_page.md)

> Todos los valores visuales se expresan como **tokens de `../DESIGN.md`** (`--color-*`, `--radius-doodle`, `--space-*`…), nunca valores sueltos.

---

## 1. Propósito visual

Pantalla de análisis con tono "cuaderno de laboratorio": fondo papel con líneas de libreta, un panel de filtros tipo nota, un gráfico de líneas dibujado a mano (trazo grueso, puntos redondos) y dos tarjetas KPI escritas a mano. La jerarquía guía la lectura: título → filtros → gráfico → resumen (KPIs) → navegación.

## 2. Layout general (de arriba abajo)

1. **Encabezado de página** — "ESTADÍSTICAS 📊" en fuente marker + subtítulo "Tu progreso en el tiempo". → `common_encabezado_pagina`
2. **Panel de filtros** — card tintada con dos filas separadas por línea discontinua: *📏 Distancia* + selector "Todos" y *🏊 Estilo* + selector "Todos". → `comp_panel_filtros` (contiene dos `common_selector_desplegable`).
3. **Gráfico de evolución** — card blanca tipo nota con título "⏱ TIEMPO POR SESIÓN (SEG)" y el gráfico de líneas. → `comp_grafico_evolucion`
4. **Fila de KPIs** — dos `common_tarjeta_kpi` lado a lado: *Mejor tiempo* (🏆, `--color-success`) y *Promedio* (📊, `--color-accent`).
5. **Barra de navegación inferior** fija — `common_barra_navegacion`, pestaña *Estadísticas* activa.

- Fondo global: `--color-bg` con líneas de cuaderno (`--color-paper-line`) muy sutiles.
- Espaciado entre bloques: `--space-3`; padding lateral de pantalla: `--space-2`/`--space-3`.
- Inclinación orgánica: cada card varía levemente su rotación (-1° a 1°) y su `--radius-doodle`; no todas idénticas (regla de `DESIGN.md` §9).

## 3. Tabla de componentes

| Componente | Propio/Común | Ficha |
|---|---|---|
| Encabezado de página | Común | [`../common/common_encabezado_pagina.md`](../common/common_encabezado_pagina.md) |
| Panel de filtros | Propio | [`../components/comp_panel_filtros.md`](../components/comp_panel_filtros.md) |
| Gráfico de evolución | Propio | [`../components/comp_grafico_evolucion.md`](../components/comp_grafico_evolucion.md) |
| Selector desplegable | Común | [`../common/common_selector_desplegable.md`](../common/common_selector_desplegable.md) |
| Tarjeta KPI | Común | [`../common/common_tarjeta_kpi.md`](../common/common_tarjeta_kpi.md) |
| Estado vacío | Común | [`../common/common_estado_vacio.md`](../common/common_estado_vacio.md) |
| Barra de navegación | Común | [`../common/common_barra_navegacion.md`](../common/common_barra_navegacion.md) |

## 4. Estados y jerarquía

- **Con datos:** layout completo descrito arriba.
- **Vacío (sin marcas):** el bloque 3 (gráfico) se sustituye por `common_estado_vacio`; KPIs muestran "—".
- **Vacío por filtro:** dentro del card del gráfico, el área de trazado muestra el estado vacío ("Sin marcas para este filtro"); el marco del gráfico y su título se mantienen. KPIs "—".
- **Cargando:** gráfico y KPIs como skeleton (silueta con `--color-surface` y borde tenue).
- **Error:** card de error con `--color-danger` en el borde/acento y acción *Reintentar*.

## 5. Notas de coherencia

- Los colores de los dos KPIs (`--color-success` para Mejor tiempo, `--color-accent` para Promedio) salen de la caja de rotuladores; coinciden con el criterio de `common_tarjeta_kpi`.
- El trazo del gráfico usa `--color-accent` (azul rotulador) con puntos rellenos; rejilla en `--color-paper-line` discontinua. Detalle en `comp_grafico_evolucion`.
- El emoji del título y los emojis de las filas de filtro son decorativos; no sustituyen a la etiqueta de texto.
