# Componente común: Avatar

**Usado en:** team (filas de ranking e integrantes), y previsiblemente profile/settings (avatar del usuario) y team (cabecera)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (secciones 5 y 7 — trazo, radio doodle, iconografía doodle)

## Descripción
Retrato circular/redondeado de un usuario con marco de rotulador. Muestra la **foto** del miembro si existe o, en su defecto, un **fallback** con iniciales sobre un tinte de la caja de rotuladores. Tamaño parametrizable (fila vs. cabecera).

## Anatomía
- Contenedor redondeado (círculo con leve imperfección, no perfecto) con borde ink.
- **Con foto:** imagen recortada dentro del marco, tipo recorte de cuaderno.
- **Sin foto (fallback):** iniciales en `--font-family-hand` sobre fondo `--color-marker-*` a baja opacidad.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` (marco redondeado imperfecto) |
| Fondo fallback | `--color-marker-*` a baja opacidad |
| Iniciales | `--font-family-hand` + `--color-ink` |
| Sombra (opcional) | `--shadow-sketch` |

## Estados
- **Con foto.**
- **Fallback (iniciales):** cuando no hay imagen.
- **Cargando:** silueta/skeleton circular.

## Notas de comportamiento visual
- El marco no es un círculo perfecto: leve imperfección coherente con el trazo hand-drawn (`DESIGN.md` §5/§7).
- El color del tinte de fallback sale de la caja de rotuladores; puede derivarse del nombre para dar variedad, sin salirse de la paleta.
- Tamaño (px) parametrizable por contexto; el estilo (marco, radio, fallback) es idéntico en todos los usos como componente común.
