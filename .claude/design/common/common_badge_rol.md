# Componente común: Badge de rol

**Usado en:** team (Integrantes: Owner / Entrenador / Nadador), y previsiblemente profile (rol del usuario)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Badge tipo sticker)

## Descripción
Píldora tipo sticker que etiqueta el **rol** de un miembro dentro de un equipo: `Owner` (Creador), `Entrenador` (Coach) o `Nadador` (Swimmer). Un mismo miembro puede llevar **varios** (spec §2.1: `Set<TeamRole>`). Comparte familia visual con `common_badge_estilo`, pero su tabla de color mapea el **rol**, no el estilo de natación.

## Anatomía
- Píldora con borde ink y radio doodle.
- Texto del rol en `--font-family-hand` (o base, según densidad).
- Fondo: tinte suave de un `--color-marker-*` según el rol.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | `--color-marker-*` a baja opacidad (tinte "acuarela") |
| Borde | `--border-width` (o algo más fino) + `--color-ink` |
| Radio | `--radius-doodle` |
| Texto | `--font-family-hand` + `--color-ink` |
| Padding | `2px` vertical · `--space-2` horizontal |

## Tabla rol → color (fuente única)
| Rol | Color de tinte | Racional |
|---|---|---|
| **Owner** (Creador) | `--color-marker-purple` | Autoridad máxima, color distintivo. |
| **Entrenador** (Coach) | `--color-accent` (azul) | Rol de gestión; acento del sistema. |
| **Nadador** (Swimmer) | `--color-marker-green` | Rol base, mayoritario, tono neutro amable. |

## Estados
- **Normal:** píldora con el rol.
- (Sin estados interactivos: es una etiqueta, no un control.)

## Notas de comportamiento visual
- Leve rotación (≈2°) como en `DESIGN.md` §6; variar levemente entre badges apilados para no clonar.
- Cuando un miembro tiene varios roles, los badges se **apilan/alinean** juntos; el orden sugerido es Owner → Entrenador → Nadador.
- La **tabla rol→color de esta ficha es la única fuente**; ninguna página redefine estos colores por su cuenta.
