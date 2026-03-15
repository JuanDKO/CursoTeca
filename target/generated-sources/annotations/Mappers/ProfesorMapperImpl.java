package Mappers;

import DTOs.Curso.CursoDTO;
import DTOs.Profesor.ProfesorCreateDTO;
import DTOs.Profesor.ProfesorDTO;
import clases.Curso;
import clases.Profesor;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-03-15T16:53:06+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24 (Oracle Corporation)"
)
@Component
public class ProfesorMapperImpl implements ProfesorMapper {

    @Override
    public ProfesorDTO toDTO(Profesor profesor) {
        if ( profesor == null ) {
            return null;
        }

        ProfesorDTO profesorDTO = new ProfesorDTO();

        profesorDTO.setId( profesor.getId() );
        profesorDTO.setNombre( profesor.getNombre() );
        profesorDTO.setApellido1( profesor.getApellido1() );
        profesorDTO.setApellido2( profesor.getApellido2() );
        profesorDTO.setCorreoElectronico( profesor.getCorreoElectronico() );
        profesorDTO.setDNI( profesor.getDNI() );
        profesorDTO.setCursosEnseñables( cursoArrayToCursoDTOList( profesor.getCursosEnseñables() ) );

        return profesorDTO;
    }

    @Override
    public Profesor fromCreateUpdateDTO(ProfesorCreateDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Profesor profesor = new Profesor();

        profesor.setNombre( dto.getNombre() );
        profesor.setApellido1( dto.getApellido1() );
        profesor.setApellido2( dto.getApellido2() );
        profesor.setCorreoElectronico( dto.getCorreoElectronico() );

        return profesor;
    }

    @Override
    public void updateEntityFromDTO(ProfesorCreateDTO dto, Profesor profesor) {
        if ( dto == null ) {
            return;
        }

        profesor.setNombre( dto.getNombre() );
        profesor.setApellido1( dto.getApellido1() );
        profesor.setApellido2( dto.getApellido2() );
        profesor.setCorreoElectronico( dto.getCorreoElectronico() );
    }

    @Override
    public List<ProfesorDTO> toDTOList(List<Profesor> profesores) {
        if ( profesores == null ) {
            return null;
        }

        List<ProfesorDTO> list = new ArrayList<ProfesorDTO>( profesores.size() );
        for ( Profesor profesor : profesores ) {
            list.add( toDTO( profesor ) );
        }

        return list;
    }

    @Override
    public List<ProfesorDTO> toDTOList(Profesor[] profesores) {
        if ( profesores == null ) {
            return null;
        }

        List<ProfesorDTO> list = new ArrayList<ProfesorDTO>( profesores.length );
        for ( Profesor profesor : profesores ) {
            list.add( toDTO( profesor ) );
        }

        return list;
    }

    protected List<CursoDTO> cursoArrayToCursoDTOList(Curso[] cursoArray) {
        if ( cursoArray == null ) {
            return null;
        }

        List<CursoDTO> list = new ArrayList<CursoDTO>( cursoArray.length );
        for ( Curso curso : cursoArray ) {
            list.add( cursoToCursoDTO( curso ) );
        }

        return list;
    }

    protected CursoDTO cursoToCursoDTO(Curso curso) {
        if ( curso == null ) {
            return null;
        }

        CursoDTO cursoDTO = new CursoDTO();

        cursoDTO.setId( curso.getId() );
        cursoDTO.setNombre( curso.getNombre() );
        cursoDTO.setPrecio( curso.getPrecio() );
        cursoDTO.setCursosRequeridos( cursoArrayToCursoDTOList( curso.getCursosRequeridos() ) );

        return cursoDTO;
    }
}
