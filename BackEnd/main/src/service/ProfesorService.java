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

@Service
@Transactional
@Getter
@AllArgsConstructor
public class ProfesorService {
    private final ProfesorRepository profesorRepository;
    private final CursoRepository cursoRepository;
    private final ProfesorMapper profesorMapper;

    //GET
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

    //Get{Id}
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

    //POST
    public ProfesorDTO crear(ProfesorCreateDTO crear) {
        Profesor profesor = profesorMapper.fromCreateUpdateDTO(crear);

        if (crear.getCursosEnseñablesID() != null && !crear.getCursosEnseñablesID().isEmpty()) {
            List<Curso> cursos = cursoRepository.findAllById(crear.getCursosEnseñablesID());
            profesor.setCursosEnseñables(cursos);
        }

        Profesor guardar = profesorRepository.save(profesor);
        return profesorMapper.toDTO(guardar);
    }

    //PUT{Id}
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

    //DELETE{id}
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
