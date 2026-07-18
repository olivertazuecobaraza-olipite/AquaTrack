# Fase 4 — profile_settings (Perfil y Ajustes)

**Fecha:** 2026-07-08
**Alcance:** feature/profile (domain, data, presentation), reconexión de `feature/times` (Fase 1) con el perfil real, 3 componentes comunes nuevos/ampliados, 8 tokens de theme nuevos, `core/common/runCatchingStorage` extraído
**Spec relacionada:** `docs/05_profile_settings/05_profile_settings_page.md`, `design/pages/design_page_profile_settings.md`, 9 fichas de componente

---

## ✅ Qué se ha hecho

- **4 decisiones de alcance resueltas con el programador** (spec §7 tenía pendientes explícitos, y además chocaba con decisiones ya tomadas en Fase 0 — solo hay sesión invitado local, sin backend):
  1. **Logout / conversión de cuenta:** ambos botones se muestran pero **deshabilitados** con nota "Disponible próximamente"; no se toca la sesión invitado (debe persistir según `docs/00_auth`).
  2. **`showTimesMode`:** se mantiene el **selector de 3 niveles** (`PUBLIC`/`TEAM_ONLY`/`PRIVATE`), no se degrada a interruptor.
  3. **Selector de avatar:** el gesto toque/pulsación larga funciona, pero **sin galería nativa real** (placeholder); `expect class ImagePicker` diferido.
  4. **Objetivos:** al no existir ninguna feature de creación de objetivos en el proyecto, la sección **siempre muestra su estado vacío**; `GoalsRepository` devuelve lista vacía por diseño.
  - Decisión adicional (mía, de bajo impacto): unicidad de `username` no se valida remotamente (sin backend, único usuario local = trivialmente única); solo se valida longitud/formato.
  - Las 5 resoluciones quedaron documentadas en `docs/05_profile_settings/05_profile_settings_page.md` §7 y `design/pages/design_page_profile_settings.md` §5.
- **Reconexión de Fase 1 (pendiente documentado desde entonces):** `GetMyTimesDashboard` (times) ya no usa el placeholder `"Nadador"`/`null` fijo — ahora combina `TimesRepository` con el nuevo `ProfileRepository` (`nombreUsuario` = `profile.fullName`, `equipo` = `profile.teamName`, este último seguirá siendo `null` hasta Fase 5 sin que `GetMyTimesDashboard` tenga que volver a cambiar).
- **`core/common/runCatchingStorage` extraído:** el `try/catch`→`AppResult` que `SessionRepositoryImpl` (Fase 0) tenía privado se necesitaba ya en 3 repositorios nuevos; se centralizó como función compartida y se actualizó `SessionRepositoryImpl` para usarla (elimina la duplicación).
- **Dominio profile:** `UserProfile`, `QuickHistory` (`bestTime: Duration?`, deviación menor de la spec `String?` para no formatear en dominio), `Goal`, `ProfileSection`, `ShowTimesMode`, `UserSettings`, `ProfileDashboard` — `feature/profile/domain/model/`.
- **3 repositorios:** `ProfileRepository`/`SettingsRepository` (multiplatform-settings, un único registro por dispositivo, sin namespacing por `userId` — igual que la sesión), `GoalsRepository` (implementación trivial, siempre vacía, decisión §4).
- **3 casos de uso:** `ObserveProfileDashboard` (combina sesión+perfil+ajustes+objetivos+marcas de `TimesRepository` para `quickHistory` — reutilización cross-feature, mismo patrón que timer/stats), `UpdateProfile` (valida y devuelve `UpdateProfileResult` propio en vez de sobrecargar `DomainError.message`, documentado como "no es texto de UI"), `UpdateSettings`.
- **`ProfileViewModel`:** la actualización optimista de ajustes (spec §6: "si falla, revierte") sale **gratis** de la arquitectura reactiva — como `SettingsRepositoryImpl` solo actualiza su `StateFlow` interno tras persistir con éxito, un fallo deja el valor previo intacto sin necesitar bookkeeping manual en el ViewModel. `ProfileUiState` sin `Empty` de pantalla completa (mismo razonamiento que `TimerUiState`): el perfil siempre existe con valores por defecto locales.
- **UI — 10 componentes propios:** `ProfileCard` (avatar con `combinedClickable`), `DataCard`, `CollapsibleSection` (acordeón), `GoalsList`, `SettingsRow`, `ToggleSwitch` (interruptor dibujado a mano con `animateDpAsState`), `QuickHistoryCard`, `AvatarPreviewModal` (`Dialog` con cierre nativo al tocar fuera), `EditableTextField` (línea inferior discontinua→sólida al enfocar).
- **Componentes comunes promovidos:** `Badge` (extraído de `StyleBadge` para el badge de rol, texto genérico) y `DashedColumnDivider` (variante vertical del separador discontinuo, para las 3 columnas del historial rápido).
- **8 tokens de theme nuevos** en `DoodleDefaults`: dimensiones del interruptor (4), `quickHistoryRowHeight`, `avatarSize`, `avatarPreviewSize`, `hairlineWidth` ya existía.
- **Navegación real conectada:** `Profile` renderiza `ProfileRoute`; subtítulo de pantalla actualizado a "Tu información y preferencias" (ficha exacta).
- **DI:** `feature/profile/di/ProfileModule.kt` (`profileModule`), añadido a `AppModule.kt` **antes** de `timesModule` en la lista (por claridad de lectura, ya que `GetMyTimesDashboard` depende de `ProfileRepository`; Koin resuelve el grafo de forma perezosa, así que el orden no es estrictamente necesario).
- **Tests (commonTest):** `UpdateProfileTest` (7 casos: válido, corto/largo/vacío en ambos campos, recorte de espacios), `ProfileViewModelTest` (7 casos con Turbine: arranque, editar/cancelar, guardar válido/inválido, plegar secciones, ajuste optimista con éxito/fallo). `ProfileFakes.kt` reutilizable. Arreglados 2 tests de Fase 1 (`GetMyTimesDashboardTest`, `MyTimesViewModelTest`) para el nuevo parámetro `ProfileRepository`.

