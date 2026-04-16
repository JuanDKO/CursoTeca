package service;

import DTOs.Clase.ClaseCreateDTO;
import DTOs.Clase.ClaseDTO;
import Mappers.ClaseMapper;
import clases.Alumno;
import clases.Clase;
import clases.Curso;
import clases.Profesor;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Service;
import repositorios.AlumnoRepository;
import repositorios.ClaseRepository;
import repositorios.CursoRepository;
import repositorios.ProfesorRepository;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@Getter
@AllArgsConstructor
public class ClaseService {
    private final ClaseRepository claseRepository;
    private final CursoRepository cursoRepository;
    private final ProfesorRepository profesorRepository;
    private final AlumnoRepository alumnoRepository;
    private final ClaseMapper claseMapper;

    //GET
    public List<ClaseDTO> listar() {
        List<Clase> clases = claseRepository.findAll().stream().toList();
        return claseMapper.toDTOList(clases);
    }

    //Get{Id}
    public ClaseDTO listarPorId(long id) {
        Clase clase = claseRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Clase no encontrada"));
        return claseMapper.toDTO(clase);
    }

    //POST
    public ClaseDTO crear(ClaseCreateDTO crear) {
        Clase clase = new Clase();

        if (crear.getCursoID() != null) {
            Curso curso = cursoRepository.findById(crear.getCursoID())
                    .orElseThrow(() -> new RuntimeException("Curso no encontrado"));
            clase.setCurso(curso);
        }
        if (crear.getProfesorID() != null) {
            Profesor profesor = profesorRepository.findById(crear.getProfesorID())
                    .orElseThrow(() -> new RuntimeException("Profesor no encontrado"));
            clase.setProfesor(profesor);
        }
        if (crear.getAlumnosID() != null && !crear.getAlumnosID().isEmpty()) {
            List<Alumno> alumnos = alumnoRepository.findAllById(crear.getAlumnosID());
            clase.setAlumnos(alumnos);
        }
        clase.setFinalizado(crear.isFinalizado());

        Clase guardar = claseRepository.save(clase);
        return claseMapper.toDTO(guardar);
    }

    //PUT{Id}
    public ClaseDTO update(Long id, ClaseCreateDTO dto) {
        Clase existe = claseRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Clase no encontrada"));

        if (dto.getCursoID() != null) {
            Curso curso = cursoRepository.findById(dto.getCursoID())
                    .orElseThrow(() -> new RuntimeException("Curso no encontrado"));
            existe.setCurso(curso);
        }
        if (dto.getProfesorID() != null) {
            Profesor profesor = profesorRepository.findById(dto.getProfesorID())
                    .orElseThrow(() -> new RuntimeException("Profesor no encontrado"));
            existe.setProfesor(profesor);
        }
        if (dto.getAlumnosID() != null) {
            List<Alumno> alumnos = alumnoRepository.findAllById(dto.getAlumnosID());
            existe.setAlumnos(alumnos);
        }
        existe.setFinalizado(dto.isFinalizado());

        Clase actual = claseRepository.save(existe);
        return claseMapper.toDTO(actual);
    }

    //DELETE{id}
    public void borrar(long id){
        if (!claseRepository.existsById(id)) {
            throw new RuntimeException("La clase de id: " + id + " no existe");
        }
        claseRepository.eliminarAlumnosDeClase(id);
        claseRepository.deleteById(id);
    }
}
