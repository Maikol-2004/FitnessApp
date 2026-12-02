# UX Next — Nutrición asistida, hábitos y revisión transversal
**2 diciembre 2026** · **Código de referencia:** `fase/f1` @ `761a551` · **Rama de especificación:** `docs/fitia-ux-audit-2026-12-02`

> Este documento **no reemplaza el código existente**. Es una propuesta de evolución y una lista de pruebas para Claude Code. Revisar cualquier avance local antes de actuar. El diseño oficial sigue siendo Titanium Champagne y el primer dock Liquid Glass champán aprobado, no la identidad amarilla/blanca de Fitia. Los diagramas SVG son material nuevo de arquitectura visual, no capturas ni diseños nativos que se deban incrustar como pantalla.

## 1. Qué investigamos de Fitia (fuentes oficiales)

Fitia permite añadir alimentos a **cada comida** desde un «+» y ofrece cuatro vías: lista de texto, búsqueda, escáner (código o foto) y voz; cuando se sigue un plan, permite marcar alimentos consumidos y sumar entonces al diario. Documentación: https://fitia.app/es/ayuda/articulos/registrar-comidas-fitia/ .

Su planificador distingue **alimentos simples** de **recetas completas**, con cantidades visibles. https://fitia.app/es/ayuda/articulos/cambiar-plan-alimentos-simples-o-recetas/ .

El escaneo de plato con IA es **estimación corregible**, no medición: el usuario puede ajustar porción/detalles. https://fitia.app/es/ayuda/articulos/calcular-calorias-con-foto/ . Fitia documenta funciones premium; **no copiar su base privada, interfaz exacta, fotografías ni algoritmos** y no prometer IA sin proveedor, costes, privacidad y validación. https://fitia.app/es/funcionalidades/ .

La API pública que ya usa nuestro código es **Open Food Facts** (OFF), distinta de la base verificada propietaria de Fitia. La API pide User-Agent personalizado `app/version (URL o contacto)`; configurar con versión real y URL pública del proyecto, comprobar límites, atribución y datos incompletos. https://openfoodfacts.github.io/documentation/docs/Product-Opener/api/ y https://openfoodfacts.github.io/documentation/docs/Product-Opener/v2/search/get-search/ .

### Patrones de UX que sí aprovecharemos
1. El diario está **agrupado por desayuno/comida/merienda/cena**, cada grupo presenta lo registrado y su **+ Añadir** contextual.
2. Una sola entrada «Añadir alimento» da acceso a **Buscar**, **Escanear código**, **Mis alimentos / recientes** y **Registro rápido**; las opciones avanzadas no bloquean la acción principal.
3. Tras elegir alimento se abre una única **hoja de cantidad** con base explícita (100 g, 100 ml, ración), paso de cantidad, energía/nutrientes recalculados y **confirmación antes de añadir**.
4. Si el usuario desconoce los macros, **no se le exige introducirlos**: se muestran los aportados por una fuente real; si faltan, se deja `null`, etiqueta «Sin información» o «Datos parciales», y registro rápido con solo nombre y energía opcional cuando se conoce.
5. Favoritos, recientes, recetas e ingredientes permiten repetir con **2–3 toques**. Se distingue «Guardar receta» de «He comido una ración»: la primera acción no modifica consumo diario.
6. La app muestra **fuente** (manual, etiqueta, OFF), estado de cobertura, fecha y unidad. No se asignan nutrientes por reconocimiento textual incierto sin elección del usuario.

## 2. Estado ya implementado: no volver a hacer N1–N3

