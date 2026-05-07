package clases;

import java.util.List;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad que representa un curso ofrecido en la plataforma CursoTeca.
 * Contiene información descriptiva del curso, su duración, precio y posibles prerrequisitos.
 */
@Entity
@Table(name = "Cursos")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Curso {
    /** Identificador único del curso. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    /** Nombre descriptivo del curso. */
    private String nombre;

    /** Precio del curso. */
    private float precio;

    /** Cantidad de tiempo que dura el curso (usado junto a duracionUnidad). */
    private int duracionCantidad;

    /** Unidad de tiempo para la duración (ej. "horas", "semanas", "meses"). */
    private String duracionUnidad;

    /** Lista de cursos que deben completarse antes de poder cursar este. */
    @ManyToMany
    @JoinTable(
        name = "curso_prerrequisitos",
        joinColumns = @JoinColumn(name = "curso_id"),
        inverseJoinColumns = @JoinColumn(name = "prerrequisito_id")
    )
    private List<Curso> cursosRequeridos;
}
