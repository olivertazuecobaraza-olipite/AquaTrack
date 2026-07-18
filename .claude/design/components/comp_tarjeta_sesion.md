# Componente: Tarjeta de sesión reciente

**Usado en:** design_page_my_times.md (lista "Sesiones recientes")
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Card tipo "nota")

## Descripción
Fila-tarjeta que resume **una marca** (una sesión): estilo, fecha, distancia/largos y el tiempo escrito a mano en color. Tarjeta tipo nota con borde de rotulador y ligera inclinación.

## Anatomía
- Contenedor card (nota).
- **Zona izquierda:**
  - `common_badge_estilo` con el estilo (`Estilos`, `Libre`, `Mariposa`…).
  - Fecha legible (`Mié 2 Jul`) en `--font-family-base`.
  - Línea meta: `{distancia}m · {largos} largos` en `--color-text-secondary`.
- **Zona derecha:** el **tiempo** en grande, `--font-family-hand`, coloreado con un `--color-marker-*` (`2:28.60`, `27.60s`).

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | `--color-surface` |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Fecha | `--font-family-base` + `--color-text-primary` |
| Meta (distancia·largos) | `--font-family-base` + `--font-size-sm` + `--color-text-secondary` |
| Tiempo | `--font-family-hand` + `--font-size-xl` + `--color-marker-*` |
| Badge | ver `../common/common_badge_estilo.md` |
| Padding | `--space-3` |

## Estados
- **Normal:** datos completos.
- **Presionado:** leve `wobble`/rotación si es navegable a detalle (`DESIGN.md` §8).
- **Cargando:** skeleton de la tarjeta.

## Notas de comportamiento visual
- **Color de acento (badge + tiempo):** ambos comparten el **mismo** `--color-marker-*`. En el prototipo rota por tarjeta y **no** mapea con el estilo. Semántica **pendiente** de definir en la spec ([`../../docs/01_my_times/01_my_times_page.md`](../../docs/01_my_times/01_my_times_page.md) §4); mientras tanto, decorativo dentro de la caja de rotuladores.
- Rotación e imperfección de esquina ligeramente distintas por tarjeta (no clonar), según `DESIGN.md` §9.
- Formato de tiempo (`SS.CCs` / `M:SS.CC`) lo define la spec, no esta ficha.
