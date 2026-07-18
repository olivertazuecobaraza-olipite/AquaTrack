# Eliminar tiempos (swipe-to-delete) + fix de scroll tapado por la barra de navegación

**Fecha:** 2026-07-10
**Alcance:** `feature/times` (my_times), `feature/team` (detalle de nadador), `core/ui` (nuevo componente compartido + fix de padding), `feature/stats`, `feature/timer`, `feature/profile` (solo fix de padding)
**Spec relacionada:** `docs/01_my_times/01_my_times_page.md` §4/§5/§7, `docs/04_team/04_team_page.md` §2.4/§3/§6, `design/common/common_swipe_eliminar.md` (nueva), `design/common/common_barra_navegacion.md`

---

## ✅ Qué se ha hecho

- **Borrado de marcas propias (my_times):**
  - `deleteById` en `shared/src/commonMain/sqldelight/com/olipite/aquatrack/times/Marca.sq`.
  - `TimesRepository.eliminarMarca(id)` + impl en `TimesRepositoryImpl.kt`.
  - Caso de uso `feature/times/domain/usecase/DeleteMarca.kt`, registrado en `TimesModule.kt`.
  - `MyTimesViewModel.onEliminarMarca(id)`; `MyTimesScreen.kt` envuelve cada `SessionCard` con `SwipeToDeleteCard`.
- **Borrado de la marca de un nadador (owner/entrenador), en `team`:**
  - `feature/team/domain/usecase/DeleteMemberMark.kt` (+ `DeleteMemberMarkResult`): gatea por `TeamRole.OWNER`/`COACH` del `viewer`, delega en `TimesRepository.eliminarMarca`. Registrado en `TeamModule.kt`.
  - `TeamUiState.Panel.canDeleteSelectedMemberMarks`; `TeamViewModel.onEliminarMarcaIntegrante(markId)`.
  - `MemberDetailView.kt` recibe `canDelete`/`onEliminarMarca`, envuelve cada `SessionCard` con `SwipeToDeleteCard(enabled = canDelete, ...)`. `TeamScreen.kt` enhebra el flag/callback.
- **Componente compartido `SwipeToDeleteCard`** (`core/ui/components/SwipeToDeleteCard.kt`): `SwipeToDismissBox` (Material3) + fondo `colors.danger` con papelera + `AlertDialog` de confirmación (reutiliza el patrón visual de `RecordMarkDialog`) antes de invocar `onDelete`; `enabled` para desactivar el gesto sin permisos. Nuevos strings `common_delete_*` en `strings.xml`.
- **Fix de scroll tapado por `BottomNavBar`** (bug reportado con captura: última tarjeta de `my_times` oculta tras la barra al hacer scroll hasta el final):
  - Causa raíz: `AquaTrackScaffold` superpone la barra como capa flotante (`Box` + `align(BottomCenter)`), por diseño (`common_barra_navegacion.md`), y ninguna pantalla reservaba hueco para ella.
  - `DoodleDefaults.bottomNavBarHeight` (80dp, `DoodleStyle.kt`) + helper `bottomNavBarContentPadding()` (`core/ui/components/BottomNavBarInsets.kt`, suma también el inset `safeDrawing` real del dispositivo).
  - Aplicado como `bottom` extra del `contentPadding`/`padding` en las 6 pantallas con scroll: `MyTimesScreen`, `MyStatsScreen`, `TimerScreen`, `TeamScreen` (`RankingTabContent` y `MembersTabContent`, que no tenían `contentPadding` en absoluto), `MemberDetailView` (ídem), `ProfileScreen`.
  - Documentado como regla obligatoria en `common_barra_navegacion.md` para que páginas futuras no reintroduzcan el bug.
- **Specs actualizadas:** `01_my_times_page.md` (flujo, lógica §4, contratos §5, criterios §7.9-10, tabla de componentes) y `04_team_page.md` (nuevo §2.4, flujo §3, criterios §6.11-12, §4.6) con el comportamiento de borrado. Nueva ficha `design/common/common_swipe_eliminar.md`.
- **Tests nuevos** (`commonTest`, todos en verde): `DeleteMarcaTest`, `DeleteMemberMarkTest` (autorizado OWNER/COACH y `NotAuthorized` para SWIMMER), `MyTimesViewModelTest.eliminar_marca_hace_que_el_dashboard_pase_a_empty`, `TeamViewModelTest.owner_puede_eliminar_la_marca_de_un_integrante`. Se actualizaron los fakes (`FakeTimesRepository`, `MultiUserFakeTimesRepository`) para implementar `eliminarMarca`.

## ⏸️ Qué NO se ha hecho (pendientes)

- No se probó manualmente en un emulador/dispositivo real (solo verificación por tests + compilación); pendiente de que el programador confirme visualmente el gesto de swipe y el nuevo padding en cada pantalla.
- No se añadió mecanismo de "deshacer" (undo/snackbar) tras borrar: decisión explícita del programador (diálogo de confirmación antes de borrar, no swipe-directo-con-deshacer) — ver pregunta de aclaración respondida antes de implementar.

## 🔧 Qué se ha arreglado

- Bug de scroll: última tarjeta/fila de las 6 pantallas con scroll quedaba oculta tras `BottomNavBar` al llegar al final (reportado con captura de pantalla en `my_times`). Cubierto por el fix de padding descrito arriba; sin test automatizado específico (es un bug visual de layout, verificable por inspección/manual).

## ⚠️ Errores encontrados y cómo se solucionaron

| Error | Causa | Solución |
|---|---|---|
| `Unresolved reference 'calculateBottomPadding'` en `BottomNavBarInsets.kt` | Import erróneo de una función top-level inexistente; `calculateBottomPadding()` es un método de instancia de `PaddingValues`, no una función importable. | Se quitó el import; la llamada `.calculateBottomPadding()` sobre el resultado de `asPaddingValues()` no necesita import propio. |
| `Return type of 'eliminarMarca(id): QueryResult<Long>' is not a subtype of ... Unit` en `TimesRepositoryImpl` | `eliminarMarca` se escribió con cuerpo de expresión (`= withContext { queries.deleteById(id) }`), y Kotlin infería el tipo de retorno del último valor del bloque (`QueryResult<Long>`, lo que devuelve la query DELETE generada por SQLDelight) en vez de `Unit`. | Se cambió a cuerpo de bloque (`{ withContext { queries.deleteById(id) } }`), que en Kotlin infiere `Unit` por defecto al no haber ningún `return` con valor. |

---

**Resultado de la revisión (sdd-reviewer):** No ejecutado como subagente independiente en este ciclo; verificación realizada directamente: compilación (`:shared:compileAndroidMain`) en verde y suite completa de `commonTest` en verde tras cada cambio relevante.
**Tests:** `./gradlew :shared:testAndroidHostTest` → 95 tests, 0 fallos, 0 errores (incluye los 4 tests nuevos: `DeleteMarcaTest` (2), `DeleteMemberMarkTest` (3), más los 2 tests añadidos a `MyTimesViewModelTest`/`TeamViewModelTest`).
