# AquaTrack — Índice maestro

> **Este fichero es un índice dinámico, no documentación.** No describe el proyecto en detalle: te dice **qué fichero abrir según lo que vayas a hacer**. Antes de tocar nada, localiza la fila que corresponde a tu tarea y **lee primero el fichero referenciado**. La verdad de cada tema vive en su fichero, no aquí.

---

## 1. Qué es AquaTrack

App multiplataforma para **gestionar tiempos de natación**. Registra **marcas sueltas** (p. ej. `100 m libres`), **no entrenamientos completos**: la unidad de dato es una marca de una modalidad (estilo + distancia), no una sesión.

**Páginas (features):**

| Página | Función (resumen — detalle en `docs/`) |
|---|---|
| `times` (my_times) | Listado de tiempos registrados, filtrable por modalidad. |
| `stats` (my_stats) | Estadísticas y evolución de las marcas. |
| `timer` | Cronómetro para tomar tiempos; muestra mejor marca (Personal Best) y promedio de la modalidad filtrada. |
| `team` | Equipo: miembros y sus marcas. |
| `profile` / `settings` | Perfil del usuario y ajustes de la app. |

**Autenticación:** registro y **modo invitado**. Métodos de acceso: email/usuario + contraseña, Google, Apple e invitado. Pantallas de arranque asociadas: `init`, `login`, `register`.

**Stack (resumen):** Kotlin Multiplatform (Android + iOS) con Compose Multiplatform. Código compartido en `shared/src/commonMain`. La verdad del stack y las versiones está en `rules/` (ver más abajo).

---

## 2. Índice dinámico — según lo que vayas a hacer

> Todas las rutas cuelgan de `.claude/`.

### 🧭 Antes de CUALQUIER cambio
| Vas a… | Lee |
|---|---|
| Empezar cualquier tarea de código | [`.claude/rules/rules.md`](.claude/rules/rules.md) — reglas principales (enlaza a los secundarios). |
| Seguir el proceso de trabajo (SDD) | [`.claude/agents/README.md`](.claude/agents/README.md) — flujo Especificar→Planificar→Implementar→Revisar→Registrar. |
| Ver qué se hizo antes / errores ya resueltos | [`.claude/memory/`](.claude/memory/) — registros por cambio (leer los últimos antes de empezar). |

### 🏛️ Arquitectura, stack y reglas de código
| Vas a… | Lee |
|---|---|
| Decidir dónde va un fichero / respetar capas y dependencias | [`.claude/rules/arquitectura.md`](.claude/rules/arquitectura.md) |
| Elegir/usar una tecnología o librería | [`.claude/rules/stack.md`](.claude/rules/stack.md) — solo lo aprobado aquí se usa. |
| Confirmar la versión exacta de algo | [`.claude/rules/versiones.md`](.claude/rules/versiones.md) |
| Aplicar buenas prácticas, patrones, convenciones de código | [`.claude/rules/rules.md`](.claude/rules/rules.md) |

### 🎨 UI / Frontend / estética
| Vas a… | Lee |
|---|---|
| Cualquier cosa visual (colores, tipografía, espaciado, estilo doodle) | [`.claude/design/DESIGN.md`](.claude/design/DESIGN.md) — sistema de diseño. **Ningún valor visual se hardcodea; sale de aquí.** |
| Diseñar/tocar la UI de una página concreta | [`.claude/design/pages/`](.claude/design/pages/) → `design_page_<page>.md` |
| Tocar un componente usado en **varias** páginas | [`.claude/design/common/`](.claude/design/common/) → `common_<nombre>.md` |
| Tocar un componente propio de **una** página | [`.claude/design/components/`](.claude/design/components/) → `comp_<nombre>.md` |
| Construir UI con calidad de diseño (crear componentes/pantallas) | Skill **`frontend-design`** → [`.claude/skills/frontend-design/SKILL.md`](.claude/skills/frontend-design/SKILL.md) **+** el `DESIGN.md` y la ficha de la página. |

### 📋 Comportamiento / lógica de una página
| Vas a… | Lee |
|---|---|
| Saber **qué hace** una página (flujo, datos, validaciones, criterios de aceptación) | [`.claude/docs/`](.claude/docs/) → `<nn>_<page>/<nn>_<page>_page.md` |
| Entender la convención de las specs | [`.claude/docs/README.md`](.claude/docs/README.md) |

> **Separación sagrada:** `docs/` = **qué** hace y cómo se comporta · `design/` = **cómo se ve**. Nunca mezclar.

### 🤖 Skills — cuándo usar cada una
| Cuando la tarea es… | Skill | Se combina con |
|---|---|---|
| Frontend / UI: crear o rediseñar componentes y pantallas | **`frontend-design`** ([SKILL](.claude/skills/frontend-design/SKILL.md)) | Siempre junto a `design/DESIGN.md` + la ficha `design/pages/design_page_<page>.md`. |
| Arrancar el sistema, dirigir una feature/bug por el ciclo SDD, o exportar/adaptar `.claude` a otro stack | **`olipite-sdd`** ([SKILL](.claude/skills/olipite-sdd/SKILL.md)) | Adopta el rol `sdd-orchestrator` y delega en los subagentes de `agents/`. |
| Consultar documentación de una librería/framework/API | **`context7`** (MCP) | Antes de escribir código que use una librería del `stack`. |

> El índice de skills es **combinable**: p. ej. "rediseñar la página `timer`" usa `olipite-sdd` (dirige el ciclo) **+** `frontend-design` (implementa la UI) **+** `context7` (API de Compose si hace falta).

### 📝 Al cerrar un cambio
| Vas a… | Lee / haz |
|---|---|
| Registrar lo hecho (obligatorio, cierra el ciclo) | [`.claude/memory/README.md`](.claude/memory/README.md) + plantilla [`.claude/memory/_plantilla.md`](.claude/memory/_plantilla.md) |

---

## 3. Mapa de carpetas de referencia

```
.claude/
├── rules/        Reglas: rules.md (principal) → arquitectura.md · stack.md · versiones.md
├── design/       DESIGN.md (sistema) + pages/ · common/ · components/
├── docs/         Specs funcionales, una por página (qué hace cada page)
├── skills/       frontend-design · olipite-sdd
├── agents/       Harness SDD (orchestrator + spec/planner/implementer/ui/reviewer/memory)
└── memory/       Registro de cada cambio (histórico técnico)

shared/src/commonMain/kotlin   Código compartido (KMP + Compose Multiplatform)
androidApp/                     Entry point Android
iosApp/                         Entry point iOS (Xcode)
```

**Regla de oro del índice:** si dudas de dónde está la verdad de algo, **no la inventes aquí** — abre el fichero de la fila correspondiente. Este `CLAUDE.md` solo enruta.
