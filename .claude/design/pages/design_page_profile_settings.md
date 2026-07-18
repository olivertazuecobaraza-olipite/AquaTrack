# Diseño de página: profile_settings (Perfil y Ajustes)

**Basado en:** [`../DESIGN.md`](../DESIGN.md) (estilo hand-drawn / doodle)
**Spec funcional:** [`../../docs/05_profile_settings/05_profile_settings_page.md`](../../docs/05_profile_settings/05_profile_settings_page.md)

> Todos los valores visuales se expresan como **tokens de `../DESIGN.md`** (`--color-*`, `--radius-doodle`, `--space-*`…), nunca valores sueltos.

---

## 1. Propósito visual

Pantalla-cuaderno de **identidad y control**: una pila vertical de "notas" (cards) sobre fondo papel, cada una con su asunto (quién soy, mis datos, mis objetivos, mis ajustes) y cerrando con dos acciones-sticker. La jerarquía descendente: identidad (avatar + nombre) → datos federativos → objetivos → resumen → ajustes agrupados → acciones. Tono cálido y personal, coherente con el resto de la app; densidad media (es una pantalla larga, scroll vertical).

## 2. Layout general (de arriba abajo)

1. **Encabezado de página** — "PERFIL ⚙️" en fuente marker + subtítulo "Tu información y preferencias". → `common_encabezado_pagina`
2. **Tarjeta de perfil** — card ancha con avatar circular a la izquierda (interactivo), nombre "Alejandro Vega" en marker y badge de rol "🏊 Nadador" debajo. → `comp_tarjeta_perfil` (usa `common_badge_estilo` para el rol).
3. **Tarjeta de dato — Número de licencia** — card con etiqueta "# Número de licencia" (secundario) y valor "ESP-44921-N" en bold. → `comp_tarjeta_dato`
4. **Tarjeta de dato — Equipo** — card con etiqueta "🏊 Equipo" y valor "Delfines FC". → `comp_tarjeta_dato`
5. **Sección desplegable — Mis Objetivos** (abierta por defecto) — cabecera "◎ MIS OBJETIVOS" + lista modalidad→tiempo con separadores discontinuos. → `comp_seccion_desplegable` conteniendo `comp_lista_objetivos`.
6. **Sección desplegable — Notificaciones** — cabecera "🔔 NOTIFICACIONES" + filas de ajuste con interruptor. → `comp_seccion_desplegable` con `comp_fila_ajuste` (control = `comp_interruptor`).
7. **Sección desplegable — Privacidad** — cabecera "🔒 PRIVACIDAD" + filas de ajuste. → `comp_seccion_desplegable` con `comp_fila_ajuste`.
8. **Sección desplegable — Configuración Deportiva** — cabecera + filas de ajuste con selectores (tamaño de piscina, filtro favorito). → `comp_seccion_desplegable` con `comp_fila_ajuste` (control = `common_selector_desplegable`). *(De la referencia; ausente en el prototipo — ver spec §7.)*
9. **Tarjeta de historial rápido** — "TU HISTORIAL RÁPIDO" + tres columnas (📅 Sesiones · 🏆 Mejor · 🔄 Estilos) separadas por líneas discontinuas verticales. → `comp_historial_rapido`
10. **Botón "✏️ Editar perfil"** — botón sticker ancho, acento. → `common_boton_primario` (variante *acento*).
11. **Botón "⤴ Cerrar sesión"** — botón sticker ancho, peligro. → `common_boton_primario` (variante *peligro*).
12. **Barra de navegación inferior** fija, pestaña *Perfil/Settings* activa. → `common_barra_navegacion`

- Fondo global: `--color-bg` con líneas de cuaderno (`--color-paper-line`) muy sutiles.
- Espaciado entre cards: `--space-3`; padding lateral de pantalla: `--space-2`/`--space-3`.
- Inclinación orgánica: cada card/botón varía levemente su rotación (-1° a 1°) y su `--radius-doodle`; no todas idénticas (regla de `DESIGN.md` §9).
- El contenido scrollea por debajo de la barra de navegación fija.

## 3. Tabla de componentes

