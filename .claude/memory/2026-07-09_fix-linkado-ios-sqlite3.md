# Fix: errores de linkado iOS (sqlite3 no enlazado + deployment target)

**Fecha:** 2026-07-09
**Alcance:** Build de `iosApp` (config de Xcode). No afecta código Kotlin ni capas domain/data/presentation.
**Spec relacionada:** N/A (fix de build, no de feature).

---

## ✅ Qué se ha hecho

- Añadido `OTHER_LDFLAGS = $(inherited) -lsqlite3` a `iosApp/Configuration/Config.xcconfig` (con comentario explicando el porqué), para enlazar manualmente `libsqlite3` — necesario porque el framework `Shared` es estático y el auto-linkado de SQLDelight (`linkSqlite`) no aplica a frameworks estáticos.
- Subido `IPHONEOS_DEPLOYMENT_TARGET` de `18.2` a `18.5` en `iosApp/iosApp.xcodeproj/project.pbxproj` (configs Debug y Release del target `iosApp`, líneas 224 y 283), para alinear con los objetos de Kotlin/Native (icu, sqlite) que vienen compilados para simulador 18.5.
- Verificado con un build real: `xcodebuild -scheme iosApp -configuration Debug -destination 'platform=iOS Simulator,name=iPhone 17 Pro' build` → `BUILD SUCCEEDED`, sin errores.

## ⏸️ Qué NO se ha hecho (pendientes)

Nada pendiente. Los tres focos de error reportados por el usuario quedaron cubiertos por estos dos cambios (el tercero era cascada del segundo, ver tabla de abajo).

## 🔧 Qué se ha arreglado

- Bug de build (no de lógica de negocio, sin test de regresión aplicable): la app no linkaba en simulador iOS. Verificado end-to-end con `xcodebuild build` real (no solo lectura de config).

## ⚠️ Errores encontrados y cómo se solucionaron

| Error | Causa | Solución |
|---|---|---|
| `Undefined symbol: _sqlite3_*` (30 símbolos) | SQLDelight `native-driver` necesita `libsqlite3`. El framework `Shared` es estático (`isStatic = true` en `shared/build.gradle.kts`) y el auto-linkado de SQLDelight (`linkSqlite`, activo por defecto) solo funciona en frameworks dinámicos — confirmado en la doc oficial vía Context7. No había ningún `-lsqlite3` ni `OTHER_LDFLAGS` en el proyecto. | Añadir `OTHER_LDFLAGS = $(inherited) -lsqlite3` en `iosApp/Configuration/Config.xcconfig`, que ya está cableado como `baseConfigurationReference` de ambas configs del target de la app. |
| `Object file ... was built for newer 'iOS-simulator' version (18.5) than being linked (18.2)` | `IPHONEOS_DEPLOYMENT_TARGET` de la app (18.2) por debajo de la versión con la que Kotlin/Native empaqueta sus objetos (18.5). | Subir `IPHONEOS_DEPLOYMENT_TARGET` a `18.5` en ambas build configs del `pbxproj` (decisión del usuario, ver alternativa de mantener 18.2 descartada). |
| `Could not find or use auto-linked framework 'UIUtilities'` / `cannot link directly with 'SwiftUICore'` | Cascada: cuando el linker falla por los símbolos `sqlite3_*` no resueltos, Xcode reporta errores adicionales de auto-linkado que no son la causa raíz. | Se resolvieron solos al arreglar el linkado de sqlite3 — confirmado: en el build final solo aparecen como pasos normales de `SwiftExplicitDependencyGeneratePcm`, no como errores. |

---

**Resultado de la revisión (sdd-reviewer):** APROBADO — verificado con build real de Xcode (`xcodebuild build`), no solo inspección de ficheros de config.
**Tests:** `xcodebuild -scheme iosApp -configuration Debug -destination 'platform=iOS Simulator,name=iPhone 17 Pro' build` → `** BUILD SUCCEEDED **`. Grep del log completo confirma ausencia de `Undefined symbol`, `error:`, `BUILD FAILED` y de los warnings de `UIUtilities`/`SwiftUICore`/versión de simulador.
