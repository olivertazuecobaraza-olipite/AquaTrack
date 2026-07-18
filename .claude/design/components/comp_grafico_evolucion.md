# Componente: Gráfico de evolución

**Usado en:** design_page_my_stats.md
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (secciones 5, 6 y 7 — trazo, card y iconografía doodle)

## Descripción
Gráfico de líneas dentro de una card tipo nota que representa la **evolución temporal** de las marcas del conjunto filtrado. Título con emoji arriba, ejes con etiquetas escritas a mano y una línea de trazo grueso con puntos redondos por marca. Mapea `MyStatsUiState.serie` (ver [`../../docs/02_my_stats/02_my_stats_page.md`](../../docs/02_my_stats/02_my_stats_page.md) §3).

## Anatomía
- Contenedor card (nota) con título "⏱ TIEMPO POR SESIÓN (SEG)" en `--font-family-marker`.
- **Eje Y** (segundos): etiquetas numéricas (`0`, `85`, `170`, `255`, `340`) en `--font-family-base`.
- **Eje X** (fechas): etiquetas legibles (`Jue 5`, `Lun 9`, `Dom 15`…) en `--font-family-base`.
- **Rejilla:** líneas horizontales/verticales discontinuas muy sutiles.
- **Serie:** línea continua de trazo grueso que une los puntos; cada punto es un círculo relleno con contorno ink.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo card | `--color-surface` |
| Borde card | `--border-width` + `--color-ink` |
| Radio card | `--radius-doodle` |
| Sombra card | `--shadow-sketch` |
| Título | `--font-family-marker` + `--font-size-lg` + `--color-ink` |
| Etiquetas de ejes | `--font-family-base` + `--font-size-sm` + `--color-text-secondary` |
| Rejilla | `--color-paper-line` (discontinua) |
| Línea de la serie | `--color-accent` (trazo grueso ~`--border-width`) |
| Puntos | relleno `--color-accent` + contorno `--color-ink` |
| Padding | `--space-3` |

## Estados
- **Con datos (≥2 puntos):** línea + puntos.
- **Un punto:** solo el punto, sin segmento de línea (ver `docs` §6).
- **Vacío por filtro:** área de trazado sustituida por mensaje "Sin marcas para este filtro" (coordina con `common_estado_vacio`); se conservan marco y título.
- **Cargando:** silueta/skeleton del área de trazado.

## Notas de comportamiento visual
- El trazo de la línea imita mano alzada: grosor ligeramente variable, no vectorial perfecto (`DESIGN.md` §5).
- La rejilla es discreta para no competir con el trazo de la serie (densidad de datos, `DESIGN.md` §1 "cuándo evitarlo").
- Color de la serie siempre dentro de la caja de rotuladores; por defecto `--color-accent`. No introducir colores ajenos a la paleta.
- Los valores de ejes (rangos, fechas) provienen del estado (`docs` §3), no se hardcodean.
