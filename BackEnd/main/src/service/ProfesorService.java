package service;

import DTOs.Profesor.ProfesorCreateDTO;
import DTOs.Profesor.ProfesorDTO;
import Mappers.ProfesorMapper;
import clases.Profesor;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Service;
import repositorios.ProfesorRepository;

import clases.Curso;
import repositorios.CursoRepository;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio encargado de la lógica de negocio para la gestión de {@link clases.Profesor}.
 * Permite realizar el CRUD de profesores y la vinculación con sus cursos y clases asignadas.
 */
@Service
@Transactional
@Getter
@AllArgsConstructor
public class ProfesorService {
    private final ProfesorRepository profesorRepository;
    private final CursoRepository cursoRepository;
    private final ProfesorMapper profesorMapper;

    /**
     * Obtiene la lista de todos los profesores del sistema.
     * También mapea los nombres de las clases activas del profesor.
     * @return Lista de profesores en formato DTO.
     */
    public List<ProfesorDTO> listar() {
        List<Profesor> profesores = profesorRepository.findAll();
        List<ProfesorDTO> dtos = profesorMapper.toDTOList(profesores);

        for (int i = 0; i < profesores.size(); i++) {
            Profesor p = profesores.get(i);
            List<String> clasesActivas = p.getClasesActuales() == null
                    ? List.of()
                    : p.getClasesActuales().stream()
                        .filter(c -> !c.isFinalizado())
                        .map(c -> c.getCurso().getNombre())
                        .collect(Collectors.toList());
            dtos.get(i).setClasesActuales(clasesActivas);
        }

        return dtos;
    }

    /**
     * Obtiene un profesor específico por su ID.
     * @param id Identificador del profesor.
     * @return El profesor en formato DTO.
     */
    public ProfesorDTO listarPorId(long id) {
        Profesor profesor = profesorRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Profesor no encontrado"));
        ProfesorDTO dto = profesorMapper.toDTO(profesor);

        List<String> clasesActivas = profesor.getClasesActuales() == null
                ? List.of()
                : profesor.getClasesActuales().stream()
                    .filter(c -> !c.isFinalizado())
                    .map(c -> c.getCurso().getNombre())
                    .collect(Collectors.toList());
        dto.setClasesActuales(clasesActivas);

        return dto;
    }

    /**
     * Crea un nuevo profesor asignándole sus cursos enseñables.
     * @param crear DTO con los datos del nuevo profesor.
     * @return El profesor creado en formato DTO.
     */
    public ProfesorDTO crear(ProfesorCreateDTO crear) {
        Profesor profesor = profesorMapper.fromCreateUpdateDTO(crear);

        if (crear.getCursosEnseñablesID() != null && !crear.getCursosEnseñablesID().isEmpty()) {
            List<Curso> cursos = cursoRepository.findAllById(crear.getCursosEnseñablesID());
            profesor.setCursosEnseñables(cursos);
        }

        Profesor guardar = profesorRepository.save(profesor);
        return profesorMapper.toDTO(guardar);
    }

    /**
     * Actualiza los datos de un profesor existente.
     * @param id Identificador del profesor a actualizar.
     * @param dto DTO con los datos actualizados.
     * @return El profesor actualizado en formato DTO.
     */
    public ProfesorDTO update(Long id, ProfesorCreateDTO dto) {
        Profesor existe = profesorRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Profesor no encontrado"));

        profesorMapper.updateEntityFromDTO(dto, existe);

        if (dto.getCursosEnseñablesID() != null) {
            List<Curso> cursos = cursoRepository.findAllById(dto.getCursosEnseñablesID());
            existe.setCursosEnseñables(cursos);
        } else {
            existe.getCursosEnseñables().clear();
        }

        Profesor actual = profesorRepository.save(existe);
        return profesorMapper.toDTO(actual);
    }

    /**
     * Elimina un profesor del sistema tras limpiar sus relaciones con alumnos y clases.
     * @param id Identificador del profesor a eliminar.
     */
    public void borrar(long id){
        if (!profesorRepository.existsById(id)) {
            throw new RuntimeException("El profesor de id: " + id + " no existe");
        }
        profesorRepository.eliminarAlumnosDeClasesDelProfesor(id);
        profesorRepository.eliminarClasesDelProfesor(id);
        profesorRepository.eliminarCursosEnsenables(id);
        profesorRepository.deleteById(id);
    }
}
