package DTOs.Alumno;

import DTOs.Cliente.ClienteDTO;
import DTOs.Curso.CursoDTO;
import DTOs.Persona.PersonaDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AlumnoDTO extends PersonaDTO {
    private List<CursoDTO> cursosRealizados;
    private ClienteDTO clientePadre;
    private List<String> cursosActuales;
}
