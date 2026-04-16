package clases;

import java.util.List;
import jakarta.persistence.*;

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
    @ManyToMany
    @JoinTable(
        name = "alumno_curso",
        joinColumns = @JoinColumn(name = "alumno_id"),
        inverseJoinColumns = @JoinColumn(name = "curso_id")
    )
    private List<Curso> cursosRealizados;

    //Cliente del cual proviene el alumno
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private Cliente clientePadre;

    //Clases en las que el alumno está inscrito
    @ManyToMany(mappedBy = "alumnos")
    private List<Clase> clasesActuales;
}
