package service;

import DTOs.Alumno.AlumnoCreateDTO;
import DTOs.Alumno.AlumnoDTO;
import DTOs.Profesor.ProfesorCreateDTO;
import DTOs.Profesor.ProfesorDTO;
import Mappers.ProfesorMapper;
import clases.Alumno;
import clases.Profesor;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Service;
import repositorios.ProfesorRepository;

import java.util.List;

@Service
@Getter
@AllArgsConstructor
public class ProfesorService {
    private final ProfesorRepository profesorRepository;
    private final ProfesorMapper profesorMapper;

    //GET
    public List<ProfesorDTO> listar() {
        List<Profesor> profesores = profesorRepository.findAll().stream().toList();
        return profesorMapper.toDTO(profesores);
    }

    //Get{Id}
    public ProfesorDTO listarPorId(long id) {
        Profesor profesor = profesorRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Alumno no encontrado"));
        return profesorMapper.toDTO(profesor);
    }

    //POST
    public ProfesorDTO crear(ProfesorCreateDTO crear) {
        Profesor profesor = profesorMapper.fromCreateUpdateDTO(crear);
        Profesor guardar = profesorRepository.save(profesor);

        return profesorMapper.toDTO(guardar);
    }

    //PUT{Id}
    public ProfesorDTO update(Long id, ProfesorCreateDTO dto) {
        Profesor existe = profesorRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Alumno no encontrado"));

        profesorMapper.updateEntityFromDTO(dto,existe);

        Profesor actual = profesorRepository.save(existe);
        return profesorMapper.toDTO(actual);
    }

    //DELETE{id}
    public void borrar(long id){
        if (!profesorRepository.existsById(id)) {
            throw new RuntimeException("El alumno de id: " + id + " no existe");
        }
        else {
            profesorRepository.deleteById(id);
        }
    }
}
