# design/pages — Diseño por página

> ⚙️ Carpeta que el arranque (skill `olipite-sdd`) rellena con **un fichero por pantalla**.

## Convención

- **Nombre:** `design_page_<page>.md` (mismo `<page>` que en `../../docs/`, sin el número de orden).
- Cabecera con referencias a `../DESIGN.md` y a la spec funcional de `../../docs/`.
- Contenido: propósito visual, layout general, **tabla de componentes** (propio → `../components/`, común → `../common/`) y estados/jerarquía.
- Todos los valores visuales se expresan como **tokens de `../DESIGN.md`**, nunca valores sueltos.

En proyectos sin UI, esta carpeta puede quedar vacía (ver nota en `../DESIGN.md`).
