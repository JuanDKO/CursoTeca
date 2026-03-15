package DTOs.Cliente;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClienteCreateDTO {
    private String nombre;
    private String NIF;
    private List<Long> alumnosID;
    private long cursoPedidoID;
}
