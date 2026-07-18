# Diseño de página: team (Equipo)

**Basado en:** [`../DESIGN.md`](../DESIGN.md) (estilo hand-drawn / doodle)
**Spec funcional:** [`../../docs/04_team/04_team_page.md`](../../docs/04_team/04_team_page.md)

> Todos los valores visuales se expresan como **tokens de `../DESIGN.md`** (`--color-*`, `--radius-doodle`, `--space-*`…), nunca valores sueltos.

---

## 0. Resolución de alcance (2026-07-08, ver docs/04_team §1)

Modelo local "papel y boli": sin backend, sin "unirse por código" (se retira el bloque 3 de la vista SIN EQUIPO descrita en §2 más abajo; el selector de rol §2.1.2 también se retira, ya que solo existe el flujo "crear equipo", sin ambigüedad de intención). El invitado SÍ accede y gestiona su equipo local. Se añade un componente nuevo, **`comp_formulario_anotar_tiempo`**, para que el owner registre marcas de cualquier nadador de su roster (estilo + distancia + tiempo), con la misma estética de card tipo nota + `common_campo_texto`/`common_selector_desplegable` que el resto de formularios de la app.

## 1. Propósito visual

Pantalla social con dos grandes "momentos" sobre el mismo fondo papel:

- **Sin equipo (Unirse/Crear):** tono acogedor, tipo "rellena esta ficha para entrar". Cards blancas de cuaderno con un selector de rol y un campo de código escrito a mano. Es el estado del prototipo entregado.
- **Con equipo (Panel):** cabecera del equipo + conmutador de pestañas *Ranking* / *Integrantes*, con listas tipo lista de clase. El podio del ranking (1º/2º/3º) recibe el mayor peso visual.

Jerarquía de lectura en ambos: título → (contexto) → foco de la vista → acción → navegación.

## 2. Layout general (de arriba abajo)

### Vista SIN EQUIPO — Unirse / Crear (prototipo)
1. **Encabezado de página** — "UNIRSE A EQUIPO 🤝" en fuente marker + subtítulo "Conecta con tu entrenador y compañeros". → `common_encabezado_pagina`
2. **Card "¿Cuál es tu rol?"** — card blanca tipo nota con un selector segmentado de dos opciones: *🏊 Nadador* (activo, `--color-accent`) y *📋 Entrenador* (inactivo, papel). → `comp_selector_rol`
3. **Card "Código de equipo"** — card blanca tipo nota con: rótulo "CÓDIGO DE EQUIPO", campo de texto tipo cuaderno con placeholder `EJ: DELF-2024` (subrayado discontinuo) y botón ancho *🤝 Unirse al equipo*. → `comp_formulario_codigo` (contiene `common_campo_texto` + `common_boton_primario`).
4. **Acción secundaria "crear un equipo nuevo"** — enlace/botón terciario bajo el card de código (ver §4/§5, **pendiente en el prototipo**). → `common_boton_primario` (variante *terciaria*).
5. **Barra de navegación inferior** fija, pestaña *Equipo* activa. → `common_barra_navegacion`

### Vista CON EQUIPO — Panel
1. **Encabezado de página** — "EQUIPO 🤝" + subtítulo con el nombre/lema. → `common_encabezado_pagina`
2. **Cabecera del equipo** — card con nombre del equipo, código de invitación compartible y contador de miembros. → `comp_cabecera_equipo`
3. **Conmutador de pestañas** — dos pestañas píldora: *🏆 Ranking* / *👥 Integrantes*, con la activa en `--color-accent`. → `comp_pestanas_equipo`
4. **Panel de filtros** (solo pestaña Ranking) — selección de Estilo + Distancia. → reutiliza `common_selector_desplegable` (mismo patrón que my_stats/timer).
5. **Contenido de la pestaña activa:**
   - *Ranking:* lista de posiciones 1º/2º/3º destacadas + resto. → `comp_fila_ranking`
   - *Integrantes:* lista scrollable con avatar, nombre, username y badge de rol. → `comp_fila_integrante`
6. **Barra de navegación inferior** fija, pestaña *Equipo* activa. → `common_barra_navegacion`

### Sub-vista DETALLE DE INTEGRANTE
- Retorno a la lista + marcas filtradas del integrante (reutiliza la tarjeta de marca de my_times) **o** estado "Perfil Privado" si no hay permisos. → `common_estado_vacio` (variante *perfil privado*).

- Fondo global: `--color-bg` con líneas de cuaderno (`--color-paper-line`) muy sutiles.
- Espaciado entre bloques: `--space-3`; padding lateral de pantalla: `--space-2`/`--space-3`.
- Inclinación orgánica: cada card/fila varía levemente su rotación (-1° a 1°) y su `--radius-doodle`; no todas idénticas (regla de `DESIGN.md` §9).

