package Mappers;

import DTOs.Profesor.ProfesorCreateDTO;
import DTOs.Profesor.ProfesorDTO;
import clases.Profesor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProfesorMapper {
    // Metodo de lectura[GET](Entidad a DTO)
    @Mapping(target = "clasesActuales", ignore = true)
    ProfesorDTO toDTO(Profesor profesor);

    // Mapeo de creación[POST](DTO a Entidad)
    Profesor fromCreateUpdateDTO(ProfesorCreateDTO dto);

    // Mapeo de actualización[PUT] (DTO a Entidad existente)
    void updateEntityFromDTO(ProfesorCreateDTO dto, @MappingTarget Profesor profesor);

    // Mapeo de listas y arrays
    List<ProfesorDTO> toDTOList(List<Profesor> profesores);

}
