package clases;

import java.util.List;
import jakarta.persistence.*;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * Entidad que representa a un alumno en la plataforma CursoTeca.
 * Hereda los atributos básicos de la clase {@link Persona}.
 * Un alumno puede estar inscrito en varias clases y haber completado varios cursos.
 * Además, pertenece a un cliente específico (empresa o particular).
 */
@Entity
@Table(name = "alumnos")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Alumno extends Persona{

    /** 
     * Lista de cursos que el alumno ha completado con éxito.
     * Relación muchos a muchos con la entidad {@link Curso}.
     */
    @ManyToMany
    @JoinTable(
        name = "alumno_curso",
        joinColumns = @JoinColumn(name = "alumno_id"),
        inverseJoinColumns = @JoinColumn(name = "curso_id")
    )
    private List<Curso> cursosRealizados;

    /** Cliente (empresa o entidad) al que pertenece el alumno. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private Cliente clientePadre;

    /** Lista de clases en las que el alumno está inscrito actualmente. */
    @ManyToMany(mappedBy = "alumnos")
    private List<Clase> clasesActuales;
}
