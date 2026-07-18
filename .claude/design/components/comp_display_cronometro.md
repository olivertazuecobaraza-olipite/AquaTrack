# Componente: Display del cronómetro

**Usado en:** design_page_timer.md (fase Cronometrando / Pausado)
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 6 — Card tipo "nota")

## Descripción
Card blanca tipo nota, elemento de mayor jerarquía de la fase de cronometraje: muestra el **tiempo total** en un número grande escrito a mano y, debajo, un subtexto con el **largo actual**. Es un display de solo lectura; las acciones viven en los botones inferiores.

## Anatomía
- Contenedor card (nota) amplio y de poca altura decorativa.
- **Valor principal:** tiempo total (`5.44s`) muy grande en `--font-family-hand`, coloreado con `--color-accent` (azul rotulador).
- **Subtexto:** `Largo actual: 5.44s` en `--font-family-hand`/`--color-text-secondary`.

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Fondo | `--color-surface` |
| Borde | `--border-width` + `--color-ink` |
| Radio | `--radius-doodle` |
| Sombra | `--shadow-sketch` |
| Valor grande | `--font-family-hand` + `--font-size-2xl` (o mayor) + `--color-accent` |
| Subtexto | `--font-family-hand` + `--font-size-base` + `--color-text-secondary` |
| Padding | `--space-3` / `--space-4` |

## Estados
- **Cronometrando:** valor actualizándose en vivo.
- **Pausado:** valor detenido; el estilo no cambia (la señal de pausa la da el botón *Reanudar*, no el display).
- **En cero:** al iniciar o tras *Reiniciar*, muestra `0.00s` y `Largo actual: 0.00s`.

## Notas de comportamiento visual
- El número es el foco visual de la pantalla: ocupa el ancho del card y va centrado.
- Formato de tiempo según spec (`SS.CCs` < 60 s, `M:SS.CC` ≥ 60 s); el display no fija el formato, lo recibe formateado del estado.
- Leve rotación de card (-0.5° a 0.5°) distinta de la del chip y los botones (`DESIGN.md` §9).
- El color del valor (`--color-accent`) es de la caja de rotuladores; coherente con el "valor grande" de `common_tarjeta_kpi`.
