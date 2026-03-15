package DTOs.Profesor;

import DTOs.Persona.PersonaCreateDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProfesorCreateDTO extends PersonaCreateDTO {
    private List<Long> cursosEnseñablesID;
}
