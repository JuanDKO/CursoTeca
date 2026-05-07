package Mappers;

import DTOs.Usuario.UsuarioCreateDTO;
import DTOs.Usuario.UsuarioDTO;
import clases.PermisoUsuario;
import clases.Usuario;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-07T18:39:01+0200",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24 (Oracle Corporation)"
)
@Component
public class UsuarioMapperImpl implements UsuarioMapper {

    @Override
    public UsuarioDTO toDTO(Usuario usuario) {
        if ( usuario == null ) {
            return null;
        }

        UsuarioDTO usuarioDTO = new UsuarioDTO();

        usuarioDTO.setId( usuario.getId() );
        usuarioDTO.setCorreoElectronico( usuario.getCorreoElectronico() );
        usuarioDTO.setContraseña( usuario.getContraseña() );
        Set<PermisoUsuario> set = usuario.getPermisos();
        if ( set != null ) {
            usuarioDTO.setPermisos( new LinkedHashSet<PermisoUsuario>( set ) );
        }

        return usuarioDTO;
    }

    @Override
    public Usuario fromCreateUpdateDTO(UsuarioCreateDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Usuario usuario = new Usuario();

        usuario.setCorreoElectronico( dto.getCorreoElectronico() );
        usuario.setContraseña( dto.getContraseña() );
        Set<PermisoUsuario> set = dto.getPermisos();
        if ( set != null ) {
            usuario.setPermisos( new LinkedHashSet<PermisoUsuario>( set ) );
        }

        return usuario;
    }

    @Override
    public void updateEntityFromDTO(UsuarioCreateDTO dto, Usuario usuario) {
        if ( dto == null ) {
            return;
        }

        usuario.setCorreoElectronico( dto.getCorreoElectronico() );
        usuario.setContraseña( dto.getContraseña() );
        if ( usuario.getPermisos() != null ) {
            Set<PermisoUsuario> set = dto.getPermisos();
            if ( set != null ) {
                usuario.getPermisos().clear();
                usuario.getPermisos().addAll( set );
            }
            else {
                usuario.setPermisos( null );
            }
        }
        else {
            Set<PermisoUsuario> set = dto.getPermisos();
            if ( set != null ) {
                usuario.setPermisos( new LinkedHashSet<PermisoUsuario>( set ) );
            }
        }
    }

    @Override
    public List<UsuarioDTO> toDTOList(List<Usuario> usuarios) {
        if ( usuarios == null ) {
            return null;
        }

        List<UsuarioDTO> list = new ArrayList<UsuarioDTO>( usuarios.size() );
        for ( Usuario usuario : usuarios ) {
            list.add( toDTO( usuario ) );
        }

        return list;
    }

    @Override
    public List<UsuarioDTO> toDTOList(Usuario[] usuarios) {
        if ( usuarios == null ) {
            return null;
        }

        List<UsuarioDTO> list = new ArrayList<UsuarioDTO>( usuarios.length );
        for ( Usuario usuario : usuarios ) {
            list.add( toDTO( usuario ) );
        }

        return list;
    }
}
