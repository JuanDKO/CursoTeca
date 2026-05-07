package service;

import DTOs.Alumno.AlumnoCreateDTO;
import DTOs.Alumno.AlumnoDTO;
import Mappers.AlumnoMapper;
import clases.Alumno;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import repositorios.AlumnoRepository;

import clases.Cliente;
import clases.Curso;
import repositorios.ClienteRepository;
import repositorios.CursoRepository;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio encargado de la lógica de negocio para la gestión de {@link clases.Alumno}.
 * Permite realizar operaciones CRUD (Crear, Leer, Actualizar, Borrar) y gestiona
 * las relaciones con cursos y clientes.
 */
@Service
@Transactional
@Getter
@RequiredArgsConstructor
public class AlumnoService {

    private final AlumnoRepository alumnoRepository;
    private final CursoRepository cursoRepository;
    private final ClienteRepository clienteRepository;
    private final AlumnoMapper alumnoMapper;

    /**
     * Obtiene la lista de todos los alumnos registrados en el sistema.
     * También mapea los cursos actuales en los que el alumno está activo.
     * @return Lista de alumnos en formato DTO.
     */
    public List<AlumnoDTO> listar() {
        List<Alumno> alumnos = alumnoRepository.findAll();
        List<AlumnoDTO> dtos = alumnoMapper.toDTOList(alumnos);

        for (int i = 0; i < alumnos.size(); i++) {
            Alumno a = alumnos.get(i);
            List<String> cursosActivos = a.getClasesActuales() == null
                    ? List.of()
                    : a.getClasesActuales().stream()
                        .filter(c -> !c.isFinalizado())
                        .map(c -> c.getCurso().getNombre())
                        .collect(Collectors.toList());
            dtos.get(i).setCursosActuales(cursosActivos);
        }

        return dtos;
    }

    /**
     * Obtiene un alumno específico por su ID.
     * @param id Identificador del alumno.
     * @return El alumno en formato DTO.
     */
    public AlumnoDTO listarPorId(long id) {
        Alumno alumno = alumnoRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Alumno no encontrado"));
        AlumnoDTO dto = alumnoMapper.toDTO(alumno);

        List<String> cursosActivos = alumno.getClasesActuales() == null
                ? List.of()
                : alumno.getClasesActuales().stream()
                    .filter(c -> !c.isFinalizado())
                    .map(c -> c.getCurso().getNombre())
                    .collect(Collectors.toList());
        dto.setCursosActuales(cursosActivos);

        return dto;
    }

    /**
     * Crea un nuevo alumno en la base de datos y establece sus relaciones.
     * @param crear DTO con los datos del nuevo alumno.
     * @return El alumno creado en formato DTO.
     */
    public AlumnoDTO crear(AlumnoCreateDTO crear) {
        Alumno alumno = alumnoMapper.fromCreateUpdateDTO(crear);

        if (crear.getCursosRealizadosID() != null && !crear.getCursosRealizadosID().isEmpty()) {
            List<Curso> cursos = cursoRepository.findAllById(crear.getCursosRealizadosID());
            alumno.setCursosRealizados(cursos);
        }
        if (crear.getClientePadreID() != null) {
            Cliente cliente = clienteRepository.findById(crear.getClientePadreID())
                    .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
            alumno.setClientePadre(cliente);
        }

        Alumno guardar = alumnoRepository.save(alumno);
        return alumnoMapper.toDTO(guardar);
    }

    /**
     * Actualiza los datos de un alumno existente.
     * @param id Identificador del alumno a actualizar.
     * @param dto DTO con los nuevos datos.
     * @return El alumno actualizado en formato DTO.
     */
    public AlumnoDTO update(Long id, AlumnoCreateDTO dto) {
        Alumno existe = alumnoRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Alumno no encontrado"));

        alumnoMapper.updateEntityFromDTO(dto, existe);

        if (dto.getCursosRealizadosID() != null) {
            List<Curso> cursos = cursoRepository.findAllById(dto.getCursosRealizadosID());
            existe.setCursosRealizados(cursos);
        } else {
            existe.getCursosRealizados().clear();
        }
        if (dto.getClientePadreID() != null) {
            Cliente cliente = clienteRepository.findById(dto.getClientePadreID())
                    .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
            existe.setClientePadre(cliente);
        }

        Alumno actual = alumnoRepository.save(existe);
        return alumnoMapper.toDTO(actual);
    }

    /**
     * Elimina un alumno del sistema tras limpiar sus relaciones con clases y cursos.
     * @param id Identificador del alumno a eliminar.
     */
    public void borrar(long id){
        if (!alumnoRepository.existsById(id)) {
            throw new RuntimeException("El alumno de id: " + id + " no existe");
        }
        alumnoRepository.eliminarDeClases(id);
        alumnoRepository.eliminarCursosRealizados(id);
        alumnoRepository.deleteById(id);
    }

}
