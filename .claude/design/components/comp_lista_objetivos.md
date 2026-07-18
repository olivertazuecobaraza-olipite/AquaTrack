# Componente: Lista de objetivos

**Usado en:** [`../pages/design_page_profile_settings.md`](../pages/design_page_profile_settings.md) (dentro de la sección "Mis Objetivos")
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 3 — tipografía · sección 5 — trazo)

## Descripción
Lista de solo lectura de las marcas objetivo del nadador: cada fila muestra la modalidad a la izquierda (`100m Libre`) y el tiempo objetivo a la derecha (`1:02.00`), separadas las filas por una línea discontinua tipo cuaderno.

## Anatomía
- **Fila:** etiqueta de modalidad (`--font-family-base`) + tiempo objetivo destacado (`--font-family-hand`) alineado a la derecha.
- **Separador:** línea discontinua horizontal entre filas (`--color-paper-line`).

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Modalidad | `--font-family-base` + `--font-size-base` + `--color-text-primary` |
| Tiempo objetivo | `--font-family-hand` + `--font-size-lg` + `--color-accent` |
| Separador | línea discontinua `--color-paper-line` |
| Separación vertical de fila | `--space-2` |

## Estados
- **Normal:** filas modalidad → tiempo.
- **Vacío:** sin objetivos → `common_estado_vacio` (borde discontinuo con mensaje).
- **Cargando:** skeleton de 2–3 filas.

## Notas de comportamiento visual
- Solo lectura en esta pantalla (la gestión de objetivos queda fuera, spec §7).
- El tiempo objetivo usa el mismo lenguaje visual de "valor grande" que `common_tarjeta_kpi` (fuente hand + color de rotulador).
- El separador discontinuo refuerza la estética de cuaderno; la última fila no lleva separador inferior.
