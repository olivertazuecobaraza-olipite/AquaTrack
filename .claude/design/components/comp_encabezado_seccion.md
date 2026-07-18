# Componente: Encabezado de sección

**Usado en:** design_page_my_times.md ("Sesiones recientes")
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Subrayado a mano)

## Descripción
Título de una sección de la pantalla con **subrayado a mano** tipo resaltador. En my_times encabeza la lista de sesiones recientes.

## Anatomía
- Texto del título en `--font-family-marker`, normalmente en mayúsculas.
- Subrayado/resaltador dibujado bajo el texto usando `--color-marker-yellow`.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Texto | `--font-family-marker` + `--font-size-lg` + `--color-ink` |
| Subrayado | `--color-marker-yellow` (opacidad ~0.6, radio irregular) |
| Separación superior | `--space-3` |
| Separación con la lista | `--space-2` |

## Estados
- Único estado (rótulo estático).

## Notas de comportamiento visual
- El subrayado imita un trazo de resaltador (`::after` del ejemplo `.hand-underline` en `DESIGN.md`), no una línea recta perfecta: bordes con radio irregular.
- El subrayado cubre solo el ancho del texto, no toda la fila.

> Nota de reutilización: si una segunda página necesita este mismo encabezado, mover la ficha a `../common/` como `common_encabezado_seccion.md` y actualizar referencias (regla de `../components/README.md`).
