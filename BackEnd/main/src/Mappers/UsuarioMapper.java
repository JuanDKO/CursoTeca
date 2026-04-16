package Mappers;

import DTOs.Usuario.UsuarioCreateDTO;
import DTOs.Usuario.UsuarioDTO;
import clases.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {
    //Metodo de lectura[GET](Entidad a DTO)
    UsuarioDTO toDTO(Usuario usuario);

    //Mapeo de creación[POST](DTO a Entidad)
    Usuario fromCreateUpdateDTO(UsuarioCreateDTO dto);

    //Mapeo de actualización[PUT] (DTO a Entidad existente)
    void updateEntityFromDTO(UsuarioCreateDTO dto, @MappingTarget Usuario usuario);

    //Mapeo de listas y arrays
    List<UsuarioDTO> toDTOList(List<Usuario> usuarios);
    List<UsuarioDTO> toDTOList(Usuario[] usuarios);
}