Visto en `fase/f1`:
- `feature/nutrition/ui/NutritionScreen.kt`: diario, pestañas recetas/tendencias, selector de fecha, objetivos, copiar/mover/editar/borrar, añadir alimento y registro rápido.
- `feature/nutrition/ui/FoodSearchScreen.kt`, `PortionScreen.kt`, `RecipeEditScreen.kt`, `ScannerScreen.kt`, `GoalsScreen.kt`: flujos dedicados.
- `feature/nutrition/data/NutritionRepository.kt`, `OpenFoodFacts.kt`: Room y proveedor, snapshots/cantidades.
- `quality/NUTRITION_REPORT.md` y `quality/NUTRITION_N1_1_REPORT.md`: resultados históricos, no nuevos tests. Último informe: 106 unitarias, 53 instrumentadas, Room v6 según reporte; quedan cámara física, TalkBack, API 28, medianoche y Android real sin comprobar.
- `feature/hydration/HydrationScreen.kt`: atajos 150/250/500 ml, campo personalizado, sumas, animación de relleno, lista y deshacer.
- `feature/sleep/SleepScreen.kt`: intervalos manuales, horas, calidad subjetiva, estadísticas y lista.
- `feature/training/ui/TrainingScreen.kt` y flujos relacionados: rutinas, continuar sesión, historial; los informes H2/G1/G2/V1/V2 documentan funcionalidades.

**Conclusión:** priorizar refinamiento y tests de usuario de flujos reales. No otra implementación de escáner, DAO de alimentos, editor de rutinas o módulos vacíos.

## 3. Especificación visual oficial

- Fondo grafito `#101316`; superficies oscuras `#252A2E`; champán `#D8B68A`; secundario `#E9D5B9`; texto `#F5F2ED`.
- Fotos/categorías existentes en `design/assets/photos/` y `design/polish-v2/photos/`, referencia en `design/references`; **dos tarjetas por fila**, objeto a la derecha y textos a la izquierda; contrastes y tamaños táctiles accesibles.
- Reutilizar componentes actuales `FitnessCard`, `PrimaryButton`, `GlassButton`, `GlassSegmented`, `ModuleScreen`; simplificar si aparecen controles duplicados, sin otro framework.
- Nueva propuesta visual **vectorial y editable**: `design/ux-next/nutrition-flow.svg`, `design/ux-next/wellness-flow.svg` (esquemas originales hechos para este proyecto); en Compose implementar cada elemento, no renderizar el SVG entero como UI.
- Imagen conceptual generada durante la conversación para nutrición/hidratación/sueño: solo referencia conversacional, **no declarar que el PNG se encuentra en el repositorio**.
- Nutrición: cabecera fotográfica **compacta** opcional, sin desplazar el diario más de una pantalla; priorizar selector de día y grupos de comidas.
- Estados claros: sin registros, datos parciales, guardando, red indisponible, producto no encontrado, permiso denegado, objetivos no configurados.

## 4. Refinamiento concreto de Nutrición, en orden

### N-UX1 — Descubrimiento y registro eficiente (primero medir)
- Hacer auditoría de recorrido: entrar en Nutrición → «+» de Desayuno → buscar un alimento habitual → elegir ración → confirmar → ver detalle → editar → borrar/deshacer. Medir toques, scroll y retornos; comparar visualmente contra el SVG. No asumir que falta lo que ya está.
- Ver cada comida como bloque con nombre, mini-resumen **solo si hay información completa**, filas de alimentos, y botón «+ Añadir» siempre visible. «Sin clasificar» para legados, sin inferir comida por horario.
- Unir acciones dispersas de búsqueda/local/escanear/manual/recientes bajo acceso **visible**. El selector de destino debe conservar la comida origen.
- Resultados con nombre, marca cuando disponible, base (por 100 g/ml/ración), fuente; aviso discreto si datos parciales. Sin números inventados.
- Hoja cantidad muestra multiplicación sobre la base normalizada, permite unidad compatible, ración nombrada, valor calculado **antes** de guardar; no convertir g a ml sin densidad, ni crudo a cocinado por suposición.
- «Crear alimento desde etiqueta» sencillo y reutilizable, sin exigir conocer grasa/proteína/carbohidratos; campos faltantes `null` y fuente manual.
- Acciones habituales accesibles con una mano; movimiento reducido, teclado, recuperación de borradores y TalkBack.
- Usar únicamente valores históricos reales para tendencias; no objetivos nutricionales automáticos ni juicios sobre hábitos.

