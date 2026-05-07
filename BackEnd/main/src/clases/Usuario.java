package clases;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad que representa a un usuario del sistema (para inicio de sesión y gestión).
 * Contiene credenciales de acceso y un conjunto de roles o permisos asignados.
 */
@Entity
@Table(name = "Usuarios")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Usuario {
    /** Identificador único del usuario. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    /** Correo electrónico utilizado para el inicio de sesión. */
    private String correoElectronico;

    /** Contraseña cifrada del usuario. */
    private String contraseña;

    /**
     * Conjunto de permisos asignados al usuario (ej. ADMIN, ROOT).
     * Se almacena como una colección de elementos enumerados.
     */
    @ElementCollection(targetClass = PermisoUsuario.class, fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "usuario_permisos", joinColumns = @JoinColumn(name = "usuario_id"))
    @Column(name = "permiso")
    private Set<PermisoUsuario> permisos = new HashSet<>();
}
