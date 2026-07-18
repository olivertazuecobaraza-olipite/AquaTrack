# design/components — Fichas de componentes

Aquí vive **una ficha por componente visual** de la app: un botón concreto, un gráfico, una tarjeta KPI, un selector… Cualquier pieza que aparezca en un `design_page_*.md` debe tener su ficha aquí (o en `../common/` si se usa en varias páginas).

## Convención

- **Nombre de fichero:** `comp_<nombre>.md` en snake_case (ej. `comp_grafico_evolucion.md`, `comp_boton_parcial.md`).
- Si el componente pasa a usarse en **2 o más páginas**, su ficha se **mueve a `../common/`** (renombrada a `common_<nombre>.md`) y se actualizan las referencias en los `design_page_*.md`.
- Todos los valores visuales (color, tipografía, radio, sombra…) se expresan como **tokens de `../DESIGN.md`** (ej. `--color-accent`, `--radius-doodle`), nunca valores sueltos.

## Plantilla de ficha

```markdown
# Componente: <Nombre>

**Usado en:** design_page_<pagina>.md
**Basado en:** ../DESIGN.md (sección <n>)

## Descripción
Qué es y para qué sirve.

## Anatomía
Partes del componente (contenedor, icono, etiqueta, valor…).

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | --color-surface |
| Borde | --border-width + --color-ink |
| ... | ... |

## Estados
Normal / Presionado / Deshabilitado / Error (los que apliquen).

## Notas de comportamiento visual
Rotaciones, wobble, variación de imperfección, etc.
```
