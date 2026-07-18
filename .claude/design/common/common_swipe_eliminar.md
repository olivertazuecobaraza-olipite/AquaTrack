# Componente común: Swipe para eliminar

**Usado en:** my_times (marcas propias, `01_my_times_page.md` §4), team → detalle de integrante (marca de un nadador, solo owner/entrenador, `04_team_page.md` §2.4)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (secciones 5 y 6 — color semántico `--color-danger`, borde/sombra doodle)

## Descripción

Envoltorio que añade el gesto de "deslizar lateralmente para eliminar" a una tarjeta (p. ej. `comp_tarjeta_sesion`). Al deslizar revela un fondo de aviso con un emoji de papelera; al completar el gesto **no borra directamente** — abre un diálogo de confirmación. Cancelar devuelve la tarjeta a su sitio con una animación de vuelta.

## Anatomía

- Tarjeta original sin cambios visuales en reposo.
- Fondo revelado al deslizar: color `--color-danger` (= `--color-marker-red`), radio doodle igual que la tarjeta, emoji de papelera 🗑️ alineado al borde hacia el que se desliza.
- Diálogo de confirmación (reutiliza el patrón de `AlertDialog` ya usado en `comp_formulario_anotar_tiempo`): título, mensaje "Esta acción no se puede deshacer", botón primario **Eliminar** (variante `DANGER`) y botón secundario **Cancelar**.

## Tokens utilizados

| Propiedad | Token |
|---|---|
| Fondo revelado | `--color-danger` |
| Radio | `--radius-doodle` |
| Diálogo — contenedor | `--color-surface` + `--radius-doodle` |
| Botón Eliminar | variante `DANGER` de `common_boton_primario` |
| Botón Cancelar | variante `SECONDARY` de `common_boton_primario` |

## Estados

- **Reposo:** tarjeta normal, sin fondo visible.
- **Deslizando:** fondo de aviso progresivamente visible tras la tarjeta, en la dirección del gesto (izquierda o derecha, ambas habilitadas).
- **Gesto completado:** se abre el diálogo de confirmación; la tarjeta queda desplazada hasta confirmar o cancelar.
- **Confirmado:** la tarjeta desaparece de la lista (la fuente de datos es reactiva, no hace falta recargar).
- **Cancelado:** la tarjeta vuelve a su posición original.
- **Deshabilitado (`enabled = false`):** el gesto no responde; la tarjeta se comporta como si el componente no existiera (usado en `team` cuando el usuario actual no es owner/entrenador).

## Notas de comportamiento visual

- Borrado **definitivo**: no hay papelera de reciclaje ni "deshacer" tras confirmar — de ahí que el paso de confirmación sea obligatorio (nunca se borra solo con el swipe).
- El mismo componente se reutiliza en `my_times` (siempre habilitado, el usuario borra sus propias marcas) y en el detalle de nadador de `team` (habilitado solo si el usuario es owner/entrenador, ver [`04_team_page.md`](../../docs/04_team/04_team_page.md) §2.4) — la lógica de permisos vive en el `ViewModel`, no en este componente.
