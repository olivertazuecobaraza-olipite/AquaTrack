# Especificación Funcional: Profile / Settings Page (AquaTrack)

Este documento define la lógica de la pantalla **Profile / Settings** (Perfil y Ajustes) de **AquaTrack**: visualización y edición de los datos del nadador, tarjetas de información (licencia, equipo), objetivos, resumen de historial, ajustes agrupados (notificaciones, privacidad, configuración deportiva) y cierre de sesión.

> **Diseño y UI:** este documento NO define aspecto visual. Todo lo relativo a componentes, colores y estética de esta pantalla está en [`design/pages/design_page_profile_settings.md`](../../design/pages/design_page_profile_settings.md), que a su vez sigue el sistema de diseño de [`design/DESIGN.md`](../../design/DESIGN.md).
>
> **Stack y arquitectura:** el código sigue las reglas de [`rules/rules.md`](../../rules/rules.md) (KMP + Compose Multiplatform, Clean Architecture).

---

## 1. Objetivos de la Página

1. **Visualización de Datos Personales:** avatar, nombre completo, rol (p. ej. *Nadador*), número de licencia y equipo.
2. **Edición de Perfil:**
   * **Editar datos** (nombre completo y username) mediante el modo edición.
   * **Subida de Avatar (toque):** abrir el selector de imágenes del sistema.
   * **Previsualización de Avatar (pulsación larga):** mostrar la imagen ampliada en un modal.
3. **Objetivos del nadador:** lista de marcas objetivo (modalidad → tiempo objetivo), de solo lectura en esta pantalla.
4. **Resumen de historial rápido:** métricas agregadas del usuario (sesiones registradas, mejor marca, estilos practicados).
5. **Gestión de Ajustes en secciones desplegables:** Objetivos, Notificaciones, Privacidad y Configuración Deportiva, plegables para optimizar el espacio vertical.
6. **Cierre de Sesión Seguro:** destrucción de los tokens de sesión locales y navegación a la pantalla de bienvenida (`Welcome`/`init`), limpiando el back stack.

> **Nota de alcance (imagen vs. referencia):** el prototipo visual muestra un subconjunto (licencia, equipo, historial rápido, tres notificaciones y dos ajustes de privacidad como interruptores, botón *Editar perfil*). La referencia funcional aporta el resto (avatar con gestos, edición inline, matriz completa de ajustes, conversión de invitado). Esta spec es la **unión** de ambos; las divergencias concretas se marcan como **decisiones pendientes** en §7.

---

## 2. Datos mostrados (solo lectura salvo edición)

| Dato | Origen | Editable aquí |
|---|---|---|
| Avatar | `UserProfile.avatarUrl` | Sí (toque → galería) |
| Nombre completo | `UserProfile.fullName` | Sí (modo edición) |
| Username | `UserProfile.username` | Sí (modo edición) |
| Rol | `UserProfile.role` (`SWIMMER`, `COACH`, `OWNER`…) | No |
| Número de licencia | `UserProfile.licenseNumber` (p. ej. `ESP-44921-N`) | No (dato federativo) |
| Equipo | `UserProfile.teamName` (p. ej. `Delfines FC`) | No (se gestiona desde `team`) |

- Si un dato opcional no existe (licencia, equipo, avatar), se muestra su **estado vacío** (ver §6), nunca un valor inventado.

---

## 3. Lógica de Interacciones de la Foto de Perfil

En Compose, la distinción entre "toque" (abrir galería) y "pulsación larga" (preview ampliada) NO se implementa con temporizadores manuales: se usa el soporte nativo de gestos.

```kotlin
Box(
    modifier = Modifier.combinedClickable(
        onClick = { onPickImage() },      // toque corto -> selector de imágenes
        onLongClick = { onShowPreview() } // pulsación larga -> modal de previsualización
    )
) { /* avatar */ }
```

```mermaid
stateDiagram-v2
    [*] --> Idle

    Idle --> Toque : onClick
    Toque --> AbrirGaleria : lanzar selector de imágenes

    Idle --> PulsacionLarga : onLongClick
    PulsacionLarga --> AbrirPreviewModal : mostrar diálogo ampliado

    AbrirPreviewModal --> Idle : Toque fuera / Cerrar
    AbrirGaleria --> Idle : Imagen elegida o cancelado
```

### 3.1. Selector de imágenes (expect/actual)

El acceso a la galería es específico de plataforma; se abstrae con `expect`/`actual` (o la librería de image-picker aprobada en [`rules/stack.md`](../../rules/stack.md) si se añade una):

```kotlin
// commonMain
expect class ImagePicker {
    suspend fun pickImage(): ByteArray? // null si el usuario cancela
}
```

Al elegir una imagen se sube/actualiza mediante `UpdateAvatarUseCase` y la UI muestra la nueva imagen. Si la subida falla, se conserva el avatar previo y se avisa del error (ver §6).

---

## 4. Modo edición de perfil

