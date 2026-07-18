# Componente: Tarjeta de perfil

**Usado en:** [`../pages/design_page_profile_settings.md`](../pages/design_page_profile_settings.md)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Card tipo "nota" · sección 7 — imágenes con marco)

## Descripción
Card de cabecera de la pantalla Perfil: presenta la identidad del usuario. Avatar circular interactivo a la izquierda y, a la derecha, el nombre completo en fuente marker con el badge de rol debajo. Es la card de mayor jerarquía de la página.

## Anatomía
- Contenedor card (nota).
- **Avatar:** imagen circular con marco de rotulador (`--border-width` + `--color-ink`); si no hay imagen, ilustración doodle por defecto. Es interactivo (toque → galería; pulsación larga → modal, ver spec §3 y `comp_modal_avatar`).
- **Nombre completo:** `--font-family-marker`, `--color-ink`.
- **Badge de rol:** píldora "🏊 Nadador" → `common_badge_estilo` (variante rol).
- (Modo edición) nombre y username se sustituyen por `comp_campo_texto`.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | `--color-surface` |
| Borde card | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Marco avatar | `--border-width` + `--color-ink` |
| Nombre | `--font-family-marker` + `--font-size-xl` + `--color-ink` |
| Padding | `--space-3` |
| Separación avatar↔texto | `--space-2` |

## Estados
- **Normal:** avatar + nombre + badge de rol.
- **Sin avatar:** ilustración doodle por defecto dentro del marco.
- **Cargando:** skeleton circular (avatar) + barras de texto.
- **Edición:** campos de texto en lugar de nombre/username (`comp_campo_texto`).
- **Avatar presionado (largo):** dispara `comp_modal_avatar` (el avatar en reposo no cambia).

## Notas de comportamiento visual
- Ligera rotación de la card (-0.5° a 0.5°), distinta de las demás.
- El avatar mantiene un área de toque cómoda pese al marco (no sacrificar usabilidad, `DESIGN.md` §9).
- El emoji del badge es decorativo; el rol siempre lleva texto.
