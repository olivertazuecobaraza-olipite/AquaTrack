# Componente: Selector de modalidad

**Usado en:** design_page_timer.md (fase Preparación)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Card tipo "nota")

## Descripción
Card tipo nota que agrupa la elección de la **modalidad a cronometrar**. Contiene dos filas —**Estilo** y **Distancia**— cada una con su etiqueta+emoji a la izquierda y un `common_selector_desplegable` a la derecha, separadas por una línea discontinua tipo cuaderno. A diferencia de `comp_panel_filtros` (que **filtra** datos y admite "Todos"), este **selecciona un valor concreto** obligatorio para empezar a nadar; visualmente comparten lenguaje, funcionalmente no (uno filtra, otro configura la sesión).

## Anatomía
- Contenedor card blanco tipo nota (más contraste que el panel de filtros).
- Fila 1: 🏊 + etiqueta `Estilo` (`--font-family-hand`) · a la derecha, selector (`common_selector_desplegable`) con el estilo actual (`Libre`).
- Separador: línea discontinua (`--color-paper-line`).
- Fila 2: 📏 + etiqueta `Distancia` (`--font-family-hand`) · a la derecha, selector (`common_selector_desplegable`) con la distancia actual (`100m`).

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | `--color-surface` |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Etiqueta de fila | `--font-family-hand` + `--font-size-lg` + `--color-ink` |
| Separador entre filas | `--color-paper-line` (discontinuo) |
| Padding | `--space-3` |
| Separación interna entre filas | `--space-2` |

## Estados
- **Normal:** ambos selectores en su valor actual (por defecto `Libre` / `100m`).
- **Bloqueado durante el nado:** en fase CRONOMETRANDO la modalidad queda fijada; el card no se muestra (se sustituye por el chip `comp_chip_modalidad`).

## Notas de comportamiento visual
- Leve rotación de card (-0.5° a 0.5°), distinta de la de otros bloques para no clonar (`DESIGN.md` §9).
- Los emojis (🏊 / 📏) son decorativos y acompañan a la etiqueta de texto, no la sustituyen.
- La disposición etiqueta-izquierda / selector-derecha se mantiene idéntica en las dos filas para lectura en columna.
- Los selectores **no** ofrecen opción "Todos": hay que elegir una modalidad concreta (ver spec §4). Las opciones salen del estado, no se hardcodean.
