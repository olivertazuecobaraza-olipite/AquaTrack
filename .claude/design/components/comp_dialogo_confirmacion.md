# Componente: Diálogo de confirmación

**Usado en:** design_page_timer.md (confirmar *Reiniciar* con tiempo en curso)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Card tipo "nota")

## Descripción
Diálogo modal mínimo para confirmar una acción destructiva (descartar el tiempo en curso). Card tipo nota centrada sobre un velo semitransparente, con un mensaje breve y dos acciones.

## Anatomía
- Velo de fondo semitransparente (tinta a baja opacidad) que atenúa el resto de la pantalla.
- Card centrada tipo nota: mensaje en `--font-family-base`, `--color-text-primary`.
- Fila de dos botones (`common_boton_primario`): *Cancelar* (variante neutra/secundaria) y *Descartar* (variante peligro, `--color-danger`).

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Velo | `--color-ink` a baja opacidad (~0.4) |
| Fondo del card | `--color-surface` |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Mensaje | `--font-family-base` + `--color-text-primary` |
| Padding | `--space-3` |
| Separación entre botones | `--space-2` |

## Estados
- **Visible:** velo + card con foco de interacción (bloquea el resto de la pantalla hasta decidir).
- **Oculto:** no se renderiza nada (estado por defecto).

## Notas de comportamiento visual
- Sin rotación doodle en el card del diálogo (a diferencia de las tarjetas de contenido): al ser un elemento modal de confirmación, prima la claridad sobre el efecto "hecho a mano".
- Reutilizable para futuras confirmaciones destructivas de otras páginas (p. ej. logout en profile); si una segunda página lo necesita, se mantiene aquí como componente propio de patrón, no se duplica.
