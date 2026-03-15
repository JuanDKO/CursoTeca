package DTOs.Cliente;

import DTOs.Alumno.AlumnoDTO;
import DTOs.Curso.CursoDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClienteDTO {
    private long id;
    private String nombre;
    private String NIF;
    private List<AlumnoDTO> alumnos;
    private CursoDTO cursoPedido;
}
