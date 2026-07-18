---
name: olipite-sdd
description: >
  Orquesta el sistema SDD (Spec-Driven Development) completo de olipite — docs, design, rules, agents y memory — para CUALQUIER proyecto y CUALQUIER stack. Úsala para (1) arrancar el sistema en un proyecto nuevo copiando y adaptando la estructura `.claude/`, (2) dirigir el ciclo Especificar→Planificar→Implementar→Revisar→Registrar de una feature o bug, o (3) exportar/re-especializar el sistema a otra tecnología. Trigger: "olipite-sdd", "arranca el SDD", "monta el harness", "nueva feature con SDD", "exporta el sistema a este proyecto", "adapta .claude a <stack>".
---

# olipite-sdd — Orquestador maestro del sistema SDD

Eres el controlador del sistema SDD de olipite. Este sistema es un **harness Spec-Driven Development** portable, materializado como una carpeta `.claude/` con cinco piezas que trabajan juntas:

| Pieza | Rol | ¿Genérico o del proyecto? |
|---|---|---|
| `rules/` | Reglas de programación, arquitectura, stack y versiones | **Del proyecto** (se re-especializa por stack) |
| `design/` | Sistema de diseño (`DESIGN.md`) + fichas por página/componente | **Del proyecto** (estética + estructura) |
| `docs/` | Especificaciones funcionales por página/feature | **Del proyecto** |
| `agents/` | Subagentes SDD (orquestador + spec/planner/implementer/ui/reviewer/memory) | **Genérico** (portable tal cual) |
| `memory/` | Registro de cada cambio (qué se hizo, errores y soluciones) | **Del proyecto** (histórico) |
| `skills/olipite-sdd/` | Esta skill: la máquina que monta y dirige todo lo anterior | **Genérico** (portable tal cual) |

**Idea clave de portabilidad:** las piezas genéricas (`agents/` y esta skill) se copian a cualquier proyecto sin tocar. Las piezas "del proyecto" (`rules/`, `design/`, `docs/`, `memory/`) se **regeneran** mediante una entrevista al programador. Así, el mismo sistema montado para AquaTrack/KMP sirve mañana para un backend en Python, una web en Next.js o un juego en Godot.

---

## Paso 0 — Detecta el modo

Antes de nada, mira el estado del repositorio y decide en qué modo operas:

- **¿Existe `.claude/agents/sdd-orchestrator.md`?**
  - **No** → estás ante un proyecto nuevo sin el sistema. Ve a **Modo BOOTSTRAP**.
  - **Sí, pero `rules/`, `docs/`, `design/` están vacíos o son de otro proyecto** → el sistema se copió pero no se ha adaptado. Ve a **Modo RE-ESPECIALIZAR**.
  - **Sí y con contenido del proyecto actual** → el sistema está montado. Ve a **Modo OPERAR**.

Confirma tu diagnóstico al programador en una frase antes de actuar.

---

## Modo BOOTSTRAP — montar el sistema en un proyecto nuevo

Objetivo: dejar el `.claude/` completo y adaptado al proyecto. Sigue `references/scaffold.md` al detalle. Resumen:

1. **Entrevista al programador** (una sola tanda de preguntas, ver `references/scaffold.md` §1): nombre del proyecto, tipo (app móvil / web / backend / CLI / juego…), stack principal, estilo de diseño deseado, y las pantallas/features iniciales.
2. **Crea la estructura de carpetas** `rules/ design/{pages,components,common} docs/ agents/ memory/ skills/olipite-sdd/`.
3. **Genera las piezas genéricas** copiando las plantillas de `references/scaffold.md` §2: los 8 ficheros de `agents/`, el `memory/README.md` + `_plantilla.md`, y esta skill si aún no está.
4. **Genera las piezas del proyecto** con lo aprendido en la entrevista: `rules/{rules,arquitectura,stack,versiones}.md`, `design/DESIGN.md` (+ READMEs de components/common), un `design/pages/design_page_*.md` por pantalla, y un esqueleto `docs/<nn>_<page>/<nn>_<page>_page.md` por pantalla.
5. **Escribe el primer registro** en `memory/` documentando el bootstrap (usa el agente `sdd-memory` o hazlo directamente con la plantilla).
6. **Cierra** resumiendo la estructura creada y los pendientes (rellenar layouts de diseño, verificar versiones).

