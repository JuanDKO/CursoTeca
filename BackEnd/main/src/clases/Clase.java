package clases;

import java.util.List;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad que representa una clase activa impartida por un profesor a un grupo de alumnos.
 * Una clase es una instancia de un {@link Curso} en un momento determinado.
 */
@Entity
@Table(name = "ClasesActivas")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Clase {
    /** Identificador único de la clase. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    /** 
     * Lista de alumnos que asisten a esta clase. 
     */
    @ManyToMany
    @JoinTable(
        name = "clase_alumno",
        joinColumns = @JoinColumn(name = "clase_id"),
        inverseJoinColumns = @JoinColumn(name = "alumno_id")
    )
    private List<Alumno> alumnos;

    /** Profesor responsable de impartir la clase. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profesor_id")
    private Profesor profesor;

    /** Curso o materia que se imparte en esta clase. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curso_id")
    private Curso curso;

    /** Indica si la clase (el curso lectivo) ha finalizado. */
    private boolean isFinalizado;
}
