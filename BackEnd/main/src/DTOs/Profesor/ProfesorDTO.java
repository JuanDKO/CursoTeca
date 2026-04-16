package DTOs.Profesor;

import DTOs.Curso.CursoDTO;
import DTOs.Persona.PersonaDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProfesorDTO extends PersonaDTO {
    private List<CursoDTO> cursosEnseñables;
    private List<String> clasesActuales;
}
