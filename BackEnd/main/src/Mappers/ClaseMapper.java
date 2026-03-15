package Mappers;

import DTOs.Clase.ClaseCreateDTO;
import DTOs.Clase.ClaseDTO;
import clases.Clase;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = { AlumnoMapper.class, ProfesorMapper.class, CursoMapper.class })
public interface ClaseMapper {
    // Metodo de lectura[GET](Entidad a DTO)
    ClaseDTO toDTO(Clase clase);

    // Mapeo de creación[POST](DTO a Entidad)
    Clase fromCreateUpdateDTO(ClaseCreateDTO dto);

    // Mapeo de actualización[PUT] (DTO a Entidad existente)
    void updateEntityFromDTO(ClaseCreateDTO dto, @MappingTarget Clase clase);

    // Mapeo de listas y arrays
    List<ClaseDTO> toDTOList(List<Clase> clases);

    List<ClaseDTO> toDTOList(Clase[] clases);
}
