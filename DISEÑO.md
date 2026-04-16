# CursoTeca — Decisiones de Diseño UI/UX

## Paleta de colores

La selección de esos colores azules y verdes fue para dar sensacion de profesionalidad a la aplicacion.

**¿Por qué azul?**  
 Es el color más utilizado en software corporativo y educativo (Microsoft, Google Workspace, Moodle) precisamente por estas connotaciones.

**¿Por qué verde para "Nuevo"?**  
El verde tiene una asociación instintiva con **acciones afirmativas** (aceptar, crear, confirmar). Ademas este contrasta con el azul que es dominante llevando la mirada del usuario hacia el boton de "Nuevo".

---

## Distribución de pantallas


### Paneles de gestión (Cursos, Alumnos, Profesores, Clases)
Todos los paneles de gestión comparten el mismo layout por consistencia y para reducir la curva de aprendizaje del usuario:


**¿Por qué esta distribución?**
- **Barra superior fija:** El usuario siempre sabe dónde está y puede volver al inicio desde cualquier pantalla.
- **Búsqueda + Filtro arriba:** Reduce el tiempo de búsqueda al colocar los controles de filtrado antes que los datos.
- **Tabla con bordes redondeados y sombra (`dropshadow`):** Crea separación visual del fondo y aporta profundidad, siguiendo las tendencias actuales de *card-based design*.
- **Paginación abajo con contador:** Informa al usuario de cuántos registros hay y en qué página se encuentra sin interrumpir la lectura de la tabla.


## Coherencia visual

Todos los paneles emplean las **mismas clases CSS** (`.btn-volver`, `.btn-nuevo`, `.search-field`, `.table-container`, `.cursos-table`) para garantizar que:
1. El comportamiento visual sea predecible en toda la aplicación.
2. Futuros cambios de estilo se apliquen globalmente modificando un solo archivo.
3. La experiencia del usuario sea fluida al navegar entre secciones.