| Componente | Propio/Común | Ficha |
|---|---|---|
| Encabezado de página | Común | [`../common/common_encabezado_pagina.md`](../common/common_encabezado_pagina.md) |
| Tarjeta de perfil | Propio | [`../components/comp_tarjeta_perfil.md`](../components/comp_tarjeta_perfil.md) |
| Badge de rol | Común | [`../common/common_badge_estilo.md`](../common/common_badge_estilo.md) |
| Tarjeta de dato (licencia, equipo) | Propio | [`../components/comp_tarjeta_dato.md`](../components/comp_tarjeta_dato.md) |
| Sección desplegable (acordeón) | Propio | [`../components/comp_seccion_desplegable.md`](../components/comp_seccion_desplegable.md) |
| Lista de objetivos | Propio | [`../components/comp_lista_objetivos.md`](../components/comp_lista_objetivos.md) |
| Fila de ajuste | Propio | [`../components/comp_fila_ajuste.md`](../components/comp_fila_ajuste.md) |
| Interruptor (toggle) | Propio | [`../components/comp_interruptor.md`](../components/comp_interruptor.md) |
| Selector desplegable | Común | [`../common/common_selector_desplegable.md`](../common/common_selector_desplegable.md) |
| Historial rápido | Propio | [`../components/comp_historial_rapido.md`](../components/comp_historial_rapido.md) |
| Modal de previsualización de avatar | Propio | [`../components/comp_modal_avatar.md`](../components/comp_modal_avatar.md) |
| Campo de texto (modo edición) | Propio | [`../components/comp_campo_texto.md`](../components/comp_campo_texto.md) |
| Botón (Editar perfil / Cerrar sesión) | Común | [`../common/common_boton_primario.md`](../common/common_boton_primario.md) |
| Barra de navegación | Común | [`../common/common_barra_navegacion.md`](../common/common_barra_navegacion.md) |

## 4. Estados y jerarquía

- **Carga inicial:** las cards de perfil e historial muestran skeleton dentro del contenedor nota; secciones plegadas salvo Objetivos.
- **Lectura (normal):** avatar + nombre + rol como bloque de mayor jerarquía; datos y ajustes con jerarquía media; los dos botones cierran la pila.
- **Edición:** nombre y username pasan a `comp_campo_texto` (input tipo cuaderno); el botón "Editar perfil" alterna a un par Guardar/Cancelar (variantes éxito/terciaria de `common_boton_primario`). Mientras `isSaving`, controles atenuados.
- **Sección plegada/desplegada:** el chevron de `comp_seccion_desplegable` rota; el cuerpo aparece/desaparece con leve wobble (`DESIGN.md` §8).
- **Previsualización de avatar:** modal centrado con la imagen ampliada sobre un velo; se cierra tocando fuera. → `comp_modal_avatar`.
- **Interruptor:** on = `--color-success`, off = gris papel (`--color-paper-line`/atenuado); ver `comp_interruptor`.
- **Sin dato:** licencia/equipo ausentes muestran placeholder secundario ("Sin licencia", "Sin equipo"); métricas de historial sin valor muestran "—"; Objetivos sin datos usa `common_estado_vacio`.

## 5. Notas de coherencia

- **Colores semánticos:** *Editar perfil* usa `--color-accent` (acción primaria); *Cerrar sesión* usa `--color-danger` (destructiva), único rojo de la pantalla para que destaque como salida. Los interruptores activos usan `--color-success`. No conviven más de dos colores de rotulador en una misma fila (regla `common_boton_primario` / `DESIGN.md` §9): aquí los botones van apilados, uno por fila.
- **Valores destacados** (tiempos de objetivos, cifras del historial) usan `--font-family-hand` en un `--color-marker-*` (azul acento por defecto), coherentes con los "valores grandes" de `common_tarjeta_kpi`.
- **Cabeceras de sección** (MIS OBJETIVOS, NOTIFICACIONES, PRIVACIDAD…) van en `--font-family-marker` con emoji temático decorativo; **no** llevan el subrayado resaltador de `comp_encabezado_seccion` (ese es propio de my_times) — su estilo se define dentro de `comp_seccion_desplegable`.
- **Avatar:** marco circular con borde de rotulador; el gesto (toque/pulsación larga, spec §3) no cambia su aspecto en reposo, solo dispara galería/modal.
- **Discrepancias imagen↔referencia (resueltas 2026-07-08, docs §7):** Configuración Deportiva y `keepLoggedIn` se dibujan con el patrón `comp_fila_ajuste`, dentro de sus secciones. `showTimesMode` usa **`common_selector_desplegable`** (3 niveles: Público/Solo equipo/Privado), no `comp_interruptor` — se descarta la lectura del prototipo.
- **Objetivos siempre vacío (docs §7.3):** al no existir gestión de objetivos en el producto, la sección Objetivos renderiza siempre `common_estado_vacio`, nunca la lista con datos — el `comp_lista_objetivos` de esta ficha queda documentado para cuando exista esa feature, pero no se invoca en esta fase.
- **Acciones finales deshabilitadas (docs §7.5):** "Cerrar sesión" y la CTA de conversión de cuenta invitado se muestran con el estado **deshabilitado** de `common_boton_primario` (opacidad reducida, sin sombra/rotación) y un texto secundario "Disponible próximamente" debajo. No se ocultan (para no sorprender al usuario), pero no son accionables hasta que exista auth real.
- **Avatar sin galería real (docs §7.6):** el marco circular y el gesto toque/pulsación larga funcionan (`comp_modal_avatar` se abre normalmente); el toque simple muestra un marcador de "próximamente" en vez de abrir la galería del sistema.
- Los emojis de título, filas y botones son decorativos; no sustituyen a la etiqueta de texto (`DESIGN.md` §9).
