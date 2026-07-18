# Componente: Historial rápido

**Usado en:** [`../pages/design_page_profile_settings.md`](../pages/design_page_profile_settings.md)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Card tipo "nota")

## Descripción
Card tipo nota con un título ("TU HISTORIAL RÁPIDO") y **tres columnas de métricas** en fila: cada columna es un emoji arriba, un valor grande escrito a mano en el centro y una etiqueta corta abajo. Métricas: 📅 Sesiones (`18`), 🏆 Mejor (`27.60s`), 🔄 Estilos (`5`). Las columnas se separan con líneas discontinuas verticales.

## Anatomía
- Contenedor card (nota).
- **Título:** "TU HISTORIAL RÁPIDO" en `--font-family-marker`.
- **Tres columnas** (mismo patrón visual que `common_tarjeta_kpi`, pero inline en una sola card):
  - Emoji superior (decorativo).
  - Valor grande en `--font-family-hand`, coloreado con un `--color-marker-*`.
  - Etiqueta en `--color-text-secondary`.
- **Separadores:** líneas discontinuas verticales (`--color-paper-line`) entre columnas.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | `--color-surface` |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Título | `--font-family-marker` + `--font-size-lg` + `--color-ink` |
| Valor grande | `--font-family-hand` + `--font-size-xl` + `--color-accent` |
| Etiqueta | `--font-family-base` + `--font-size-sm` + `--color-text-secondary` |
| Separador columnas | línea discontinua `--color-paper-line` |
| Padding | `--space-3` |

## Estados
- **Normal:** tres métricas con valor.
- **Sin dato:** cada métrica sin valor muestra "—" en `--color-text-secondary`.
- **Cargando:** skeleton de las tres cifras.

## Notas de comportamiento visual
- Reutiliza el lenguaje de "valor grande" de `common_tarjeta_kpi`; se documenta aparte por ser un **layout de 3 columnas en una sola card**, no cards KPI independientes.
- Los emojis son decorativos; la etiqueta de texto siempre acompaña (`DESIGN.md` §9).
- Ligera rotación de la card distinta de las demás (`DESIGN.md` §9).
