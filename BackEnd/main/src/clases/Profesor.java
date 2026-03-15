package clases;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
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
    private Curso[] cursosEnseñables;

}
