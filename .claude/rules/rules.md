# Reglas del Proyecto — AquaTrack

Este es el fichero **principal de reglas**. Toda regla parte de aquí. Los detalles se delegan en ficheros secundarios que **deben consultarse siempre** antes de escribir código:

| Fichero | Contenido |
|---|---|
| [arquitectura.md](arquitectura.md) | Capas Clean Architecture, regla de dependencia y estructura de paquetes |
| [stack.md](stack.md) | Tecnologías aprobadas (y cuáles NO usar) |
| [versiones.md](versiones.md) | Versión exacta de cada tecnología |

Además:
- La documentación funcional de cada pantalla/feature vive en `../docs/`.
- Todo lo relativo a UI y estética vive en `../design/` (raíz: `../design/DESIGN.md`). Ningún fichero de reglas ni de docs define diseño.
- Todo cambio se registra en `../memory/` (ver su README).

---

## 1. Reglas generales

1. **Idioma:** documentación y comentarios en **español**; código (identificadores: clases, funciones, variables, paquetes) en **inglés**.
2. **Reutilización antes que creación:** antes de crear algo, comprobar si ya existe (`core/` y otras features). No duplicar lógica. Si algo se usa en ≥2 features, sube a `core/`.
3. **Nada de UI hardcodeada:** colores, tipografía, espaciado, formas… salen de `../design/DESIGN.md` vía el `theme` de `core/ui/`.
4. **Sin dependencias fuera del stack:** nada que no esté en [stack.md](stack.md), y siempre declarado en `gradle/libs.versions.toml`. Añadir una es un cambio propio que actualiza stack.md y versiones.md.
5. **Respetar la regla de dependencia** de [arquitectura.md](arquitectura.md): `presentation → domain ← data`. Ninguna importación la viola.
6. **Multiplataforma real:** el código nuevo vive en `commonMain` salvo que requiera plataforma; en ese caso se usa `expect/actual`, no `#ifdef` ni ramas por SO.

## 2. Reglas de Kotlin

1. **Inmutabilidad por defecto:** `val` sobre `var`; `data class` para modelos; colecciones inmutables (`List`, `Map`) en las APIs públicas. El estado mutable se encapsula en el `ViewModel`.
2. **Nulabilidad explícita:** modelar la ausencia con tipos nullables o `sealed`; **prohibido `!!`**. Usar `?.`, `?:`, `requireNotNull`/`checkNotNull` con mensaje.
3. **Errores como valores, no excepciones de control de flujo:** las operaciones que pueden fallar devuelven `Result<T>` (o un `sealed` de resultado) de `core/common`; las excepciones se capturan en la frontera `data` y se traducen a errores de dominio. Nada de `try/catch` decorando lógica de presentación.
4. **Estados finitos con `sealed interface`:** `UiState`, errores de dominio y variantes de resultado se modelan con `sealed`, y se consumen con `when` **exhaustivo** (sin `else` que oculte casos nuevos).
5. **Concurrencia estructurada:**
   - **Prohibido `GlobalScope`.** Se usa el `viewModelScope` (o scopes con ciclo de vida propio).
   - **`Dispatchers` inyectados** vía `DispatcherProvider` de `core/common` (nunca `Dispatchers.IO` hardcodeado): así los tests son deterministas.
   - Trabajo pesado/I-O fuera del hilo principal; `suspend` para operaciones puntuales, `Flow` para streams.
6. **Funciones puras y pequeñas:** la lógica de negocio en casos de uso puros y testeables; sin efectos colaterales ocultos. Preferir **composición** sobre herencia.
7. **Visibilidad mínima:** `internal`/`private` por defecto; `public` solo lo que cruza el límite del módulo/feature.
8. **`expect/actual`** solo para lo estrictamente dependiente de plataforma; mantener la superficie mínima.
9. **Formato:** estilo oficial de Kotlin; sin warnings del compilador en verde. Nombres descriptivos, sin abreviaturas crípticas.

### Patrones de diseño obligatorios

| Patrón | Dónde | Para qué |
|---|---|---|
| **Repository** | interfaz en `domain/repository`, impl en `data/repository` | Aislar el origen de datos; habilita el data source remoto futuro sin tocar dominio. |
| **Use Case** (Interactor) | `domain/usecase` | Una intención de negocio por clase (`operator fun invoke(...)`); orquesta repositorios y reglas. |
| **Dependency Injection** | Koin, módulos por feature | Nunca instanciar dependencias con `new`/constructor entre capas. |
| **Mapper / Adapter** | `data/mapper` | Convertir DTO/filas SQLDelight ↔ modelo de dominio en la frontera. |
| **Factory** (`expect/actual`) | `core/database` | Crear el `SqlDriver` y `Settings` por plataforma. |
| **Observer / Reactivo** | `Flow`/`StateFlow` | Fuente única de verdad reactiva desde BD hasta UI. |
| **MVVM + UDF** | `presentation` | Estado inmutable hacia abajo, eventos hacia arriba (ver [arquitectura.md](arquitectura.md) §5). |
| **Strategy** (cuando aplique) | p. ej. cálculo de estadísticas/PB por modalidad | Variar algoritmo sin `if` gigantes. |

