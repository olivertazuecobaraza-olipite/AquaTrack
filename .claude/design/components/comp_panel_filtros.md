# Componente: Panel de filtros

**Usado en:** design_page_my_stats.md
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Card tipo "nota")

## Descripción
Card tipo nota que agrupa los controles de filtrado de la pantalla de estadísticas. Contiene dos filas —**Distancia** y **Estilo**— cada una con su etiqueta+emoji a la izquierda y un `common_selector_desplegable` a la derecha, separadas por una línea discontinua tipo cuaderno.

## Anatomía
- Contenedor card con fondo tintado cálido (más papel que blanco) para diferenciarlo del gráfico.
- Fila 1: 📏 + etiqueta `Distancia` (`--font-family-hand`) · a la derecha, selector (`common_selector_desplegable`).
- Separador: línea discontinua (`--color-paper-line`).
- Fila 2: 🏊 + etiqueta `Estilo` (`--font-family-hand`) · a la derecha, selector (`common_selector_desplegable`).

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | `--color-bg` (tinte papel; alternativa: `--color-marker-yellow` a muy baja opacidad) |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Etiqueta de fila | `--font-family-hand` + `--font-size-lg` + `--color-ink` |
| Separador entre filas | `--color-paper-line` (discontinuo) |
| Padding | `--space-3` |
| Separación interna entre filas | `--space-2` |

## Estados
- **Normal:** ambos selectores en su valor actual (por defecto "Todos").
- **Deshabilitado (sin datos):** selectores atenuados cuando no hay marcas que filtrar (ver `docs` §6).

## Notas de comportamiento visual
- Leve rotación de card (-0.5° a 0.5°), distinta de la del gráfico y KPIs para no clonar (`DESIGN.md` §9).
- Los emojis (📏 / 🏊) son decorativos y acompañan a la etiqueta de texto, no la sustituyen.
- La disposición etiqueta-izquierda / selector-derecha se mantiene idéntica en las dos filas para lectura en columna.
