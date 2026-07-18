# Sistema de Subagentes — Harness SDD (Spec-Driven Development)

Este directorio define el sistema de agentes del proyecto. Implementa un flujo **SDD**: nada se programa sin especificación previa, y todo cambio pasa por fases con verificación entre ellas. Es **independiente del stack**: los agentes trabajan leyendo `rules/`, `design/` y `docs/`, que es donde vive lo específico del proyecto.

```
                        PROGRAMADOR (humano)
                              ↕  conversa vía Claude Code
                      ┌───────────────────┐
                      │  sdd-orchestrator │  ← orquestador principal
                      └───────┬───────────┘
          ┌────────────┬──────┴─────┬─────────────┬────────────┐
          ▼            ▼            ▼             ▼            ▼
     sdd-spec     sdd-planner  sdd-implementer  sdd-ui   sdd-reviewer
    (especifica)  (planifica)   (implementa)  (diseño UI)  (revisa)
                                                              │
                                                              ▼
                                                         sdd-memory
                                                    (registra en ../memory/)
```

- **`sdd-orchestrator`** es el único que habla con el programador. Es el rol que asume la sesión principal de Claude Code (o la skill `olipite-sdd` en Modo OPERAR): interpreta lo pedido, decide qué fase toca y delega en los subagentes vía el Task tool.
- Cada subagente tiene contexto propio, herramientas restringidas a su función y devuelve un resultado concreto al orquestador.

## Flujo SDD por cada cambio

| Fase | Agente | Entrada | Salida | Puerta de calidad |
|---|---|---|---|---|
| 1. Especificar | `sdd-spec` | Petición del programador | Spec en `../docs/` (y/o `../design/`) | El programador aprueba la spec |
| 2. Planificar | `sdd-planner` | Spec aprobada | Plan de implementación por pasos | Valida contra `../rules/` |
| 3. Implementar | `sdd-implementer` (lógica) y/o `sdd-ui` (UI) | Plan | Código conforme a `../rules/` y `../design/` | Compila y pasa tests |
| 4. Revisar | `sdd-reviewer` | Diff del cambio | Hallazgos (bloqueantes / menores) | Sin bloqueantes |
| 5. Registrar | `sdd-memory` | Resumen del ciclo | Registro en `../memory/` | El registro existe |

Si una puerta falla, el orquestador devuelve el trabajo a la fase correspondiente.

## Reglas del harness

1. **Sin spec no hay código.** Si lo pedido no está en `../docs/` o `../design/`, la primera fase es siempre `sdd-spec`.
2. **Contexto obligatorio para todos:** `../rules/rules.md` (+ secundarios), la spec de la página en `../docs/` y su diseño en `../design/`.
3. **Registro obligatorio:** ningún ciclo se cierra sin su fichero en `../memory/`. Convención en `../memory/README.md`.
4. **El orquestador no implementa.** Coordina, resume y pide confirmación en las puertas que la requieren.
5. Cambios triviales pueden saltarse las fases 1–2, pero **nunca** la 4 ni la 5.

> **Proyectos sin UI** (backend, CLI, librería): `sdd-ui` queda inactivo; `design/` pasa a describir convenciones de salida en vez de pantallas. El resto del harness funciona igual.

## Relación con la skill `olipite-sdd`

Este harness es la *maquinaria*; la skill [`../skills/olipite-sdd/`](../skills/olipite-sdd/SKILL.md) es el *mando maestro* que la monta y la dirige. Para arrancar/adaptar el sistema, invoca la skill (Modo BOOTSTRAP / RE-ESPECIALIZAR); para dirigir un cambio, la skill entra en Modo OPERAR y adopta el rol de `sdd-orchestrator`.

## Instalación

Los ficheros siguen el formato de subagentes de Claude Code (frontmatter `name`/`description`/`tools`). Al estar en `.claude/agents/`, Claude Code los detecta automáticamente. Se recomienda referenciar `agents/sdd-orchestrator.md` (o la skill `olipite-sdd`) desde el `CLAUDE.md` del proyecto.
