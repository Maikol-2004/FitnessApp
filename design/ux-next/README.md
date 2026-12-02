# UX Next · referencias visuales nuevas (2026-12-02)

Estos SVG se diseñaron expresamente para FitnessApp como **diagramas de interacción**, no como imágenes que se deban introducir en `drawable`, ni como fotografías o capturas de la app real:

- [Nutrición: diario → buscar → seleccionar cantidad](nutrition-flow.svg): tres pantallas con jerarquía, fuente de los nutrientes y confirmación de ración.
- [Hidratación, sueño y tendencias](wellness-flow.svg): acciones rápidas, historial editable, totales por fecha y estados de datos incompletos.

Identidad: fondo `#101316`, superficies `#252A2E`, champán `#D8B68A`, texto `#F5F2ED`. El layout está dibujado para explicar agrupación, contraste y densidad; **los números y alimentos son ejemplos ficticios**. Los valores no deben pasar a fixtures de producción ni a la UI como demostraciones reales.

El objetivo en Compose es reconstruir **contenedores, tipografía, barra y controles accesibles**, reutilizando los componentes propios del proyecto, no mostrar la imagen entera a pantalla completa. Las fotos reales ya disponibles están en `design/assets/photos/`, `design/polish-v2/` y las referencias históricas en `design/nutrition-v1/`; evitar duplicados. Para animaciones y menús usar `docs/08_MOTION.md`, `docs/11_LIQUID_GLASS.md`.

Los tres teléfonos en el concepto generado en ChatGPT durante este encargo **no están guardados en el repositorio**: los recursos subidos aquí son estos SVG editables y el documento `docs/18_FITIA_INSPIRED_UX_PLAN.md`.
