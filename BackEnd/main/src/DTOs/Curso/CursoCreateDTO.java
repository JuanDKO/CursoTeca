package DTOs.Curso;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import java.util.List;

public class CursoCreateDTO {
    private String nombre;
    private float precio;
    private String duracion;

    //PROVISIONAL
    @JsonManagedReference
    private List<Long> cursosRequeridosID;
}
