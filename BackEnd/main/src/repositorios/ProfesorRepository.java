package repositorios;

import clases.Profesor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfesorRepository extends JpaRepository<Profesor,Long> {

    @Modifying
    @Query(value = "DELETE FROM clase_alumno WHERE clase_id IN (SELECT id FROM clases_activas WHERE profesor_id = ?1)", nativeQuery = true)
    void eliminarAlumnosDeClasesDelProfesor(long id);

    @Modifying
    @Query(value = "DELETE FROM clases_activas WHERE profesor_id = ?1", nativeQuery = true)
    void eliminarClasesDelProfesor(long id);

    @Modifying
    @Query(value = "DELETE FROM profesor_curso_ensenable WHERE profesor_id = ?1", nativeQuery = true)
    void eliminarCursosEnsenables(long id);
}
