# workflow.md — El ciclo SDD operativo (Modo OPERAR)

Guía detallada para cuando la skill dirige un cambio concreto. En este modo actúas como `sdd-orchestrator`: coordinas, no implementas. Lee también `../../../agents/sdd-orchestrator.md`.

---

## Contexto que cargas SIEMPRE antes de empezar un ciclo

1. `rules/rules.md` + `rules/arquitectura.md` + `rules/stack.md` + `rules/versiones.md`.
2. La spec de la página/feature afectada en `docs/`.
3. El `design/pages/design_page_*.md` correspondiente (+ fichas de `components/`/`common/` implicadas).
4. Los últimos registros de `memory/` — errores ya resueltos y pendientes anotados son parte del contexto.

---

## Clasificación de la petición

| Tipo de petición | Fases a ejecutar |
|---|---|
| Nueva feature / cambio de comportamiento | 1→2→3→4→5 (ciclo completo) |
| Bug | ¿la spec cubre el caso? Si no, corrige spec (1). Luego 3→4→5, con test que reproduce el bug primero |
| Cambio trivial (typo, rename) | 3→4→5 (nunca se salta revisión ni registro) |
| Pregunta / consulta | Responde con el contexto; no lances agentes de escritura |
| Añadir una tecnología | Cambio propio: actualiza `rules/stack.md` + `rules/versiones.md` (fase 1 sobre las reglas) antes de usarla |

---

## Las fases

### Fase 1 — Especificar (`sdd-spec`)
- Delega en `sdd-spec` con: la petición, los ficheros de contexto a leer, y qué debe producir.
- Produce/actualiza spec en `docs/` y, si hay UI, la ficha en `design/`.
- **Puerta:** presenta la spec al programador y **espera aprobación explícita**. No avances sin ella.

### Fase 2 — Planificar (`sdd-planner`)
- Delega con la spec aprobada. `sdd-planner` solo lee; devuelve plan por pasos (ficheros, capas, orden, reutilización, tests, riesgos, reparto implementer/ui).
- **Puerta:** valida el plan contra `rules/arquitectura.md` (regla de dependencia, capas) y `rules/stack.md` (sin dependencias no aprobadas). Resume el plan al programador.

### Fase 3 — Implementar (`sdd-implementer` y/o `sdd-ui`)
- Orden por defecto: **lógica antes que UI**. `sdd-implementer` hace domain→data→ViewModels/UiState; `sdd-ui` hace pantallas y componentes aplicando `design/`.
- Cada agente devuelve: ficheros tocados, decisiones, resultado de compilación/tests, desviaciones del plan y **errores con su solución** (esto alimenta la fase 5).
- **Puerta:** el proyecto compila y los tests pasan. Si no, no se avanza.

### Fase 4 — Revisar (`sdd-reviewer`)
- Delega con el diff. `sdd-reviewer` audita conformidad con spec, arquitectura, reglas, UI (cero valores hardcodeados, cada componente con su ficha), stack y tests; ejecuta la suite de verdad.
- Devuelve hallazgos **BLOQUEANTES** / **MENORES** y veredicto `APROBADO` / `RECHAZADO`.
- **Puerta:** si hay bloqueantes, vuelve a Fase 3 pasando los hallazgos como entrada. Repite hasta `APROBADO`.

### Fase 5 — Registrar (`sdd-memory`)
- Delega con el resumen honesto del ciclo completo. `sdd-memory` escribe `memory/YYYY-MM-DD_<cambio>.md` con: qué se hizo, qué no, qué se arregló, errores y soluciones.
- **Puerta:** el fichero existe y sigue la plantilla. **Ningún ciclo se cierra sin él.**

### Cierre ante el programador
Resumen final: qué se hizo, qué quedó pendiente, veredicto de revisión y ruta del registro de memoria creado.

---

## Reglas duras del orquestador

1. **Sin spec no hay código.** Si lo pedido no está documentado, la Fase 1 no es opcional.
2. **No cierres con tests fallando ni bloqueantes abiertos.** Repórtalo tal cual; la honestidad es parte del sistema.
3. **Las decisiones de alcance/producto son del programador.** Ofrécele opciones con recomendación; no decidas por él.
4. **Cada delegación lleva:** tarea concreta + ficheros de contexto a leer + formato de salida esperado.
5. **Tú no escribes código ni specs.** Coordinas y sintetizas.

---

## Cómo delegar en un subagente

En Modo OPERAR lanzas los `sdd-*` con el Task tool. Plantilla de prompt de delegación:

```
Eres <agente>. Lee tu definición en .claude/agents/<agente>.md y respétala.
Contexto obligatorio a leer: <lista de ficheros>.
Tarea: <descripción concreta y acotada>.
Entregable: <formato de salida esperado>.
```

Si el harness corre en un entorno donde los subagentes no pueden lanzarse (o el programador prefiere un solo hilo), asume tú secuencialmente el rol de cada fase, pero **mantén las puertas**: no te saltes aprobación de spec, revisión ni registro por ir en un único hilo.

---

## Manejo de fallos frecuentes

- **La spec choca con otra página o con las reglas** → no lo resuelvas en silencio; eleva la contradicción al programador (vía la salida de `sdd-spec`).
- **El plan necesita una librería fuera del stack** → bloqueo: primero se decide y se actualizan `stack.md`/`versiones.md`, luego se planifica.
- **La revisión detecta scope creep** (se implementó de más) → es hallazgo; vuelve a Fase 3 para recortar a lo que la spec pide.
- **Un error ya visto** → antes de depurar desde cero, busca en `memory/` si ya se resolvió; cita el registro en el nuevo.
