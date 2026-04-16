package Mappers;

import DTOs.Alumno.AlumnoDTO;
import DTOs.Cliente.ClienteCreateDTO;
import DTOs.Cliente.ClienteDTO;
import clases.Alumno;
import clases.Cliente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring", uses = { CursoMapper.class })
public interface ClienteMapper {
    // Metodo de lectura[GET](Entidad a DTO)
    @Mapping(target = "alumnos", qualifiedByName = "alumnoSinCliente")
    ClienteDTO toDTO(Cliente cliente);

    @Named("alumnoSinCliente")
    @Mapping(target = "clientePadre", ignore = true)
    @Mapping(target = "cursosActuales", ignore = true)
    AlumnoDTO alumnoSinCliente(Alumno alumno);

    // Mapeo de creación[POST](DTO a Entidad)
    Cliente fromCreateUpdateDTO(ClienteCreateDTO dto);

    // Mapeo de actualización[PUT] (DTO a Entidad existente)
    void updateEntityFromDTO(ClienteCreateDTO dto, @MappingTarget Cliente cliente);

    // Mapeo de listas y arrays
    List<ClienteDTO> toDTOList(List<Cliente> clientes);

}
