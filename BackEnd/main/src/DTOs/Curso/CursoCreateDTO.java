package DTOs.Curso;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CursoCreateDTO {
    private String nombre;
    private float precio;
    private int duracionCantidad;
    private String duracionUnidad;

    //PROVISIONAL
    @JsonManagedReference
    private List<Long> cursosRequeridosID;
}
