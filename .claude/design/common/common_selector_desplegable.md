# Componente común: Selector desplegable

**Usado en:** my_stats (Distancia, Estilo — filtro), timer (Estilo, Distancia — selección de modalidad), team (Estilo, Distancia — filtro del ranking), profile/settings (Configuración Deportiva: tamaño de piscina, filtro favorito; y potencialmente showTimesMode) · candidato compartido con my_times (ver `common/README.md`)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (secciones 5 y 6 — trazo, radio doodle, botón sticker)

## Descripción
Control desplegable tipo píldora para elegir un valor de una lista corta (p. ej. `Todos`, `50`, `100`, `200`…). Muestra el valor seleccionado + un chevron; al pulsar despliega las opciones. En my_stats se usa para **Distancia** y **Estilo** dentro del panel de filtros.

## Anatomía
- **Píldora** con el valor actual (`Todos`) en `--font-family-hand` y borde de rotulador.
- **Chevron** (▾) a la derecha indicando que despliega.
- **Menú desplegable** (al abrir): lista de opciones en card tipo nota; la opción activa resaltada.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo píldora | `--color-bg` (papel) |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Texto del valor | `--font-family-hand` + `--font-size-base` + `--color-ink` |
| Chevron | `--color-ink` |
| Padding | `2px` vertical · `--space-2` horizontal |
| Menú (fondo/borde/radio) | `--color-surface` · `--border-width` + `--color-ink` · `--radius-doodle` |
| Opción activa | tinte `--color-accent` a baja opacidad |

## Estados
- **Cerrado (normal):** valor + chevron hacia abajo.
- **Abierto:** menú desplegado, chevron hacia arriba, opción actual resaltada.
- **Presionado:** leve `wobble`/rotación (`DESIGN.md` §8).
- **Deshabilitado:** píldora atenuada, no abre (p. ej. sin datos para filtrar).

## Notas de comportamiento visual
- Área de toque cómoda pese al estilo (no sacrificar usabilidad, `DESIGN.md` §9).
- Las opciones y el valor por defecto ("Todos") provienen del estado de la pantalla, no se hardcodean aquí.
- Como componente común, no debe divergir por página: si una página necesita otra variante, se parametriza aquí y se documenta.
