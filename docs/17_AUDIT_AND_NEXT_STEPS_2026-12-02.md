# FitnessApp — Auditoría del repositorio y plan de continuación
**Fecha de revisión:** 2026-12-02  
**Repositorio:** `Maikol-2004/FitnessApp`  
**Rama auditada (código):** `fase/f1`, HEAD `761a55111525331d849d3484237cffa1dc16afa8`  
**Propósito:** guía viva para Claude Code; no es una orden de regenerar la aplicación ni un certificado de pruebas nuevas.

> **PRIORIDAD OPERATIVA:** la instrucción explícita del usuario en la conversación actual y el código existente en `fase/f1` tienen precedencia sobre los encargos históricos H0/H1/H2/F1/G1/G2/V1/V2/N1–N3 que siguen documentados. Antes de trabajar, comprobar si el remoto o la copia local han avanzado desde esta auditoría; reconciliar discrepancias sin descartar datos ni commits.

## 1. Estado real observado y riesgos

- `main` conserva la base H0 y documentos de planificación; **no** es la versión Android más completa. No usar `main` para reconstruir `fase/f1`.
- `fase/f1` contiene código real para `feature/home`, `feature/training`, `feature/health`, `feature/hydration`, `feature/nutrition`, `feature/sleep`, `feature/progress`, `feature/profile`, un catálogo y medios de ejercicios, y pruebas.
- Último commit remoto observado en `fase/f1`: `761a551`, correcciones N1.1 en nutrición. `quality/NUTRITION_N1_1_REPORT.md` informa históricamente 106 tests unitarios y 53 instrumentados correctos, pero **esta revisión no ha ejecutado Gradle, emulador ni móvil**. Las pruebas deben repetirse en la copia de trabajo que realmente se vaya a modificar.
- El informe N1.1 declara Room **v6**, con migraciones y datos que deben conservarse. Comprobar la versión real en `FitnessDatabase.kt` antes de cambiar entidades.
- `README.md`, `CLAUDE.md` y `docs/CLAUDE_NEXT.md` mezclan encargos cronológicos: algunas frases dicen que la funcionalidad todavía no existe aunque sí está en `fase/f1`. No interpretarlos como instrucciones para repetir etapas; actualizar su estado al cerrar la siguiente entrega.
- Repositorio público: **nunca subir datos personales reales, exports de salud, credenciales ni fotografías privadas**. Las capturas de pruebas deben usar fixtures neutrales.
- El usuario solicita dirección visual **Titanium Champagne**, organización de Inicio con dos tarjetas por fila, fotografías a la derecha y texto a la izquierda; cinco destinos y seis categorías. Se conserva el **primer dock Liquid Glass champán seleccionado** según `docs/11_LIQUID_GLASS.md`, exclusivamente donde aporte valor y sin saturar de blur.

## 2. Versiones observadas, no actualizaciones automáticas

`gradle/libs.versions.toml` en `fase/f1` declara AGP **9.5.2**, Kotlin/Compose compiler **2.4.21**, KSP **2.3.14**, Compose BOM **2026.09.00**, Activity Compose **1.13.0**, Core KTX **1.19.1**, Lifecycle **2.11.1**, Navigation Compose **2.10.2**, Room **2.8.5**, DataStore **1.3.0**, CameraX **1.7.0** y ML Kit Barcode **17.3.0**. El Wrapper histórico es Gradle **9.6.0**; minSdk **28**, compile/targetSdk **37** según `docs/TOOLCHAIN.md` y el módulo.

La documentación oficial de AGP 9.5 y 9.6 indica que hay versiones nuevas, pero **nuevo no equivale a compatible**: verificar matriz Gradle/AGP/JDK/Kotlin/Compose/KSP, nivel del Android SDK instalado y restricciones de CameraX/ML Kit antes de plantear subida. No cambiar versiones en masa para esta entrega documental. JDK 17 es el mínimo de AGP 9.5; el entorno histórico usó JBR 25. Priorizar build reproducible y seguridad de datos sobre actualización cosmética.

