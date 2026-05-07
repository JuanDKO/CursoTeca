package service;

import DTOs.Usuario.UsuarioCreateDTO;
import DTOs.Usuario.UsuarioDTO;
import Mappers.UsuarioMapper;
import clases.Usuario;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repositorios.UsuarioRepository;

import java.util.List;

/**
 * Servicio encargado de la lógica de negocio para la gestión de {@link clases.Usuario}.
 * Permite listar, crear, modificar y eliminar cuentas de usuario con sus respectivos permisos.
 */
@Service
@Transactional
@Getter
@AllArgsConstructor
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    /**
     * Obtiene la lista de todos los usuarios.
     * @return Lista de usuarios en formato DTO.
     */
    public List<UsuarioDTO> listar() {
        List<Usuario> usuarios = usuarioRepository.findAll().stream().toList();
        return usuarioMapper.toDTOList(usuarios);
    }

    /**
     * Obtiene un usuario específico por su ID.
     * @param id Identificador del usuario.
     * @return El usuario en formato DTO.
     */
    public UsuarioDTO listarPorId(long id) {
        Usuario usuario = usuarioRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return usuarioMapper.toDTO(usuario);
    }

    /**
     * Crea un nuevo usuario en la base de datos con los permisos asignados.
     * @param crear DTO con los datos del nuevo usuario.
     * @return El usuario creado en formato DTO.
     */
    public UsuarioDTO crear(UsuarioCreateDTO crear) {
        Usuario usuario = usuarioMapper.fromCreateUpdateDTO(crear);
        Usuario guardar = usuarioRepository.save(usuario);

        return usuarioMapper.toDTO(guardar);
    }

    /**
     * Actualiza los datos de un usuario existente (correo, contraseña o permisos).
     * @param id Identificador del usuario.
     * @param dto DTO con los datos actualizados.
     * @return El usuario actualizado en formato DTO.
     */
    public UsuarioDTO update(Long id, UsuarioCreateDTO dto) {
        Usuario existe = usuarioRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuarioMapper.updateEntityFromDTO(dto,existe);

        Usuario actual = usuarioRepository.save(existe);
        return usuarioMapper.toDTO(actual);
    }

    /**
     * Elimina un usuario del sistema.
     * @param id Identificador del usuario a eliminar.
     */
    public void borrar(long id){
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("El usuario de id: " + id + " no existe");
        }
        else {
            usuarioRepository.deleteById(id);
        }
    }
}
