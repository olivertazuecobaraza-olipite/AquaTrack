# Componente: Formulario de código de equipo

**Usado en:** design_page_team.md (card "Código de equipo" de la vista Unirse/Crear)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — card "nota", input cuaderno, botón sticker)

## Descripción
Card tipo nota que agrupa la introducción del **código de invitación** y la acción de unirse. Compone un rótulo, un campo de texto tipo cuaderno (subrayado discontinuo) con placeholder de ejemplo, y un botón ancho de confirmación.

## Anatomía
- Card contenedora (nota) con rótulo "CÓDIGO DE EQUIPO" en fuente marker.
- **Campo de código** → `common_campo_texto`: placeholder `EJ: DELF-2024`, subrayado discontinuo, texto en mayúsculas (refleja la normalización de la spec §3.1).
- **Botón ancho** *🤝 Unirse al equipo* → `common_boton_primario` (variante acento; deshabilitado hasta que el código sea válido).

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo card | `--color-surface` |
| Borde card | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Rótulo | `--font-family-marker` + `--color-ink` |
| Campo | ver [`../common/common_campo_texto.md`](../common/common_campo_texto.md) |
| Botón | ver [`../common/common_boton_primario.md`](../common/common_boton_primario.md) |
| Separación interna | `--space-2` / `--space-3` |
| Padding | `--space-3` |

## Estados
- **Vacío:** placeholder visible; botón *Unirse* deshabilitado.
- **Escribiendo (válido, ≥ 4):** botón *Unirse* habilitado (acento).
- **Error:** `common_campo_texto` en estado *error* (acento `--color-danger` + mensaje inline "Código no encontrado"); botón deshabilitado. Ver spec §5.
- **Sin conexión:** botón deshabilitado con aviso; no se pierde lo tecleado.

## Notas de comportamiento visual
- El botón hereda sus estados de `common_boton_primario`; esta ficha solo define la composición.
- El placeholder `EJ: DELF-2024` es un ejemplo ilustrativo, no un valor real; sale del estado de pantalla, no se hardcodea aquí.
- La longitud mínima y la normalización a mayúsculas son reglas de la spec §3.1, no de esta ficha.
