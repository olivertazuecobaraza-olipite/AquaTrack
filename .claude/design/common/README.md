# design/common — Componentes comunes

Aquí viven las fichas de los componentes **compartidos por varias páginas**. Si un componente solo se usa en una página, su ficha va en `../components/`; en cuanto una segunda página lo necesite, se mueve aquí.

## Convención

- **Nombre de fichero:** `common_<nombre>.md` en snake_case (ej. `common_boton_primario.md`, `common_input.md`).
- Misma plantilla de ficha que `../components/README.md`, con una diferencia: la sección **"Usado en"** lista TODAS las páginas que lo usan y debe mantenerse al día.
- Todos los valores visuales se expresan como tokens de `../DESIGN.md`.
- Un componente común **no puede tener variantes divergentes por página**; si una página necesita algo distinto, o se parametriza en la ficha (variantes documentadas) o se crea un componente propio en `../components/`.

## Candidatos habituales a componente común

Detectados en la documentación funcional (`../../docs/`), estos elementos se repiten en varias páginas y probablemente acaben aquí:

- Botón primario / secundario / terciario (init, login, register, timer, team, profile)
- Campo de texto con icono y estado de error (login, register, team, profile)
- Selector desplegable de Estilo y de Distancia (my_times, my_stats, timer, team, profile)
- Tarjeta KPI (mejor marca / promedio) (my_times, my_stats)
- Píldora/badge de estilo o rol (my_times, team, profile)
- Separador con texto ("o", "o continuar con") (init, login, register)
- Barra de navegación inferior (todas las páginas autenticadas)
- Estado vacío con borde discontinuo (my_times, my_stats, team)
