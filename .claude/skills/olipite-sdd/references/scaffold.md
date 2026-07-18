# scaffold.md — Montar y regenerar el `.claude/` de un proyecto

Guía para los modos **BOOTSTRAP** y **RE-ESPECIALIZAR** de la skill. Contiene la entrevista al programador y las plantillas de todas las piezas. Escribe todo en el idioma que use el programador (por defecto, español).

---

## §1. Entrevista al programador (una sola tanda)

Antes de crear nada, reúne estas decisiones. Usa `AskUserQuestion` para las de opción cerrada; para las abiertas (nombre, lista de pantallas) pregunta en texto. Si algo no se responde, propón un defecto y márcalo como **asunción a confirmar**.

1. **Nombre del proyecto** y una línea de qué es.
2. **Tipo de proyecto:** app móvil / web / backend-API / CLI / escritorio / juego / librería / otro.
3. **Stack principal:** lenguaje(s), framework de UI (si hay), red/datos, DI, testing. (Si el programador no lo tiene claro, propón un stack idiomático para el tipo elegido y que lo confirme.)
4. **Arquitectura:** por defecto Clean Architecture en capas (domain/data/presentation). Confirmar o ajustar (p. ej. hexagonal, MVC, feature-first).
5. **Estilo de diseño** (solo si el proyecto tiene UI): describe la estética o elige una referencia (minimal flat, hand-drawn/doodle, neobrutalist, glassmorphism, material, terminal/retro…). Esto siembra `DESIGN.md`.
6. **Pantallas / features iniciales:** lista con nombre y una línea de propósito cada una. Serán los `docs/` y los `design/pages/`.
7. **Idioma:** de la documentación (por defecto español) y del código (por defecto inglés).

> Si el proyecto **no tiene UI** (backend, CLI, librería), `design/` se reduce a un `DESIGN.md` de convenciones de salida/estilo de API (formato de respuestas, códigos de error, estilo de logs) y se omite `pages/`; los agentes `sdd-ui` quedan inactivos y se anota en el README de agents.

---

## §2. Piezas GENÉRICAS (copiar tal cual, solo cambia el nombre del proyecto en ejemplos)

Estas son idénticas en todo proyecto. Si estás re-especializando y ya existen, no las toques salvo para genericizar ejemplos que citen el proyecto anterior.

### 2.1. `agents/` — los 8 ficheros del harness

Genera estos ficheros. Su contenido canónico es el del sistema montado; están descritos en `agents/README.md`. Roles:

- `agents/README.md` — mapa del harness, flujo de fases y puertas de calidad.
- `agents/sdd-orchestrator.md` — orquestador principal (rol de la sesión / de esta skill en Modo OPERAR).
- `agents/sdd-spec.md` — crea/actualiza specs en `docs/` y fichas en `design/`.
- `agents/sdd-planner.md` — plan de implementación por pasos (solo lee).
- `agents/sdd-implementer.md` — implementa dominio/datos/ViewModels.
- `agents/sdd-ui.md` — implementa UI aplicando `design/`.
- `agents/sdd-reviewer.md` — audita el diff y ejecuta tests (solo lee/ejecuta).
- `agents/sdd-memory.md` — escribe el registro en `memory/`.

**Regla de portabilidad:** en estos ficheros, sustituye cualquier mención al proyecto concreto (p. ej. "AquaTrack") por el nombre nuevo, y cualquier ejemplo de código ligado al stack viejo por uno del stack nuevo (o por una nota neutra "según el stack de `rules/stack.md`"). El **esqueleto de instrucciones no cambia**; solo los ejemplos.

### 2.2. `memory/` — infraestructura

- `memory/README.md` — convención de registro (nombres `YYYY-MM-DD_<cambio>.md`, secciones obligatorias, reglas de honestidad).
- `memory/_plantilla.md` — plantilla de registro.

### 2.3. `skills/olipite-sdd/` — esta misma skill

Si no existe en el proyecto destino, cópiala entera (`SKILL.md` + `references/`). Es autónoma y no lleva nada específico de proyecto.

