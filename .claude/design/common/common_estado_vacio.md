# Componente común: Estado vacío (borde discontinuo)

**Usado en:** my_times (sin sesiones), my_stats (sin datos), team (sin miembros · ranking vacío por filtro · variante "Perfil Privado" al inspeccionar un integrante sin permisos), profile/settings (sin objetivos)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (secciones 5 y 7 — trazo/iconografía doodle)

## Descripción
Bloque que sustituye a una lista/gráfico cuando no hay datos. Contenedor con **borde discontinuo** (dashed, tipo "recorte de cuaderno"), un doodle/emoji ilustrativo, un mensaje y, opcionalmente, una acción para empezar.

## Anatomía
- Contenedor con borde `dashed` ink y radio doodle, fondo transparente o `--color-surface`.
- Icono/doodle central.
- Mensaje en `--font-family-base`.
- Acción opcional: un `common_boton_primario` (p. ej. *Iniciar sesión* en my_times).

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Borde | `--border-width` `dashed` + `--color-ink` |
| Radio | `--radius-doodle` |
| Fondo | transparente / `--color-surface` |
| Texto | `--font-family-base` + `--color-text-secondary` |
| Acento del doodle | un `--color-marker-*` |
| Padding | `--space-4` |

## Estados
- Único estado (informativo). Si trae acción, ese botón sigue sus propios estados.

## Notas de comportamiento visual
- El borde discontinuo es el rasgo distintivo (diferencia del card normal, que es continuo).
- Mensaje breve y en tono cálido, coherente con el estilo (`DESIGN.md` §1). En my_times: invitar a registrar la primera marca.
- **Variante "Perfil Privado" (team):** cuando `CanViewTimeRecordsUseCase` deniega el acceso (spec [`../../docs/04_team/04_team_page.md`](../../docs/04_team/04_team_page.md) §2.2/§5), se muestra un doodle tipo candado 🔒 + "Perfil Privado" en lugar de las marcas del integrante, con retorno a la lista. Sin acción (no revela nada).
