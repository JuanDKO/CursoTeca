package repositorios;

import clases.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

@Repository
public interface CursoRepository extends JpaRepository<Curso,Long> {
    
    @Modifying
    @Query(value = "DELETE FROM curso_prerrequisitos WHERE curso_id = ?1 OR prerrequisito_id = ?1", nativeQuery = true)
    void eliminarDependenciasPrerrequisitos(long id);

    @Modifying
    @Query(value = "DELETE FROM profesor_curso_ensenable WHERE curso_id = ?1", nativeQuery = true)
    void eliminarDependenciasProfesor(long id);

    @Modifying
    @Query(value = "DELETE FROM alumno_curso WHERE curso_id = ?1", nativeQuery = true)
    void eliminarDependenciasAlumno(long id);

    @Modifying
    @Query(value = "DELETE FROM clase_alumno WHERE clase_id IN (SELECT id FROM clases_activas WHERE curso_id = ?1)", nativeQuery = true)
    void eliminarAlumnosDeClasesDelCurso(long id);

    @Modifying
    @Query(value = "DELETE FROM clases_activas WHERE curso_id = ?1", nativeQuery = true)
    void eliminarDependenciasClase(long id);

    @Modifying
    @Query(value = "UPDATE clientes SET curso_pedido_id = NULL WHERE curso_pedido_id = ?1", nativeQuery = true)
    void eliminarDependenciasCliente(long id);
}
