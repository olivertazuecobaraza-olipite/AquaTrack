# Fix: "Reiniciar" + "Descartar" en el timer arrancaba el cronómetro solo

**Fecha:** 2026-07-10
**Alcance:** `feature/timer`
**Spec relacionada:** `docs/03_timer/03_timer_page.md`, `design/pages/design_page_timer.md`

---

## ✅ Qué se ha hecho

- `TimerViewModel.onConfirmarReiniciar()` (`feature/timer/presentation/TimerViewModel.kt`) — ya no arranca el ticker ni pasa a `CRONOMETRANDO` directamente. Ahora descarta tiempo/parciales, detiene el ticker (`stopTicking()`) y deja `fase = LISTO` (t=0, parado) — mismo comportamiento que "Listo para nadar" (ver `2026-07-09_fix-nav-scroll-y-flujo-timer.md`). Hace falta pulsar "Iniciar" de nuevo.
- Actualizada la spec (`docs/03_timer_page.md` §2 mermaid, §4, §7) y el diseño (`design_page_timer.md` §5) para reflejar que "Descartar" vuelve a la fase LISTO, no a Cronometrando.
- Actualizado `TimerViewModelTest.reiniciar_pide_confirmacion_y_solo_descarta_al_confirmar` para esperar `FaseCronometro.LISTO` tras confirmar, y añadida verificación de que el tiempo no avanza sin pulsar "Iniciar".

## ⏸️ Qué NO se ha hecho (pendientes)

Nada pendiente.

## 🔧 Qué se ha arreglado

- Bug reportado por el programador: al confirmar "Descartar" en el diálogo de Reiniciar, el cronómetro arrancaba automáticamente en vez de esperar a "Iniciar" — inconsistente con el fix de `onListoParaNadar()` del ciclo anterior, que se corrigió pero se dejó `onConfirmarReiniciar()` con el comportamiento antiguo. Test de regresión actualizado (ver arriba).

## ⚠️ Errores encontrados y cómo se solucionaron

Sin errores durante el ciclo.

---

**Resultado de la revisión (sdd-reviewer):** No ejecutado como subagente independiente; verificado con `./gradlew :shared:compileAndroidMain :shared:testAndroidHostTest` (verde).
**Tests:** `./gradlew :shared:compileAndroidMain :shared:testAndroidHostTest` → BUILD SUCCESSFUL, sin fallos.
