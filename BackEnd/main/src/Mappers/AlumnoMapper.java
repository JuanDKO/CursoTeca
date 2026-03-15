package Mappers;

import DTOs.Alumno.AlumnoCreateDTO;
import DTOs.Alumno.AlumnoDTO;
import clases.Alumno;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = { CursoMapper.class, ClaseMapper.class })
public interface AlumnoMapper {
    // Metodo de lectura[GET](Entidad a DTO)
    AlumnoDTO toDTO(Alumno alumno);

    // Mapeo de creación[POST](DTO a Entidad)
    Alumno fromCreateUpdateDTO(AlumnoCreateDTO dto);

    // Mapeo de actualización[PUT] (DTO a Entidad existente)
    void updateEntityFromDTO(AlumnoCreateDTO dto, @MappingTarget Alumno alumno);

    // Mapeo de listas y arrays
    List<AlumnoDTO> toDTOList(List<Alumno> alumnos);

    List<AlumnoDTO> toDTOList(Alumno[] alumnos);

}
