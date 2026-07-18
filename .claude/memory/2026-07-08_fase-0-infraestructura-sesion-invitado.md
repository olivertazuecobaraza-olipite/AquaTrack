# Fase 0 — Infraestructura + sesión invitado local

**Fecha:** 2026-07-08
**Alcance:** `gradle/libs.versions.toml`, `shared/` (core/common · core/database · core/ui/theme · core/navigation · core/di · core/app · feature/auth), `androidApp/`, `iosApp/` (`iosMain`)
**Spec relacionada:** `docs/00_auth/00_auth_page.md` (funcional) · `design/DESIGN.md` (visual)

> Primer registro del proyecto (`memory/` estaba vacío): no hay pendientes previos que resolver. Arranque del desarrollo desde el scaffold del wizard KMP hasta app ejecutable con arquitectura, theme, navegación, DI y sesión invitado. Ciclo SDD completo (spec→plan→implementar→revisar→registrar).

---

## ✅ Qué se ha hecho

**0.1 Build / dependencias**
- Poblado `gradle/libs.versions.toml`: Koin BOM 4.1.1 (libs sin versión, gobernadas por `platform(koin-bom)`), SQLDelight 2.2.1, navigation-compose 2.9.2, coroutines 1.11.0 (+test), serialization 1.9.0 (+plugin), datetime 0.7.0, multiplatform-settings 1.3.0, turbine 1.2.1 — todo cuadrando con `versiones.md`.
- Plugins `sqldelight` + `kotlinSerialization` en `build.gradle.kts` raíz (`apply false`) y aplicados en `shared`.
- Deps por source set en `shared/build.gradle.kts` (commonMain/androidMain/iosMain/commonTest) y `koin-android` en `androidApp`.
- Bloque `sqldelight { databases { create("AquaTrackDatabase") { packageName = "com.olipite.aquatrack.core.database" } } }` + placeholder `shared/src/commonMain/sqldelight/com/olipite/aquatrack/core/database/Schema.sq` (tabla trivial, temporal hasta Fase 1).

**0.2 core/common**
- `AppResult.kt` (sealed Success/Failure), `DomainError.kt` (sealed: Storage/Validation/Unknown), `DispatcherProvider.kt` (interfaz + `DefaultDispatcherProvider`), `Uuid.kt` expect + actuals android (`java.util.UUID`) / ios (`NSUUID`).

**0.3 core/database**
- `DriverFactory.kt` expect + actuals `AndroidSqliteDriver` / `NativeSqliteDriver`.

**0.4 core/ui/theme (materializa DESIGN.md)**
- `Color.kt` (única aparición de `Color(0xFF…)` + `DoodleColors`/`LocalDoodleColors` + `ColorScheme` M3), `Spacing.kt`, `Shape.kt` (radius-doodle asimétrico aproximado con `RoundedCornerShape` de 4 esquinas por media h/v; `doodleAlt` permutado), `Type.kt` (familias hand=Caveat / base=Nunito / marker=Permanent Marker vía Compose Resources), `DoodleStyle.kt` (modifiers `sketchShadow`/`doodleBorder`/`doodleTilt`/`wobble`; sombra sólida con `drawBehind`, no `Modifier.shadow`), `AquaTrackTheme.kt` (theming único).
- Fuentes OFL reales descargadas a `composeResources/font/` (Caveat, Nunito, Permanent Marker).

**0.5 navegación**
- `core/navigation/Destinations.kt` (`@Serializable`), `TopLevelDestinations.kt`, `AquaTrackNavGraph.kt` (NavHost type-safe, start=`Times`), `AquaTrackScaffold.kt`.
- `core/ui/components/BottomNavBar.kt` + `PagePlaceholder.kt`; 5 pantallas placeholder `feature/*/presentation/*Screen.kt`; `composeResources/values/strings.xml`.

**0.6 sesión invitado (spec `docs/00_auth/00_auth_page.md`)**
- `feature/auth/domain` (`Session`, `SessionRepository`, `GetOrCreateGuestSession` idempotente), `data/SessionRepositoryImpl.kt` (multiplatform-settings; degradación a sesión efímera + `DomainError.Storage` sin crash), `di/AuthModule.kt`.

**0.7 DI + arranque**
- `core/di/CoreModule.kt`, `AppModule.kt` (`appModule()`), `KoinInit.kt` (`initKoin` idempotente), `PlatformModule` expect + actuals (`Settings` `SharedPreferencesSettings` / `NSUserDefaultsSettings`).
- `core/app/AppViewModel.kt` (bootstrap: invoca `GetOrCreateGuestSession` en `viewModelScope` con `dispatchers.io`) + `AppRoot.kt` (observa `uiState` con `collectAsStateWithLifecycle`).
- androidApp: `MainActivity.kt` + `AquaTrackApplication.kt` (registrada en `AndroidManifest`) arrancan Koin y montan `AquaTrackTheme { AppRoot() }`. `iosMain/MainViewController.kt` ídem.
- Scaffold del wizard ELIMINADO (`App`/`Greeting`/`GreetingUtil`/`Platform` + tests `SharedCommonTest`/`SharedLogic*Test`).

**Tests (commonTest)**
- `DispatcherProviderTest`, `GetOrCreateGuestSessionTest` (fakes a mano, idempotencia). 10 testcases (5×2 targets), 0 fallos.

