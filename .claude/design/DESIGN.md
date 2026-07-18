# Design System — Hand-drawn / Doodle

## 1. Filosofía

El estilo hand-drawn/doodle imita el trazo humano imperfecto: **líneas que tiemblan ligeramente, formas que no cierran del todo, ilustraciones que parecen dibujadas a mano en un cuaderno**. Busca cercanía, calidez y un tono desenfadado, alejándose deliberadamente de la precisión vectorial de la mayoría de sistemas de diseño digital. Se define por:

- **Trazos con imperfección controlada**: bordes ligeramente irregulares, esquinas no perfectamente rectas, líneas con variación de grosor.
- **Ilustraciones tipo doodle**: iconos y decoraciones que parecen dibujados con rotulador/lápiz, a menudo con relleno tipo "boceto" (hachurado, textura de crayón).
- **Tipografía combinada**: una fuente "hand-lettering" para acentos y titulares puntuales + una sans-serif limpia para el cuerpo, evitando que todo el texto sea ilegible por exceso de estilo.
- **Paleta cálida tipo papelería**: colores que recuerdan a rotuladores, acuarela o lápices de colores, sobre fondo tipo papel.
- **Elementos de "cuaderno"**: líneas de libreta, washi tape, subrayados a mano, flechas y círculos dibujados para señalar contenido, notas adhesivas.
- **Asimetría orgánica deliberada**: nada está perfectamente alineado a una grid rígida — se permite la ligera inclinación y el desorden "de escritorio real".

**Cuándo usarlo:** productos educativos infantiles, apps de notas/journaling, marcas artesanales o creativas, onboarding que busca sentirse humano y accesible, proyectos personales/portfolios con tono cálido.

**Cuándo evitarlo:** productos que necesitan transmitir precisión técnica o seriedad institucional, interfaces con mucha densidad de datos (el trazo irregular dificulta el escaneo rápido), contextos donde la accesibilidad tipográfica es crítica (el hand-lettering reduce legibilidad si se usa en exceso).

---

## 2. Paleta de colores (tokens editables)

```css
:root {
  /* ---- Base tipo papel ---- */
  --color-bg:      #FDF8EF; /* papel crema, nunca blanco puro */
  --color-surface: #FFFFFF;
  --color-paper-line: #D8CFC0; /* líneas de cuaderno, muy sutiles */

  /* ---- Tinta / trazo ---- */
  --color-ink:     #2B2620; /* negro cálido, como tinta de rotulador */

  /* ---- Paleta tipo rotulador/acuarela (varios colores conviven, como una caja de colores) ---- */
  --color-marker-red:    #E85D4C;
  --color-marker-yellow: #F2B84B;
  --color-marker-green:  #6FAE7C;
  --color-marker-blue:   #5B8DBE;
  --color-marker-purple: #9B7FC7;

  /* ---- Acento funcional (uno de los rotuladores, el "color favorito" del sistema) ---- */
  --color-accent:       var(--color-marker-blue);
  --color-accent-hover: #4A76A3;

  /* ---- Texto ---- */
  --color-text-primary:   var(--color-ink);
  --color-text-secondary: #6B6255;

  /* ---- Estados semánticos (dentro de la misma familia de rotulador) ---- */
  --color-success: var(--color-marker-green);
  --color-warning: var(--color-marker-yellow);
  --color-danger:  var(--color-marker-red);
}
```

**Regla de oro:** la paleta funciona como una **caja de rotuladores real**: 4-5 colores cálidos y ligeramente desaturados que conviven bien entre sí, nunca colores digitales puros/neón. El acento se elige entre ellos, no se introduce un color ajeno a la caja.

---

## 3. Tipografía

