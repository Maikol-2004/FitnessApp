# U0 auditoría UX + U1 — cierre de etapa (02-12-2026)

Rama **`ux/u0-u1`**. Estado: **U0/U1 cerrada en local, pendiente de revisión** (§7–§10 al final). Sin cambios de
esquema (Room v6), dependencias, permisos ni datos. Sin push ni merge del cierre hasta autorización.

## 1. Integración documental
- `docs/fitia-ux-audit-2026-12-02` partía de `fase/f1` y no traía doc 17 ni R0. Merge sin reset.
- Dos conflictos resueltos conservando ambos: `CLAUDE.md` y `docs/CLAUDE_NEXT.md` (aviso UX arriba; R0 como
  antecedente completado).

## 2. U0 — recorrido real de Nutrición (emulador, versión anterior a U1)
Tarea: Nutrición → «+» Desayuno → buscar «yogur» → producto de Open Food Facts → cantidad → añadir → borrar → deshacer.

| Paso | Toques | Resultado |
|---|---|---|
| Inicio → diario | 1 | YA EXISTE: diario por comidas con «+» en cada comida |
| «+» Desayuno → «Añadir alimento» | 1 | YA EXISTE: buscar, escáner, Recientes/Favoritos/Mis alimentos, introducir código, crear alimento, registro rápido. Destino visible («Hoy · Desayuno») |
| Buscar en línea | escribir + 1 | YA EXISTE. La búsqueda en línea es explícita (privacidad); con Intro del teclado también |
| Elegir producto → hoja de cantidad | 1 | YA EXISTE: ración/g, valores calculados antes de guardar, destino y fecha, fuente OFF |
| Añadir | 1 | YA EXISTE: vuelve al diario con el total |
| Repetir desde Recientes | 3 en total | YA EXISTE |
| Borrar → «Deshacer» | 2 | YA EXISTE y **funciona** (comprobado: restaura la fila) |

Fricciones encontradas (MEJORAR):
1. El botón final decía «Añadir al diario» aunque el destino era Desayuno.
2. Cantidad solo por teclado; el diseño propone −/+.
3. Alimentos guardados mostraban «por 100 g · Open Food Facts» **sin sus kcal**, aunque se conocen.
4. Con texto buscado y nada guardado, un párrafo largo empujaba los resultados en línea a media pantalla; además
   cada resultado repetía «Open Food Facts» (ya es el título de la sección).
5. El «+» de cada comida cambiaba de sitio cuando la comida tenía alimentos (aparecía la flecha de plegar a su derecha).
6. El resumen del día ocupa media pantalla antes de las comidas (Cena queda fuera sin desplazar). **No cambiado**: propuesta abajo.

No se puede mostrar kcal en la lista de resultados en línea: el índice de búsqueda de OFF no devuelve nutrientes
(comprobado con una petición real); pedirlos producto a producto rompería los límites. Se mantiene «Valores al abrir».

## 3. U1 implementado
| # | Cambio | Archivo |
|---|---|---|
| 1 | Botón «Añadir a Desayuno/Comida/…» según el destino elegido (sin destino: «Añadir al diario») | `ui/PortionScreen.kt` |
| 2 | Botones −/+ junto a la cantidad: paso 1 ración o 10 g/ml, ajustan al múltiplo, nunca 0 ni más del límite | `data/NutritionCalc.kt` (`steppedQuantity`), `ui/PortionScreen.kt`, `ui/NutritionUi.kt` (ranura `trailing` en `GlassNumberField`), `res/drawable/ic_remove.xml` |
| 3 | Fila de alimento guardado: «103 kcal · por 100 g» con fuente en el detalle; sin dato, «kcal sin indicar» (nunca 0). Preparación «sin indicar» ya no se repite | `ui/FoodSearchScreen.kt` |
| 4 | Con búsqueda escrita: una línea «Nada guardado coincide»; resultados OFF sin la fuente repetida | `ui/FoodSearchScreen.kt` |
| 5 | «+» siempre en el borde derecho de cada comida; plegar a su izquierda | `ui/NutritionScreen.kt` |

