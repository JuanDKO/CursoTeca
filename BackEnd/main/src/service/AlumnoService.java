package service;

import DTOs.Alumno.AlumnoCreateDTO;
import DTOs.Alumno.AlumnoDTO;
import Mappers.AlumnoMapper;
import clases.Alumno;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import repositorios.AlumnoRepository;

import java.util.List;

@Service
@Getter
@RequiredArgsConstructor
public class AlumnoService {

    private final AlumnoRepository alumnoRepository;
    private final AlumnoMapper alumnoMapper;

    //GET
    public List<AlumnoDTO> listar() {
    List<Alumno> alumnos = alumnoRepository.findAll().stream().toList();
    return alumnoMapper.toDTO(alumnos);
    }

    //Get{Id}
    public AlumnoDTO listarPorId(long id) {
        Alumno alumno = alumnoRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Alumno no encontrado"));
        return alumnoMapper.toDTO(alumno);
    }

    //POST
    public AlumnoDTO crear(AlumnoCreateDTO crear) {
        Alumno alumno = alumnoMapper.fromCreateUpdateDTO(crear);
        Alumno guardar = alumnoRepository.save(alumno);

        return alumnoMapper.toDTO(guardar);
    }

    //PUT{Id}
    public AlumnoDTO update(Long id, AlumnoCreateDTO dto) {
        Alumno existe = alumnoRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Alumno no encontrado"));

        alumnoMapper.updateEntityFromDTO(dto,existe);

        Alumno actual = alumnoRepository.save(existe);
        return alumnoMapper.toDTO(actual);
    }

    //DELETE{id}
    public void borrar(long id){
        if (!alumnoRepository.existsById(id)) {
            throw new RuntimeException("El alumno de id: " + id + " no existe");
        }
        else {
            alumnoRepository.deleteById(id);
        }
    }

}
