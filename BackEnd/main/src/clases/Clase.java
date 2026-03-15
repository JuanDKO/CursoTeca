package clases;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ClasesActivas")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Clase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    //Alumnos que atienden a esta clase

    private Alumno[] alumnos;

    //ProfesorRepository que imparte la clase
    private Profesor profesor;

    //Curso a impartir
    @Column(nullable = false)
    private Curso curso;

    //Compruba si el curso se ha finalizado
    private boolean isFinalizado;
}
