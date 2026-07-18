# Componente: Conmutador de pestañas del equipo

**Usado en:** design_page_team.md (panel Con equipo — alternar Ranking / Integrantes)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (secciones 5 y 6 — trazo, radio doodle, botón sticker)

## Descripción
Conmutador segmentado de **dos pestañas** que alterna el contenido del panel de equipo: *🏆 Ranking* y *👥 Integrantes*. La pestaña activa se resalta con una píldora de acento; la inactiva queda en papel. A diferencia de `common_barra_navegacion` (navega entre páginas), esto navega entre **vistas dentro de la misma página**.

## Anatomía
- Contenedor tipo píldora/tira con las dos pestañas dentro.
- **Pestaña activa:** píldora `--color-accent`, icono + etiqueta en `--font-family-hand`, texto `--color-bg`.
- **Pestaña inactiva:** solo texto/icono en `--color-ink` sobre papel.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo contenedor | `--color-surface` |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Píldora activa | `--color-accent` |
| Texto pestaña activa | `--color-bg` + `--font-family-hand` |
| Texto pestaña inactiva | `--color-ink` |
| Separación interior | `--space-2` |

## Estados
- **Ranking activo** / **Integrantes activo:** solo una pestaña resaltada a la vez.
- **Presionado:** leve `wobble`/rotación (`DESIGN.md` §8).

## Notas de comportamiento visual
- Exactamente **una** pestaña activa; refleja `TeamUiState.activeTab` de la spec §3.1.
- Comparte lenguaje visual con `comp_selector_rol`, pero su función es **navegación entre vistas**, no elección de intención.
- Los emojis (🏆/👥) son decorativos; no reemplazan la etiqueta (`DESIGN.md` §9).
