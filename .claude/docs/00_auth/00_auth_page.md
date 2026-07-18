# Página / Feature: auth (Sesión local — invitado)

> Este documento define **qué hace y cómo se comporta** la lógica de sesión al arrancar la app. **NO define diseño**. En este alcance **no hay pantalla propia** (solo lógica de arranque), por lo que **no existe ficha en `design/`**; si en el futuro se añaden pantallas `init/login/register`, tendrán su propia ficha `../../design/pages/design_page_auth.md`.
> Reglas del proyecto: [`../../rules/rules.md`](../../rules/rules.md). Autenticación en estado **LOCAL** (sin proveedor remoto): ver [`../../rules/stack.md`](../../rules/stack.md) §4 y `rules.md` §4.5.

**Ruta de flujo:** `00` · Se ejecuta **antes** que cualquier página. Garantiza una sesión local y, una vez garantizada, cede el control a `times` (`01`, home de Fase 1).

---

## 1. Objetivos

- **Garantizar una sesión local** en cada arranque de la app: la app nunca opera sin un `userId`.
- Si **no existe** sesión, **crear una sesión invitado**: genera un `userId` local estable (UUID v4) y lo **persiste**.
- Si **ya existe** sesión, **reutilizarla** sin regenerar el `userId` (operación **idempotente**).
- Tras garantizar la sesión, **entrar directamente a la página `times`** (Fase 1). En este alcance **no hay pantalla de login ni de registro**.
- Exponer el `userId` como **identificador único** que consumen todas las demás páginas (`times`, `stats`, `timer`, `team`, `profile`/`settings`).

### Terminología

- **Sesión local:** información mínima que identifica al usuario en el dispositivo (`userId`, si es invitado, y su `teamId` si lo tuviera). Vive en almacenamiento clave-valor, no en la BD de dominio.
- **Sesión invitado:** sesión local sin cuenta real (`isGuest = true`). Es el único tipo de sesión que existe hoy (modo "papel y boli", ver [`../../rules/stack.md`](../../rules/stack.md) §4).
- **Sesión efímera:** sesión creada solo en memoria cuando la persistencia falla; no sobrevive al reinicio. Es un mecanismo de degradación, no un estado deseable.

---

## 2. Flujo

```mermaid
flowchart TD
    A[Arranque de la app] --> B[GetOrCreateGuestSession]
    B --> C{¿Existe sesión persistida?}
    C -->|Sí| D[Reutilizar sesión existente\nmismo userId]
    C -->|No| E[Generar userId UUID v4]
    E --> F[Persistir userId + isGuest=true]
    F -->|OK| G[Sesión invitado creada]
    F -->|Fallo al escribir settings| H[Sesión efímera en memoria\n+ error de dominio reportado]
    C -->|Fallo al leer settings| H
    D --> I[Sesión garantizada]
    G --> I
    H --> I
    I --> J[Navegar a times 01]
```

---

## 3. Modelos / estado de datos

Expresados en Kotlin (stack del proyecto; ver [`../../rules/stack.md`](../../rules/stack.md)). Ubicación de capa según [`../../rules/arquitectura.md`](../../rules/arquitectura.md): modelo e interfaces en `feature/auth/domain`.

```kotlin
/**
 * Sesión local del usuario. Fuente del identificador que consumen
 * todas las páginas (times / stats / timer / team / profile).
 */
data class Session(
    val userId: String,        // UUID v4 local, no vacío y estable entre reinicios
    val isGuest: Boolean,      // hoy siempre true (no hay cuentas reales)
    val teamId: String? = null // hoy siempre null para invitado; lo gestiona la feature team
)
```

- **`userId`**: identificador único, generado de forma **multiplataforma** como UUID v4 (comportamiento, no implementación concreta). Es la clave con la que las demás features leen/escriben datos de dominio (marcas, etc.).
- **`isGuest`**: en este alcance siempre `true`. El valor `false` queda reservado para la feature online futura.
- **`teamId`**: siempre `null` en modo invitado. La asignación y las reglas de acceso al equipo **no** se deciden aquí; pertenecen a la spec de `team` (ver §7, Nota de conciliación).

---

## 4. Contratos de dominio

> Se **describen**, no se implementan. La implementación (capa `data`) usa **multiplatform-settings** para persistir; el cableado interfaz→implementación lo hace Koin (ver [`../../rules/arquitectura.md`](../../rules/arquitectura.md) §4).

### 4.1. Interfaz de repositorio (`domain/repository`)

```kotlin
interface SessionRepository {
    /** Observa la sesión local; emite null si aún no hay ninguna. */
    fun observeSession(): Flow<Session?>

    /**
     * Devuelve la sesión existente o crea una invitado si no la hay.
     * Idempotente: si ya hay userId persistido, NO genera otro.
     */
    suspend fun getOrCreateGuest(): Session
}
```

### 4.2. Caso de uso (`domain/usecase`)

```kotlin
/**
 * Garantiza una sesión local al arrancar.
 * Idempotente: reutiliza el userId ya persistido; solo genera uno nuevo
 * en el primer arranque (o cuando no hay sesión previa).
 */
class GetOrCreateGuestSession(
    private val sessionRepository: SessionRepository
) {
    suspend operator fun invoke(): Session = sessionRepository.getOrCreateGuest()
}
```

### 4.3. Persistencia (capa `data`)

