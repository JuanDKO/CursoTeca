package Mappers;

import DTOs.Clase.ClaseCreateDTO;
import DTOs.Clase.ClaseDTO;
import clases.Clase;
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
public class ClaseMapperImpl implements ClaseMapper {

    @Autowired
    private AlumnoMapper alumnoMapper;
    @Autowired
    private ProfesorMapper profesorMapper;
    @Autowired
    private CursoMapper cursoMapper;

    @Override
    public ClaseDTO toDTO(Clase clase) {
        if ( clase == null ) {
            return null;
        }

        ClaseDTO claseDTO = new ClaseDTO();

        claseDTO.setId( clase.getId() );
        claseDTO.setAlumnos( alumnoMapper.toDTOList( clase.getAlumnos() ) );
        claseDTO.setProfesor( profesorMapper.toDTO( clase.getProfesor() ) );
        claseDTO.setCurso( cursoMapper.toDTO( clase.getCurso() ) );
        claseDTO.setFinalizado( clase.isFinalizado() );

        return claseDTO;
    }

    @Override
    public Clase fromCreateUpdateDTO(ClaseCreateDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Clase clase = new Clase();

        clase.setFinalizado( dto.isFinalizado() );

        return clase;
    }

    @Override
    public void updateEntityFromDTO(ClaseCreateDTO dto, Clase clase) {
        if ( dto == null ) {
            return;
        }

        clase.setFinalizado( dto.isFinalizado() );
    }

    @Override
    public List<ClaseDTO> toDTOList(List<Clase> clases) {
        if ( clases == null ) {
            return null;
        }

        List<ClaseDTO> list = new ArrayList<ClaseDTO>( clases.size() );
        for ( Clase clase : clases ) {
            list.add( toDTO( clase ) );
        }

        return list;
    }

    @Override
    public List<ClaseDTO> toDTOList(Clase[] clases) {
        if ( clases == null ) {
            return null;
        }

        List<ClaseDTO> list = new ArrayList<ClaseDTO>( clases.length );
        for ( Clase clase : clases ) {
            list.add( toDTO( clase ) );
        }

        return list;
    }
}
