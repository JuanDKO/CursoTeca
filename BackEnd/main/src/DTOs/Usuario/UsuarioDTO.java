package DTOs.Usuario;

import java.util.Set;

import clases.PermisoUsuario;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioDTO {
    private long id;
    private String correoElectronico;
    private String contraseña;
    private Set<PermisoUsuario> permisos;
}
