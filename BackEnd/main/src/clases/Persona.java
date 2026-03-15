package clases;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

//Esta clase es una clase madre para la creación de 2 clases posteriores que son casi iguales
@Getter
@Setter
@MappedSuperclass //Indicamos que esta clase es una base
public class Persona {

@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private long id;

@Column(nullable = false)
private String nombre;


private String apellido1;

private String apellido2;

@Column(name = "Correo_electronico")
private String correoElectronico;
private String DNI;
}
