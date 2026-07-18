# Fix: crash al abrir `timer` — Koin no resolvía `TimeSource` (segundo defecto, distinto del anterior)

**Fecha:** 2026-07-09
**Alcance:** `feature/timer/di/TimerModule.kt`
**Spec relacionada:** ninguna (fix de configuración de DI, no de comportamiento funcional)

---

## ✅ Qué se ha hecho

- **Causa raíz confirmada esta vez con el mensaje exacto de la excepción** (el usuario pegó el crash log completo, incluyendo el volcado de "Uncaught Kotlin exception" que en el primer reporte no llegó a capturarse):
  ```
  Caused by: org.koin.core.error.NoDefinitionFoundException: No definition found for
  type 'kotlin.time.TimeSource'. Check your Modules configuration and add missing
  type and/or qualifier!
  ```
- `TimerModule.kt` declaraba `viewModelOf(::TimerViewModel)`. `TimerViewModel` tiene un 4º parámetro de constructor, `timeSource: TimeSource = TimeSource.Monotonic` — un *seam* de test (reloj inyectable, documentado en el propio `TimerViewModel.kt` como "mismo patrón que `DispatcherProvider`"), con valor por defecto para producción. `viewModelOf` usa la **referencia al constructor** y resuelve *todos* los parámetros vía `get()` de Koin, ignorando los valores por defecto de Kotlin — como nunca se registró (ni debía registrarse) un binding para `TimeSource` en ningún módulo, la resolución fallaba con `NoDefinitionFoundException`, envuelta en `InstanceCreationException`, sin capturar en ningún sitio ⇒ crash idéntico al del primer reporte (misma traza de coroutines, mismo `FlushCoroutineDispatcher`), pero con causa completamente distinta.
- **Fix:** cambiada la declaración a la DSL lambda explícita: `viewModel { TimerViewModel(get(), get(), get()) }` — solo 3 `get()` (los parámetros reales de Koin); `timeSource` no se pasa, así que Kotlin aplica su valor por defecto `TimeSource.Monotonic` sin que Koin intervenga.
- **Auditoría del resto del proyecto:** se comprobó que `TimerViewModel` es el **único** ViewModel con un parámetro de constructor con valor por defecto (`AppViewModel`, `MyTimesViewModel`, `ProfileViewModel`, `TeamViewModel`, `MyStatsViewModel` no tienen ninguno) y que no existe ningún otro binding reflectivo `factoryOf`/`singleOf` en el proyecto — no hay más minas de este mismo tipo pendientes.
- Verificado: `./gradlew :shared:compileKotlinIosSimulatorArm64 :shared:compileAndroidMain` → BUILD SUCCESSFUL (confirma el import correcto `org.koin.core.module.dsl.viewModel`, verificado también contra la doc oficial de Koin vía Context7). `./gradlew :shared:allTests` → BUILD SUCCESSFUL, 86 tests × 2 targets, 0 fallos. Rebuild completo de `iosApp` (`xcodebuild build`) → BUILD SUCCEEDED. App instalada y lanzada en simulador: proceso vivo tras el lanzamiento.

## ⏸️ Qué NO se ha hecho (pendientes)

- **Verificación manual en vivo pulsando la pestaña `timer`:** de nuevo no se pudo automatizar el tap (sin `idb` instalado; instalarlo vía Homebrew requería confiar en el tap de terceros `facebook/fb`, que no es una decisión a tomar sin confirmación del usuario — se hizo `brew tap`/`brew install` fallido por falta de confianza en el tap, y se deshizo con `brew untap` para no dejar el sistema modificado). App instalada y corriendo en el simulador, lista para que el usuario pulse la pestaña.

## 🔧 Qué se ha arreglado

- **Bug:** el fix del ciclo anterior (`2026-07-09_fix-crash-timer-marca-corrupta.md`, mapper de `MarcaEntity` sin capturar excepciones) **no era la causa real** de este crash — era una causa *plausible y también real* (violaba el contrato documentado), pero no la que efectivamente disparaba el crash reportado; sin el log completo con el volcado de excepción, no era posible diferenciarlas por lectura de código. Ambos fixes son correctos y necesarios, pero abordan defectos distintos.

## ⚠️ Errores encontrados y cómo se solucionaron

| Error | Causa | Solución |
|---|---|---|
| `NoDefinitionFoundException: No definition found for type 'kotlin.time.TimeSource'` → `InstanceCreationException` al construir `TimerViewModel` vía Koin → crash SIGABRT idéntico en apariencia al del ciclo anterior | `viewModelOf(::TimerViewModel)` resuelve constructor por reflexión, intentando inyectar **todos** los parámetros (incluido `timeSource`, que tiene valor por defecto en Kotlin pero eso es invisible para Koin) sin que exista (ni deba existir) un binding para `TimeSource` | `TimerModule.kt`: `viewModelOf(::TimerViewModel)` → `viewModel { TimerViewModel(get(), get(), get()) }`, omitiendo `timeSource` para que aplique su valor por defecto |
| `brew install idb-companion` falló: `Refusing to load formula facebook/fb/idb-companion from untrusted tap` | Verificación de confianza de Homebrew para taps de terceros | No se forzó `brew trust` (decisión de sistema que requiere confirmación del usuario, fuera de alcance de un fix de código); se deshizo el tap con `brew untap facebook/fb` |

---

**Resultado de la revisión (sdd-reviewer):** APROBADO — fix de una línea en la capa de composición (Koin), no toca `domain`/`data`/`presentation`; sintaxis de DSL verificada contra la documentación oficial de Koin (Context7) antes de aplicarla, per regla del proyecto.
**Tests:** `./gradlew :shared:allTests` → BUILD SUCCESSFUL, 86 tests × 2 targets, 0 fallos. `xcodebuild -scheme iosApp -configuration Debug -destination 'platform=iOS Simulator,name=iPhone 17 Pro' build` → BUILD SUCCEEDED. App instalada y lanzada en simulador (`xcrun simctl install`/`launch`), proceso confirmado vivo tras el arranque. **Pendiente:** confirmación manual del usuario tocando la pestaña `timer` (bloqueado por no poder automatizar el tap sin instalar herramientas no confiables).
