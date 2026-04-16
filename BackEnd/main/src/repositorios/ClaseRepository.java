package repositorios;

import clases.Clase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ClaseRepository extends JpaRepository<Clase, Long> {

    @Modifying
    @Query(value = "DELETE FROM clase_alumno WHERE clase_id = ?1", nativeQuery = true)
    void eliminarAlumnosDeClase(long id);
}
