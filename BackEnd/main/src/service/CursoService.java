package service;

import DTOs.Alumno.AlumnoCreateDTO;
import DTOs.Alumno.AlumnoDTO;
import DTOs.Curso.CursoCreateDTO;
import DTOs.Curso.CursoDTO;
import Mappers.AlumnoMapper;
import Mappers.CursoMapper;
import clases.Alumno;
import clases.Curso;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Service;
import repositorios.AlumnoRepository;
import repositorios.CursoRepository;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio encargado de la lógica de negocio para la gestión de {@link clases.Curso}.
 * Contiene operaciones para crear, consultar, modificar y borrar cursos de la plataforma.
 */
@Service
@Transactional
@Getter
@AllArgsConstructor
public class CursoService {
    private final CursoRepository cursoRepository;
    private final CursoMapper cursoMapper;

    /**
     * Obtiene la lista de todos los cursos.
     * @return Lista de cursos en formato DTO.
     */
    public List<CursoDTO> listar() {
        List<Curso> cursos = cursoRepository.findAll().stream().toList();
        return cursoMapper.toDTOList(cursos);
    }

    /**
     * Obtiene un curso específico por su ID.
     * @param id Identificador del curso.
     * @return El curso en formato DTO.
     */
    public CursoDTO listarPorId(long id) {
        Curso curso = cursoRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Alumno no encontrado"));
        return cursoMapper.toDTO(curso);
    }

    /**
     * Crea un nuevo curso con sus prerrequisitos (si los tiene).
     * @param crear DTO con los datos del curso a crear.
     * @return El curso creado en formato DTO.
     */
    public CursoDTO crear(CursoCreateDTO crear) {
        Curso curso = cursoMapper.fromCreateUpdateDTO(crear);
        
        if (crear.getCursosRequeridosID() != null && !crear.getCursosRequeridosID().isEmpty()) {
            List<Curso> requeridos = cursoRepository.findAllById(crear.getCursosRequeridosID());
            curso.setCursosRequeridos(requeridos);
        }
        
        Curso guardar = cursoRepository.save(curso);

        return cursoMapper.toDTO(guardar);
    }

    /**
     * Actualiza la información de un curso existente.
     * @param id Identificador del curso a actualizar.
     * @param dto DTO con los datos actualizados.
     * @return El curso actualizado en formato DTO.
     */
    public CursoDTO update(Long id, CursoCreateDTO dto) {
        Curso existe = cursoRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Alumno no encontrado"));

        cursoMapper.updateEntityFromDTO(dto,existe);

        if (dto.getCursosRequeridosID() != null) {
            List<Curso> requeridos = cursoRepository.findAllById(dto.getCursosRequeridosID());
            existe.setCursosRequeridos(requeridos);
        } else {
            existe.getCursosRequeridos().clear();
        }

        Curso actual = cursoRepository.save(existe);
        return cursoMapper.toDTO(actual);
    }

    /**
     * Elimina un curso y limpia dependencias (alumnos, clases, prerrequisitos, profesores).
     * @param id Identificador del curso a eliminar.
     */
    public void borrar(long id){
        if (!cursoRepository.existsById(id)) {
            throw new RuntimeException("El alumno de id: " + id + " no existe");
        }
        else {
            cursoRepository.eliminarDependenciasPrerrequisitos(id);
            cursoRepository.eliminarDependenciasProfesor(id);
            cursoRepository.eliminarDependenciasAlumno(id);
            cursoRepository.eliminarAlumnosDeClasesDelCurso(id);
            cursoRepository.eliminarDependenciasClase(id);
            cursoRepository.eliminarDependenciasCliente(id);
            cursoRepository.deleteById(id);
        }
    }
}
