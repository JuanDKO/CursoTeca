# CursoTeca — Decisiones de Diseño UI/UX

## Paleta de colores

La paleta de CursoTeca está basada en una gama de **azules corporativos** combinados con **acentos neutros y funcionales**. Esta elección responde a varios criterios:

### Colores principales

| Color | Hex | Uso |
|-------|-----|-----|
| Azul oscuro primario | `#28547b` | Barra superior (top-bar), cabeceras de tabla |
| Azul medio | `#0a5c7a` | Cabeceras de tabla globales, gráfico de sectores 2 |
| Cian energético | `#0fb3b8` | Gráfico de barras, acento visual llamativo |
| Azul muy oscuro | `#274c5e` | Acento oscuro en gráficos |
| Gris azulado claro | `#dee8ef` | Tono neutro en gráficos |

**¿Por qué azul?**  
El azul transmite **confianza, profesionalidad y calma**, valores ideales para una aplicación educativa de gestión como CursoTeca. Es el color más utilizado en software corporativo y educativo (Microsoft, Google Workspace, Moodle) precisamente por estas connotaciones.

### Colores funcionales

| Color | Hex | Uso |
|-------|-----|-----|
| Verde | `#5cb85c` | Botón "Nuevo" (acción positiva/creación) |
| Verde oscuro hover | `#4cae4c` | Efecto hover del botón Nuevo |
| Gris claro | `#f0f4f8` | Botón "Volver" (acción neutral) |
| Blanco frío | `#f4f8fa` | Filas impares de tabla |
| Gris borde | `#ccc` | Bordes de campos de búsqueda y filtros |

**¿Por qué verde para "Nuevo"?**  
El verde tiene una asociación instintiva con **acciones afirmativas** (aceptar, crear, confirmar). Al contrastar con el azul dominante del panel, llama la atención sin resultar agresivo.

---

## Distribución de pantallas

### Panel de Inicio
- **Tarjetas de resumen (cards):** Se eligió un formato de tarjetas porque permite ver las métricas clave (nº de cursos, alumnos, etc.) de un solo vistazo sin necesidad de navegar. Es un patrón común en aplicaciones de administración tipo *dashboard*.
- **Imagen de fondo (`Inicio-Fondo.jpg`):** La pantalla de inicio usa una imagen a pantalla completa como fondo porque crea una primera impresión visual más atractiva y distingue el inicio de las pantallas de gestión.
- **Botones de navegación centrados:** Facilitan el acceso directo a las secciones principales sin necesidad de menú lateral.

### Paneles de gestión (Cursos, Alumnos, Profesores, Clases)
Todos los paneles de gestión comparten el mismo layout por consistencia y para reducir la curva de aprendizaje del usuario:

```
┌─────────────────────────────────────────┐
│         BARRA SUPERIOR (azul)           │
│  [← Volver]     Título    [+ Nuevo]     │
├─────────────────────────────────────────┤
│  [🔍 Búsqueda]          [Filtro ▼]     │
├─────────────────────────────────────────┤
│                                         │
│         TABLA DE DATOS                  │
│         (cabecera azul oscuro)          │
│                                         │
├─────────────────────────────────────────┤
│    Mostrando X-Y de Z    [< 1 2 3 >]   │
└─────────────────────────────────────────┘
```

**¿Por qué esta distribución?**
- **Barra superior fija:** El usuario siempre sabe dónde está y puede volver al inicio desde cualquier pantalla.
- **Búsqueda + Filtro arriba:** Reduce el tiempo de búsqueda al colocar los controles de filtrado antes que los datos.
- **Tabla con bordes redondeados y sombra (`dropshadow`):** Crea separación visual del fondo y aporta profundidad, siguiendo las tendencias actuales de *card-based design*.
- **Paginación abajo con contador:** Informa al usuario de cuántos registros hay y en qué página se encuentra sin interrumpir la lectura de la tabla.

---

## Tipografía y tamaños

- **Tamaño de fuente base: `14px`** — Elegido por ser el tamaño estándar de legibilidad para aplicaciones de escritorio en pantallas de resolución media.
- **Cabeceras en negrita (`font-weight: bold`)** — Refuerza la jerarquía visual, indicando claramente qué columna contiene qué datos.
- **Texto de celdas en `#333` (gris casi negro)** — Se evita el negro puro (`#000`) porque resulta demasiado duro sobre fondo claro; el gris oscuro es más agradable a la vista durante sesiones largas.

---

## Efectos visuales

- **Filas alternas (odd/even):** El uso de `#f9fbfd` en filas impares y blanco en pares (o `#f4f8fa` / transparente en otras tablas) ayuda a seguir las filas horizontalmente sin cansancio visual. Es una práctica estándar en tablas de datos.
- **`dropshadow` en contenedores de tabla:** Genera una percepción de "tarjeta flotante" que separa el contenido del fondo, mejorando la legibilidad.
- **`border-radius: 8-15px`:** Los bordes redondeados suavizan la interfaz, haciendo que el diseño parezca más moderno y amigable en comparación con los bordes rectos de estilos más antiguos.
- **Cursor `hand` en botones:** Retroalimentación visual inmediata para el usuario, indicando que el elemento es clicable.

---

## Coherencia visual

Todos los paneles emplean las **mismas clases CSS** (`.btn-volver`, `.btn-nuevo`, `.search-field`, `.table-container`, `.cursos-table`) para garantizar que:
1. El comportamiento visual sea predecible en toda la aplicación.
2. Futuros cambios de estilo se apliquen globalmente modificando un solo archivo.
3. La experiencia del usuario sea fluida al navegar entre secciones.
