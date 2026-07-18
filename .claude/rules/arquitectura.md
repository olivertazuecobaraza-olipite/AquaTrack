# Arquitectura — AquaTrack

Fichero secundario de [rules.md](rules.md). Define cómo se organiza el código y **qué puede depender de qué**. Obligatorio antes de decidir dónde va cualquier fichero.

**Patrón:** Clean Architecture en 3 capas (`domain` / `data` / `presentation`), organizada **feature-first**: cada feature es una rebanada vertical con sus 3 capas dentro. Un módulo `core` transversal aloja lo compartido. En presentación se aplica **MVVM con estado unidireccional (UDF)**.

---

## 1. Capas

| Capa | Responsabilidad | Depende de | Prohibido |
|---|---|---|---|
| **domain** | Modelos de negocio, **interfaces** de repositorio, casos de uso (`UseCase`), reglas y validaciones puras. | Nada de framework. Solo Kotlin, `kotlinx-coroutines` (para `Flow`) y `kotlinx-datetime`. | Conocer SQLDelight, Compose, Koin, Android/iOS, DTOs o navegación. |
| **data** | **Implementaciones** de los repositorios de `domain`, fuentes de datos (local SQLDelight, remota futura), DTOs y **mappers** DTO↔modelo. | `domain`. | Conocer `presentation`. Exponer tipos de SQLDelight/DTO hacia fuera (se mapean a modelos de dominio). |
| **presentation** | `ViewModel`, `UiState`/`UiEvent`, pantallas y componentes Compose, navegación. | `domain` (usa casos de uso). | Tocar `data` directamente, contener lógica de negocio, o hardcodear valores visuales (van de `../design/DESIGN.md`). |
| **core** (transversal) | Utilidades comunes: `Result`/error handling, `DispatcherProvider`, base de `ViewModel`, theme (materializa `DESIGN.md`), host de navegación, agregación de módulos Koin, factories `expect/actual`. | Solo de sí mismo y stdlib/coroutines. | Contener lógica de una feature concreta. |

## 2. Regla de dependencia

Las dependencias apuntan **siempre hacia dentro**, hacia `domain`:

```
presentation  ──►  domain  ◄──  data
                     ▲
                   (core: transversal, sin lógica de feature)
```

- `presentation` **nunca** accede a `data`; habla con `domain` (casos de uso e interfaces).
- `data` implementa interfaces declaradas en `domain` (**inversión de dependencias**); `domain` no sabe que existe SQLDelight.
- El cableado interfaz→implementación lo hace **Koin** en la capa de composición, no un `new`/constructor directo entre capas.
- **Regla que habilita el modo online futuro:** como `presentation` y `domain` solo conocen interfaces, añadir un `RemoteDataSource` + sync detrás de un repositorio **no cambia esas capas** (ver §5). Esto es el motivo de la arquitectura, no un adorno.

## 3. Estructura de módulos y paquetes

Raíz del código compartido: `shared/src/commonMain/kotlin/com/olipite/aquatrack/`.
Paquete base: **`com.olipite.aquatrack`** (coherente con `namespace` del módulo `shared`).