- Se entra en modo edición desde el botón **"Editar perfil"** (o, alternativamente, tocando el nombre — ver decisión §7).
- En modo edición, `fullName` y `username` pasan a ser campos de texto editables (`editName`, `editUsername`), precargados con los valores actuales.
- **Guardar** invoca `UpdateProfileUseCase`; mientras dura, `isSaving = true` (controles bloqueados). Al terminar con éxito, se sale de edición y se refleja el nuevo valor.
- **Cancelar** descarta los cambios y restaura los valores originales.
- **Validaciones:**
  * `fullName`: no vacío, longitud 2–60.
  * `username`: no vacío, 3–20 caracteres, único (validación remota; error si ya existe).

---

## 5. Matriz de Ajustes y Preferencias

Todos los ajustes se persisten con **multiplatform-settings** y se exponen mediante un `SettingsRepository` de dominio. Se agrupan en secciones desplegables (acordeón); *Mis Objetivos* abierta por defecto.

### 5.1. Objetivos (solo lectura)
Lista de objetivos del nadador (`stroke`, `distance`, `targetTime`), p. ej. `100m Libre → 1:02.00`. Se muestran ordenados; su gestión (alta/baja/edición) queda fuera de esta pantalla (decisión §7).

### 5.2. Notificaciones (interruptores `Boolean`)
* **Recordatorio de entrenamiento (`notifyTrainingReminder`).**
* **Nuevos récords del equipo (`notifyTeamRecord`):** avisa cuando un miembro del equipo establece un nuevo récord.
* **Mensajes del entrenador (`notifyCoachMessages`).**

### 5.3. Privacidad
* **Mostrar mis tiempos al equipo (`showTimesMode`):** nivel de visibilidad de las marcas.

```kotlin
enum class ShowTimesMode {
    PUBLIC,     // Visible para todos los usuarios
    TEAM_ONLY,  // Visible solo para miembros del mismo equipo y entrenadores
    PRIVATE     // Visible solo para el usuario y los Coach/Owner de su equipo
}
```

* **Aparecer en el ranking del equipo (`appearInRanking`):** switch `Boolean` (requerido para figurar en la clasificación del equipo).
* **Mantener sesión iniciada (`keepLoggedIn`):** switch `Boolean` (persistencia a largo plazo vs. solo proceso).

### 5.4. Configuración Deportiva
* **Tamaño de Piscina (`poolSize`):** selector entre `25` (piscina corta) y `50` (piscina olímpica) metros.
* **Filtro Favorito (`defaultStroke`, `defaultDistance`):** modalidad por defecto (p. ej. `Libre` / `100`) que precarga el cronómetro, Mis Tiempos y Estadísticas.

---

## 6. Estado de la Pantalla

```kotlin
enum class ProfileSection { OBJECTIVES, NOTIFICATIONS, PRIVACY, SPORTS }

data class ProfileUiState(
    val user: UserProfile? = null,
    val quickHistory: QuickHistory? = null, // sesiones, mejor marca, nº de estilos
    val isEditing: Boolean = false,
    val editName: String = "",
    val editUsername: String = "",
    val showAvatarPreview: Boolean = false,
    val openSections: Set<ProfileSection> = setOf(ProfileSection.OBJECTIVES),
    val settings: UserSettings = UserSettings(),
    val isSaving: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class QuickHistory(
    val sessions: Int,      // p. ej. 18 "Sesiones"
    val bestTime: String?,  // p. ej. "27.60s" "Mejor"
    val strokes: Int        // p. ej. 5 "Estilos"
)
```

* `toggleSection(section)` añade/quita la sección del set `openSections`.
* Guardar la edición invoca `UpdateProfileUseCase`; cancelar restaura los valores originales.
* Cambiar cualquier ajuste persiste inmediatamente vía `SettingsRepository` (optimista; si falla, revierte el control y muestra error).
* `logout()` limpia tokens y estado, y navega a `Welcome`/`init` eliminando el back stack.

### Estados no felices
- **Cargando:** al entrar, mientras se resuelve `user`/`quickHistory` (`isLoading`), la UI muestra skeletons; no se permite editar.
- **Error de red al guardar perfil/ajuste:** `errorMessage` visible, el valor se revierte al previo, la acción es reintentable.
- **Sin avatar / sin licencia / sin equipo:** cada dato ausente muestra su placeholder (avatar por defecto, "Sin licencia", "Sin equipo").
- **Sin objetivos:** la sección Objetivos muestra estado vacío (ver [`design_page_profile_settings.md`](../../design/pages/design_page_profile_settings.md)).
- **Modo invitado:** esta pantalla ofrece la conversión de cuenta (registro con migración de `guest_sessions`, ver `init`/`register`); ciertos datos federativos (licencia, equipo) pueden no existir hasta convertir la cuenta.

---

## 7. Decisiones pendientes (imagen ↔ referencia) — resueltas 2026-07-08

