# Página: my_stats (Estadísticas)

> Este documento define **qué hace y cómo se comporta** la pantalla. **NO define diseño**; el cómo se ve vive en [`../../design/pages/design_page_my_stats.md`](../../design/pages/design_page_my_stats.md).
> Reglas del proyecto: [`../../rules/rules.md`](../../rules/rules.md).

**Ruta de flujo:** `02` · Pestaña *Estadísticas* de la barra inferior. Se llega desde *Ver progreso* en `my_times` o pulsando la pestaña.

---

## 1. Objetivos

- Mostrar la **evolución en el tiempo** de las marcas del usuario mediante un gráfico de líneas.
- Permitir **filtrar** los datos por **distancia** y por **estilo** para analizar una modalidad concreta.
- Resumir el conjunto filtrado en dos KPIs: **mejor tiempo** y **promedio**.
- Recalcular gráfico y KPIs de forma coherente cada vez que cambian los filtros.

### Terminología

Igual que en [`../01_my_times/01_my_times_page.md`](../01_my_times/01_my_times_page.md): una **marca** = una toma cronometrada de una modalidad (estilo + distancia). El gráfico representa una marca por punto ("sesión"), ordenadas por fecha. Los ejes se expresan en **segundos**.

---

## 2. Flujo

```mermaid
flowchart TD
    A[Abrir pestaña Estadísticas] --> B[Cargar marcas + filtros por defecto 'Todos/Todos']
    B -->|OK con datos| C[Render: filtros + gráfico + KPIs]
    B -->|OK sin marcas| D[Estado vacío: sin datos que graficar]
    B -->|Error de carga| E[Estado de error con reintentar]
    C --> F{Interacción}
    F -->|Cambiar Distancia| G[Recalcular conjunto filtrado]
    F -->|Cambiar Estilo| G
    G -->|Con datos| C
    G -->|Sin coincidencias| H[Estado vacío del gráfico para ese filtro]
    F -->|Barra inferior| I[Cambia de pestaña]
```

---

## 3. Modelos / estado de datos

Expresados en Kotlin (stack del proyecto; ver [`../../rules/stack.md`](../../rules/stack.md)). Ubicación de capa según [`../../rules/arquitectura.md`](../../rules/arquitectura.md). Reutiliza `Estilo` y `Marca` de [`../01_my_times/01_my_times_page.md`](../01_my_times/01_my_times_page.md) §3.

```kotlin
/** Filtro de distancia: null = "Todos". Valores típicos 25, 50, 100, 200, 400… */
data class FiltroEstadisticas(
    val distanciaMetros: Int?,    // null => Todos
    val estilo: Estilo?           // null => Todos
)

/** Un punto del gráfico = una marca situada en el tiempo. */
data class PuntoEvolucion(
    val fecha: LocalDate,         // eje X
    val segundos: Double          // eje Y (tiempo de la marca en segundos)
)

data class ResumenEstadisticas(
    val mejorTiempo: Duration?,   // mínimo del conjunto filtrado (null si vacío)
    val promedio: Duration?       // media del conjunto filtrado (null si vacío)
)

data class MyStatsUiState(
    val filtro: FiltroEstadisticas,
    val distanciasDisponibles: List<Int>,   // para poblar el selector de Distancia
    val serie: List<PuntoEvolucion>,         // marcas filtradas, ordenadas por fecha asc
    val resumen: ResumenEstadisticas,
    val carga: EstadoCarga                   // Cargando | Ok | Vacio | Error
)
```

- **Modo invitado:** los datos salen del almacenamiento local (ver [`../../rules/rules.md`](../../rules/rules.md) sobre persistencia).

---

## 4. Lógica y validaciones

- **Filtros por defecto:** `Distancia = Todos` y `Estilo = Todos` al entrar.
- **Opciones de Distancia:** "Todos" + las distancias con al menos una marca registrada (`distanciasDisponibles`). No se ofrecen distancias sin datos.
- **Opciones de Estilo:** "Todos" + los 5 estilos (`LIBRE, ESPALDA, BRAZA, MARIPOSA, ESTILOS`).
- **Aplicación del filtro:** el conjunto mostrado son las marcas que cumplen ambos filtros (AND). `null` en un filtro = no restringe por ese eje.
- **Serie del gráfico:** las marcas filtradas ordenadas por `fecha` ascendente; un punto por marca. Eje X = fechas (etiquetas legibles tipo `Jue 5`, `Dom 15`); eje Y = segundos.
- **KPI Mejor tiempo:** `min(tiempo)` del conjunto filtrado. Sin datos → placeholder ("—").
- **KPI Promedio:** media aritmética de los tiempos del conjunto filtrado. Sin datos → "—".
- **Formato de tiempo (idéntico a my_times):** `< 60 s` → `SS.CCs` (`27.60s`); `≥ 60 s` → `M:SS.CC` (`2:12.28`).
- **Coherencia:** cualquier cambio de filtro recalcula **a la vez** serie y ambos KPIs; nunca quedan desincronizados.

