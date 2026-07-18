# Componente: Fila de ranking

**Usado en:** design_page_team.md (pestaña Ranking del panel Con equipo)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — card "nota", badge sticker)

## Descripción
Fila-tarjeta que representa a un nadador en el **ranking** de la modalidad filtrada (estilo + distancia): posición, avatar, nombre y su récord personal para ese filtro. Las tres primeras posiciones (**podio**) reciben un destaque visual mayor.

## Anatomía
- Contenedor fila tipo nota.
- **Posición:** número/medalla a la izquierda. Podio (1º/2º/3º) destacado con color de rotulador; resto en `--color-ink`.
- **Avatar** del nadador → `common_avatar`.
- **Nombre** en `--font-family-base`.
- **Récord personal** del filtro a la derecha, en grande, `--font-family-hand`, coloreado con un `--color-marker-*`.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | `--color-surface` |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Posición podio (1º) | `--color-warning` (oro) |
| Posición podio (2º/3º) | `--color-marker-*` (plata/bronce dentro de la caja) |
| Posición resto | `--color-ink` |
| Avatar | ver [`../common/common_avatar.md`](../common/common_avatar.md) |
| Nombre | `--font-family-base` + `--color-text-primary` |
| Tiempo (PB) | `--font-family-hand` + `--font-size-xl` + `--color-marker-*` |
| Padding | `--space-3` |

## Estados
- **Podio (1º–3º):** destaque de posición con color/medalla y ligero mayor tamaño.
- **Resto:** fila estándar.
- **Yo (usuario actual):** puede resaltarse levemente (p. ej. borde/tinte de acento) para localizarse en la lista.
- **Cargando:** skeleton de fila.

## Notas de comportamiento visual
- El orden (menor tiempo = 1º) y los criterios de inclusión/privacidad los define la spec §2.3; esta ficha solo pinta la fila resultante.
- El color del tiempo sale de la caja de rotuladores; convive con el color de posición sin mezclar más de dos por fila (`DESIGN.md` §9).
- Rotación e imperfección de esquina ligeramente distintas por fila (no clonar).
- El formato del tiempo (`SS.CCs` / `M:SS.CC`) lo define la spec, no esta ficha.
