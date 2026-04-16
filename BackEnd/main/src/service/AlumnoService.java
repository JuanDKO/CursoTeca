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

@Service
@Transactional
@Getter
@RequiredArgsConstructor
public class AlumnoService {

    private final AlumnoRepository alumnoRepository;
    private final CursoRepository cursoRepository;
    private final ClienteRepository clienteRepository;
    private final AlumnoMapper alumnoMapper;

    //GET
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

    //Get{Id}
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

    //POST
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

    //PUT{Id}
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

    //DELETE{id}
    public void borrar(long id){
        if (!alumnoRepository.existsById(id)) {
            throw new RuntimeException("El alumno de id: " + id + " no existe");
        }
        alumnoRepository.eliminarDeClases(id);
        alumnoRepository.eliminarCursosRealizados(id);
        alumnoRepository.deleteById(id);
    }

}
