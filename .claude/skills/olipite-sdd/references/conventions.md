# conventions.md — Convenciones y mapa de portabilidad

Referencia transversal del sistema SDD de olipite: nombres, rutas, y qué se copia tal cual vs. qué se regenera por proyecto. Consúltala al montar, re-especializar o dudar de dónde va algo.

---

## §1. Mapa de portabilidad (genérico vs. del proyecto)

Al exportar el sistema a un proyecto nuevo, esta tabla decide qué copiar y qué regenerar:

| Ruta | Portabilidad | Al exportar |
|---|---|---|
| `skills/olipite-sdd/**` | **Genérico** | Copiar tal cual |
| `agents/*.md` (los 7 + README) | **Genérico (esqueleto)** | Copiar; solo genericizar nombres de proyecto y ejemplos de código del stack |
| `memory/README.md`, `memory/_plantilla.md` | **Genérico** | Copiar tal cual |
| `memory/<registros>.md` | **Del proyecto** | No copiar; los del proyecto viejo se archivan aparte |
| `rules/*.md` | **Del proyecto** | Regenerar por entrevista (stack, arquitectura, versiones) |
| `design/DESIGN.md` | **Del proyecto** (estructura reutilizable) | Regenerar tokens/estética; conservar la estructura de secciones |
| `design/{components,common}/README.md` | **Genérico** | Copiar tal cual (convención de fichas) |
| `design/pages/*.md`, `design/{components,common}/comp_*/common_*` | **Del proyecto** | Regenerar por pantalla/componente |
| `docs/**` | **Del proyecto** | Regenerar por pantalla/feature |

**Principio:** la *máquina* (skill + agents + convenciones) viaja intacta; el *contenido* (reglas, diseño concreto, specs, memoria) se reconstruye. Si dudas si algo es genérico, pregúntate: "¿esto sería idéntico en un proyecto de otro stack?" — si sí, es genérico.

---

## §2. Convenciones de nombres

- **Docs:** `docs/<nn>_<page>/<nn>_<page>_page.md` — `nn` = orden de flujo con dos dígitos (`01`, `02`…). Página en snake_case.
- **Diseño por página:** `design/pages/design_page_<page>.md` — mismo `<page>` que en docs (sin el `nn`).
- **Fichas de componente:** `design/components/comp_<nombre>.md` (propio de una página) · `design/common/common_<nombre>.md` (usado en 2+ páginas).
- **Agentes:** `agents/sdd-<rol>.md`, con frontmatter `name: sdd-<rol>`.
- **Memoria:** `memory/YYYY-MM-DD_<cambio-en-kebab-case>.md`; colisión el mismo día → sufijo `-2`, `-3`.
- **Código:** nombres en inglés; documentación en el idioma del programador (por defecto español); comentarios de código en ese mismo idioma.

---

## §3. Reglas de separación (invariantes del sistema)

1. **docs/ ≠ design/.** Funcional vs. visual. Un doc que fija un color o una tipografía está roto: debe referenciar su `design_page_*`. Un `design_page_*` que define lógica de negocio está roto: eso va en `docs/`.
2. **design/ deriva de DESIGN.md.** Ninguna ficha ni pantalla inventa tokens; usa los de `DESIGN.md`. Si falta un token, se añade a `DESIGN.md`, no inline.
3. **rules/stack.md es la ley de dependencias.** Nada fuera de él. `rules/versiones.md` fija las versiones exactas.
4. **memory/ es append-only en la práctica.** Se corrige un registro solo si era falso; no se borra el histórico de errores resueltos (es su valor).
5. **agents/ referencian por ruta, no por copia.** Un agente dice "lee `rules/rules.md`", no incrusta las reglas. Así el mismo agente sirve a cualquier proyecto.

---

## §4. Promoción de componentes (components → common)

Un componente nace en `design/components/comp_*.md`. En cuanto una **segunda** página lo necesita:
1. Se mueve a `design/common/common_*.md`.
2. Se actualiza su sección "Usado en" con todas las páginas.
3. Se corrigen las referencias en los `design_page_*.md` afectados.
4. En código, existe una sola implementación compartida; nunca una copia por pantalla.

Regla inversa: un componente común no puede divergir por página. Si una página necesita algo distinto, o se documenta como variante parametrizada, o se crea un componente propio nuevo.

---

## §5. Adaptar el sistema a proyectos sin UI

Backends, CLIs y librerías no tienen pantallas. Adaptación:
- `design/` pasa a ser convenciones de *salida*: en `DESIGN.md`, formato de respuestas de API / estilo de output de CLI / forma de los errores y logs. Sin `pages/`.
- `sdd-ui` queda inactivo; anótalo en `agents/README.md`.
- `docs/` describe endpoints/comandos/módulos en vez de pantallas, pero mantiene objetivos + contrato + criterios de aceptación.
- El resto del harness (spec→plan→implement→review→memory) funciona igual.

---

## §6. Genericizar los agentes al exportar

Los ficheros de `agents/` traen ejemplos ligados al proyecto de origen (nombres como "AquaTrack", snippets en el lenguaje viejo). Al exportar:
- Reemplaza el nombre del proyecto por el nuevo.
- Cambia los ejemplos de código al lenguaje/stack nuevo, o sustitúyelos por una nota neutra: "(ejemplo según el stack de `rules/stack.md`)".
- **No toques la estructura de instrucciones** (contexto obligatorio, reglas, formato de salida): es la parte que hace funcionar el harness y es igual en todo proyecto.
