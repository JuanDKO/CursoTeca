package service;

import DTOs.Alumno.AlumnoCreateDTO;
import DTOs.Alumno.AlumnoDTO;
import DTOs.Clase.ClaseCreateDTO;
import DTOs.Clase.ClaseDTO;
import Mappers.AlumnoMapper;
import Mappers.ClaseMapper;
import clases.Alumno;
import clases.Clase;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Service;
import repositorios.AlumnoRepository;
import repositorios.ClaseRepository;

import java.util.List;

@Service
@Getter
@AllArgsConstructor
public class ClaseService {
    private final ClaseRepository claseRepository;
    private final ClaseMapper claseMapper;

    //GET
    public List<ClaseDTO> listar() {
        List<Clase> clases = claseRepository.findAll().stream().toList();
        return claseMapper.toDTO(clases);
    }

    //Get{Id}
    public ClaseDTO listarPorId(long id) {
        Clase clase = claseRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Alumno no encontrado"));
        return claseMapper.toDTO(clase);
    }

    //POST
    public ClaseDTO crear(ClaseCreateDTO crear) {
        Clase clase = claseMapper.fromCreateUpdateDTO(crear);
        Clase guardar = claseRepository.save(clase);

        return claseMapper.toDTO(guardar);
    }

    //PUT{Id}
    public ClaseDTO update(Long id, ClaseCreateDTO dto) {
        Clase existe = claseRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Alumno no encontrado"));

        claseMapper.updateEntityFromDTO(dto,existe);

        Clase actual = claseRepository.save(existe);
        return claseMapper.toDTO(actual);
    }

    //DELETE{id}
    public void borrar(long id){
        if (!claseRepository.existsById(id)) {
            throw new RuntimeException("El alumno de id: " + id + " no existe");
        }
        else {
            claseRepository.deleteById(id);
        }
    }
}
