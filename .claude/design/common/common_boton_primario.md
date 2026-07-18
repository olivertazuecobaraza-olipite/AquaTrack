# Componente común: Botón de acción

**Usado en:** my_times (Iniciar sesión / Ver progreso), timer (Listo para nadar / Pausar / Largo / Guardar / Reiniciar), team (Unirse al equipo / crear equipo nuevo), profile/settings (Editar perfil — acento / Cerrar sesión — peligro / Guardar-Cancelar en edición), y previsiblemente init, login, register
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Botón primario "sticker")

## Descripción
Botón grande tipo sticker con borde de rotulador, esquinas doodle y sombra desplazada. Admite icono/emoji + etiqueta. Un único cuerpo con **variantes de color** tomadas de la caja de rotuladores; según la página aparece solo (ancho completo), en fila o en rejilla.

## Variantes
Todas comparten cuerpo (borde ink, radio doodle, sombra); solo cambia fondo/texto. El color es **semántico** o **decorativo** según el contexto:

| Variante | Fondo | Texto | Ejemplos |
|---|---|---|---|
| **Acento (primaria)** | `--color-accent` | `--color-bg` | my_times *Iniciar sesión* (⏱) |
| **Amarilla (secundaria/aviso)** | `--color-marker-yellow` / `--color-warning` | `--color-ink` | my_times *Ver progreso* (📊) · timer *Pausar* (⏸) |
| **Éxito** | `--color-success` | `--color-bg` | timer *Listo para nadar* (✅) · timer *Guardar* (✅) |
| **Peligro** | `--color-danger` | `--color-bg` | timer *Reiniciar* (↻) |
| **Púrpura (acción destacada)** | `--color-marker-purple` | `--color-bg` | timer *Largo* (🏊) |
| **Terciaria** | transparente | `--color-ink` | (documentada; sin uso actual) |

> Regla de la "caja de rotuladores" (`DESIGN.md` §9 / §2): no mezclar más de dos colores en una misma **fila** de botones. En timer los cuatro colores conviven porque van en **rejilla 2×2** (un color por celda), no en fila.

## Anatomía
- Contenedor sticker (borde ink, radio doodle, sombra).
- Emoji/icono opcional + etiqueta en `--font-family-base` bold.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | `--color-accent` (primaria) / `--color-marker-yellow` (secundaria) |
| Texto | `--color-bg` (primaria) / `--color-ink` (secundaria) |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Tipografía | `--font-family-base` + `--font-weight-bold` |
| Padding | `--space-2` `--space-4` |

## Estados
- **Normal.**
- **Presionado/Hover:** `transform: rotate(-1deg) translateY(-1px)` (`DESIGN.md` §6/§8).
- **Deshabilitado:** opacidad reducida, sin sombra/rotación.

## Notas de comportamiento visual
- El texto puede envolver a dos líneas (como en el prototipo) manteniéndose centrado.
- No mezclar más de dos colores de rotulador en una misma fila de botones para no romper la referencia a "caja de colores".
- **Altura simétrica en fila emparejada:** cuando dos botones aparecen juntos en una misma fila (p. ej. my_times *Iniciar sesión*/*Ver progreso*), ambos deben tener **siempre la misma altura entre sí**, con independencia de que el texto de uno envuelva a dos líneas y el del otro a una sola. Esta es una regla de **layout de la fila**, no del botón aislado: la fila que los contiene debe igualar la altura de sus dos hijos a la del más alto, nunca dejar que cada botón mida su propia altura de forma independiente según su propio contenido.
