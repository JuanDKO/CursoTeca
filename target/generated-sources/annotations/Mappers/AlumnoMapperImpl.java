package Mappers;

import DTOs.Alumno.AlumnoCreateDTO;
import DTOs.Alumno.AlumnoDTO;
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
public class AlumnoMapperImpl implements AlumnoMapper {

    @Autowired
    private CursoMapper cursoMapper;

    @Override
    public AlumnoDTO toDTO(Alumno alumno) {
        if ( alumno == null ) {
            return null;
        }

        AlumnoDTO alumnoDTO = new AlumnoDTO();

        alumnoDTO.setClientePadre( clienteSinAlumnos( alumno.getClientePadre() ) );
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
    public ClienteDTO clienteSinAlumnos(Cliente cliente) {
        if ( cliente == null ) {
            return null;
        }

        ClienteDTO clienteDTO = new ClienteDTO();

        clienteDTO.setId( cliente.getId() );
        clienteDTO.setNombre( cliente.getNombre() );
        clienteDTO.setNIF( cliente.getNIF() );
        clienteDTO.setCursoPedido( cursoMapper.toDTO( cliente.getCursoPedido() ) );

        return clienteDTO;
    }

    @Override
    public Alumno fromCreateUpdateDTO(AlumnoCreateDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Alumno alumno = new Alumno();

        alumno.setNombre( dto.getNombre() );
        alumno.setApellido1( dto.getApellido1() );
        alumno.setApellido2( dto.getApellido2() );
        alumno.setCorreoElectronico( dto.getCorreoElectronico() );

        return alumno;
    }

    @Override
    public void updateEntityFromDTO(AlumnoCreateDTO dto, Alumno alumno) {
        if ( dto == null ) {
            return;
        }

        alumno.setNombre( dto.getNombre() );
        alumno.setApellido1( dto.getApellido1() );
        alumno.setApellido2( dto.getApellido2() );
        alumno.setCorreoElectronico( dto.getCorreoElectronico() );
    }

    @Override
    public List<AlumnoDTO> toDTOList(List<Alumno> alumnos) {
        if ( alumnos == null ) {
            return null;
        }

        List<AlumnoDTO> list = new ArrayList<AlumnoDTO>( alumnos.size() );
        for ( Alumno alumno : alumnos ) {
            list.add( toDTO( alumno ) );
        }

        return list;
    }
}
