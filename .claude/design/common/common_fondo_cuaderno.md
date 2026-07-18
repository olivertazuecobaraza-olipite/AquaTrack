# Componente común: Fondo de cuaderno (líneas de fondo)

**Usado en:** todas las páginas de la app — my_times, my_stats, timer, team, profile/settings — y la pantalla de arranque/loading inicial (previa a que la sesión esté lista). No es un componente que cada página incluya en su árbol: es el **fondo del contenedor raíz de la app**, visible detrás de todo el contenido.
**Basado en:** [`../DESIGN.md`](../DESIGN.md) (sección 2 — paleta base tipo papel; sección 5 — textura de trazo/estilo cuaderno)

## Descripción
Patrón de fondo global que da a toda la app la estética de "hoja de cuaderno": el color base tipo papel de la paleta, con líneas horizontales muy sutiles espaciadas regularmente por debajo del contenido, imitando el rayado de una libreta. No es una decoración por pantalla, sino la capa más profunda de la aplicación: todo lo demás (cards, barra de navegación, texto) se dibuja encima de este fondo.

## Anatomía
- Color base de todo el lienzo: `--color-bg` (papel crema, nunca blanco puro).
- Líneas horizontales sutiles, de borde a borde, con color `--color-paper-line` (ya definido en la paleta como "líneas de cuaderno, muy sutiles").
- Espaciado vertical entre líneas: **32dp**, constante propia de este patrón (ver "Tokens utilizados" para la justificación de por qué no reutiliza la escala `--space-*`).
- Grosor de línea: el mismo grosor **hairline** (1dp) que ya usan los separadores discontinuos de `common_estado_vacio.md` con el mismo color `--color-paper-line` — misma familia visual, coherencia entre "fondo rayado" y "separadores".

## Tokens utilizados
| Propiedad | Token |
|---|---|
| Color base del lienzo | `--color-bg` |
| Color de las líneas | `--color-paper-line` |
| Espaciado entre líneas | **32dp** — constante nueva y propia de este patrón, no `--space-3` (2.5rem/40 en la escala) ni ningún otro valor de la escala `--space-*` de `DESIGN.md` §4. Se justifica porque tiene un **propósito semántico distinto**: la escala `--space-*` mide separación entre elementos de layout (padding, gaps entre secciones), mientras que este valor mide la cadencia visual de un patrón decorativo de fondo — cambiarlo no debe afectar ni verse afectado por ajustes de espaciado de layout, y viceversa. |
| Grosor de línea | **hairline (1dp)** — reutiliza el mismo grosor ya usado por los separadores discontinuos (no confundir con `--border-width`, 2px, que es el trazo grueso de bordes de card/botón). |

## Estados
- Único estado visual: el patrón es estático e independiente de `Loading` / `Empty` / `Error` / `Content` — se pinta igual en cualquier estado de cualquier página, porque vive en la capa de fondo del contenedor raíz, no en el contenido de cada pantalla.

## Notas de comportamiento visual
- **Aplicación única, no por pantalla:** el patrón se pinta **una sola vez**, en el contenedor raíz de la app (el mismo nivel que envuelve a todas las páginas). Ninguna pantalla individual debe volver a pintar su propio fondo sólido ni repetir el patrón de líneas — si cada página pintara un `--color-bg` sólido propio, taparía por completo este fondo global.
- **Capa fija bajo el contenido con scroll:** el fondo permanece fijo mientras el contenido de una página (p. ej. una lista larga) se desplaza por encima. Es el mismo principio de capas que ya usa la barra de navegación flotante (`common_barra_navegacion.md`): el fondo no reserva espacio de layout ni se mueve con el scroll, simplemente está detrás de todo.
- **Sutileza obligatoria:** el contraste entre `--color-bg` y `--color-paper-line` debe mantenerse bajo — el rayado es un detalle ambiental de la textura "papel", nunca debe competir visualmente con el contenido (cards, texto, iconos) ni dificultar la lectura.
- **Compatibilidad con sombras y bordes doodle:** las cards con `--shadow-sketch` y los bordes discontinuos (`common_estado_vacio.md`, mismo color `--color-paper-line`) se dibujan por encima de este fondo; debe verificarse visualmente que no aparezca un efecto de "muaré" o confusión entre las líneas del fondo y los bordes discontinuos de los componentes que comparten color.
- Se aplica también en la pantalla de arranque/loading inicial (antes de que exista sesión) para evitar un parpadeo de blanco/fondo plano a fondo rayado al llegar a la primera página real.