## 3. Reglas de UI

1. **Patrón MVVM + estado unidireccional:** cada pantalla tiene un `ViewModel` que expone **un** `StateFlow<UiState>` inmutable y recibe eventos vía funciones/`onEvent`. La UI observa con `collectAsStateWithLifecycle`.
2. **Composables "tontos" (stateless):** los componentes reciben estado y lambdas; no leen repositorios, no lanzan corrutinas de negocio, no guardan estado de dominio. El `hoisting` de estado sube al `ViewModel`.
3. **Todo valor visual viene del `theme`** de `core/ui/` (que materializa `../design/DESIGN.md`). Prohibido `Color(0xFF…)`, `dp` mágicos o tipografías inline en las pantallas.
4. **Correspondencia con `design/`:** un componente de varias páginas → `../design/common/`; propio de una página → `../design/components/`. Antes de crear UI, leer la ficha `../design/pages/design_page_<page>.md`.
5. **Estados obligatorios en cada pantalla con datos:** `Loading`, `Empty`, `Error` y `Content`. Ninguna pantalla asume "siempre hay datos".
6. **Navegación type-safe:** destinos `@Serializable` en `core/navigation`; no pasar objetos de dominio pesados por la ruta, solo identificadores.
7. **Texto de cara al usuario** vía Compose Resources (preparado para i18n), no strings literales en el Composable.

## 4. Reglas de datos y persistencia

1. **SQLDelight es la única BD** (ver [stack.md](stack.md)). El SQL vive en ficheros `.sq`; el acceso se encapsula en `data/local`, nunca se filtra a `domain`/`presentation`.
2. **Separación DTO/fila ↔ dominio:** las entidades generadas por SQLDelight y los DTOs **no cruzan** hacia `domain`; se mapean a modelos de dominio en `data/mapper`.
3. **Lecturas reactivas:** exponer queries como `Flow` (`asFlow().mapToList(...)` con `coroutines-extensions`); la BD es la **fuente única de verdad**.
4. **Preferencias/ajustes** simples (tema, flags, perfil local) van en **multiplatform-settings**, no en SQLDelight. Datos de dominio (marcas, equipos, nadadores) siempre en SQLDelight.
5. **Local-first hoy, online mañana:** toda la I/O pasa por interfaces de repositorio en `domain`. El modo online (login real + sync de equipo) se añadirá como `RemoteDataSource` detrás de esas interfaces, **sin romper** dominio ni presentación (ver [arquitectura.md](arquitectura.md) §5). No introducir clientes de red ni proveedores de auth antes de que exista esa feature con su spec.
6. **Migraciones de esquema** versionadas con SQLDelight; un cambio de esquema es un cambio propio con su registro en `../memory/`.

## 5. Reglas de proceso (SDD)

1. Desarrollo **Spec-Driven**: no se implementa nada sin spec en `../docs/` (funcional) y `../design/` (visual). Flujo en `../agents/README.md`.
2. Cada cambio genera un registro en `../memory/` (plantilla en `../memory/_plantilla.md`).
3. Commits pequeños y descriptivos; **un cambio funcional por commit**. Subidas de versión y features nunca se mezclan.

## 6. Reglas de testing

1. **El dominio se testea siempre:** casos de uso y reglas de negocio tienen test en `commonTest` (`kotlin-test`).
2. **Frameworks del stack** (ver [stack.md](stack.md) §6): `kotlinx-coroutines-test` (`runTest`, `TestDispatcher`), **Turbine** para `Flow`/`StateFlow`, `koin-test` para módulos, **fakes escritos a mano** en lugar de mocking (compatibilidad Kotlin/Native).
3. **`DispatcherProvider` inyectado** ⇒ tests deterministas sin hilos reales.
4. **Bug corregido ⇒ test que lo reproduce** primero (rojo → verde). Un fix sin test de regresión no cierra el ciclo.
5. Los `ViewModel` se testean con un `TestDispatcher` y repositorios *fake*, verificando la secuencia de `UiState` con Turbine.
