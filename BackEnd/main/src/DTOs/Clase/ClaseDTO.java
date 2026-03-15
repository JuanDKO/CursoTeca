package DTOs.Clase;

import DTOs.Alumno.AlumnoDTO;
import DTOs.Curso.CursoDTO;
import DTOs.Profesor.ProfesorDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClaseDTO {
    private long id;
    private List<AlumnoDTO> alumnos;
    private ProfesorDTO profesor;
    private CursoDTO curso;
    private boolean isFinalizado;
}