Referencias técnicas oficiales:
- https://developer.android.com/build/releases/agp-9-5-0-release-notes
- https://developer.android.com/build/releases/agp-9-6-0-release-notes
- https://developer.android.com/health-and-fitness/health-connect/get-started
- https://developer.android.com/health-and-fitness/health-connect/availability

### Primera auditoría que debe hacer Claude
1. `git status --short --branch`, `git branch -vv`, `git fetch origin`; comparar `fase/f1` y rama documental sin reset/clean.
2. Leer `app/build.gradle.kts`, `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`, `FitnessDatabase.kt` y las pruebas de migración.
3. Identificar última implementación real por pantalla y las pruebas existentes; informar qué falta **por funcionalidad**, no por numeración histórica.
4. Si el directorio tiene cambios locales, conservarlos; no ejecutar comandos destructivos ni reemplazar el trabajo de Claude o del usuario.
5. Con el SDK/JDK apropiados, ejecutar `gradlew.bat :app:assembleDebug`, `gradlew.bat :app:testDebugUnitTest`, `gradlew.bat :app:lintDebug`; instrumentados en emulador cuando proceda. No afirmar éxito sin resultados.

## 3. Identidad y diseño obligatorios

**Titanium Champagne**: fondo `#101316`, superficies `#252A2E`, acento `#D8B68A`, acento secundario `#E9D5B9`, texto `#F5F2ED`. Comparar con tokens existentes en `app/.../designsystem/theme/` y `design/titanium-champagne/colors.json`; esos archivos prevalecen para nombres y roles concretos. Estilo: grafito mate, fotografía oscura cálida realista, champán suave, sombras discretas, iconos lineales, tipografía legible, ningún verde neón.

**Inicio**: cabecera saludo y avatar genérico/local; resumen de actividad del día con valores reales o estado «Sin datos»; cuadrícula de **dos columnas** con Entrenamiento, Salud, Nutrición, Hidratación, Sueño, Progreso (en ese orden); próximo entrenamiento real o invitación a crear/continuar rutina; barra inferior fija con Inicio, Entrenar, Progreso, Salud, Perfil. La tarjeta debe contener **foto dentro del fondo**, sujeto completo visible a la derecha, degradado oscuro tras textos a la izquierda, icono, título y descripción. En pantallas estrechas o texto al 200 %, pasar a una columna cuando sea necesario. Nunca fijar números simulados de las imágenes en runtime.

**Navegación**: las seis categorías se abren desde Inicio; Entrenamiento/Salud/Progreso tienen además raíz propia. Nutrición/Hidratación/Sueño son secundarias sin sexta pestaña. Atrás debe volver al origen y preservar formularios según la política existente. Dock: consultar `design/liquid-glass/approved-menu.webp`, `design/liquid-glass/tokens.json` y `docs/11_LIQUID_GLASS.md`; cristal ahumado solo en la barra y controles elegidos, con lente champán animada y fallback opaco accesible. No transformar todas las tarjetas en cristal.

**Interacción**: toque con respuesta 120–200 ms, transiciones 220–350 ms, gráficos progresivos solo cuando hay datos, valores de series confirmados **después** de persistir, movimiento reducido inmediato. Respetar 48 dp como objetivo táctil, TalkBack, teclado, scroll, insets, orientaciones y legibilidad; evitar efectos caros en listas.

**Temas futuros**: Titanium Champagne predeterminado; Forest Emerald, Ocean Slate, Dusty Lavender, Rose Copper, Sandstone, Arctic Silver y Olive Stone. Un sistema de roles/tokens y DataStore, no ocho pantallas duplicadas. Implementar selección únicamente en un lote posterior comprobado, conservando el diseño oficial.

## 4. Recursos gráficos concretos — usar los que ya están

