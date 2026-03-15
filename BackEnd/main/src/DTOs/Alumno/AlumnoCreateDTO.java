package DTOs.Alumno;

import DTOs.Persona.PersonaCreateDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AlumnoCreateDTO extends PersonaCreateDTO {
private List<Long> cursosRealizadosID;
private Long clientePadreID;



}