- La sesión se guarda con **multiplatform-settings** (clave-valor): `userId` y flags simples (`isGuest`). **NO** en SQLDelight — los datos de dominio (marcas, equipos, nadadores) van en SQLDelight; la sesión es identidad clave-valor (ver [`../../rules/rules.md`](../../rules/rules.md) §4.4).
- La **generación del `userId`** (UUID v4) es específica de plataforma en su fuente de aleatoriedad; se resuelve con `expect/actual` o utilidad multiplataforma en `core`. Descrito como **comportamiento**: "producir un identificador único, estable y persistente".

---

## 5. Lógica y validaciones

- **Idempotencia:** `getOrCreateGuest()` solo genera un `userId` cuando no hay ninguno persistido. En arranques posteriores devuelve exactamente el mismo `userId`.
- **`userId` válido:** no vacío, formato UUID v4, estable entre reinicios del proceso y del dispositivo.
- **Invariantes de la sesión invitado:** `isGuest == true` y `teamId == null`.
- **Sin red ni credenciales:** este flujo no contacta con ningún servicio remoto, no maneja tokens ni contraseñas. Toda la operación es local.
- **Frontera de errores:** las excepciones de lectura/escritura de settings se capturan en la capa `data` y se traducen a un **error de dominio** (`Result` de `core/common`); nunca se propagan como excepción de control de flujo ni provocan un crash (ver [`../../rules/rules.md`](../../rules/rules.md) §2.3).

---

## 6. Estados no felices

| Estado | Condición | Comportamiento |
|---|---|---|
| **Primer arranque** | No hay sesión persistida | Se genera un `userId` (UUID v4), se marca `isGuest = true`, `teamId = null`, y se **persiste**. Se navega a `times`. |
| **Arranques posteriores** | Ya hay sesión persistida | Se **reutiliza** la misma sesión y el mismo `userId`; no se genera otro. Se navega a `times`. |
| **Fallo al leer settings** | La lectura de la sesión falla | Se degrada a **sesión efímera** (en memoria) con un `userId` recién generado, se **reporta un error de dominio**, y la app continúa hacia `times` sin crashear. La sesión efímera no sobrevive al reinicio. |
| **Fallo al escribir settings** | El `userId` generado no puede persistirse | Se mantiene la sesión **efímera** en memoria para esta ejecución, se **reporta el error de dominio**; en el siguiente arranque se reintentará crear/persistir. Sin crash. |

> No aplican estados "vacío" de UI ni "offline" en el sentido de red: no hay pantalla propia ni llamadas remotas en este alcance.

---

## 7. Criterios de aceptación (verificables)

1. **Primer arranque** (almacenamiento sin sesión previa) crea una `Session` con `userId` **no vacío** (UUID v4), `isGuest == true` y `teamId == null`, y la **persiste**.
2. **Segundo arranque** (y sucesivos) devuelve **el mismo `userId`** que el primero; **no** genera uno nuevo (idempotencia de `getOrCreateGuest()`).
3. El `userId` es **persistente entre reinicios** del proceso y del dispositivo.
4. Tras garantizar la sesión, la app **navega directamente a `times`** (no se muestra login ni registro).
5. La sesión se persiste vía **multiplatform-settings**, **no** en SQLDelight.
6. Si la lectura/escritura de settings **falla**, la app **no crashea**: opera con una **sesión efímera** y se **reporta un error de dominio**.
7. `observeSession()` emite la `Session` vigente (y `null` mientras no exista ninguna) como `Flow`.
8. El `userId` expuesto es el **mismo identificador** que consumen `times`, `stats`, `timer`, `team` y `profile` para leer/escribir sus datos.
9. Ningún valor visual se fija en esta spec (no hay UI en este alcance).

---

## 8. Alcance diferido (FUERA de esta spec)

Lo siguiente **no** forma parte de `00_auth` y se difiere a una **feature online futura**, que tendrá su propia spec y actualizará [`../../rules/stack.md`](../../rules/stack.md) §4 y `versiones.md` en el mismo cambio (ver `rules.md` §4.5):

- **Login** con email/usuario + contraseña, **Google** y **Apple**.
- **Registro real** de cuenta.
- **Red / sincronización** de equipo y datos.
- **Tokens** de sesión, refresh, expiración.
- **Logout** que destruye credenciales remotas (el logout con tokens que menciona `05_profile_settings` §1/§6 pertenece a esa feature futura, no a la sesión invitado local).
- **Conversión de invitado a cuenta real** (migración de datos locales) — mencionada en `05_profile_settings` §6.
- **`keepLoggedIn`**: **no aplica** al invitado local. La sesión invitado **siempre persiste** hasta que exista un logout real (feature online futura). El ajuste `keepLoggedIn` de `05_profile_settings` §5.3 se materializará junto con la autenticación real.

---

## 9. Notas de conciliación (pendientes que auth NO decide)

1. **Numeración `01_init` inexistente:** la spec de `team` ([`../04_team/04_team_page.md`](../04_team/04_team_page.md)) referencia `01_init_page.md`, que **no existe**. La pantalla `init/login/register` completa es **trabajo futuro**. Por ahora, `00_auth` cubre **solo la sesión local**; no se inventa aquí ninguna pantalla de login.
2. **Acceso del invitado a `team` (a resolver en Fase 5, no aquí):** existe una posible contradicción interna en la spec de `team` — §1 dice que "el modo invitado no tiene acceso a esta pantalla", mientras que §3 muestra la vista **Unirse/Crear** justamente cuando `teamId == null` (el caso del invitado). **`00_auth` no decide esto**: solo aporta la sesión (`userId`, `isGuest`, `teamId == null`). Las reglas de qué ve un invitado en `team` pertenecen a la spec de `team` y quedan anotadas como **pendiente a resolver en Fase 5**.
