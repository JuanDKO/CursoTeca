package DTOs.Curso;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CursoDTO {
    private long id;
    private String nombre;
    private float precio;
    private String duracion;

    @JsonManagedReference
    private List<CursoDTO> cursosRequeridos;
}