### N-UX2 — Ayuda sin fingir conocimiento
- Mostrar en ficha `Fuente: Open Food Facts / Manual`, `Información nutricional incompleta`, `Datos de producto, comprueba el envase`.
- Cuando se busca «arroz», devolver **opciones con procedencia** (producto empaquetado identificable o entrada personal ya creada), no asignar espontáneamente valores promedio que no existen en nuestra BD.
- «No sé la cantidad»: permitir elegir ración conocida cuando el producto la proporcione, o guardar una nota/registro rápido sin cálculo ficticio. Una estimación por foto/voz es historia futura con aviso, confirmación y proveedor.
- Persistir snapshot de nutrientes y origen en el diario para que ediciones del catálogo no reescriban comidas históricas.
- Errores HTTP 200 con payload inválido son error recuperable, no «0 resultados»; 429/503 con reintento controlado. Respetar User-Agent y atribución OFF.

### N-UX3 — Opcionales posteriores, sujetos a decisión
- **Planificación semanal separada del consumo** (no registrar comidas hasta marcarlas realmente consumidas); reutilizar recetas existentes, generar lista de compra con cantidades y unidades, sin IA.
- Favoritos/repetición inteligente únicamente a partir de hábitos explícitamente guardados, sin personalización que obligue a cuenta o servidor.
- Foto/voz: investigación posterior de APIs, costes y privacidad; nunca presentar valores generados como exactos.
- No añadir gráficas vacías, banners con cifras ficticias ni calorías «quemadas» descontadas del diario.

## 5. Revisión transversal obligatoria (todas las categorías)

**Entrenamiento:** probar creación y edición de rutina, orden de ejercicios, pesos y unidades, series/caliente/asistidas, completar/deshacer, descansos, pausa, reanudación tras cerrar app, resumen e historial. Evaluar cantidad de toques, claridad de «Serie actual», acción de finalizar, ver «sesión anterior», y errores al guardar. Hacer cambios de UX **si mejoran una tarea medible** sin perder registros. No recrear H2/G2/V2.

**Hidratación:** atajos existentes 150/250/500, editar/eliminar/deshacer, total y meta opcional, cambios de día y zona. Candidato de mejora: recipientes personales como «mi botella 600 ml» o «mi vaso 250 ml» guardados en DataStore, solo tras verificar que no duplica opciones existentes. Gráfico semanal a partir de entradas reales, días sin datos como huecos. Recordatorios voluntarios más adelante, sin pedir notificaciones ahora.

**Sueño:** comprobar inicio/fin, cruces de medianoche y horario de verano, comparación semanal, etiquetas «manual» y notas. Candidato: acción rápida «Anoche» que rellena un borrador editable, no crea datos automáticamente. No inventar fases REM o puntuaciones; las fases solo si Health Connect las provee y permisos concedidos. Si se plantea alarma, verificar capacidades Android y no anunciarla antes de implementarla.

**Salud:** registros manuales y fuentes claras; añadir Health Connect después de auditoría de permisos y datos realmente compartidos por Mi Fitness. Un estado «No hay datos del reloj» no debe traducirse a «0 ppm».

**Progreso:** gráficos por ejercicios/periodos y datos realmente registrados; tablas accesibles para lectores de pantalla. Evitar confundir peso corporal con carga levantada.

**Perfil:** conservar nombre, unidades, metas opcionales, movimiento reducido. Temas futuros: Forest Emerald, Ocean Slate, Dusty Lavender, Rose Copper, Sandstone, Arctic Silver y Olive Stone, pero sin reemplazar Titanium Champagne de base ni dar por implementados controles que faltan.

