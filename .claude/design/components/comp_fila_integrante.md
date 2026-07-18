# Componente: Fila de integrante

**Usado en:** design_page_team.md (pestaña Integrantes del panel Con equipo)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — card "nota", badge sticker)

## Descripción
Fila-tarjeta que representa a un **miembro del equipo** en la lista de Integrantes: avatar, nombre, username y badge(s) de rol (Owner / Entrenador / Nadador). Es **navegable**: al tocarla se inspecciona al integrante (sus marcas si hay permisos, o "Perfil Privado" si no).

## Anatomía
- Contenedor fila tipo nota.
- **Avatar** a la izquierda → `common_avatar`.
- **Nombre** en `--font-family-base` (bold) + **username** (`@usuario`) en `--color-text-secondary`.
- **Badge(s) de rol** a la derecha → `common_badge_rol` (puede haber varios, ej. Owner + Entrenador).
- Afordancia de toque (leve chevron o `wobble` al presionar) por ser navegable.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | `--color-surface` |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Avatar | ver [`../common/common_avatar.md`](../common/common_avatar.md) |
| Nombre | `--font-family-base` + `--font-weight-bold` + `--color-text-primary` |
| Username | `--font-family-base` + `--font-size-sm` + `--color-text-secondary` |
| Badge de rol | ver [`../common/common_badge_rol.md`](../common/common_badge_rol.md) |
| Padding | `--space-3` |

## Estados
- **Normal:** avatar + nombre + username + rol(es).
- **Presionado:** leve `wobble`/rotación (`DESIGN.md` §8), indica navegación al detalle.
- **Yo (usuario actual):** puede marcarse con un distintivo suave ("(tú)").
- **Cargando:** skeleton de fila.

## Notas de comportamiento visual
- Un miembro puede llevar **varios** badges de rol (spec §2.1: `Set<TeamRole>`); se apilan/alinean sin romper la fila.
- Los permisos para ver sus marcas al tocar los decide la spec §2.2, no esta ficha.
- Rotación e imperfección ligeramente distintas por fila (no clonar, `DESIGN.md` §9).