```
shared/src/
├── commonMain/kotlin/com/olipite/aquatrack/
│   ├── core/
│   │   ├── common/            # Result, errores de dominio, DispatcherProvider, extensiones
│   │   ├── database/          # expect DriverFactory, config SQLDelight común, adapters
│   │   ├── di/                # appModule() que agrega los módulos de todas las features
│   │   ├── navigation/        # rutas @Serializable, NavHost raíz, AquaTrackNavGraph
│   │   └── ui/                # theme/ (colores, tipografía, spacing desde DESIGN.md),
│   │                          #   componentes base reutilizables (../design/common)
│   │
│   └── feature/
│       ├── times/             # página my_times (docs/01_my_times)
│       │   ├── domain/        # model/ · repository/ (interfaces) · usecase/
│       │   ├── data/          # repository/ (impl) · local/ (SQLDelight) · dto/ · mapper/
│       │   └── presentation/  # TimesViewModel · TimesUiState · TimesScreen · components/
│       ├── stats/             # my_stats (docs/02_my_stats)
│       ├── timer/             # timer  (docs/03_timer): PB y promedio de la modalidad
│       ├── team/              # team   (docs/04_team): equipo, nadadores y sus marcas (local)
│       ├── profile/           # profile + settings (docs/05_profile_settings)
│       └── auth/              # init · login · register (sesión local por ahora)
│
├── androidMain/kotlin/com/olipite/aquatrack/
│   └── ...                    # actual DriverFactory (AndroidSqliteDriver), Settings, DI Android
│
└── iosMain/kotlin/com/olipite/aquatrack/
    └── ...                    # actual DriverFactory (NativeSqliteDriver), Settings iOS
```

- **Ficheros `.sq` de SQLDelight:** en `shared/src/commonMain/sqldelight/com/olipite/aquatrack/<feature>/` (fuera de `kotlin/`, es su source set propio).
- Lo **específico de plataforma** se resuelve con **`expect/actual`** (driver de BD, `Settings`, particularidades iOS/Android), declarado en `commonMain` e implementado en `androidMain`/`iosMain`.
- **Regla de oro de ubicación:** ¿es de una sola página? → `feature/<page>/`. ¿lo usan varias? → `core/`. ¿es dominio puro? → `feature/<page>/domain/`. Si dudas, abre la spec de la página en `../docs/`.

## 4. Inyección de dependencias

- Herramienta: **Koin** (ver [stack.md](stack.md)). Prohibido instanciar dependencias a mano fuera de los módulos Koin.
- **Un módulo Koin por feature** (`timesModule`, `teamModule`, …) declarado en su capa `data`/`presentation`, más `coreModule` (BD, dispatchers, settings).
- `core/di/appModule()` **agrega** todos los módulos; el entry point (`androidApp`, `iosApp`) arranca Koin con esa lista.
- Convenciones: repositorios e implementaciones como `single`; casos de uso como `factory`; `ViewModel` con `viewModelOf`/`viewModel` de `koin-compose-viewmodel`.
- En cada módulo, la interfaz de `domain` se **liga** a su implementación de `data` (`single<TimesRepository> { TimesRepositoryImpl(get()) }`).

## 5. Flujo de datos

Estado unidireccional (UDF): **el estado baja, los eventos suben.**

```
Usuario → (UiEvent) → ViewModel → UseCase → Repository (interface)
                                                   │
                                          Repository Impl (data)
                                                   │
                                    LocalDataSource (SQLDelight)  ── [futuro: RemoteDataSource + sync]
                                                   │
                                        Flow<Modelo de dominio>
                                                   ▼
             ViewModel actualiza  StateFlow<UiState>  → Compose recompone
```

1. La pantalla emite un `UiEvent` (p. ej. `GuardarMarca`) al `ViewModel`.
2. El `ViewModel` invoca un **caso de uso** de `domain` (nunca un repositorio directamente si hay lógica; casos de uso finos pueden delegar).
3. El caso de uso opera sobre una **interfaz** de repositorio; la implementación en `data` lee/escribe en SQLDelight y **mapea** a modelos de dominio.
4. Las lecturas se exponen como **`Flow`** (SQLDelight + `coroutines-extensions`), fuente única de verdad; el `ViewModel` las transforma en `StateFlow<UiState>`.
5. Compose observa el `UiState` con `collectAsStateWithLifecycle` y **recompone**. Los `Composable` no contienen lógica de negocio ni disparan I/O directamente.

> **Punto de extensión online:** en el paso 3, añadir un `RemoteDataSource` y una estrategia de sincronización dentro del **Repository Impl** no altera pasos 1–2 ni 4–5. Ahí encaja el login real y el equipo sincronizado del futuro.
