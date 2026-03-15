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

@Service
@Getter
@AllArgsConstructor
public class CursoService {
    private final CursoRepository cursoRepository;
    private final CursoMapper cursoMapper;

    //GET
    public List<CursoDTO> listar() {
        List<Curso> cursos = cursoRepository.findAll().stream().toList();
        return cursoMapper.toDTO(cursos);
    }

    //Get{Id}
    public CursoDTO listarPorId(long id) {
        Curso curso = cursoRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Alumno no encontrado"));
        return cursoMapper.toDTO(curso);
    }

    //POST
    public CursoDTO crear(CursoCreateDTO crear) {
        Curso curso = cursoMapper.fromCreateUpdateDTO(crear);
        Curso guardar = cursoRepository.save(curso);

        return cursoMapper.toDTO(guardar);
    }

    //PUT{Id}
    public CursoDTO update(Long id, CursoCreateDTO dto) {
        Curso existe = cursoRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Alumno no encontrado"));

        cursoMapper.updateEntityFromDTO(dto,existe);

        Curso actual = cursoRepository.save(existe);
        return cursoMapper.toDTO(actual);
    }

    //DELETE{id}
    public void borrar(long id){
        if (!cursoRepository.existsById(id)) {
            throw new RuntimeException("El alumno de id: " + id + " no existe");
        }
        else {
            cursoRepository.deleteById(id);
        }
    }
}
