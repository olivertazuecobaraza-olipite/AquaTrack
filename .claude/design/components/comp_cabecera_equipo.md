# Componente: Cabecera del equipo

**Usado en:** design_page_team.md (panel Con equipo — parte superior)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — card "nota", badge sticker)

## Descripción
Card tipo nota que identifica el equipo al que pertenece el usuario: **nombre** del equipo, **código de invitación** visible y compartible, y **contador de miembros**. Es la primera pieza del panel Con equipo.

## Anatomía
- Card contenedora (nota).
- **Nombre del equipo** en `--font-family-marker` (titular).
- **Código de invitación** en una píldora/badge sticker copiable-compartible (`DELF-2024`), en `--font-family-hand`.
- **Contador de miembros** (`👥 12 miembros`) en `--color-text-secondary`.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | `--color-surface` |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Nombre del equipo | `--font-family-marker` + `--color-ink` |
| Código (badge) | `--font-family-hand` + tinte `--color-marker-*` a baja opacidad |
| Contador de miembros | `--font-family-base` + `--font-size-sm` + `--color-text-secondary` |
| Padding | `--space-3` |

## Estados
- **Normal:** nombre + código + contador.
- **Código copiado/compartido:** micro-feedback (leve `wobble`) al tocar el badge del código (`DESIGN.md` §8).
- **Cargando:** skeleton dentro del card.

## Notas de comportamiento visual
- El código de invitación reutiliza el lenguaje del badge sticker (`DESIGN.md` §6), coherente con `common_badge_estilo`/`common_badge_rol`, pero aquí es **accionable** (compartir), no una etiqueta pasiva.
- El nombre y el código provienen del `Team` (spec §2.1); no se hardcodean.
- Ligera rotación distinta a las cards vecinas para no clonar (`DESIGN.md` §9).
