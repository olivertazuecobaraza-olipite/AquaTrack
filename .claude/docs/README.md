# docs — Especificaciones funcionales

> ⚙️ Carpeta que el arranque (skill `olipite-sdd`) rellena con **una spec por pantalla/feature**.

## Convención

- **Ruta:** `docs/<nn>_<page>/<nn>_<page>_page.md` — `nn` = orden de flujo con dos dígitos (`01`, `02`…), página en snake_case.
- Cada spec:
  - Cabecera con nota "este doc NO define diseño; ver `../../design/pages/design_page_<page>.md`" + referencia a `../../rules/rules.md`.
  - Secciones: objetivos, flujo (mermaid), modelos/estado de datos (en el lenguaje del stack), lógica/validaciones, contratos de API y **criterios de aceptación verificables**.
  - Cubre estados no felices: vacío, error, offline/sin-permiso.

## Separación sagrada

`docs/` describe **qué** hace y **cómo se comporta**. El **cómo se ve** vive solo en `../design/`. Un doc jamás fija color, tipografía ni espaciado: los referencia.
