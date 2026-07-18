# Fix alturas asimétricas: `KpiRow` y `ActionRow` en "Mis Tiempos" (estado vacío)

**Fecha:** 2026-07-09
**Alcance:** `feature/times/presentation/MyTimesScreen.kt` (página `times`, estado vacío)
**Spec relacionada:** `.claude/design/common/common_tarjeta_kpi.md` y `.claude/design/common/common_boton_primario.md` (ambas actualizadas en este mismo cambio con la regla "altura simétrica en fila emparejada")

> Es uno de los 3 fixes pedidos originalmente por el programador en la página `times`; el primero (bottom nav) se cerró en `2026-07-09_fix-bottom-nav-overflow-quinto-icono.md`. El de "fondo tipo libreta" queda pendiente en un ciclo separado.

---

## ✅ Qué se ha hecho

- `MyTimesScreen.kt`: se añadió `Modifier.height(IntrinsicSize.Max)` al `Row` contenedor de `KpiRow` ("Mejor tiempo" / "Sesiones") y al de `ActionRow` ("Iniciar sesión" / "Ver progreso").
- En cada hijo (`KpiCard`, `PrimaryButton`) se añadió `Modifier.weight(1f).fillMaxHeight()`, patrón estándar de Compose para igualar alturas entre hermanos de un `Row`.
- Se corrigió `subtitle = mejor?.let { ... } ?: ""` a `subtitle = mejor?.let { ... }` (pasa `null` real en vez de string vacío) en la construcción de la tarjeta "Mejor tiempo", aprovechando que `KpiCard` ya omite la línea de subtítulo cuando el valor es `null` — esto ya lo especificaba su propia ficha de diseño y no se estaba cumpliendo.
- `.claude/design/common/common_tarjeta_kpi.md` y `.claude/design/common/common_boton_primario.md`: añadida la regla "altura simétrica en fila emparejada" (fase de spec, antes de implementar).

## ⏸️ Qué NO se ha hecho (pendientes)

- Fix de "fondo tipo libreta" (tercer punto pedido por el programador) — motivo: fuera de alcance de este ciclo, se documentará en un registro separado.
- `MyStatsScreen.kt` (función `KpiRow` propia de la página `my_stats`, líneas ~117-137) tiene el mismo patrón de `Row` sin `IntrinsicSize.Max`/`fillMaxHeight` y está sujeta a la misma regla nueva de `common_tarjeta_kpi.md`, pero no se tocó — motivo: fuera de alcance (el programador solo reportó la página `times`). Hoy no se manifiesta visualmente porque ambas `KpiCard` de esa página usan siempre `subtitle = null`, pero queda frágil ante cambios futuros de contenido. **Pendiente para un cambio de seguimiento.**
- Verificación visual en dispositivo/emulador no realizada (sin acceso a UI en este entorno); solo compilación y tests.

## 🔧 Qué se ha arreglado

- Bug: `KpiRow` y `ActionRow` en estado vacío de "Mis Tiempos" mostraban tarjetas/botones de altura visiblemente distinta entre sí, por diferencia de contenido (subtítulo vacío vs. real) sin mecanismo de igualado de altura.
- Sin test de regresión automatizado: es un ajuste de layout Compose puro sin lógica de dominio, coherente con el resto de componentes de `presentation`.

## ⚠️ Errores encontrados y cómo se solucionaron

| Error | Causa | Solución |
|---|---|---|
| Alturas distintas entre "Mejor tiempo" y "Sesiones" en estado vacío | `Row(Arrangement.spacedBy(...))` con hijos `Modifier.weight(1f)` no iguala alturas por defecto: cada hijo mide su propia altura intrínseca. Además "Mejor tiempo" recibía `subtitle = ""` (reservaba la línea pero vacía) mientras "Sesiones" tenía subtítulo real, produciendo contenido distinto sin igualado | Patrón estándar: `Modifier.height(IntrinsicSize.Max)` en el `Row` + `Modifier.weight(1f).fillMaxHeight()` en cada hijo. Aplicado también a `ActionRow` por el mismo motivo estructural |
| `subtitle` inconsistente (string vacío vs. `null`) | Código legado usaba `?: ""` en vez de dejar pasar `null`, ignorando que `KpiCard` ya estaba preparado (`if (subtitle != null)`) para omitir la línea completa | Se cambió a `mejor?.let { ... }` sin el `?: ""`, dejando que `KpiCard` omita la línea quando no hay dato, tal como especifica su ficha |

Sin errores de compilación ni de revisión: a diferencia del fix del bottom nav (caso de contenido de ancho variable competitivo, 3 rondas), este fue un caso estándar de igualado de altura entre hermanos y fue **aprobado en la primera ronda** por sdd-reviewer.

**Hallazgo menor (no bloqueante, anotado como posible mejora futura):** `KpiCard` ancla su contenido arriba (`Arrangement.spacedBy` sin centrar) cuando queda espacio extra por la tarjeta hermana más alta; funciona correctamente pero podría verse más pulido centrado verticalmente. No se actuó por no ser parte del bug reportado.

---

**Resultado de la revisión (sdd-reviewer):** APROBADO (primera ronda).
**Tests:** `:shared:allTests` → sin regresiones. Compilación limpia. Sin tests nuevos (ajuste de layout Compose puro, sin lógica de dominio).
