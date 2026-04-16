package Mappers;

import DTOs.Alumno.AlumnoDTO;
import DTOs.Cliente.ClienteCreateDTO;
import DTOs.Cliente.ClienteDTO;
import clases.Alumno;
import clases.Cliente;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-15T19:39:20+0200",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24 (Oracle Corporation)"
)
@Component
public class ClienteMapperImpl implements ClienteMapper {

    @Autowired
    private CursoMapper cursoMapper;

    @Override
    public ClienteDTO toDTO(Cliente cliente) {
        if ( cliente == null ) {
            return null;
        }

        ClienteDTO clienteDTO = new ClienteDTO();

        clienteDTO.setAlumnos( alumnoListToAlumnoDTOList( cliente.getAlumnos() ) );
        clienteDTO.setId( cliente.getId() );
        clienteDTO.setNombre( cliente.getNombre() );
        clienteDTO.setNIF( cliente.getNIF() );
        clienteDTO.setCursoPedido( cursoMapper.toDTO( cliente.getCursoPedido() ) );

        return clienteDTO;
    }

    @Override
    public AlumnoDTO alumnoSinCliente(Alumno alumno) {
        if ( alumno == null ) {
            return null;
        }

        AlumnoDTO alumnoDTO = new AlumnoDTO();

        alumnoDTO.setId( alumno.getId() );
        alumnoDTO.setNombre( alumno.getNombre() );
        alumnoDTO.setApellido1( alumno.getApellido1() );
        alumnoDTO.setApellido2( alumno.getApellido2() );
        alumnoDTO.setCorreoElectronico( alumno.getCorreoElectronico() );
        alumnoDTO.setDNI( alumno.getDNI() );
        alumnoDTO.setCursosRealizados( cursoMapper.toDTOList( alumno.getCursosRealizados() ) );

        return alumnoDTO;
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

    protected List<AlumnoDTO> alumnoListToAlumnoDTOList(List<Alumno> list) {
        if ( list == null ) {
            return null;
        }

        List<AlumnoDTO> list1 = new ArrayList<AlumnoDTO>( list.size() );
        for ( Alumno alumno : list ) {
            list1.add( alumnoSinCliente( alumno ) );
        }

        return list1;
    }
}
