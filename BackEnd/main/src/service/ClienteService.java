package service;

import DTOs.Alumno.AlumnoCreateDTO;
import DTOs.Alumno.AlumnoDTO;
import DTOs.Cliente.ClienteCreateDTO;
import DTOs.Cliente.ClienteDTO;
import Mappers.ClienteMapper;
import clases.Alumno;
import clases.Cliente;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Service;
import repositorios.ClienteRepository;

import java.util.List;

@Service
@Getter
@AllArgsConstructor
public class ClienteService {
    private final ClienteRepository ClienteRepository;
    private final ClienteMapper clienteMapper;

    //GET
    public List<ClienteDTO> listar() {
        List<Cliente> clientes = ClienteRepository.findAll().stream().toList();
        return clienteMapper.toDTO(clientes);
    }

    //Get{Id}
    public ClienteDTO listarPorId(long id) {
        Cliente cliente = ClienteRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Alumno no encontrado"));
        return clienteMapper.toDTO(cliente);
    }

    //POST
    public ClienteDTO crear(ClienteCreateDTO crear) {
        Cliente cliente = clienteMapper.fromCreateUpdateDTO(crear);
        Cliente guardar = ClienteRepository.save(cliente);

        return clienteMapper.toDTO(guardar);
    }

    //PUT{Id}
    public ClienteDTO update(Long id, ClienteCreateDTO dto) {
        Cliente existe = ClienteRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Alumno no encontrado"));

        clienteMapper.updateEntityFromDTO(dto,existe);

        Cliente actual = ClienteRepository.save(existe);
        return clienteMapper.toDTO(actual);
    }

    //DELETE{id}
    public void borrar(long id){
        if (!ClienteRepository.existsById(id)) {
            throw new RuntimeException("El alumno de id: " + id + " no existe");
        }
        else {
            ClienteRepository.deleteById(id);
        }
    }
}
