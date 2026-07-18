# Componente común: Encabezado de página

**Usado en:** my_stats ("ESTADÍSTICAS"), timer ("CRONÓMETRO"), team ("UNIRSE A EQUIPO" / "EQUIPO"), profile/settings ("PERFIL")
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 3 — tipografía)

> Movido desde `../components/comp_encabezado_pagina.md` al ser usado por una segunda página (regla de `../components/README.md`).

## Descripción
Cabecera de una pantalla de nivel superior: **título grande** en fuente marker acompañado de un emoji temático, con un **subtítulo** descriptivo debajo en secundario. A diferencia de `comp_encabezado_saludo` (bienvenida personalizada del home), este es un rótulo de sección fijo, no depende del usuario. El subtítulo **sí puede cambiar según el estado de la pantalla** (p. ej. en timer: "Prepara tu sesión antes de nadar" → "Registra tu sesión de entrenamiento").

## Anatomía
- Línea 1: título en mayúsculas (`ESTADÍSTICAS`, `CRONÓMETRO`) en `--font-family-marker` + emoji temático (📊, ⏱).
- Línea 2: subtítulo en `--font-family-base`, `--color-text-secondary`.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Título | `--font-family-marker` + `--font-size-2xl` + `--color-ink` |
| Emoji | tamaño acorde al título; decorativo |
| Subtítulo | `--font-family-base` + `--font-size-base` + `--color-text-secondary` |
| Separación con el bloque siguiente | `--space-3` |

## Estados
- **Único visual;** el texto del subtítulo puede variar por estado de la pantalla (mismo estilo, distinta cadena).

## Notas de comportamiento visual
- Título alineado a la izquierda; ligerísima variación de línea base coherente con el trazo hand-drawn, sin comprometer legibilidad.
- El emoji es decorativo y acompaña, no reemplaza al texto (accesibilidad, `DESIGN.md` §9).
- El texto de título/subtítulo es fijo por pantalla (título) o por estado (subtítulo); no se hardcodea color/tipografía, salen de tokens.
- Como componente común, no debe divergir por página: el título y el subtítulo se parametrizan; la estructura es idéntica en todas.
