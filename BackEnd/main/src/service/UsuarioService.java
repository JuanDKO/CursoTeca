package service;

import DTOs.Alumno.AlumnoCreateDTO;
import DTOs.Alumno.AlumnoDTO;
import DTOs.Usuario.UsuarioCreateDTO;
import DTOs.Usuario.UsuarioDTO;
import Mappers.AlumnoMapper;
import Mappers.UsuarioMapper;
import clases.Alumno;
import clases.Usuario;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Service;
import repositorios.UsuarioRepository;

import java.util.List;

@Service
@Getter
@AllArgsConstructor
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    //GET
    public List<UsuarioDTO> listar() {
        List<Usuario> alumnos = usuarioRepository.findAll().stream().toList();
        return usuarioMapper.toDTO(alumnos);
    }

    //Get{Id}
    public UsuarioDTO listarPorId(long id) {
        Usuario usuario = usuarioRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Alumno no encontrado"));
        return usuarioMapper.toDTO(usuario);
    }

    //POST
    public UsuarioDTO crear(UsuarioCreateDTO crear) {
        Usuario usuario = usuarioMapper.fromCreateUpdateDTO(crear);
        Usuario guardar = usuarioRepository.save(usuario);

        return usuarioMapper.toDTO(guardar);
    }

    //PUT{Id}
    public UsuarioDTO update(Long id, UsuarioCreateDTO dto) {
        Usuario existe = usuarioRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Alumno no encontrado"));

        usuarioMapper.updateEntityFromDTO(dto,existe);

        Usuario actual = usuarioRepository.save(existe);
        return usuarioMapper.toDTO(actual);
    }

    //DELETE{id}
    public void borrar(long id){
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("El alumno de id: " + id + " no existe");
        }
        else {
            usuarioRepository.deleteById(id);
        }
    }
}