---

## §3. Piezas DEL PROYECTO (regenerar con la entrevista)

### 3.1. `rules/` — 4 ficheros

- **`rules.md`** (principal): índice que enlaza a los secundarios + reglas generales, de lenguaje, de UI, de datos, de proceso (SDD) y de testing. Adapta las secciones al stack elegido.
- **`arquitectura.md`**: la arquitectura confirmada en la entrevista (capas, regla de dependencia, estructura de carpetas/paquetes concreta del stack).
- **`stack.md`**: tabla de tecnologías aprobadas por área + lista explícita de lo prohibido (incluido "el stack del proyecto anterior si esto es una re-especialización").
- **`versiones.md`**: tabla `tecnología → versión → clave en el gestor de dependencias`, requisitos de entorno y reglas de actualización. **Verifica las versiones contra releases oficiales** (usa Context7/web) al generarlas; no las inventes de memoria.

### 3.2. `design/` — sistema de diseño

- **`DESIGN.md`**: materializa el estilo elegido en tokens (paleta, tipografía, espaciado, formas, sombras, animaciones), componentes base, do's & don'ts y una sección "cómo adaptar". Es la única fuente de verdad estética.
- **`design/components/README.md`** y **`design/common/README.md`**: convención de fichas (`comp_*.md` / `common_*.md`), plantilla, y la regla de promoción: un componente usado en 2+ páginas pasa de `components/` a `common/`.
- **`design/pages/design_page_<page>.md`** (uno por pantalla): cabecera con referencias a `DESIGN.md` y a su spec de `docs/`, propósito visual, marcador de layout, y una **tabla inicial de componentes** (propio vs común, con ruta de su futura ficha). Deja layouts y estados como marcadores para que el programador los complete.

### 3.3. `docs/` — especificaciones funcionales

Un `docs/<nn>_<page>/<nn>_<page>_page.md` por pantalla/feature (numeración con orden de flujo). Cada spec:
- Cabecera con nota: "este doc NO define diseño; ver `design/pages/design_page_<page>.md`" + referencia a `rules/rules.md`.
- Secciones: objetivos, flujo (mermaid), modelos/estado de datos (en el lenguaje del stack), lógica/validaciones, contratos de API, y **criterios de aceptación verificables**.
- Cubre estados no felices: vacío, error, offline/sin-permiso.

### 3.4. `memory/` — primer registro

Escribe `memory/YYYY-MM-DD_bootstrap-inicial.md` (o `-reespecializacion`) con la plantilla: qué se creó, qué queda pendiente (rellenar layouts, verificar versiones, referenciar la skill/orquestador desde `CLAUDE.md`), y sin errores si no los hubo.

---

## §4. Integración con el proyecto

Al terminar, recomienda al programador crear/actualizar el `CLAUDE.md` de la raíz del proyecto con un puntero:

```markdown
## Sistema de trabajo
Este proyecto usa el sistema SDD de olipite. Para cualquier cambio, sigue el
harness: invoca la skill `olipite-sdd` o adopta el rol de `.claude/agents/sdd-orchestrator.md`.
Reglas en `.claude/rules/rules.md`. Nada de código sin spec en `.claude/docs/` y diseño en `.claude/design/`.
```

Así, toda sesión futura arranca dentro del sistema aunque no se invoque la skill explícitamente.

---

## §5. Checklist de fin de bootstrap

- [ ] `agents/` con los 8 ficheros, sin menciones al proyecto anterior.
- [ ] `memory/README.md` + `_plantilla.md` + primer registro.
- [ ] `skills/olipite-sdd/` presente y autónoma.
- [ ] `rules/` con los 4 ficheros adaptados al stack, versiones verificadas.
- [ ] `design/DESIGN.md` + READMEs + un `design_page_*` por pantalla (si hay UI).
- [ ] `docs/` con un esqueleto de spec por pantalla, con criterios de aceptación.
- [ ] Recomendado el puntero en `CLAUDE.md`.
- [ ] Pendientes listados al programador.