## 4. Pruebas
| Comprobación | Resultado |
|---|---|
| `testDebugUnitTest` | **PASS: 111 tests, 0 fallos** (106 + 5 nuevos en `QuantityStepTest`) |
| `assembleDebug` | PASS |
| `lintDebug` | PASS: **0 errores**, mismos 9 avisos y 1 sugerencia que en R0 (ninguno nuevo) |
| Instrumentadas tras U1 | **NO EJECUTADO** (último OK: 53/53 en R0, antes de U1) |
| Capturas «después» | **NO EJECUTADO**: el emulador quedó inutilizable (abajo) |
| Instalación en el móvil (`install -r`, datos conservados) | PASS: abre en 0,85 s, sin cierres en el registro |

Capturas «antes» (Pixel 9 API 36, emulador): `quality/evidence/u0/antes-*.png`.

**Entorno:** a la vez estaba abierto otro emulador con otra app (`com.mg.matchup`) que mantenía la CPU al 100 % y
solo 0,9 GB de RAM libres. El emulador de pruebas mostraba ANR al arrancar («Waited 5001ms for FocusEvent»);
se comprobó que la app estaba inactiva (0 % CPU, 0 fotogramas en reposo) y en el móvil arranca normal.
No se tocó el otro emulador.

## 5. Qué ver en el móvil
1. Nutrición → «+» de una comida → Recientes: cada alimento guardado muestra sus kcal y la base.
2. Abrir un alimento: botones − y + junto a la cantidad; el botón inferior dice «Añadir a <comida>».
3. Cambiar el destino a Cena: el botón pasa a «Añadir a Cena».
4. Con un alimento en una comida, el «+» sigue en el mismo sitio que en las comidas vacías.
5. Buscar algo que no tengas guardado: una sola línea y los resultados en línea más arriba.

## 6. Pendiente (siguiente sesión)

### 6.0 Calendario visual en la parte superior — IMPLEMENTADO (02-12-2026, pendiente de revisión)
Hecho: componente `feature/tracking/DayStrip.kt` (`DayStrip` + cuentas puras `DayStripDays`).
- Cabecera con mes y año del día elegido («Diciembre 2026»), «Hoy» (solo si no es hoy) e icono de calendario mensual
  (`DatePickerSheet`, sin días futuros).
- Tira horizontal: inicial del día + número grande; hoy a la derecha, se desliza hacia atrás (≥ 730 días; crece si se
  elige una fecha más antigua desde el calendario). Elegido en champán; hoy con borde. Sin días futuros.
- Accesible: cada día lee la fecha completa («miércoles 2 de diciembre de 2026, hoy»), rol pestaña con estado
  seleccionado, 48 dp mínimo, color y desplazamiento sin animación con movimiento reducido.
- Sustituye a las flechas en **Nutrición** (Diario y Recetas, mismo selector), **Salud** e **Hidratación**
  (`DaySelector` ahora delega en `DayStrip`; llamadas sin cambios). Se eliminó `DateBar` y 3 textos sin uso.
- Pruebas: `DayStripTest` (6: orden, cambio de mes/año, bisiesto, inverso índice↔fecha, sin futuro, textos es-ES).
  Unitarias 117/117 PASS; lint 0 errores y mismos 9 avisos + 1 sugerencia; `assembleDebug` y compilación de
  instrumentadas PASS. Capturas: `quality/evidence/u0/despues-01-tira-nutricion.png`, `despues-02-tira-dia-anterior.png`,
  `despues-03-tira-salud.png` (Pixel 9 API 36).
- NO hecho (propuesta, decidir): **marca en días con registros** (requiere consulta de días con datos por módulo;
  no se inventa); **Sueño** y **Progreso** no tienen vista por día (listas y periodos de 7 días): añadir la tira allí
  cambiaría su modelo, se propone aparte. Sin probar: TalkBack real, fuente al 200 %, medianoche.

Requisito original:
Petición del 02-12-2026. Sustituir la navegación de día «‹ Hoy ›» (que obliga a ir día a día con flechas y muestra
«Hoy/Ayer/lunes») por una **tira de calendario horizontal** arriba, visible y rápida:
- Fila de días con **número grande** y día de la semana pequeño (p. ej. `L 30 · M 1 · X 2`), el día elegido resaltado
  en champán y hoy marcado; se desplaza con el dedo hacia días anteriores sin pulsar uno a uno.
