package clases;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Table(name = "alumnos")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Alumno extends Persona{

    //Lista que contiene los cursos que el alumno a completado con exito
    private Curso[] cursosRealizados;
    //Cliente del cual proviene el alumno
    private Cliente clientePadre;


}