## 3. Tabla de componentes

| Componente | Propio/Común | Ficha |
|---|---|---|
| Encabezado de página | Común | [`../common/common_encabezado_pagina.md`](../common/common_encabezado_pagina.md) |
| Selector de rol | Propio | [`../components/comp_selector_rol.md`](../components/comp_selector_rol.md) |
| Formulario de código | Propio | [`../components/comp_formulario_codigo.md`](../components/comp_formulario_codigo.md) |
| Conmutador de pestañas | Propio | [`../components/comp_pestanas_equipo.md`](../components/comp_pestanas_equipo.md) |
| Cabecera del equipo | Propio | [`../components/comp_cabecera_equipo.md`](../components/comp_cabecera_equipo.md) |
| Fila de ranking | Propio | [`../components/comp_fila_ranking.md`](../components/comp_fila_ranking.md) |
| Fila de integrante | Propio | [`../components/comp_fila_integrante.md`](../components/comp_fila_integrante.md) |
| Campo de texto | Común | [`../common/common_campo_texto.md`](../common/common_campo_texto.md) |
| Badge de rol | Común | [`../common/common_badge_rol.md`](../common/common_badge_rol.md) |
| Avatar | Común | [`../common/common_avatar.md`](../common/common_avatar.md) |
| Botón (unir/crear) | Común | [`../common/common_boton_primario.md`](../common/common_boton_primario.md) |
| Selector desplegable (filtro) | Común | [`../common/common_selector_desplegable.md`](../common/common_selector_desplegable.md) |
| Estado vacío / Perfil privado | Común | [`../common/common_estado_vacio.md`](../common/common_estado_vacio.md) |
| Barra de navegación | Común | [`../common/common_barra_navegacion.md`](../common/common_barra_navegacion.md) |

## 4. Estados y jerarquía

- **Sin equipo (prototipo):** dos cards protagonistas; mucho espacio en blanco debajo (coherente con el prototipo). El botón *Unirse* es el foco de acción.
- **Con equipo · Ranking:** el podio (1º/2º/3º) tiene el mayor peso; el filtro Estilo+Distancia condiciona la lista.
- **Con equipo · Integrantes:** lista homogénea; el badge de rol (`common_badge_rol`) diferencia Owner/Entrenador/Nadador.
- **Botón *Unirse* deshabilitado:** cuando el código < 4 caracteres o hay error/sin conexión → estado deshabilitado de `common_boton_primario` (opacidad reducida, sin sombra/rotación).
- **Código inválido:** `common_campo_texto` en estado *error* (borde/acento `--color-danger` + mensaje inline). Ver spec §5.
- **Ranking vacío por filtro / equipo sin integrantes:** `common_estado_vacio` dentro del panel, sin descartar cabecera ni pestañas.
- **Detalle de integrante sin permisos:** `common_estado_vacio` variante "Perfil Privado".
- **Cargando:** cabecera/listas como skeleton (silueta con `--color-surface` y borde tenue).

## 5. Notas de coherencia

- **Selector de rol vs. pestañas:** ambos son conmutadores segmentados, pero cumplen roles distintos y por eso son componentes propios separados: `comp_selector_rol` (elección de intención en el alta) y `comp_pestanas_equipo` (navegación entre vistas). Comparten el lenguaje visual (activo = `--color-accent`, inactivo = papel con borde ink).
- El **acento activo** de rol/pestañas y del botón *Unirse* es `--color-accent` (azul rotulador), coherente con el resto de la app; el color no se hardcodea.
- El campo de código usa el **input tipo cuaderno** de `DESIGN.md` §6 (subrayado discontinuo), materializado en `common_campo_texto`; el texto en mayúsculas (`DELF-2024`) refleja la normalización de la spec §3.1.
- El **podio** del ranking (1º/2º/3º) reparte destaque con colores de la caja de rotuladores (p. ej. oro→`--color-warning`); detalle y semántica en `comp_fila_ranking`.
- Los **badges de rol** salen de la misma familia sticker que `common_badge_estilo`; la tabla rol→color vive en `common_badge_rol` como única fuente.
- **Acción "crear equipo nuevo":** la spec §4.1 la exige, pero **el prototipo mostrado no la dibuja**. Su presencia y ubicación quedan **pendientes de decidir**; cuando se definan, se documentan aquí y en la spec §4. Mientras tanto se propone como botón terciario bajo el card de código.
- Los emojis de título, rol y pestañas son **decorativos**; no sustituyen a la etiqueta de texto (`DESIGN.md` §9).