1. **Entrada a edición (resuelto):** solo el botón **"Editar perfil"**. No se añade edición inline al tocar el nombre (mantiene un único punto de entrada explícito, coherente con el prototipo).
2. **`showTimesMode` control (resuelto):** se mantiene el **selector de 3 niveles** (`ShowTimesMode` enum: `PUBLIC`/`TEAM_ONLY`/`PRIVATE`), no se degrada a `Boolean`. Es el modelo canónico y el que usará `team` en Fase 5 para las reglas de acceso a marcas.
3. **Gestión de objetivos (resuelto):** no existe ninguna página para crear/editar objetivos en el índice del proyecto (`CLAUDE.md`) ni está prevista en las fases planificadas. Por tanto, en este alcance la sección Objetivos **siempre muestra su estado vacío** (`common_estado_vacio`): es honesto con lo que la app puede producir hoy. El `GoalsRepository`/modelo queda definido para cuando exista esa feature, pero no hay ningún flujo de alta.
4. **`keepLoggedIn` / Configuración Deportiva (resuelto):** se implementan siguiendo el patrón `comp_fila_ajuste` dentro de sus secciones (Privacidad y Configuración Deportiva respectivamente), tal como ya reflejaba `design_page_profile_settings.md` §2.

### Decisiones adicionales de alcance (resueltas 2026-07-08, motivadas por Fase 0 — solo sesión invitado local, sin backend)

5. **"Cerrar sesión" y "Convertir cuenta" (spec §1.6, §6 modo invitado):** ninguno de los dos tiene soporte real todavía (`docs/00_auth` §8: logout con tokens y conversión de invitado son de la futura feature online). En esta fase ambos botones se muestran pero **deshabilitados**, con una nota "Disponible próximamente". **No se toca la sesión invitado**: debe seguir persistiendo entre arranques según `docs/00_auth`, así que no se implementa ningún logout que la destruya.
6. **Selector de avatar (spec §3):** el gesto toque/pulsación larga se implementa (abre un marcador de "seleccionar foto" / el modal de previsualización), pero **sin integración real con la galería nativa** todavía. El `expect class ImagePicker` de la spec queda diferido a una fase de pulido posterior; hoy `onPickImage()` es un placeholder que no accede a archivos del dispositivo.
7. **Unicidad de `username` (spec §4):** la spec pide validación remota de unicidad. Sin backend, con un único usuario local por dispositivo, la unicidad es **trivialmente cierta** (no hay con quién colisionar); en esta fase solo se validan longitud/formato (2–60 `fullName`, 3–20 `username`), sin llamada remota. Se documenta como decisión de alcance, no como pendiente.

---

## 8. Diseño de Interfaz

Ver [`design/pages/design_page_profile_settings.md`](../../design/pages/design_page_profile_settings.md). Requisitos funcionales que condicionan el diseño:

1. **Tarjeta de perfil:** avatar interactivo (toque/pulsación larga), nombre con acción de edición, rol visible como badge.
2. **Tarjetas de dato:** número de licencia y equipo como campos de solo lectura destacados.
3. **Objetivos:** lista modalidad → tiempo objetivo, separadores entre filas.
4. **Historial rápido:** tres métricas en una tarjeta (sesiones, mejor marca, estilos).
5. **Secciones desplegables:** Objetivos (abierta por defecto), Notificaciones, Privacidad, Configuración Deportiva.
6. **Controles de ajuste:** interruptores y selectores según la matriz de la sección 5.
7. **Modal de previsualización:** imagen del avatar ampliada, se cierra tocando fuera.
8. **Botón "Editar perfil"** (acción primaria) y **"Cerrar sesión"** claramente diferenciado como acción destructiva, al final de la página.

---

## 9. Criterios de aceptación (verificables)

1. Al abrir la pantalla con sesión válida se muestran avatar, nombre, rol, licencia y equipo del usuario; los datos ausentes muestran su placeholder, nunca un valor falso.
2. Un **toque** en el avatar abre el selector de imágenes; una **pulsación larga** abre el modal de previsualización; tocar fuera del modal lo cierra.
3. Pulsar **"Editar perfil"** convierte nombre y username en campos editables precargados; **Guardar** persiste y sale de edición; **Cancelar** restaura los valores originales.
4. Guardar con `username` ya existente muestra error de validación y no persiste.
5. Cada sección desplegable se pliega/despliega de forma independiente; **Objetivos** aparece desplegada al entrar.
6. Cambiar un interruptor/selector de ajuste persiste el valor; si la persistencia falla, el control vuelve a su valor previo y se muestra error.
7. El **historial rápido** muestra sesiones, mejor marca y número de estilos; si no hay datos, cada métrica muestra "—".
8. Pulsar **"Cerrar sesión"** destruye los tokens locales y navega a `Welcome`/`init` sin dejar la pantalla en el back stack.
9. En **modo invitado** se ofrece la conversión de cuenta y no se muestran datos federativos inexistentes.
