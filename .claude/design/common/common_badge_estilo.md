# Componente común: Badge de estilo

**Usado en:** my_times, team, profile (etiquetar el estilo/rol de una marca o usuario)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Badge tipo sticker)

## Descripción
Píldora tipo sticker que etiqueta el **estilo de natación** de una marca: `Libre`, `Espalda`, `Braza`, `Mariposa`, `Estilos`. Texto en fuente hand, fondo tintado suave de un color de rotulador y borde de rotulador fino.

## Anatomía
- Píldora con borde ink y radio doodle.
- Texto del estilo en `--font-family-hand`.
- Fondo: tinte suave (baja opacidad) de un `--color-marker-*`.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | `--color-marker-*` a baja opacidad (tinte "acuarela") |
| Borde | `--border-width` (o algo más fino) + `--color-ink` |
| Radio | `--radius-doodle` |
| Texto | `--font-family-hand` + `--color-ink` |
| Padding | `2px` vertical · `--space-2` horizontal |

## Estados
- **Normal:** píldora con el estilo.
- (Sin estados interactivos: es una etiqueta, no un control.)

## Notas de comportamiento visual
- Leve rotación (≈2°) como en `DESIGN.md` §6.
- **Color:** en el prototipo el tinte del badge acompaña al color del tiempo de su tarjeta y **no** mapea 1:1 con el estilo (dos "Libre" con colores distintos). La semántica del color está **pendiente de decidir en la spec** ([`../../docs/01_my_times/01_my_times_page.md`](../../docs/01_my_times/01_my_times_page.md) §4). Hasta entonces se coordina con el color decorativo de la tarjeta que lo contiene, siempre dentro de la caja de rotuladores.
- Si se decide mapear color→estilo, definir aquí la tabla estilo→`--color-marker-*` como única fuente.
