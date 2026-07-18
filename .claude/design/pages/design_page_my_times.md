# Diseño de página: my_times (Mis Tiempos)

**Basado en:** [`../DESIGN.md`](../DESIGN.md) (estilo hand-drawn / doodle)
**Spec funcional:** [`../../docs/01_my_times/01_my_times_page.md`](../../docs/01_my_times/01_my_times_page.md)

> Todos los valores visuales se expresan como **tokens de `../DESIGN.md`** (`--color-*`, `--radius-doodle`, `--space-*`…), nunca valores sueltos.

---

## 1. Propósito visual

Home cálido tipo "cuaderno de natación": fondo papel con líneas de libreta sutiles, tarjetas tipo nota con borde de rotulador y ligera inclinación, titulares en fuente marker y tiempos escritos "a mano" en color. Jerarquía: saludo → KPIs → acciones → sesiones recientes → navegación.

## 2. Layout general (de arriba abajo)

1. **Encabezado de saludo** — "Hola, {nombre}! 👋" + "Equipo: {equipo}". → `comp_encabezado_saludo`
2. **Fila de KPIs** — dos `common_tarjeta_kpi` lado a lado: *Mejor tiempo* (🏆) y *Sesiones* (📅).
3. **Fila de acciones** — dos `common_boton_primario` lado a lado: *Iniciar sesión* (variante primaria, `--color-accent`) y *Ver progreso* (variante secundaria, `--color-marker-yellow`).
4. **Encabezado de sección** — "Sesiones recientes" con subrayado a mano. → `comp_encabezado_seccion`
5. **Lista de sesiones** — pila vertical de `comp_tarjeta_sesion` (o `common_estado_vacio` si no hay marcas).
6. **Barra de navegación inferior** fija — `common_barra_navegacion`, pestaña *Mis Tiempos* activa.

- Fondo global: `--color-bg` con líneas de cuaderno (`--color-paper-line`) muy sutiles.
- Espaciado entre bloques: `--space-3`; padding lateral de pantalla: `--space-2`/`--space-3`.
- Inclinación orgánica: cada tarjeta varía levemente su rotación (-1° a 1°) y su `--radius-doodle`, según regla de `DESIGN.md` (no todas idénticas).

## 3. Tabla de componentes

| Componente | Propio/Común | Ficha |
|---|---|---|
| Encabezado de saludo | Propio | [`../components/comp_encabezado_saludo.md`](../components/comp_encabezado_saludo.md) |
| Encabezado de sección | Propio | [`../components/comp_encabezado_seccion.md`](../components/comp_encabezado_seccion.md) |
| Tarjeta de sesión | Propio | [`../components/comp_tarjeta_sesion.md`](../components/comp_tarjeta_sesion.md) |
| Tarjeta KPI | Común | [`../common/common_tarjeta_kpi.md`](../common/common_tarjeta_kpi.md) |
| Botón de acción | Común | [`../common/common_boton_primario.md`](../common/common_boton_primario.md) |
| Badge de estilo | Común | [`../common/common_badge_estilo.md`](../common/common_badge_estilo.md) |
| Estado vacío | Común | [`../common/common_estado_vacio.md`](../common/common_estado_vacio.md) |
| Barra de navegación | Común | [`../common/common_barra_navegacion.md`](../common/common_barra_navegacion.md) |

## 4. Estados y jerarquía

- **Con datos:** layout completo descrito arriba.
- **Vacío:** el bloque 5 se sustituye por `common_estado_vacio` ("Aún no tienes sesiones — pulsa Iniciar sesión"); KPIs muestran "—".
- **Cargando:** KPIs y tarjetas como skeleton (silueta con `--color-surface` y borde tenue).
- **Error:** tarjeta de error con `--color-danger` en el borde/acento y acción *Reintentar*.

## 5. Color de acento por tarjeta (resuelto 2026-07-08 — semántico)

El color del **badge y del tiempo** de cada `comp_tarjeta_sesion` es **semántico** (ver §4 de `docs`):
- **Personal Best** (`esPersonalBest`) → `--color-marker-red` (resalta el récord de la modalidad).
- **Resto** → color **por estilo**, tomado de `common_badge_estilo` (cada `Estilo` su `--color-marker-*` fijo).

Badge y tiempo de la misma tarjeta comparten color. No se introducen colores fuera de la caja de rotuladores.
