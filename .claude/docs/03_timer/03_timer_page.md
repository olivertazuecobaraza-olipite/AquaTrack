# Página: timer (Cronómetro)

> Este documento define **qué hace y cómo se comporta** la pantalla. **NO define diseño**; el cómo se ve vive en [`../../design/pages/design_page_timer.md`](../../design/pages/design_page_timer.md).
> Reglas del proyecto: [`../../rules/rules.md`](../../rules/rules.md).

**Ruta de flujo:** `03` · Pestaña *Cronómetro* de la barra inferior. Se llega desde *Iniciar sesión* en `my_times` o pulsando la pestaña.

---

## 1. Objetivos

- Permitir **cronometrar una marca** de una modalidad concreta (estilo + distancia) para registrarla como `Marca`.
- Ofrecer un **flujo en tres fases**: primero **preparar** la sesión (elegir modalidad), después confirmar que se está **listo** (cronómetro visible en 0, parado, a la espera de un toque explícito) y por último **cronometrar** (medir, registrar largos, guardar).
- Registrar **largos parciales** durante el nado ("Largo actual").
- Dar contexto de rendimiento de la modalidad elegida: **mejor marca (Personal Best)** y **promedio** (según el índice maestro; ver §nota).
- Guardar el resultado como una `Marca` reutilizable por `my_times` y `my_stats`.

### Terminología

Reutiliza `Estilo` y `Marca` de [`../01_my_times/01_my_times_page.md`](../01_my_times/01_my_times_page.md) §3. Una **modalidad** = estilo + distancia (`Libre · 100m`). Un **largo** = un tramo de la piscina; el nº de largos de una modalidad = `distanciaMetros / longitudPiscina` (piscina de 25 m por defecto → `100 m = 4 largos`). El **cronómetro principal** mide el tiempo total de la marca; **"Largo actual"** mide el tramo en curso desde el último *Largo*.

---

## 2. Flujo

```mermaid
flowchart TD
    A[Abrir pestaña Cronómetro] --> B[Fase PREPARACIÓN: modalidad por defecto Libre / 100m]
    B --> C{Interacción}
    C -->|Cambiar Estilo| B
    C -->|Cambiar Distancia| B
    C -->|Listo para nadar| L[Fase LISTO: t=0, parado]
    L -->|Iniciar| D[Fase CRONOMETRANDO: t=0 y corriendo]
    D --> E{Interacción}
    E -->|Largo| F[Cierra largo actual, suma parcial, reinicia largo]
    E -->|Pausar| G[Fase PAUSADO: cronómetro detenido]
    G -->|Reanudar| D
    E -->|Guardar| H[Crea Marca y persiste]
    G -->|Guardar| H
    H --> I[Confirmación + volver a PREPARACIÓN]
    E -->|Reiniciar| J[Descarta tiempos, vuelve a t=0]
    G -->|Reiniciar| J
    J --> L
    C -->|Barra inferior| K[Cambia de pestaña]
    L -->|Barra inferior| K
    E -->|Barra inferior| K
```

---

## 3. Modelos / estado de datos

Expresados en Kotlin (stack del proyecto; ver [`../../rules/stack.md`](../../rules/stack.md)). Ubicación de capa según [`../../rules/arquitectura.md`](../../rules/arquitectura.md). Reutiliza `Estilo` y `Marca` de [`../01_my_times/01_my_times_page.md`](../01_my_times/01_my_times_page.md) §3.

```kotlin
/** Fase del flujo del cronómetro. */
enum class FaseCronometro { PREPARACION, LISTO, CRONOMETRANDO, PAUSADO }

/** Modalidad seleccionada a cronometrar. */
data class SeleccionModalidad(
    val estilo: Estilo,           // por defecto LIBRE
    val distanciaMetros: Int      // por defecto 100
)

/** Un largo cronometrado dentro de la sesión en curso. */
data class LargoParcial(
    val indice: Int,              // 1..N
    val tiempo: Duration          // tiempo de ese largo
)

data class TimerUiState(
    val fase: FaseCronometro,
    val modalidad: SeleccionModalidad,
    val tiempoTotal: Duration,            // cronómetro principal (suma de la sesión)
    val tiempoLargoActual: Duration,      // tramo desde el último "Largo"
    val largos: List<LargoParcial>,       // parciales ya registrados
    val largosObjetivo: Int,              // distanciaMetros / longitudPiscina
    val personalBest: Duration?,          // PB de la modalidad (referencia; null si no hay marcas)
    val promedioModalidad: Duration?,     // promedio de la modalidad (referencia; null si no hay marcas)
    val puedeGuardar: Boolean             // hay tiempo que guardar (tiempoTotal > 0)
)
```

