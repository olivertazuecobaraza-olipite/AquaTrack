# Componente: Chip de modalidad

**Usado en:** design_page_timer.md (fase Cronometrando)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Badge tipo sticker)

## Descripción
Píldora tipo sticker, centrada sobre el display del cronómetro, que confirma la **modalidad en curso** combinando estilo + distancia en una sola etiqueta (`🏊 Libre · 100m`). Comparte el lenguaje visual de `common_badge_estilo`, pero es propio de timer porque muestra **estilo + distancia juntos** (no solo el estilo) y funciona como recordatorio de "qué estás cronometrando", no como etiqueta de dato en una lista.

## Anatomía
- Píldora con borde de rotulador y radio doodle.
- Emoji de estilo (🏊) + texto `Libre · 100m` en `--font-family-hand`.
- Fondo tintado suave (tinte "acuarela") de un `--color-marker-*`.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | `--color-marker-yellow` a baja opacidad (tinte) |
| Borde | `--border-width` (o algo más fino) + `--color-ink` |
| Radio | `--radius-doodle` |
| Texto | `--font-family-hand` + `--font-size-base` + `--color-ink` |
| Padding | `2px` vertical · `--space-2` horizontal |

## Estados
- **Normal:** muestra la modalidad fijada (`estilo · distancia`).
- (Sin estados interactivos: es un indicador, no un control. Para cambiar la modalidad se vuelve a Preparación.)

## Notas de comportamiento visual
- Leve rotación (≈2°) como en `DESIGN.md` §6.
- El separador `·` entre estilo y distancia es tipográfico, no un elemento aparte.
- El emoji es decorativo y acompaña, no sustituye al texto (`DESIGN.md` §9).
