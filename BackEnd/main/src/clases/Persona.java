package clases;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Clase base que representa a una persona genérica en el sistema.
 * Contiene los atributos comunes compartidos por entidades como {@link Alumno} y {@link Profesor}.
 * Utiliza {@code @MappedSuperclass} para que sus atributos sean heredados por las entidades hijas en la base de datos.
 */
@Getter
@Setter
@MappedSuperclass
public class Persona {

/** Identificador único de la persona. */
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private long id;

/** Nombre de pila de la persona. */
@Column(nullable = false)
private String nombre;

/** Primer apellido de la persona. */
private String apellido1;

/** Segundo apellido de la persona (opcional). */
private String apellido2;

/** Dirección de correo electrónico de contacto. */
@Column(name = "Correo_electronico")
private String correoElectronico;

/** Documento Nacional de Identidad (DNI) u otro documento identificativo. */
private String DNI;
}
