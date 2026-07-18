# Componente: Modal de previsualización de avatar

**Usado en:** [`../pages/design_page_profile_settings.md`](../pages/design_page_profile_settings.md)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Card tipo "nota" · sección 7 — imágenes con marco)

## Descripción
Diálogo modal que muestra el **avatar ampliado** al hacer una pulsación larga sobre él (spec §3). Aparece centrado sobre un velo semitransparente y se cierra tocando fuera o con un gesto de cierre.

## Anatomía
- **Velo** de fondo que atenúa la pantalla.
- **Imagen ampliada** del avatar con marco de rotulador (estilo "polaroid"/recorte irregular, `DESIGN.md` §7).

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Velo | `--color-ink` a baja opacidad |
| Marco imagen | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |

## Estados
- **Abierto:** imagen ampliada visible sobre el velo (`showAvatarPreview = true`).
- **Cerrado:** no se renderiza.

## Notas de comportamiento visual
- Se cierra tocando fuera del marco (área del velo) o con el gesto de cierre; no requiere botón explícito.
- Aparición con leve wobble/escala orgánica, no un fade perfectamente lineal (`DESIGN.md` §8).
- Es solo previsualización: no edita ni sube imagen (esa acción es el toque corto → galería, ver `comp_tarjeta_perfil`).
