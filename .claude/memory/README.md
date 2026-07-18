# memory — Registro de cambios del proyecto

Esta carpeta es la **memoria técnica** del proyecto AquaTrack. Cada vez que el agente (o el programador) completa un cambio, se genera aquí un `.md` que deja constancia de qué se hizo, qué no, qué se arregló y qué errores salieron con su solución.

El registro lo genera el agente `sdd-memory` como fase final obligatoria de cada ciclo SDD (ver `../agents/README.md`). **Ningún ciclo se cierra sin su registro.**

## Convención de nombres

```
YYYY-MM-DD_<nombre-del-cambio>.md
```

- Fecha del día en que se cierra el ciclo.
- Nombre en kebab-case, descriptivo del cambio (`2026-07-10_cronometro-parciales.md`), nunca genérico (`cambios.md`, `fix.md`).
- Si hay dos registros con el mismo nombre el mismo día: sufijo `-2`, `-3`…

## Estructura del registro

Usar siempre la plantilla [_plantilla.md](_plantilla.md). Secciones obligatorias:

| Sección | Contenido |
|---|---|
| **Qué se ha hecho** | Lista concreta de lo implementado/modificado, con ficheros |
| **Qué NO se ha hecho** | Pendientes y recortes de alcance, con el porqué |
| **Qué se ha arreglado** | Bugs corregidos (si aplica; si no, "Nada") |
| **Errores y soluciones** | Cada error real del ciclo (compilación, tests, integración) con causa y solución |

## Reglas

1. **Honestidad total:** si algo quedó a medias o un test se saltó, se escribe. Esto es memoria técnica, no marketing.
2. Consultar los últimos registros **antes de empezar un ciclo nuevo**: los errores ya resueltos y los pendientes anotados son contexto obligatorio del orquestador.
3. Si un ciclo resuelve un pendiente de un registro anterior, mencionarlo con su nombre de fichero.
4. En español, conciso y escaneable: listas, no párrafos largos.