| Rol | Ubicación existente | Regla |
|---|---|---|
| Inicio de referencia | `design/references/home-h1-approved.webp` | inspiración para Compose, nunca mostrar la captura como UI |
| Tarjetas de dos columnas | `design/references/cards-layout-user-approved.webp` | jerarquía, orden y texto |
| Entrenamiento de referencia | `design/references/training-h2-proposal.webp` | orientación visual, no reemplaza G1/G2/V1/V2 |
| Dock aprobado | `design/liquid-glass/approved-menu.webp` | implementar con Composables |
| Fotos de categoría originales optimizadas | `design/assets/photos/h1_{training,health,nutrition,hydration,sleep,progress}.webp` | usar si son las vigentes del código |
| Fotos corregidas | `design/polish-v2/photos/category_{training,health,nutrition,hydration,sleep,progress}_right_v2.webp` | **preferencia visual**: objeto completo a la derecha |
| Hero gimnasio | `design/assets/photos/training_gym_hero.webp` | entrenamiento |
| Biblioteca ejercicios | `design/exercises-v1/manifest.json`, `design/exercises-v1/GALLERY.md` | vincular por catalogId; frames estáticos ilustrativos, técnica no validada profesionalmente |
| Conceptos nutrición | `design/nutrition-v1/references/` y `manifest.json` | solo referencias de UX; no datos alimentarios |
| Capturas implementadas | `quality/evidence/` | evidencia histórica del emulador, no assets |
| Manifiestos | `design/assets-manifest.json`, `design/polish-v2/manifest.json` | comprobar derechos, hashes, dimensiones, recorte |

**No generar duplicados** si ya hay fotografía o ilustración adecuada. Al añadir un recurso nuevo, registrarlo en un manifiesto con nombre, rol, procedencia, licencia/autorización, dimensiones y estado; optimizar WebP, recurso local y accesibilidad. No incrustar screenshots completas como fondo: los textos, tarjetas y gráficos deben ser Compose real. No afirmar que las diez imágenes originales del chat estén en el repositorio: `design/VISUAL_MANIFEST.md` dice que los originales no pudieron recuperarse. Si el usuario los entrega, incorporarlos previa inspección.

## 5. Contratos funcionales por área — auditar, conservar, completar

### Entrenamiento (prioridad: estabilidad de lo existente)
Revisar `feature/training/`, `docs/07_H1_H2_DELIVERY.md`, `docs/13_EXERCISE_LIBRARY.md`, `docs/14_EXERCISE_MEDIA_AND_PROGRESS.md`, `docs/15_OPEN_GLASS_ROUTINE_EDITOR.md`, informes H2/G1/G2/G2.1/V1/V2. Conservar editor, crear/editar/duplicar/archivar rutinas, biblioteca y filtros, ejercicios personalizados, series de calentamiento/trabajo/asistidas, cargas por serie, reps, tiempos, pausas, descansos, recuperación ante proceso interrumpido, historial y progreso real. Priorizar bugs encontrados por pruebas actuales; no rehacer por estética. Considerar entrenamiento libre y planificación semanal si no están implementados, en historias independientes. Nunca recalcular volumen asistido incorrectamente ni mezclar pesos corporales con carga externa. Para animaciones de ejercicio usar secuencia estática identificada como ilustrativa hasta validación técnica.

### Salud (actualmente manual)
Revisar `feature/health/`: pasos, distancia, minutos y calorías activas opcionales por fecha, edición/eliminación, cero frente a desconocido, fuente Manual visible. Los datos se reflejan en Inicio. **Health Connect no se presupone implementado** por existir una pantalla de salud. Futuro: detección de disponibilidad, permisos granulares de lectura, revocación, fuente real, zona horaria, deduplicación, importación incremental; Mi Fitness/Xiaomi Watch S4 solo cuando datos estén disponibles. No inventar SpO2, pulso, HRV o estrés. El usuario puede usar los registros manuales sin reloj.

### Nutrición (N1–N3 implementadas según informes; comprobar estado)
Revisar `feature/nutrition/`, `docs/16_NUTRITION_MASTER.md`, `docs/nutrition/*`, `quality/NUTRITION_REPORT.md` y `quality/NUTRITION_N1_1_REPORT.md`. Diario por comidas; alimentos manuales y por 100g/100ml/ración con unidades explícitas; kcal y macros opcionales; favoritos/recientes; recetas versionadas; cantidades; copia y deshacer transaccional; búsqueda local y remota Open Food Facts; código de barras con CameraX/ML Kit; historial/objetivos/tendencias. Preservar conversiones, snapshots, fechas, `null` vs `0`, atribuciones y modo offline. No inferir nutrientes si el proveedor no los da; metas opcionales elegidas por el usuario, evitar lenguaje restrictivo. **Pendiente reportado:** contacto de identificación para User-Agent de Open Food Facts: no inventar email; pedir al propietario un contacto de proyecto antes de fijarlo.

