package clases;

import java.util.List;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad que representa a un profesor en la plataforma.
 * Hereda de {@link Persona}. Un profesor está cualificado para enseñar
 * ciertos cursos y puede impartir múltiples clases.
 */
@Entity
@Table(name = "Profesores")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Profesor extends Persona{
    /**
     * Lista de cursos que el profesor está cualificado para enseñar.
     */
    @ManyToMany
    @JoinTable(
        name = "profesor_curso_ensenable",
        joinColumns = @JoinColumn(name = "profesor_id"),
        inverseJoinColumns = @JoinColumn(name = "curso_id")
    )
    private List<Curso> cursosEnseñables;

    /**
     * Lista de clases que el profesor está impartiendo actualmente.
     */
    @OneToMany(mappedBy = "profesor")
    private List<Clase> clasesActuales;
}
