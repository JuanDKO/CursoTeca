package clases;

import java.util.List;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Profesores")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Profesor extends Persona{
    //Cursos que el profesor esta cualificado para enseñar
    @ManyToMany
    @JoinTable(
        name = "profesor_curso_ensenable",
        joinColumns = @JoinColumn(name = "profesor_id"),
        inverseJoinColumns = @JoinColumn(name = "curso_id")
    )
    private List<Curso> cursosEnseñables;

    //Clases que el profesor está impartiendo actualmente
    @OneToMany(mappedBy = "profesor")
    private List<Clase> clasesActuales;
}