### Hidratación
Registro de ml, atajos y personalizado, historial por fecha, edición/borrado y deshacer por ID, meta opcional y relleno animado con dato persistido. No duplicar registros al tocar rápidamente; tolerar superar meta. Recordatorios con permisos y configuración solo en fase futura si no están ya implementados.

### Sueño
Registro manual de inicio y fin con fechas, UTC/zona, duración calculada sobre instantes, cruces de medianoche, histórico, edición/borrado, notas y sensación subjetiva. No fabricar fases REM ni puntuaciones clínicas. Futura lectura Health Connect separada del registro manual y con fuente identificada.

### Progreso
Gráficos con datos de sesiones completas y cargas reales, tendencias/volumen/fuerza; peso corporal manual con unidad y fecha si está implementado. Mostrar «Sin datos» cuando falten puntos. No presentar estimaciones 1RM o composición como mediciones. Las rutinas y sesiones de entrenamiento son la fuente de verdad, no un duplicado de datos.

### Perfil / Apariencia
Nombre editable, unidades, metas opcionales y movimiento reducido persistentes. Identificar el tema actual y preparar las otras siete paletas sin sugerir que ya funcionan. Futura selección con preview, contraste y persistencia, sin obligar a reiniciar app. Gestionar salud/permisos cuando se implemente Health Connect.

## 6. Arquitectura y persistencia: invariantes

- Kotlin + Compose + Material 3, MVVM/StateFlow, Room y DataStore, offline-first. Reutilizar `:app`, `AppContainer`, `FitnessNavHost`, `designsystem` existentes. No introducir módulos Gradle/capas genéricas sin necesidad real.
- Room **v6 según informe N1.1**: verificar esquema actual y migrar aditivamente; probar desde versiones históricas relevantes, sin `fallbackToDestructiveMigration`, reset de datos, uninstall destructivo o reemplazar base para arreglar tests.
- Preservar IDs, timestamps/zona, preferencias, sesiones activas, ejercicios personalizados y snapshots históricos nutricionales. Ajustar pruebas existentes junto al código y añadir regresión por cada bug.
- Estados claros: loading, error recuperable, vacío con acción útil y contenido real. `remember` es estado de UI, no fuente persistente.
- Sin backend, autenticación, permisos invasivos, rastreo ni nuevas suscripciones salvo un objetivo futuro explícito y autorizado.
- Guardado/edición/borrado fiables, deshacer idempotente, errores sin falso éxito, y accesibilidad de entradas numéricas decimales.

## 7. Roadmap actualizado: próximas entregas **desde el código actual**, no desde H0

**R0 — Diagnóstico y estabilización, PRIMERA TAREA.** Revisar estado remoto/local, branches, docs obsoletos, dependencias, Room, pruebas y capturas recientes. Ejecutar build/test/lint/instrumentadas disponibles y reproducir los problemas actuales; entregar matriz REAL de pantallas `implementado / parcial / pendiente`. No modificar datos ni rediseñar nada todavía. Seleccionar máximo 3 problemas prioritarios basados en evidencia.

**R1 — Cierre de calidad del MVP existente.** Corregir fallos R0 y pruebas de regresión; comprobar flujos reales desde Inicio a las seis tarjetas, guardado/edición/borrado/volver/reinicio, historial de entrenamientos, búsqueda y escáner nutricional en móvil real cuando esté disponible. Confirmar UI Titanium Champagne, dock aprobado, textos grandes y recorte de fotografías. Sin cifras DEMO.

**R2 — Health Connect incremental.** Análisis de permisos, datos realmente expuestos por Mi Fitness, lectura por tipo disponible (actividad, ritmo cardíaco, sueño, otros si el origen lo permite), mapeo de procedencia, revocación, deduplicación y pruebas de casos sin datos. Mantener registros manuales; solicitar solo permisos usados.

