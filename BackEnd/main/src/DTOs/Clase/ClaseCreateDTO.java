package DTOs.Clase;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClaseCreateDTO {
    private List<Long> alumnosID;
    private Long profesorID;
    private Long cursoID;
    private boolean isFinalizado;
}