---

## 5. Contratos de datos / API

- `getMyStats(userId, filtro): MyStatsUiState` — devuelve serie, KPIs y opciones de filtro para el filtro dado.
- Alternativa: `getMarcas(userId)` una vez + filtrado/agregado en la capa de presentación (a decidir en el plan según arquitectura).
- Navegación expuesta al llamador: `onCambiarFiltroDistancia(distancia: Int?)`, `onCambiarFiltroEstilo(estilo: Estilo?)`, `onCambiarPestaña(destino)`.

---

## 6. Estados no felices

| Estado | Condición | Comportamiento |
|---|---|---|
| **Cargando** | Datos en tránsito | Skeleton en gráfico y KPIs. |
| **Vacío (sin marcas)** | El usuario no tiene ninguna marca | Gráfico sustituido por **estado vacío** (`common_estado_vacio`) invitando a cronometrar; KPIs "—". Filtros deshabilitados o en "Todos". |
| **Vacío por filtro** | El filtro no tiene coincidencias | El área del gráfico muestra estado vacío específico ("Sin marcas para este filtro"); KPIs "—". Los selectores siguen activos para cambiar el filtro. |
| **Error** | Fallo de carga | Mensaje de error con *Reintentar*; no se renderiza gráfico ni KPIs a medias. |
| **Un solo punto** | El filtro deja 1 sola marca | Se muestra el punto (sin línea); KPIs = ese único valor. |
| **Offline** | Sin red y sin caché | Se usan datos locales si existen; si no, estado vacío/erróneo según el caso. |

---

## 7. Criterios de aceptación (verificables)

1. Al abrir la pestaña con datos, se ven: panel de filtros (Distancia/Estilo en "Todos"), gráfico de evolución y los dos KPIs (mejor tiempo + promedio).
2. El eje X del gráfico son fechas ordenadas ascendente y el eje Y son segundos; hay un punto por marca del conjunto filtrado.
3. Cambiar el filtro de **Distancia** o de **Estilo** recalcula simultáneamente el gráfico y **ambos** KPIs.
4. El selector de Distancia solo ofrece "Todos" + distancias con marcas registradas.
5. Mejor tiempo = mínimo y Promedio = media del conjunto filtrado; ambos con el formato `SS.CCs` / `M:SS.CC` según corresponda.
6. Sin ninguna marca, el gráfico muestra el estado vacío (no un lienzo en blanco) y los KPIs muestran "—".
7. Con un filtro sin coincidencias, el gráfico muestra el estado vacío por filtro y los KPIs "—", quedando los selectores operativos.
8. Ante fallo de carga se muestra el estado de error con *Reintentar*, sin datos parciales.
9. La barra inferior marca **Estadísticas** como activa y permite navegar al resto de pestañas.
10. Ningún valor visual está fijado en esta spec: todo color/tipografía/espaciado se toma de [`../../design/DESIGN.md`](../../design/DESIGN.md).

---

## 8. Componentes de la pantalla

| Componente | Tipo | Ficha |
|---|---|---|
| Encabezado de página (título + subtítulo) | Común | [`common_encabezado_pagina`](../../design/common/common_encabezado_pagina.md) |
| Panel de filtros (Distancia / Estilo) | Propio | [`comp_panel_filtros`](../../design/components/comp_panel_filtros.md) |
| Gráfico de evolución (líneas) | Propio | [`comp_grafico_evolucion`](../../design/components/comp_grafico_evolucion.md) |
| Selector desplegable ("Todos ▾") | Común | [`common_selector_desplegable`](../../design/common/common_selector_desplegable.md) |
| Tarjeta KPI (Mejor tiempo / Promedio) | Común | [`common_tarjeta_kpi`](../../design/common/common_tarjeta_kpi.md) |
| Estado vacío (borde discontinuo) | Común | [`common_estado_vacio`](../../design/common/common_estado_vacio.md) |
| Barra de navegación inferior | Común | [`common_barra_navegacion`](../../design/common/common_barra_navegacion.md) |
