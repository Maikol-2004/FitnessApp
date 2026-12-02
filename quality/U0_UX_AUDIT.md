# U0 auditoría UX + U1 Nutrición — estado al pausar (02-12-2026)

Rama **`ux/u0-u1`** (desde `r0/diagnostico` + merge de `origin/docs/fitia-ux-audit-2026-12-02`). Trabajo **a medias**:
U0 hecho solo para Nutrición; U1 con 5 cambios pequeños implementados. Sin cambios de esquema (Room sigue en v6),
dependencias, permisos ni datos.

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

### 6.0 NUEVO requisito del usuario (prioridad 1): calendario visual en la parte superior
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

### 6.1 Resto
1. Capturas «después» y suite instrumentada completa en un emulador sin otro emulador pesado abierto.
2. Revisión UX del resto (U0 transversal **NO EJECUTADO** en esta sesión): Entrenamiento (crear/editar rutina,
   series, descanso, reanudar, historial), Hidratación, Sueño, Salud, Progreso, Perfil.
3. Propuesta U1 abierta (decidir): resumen del día más compacto para que se vean las 4 comidas sin desplazar.
4. Decisiones pendientes de R0: contacto del User-Agent de OFF (doc 18 propone la URL del repositorio
   `https://github.com/Maikol-2004/FitnessApp`, sin email), foto de cabecera en Nutrición, proporción de tarjetas.
5. Sigue NO EJECUTADO: escáner con cámara física, TalkBack, API 28, medianoche/zona.
