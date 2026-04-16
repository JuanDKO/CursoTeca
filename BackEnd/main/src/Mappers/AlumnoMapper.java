package Mappers;

import DTOs.Alumno.AlumnoCreateDTO;
import DTOs.Alumno.AlumnoDTO;
import DTOs.Cliente.ClienteDTO;
import clases.Alumno;
import clases.Cliente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring", uses = { CursoMapper.class })
public interface AlumnoMapper {
    // Metodo de lectura[GET](Entidad a DTO)
    @Mapping(target = "cursosActuales", ignore = true)
    @Mapping(target = "clientePadre", qualifiedByName = "clienteSinAlumnos")
    AlumnoDTO toDTO(Alumno alumno);

    @Named("clienteSinAlumnos")
    @Mapping(target = "alumnos", ignore = true)
    ClienteDTO clienteSinAlumnos(Cliente cliente);

    // Mapeo de creación[POST](DTO a Entidad)
    Alumno fromCreateUpdateDTO(AlumnoCreateDTO dto);

    // Mapeo de actualización[PUT] (DTO a Entidad existente)
    void updateEntityFromDTO(AlumnoCreateDTO dto, @MappingTarget Alumno alumno);

    // Mapeo de listas y arrays
    List<AlumnoDTO> toDTOList(List<Alumno> alumnos);

}
