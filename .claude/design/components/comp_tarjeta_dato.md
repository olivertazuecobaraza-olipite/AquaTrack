# Componente: Tarjeta de dato

**Usado en:** [`../pages/design_page_profile_settings.md`](../pages/design_page_profile_settings.md) (Número de licencia, Equipo)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Card tipo "nota")

## Descripción
Card tipo nota que muestra un **campo de solo lectura**: una etiqueta pequeña arriba (con icono/emoji opcional) y su valor destacado debajo. En Perfil se usa para el número de licencia (`ESP-44921-N`) y el equipo (`Delfines FC`).

## Anatomía
- Contenedor card (nota).
- **Etiqueta:** icono/emoji (`#`, 🏊) + texto corto en `--font-family-hand`, `--color-text-secondary`.
- **Valor:** cadena en `--font-family-base` bold, `--color-text-primary`.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | `--color-surface` |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Etiqueta | `--font-family-hand` + `--font-size-sm` + `--color-text-secondary` |
| Valor | `--font-family-base` + `--font-weight-bold` + `--color-text-primary` |
| Padding | `--space-3` |
| Separación etiqueta↔valor | `--space-1` |

## Estados
- **Normal:** etiqueta + valor.
- **Sin dato:** valor placeholder en `--color-text-secondary` ("Sin licencia", "Sin equipo").
- **Cargando:** skeleton del valor.

## Notas de comportamiento visual
- Solo lectura: no es un control interactivo (el equipo se gestiona en `team`, la licencia es dato federativo).
- Ligera rotación distinta por card para no clonar (`DESIGN.md` §9).
- El icono/emoji de la etiqueta es decorativo; la etiqueta siempre lleva texto.
