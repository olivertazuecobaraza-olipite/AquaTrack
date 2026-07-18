# Componente común: Campo de texto (input cuaderno)

**Usado en:** team (código de invitación / nombre de equipo), y previsiblemente login, register, profile/settings (email, usuario, contraseña…)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Input tipo cuaderno)

## Descripción
Campo de entrada de texto con estética de cuaderno: sin caja, **subrayado discontinuo** (dashed) que al enfocar pasa a sólido y acento. Admite placeholder de ejemplo, icono opcional y estado de error con mensaje inline. Es el input base de todos los formularios de la app.

## Anatomía
- (Opcional) rótulo/label encima del campo.
- Zona de entrada: texto en `--font-family-base` sobre fondo transparente.
- **Subrayado** inferior `dashed` `--color-ink` (reposo) → `solid` `--color-accent` (foco).
- (Opcional) icono a la izquierda y/o mensaje de error debajo.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | transparente |
| Subrayado (reposo) | `--border-width` `dashed` + `--color-ink` |
| Subrayado (foco) | `--border-width` `solid` + `--color-accent` |
| Subrayado (error) | `--border-width` `solid` + `--color-danger` |
| Texto | `--font-family-base` + `--color-text-primary` |
| Placeholder | `--font-family-base` + `--color-text-secondary` |
| Mensaje de error | `--font-size-sm` + `--color-danger` |
| Padding | `--space-2` `--space-1` |

## Estados
- **Reposo:** subrayado discontinuo ink, placeholder visible.
- **Foco:** subrayado sólido en acento.
- **Relleno válido:** texto en primario.
- **Error:** subrayado en `--color-danger` + mensaje inline (p. ej. "Código no encontrado").
- **Deshabilitado:** atenuado, no editable (p. ej. sin conexión).

## Notas de comportamiento visual
- El subrayado discontinuo es el rasgo distintivo (imita la línea de escritura de un cuaderno, `DESIGN.md` §6).
- Placeholder, transformaciones (mayúsculas), longitud y validaciones son responsabilidad de la **spec** de cada página, no de esta ficha.
- Como componente común, **no diverge por página**: variaciones (con/sin icono, con/sin label) se parametrizan aquí; si una página necesita algo estructuralmente distinto, se crea un componente propio.
