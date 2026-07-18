# Componente: Encabezado de saludo

**Usado en:** design_page_my_times.md
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (secciones 3 — tipografía)

## Descripción
Cabecera de bienvenida del home. Saludo grande en fuente marker con emoji de mano, y debajo, en secundario, el equipo del usuario.

## Anatomía
- Línea 1: "Hola, {nombre}! 👋" — titular en `--font-family-marker` (o hand), `--color-ink`.
- Línea 2: "Equipo: {equipo}" — `--font-family-base`, `--color-text-secondary`. Se **oculta** si el usuario no tiene equipo.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Saludo | `--font-family-marker` + `--font-size-2xl` + `--color-ink` |
| Equipo | `--font-family-base` + `--font-size-base` + `--color-text-secondary` |
| Separación con el bloque siguiente | `--space-3` |

## Estados
- **Con equipo:** dos líneas.
- **Sin equipo (p. ej. invitado):** solo el saludo.

## Notas de comportamiento visual
- El saludo puede llevar una ligerísima inclinación de línea base, coherente con el trazo hand-drawn, sin comprometer legibilidad.
- `{nombre}` y `{equipo}` provienen del estado (`docs/01_my_times`, §3), no se hardcodean.
