# Componente: Sección desplegable (acordeón)

**Usado en:** [`../pages/design_page_profile_settings.md`](../pages/design_page_profile_settings.md) (Mis Objetivos, Notificaciones, Privacidad, Configuración Deportiva)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Card tipo "nota" · sección 8 — wobble)

## Descripción
Card tipo nota con **cabecera plegable**: una fila de cabecera (emoji + título en marker + chevron) que despliega/pliega un cuerpo. Agrupa los ajustes de Perfil por asunto para optimizar el espacio vertical. Cada sección se pliega de forma independiente; *Mis Objetivos* está desplegada por defecto.

## Anatomía
- Contenedor card (nota).
- **Cabecera:** emoji temático (◎, 🔔, 🔒) + título en `--font-family-marker` mayúsculas + **chevron** (▾/▴) a la derecha que indica el estado.
- **Cuerpo:** contenido de la sección (lista de objetivos, filas de ajuste…), visible solo si la sección está desplegada.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | `--color-surface` |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Título cabecera | `--font-family-marker` + `--font-size-lg` + `--color-ink` |
| Chevron | `--color-ink` |
| Padding | `--space-3` |
| Separación cabecera↔cuerpo | `--space-2` |
| Separación entre secciones | `--space-3` |

## Estados
- **Desplegada:** chevron hacia arriba, cuerpo visible.
- **Plegada:** chevron hacia abajo, solo cabecera.
- **Presionada (cabecera):** leve `wobble`/rotación al alternar (`DESIGN.md` §8).

## Notas de comportamiento visual
- La cabecera de sección **no** usa el subrayado resaltador de `comp_encabezado_seccion` (propio de my_times): aquí el énfasis lo da la fuente marker + el emoji.
- La transición plegar/desplegar es orgánica (wobble ligero), no un slide perfectamente lineal (`DESIGN.md` §8).
- El emoji es decorativo; el título siempre lleva texto (accesibilidad, `DESIGN.md` §9).
- En el prototipo las secciones aparecen expandidas; el chevron y el plegado provienen de la spec funcional (§5).