## 6. Hitos propuestos para Claude (no repetir fases anteriores)

**U0 — Auditoría UX y regresión:** comparar implementación real con esta guía; recorrer 4 tareas por categoría con capturas y pasos, capturar el problema concreto y si existe funcionalidad equivalente; compilar/tests/lint, compatibilidad del escáner físico y API 28 cuando haya dispositivo. Entregar matriz «ya resuelto / mejora propuesta / no implementado», máximo 5 acciones de alto valor.

**U1 — Nutrición intuitiva:** ajustar solo puntos de fricción medidos del flujo contextual comida → búsqueda → cantidad → confirmar → diario; mejorar mensajes de fuente/cobertura; pruebas de proporciones, decimales, null/0, offline y recuperación. Sin dependencia nueva salvo justificación.

**U2 — Entrenamiento e hidratación:** mejoras de rapidez y claridad respaldadas por la auditoría; preservación de historial; recipientes habituales solo si se aprueban y aportan utilidad; respetar datos y animaciones.

**U3 — Sueño/salud/progreso:** historial y gráficos útiles, cruzar medianoche y fuentes bien señaladas; Health Connect como implementación independiente con permisos, sin suponer datos. No inventar métricas biomédicas.

**U4 — Apariencia, accesibilidad y rendimiento:** tokens de ocho temas, variantes/contraste, fuente 200 %, TalkBack, movimiento reducido, pruebas UI y benchmark básico de scroll/rendering; no introducir cristal caro en listas.

**U5 — Preparación y control de calidad:** exportación/backup elegidos, atribuciones, permisos de cámara/salud, flujo Android 9, pruebas físicas, criterios de publicación. Cada fase se autoriza de forma separada por el usuario.

## 7. Aceptación y evidencia

- Tareas de Nutrición terminables sin conocer macros: registrar **alimento con fuente real** y cantidad; registrar «comida rápida» con datos parciales sin obligar a inventarlos.
- Aritmética: para valor por 100 g, `nutriente_de_ración = nutriente_100g × cantidad_g / 100`; usar precisión de dominio, redondear solo presentación; conservar `null`.
- No cambiar `meal_entries` heredados por suposición; proteger migraciones Room v6 según informe, verificar versión real.
- 100 % botones visibles con acción verdadera; estados de red/cámara verificables.
- Nutrición + entrenamiento + agua + sueño editan datos y conservan cambios tras reinicio; tests de migración, regresión y ausencia de pérdida de datos.
- Fuente 200 %, teclado, navegación atrás, accesibilidad, modo movimiento reducido, Android 9 y cámara física: informar `PASS/FAIL/NO EJECUTADO` explícito, sin falsos éxitos.
- Capturas antes/después y decisión documentada para cada cambio de UX; no sustituir UI por mockups ni copiar interfaz de Fitia.
- Nunca subir información personal de nutrición/salud a GitHub.
- Para U0, dejar `quality/U0_UX_AUDIT.md`; no avanzar a U1 ni hacer push del código sin autorización del usuario.

## 8. Fuentes y enlaces internos

Fitia: https://fitia.app/es/ayuda/articulos/registrar-comidas-fitia/ · https://fitia.app/es/ayuda/articulos/calcular-calorias-con-foto/ · https://fitia.app/es/funcionalidades/  
OFF: https://openfoodfacts.github.io/documentation/docs/Product-Opener/api/ · https://openfoodfacts.github.io/documentation/docs/Product-Opener/v2/search/get-search/  
Internos: `docs/16_NUTRITION_MASTER.md`, `docs/nutrition/`, `quality/NUTRITION_N1_1_REPORT.md`, `docs/11_LIQUID_GLASS.md`, `design/nutrition-v1/manifest.json`, `design/exercises-v1/manifest.json`.

**El encargo de Claude Code para iniciar U0 se encuentra en** `docs/UX_NEXT_PROMPT.md`.