## ⏸️ Qué NO se ha hecho (pendientes)

- **Páginas Fases 1–5** (times/timer/stats/profile/team) — motivo: fuera del alcance de Fase 0.
- **Auth real** (login/registro, Google/Apple, red, tokens, `keepLoggedIn`, conversión invitado→cuenta) — motivo: diferido a feature online futura con su propia spec (`stack.md` §4, `rules` §4.5). Documentado en `00_auth` §8.
- **Placeholder `.sq`** — motivo: se sustituye por el esquema real de marcas en Fase 1.
- **Contradicción de `team`** (§1 invitado no accede vs §3 `teamId==null` muestra Unirse/Crear) y referencia a `01_init` inexistente — anotadas para resolver en **Fase 5** (no las decide auth).
- **Contradicción de `profile_settings`** (logout con tokens, conversión invitado) presupone auth real — sin soporte hoy; tener presente en **Fase 4**.

## 🔧 Qué se ha arreglado

Decisiones técnicas tomadas durante el ciclo (no bugs de código previo, es el primer ciclo):
- **Koin BOM:** primer build falló con `Could not find io.insert-koin:koin-core:.` (versión vacía) → se importa el BOM como `platform(...)` en cada source set (commonMain/commonTest/androidApp).
- **SQLDelight × plugin nuevo** `com.android.kotlin.multiplatform.library` (`androidLibrary{}`): riesgo evaluado como crítico → resultó **compatible sin problemas** (generación de `AquaTrackDatabase` y linkado android/ios OK). No hubo que retirar SQLDelight.
- **UUID v4:** resuelto con `expect/actual` (sin dependencias nuevas; se evitó `kotlin.uuid.Uuid` experimental).
- **radius-doodle:** `RoundedCornerShape` solo admite radio circular por esquina → aproximación por media h/v de los radios elípticos CSS. **shadow-sketch:** `drawBehind` con `drawOutline` desplazado (no `Modifier.shadow`, que difumina).
- **Navegación type-safe:** API de Navigation Compose MP 2.9.2 confirmada con context7 (`composable<Ruta>`, `hierarchy`+`hasRoute`, `popUpTo(findStartDestination){saveState}`/`launchSingleTop`/`restoreState`). Correcciones de imports: `navigate()` es miembro de `NavController`; `drawOutline` en `androidx.compose.ui.graphics`.
- **DispatcherProvider.io** mapea a `Dispatchers.Default` en commonMain (no existe `Dispatchers.IO` en KMP común).

## ⚠️ Errores encontrados y cómo se solucionaron

| Error | Causa | Solución |
|---|---|---|
| `Could not find io.insert-koin:koin-core:.` (versión vacía) en el primer build | Libs de Koin declaradas sin versión, gobernadas por BOM, pero el BOM no estaba importado como plataforma en los source sets | Añadir `implementation(platform(libs.koin.bom))` en commonMain/commonTest/androidApp |
| `Unresolved reference: navigate` / `drawOutline` al compilar navegación y theme | Imports/ubicación de API incorrectos | `navigate()` es miembro de `NavController`; `drawOutline` está en `androidx.compose.ui.graphics` — imports corregidos (API 2.9.2 verificada con context7) |
| Riesgo crítico previsto: SQLDelight incompatible con el plugin nuevo `com.android.kotlin.multiplatform.library` | Plugin `androidLibrary{}` reciente, sin garantía de interoperar con la generación de SQLDelight | Sin incidencia real: `AquaTrackDatabase` se generó y linkó en android/ios; no hubo que retirar SQLDelight |
| `Dispatchers.IO` no disponible en commonMain | No existe en el KMP común | `DispatcherProvider.io` mapea a `Dispatchers.Default` en commonMain |

## 🧾 Deuda técnica anotada (hallazgos MENORES del revisor, para Fases 1–5)

- **Iconos de la barra inferior:** hoy emojis placeholder en `strings.xml`; faltan los iconos doodle reales de `common_barra_navegacion.md` (decidir formato/asset y crear ficha de iconos).
- **BottomNavBar** usa `spacing.s1` donde la ficha pide `space-2` (desviación de token menor).
- **`SessionRepositoryImpl.observeSession()`** no reacciona a cambios externos de settings (`MutableStateFlow` sembrado en construcción); suficiente para §7 hoy. Considerar coroutines-settings o inyectar `DispatcherProvider` cuando el repo crezca.
- **DESIGN.md** no define modo oscuro ni token de área de toque; se asumió esquema claro y se añadió `minTouchTarget` como token propio → conviene formalizarlo en DESIGN.md.

## 📌 Incidencia de proceso (no de código)

Dos subagentes (implementer de 0.7 y reviewer) se cortaron por límites/errores transitorios de API, pero el trabajo quedó completo: el build que dejó 0.7 terminó SUCCESSFUL (verificado por el orquestador) y el reviewer alcanzó a ejecutar los tests y emitir veredicto APROBADO al reanudarse.

---

**Resultado de la revisión (sdd-reviewer):** APROBADO, sin bloqueantes.
**Tests:** `./gradlew :shared:build` → BUILD SUCCESSFUL · `./gradlew :shared:allTests --rerun-tasks` → 10 testcases, 0 fallos · `./gradlew :androidApp:compileDebugKotlin` → BUILD SUCCESSFUL. Warning no bloqueante: bundle ID de iOS (preexistente del wizard).
