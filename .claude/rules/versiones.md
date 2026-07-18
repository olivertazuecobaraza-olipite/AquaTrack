# Versiones del Stack — AquaTrack

Fichero secundario de [rules.md](rules.md). **Fuente de verdad de las versiones** de [stack.md](stack.md). El fichero `gradle/libs.versions.toml` del proyecto debe coincidir con esta tabla.

> Verificado contra releases oficiales el **2026-07-07**. Las versiones de *base* (Kotlin, Compose MP, AGP, Gradle, SDKs) ya venían fijadas por el wizard KMP y **no se degradan**; las librerías nuevas se añaden alineadas a ellas.

---

## 1. Tabla de versiones

### 1.1 Base (ya presentes — no tocar sin motivo)

| Tecnología | Versión | Clave en el catálogo (`libs.versions.toml`) |
|---|---|---|
| Kotlin | `2.4.0` | `kotlin` |
| Compose Multiplatform | `1.11.1` | `composeMultiplatform` |
| Compose Material 3 (MP) | `1.11.0-alpha07` | `material3` ⚠️ pre-release heredado del wizard |
| AndroidX Lifecycle (ViewModel/runtime Compose, MP) | `2.11.0-beta01` | `androidx-lifecycle` ⚠️ beta heredada |
| Android Gradle Plugin (AGP) | `9.0.1` | `agp` |
| Gradle (wrapper) | `9.1.0` | `gradle-wrapper.properties` |
| AndroidX Activity Compose | `1.13.0` | `androidx-activity` |
| AndroidX Core KTX | `1.19.0` | `androidx-core` |
| AndroidX AppCompat | `1.7.1` | `androidx-appcompat` |

**SDKs Android:** `compileSdk = 36` · `targetSdk = 36` · `minSdk = 26`. JVM target `11`.
**Targets iOS:** `iosArm64`, `iosSimulatorArm64` (framework `Shared`, estático).

> ⚠️ `material3` y `androidx-lifecycle` están en pre-release por venir así del plantillado KMP. Se toleran porque son la vía oficial en Compose MP hoy; **revisar en cada subida de Compose MP** si ya hay estable equivalente (ver §3).

### 1.2 Librerías del stack (añadidas para AquaTrack)

| Tecnología | Versión | Clave en el catálogo |
|---|---|---|
| Koin (BOM) | `4.1.1` | `koin-bom` |
| SQLDelight (runtime + drivers + plugin) | `2.2.1` | `sqldelight` |
| Navigation Compose Multiplatform | `2.9.2` | `navigation-compose` |
| kotlinx-coroutines | `1.11.0` | `kotlinx-coroutines` |
| kotlinx-serialization (JSON) | `1.9.0` | `kotlinx-serialization` |
| kotlinx-datetime | `0.7.0` | `kotlinx-datetime` |
| multiplatform-settings (russhwolf) | `1.3.0` | `multiplatform-settings` |
| Turbine (test de Flow) | `1.2.1` | `turbine` |
| kotlin-test | `= kotlin` (`2.4.0`) | `kotlin-test` |

**Plugins Gradle nuevos:**

| Plugin | ID | Versión |
|---|---|---|
| SQLDelight | `app.cash.sqldelight` | `2.2.1` |
| Kotlin Serialization | `org.jetbrains.kotlin.plugin.serialization` | `= kotlin` (`2.4.0`) |

> **Nota `kotlinx-datetime` 0.7.0:** `Instant` se movió a la stdlib (`kotlin.time.Instant`). Para serializarlo usa `kotlinx-serialization` ≥ 1.9.0 (ya fijado). Al subir de patch, verificar si existe `0.7.x` superior antes de cambiar.

---

## 2. Requisitos de entorno

| Herramienta | Versión mínima |
|---|---|
| JDK | `17` (build); bytecode target `11` |
| Gradle | `9.1.0` (usar el wrapper del repo) |
| Android SDK | Platform `36`, min soportado en runtime `26` (Android 8.0) |
| Xcode (iOS) | El que soporte el toolchain de Kotlin/Native 2.4.0 |
| Android Studio | Versión que soporte AGP 9.0.1 y Compose MP 1.11 |

---

## 3. Reglas de actualización

1. **Compatibilidad primero.** Kotlin, Compose MP, Compose Compiler y el plugin de serialización comparten matriz de compatibilidad con Kotlin: se suben **en bloque**.
2. Una subida de versión es **un cambio propio** (su commit y su registro en `../memory/`), nunca mezclada con features.
3. **Prohibido `alpha`/`dev` en la rama principal**; `beta` solo si es la única opción oficial y se anota aquí (caso `material3` y `androidx-lifecycle`, §1.1). Al aparecer estable, actualizar y quitar el ⚠️.
4. Si una librería queda abandonada, se propone sustituta actualizando [stack.md](stack.md) y esta tabla en el mismo cambio.
5. Toda versión de esta tabla debe existir **igual** en `gradle/libs.versions.toml`. Si divergen, la fuente de verdad es este fichero: se corrige el catálogo.