## ⏸️ Qué NO se ha hecho (pendientes)

- Logout y conversión de cuenta invitado reales: diferidos a la feature de auth online futura (decisión §7.5); botones visibles pero deshabilitados.
- Selector de imágenes con acceso real a galería nativa (`expect class ImagePicker`, permisos Android/iOS): diferido (decisión §7.6).
- Gestión de objetivos (alta/edición): no existe ninguna pantalla para ello en el proyecto; la sección seguirá vacía hasta que exista esa feature.
- Validación remota de unicidad de `username`: sin sentido sin backend; documentado como decisión de alcance, no como pendiente real.
- `SettingsRepository` (poolSize, filtro favorito) aún no lo consume `timer`: sigue usando `DEFAULT_POOL_LENGTH_METERS` fijo. Reconexión anotada como trabajo futuro en `ProfileModule.kt`, análoga a la ya hecha con `times`.

## 🔧 Qué se ha arreglado

- Duplicación de `runCatchingStorage` (Fase 0, privado en `SessionRepositoryImpl`) extraída a `core/common`, reduciendo a una única implementación compartida por los 4 repositorios sobre multiplatform-settings que ya existen.

## ⚠️ Errores encontrados y cómo se solucionaron

| Error | Causa | Solución |
|---|---|---|
| `Class 'FakeTimesRepository'...` no aplica aquí, pero análogo: `GetMyTimesDashboardTest`/`MyTimesViewModelTest` (Fase 1) dejaron de compilar | `GetMyTimesDashboard` ganó un parámetro `ProfileRepository` al reconectar el nombre de usuario | Añadido `FakeProfileRepository` (nuevo, en `ProfileFakes.kt`) a ambas construcciones |
| `Property delegate must have a 'getValue(...)' method` en `ToggleSwitch.kt` (`by animateDpAsState`) | Mismo gotcha de Compose ya visto en Fase 1/3: falta `androidx.compose.runtime.getValue` | Añadido el import |
| Test `guardar_edicion_valida_sale_de_edicion_y_persiste` falló: `Expected <Alejandro Vega>, actual <Nadador>` | **Condición de carrera real entre dos flujos combinados** (no un bug de producción): `combine(dashboardFlow, localState)` puede emitir un estado intermedio donde `localState` ya reflejó `isEditing=false` pero la propagación del nuevo perfil a través de la cadena de `combine`/`flatMapLatest` de `ObserveProfileDashboard` aún no había llegado al `combine` externo — en producción converge igual, es una cuestión de qué emisión intermedia captura el test | Sustituido el conteo exacto de emisiones (`skipItems`) por un bucle que espera a la condición final estable (`while (isSaving \|\| isEditing \|\| fullName != esperado)`), aplicado también al test de validación inválida por consistencia |
| Torpezas propias durante la implementación (detectadas y corregidas por mí mismo antes de pedir revisión): 3 valores `.dp`/función auxiliar inventada (`dp0()`) fuera del theme en `ToggleSwitch`, `QuickHistoryCard`, `AvatarPreviewModal`; un helper `MaterialThemeTypographyBodyLarge()` inexistente en `SettingsRow` | Prisa al escribir varios componentes seguidos | Todos los `.dp` migrados a tokens nuevos de `DoodleDefaults`; el helper inventado sustituido por `MaterialTheme.typography.bodyLarge` directo |

---

**Resultado de la revisión (sdd-reviewer):** APROBADO — auditoría de conformidad (cero valores visuales fuera de `core/ui/theme` salvo un `0.dp` estructural de animación sin significado de diseño, cero `!!`/`GlobalScope`/dispatchers hardcodeados, `when` exhaustivo, regla de dependencia respetada, sin TODOs) + verificación de los 9 criterios de aceptación de `docs/05_profile_settings/05_profile_settings_page.md` §9: 7 cumplidos íntegramente, 2 (`§8` logout, `§9` conversión de cuenta) cumplidos **según la decisión de alcance acordada** con el programador (botones visibles pero deshabilitados, sin backend real) — no es un incumplimiento oculto, está documentado en la spec §7.5.
**Tests:** `./gradlew :shared:allTests --rerun-tasks` → BUILD SUCCESSFUL, 64 tests × 2 targets (Android host + iOS simulator), 0 fallos, 0 errores (14 nuevos de esta fase, 2 arreglados de Fase 1). `./gradlew :shared:build` → BUILD SUCCESSFUL en 5m 59s (los 3 targets); el daemon de Gradle avisó de quedarse sin heap JVM al final (se reiniciará en el siguiente build, no es un fallo de compilación).