- Un toque elige el día. Acceso a un **calendario mensual** (icono) para saltar lejos; botón para volver a hoy.
- Indicador discreto en los días que tienen registros (solo datos reales; nada inventado).
- Días futuros: deshabilitados donde no tenga sentido registrar.
- Pantallas: **Nutrición** (diario, también Recetas/Tendencias si dependen de fecha), **Salud**, **Hidratación**,
  **Sueño** y **Progreso** (periodos). Un único componente reutilizable en `core/designsystem` sustituyendo a los
  selectores actuales: `DaySelector` en `feature/tracking/TrackingUi.kt:167` (Salud, Hidratación, Sueño) y el
  selector propio del diario en `feature/nutrition/ui/NutritionScreen.kt` (~línea 220). Reutilizar `DatePickerSheet`
  (`TrackingUi.kt:375`) para el salto mensual. Sin cambiar datos ni esquema.
- Accesible: cada día con descripción completa («martes 1 de diciembre, con registros»), objetivo táctil 48 dp,
  movimiento reducido respetado, fuente al 200 %.
- Pruebas: cambio de mes/año, medianoche y zona, día seleccionado conservado al volver, sin registros duplicados.

### 6.1 Resto — ver §7–§10 (cierre del 02-12-2026)

## 7. Cierre U0/U1 — pruebas
Emulador Pixel 9 API 36 propio (puerto 5556); el emulador del usuario y el móvil no se tocaron. Las instrumentadas se
limitaron con `ANDROID_SERIAL=emulator-5556` (desinstalan la app al terminar: nunca en el móvil).

| Comprobación | Resultado |
|---|---|
| `testDebugUnitTest` | **PASS 117/117** |
| `lintDebug` | PASS: 0 errores; mismos 9 avisos + 1 sugerencia (ninguno nuevo) |
| `assembleDebug` | PASS |
| `connectedDebugAndroidTest` (53) | **PASS 53/53** tras repetir. 1.ª pasada 48/53: 4 `NavigationTest` y 1 `ExercisePickerFlowTest` por entorno (carga 26, diálogo ANR de *System UI* tapando la ventana, RAM del anfitrión 0,8 GB libres). Repetidas con carga < 3: pasan sin tocar código |
| Migraciones 1→6 y persistencia (`MigrationTest`, `MigrationV3–V6Test`, `FitnessDatabaseTest`, `ProfilePersistenceTest`, repositorios) | PASS (incluidas en las 53) |
| Persistencia manual | PASS: tras `force-stop` los pasos, agua, sueño, peso, rutina, historial y diario siguen ahí |
| Recuperación de sesión | PASS: matar la app con 1 serie hecha y descanso en marcha → «Continuar sesión» conserva serie, tiempo y descanso |
| Fuente al 200 % (tira de días) | PASS: celdas crecen, sin cortes; mes y calendario legibles |
| TalkBack real, API 28, medianoche/zona, cámara física | NO EJECUTADO |

**ANR en el emulador** («Waited 5001ms for FocusEvent»): aparece en arranque en frío con el anfitrión saturado
(dos emuladores, RAM del invitado 173 MB libres y 736 MB en swap, 95 % CPU de sistema). La app no aparece en el
consumo de CPU, no hay crash en el registro y en el móvil arranca en 0,5 s (`am start -W`, 535 ms). Se cambió el
emulador a GPU de anfitrión y se pararon los demonios Gradle (de 0,8 a 2,4 GB libres). Se considera entorno; vigilar
el arranque en frío en el móvil.

