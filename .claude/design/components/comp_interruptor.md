# Componente: Interruptor (toggle)

**Usado en:** [`../pages/design_page_profile_settings.md`](../pages/design_page_profile_settings.md) (Notificaciones, Privacidad)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 5 — trazo · sección 8 — wobble)

## Descripción
Control on/off tipo interruptor con estética de rotulador: cápsula con borde de rotulador y perilla circular que se desplaza. Encendido = verde éxito; apagado = tono papel apagado. Es el control de los ajustes booleanos de Perfil.

## Anatomía
- **Cápsula** (pista) con borde de rotulador y radio doodle.
- **Perilla** circular con borde de rotulador que se desliza de izquierda (off) a derecha (on).

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Pista ON | `--color-success` |
| Pista OFF | `--color-paper-line` (apagado) |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` (cápsula) |
| Perilla | `--color-surface` + borde `--color-ink` |

## Estados
- **ON:** pista `--color-success`, perilla a la derecha.
- **OFF:** pista apagada, perilla a la izquierda.
- **Presionado:** leve `wobble` al alternar (`DESIGN.md` §8).
- **Deshabilitado / guardando:** opacidad reducida, no responde (mientras `isSaving`).

## Notas de comportamiento visual
- El desplazamiento de la perilla es orgánico (ligero wobble), no un slide perfectamente lineal (`DESIGN.md` §8).
- Área de toque cómoda pese al tamaño del sticker (`DESIGN.md` §9).
- **Nota de reutilización:** por ahora solo Perfil usa interruptores → vive en `../components/`. Si una segunda página lo necesita, mover a `../common/` como `common_interruptor.md`.
- **Nota funcional (spec §7):** el ajuste `showTimesMode` se dibuja como interruptor en el prototipo pero funcionalmente es un selector de 3 niveles; si se confirma, ese control pasaría a `common_selector_desplegable`.