**R3 — Entrenamiento avanzado si queda pendiente.** Entrenamiento libre, planificación, ejercicios/variantes adicionales, mejoras de cronómetros y progresión basada en datos, sin reescribir G1/G2/V1/V2.

**R4 — Apariencia y experiencia.** Ocho paletas con tokens, pantalla de vista previa Perfil→Apariencia, preferencias DataStore, controles de efectos/movimiento, accesibilidad y rendimiento. Probar que el cambio de tema no afecta datos.

**R5 — Refinamiento de bienestar.** Recordatorios opt-in, datos nutricionales adicionales solo verificables, analíticas avanzadas, exportación segura y ajustes útiles derivados de uso real.

**R6 — Preparación para publicar si el usuario lo decide.** Privacidad/consentimiento, explicaciones de Health Connect, política de backups/exportación/borrado, licencias de imágenes/bases alimentarias, soporte API 28/última, accesibilidad, pruebas de dispositivos y release reproducible.

Cada entrega: pequeño alcance auditable, branch propio, commits claros, capturas del emulador o móvil, pruebas específicas y reporte PASS/FAIL/NO EJECUTADO. El usuario debe aprobar push/merge del **código de futuras entregas**. Esta documentación es una actualización autorizada por su petición expresa de commit y push.

## 8. Criterios de aceptación para R0

1. Confirmado HEAD local/remoto, branch de trabajo, archivos modificados y esquema Room real.
2. Matriz de todos los flujos con ubicación de Compose/ViewModel/DAO/prueba y estatus verificado.
3. Build Debug, unitarias y lint ejecutados con resultados exactos; instrumentadas si emulador disponible.
4. Comparación de capturas reales con `design/references`, `design/polish-v2` y `quality/evidence`, sin afirmar fidelidad por intuición.
5. Lista de dependencias con recomendación conservadora: mantener, actualizar de forma aislada y probada, o posponer.
6. Revisión de privacidad/licencias/Open Food Facts y compatibilidad real de Health Connect.
7. No borrar datos, crear tablas innecesarias, cambiar applicationId, añadir permisos ni reconstruir la app.
8. Informe `quality/R0_AUDIT_2026-12.md` con hallazgos, evidencias, prioridades y propuesta de R1.
9. **Detenerse después de R0 para revisión del usuario**, salvo que apruebe expresamente R1.

## 9. Prompt listo para Claude Code

> Estoy continuando FitnessApp en el repositorio `Maikol-2004/FitnessApp`, NO comenzando un proyecto nuevo. Lee primero `docs/17_AUDIT_AND_NEXT_STEPS_2026-12-02.md` de la rama documental y el estado real de `fase/f1`. Sincroniza remotamente sin perder modificaciones locales, compara las ramas y conserva TODO lo que ya funciona: H2/G1/G2/V1/V2, el MVP de salud/agua/sueño/progreso y nutrición N1–N3/N1.1. No hagas reset --hard, clean, uninstall, migración destructiva ni reescritura masiva.
>
> Tu primera tarea es **R0: diagnóstico y estabilización** según el apartado 8. Inspecciona el código actual, Gradle/SDK/JDK, Room v6 real, rutas, imágenes locales, permisos y pruebas. Verifica build, tests y lint y los recorridos que puedas probar. Prepara una matriz de lo que YA está implementado frente a lo pendiente, y registra evidencias en `quality/R0_AUDIT_2026-12.md`. Respeta Titanium Champagne, las dos columnas con fotos v2 a la derecha, el dock Liquid Glass aprobado y los cinco destinos; los mockups son referencias, no fondos. No inventes datos de salud ni nutrición y no actives Health Connect sin una fase autorizada.
>
> En esta tarea no cambies funciones ni diseño por anticipación; corrige solamente impedimentos mínimos para obtener pruebas fiables si son seguros, reportándolos. Al terminar, entrégame estado, comandos, resultados, capturas, máximo tres problemas prioritarios y plan R1. **No hagas push/merge del código ni avances a R1 sin mi autorización**.