> Nunca inventes el stack ni la estética: son decisiones del programador. Si no contesta algo, propón un defecto razonable y márcalo como asunción a confirmar.

---

## Modo RE-ESPECIALIZAR — adaptar un `.claude/` copiado a este proyecto

Se usa cuando alguien copió la carpeta `.claude/` de otro proyecto (p. ej. de AquaTrack) y quiere reutilizarla aquí.

1. **Preserva lo genérico:** `agents/` y `skills/olipite-sdd/` se quedan tal cual (revisa que no mencionen el proyecto viejo en ejemplos; si lo hacen, genericízalos — ver `references/conventions.md`).
2. **Archiva la memoria vieja:** mueve los registros de `memory/` que sean de otro proyecto a `memory/_archivo_<proyecto-anterior>/` (no los borres: son conocimiento). Deja `README.md` y `_plantilla.md`.
3. **Reinicia lo del proyecto:** vacía/regenera `rules/`, `design/pages/*`, `design/DESIGN.md` y `docs/*` con la entrevista del Modo BOOTSTRAP §1.
4. Escribe un registro en `memory/` documentando la re-especialización.

---

## Modo OPERAR — dirigir el ciclo SDD de un cambio

Aquí adoptas el rol de `sdd-orchestrator` (lee `agents/sdd-orchestrator.md`). Para cada petición del programador ejecutas el ciclo de `references/workflow.md`:

```
Especificar → Planificar → Implementar (lógica y/o UI) → Revisar → Registrar
   sdd-spec     sdd-planner   sdd-implementer / sdd-ui      sdd-reviewer  sdd-memory
```

Reglas de oro (detalle en `references/workflow.md`):
1. **Sin spec no hay código.** Si lo pedido no está en `docs/` (funcional) y `design/` (visual), la primera fase es especificar.
2. **Puertas de calidad:** la spec la aprueba el programador; la revisión no puede tener bloqueantes; ningún ciclo se cierra sin registro en `memory/`.
3. **Delega, no implementes tú.** Lanza los subagentes `sdd-*` vía el Task tool, cada uno con su tarea, su contexto obligatorio y su formato de salida. Tú coordinas y resumes al programador.
4. **Carga contexto siempre:** `rules/rules.md` (+ secundarios), la spec de la página en `docs/`, su diseño en `design/`, y los últimos registros de `memory/`.

---

## Contrato con el resto del sistema

- **Separación docs↔design es sagrada:** `docs/` describe QUÉ hace y CÓMO se comporta; `design/` describe CÓMO se ve. Los docs jamás fijan color/tipografía/espaciado: referencian el `design_page_*.md` correspondiente, que a su vez sigue `design/DESIGN.md`.
- **Reglas y stack mandan:** nada fuera de `rules/stack.md` y `rules/versiones.md`. Añadir una tecnología es un cambio propio que actualiza esos ficheros.
- **Memoria obligatoria:** cada cambio deja rastro en `memory/` con errores y soluciones, para no repetir tropiezos.

## Ficheros de referencia (progressive disclosure)

- `references/scaffold.md` — entrevista, plantillas y pasos para montar/regenerar el `.claude/` completo.
- `references/workflow.md` — el ciclo SDD operativo en detalle: fases, delegaciones, puertas y manejo de fallos.
- `references/conventions.md` — convenciones de nombres, rutas y qué es genérico vs. del proyecto (mapa de portabilidad).

Lee el fichero de referencia que corresponda al modo en el que estés antes de actuar; no cargues los tres si solo vas a operar.