- **`largosObjetivo`** sale de la longitud de piscina configurada en ajustes (25 m por defecto). No se hardcodea aquí.
- **Modo invitado:** el guardado va al almacenamiento local; PB/promedio se calculan sobre las marcas locales de esa modalidad. Ver [`../../rules/rules.md`](../../rules/rules.md) sobre persistencia.

---

## 4. Lógica y validaciones

### Fase PREPARACIÓN
- **Modalidad por defecto:** `Estilo = LIBRE`, `Distancia = 100 m`.
- **Opciones de Estilo:** los 5 estilos (`LIBRE, ESPALDA, BRAZA, MARIPOSA, ESTILOS`). **No** hay opción "Todos": hay que elegir una modalidad concreta para nadar.
- **Opciones de Distancia (resuelto 2026-07-08):** `25, 50, 100, 200, 400, 800, 1500` metros — distancias estándar de entrenamiento/competición, todas múltiplo de la longitud de piscina por defecto (25 m, ver §3). El listado se filtra por múltiplo de la longitud de piscina configurada (hoy siempre 25 m hasta que exista el ajuste real de Fase 4); no se hardcodea en la UI, sale del dominio.
- **"Listo para nadar":** transición a `LISTO`. Fija la modalidad de la sesión y muestra el cronómetro en `t = 0`, **parado** — no arranca a correr todavía.

### Fase LISTO (resuelto 2026-07-09)
- Pantalla de confirmación previa: chip de la modalidad fijada + display del cronómetro en `t = 0` (quieto) + botón único "Iniciar".
- **"Iniciar":** transición a `CRONOMETRANDO`, arranca el cronómetro en `t = 0`. A partir de aquí el flujo es idéntico al descrito en la fase siguiente.
- No hay forma de volver a `PREPARACIÓN` desde `LISTO` (fuera de alcance; el único camino hacia adelante es "Iniciar").
- Motivo: evitar que el cronómetro empiece a correr por el mismo toque que confirma la modalidad — el usuario necesita un instante entre "estoy listo" y "ya estoy nadando" para colocarse en el poyete/agua.

### Fase CRONOMETRANDO / PAUSADO
- **Cronómetro principal:** cuenta ascendente desde 0; se muestra formateado (ver más abajo).
- **"Largo actual":** tiempo transcurrido desde el último *Largo* (o desde el inicio si aún no hay ninguno).
- **Largo:** cierra el largo actual → añade un `LargoParcial` (con su tiempo), reinicia `tiempoLargoActual` a 0 e incrementa el índice. El cronómetro principal **no** se detiene.
- **Pausar / Reanudar:** *Pausar* detiene ambos contadores (fase `PAUSADO`); *Reanudar* los reanuda desde donde estaban.
- **Reiniciar (resuelto 2026-07-10):** descarta `tiempoTotal`, `tiempoLargoActual` y `largos`, y vuelve a la fase `LISTO` con `t = 0`, **parado** (permanece en la misma modalidad). No arranca solo: igual que tras "Listo para nadar", hace falta pulsar "Iniciar" para que vuelva a correr. No borra marcas ya guardadas.
- **Guardar:** solo habilitado si `puedeGuardar` (`tiempoTotal > 0`). Crea una `Marca` con `estilo`, `distanciaMetros`, `largos = largosObjetivo` (o el nº real de parciales), `fecha = hoy`, `tiempo = tiempoTotal`, y `esPersonalBest` si mejora el PB de la modalidad. Tras guardar → confirmación y regreso a `PREPARACIÓN`.

### Referencia de rendimiento (PB / promedio)
- Según el índice maestro (`CLAUDE.md`), el cronómetro muestra **mejor marca (PB)** y **promedio** de la modalidad seleccionada como referencia mientras se nada.
- **Ubicación (resuelto 2026-07-08):** dos líneas de contexto bajo el display del cronómetro ("PB: {tiempo}" / "Promedio: {tiempo}", o "—" si no hay marcas previas de la modalidad), visibles en CRONOMETRANDO/PAUSADO. Ver `design_page_timer.md` §5.
- **Formato de tiempo (idéntico a my_times / my_stats):** `< 60 s` → `SS.CCs` (`5.44s`); `≥ 60 s` → `M:SS.CC` (`2:12.28`).

---

## 5. Contratos de datos / API

- `getReferenciaModalidad(userId, modalidad): Pair<Duration?, Duration?>` — PB y promedio de la modalidad para poblar la referencia.
- `guardarMarca(userId, marca: Marca): Marca` — persiste la marca cronometrada (recalcula `esPersonalBest`). Alimenta a `my_times` y `my_stats`.
- Navegación/acciones expuestas al llamador: `onSeleccionarEstilo(estilo)`, `onSeleccionarDistancia(distancia)`, `onListoParaNadar()`, `onIniciarCronometro()`, `onRegistrarLargo()`, `onPausar()`, `onReanudar()`, `onGuardar()`, `onReiniciar()`, `onCambiarPestaña(destino)`.

