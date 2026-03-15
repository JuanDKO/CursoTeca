package Mappers;

import DTOs.Cliente.ClienteCreateDTO;
import DTOs.Cliente.ClienteDTO;
import clases.Alumno;
import clases.Cliente;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = { AlumnoMapper.class, CursoMapper.class })
public interface ClienteMapper {
    // Metodo de lectura[GET](Entidad a DTO)
    ClienteDTO toDTO(Cliente cliente);

    // Mapeo de creación[POST](DTO a Entidad)
    Cliente fromCreateUpdateDTO(ClienteCreateDTO dto);

    // Mapeo de actualización[PUT] (DTO a Entidad existente)
    void updateEntityFromDTO(ClienteCreateDTO dto, @MappingTarget Cliente cliente);

    // Mapeo de listas y arrays
    List<ClienteDTO> toDTOList(List<Cliente> clientes);

    List<ClienteDTO> toDTOList(Cliente[] clientes);
}
