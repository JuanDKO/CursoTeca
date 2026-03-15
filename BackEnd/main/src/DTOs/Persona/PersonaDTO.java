package DTOs.Persona;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PersonaDTO {
    private long id;
    private String nombre;
    private String apellido1;
    private String apellido2;
    private String correoElectronico;
    private String DNI;
}
