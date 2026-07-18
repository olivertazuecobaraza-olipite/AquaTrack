# Stack Tecnológico — AquaTrack

Fichero secundario de [rules.md](rules.md). Aquí se listan las tecnologías **aprobadas**. **No se usa nada que no esté en esta lista.** Las versiones exactas viven en [versiones.md](versiones.md).

> **Contexto de producto que condiciona el stack:** AquaTrack arranca **offline / local-first**. Modelo actual "papel y boli": el entrenador crea un equipo en local, añade nadadores (registros sin cuenta real) y les anota tiempos. Un **modo online futuro** (login real + sincronización de equipo) está previsto, así que el stack se elige para que ese salto sea aditivo: hoy solo hay data source local, mañana se enchufa uno remoto **sin tocar dominio ni presentación** (ver [arquitectura.md](arquitectura.md) §5).

---

## 1. Base

| Área | Tecnología | Uso |
|---|---|---|
| Lenguaje | **Kotlin** (Multiplatform) | Todo el código; lógica compartida en `shared/src/commonMain`. |
| Plataforma/targets | **Android** + **iOS** (`iosArm64`, `iosSimulatorArm64`) | App multiplataforma. Entry points en `androidApp/` e `iosApp/`. |
| Build / dependencias | **Gradle (Kotlin DSL)** + **version catalog** (`libs.versions.toml`) | Toda dependencia se declara en el catálogo, nunca inline. |
| Compilador Android | **AGP** + **Compose Compiler** (plugin de Kotlin) | — |

## 2. UI

| Área | Tecnología | Uso |
|---|---|---|
| Framework UI | **Compose Multiplatform** | UI declarativa compartida en `commonMain`. |
| Sistema de diseño | **Material 3 (Compose MP)** | Base de theming; **los valores concretos salen de `../design/DESIGN.md`**, no de Material por defecto. |
| ViewModel / estado | **AndroidX Lifecycle** (`lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`) | `ViewModel` desde `commonMain`; `collectAsStateWithLifecycle`. |
| Navegación | **Navigation Compose Multiplatform** (`org.jetbrains.androidx.navigation`) | `NavHost` + rutas **type-safe** con destinos `@Serializable`. |
| Recursos | **Compose Resources** (`components-resources`) | Imágenes/strings/fuentes multiplataforma. |

## 3. Asincronía y datos

| Área | Tecnología | Uso |
|---|---|---|
| Asincronía | **kotlinx-coroutines** + **Flow** | Concurrencia estructurada; `Flow`/`StateFlow` como flujo reactivo. `Dispatchers` **inyectados**, nunca `GlobalScope`. |
| Persistencia local | **SQLDelight** (`app.cash.sqldelight`) | BD de marcas, equipos y nadadores. `.sq` → API Kotlin tipada. Drivers `android-driver` / `native-driver`; `coroutines-extensions` para exponer queries como `Flow`. |
| Preferencias / ajustes | **multiplatform-settings** (russhwolf) | Ajustes de `settings`/perfil y flags simples clave-valor. No usar para datos de dominio (esos van en SQLDelight). |
| Serialización | **kotlinx-serialization** (JSON) | Rutas type-safe de navegación, DTOs y (futuro) payloads de red. |
| Fecha/hora | **kotlinx-datetime** + `kotlin.time` | Marcas de tiempo, duraciones de nado, cálculos de fecha. |

## 4. Autenticación

> **Estado actual: LOCAL.** No hay proveedor de identidad todavía. La "sesión" es local (usuario invitado / perfil local) y el equipo no sincroniza.

| Área | Tecnología | Uso |
|---|---|---|
| Modelo de sesión (hoy) | **Kotlin propio** sobre `multiplatform-settings` + SQLDelight | Perfil local e "invitado". Sin red. |
| Abstracción para el futuro | **Interfaces de repositorio en `domain`** | `AuthRepository`/`SessionRepository` definidas ya, con implementación local. El **modo online** (email/usuario+contraseña, Google, Apple, sync de equipo) añadirá un data source remoto detrás de esas mismas interfaces. |

**Proveedor remoto aún NO decidido** (candidatos evaluados: Firebase KMP de GitLive, backend REST propio con Ktor). **No se introduce ninguno** hasta que el modo online sea una feature con su spec; cuando ocurra, se actualizan este fichero y [versiones.md](versiones.md) en el mismo cambio.

## 5. Inyección de dependencias

| Área | Tecnología | Uso |
|---|---|---|
| DI | **Koin** (BOM) | Módulos por feature + módulo `core`. `koin-compose` / `koin-compose-viewmodel` para resolver `ViewModel` en Compose; `koin-android` en `androidApp`. **DSL, sin anotaciones/KSP** (simplicidad). |

## 6. Testing

| Área | Tecnología | Uso |
|---|---|---|
| Framework | **kotlin-test** | Tests unitarios en `commonTest` (multiplataforma). |
| Coroutines | **kotlinx-coroutines-test** | `runTest`, `TestDispatcher`. |
| Flujos | **Turbine** | Aserciones sobre `Flow`/`StateFlow`. |
| DI en test | **koin-test** | Verificación de módulos y sustitución por *fakes*. |
| Dobles de prueba | **Fakes/stubs escritos a mano** en `commonTest` | Se prefieren a librerías de mocking (muchas no soportan Kotlin/Native). Las interfaces de dominio hacen esto trivial. |

## 7. Explícitamente prohibido

- **Room** como ORM (se eligió SQLDelight; no coexisten dos capas de BD).
- **Retrofit / OkHttp** u otro cliente HTTP específico de JVM: rompen multiplataforma. Si se necesita red, se propone **Ktor Client** como cambio propio.
- **Librerías de mocking dependientes de JVM** (Mockito/MockK) en `commonTest`: usar *fakes* (§6).
- **Cualquier gestor de DI distinto de Koin** (Hilt/Dagger/Kodein).
- **Otras librerías de navegación** (Voyager/Decompose): se estandarizó Navigation Compose MP.
- Cualquier dependencia declarada **fuera del version catalog** o **fuera de esta lista**.
- Valores visuales hardcodeados: salen de `../design/DESIGN.md`.

> Para añadir una tecnología: proponerla, justificar por qué el stack actual no la cubre, y actualizar **este fichero y [versiones.md](versiones.md) en el mismo cambio**.
