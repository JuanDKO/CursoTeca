package Mappers;

import DTOs.Cliente.ClienteCreateDTO;
import DTOs.Cliente.ClienteDTO;
import clases.Cliente;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-03-15T16:53:06+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24 (Oracle Corporation)"
)
@Component
public class ClienteMapperImpl implements ClienteMapper {

    @Autowired
    private AlumnoMapper alumnoMapper;
    @Autowired
    private CursoMapper cursoMapper;

    @Override
    public ClienteDTO toDTO(Cliente cliente) {
        if ( cliente == null ) {
            return null;
        }

        ClienteDTO clienteDTO = new ClienteDTO();

        clienteDTO.setId( cliente.getId() );
        clienteDTO.setNombre( cliente.getNombre() );
        clienteDTO.setNIF( cliente.getNIF() );
        clienteDTO.setAlumnos( alumnoMapper.toDTOList( cliente.getAlumnos() ) );
        clienteDTO.setCursoPedido( cursoMapper.toDTO( cliente.getCursoPedido() ) );

        return clienteDTO;
    }

    @Override
    public Cliente fromCreateUpdateDTO(ClienteCreateDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Cliente cliente = new Cliente();

        cliente.setNombre( dto.getNombre() );
        cliente.setNIF( dto.getNIF() );

        return cliente;
    }

    @Override
    public void updateEntityFromDTO(ClienteCreateDTO dto, Cliente cliente) {
        if ( dto == null ) {
            return;
        }

        cliente.setNombre( dto.getNombre() );
        cliente.setNIF( dto.getNIF() );
    }

    @Override
    public List<ClienteDTO> toDTOList(List<Cliente> clientes) {
        if ( clientes == null ) {
            return null;
        }

        List<ClienteDTO> list = new ArrayList<ClienteDTO>( clientes.size() );
        for ( Cliente cliente : clientes ) {
            list.add( toDTO( cliente ) );
        }

        return list;
    }

    @Override
    public List<ClienteDTO> toDTOList(Cliente[] clientes) {
        if ( clientes == null ) {
            return null;
        }

        List<ClienteDTO> list = new ArrayList<ClienteDTO>( clientes.length );
        for ( Cliente cliente : clientes ) {
            list.add( toDTO( cliente ) );
        }

        return list;
    }
}
