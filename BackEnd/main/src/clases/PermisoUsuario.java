package clases;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Enumeración que define los diferentes permisos y roles disponibles en el sistema.
 * Se divide en módulos (Cursos, Profesores, Alumnos, Clases, Clientes, Cuentas)
 * y acciones (Ver, Crear, Editar, Borrar).
 */
public enum PermisoUsuario {
    VER_CURSOS("Cursos", "Ver"),
    CREAR_CURSOS("Cursos", "Crear"),
    EDITAR_CURSOS("Cursos", "Editar"),
    BORRAR_CURSOS("Cursos", "Borrar"),
    VER_PROFESORES("Profesores", "Ver"),
    CREAR_PROFESORES("Profesores", "Crear"),
    EDITAR_PROFESORES("Profesores", "Editar"),
    BORRAR_PROFESORES("Profesores", "Borrar"),
    VER_ALUMNOS("Alumnos", "Ver"),
    CREAR_ALUMNOS("Alumnos", "Crear"),
    EDITAR_ALUMNOS("Alumnos", "Editar"),
    BORRAR_ALUMNOS("Alumnos", "Borrar"),
    VER_CLASES("Clases", "Ver"),
    CREAR_CLASES("Clases", "Crear"),
    EDITAR_CLASES("Clases", "Editar"),
    BORRAR_CLASES("Clases", "Borrar"),
    VER_CLIENTES("Clientes", "Ver"),
    CREAR_CLIENTES("Clientes", "Crear"),
    EDITAR_CLIENTES("Clientes", "Editar"),
    BORRAR_CLIENTES("Clientes", "Borrar"),
    VER_CUENTAS("Cuentas", "Ver"),
    CREAR_CUENTAS("Cuentas", "Crear"),
    EDITAR_CUENTAS("Cuentas", "Editar"),
    BORRAR_CUENTAS("Cuentas", "Borrar");

    /** Módulo al que pertenece el permiso. */
    private final String modulo;
    /** Acción que permite realizar. */
    private final String accion;

    /**
     * Constructor del permiso.
     * @param modulo Nombre del módulo.
     * @param accion Acción permitida.
     */
    PermisoUsuario(String modulo, String accion) {
        this.modulo = modulo;
        this.accion = accion;
    }

    /**
     * Obtiene el módulo de este permiso.
     * @return El nombre del módulo.
     */
    public String getModulo() {
        return modulo;
    }

    /**
     * Obtiene la acción de este permiso.
     * @return El nombre de la acción.
     */
    public String getAccion() {
        return accion;
    }

    /**
     * Comprueba si un conjunto de permisos contiene un permiso específico.
     * @param permisos Conjunto de permisos del usuario.
     * @param permiso Permiso a verificar.
     * @return {@code true} si lo contiene, {@code false} en caso contrario.
     */
    public static boolean tiene(Set<PermisoUsuario> permisos, PermisoUsuario permiso) {
        return permisos != null && permiso != null && permisos.contains(permiso);
    }

    /**
     * Combina múltiples permisos individuales en un conjunto (Set).
     * @param permisos Array de permisos a combinar.
     * @return Un Set con los permisos combinados.
     */
    public static Set<PermisoUsuario> combinar(PermisoUsuario... permisos) {
        if (permisos == null || permisos.length == 0) {
            return EnumSet.noneOf(PermisoUsuario.class);
        }
        return EnumSet.copyOf(Arrays.asList(permisos));
    }

    /**
     * Genera un conjunto con todos los permisos disponibles (útil para administradores).
     * @return Un Set con todos los permisos de la enumeración.
     */
    public static Set<PermisoUsuario> permisosAdministrador() {
        return EnumSet.allOf(PermisoUsuario.class);
    }

    /**
     * Genera un conjunto de permisos de solo lectura para todos los módulos excepto cuentas.
     * @return Un Set con permisos básicos de visualización.
     */
    public static Set<PermisoUsuario> permisosSoloLecturaSinCuentas() {
        return EnumSet.of(VER_CURSOS, VER_PROFESORES, VER_ALUMNOS, VER_CLASES, VER_CLIENTES);
    }

    public static boolean tieneAlgunPermisoEdicion(Set<PermisoUsuario> permisos) {
        if (permisos == null) return false;
        return permisos.stream().anyMatch(p -> !p.accion.equals("Ver"));
    }

    public static boolean tieneAlgunPermisoGestion(Set<PermisoUsuario> permisos, String modulo) {
        if (permisos == null) return false;
        return permisos.stream()
                .anyMatch(p -> p.modulo.equals(modulo) && !p.accion.equals("Ver"));
    }

    public static List<String> accionesDeModulo(Set<PermisoUsuario> permisos, String modulo) {
        if (permisos == null) return List.of();
        return permisos.stream()
                .filter(p -> p.modulo.equals(modulo))
                .map(PermisoUsuario::getAccion)
                .collect(Collectors.toList());
    }

    public static List<String> modulosConPermisos(Set<PermisoUsuario> permisos) {
        if (permisos == null) return List.of();
        return List.of("Cursos", "Profesores", "Alumnos", "Clases", "Clientes", "Cuentas").stream()
                .filter(modulo -> !accionesDeModulo(permisos, modulo).isEmpty())
                .collect(Collectors.toList());
    }

    public static String resumen(Set<PermisoUsuario> permisos) {
        if (permisos == null || permisos.isEmpty()) {
            return "Sin permisos";
        }

        List<String> modulos = new ArrayList<>();
        for (String modulo : List.of("Cursos", "Profesores", "Alumnos", "Clases", "Clientes", "Cuentas")) {
            List<String> acciones = accionesDeModulo(permisos, modulo);
            if (!acciones.isEmpty()) {
                modulos.add(modulo + ": " + acciones.stream()
                        .map(String::toLowerCase)
                        .collect(Collectors.joining(", ")));
            }
        }

        return String.join(" | ", modulos);
    }
}