## 8. Recorrido U0 del resto de módulos (usuario real, datos «Prueba»)
| Módulo | Tarea | Resultado | Fricción |
|---|---|---|---|
| Entrenar | Crear rutina → 2 ejercicios del catálogo → 40 kg → guardar | YA EXISTE, funciona. Editor abierto Liquid Glass como la referencia aprobada | — |
| Entrenar | Iniciar → completar serie → descanso −15/+15/Omitir | Funciona; volumen correcto (40×8 = 320 kg) | Serie 2 queda «—» kg aunque la 1 tenga 40 (son los valores planificados) → propuesta P3 |
| Entrenar | Detalle de rutina | Funciona | Descanso «120 s» mientras editor y sesión usan «2:00» → **corregido** |
| Entrenar | Matar app y reanudar | Funciona | La tarjeta «Sesión en curso» está al final de Inicio (hay que desplazar) → propuesta P2 |
| Entrenar | Finalizar parcial → resumen → historial | Funciona (aviso de series pendientes) | — |
| Hidratación | +250 → deshacer visible → registros del día | Funciona | «Manual · Registro manual» repite la idea (mismo patrón de fuente que Salud/Progreso; se mantiene) |
| Sueño | Registrar noche 23:00→07:00 «Bien» | Funciona: 8 h 00 min, media 7 días | El campo «Inicio» coincidía con la pestaña Inicio del menú justo debajo → **corregido a «Acostarse»** |
| Salud | Registrar 6.500 pasos | Funciona; se ve en Inicio | — |
| Progreso | Registrar 70,5 kg | Funciona («Añade un segundo registro para ver la tendencia») | — |
| Perfil | Nombre y metas | Funciona | «Hidratos» frente a «Carbohidratos» en Nutrición → **corregido** |
| Nutrición | Buscar en línea → ración −/+ → «Añadir a Desayuno» | Funciona: 2 raciones = 258 kcal, «+» fijo | «Nada guardado coincide. Prueba «Buscar en línea».» seguía con los resultados en línea ya debajo → **corregido** |
| Inicio | Comparar con `design/references/cards-layout-user-approved.webp` y `liquid-glass/approved-menu.webp` | Coherente: 2 columnas, fotos, dock de cristal, tarjeta de próximo entrenamiento | «Ver rutinas» sobre la foto con poco contraste → propuesta P5 |

## 9. Correcciones aplicadas en el cierre (menores, verificadas en pantalla)
| # | Cambio | Archivo | Captura |
|---|---|---|---|
| 1 | Detalle de rutina: «Descanso 2:00» (o «1:30–2:00») con `formatClock` | `training/ui/RoutineDetailScreen.kt` | `u0-23-detalle-rutina-descanso.png` |
| 2 | Sueño: «Acostarse» / «Despertar» | `res/values/strings_f1.xml` (`sleep_start`) | `u0-41-sueno-form.png` |
| 3 | Perfil: «Carbohidratos» | `strings_f1.xml` (`goal_carbs`) | — |
| 4 | Búsqueda: tras buscar en línea solo «Nada guardado coincide.» | `nutrition/ui/FoodSearchScreen.kt`, `strings_nutrition.xml` | `u0-92-resultados.png` |

Capturas del recorrido: `quality/evidence/u0/u0-*.png` (Entrenar 10–23, Hidratación 30–31, Sueño 40–42, Salud 50–51,
Progreso 60–62, Perfil 70, Inicio 80–81, Nutrición 90–95).

## 10. Propuestas (decidir antes de la siguiente etapa)
**P1 — Resumen compacto de Nutrición (pedido).** Hoy las comidas empiezan a 2/3 de pantalla (`u0-94-diario.png`) y
con fuente al 200 % no aparecen (`u0-95`). Propuesta, sin datos nuevos:
- Una sola fila de resumen: anillo pequeño (solo si hay objetivo) + «258 kcal» + «quedan X» y debajo los tres macros
  en línea («P 9,8 · C 9,8 · G 27 g»). Sin objetivo: una línea «Sin objetivo · Configurar» en vez del bloque de dos líneas.
- Toque en el resumen despliega el detalle actual (estado guardado), para no perder información.
- Pestañas Diario/Recetas/Tendencias justo bajo la tira de días; resumen debajo de las pestañas solo en Diario.
- Resultado esperado: Desayuno y Comida visibles sin desplazar en un Pixel 9; con 200 % el resumen ocupa ~1 pantalla menos.

**P2 — «Sesión en curso» arriba en Inicio** (sobre las categorías) mientras haya una sesión abierta; desaparece al terminar.

**P3 — Arrastrar carga en sesión:** al completar una serie, proponer su kg en la siguiente serie vacía del mismo ejercicio
(solo si está vacía; editable). Cambia comportamiento de sesión: requiere aprobación.

**P4 — Marcas en la tira de días** para días con registros (Nutrición, Hidratación, Salud), con una consulta por rango.
**Sueño/Progreso**: mantener sus listas/periodos; no añadir la tira.

**P5 — Contraste de «Ver rutinas»** sobre la foto de la tarjeta de próximo entrenamiento (fondo de cristal o botón tonal).

**Siguiente etapa recomendada (U2, pequeña):** P1 + P2 + P5 (presentación, sin cambiar datos) y P4 si se aprueba.
P3 aparte. Después, decisiones R0 abiertas (User-Agent de OFF con URL del repositorio, foto de Nutrición).
