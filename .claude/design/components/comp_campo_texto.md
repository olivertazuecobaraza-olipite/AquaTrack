# Componente: Campo de texto

> **Movido a [`../common/common_campo_texto.md`](../common/common_campo_texto.md)** (Fase 5, 2026-07-09): `team` lo necesitó como segunda página (nombre de equipo, nombre de nadador), cumpliendo la regla de promoción a común. Implementación: `core/ui/components/NotebookTextField.kt`. Esta ficha queda como histórico de la anatomía original (profile fue el primer uso).

**Usado en:** [`../pages/design_page_profile_settings.md`](../pages/design_page_profile_settings.md) (modo edición: nombre, username)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Input tipo cuaderno)

## Descripción
Campo de texto con estética de cuaderno: sin caja, con **línea inferior tipo subrayado a mano** que se vuelve sólida y de acento al enfocar. En Perfil aparece en modo edición sustituyendo al nombre y al username; muestra estado de error de validación.

## Anatomía
- **Texto/valor** editable en `--font-family-base`.
- **Línea inferior** discontinua (`--color-ink`), que pasa a sólida `--color-accent` al enfocar.
- **Mensaje de error** opcional debajo, en `--color-danger`.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Texto | `--font-family-base` + `--color-text-primary` |
| Línea inferior (normal) | discontinua `--border-width` + `--color-ink` |
| Línea inferior (foco) | sólida `--color-accent` |
| Error | `--color-danger` |
| Padding | `--space-2` `--space-1` |

## Estados
- **Normal:** valor + línea discontinua.
- **Foco:** línea inferior sólida en `--color-accent`.
- **Error:** línea y mensaje en `--color-danger` (p. ej. username ya existente, campo vacío — validaciones spec §4).
- **Deshabilitado / guardando:** atenuado mientras `isSaving`.

## Notas de comportamiento visual
- Fiel al patrón `.input` de `DESIGN.md` §6: transparente, sin borde de caja, solo línea inferior.
- **Nota de reutilización:** candidato claro a común (login, register, team lo necesitarán — ver `../common/README.md`). Por ahora solo Perfil (edición) lo usa → vive en `../components/`; al usarlo una segunda página, mover a `../common/` como `common_campo_texto.md`.
