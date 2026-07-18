# Componente: Fila de ajuste

**Usado en:** [`../pages/design_page_profile_settings.md`](../pages/design_page_profile_settings.md) (Notificaciones, Privacidad, Configuración Deportiva)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 3 — tipografía · sección 4 — espaciado)

## Descripción
Fila que empareja la **etiqueta** de un ajuste a la izquierda con su **control** a la derecha. El control es intercambiable: interruptor (`comp_interruptor`) para ajustes booleanos, o selector (`common_selector_desplegable`) para ajustes de opción (tamaño de piscina, filtro favorito, `showTimesMode`). Es el bloque de contenido de las secciones desplegables.

## Anatomía
- **Etiqueta:** texto descriptivo del ajuste ("Recordatorio de entrenamiento", "Aparecer en el ranking del equipo") en `--font-family-base`.
- **Control** (derecha): `comp_interruptor` o `common_selector_desplegable` según el ajuste.
- Filas apiladas dentro del cuerpo de `comp_seccion_desplegable`, con separación vertical.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Etiqueta | `--font-family-base` + `--font-size-base` + `--color-text-primary` |
| Separación etiqueta↔control | espacio flexible (etiqueta izquierda, control derecha) |
| Separación vertical entre filas | `--space-2` |

## Estados
- **Normal:** etiqueta + control en su valor actual.
- **Guardando:** control atenuado mientras persiste (`isSaving`); si falla, revierte (spec §6).
- **Deshabilitado:** etiqueta y control atenuados.

## Notas de comportamiento visual
- La fila no tiene borde ni fondo propios: hereda el fondo de la card de sección que la contiene.
- El control alinea a la derecha; la etiqueta puede envolver a dos líneas manteniendo el control visible.
- El estilo visual del control lo define su propia ficha (`comp_interruptor` / `common_selector_desplegable`).
