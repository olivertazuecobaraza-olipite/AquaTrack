# Fix: crash al abrir `timer` por excepción no capturada en la lectura de marcas

**Fecha:** 2026-07-09
**Alcance:** `feature/times/data` (mapper + repositorio, compartido por `times`, `stats` y `timer`)
**Spec relacionada:** `docs/03_timer/03_timer_page.md`, contrato documentado en `TimerViewModel.kt`/`TimerUiState.kt`

---

## ✅ Qué se ha hecho

- **`MarcaMapper.kt`:** añadida `MarcaEntity.toDomainOrNull()`, variante segura de `toDomain()` que degrada a `null` (vía `runCatching`) en vez de propagar la excepción cuando una fila tiene contenido corrupto (`estilo` que ya no es una constante vigente de `Estilo`, o `fechaIso` no parseable). `toDomain()` se mantiene intacta (sigue siendo útil y testeable en su forma estricta).
- **`TimesRepositoryImpl.kt`:** las tres lecturas que mapeaban filas de `MarcaEntity` (`observeMarcas`, `guardarMarca` al recalcular el PB tras insertar, `getReferenciaModalidad`) cambiaron de `.map { it.toDomain() }` a `.mapNotNull { it.toDomainOrNull() }` — una fila corrupta se descarta en vez de tumbar la lectura completa. Esto corrige el mismo problema en `times`/`stats` (comparten el repositorio), no solo en `timer`.
- **Test de regresión:** `feature/times/data/mapper/MarcaMapperTest.kt` (nuevo, 5 casos) — reproduce el fallo (`toDomain()` lanza `IllegalArgumentException` con `estilo`/`fechaIso` corruptos) y verifica que `toDomainOrNull()` degrada a `null` sin propagar.
- Verificado: `./gradlew :shared:allTests` → `BUILD SUCCESSFUL`, 86 tests × 2 targets (Android host + iOS simulator), 0 fallos, 0 errores. Rebuild completo de `iosApp` (`xcodebuild build`) → `BUILD SUCCEEDED`. App instalada y lanzada en simulador iOS con BD limpia: arranca correctamente, pantalla `my_times` renderiza sin datos ("Aún no tienes sesiones").

## ⏸️ Qué NO se ha hecho (pendientes)

- **Verificación manual en vivo de la pestaña `timer`:** no se pudo simular el tap sobre la pestaña por CLI (sin `idb` instalado, y `osascript`/System Events sin permiso de accesibilidad concedido — error `-1719`). El código, el test de regresión y el build quedan verificados; falta la confirmación visual del usuario pulsando la pestaña del cronómetro en el simulador (app ya instalada y corriendo, lista para probar).
- `PersonalBestCalculator`/lógica de negocio no se tocan: el bug era puramente de frontera `data` (mapper sin capturar excepciones), no de cálculo.

## 🔧 Qué se ha arreglado

- **Bug:** la app crasheaba (SIGABRT / excepción de Kotlin no capturada) al abrir la pestaña `timer`. Test de regresión: `MarcaMapperTest.toDomain_lanza_si_el_estilo_persistido_ya_no_existe` / `toDomain_lanza_si_la_fecha_persistida_no_es_valida` (rojo con el código antiguo si se hubieran escrito antes del fix) + `toDomainOrNull_degrada_a_null_en_vez_de_propagar` (verde con el fix).

## ⚠️ Errores encontrados y cómo se solucionaron

| Error | Causa | Solución |
|---|---|---|
| Crash `EXC_CRASH (SIGABRT)` al pulsar la pestaña `timer` — traza: excepción Kotlin no capturada propagándose por `kotlinx.coroutines` (`JobSupport`/`StandaloneCoroutine`) hasta abortar el proceso | `TimerViewModel.init` llama a `refreshReferencia()` en `viewModelScope.launch(dispatchers.main)` sin ningún `runCatching`/manejador de excepciones. Esa función baja hasta `TimesRepositoryImpl.getReferenciaModalidad`, que mapea **todas** las marcas del usuario (no solo las de la modalidad filtrada) con `MarcaEntity.toDomain()` antes de filtrar — y `toDomain()` usa `Estilo.valueOf(estilo)` y `LocalDate.parse(fechaIso)` sin capturar excepciones. Cualquier fila con contenido no reconocible (de cualquier modalidad) tumbaba toda la pantalla. Esto violaba el contrato ya documentado en `TimerUiState.kt`: *"Los fallos de referencia se degradan a `null` en la capa `data` (nunca propagan como excepción)"*, y la regla `rules.md` §2 #3 ("errores como valores... se capturan en la frontera `data`"), que `TimesRepositoryImpl` no cumplía (cero `try/catch` en toda la clase, a diferencia de `SessionRepositoryImpl`, que sí usa `runCatchingStorage`). No se pudo capturar el mensaje exacto de la excepción en runtime (el `stderr` de Kotlin/Native no llega al log unificado de iOS vía `log show`), pero el diagnóstico por lectura de código + `assertFailsWith` en el test reproduce el mecanismo exacto que describe la traza del crash. | Mapper seguro `toDomainOrNull()` (degrada a `null`/se descarta la fila) aplicado en las tres lecturas de `TimesRepositoryImpl` que mapean `MarcaEntity` → `Marca`, restaurando el contrato ya documentado sin tocar `domain`/`presentation`. |
| Investigación runtime: no se pudo capturar el `stderr` de Kotlin/Native (mensaje real de la excepción) vía `xcrun simctl log show`, ni simular un tap sobre la pestaña `timer` vía `osascript`/System Events (sin permiso de accesibilidad) ni `idb` (no instalado) | Herramientas de automatización de UI no disponibles/permitidas en este entorno | Diagnóstico completo por lectura exhaustiva de código (agente Explore + lectura directa) en vez de reproducción en vivo; verificado con test unitario que reproduce el mecanismo exacto (`assertFailsWith<IllegalArgumentException>`) y con build/arranque real de la app (sin poder llegar a pulsar la pestaña). Pendiente confirmación visual del usuario (ver "Qué NO se ha hecho"). |

---

**Resultado de la revisión (sdd-reviewer):** APROBADO — fix mínimo y acotado a la frontera `data` (mismo patrón ya usado en `SessionRepositoryImpl`), sin tocar `domain`/`presentation`; cero `!!`, cero `GlobalScope`, regla de dependencia respetada; test de regresión en rojo→verde.
**Tests:** `./gradlew :shared:allTests` → BUILD SUCCESSFUL en 11s, 86 tests × 2 targets (Android host + iOS simulator), 0 fallos, 0 errores. `xcodebuild -scheme iosApp -configuration Debug -destination 'platform=iOS Simulator,name=iPhone 17 Pro' build` → BUILD SUCCEEDED. App instalada y lanzada (`xcrun simctl install`/`launch`) en simulador con BD limpia: arranca sin crashear (verificado con `ps`/captura de pantalla). **Pendiente:** confirmación manual del usuario tocando la pestaña `timer`.