```css
:root {
  --font-family-hand:  "Caveat", "Kalam", "Patrick Hand", cursive; /* hand-lettering, solo para acentos */
  --font-family-base:  "Nunito", "Quicksand", sans-serif; /* cuerpo, legible, con curvas amigables */
  --font-family-marker:"Permanent Marker", cursive; /* titulares tipo rotulador grueso, uso puntual */

  --font-size-sm:   0.9375rem;
  --font-size-base: 1.0625rem; /* ligeramente más grande que el estándar, refuerza la calidez */
  --font-size-lg:   1.5rem;
  --font-size-xl:   2.25rem;
  --font-size-2xl:  3rem;

  --font-weight-regular: 400;
  --font-weight-bold:    700;

  --line-height-base: 1.6;
}
```

**Principios:**
- La fuente hand-lettering (`--font-family-hand`) se usa con moderación: notas al margen, subrayados destacados, firma o detalle personal — nunca en párrafos largos.
- El cuerpo de texto usa siempre la sans-serif limpia (`--font-family-base`) para garantizar legibilidad; el "hecho a mano" vive en la ilustración y el trazo, no en el texto funcional.
- Los titulares pueden alternar entre `--font-family-marker` (para máximo impacto lúdico) y la sans-serif en bold, según cuánto peso decorativo necesite la vista.

---

## 4. Espaciado y grid

```css
:root {
  --space-1: 0.5rem;
  --space-2: 1rem;
  --space-3: 1.5rem;
  --space-4: 2.5rem;
}
```

- Grid base flexible, pero con permiso deliberado para pequeñas rotaciones (-2° a 2°) y desalineaciones en elementos decorativos (stickers, notas, flechas).
- El espaciado no necesita ser perfectamente simétrico: un margen "casi" igual entre elementos refuerza la sensación artesanal, siempre que no comprometa la usabilidad básica.

---

## 5. Bordes, radios y "textura de trazo" (el núcleo del estilo)

```css
:root {
  --radius-sm: 8px;
  --radius-md: 16px;
  /* Los radios en hand-drawn no deben ser perfectamente uniformes en las 4 esquinas;
     se recomienda usar valores ligeramente distintos por esquina para simular imperfección: */
  --radius-doodle: 12px 18px 14px 20px / 16px 12px 20px 14px;

  --border-width: 2px; /* trazo grueso, tipo rotulador */

  --shadow-sketch: 2px 3px 0 rgba(43, 38, 32, 0.15); /* sombra desplazada, simula trazo de lápiz duplicado */
}
```

- El `--radius-doodle` (radio asimétrico por esquina, vía sintaxis `border-radius` de 8 valores) es el recurso clave para que un contenedor se sienta "dibujado a mano" en vez de vectorialmente perfecto.
- Los bordes son gruesos (2-3px) y de color `--color-ink`, imitando el trazo de un rotulador negro sobre el dibujo.
- La sombra no es difusa: es un pequeño desplazamiento sólido (`--shadow-sketch`), como si el trazo se hubiera repasado dos veces — no una sombra realista de profundidad.

---

## 6. Componentes base

### Botón primario (estilo "sticker")
```css
.btn-primary {
  background: var(--color-accent);
  color: var(--color-bg);
  border: var(--border-width) solid var(--color-ink);
  border-radius: var(--radius-doodle);
  padding: var(--space-2) var(--space-4);
  font-family: var(--font-family-base);
  font-weight: var(--font-weight-bold);
  box-shadow: var(--shadow-sketch);
  transition: transform 0.15s ease;
}
.btn-primary:hover {
  transform: rotate(-1deg) translateY(-1px);
}
```

### Card tipo "nota"
```css
.card {
  background: var(--color-surface);
  border: var(--border-width) solid var(--color-ink);
  border-radius: var(--radius-doodle);
  padding: var(--space-3);
  box-shadow: var(--shadow-sketch);
  transform: rotate(-0.5deg); /* leve inclinación, distinta por card para variar */
}
```

### Subrayado a mano (para destacar texto)
```css
.hand-underline {
  position: relative;
  display: inline-block;
}
.hand-underline::after {
  content: "";
  position: absolute;
  left: -2px;
  right: -2px;
  bottom: -2px;
  height: 6px;
  background: var(--color-marker-yellow);
  opacity: 0.6;
  border-radius: 2px 4px 3px 5px;
  z-index: -1; /* efecto "resaltador" pasado por encima del texto */
}
```