---

## 6. Estados no felices

| Estado | Condición | Comportamiento |
|---|---|---|
| **Sin datos de referencia** | Modalidad sin marcas previas | PB y promedio muestran "—"; no bloquea cronometrar. |
| **Guardar sin tiempo** | `tiempoTotal == 0` | *Guardar* deshabilitado (no se crea `Marca` vacía). |
| **Reiniciar accidental** | Usuario pulsa *Reiniciar* con tiempo en curso | **(Resuelto 2026-07-08)** Se pide confirmación (diálogo "¿Descartar el tiempo actual?") antes de descartar; cancelar no altera el cronómetro. |
| **Cambio de pestaña con sesión activa** | Sale del timer nadando | **(Resuelto 2026-07-08)** El cronómetro se mantiene en segundo plano: el `ViewModel` sobrevive al cambio de pestaña (patrón `saveState`/`restoreState` de la barra de navegación, ya en uso desde Fase 0) y sigue corriendo o pausado donde se dejó al volver. |
| **Distancia no múltiplo de piscina** | `distanciaMetros % longitudPiscina != 0` | La distancia no se ofrece / se ajusta; nunca `largosObjetivo` fraccionario. |
| **Offline** | Sin red | Cronometrar y guardar funcionan en local; sincronización posterior si hay cuenta. |

---

## 7. Criterios de aceptación (verificables)

1. Al abrir la pestaña se entra en **PREPARACIÓN** con modalidad por defecto `Libre · 100 m` y subtítulo "Prepara tu sesión antes de nadar".
2. Los selectores de **Estilo** y **Distancia** ofrecen valores concretos (sin opción "Todos") y actualizan la modalidad.
3. Pulsar **Listo para nadar** pasa a **LISTO**: muestra el chip de la modalidad fijada y el cronómetro en `00:00`, parado (no arranca solo).
3b. Pulsar **Iniciar** (solo disponible en LISTO) pasa a **CRONOMETRANDO**, arranca el cronómetro en 0 y muestra el subtítulo "Registra tu sesión de entrenamiento".
4. El cronómetro cuenta ascendente y "Largo actual" refleja el tramo desde el último *Largo*.
5. **Largo** cierra el tramo actual, lo suma a los parciales y reinicia "Largo actual" sin detener el cronómetro.
6. **Pausar** detiene los contadores y ofrece reanudar; **Reanudar** los continúa.
7. **Reiniciar** vuelve el tiempo a 0 y descarta parciales, manteniendo la modalidad, y deja el cronómetro **parado** en fase LISTO (no arranca solo; hace falta pulsar "Iniciar" de nuevo).
8. **Guardar** solo está disponible con tiempo > 0; al guardar crea una `Marca` de la modalidad con el tiempo total y vuelve a PREPARACIÓN.
9. Los tiempos se muestran `SS.CCs` si < 60 s y `M:SS.CC` si ≥ 60 s.
10. La barra inferior marca **Cronómetro** como activa y permite navegar al resto de pestañas.
11. Ningún valor visual está fijado en esta spec: todo color/tipografía/espaciado se toma de [`../../design/DESIGN.md`](../../design/DESIGN.md).

---

## 8. Componentes de la pantalla

| Componente | Tipo | Ficha |
|---|---|---|
| Encabezado de página (título + subtítulo) | Común | [`common_encabezado_pagina`](../../design/common/common_encabezado_pagina.md) |
| Selector de modalidad (card Estilo / Distancia) | Propio | [`comp_selector_modalidad`](../../design/components/comp_selector_modalidad.md) |
| Chip de modalidad (`Libre · 100m`) | Propio | [`comp_chip_modalidad`](../../design/components/comp_chip_modalidad.md) |
| Display del cronómetro (tiempo grande) | Propio | [`comp_display_cronometro`](../../design/components/comp_display_cronometro.md) |
| Selector desplegable (`Libre ▾` / `100m ▾`) | Común | [`common_selector_desplegable`](../../design/common/common_selector_desplegable.md) |
| Botones de acción (Listo para nadar / Iniciar / Pausar / Largo / Guardar / Reiniciar) | Común | [`common_boton_primario`](../../design/common/common_boton_primario.md) |
| Barra de navegación inferior | Común | [`common_barra_navegacion`](../../design/common/common_barra_navegacion.md) |
| Diálogo de confirmación (Reiniciar) | Propio | [`comp_dialogo_confirmacion`](../../design/components/comp_dialogo_confirmacion.md) |
