# Componente común: Tarjeta KPI

**Usado en:** my_times (Mejor tiempo, Sesiones), my_stats (mejor marca / promedio)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Card tipo "nota")

## Descripción
Tarjeta tipo nota que muestra un indicador destacado: un icono/emoji + etiqueta arriba, un **valor grande escrito a mano** en el centro y un subtexto descriptivo abajo. En my_times se usan dos en fila (*Mejor tiempo* 🏆 y *Sesiones* 📅); en my_stats también dos (*Mejor tiempo* 🏆 y *Promedio* 📊).

## Anatomía
- Contenedor card (nota).
- Cabecera: emoji (🏆 / 📅) + etiqueta corta (`Mejor tiempo`, `Sesiones`) en `--font-family-base`.
- Valor: número/tiempo grande en `--font-family-hand`, coloreado con un `--color-marker-*`.
- Subtexto: contexto en `--color-text-secondary` (`50m Libre`, `este mes`).

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | `--color-surface` |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Etiqueta | `--font-family-base` + `--color-text-primary` |
| Valor grande | `--font-family-hand` + `--font-size-xl` + `--color-marker-*` |
| Subtexto | `--font-family-base` + `--font-size-sm` + `--color-text-secondary` |
| Padding | `--space-3` |

## Estados
- **Normal:** valor presente.
- **Sin dato:** valor "—" en `--color-text-secondary`.
- **Cargando:** silueta/skeleton dentro del card.

## Notas de comportamiento visual
- Ligera rotación distinta por tarjeta (-0.5° a 0.5°) para no clonar.
- El color del valor es de la caja de rotuladores y **se asigna por página** (cada `design_page_*` fija la suya). Convenciones actuales: my_times → *Mejor tiempo* `--color-accent`, *Sesiones* `--color-success`; my_stats → *Mejor tiempo* `--color-success`, *Promedio* `--color-accent`. Nunca color fuera de paleta.
- **Altura simétrica en fila emparejada:** cuando dos tarjetas KPI aparecen juntas en una misma fila (my_times: *Mejor tiempo*/*Sesiones*; my_stats: *Mejor tiempo*/*Promedio*), ambas deben tener **siempre la misma altura entre sí**, con independencia de que una tenga subtítulo y la otra no, o de que el contenido de una ocupe más líneas que el de la otra (p. ej. estado "sin dato" `—` frente a un valor con subtexto real). Esta es una regla de **layout de la fila**, no del componente aislado: la fila que las contiene debe igualar la altura de sus dos hijos a la del más alto, nunca dejar que cada tarjeta mida su propia altura de forma independiente.
