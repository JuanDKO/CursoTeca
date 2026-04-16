package repositorios;

import clases.Alumno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface AlumnoRepository extends JpaRepository<Alumno, Long> {

    @Modifying
    @Query(value = "DELETE FROM clase_alumno WHERE alumno_id = ?1", nativeQuery = true)
    void eliminarDeClases(long id);

    @Modifying
    @Query(value = "DELETE FROM alumno_curso WHERE alumno_id = ?1", nativeQuery = true)
    void eliminarCursosRealizados(long id);
}
