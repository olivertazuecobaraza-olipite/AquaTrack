# Componente: Selector de rol

**Usado en:** design_page_team.md (card "¿Cuál es tu rol?" de la vista Unirse/Crear)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (secciones 6 — botón sticker / card)

## Descripción
Conmutador segmentado de **dos opciones mutuamente excluyentes** —*🏊 Nadador* y *📋 Entrenador*— alojado dentro de una card tipo nota con el rótulo "¿CUÁL ES TU ROL?". Expresa la **intención** del usuario al darse de alta; el rol real lo asigna el servidor (ver spec §3.2). La opción activa se rellena de acento; la inactiva queda en papel.

## Anatomía
- Card contenedora (nota) con rótulo "¿CUÁL ES TU ROL?" arriba.
- Dos botones-segmento lado a lado, ancho repartido:
  - **Activo** (*Nadador* por defecto): fondo `--color-accent`, texto `--color-bg`, emoji 🏊.
  - **Inactivo** (*Entrenador*): fondo `--color-bg`/papel, texto `--color-ink`, borde ink, emoji 📋.
- Ambos segmentos con borde de rotulador, radio doodle y sombra sketch.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo card | `--color-surface` |
| Rótulo | `--font-family-marker` + `--color-ink` |
| Segmento activo (fondo) | `--color-accent` |
| Texto segmento activo | `--color-bg` |
| Segmento inactivo (fondo) | `--color-bg` |
| Texto segmento inactivo | `--color-ink` |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Tipografía etiqueta | `--font-family-base` + `--font-weight-bold` |
| Separación / padding | `--space-2` |

## Estados
- **Nadador activo** (por defecto) / **Entrenador activo:** solo un segmento resaltado a la vez.
- **Presionado:** leve `wobble`/rotación (`DESIGN.md` §8) al cambiar de opción.
- **Deshabilitado:** (no aplica habitualmente; el selector siempre está disponible en el alta).

## Notas de comportamiento visual
- Exactamente **una** opción activa; alternar cambia cuál se rellena de acento.
- Los emojis son decorativos y acompañan a la etiqueta, no la reemplazan (`DESIGN.md` §9).
- Comparte lenguaje visual con `comp_pestanas_equipo` (mismo criterio activo=acento / inactivo=papel) pero es un componente distinto: aquí se **elige intención**, no se navega.
- El significado funcional de cada opción (y el hecho de que el rol lo fija el backend) vive en la spec §3.2, no en esta ficha.