### Badge tipo sticker
```css
.badge {
  display: inline-flex;
  align-items: center;
  background: var(--color-marker-yellow);
  border: 2px solid var(--color-ink);
  border-radius: var(--radius-doodle);
  padding: 2px var(--space-2);
  font-family: var(--font-family-hand);
  font-size: var(--font-size-lg);
  transform: rotate(2deg);
}
```

### Input tipo cuaderno
```css
.input {
  background: transparent;
  border: none;
  border-bottom: var(--border-width) dashed var(--color-ink);
  padding: var(--space-2) var(--space-1);
  font-family: var(--font-family-base);
  color: var(--color-text-primary);
}
.input:focus {
  outline: none;
  border-bottom-style: solid;
  border-bottom-color: var(--color-accent);
}
```

---

## 7. Iconografía e imágenes

- Iconos tipo doodle: trazo grueso irregular, relleno con hachurado o color plano ligeramente desbordado del contorno (como si el color se saliera un poco de la línea, efecto "colorear fuera de las líneas").
- Elementos decorativos recurrentes: flechas curvas dibujadas a mano, círculos/subrayados de énfasis, estrellitas, washi tape en las esquinas de imágenes o cards.
- Fotografía, si se usa, se integra mejor con un marco tipo "polaroid" o recorte irregular, nunca como imagen rectangular perfecta sin tratamiento.

---

## 8. Animaciones y transiciones

```css
:root {
  --transition-wobble: 0.2s ease;
}
```

```css
@keyframes wobble {
  0%, 100% { transform: rotate(0deg); }
  25%      { transform: rotate(-1.5deg); }
  75%      { transform: rotate(1.5deg); }
}
.doodle-hover:hover {
  animation: wobble 0.3s ease;
}
```

- Las micro-interacciones usan pequeñas rotaciones y "wobble" (bamboleo) en vez de transiciones lineales perfectas — refuerza la sensación de objeto físico dibujado, no de componente digital rígido.
- Evitar animaciones muy tecnológicas (fade sincronizado, slide preciso); el movimiento debe sentirse un poco "casero", con ligera imperfección de timing.

---

## 9. Do's & Don'ts

**Sí:**
- Variar ligeramente rotación, radio de esquina y sombra entre elementos similares (cards, badges) para reforzar la sensación de que cada uno fue "dibujado" individualmente.
- Reservar la tipografía hand-lettering para acentos puntuales, manteniendo el cuerpo en una sans-serif legible.
- Usar elementos decorativos reconocibles del mundo del cuaderno/papelería (washi tape, subrayados, flechas) con moderación pero de forma consistente.

**No:**
- Usar hand-lettering en párrafos largos — la legibilidad cae drásticamente.
- Hacer que todos los elementos tengan exactamente la misma rotación/imperfección — si todo es "irregular de forma idéntica", deja de parecer hecho a mano y vuelve a sentirse sistemático.
- Aplicar colores digitales puros o neón — rompe la referencia a materiales físicos (rotulador, acuarela, lápiz).
- Sacrificar la usabilidad básica (áreas de toque, contraste) en nombre de la estética "imperfecta" — la imperfección debe ser decorativa, no funcional.

---

## 10. Cómo adaptar este documento

Para reutilizar este estilo con otra identidad de marca:
1. Sustituye los `--color-marker-*` por la paleta de marca, manteniendo el criterio de tonos cálidos y ligeramente desaturados (evitar saturación digital pura).
2. Cambia `--font-family-hand`/`--font-family-marker` por otras fuentes de hand-lettering si la marca ya tiene una elegida, pero mantén la separación funcional: hand-lettering para acento, sans-serif para cuerpo.
3. No elimines la variación de rotación/radio entre elementos ni sustituyas `--shadow-sketch` por una sombra difusa convencional — la imperfección controlada y consistente es la esencia estructural que distingue a este estilo de un simple flat design con colores cálidos.
