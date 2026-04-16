package service;

import DTOs.Cliente.ClienteCreateDTO;
import DTOs.Cliente.ClienteDTO;
import Mappers.ClienteMapper;
import clases.Alumno;
import clases.Cliente;
import clases.Curso;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repositorios.AlumnoRepository;
import repositorios.ClienteRepository;
import repositorios.CursoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@Getter
@RequiredArgsConstructor
public class ClienteService {
    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final AlumnoRepository alumnoRepository;
    private final CursoRepository cursoRepository;

    //GET
    public List<ClienteDTO> listar() {
        List<Cliente> clientes = clienteRepository.findAll().stream().toList();
        return clienteMapper.toDTOList(clientes);
    }

    //Get{Id}
    public ClienteDTO listarPorId(long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
        return clienteMapper.toDTO(cliente);
    }

    //POST
    public ClienteDTO crear(ClienteCreateDTO crear) {
        Cliente cliente = clienteMapper.fromCreateUpdateDTO(crear);
        cliente.setCursoPedido(obtenerCursoPedido(crear.getCursoPedidoID()));

        Cliente guardado = clienteRepository.save(cliente);
        sincronizarAlumnos(guardado, crear.getAlumnosID());
        clienteRepository.flush();

        return listarPorId(guardado.getId());
    }

    //PUT{Id}
    public ClienteDTO update(Long id, ClienteCreateDTO dto) {
        Cliente existe = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        clienteMapper.updateEntityFromDTO(dto, existe);
        existe.setCursoPedido(obtenerCursoPedido(dto.getCursoPedidoID()));

        Cliente actual = clienteRepository.save(existe);
        sincronizarAlumnos(actual, dto.getAlumnosID());
        clienteRepository.flush();

        return listarPorId(actual.getId());
    }

    //DELETE{id}
    public void borrar(long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("El cliente de id: " + id + " no existe"));

        List<Alumno> alumnosAsignados = cliente.getAlumnos() == null
                ? List.of()
                : new ArrayList<>(cliente.getAlumnos());

        for (Alumno alumno : alumnosAsignados) {
            alumno.setClientePadre(null);
        }

        clienteRepository.delete(cliente);
    }

    private Curso obtenerCursoPedido(long cursoPedidoId) {
        if (cursoPedidoId <= 0) {
            return null;
        }

        return cursoRepository.findById(cursoPedidoId)
                .orElseThrow(() -> new RuntimeException("Curso no encontrado"));
    }

    private void sincronizarAlumnos(Cliente cliente, List<Long> alumnosIds) {
        List<Long> idsObjetivo = alumnosIds == null ? List.of() : alumnosIds;
        List<Alumno> alumnosActuales = cliente.getAlumnos() == null
                ? List.of()
                : new ArrayList<>(cliente.getAlumnos());

        for (Alumno alumno : alumnosActuales) {
            if (!idsObjetivo.contains(alumno.getId())) {
                alumno.setClientePadre(null);
            }
        }

        if (idsObjetivo.isEmpty()) {
            return;
        }

        List<Alumno> alumnosSeleccionados = alumnoRepository.findAllById(idsObjetivo);
        List<Long> idsEncontrados = alumnosSeleccionados.stream()
                .map(Alumno::getId)
                .collect(Collectors.toList());

        if (idsEncontrados.size() != idsObjetivo.size()) {
            throw new RuntimeException("Alguno de los alumnos seleccionados no existe");
        }

        for (Alumno alumno : alumnosSeleccionados) {
            alumno.setClientePadre(cliente);
        }
    }
}
