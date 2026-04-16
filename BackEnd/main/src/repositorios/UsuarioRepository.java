package repositorios;

import clases.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario,Long> {
    java.util.Optional<Usuario> findFirstByOrderByIdAsc();
    java.util.Optional<Usuario> findByCorreoElectronicoIgnoreCase(String correoElectronico);
}
