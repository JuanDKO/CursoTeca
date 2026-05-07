package Mappers;

import DTOs.Curso.CursoCreateDTO;
import DTOs.Curso.CursoDTO;
import clases.Curso;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-07T18:39:01+0200",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24 (Oracle Corporation)"
)
@Component
public class CursoMapperImpl implements CursoMapper {

    @Override
    public CursoDTO toDTO(Curso curso) {
        if ( curso == null ) {
            return null;
        }

        CursoDTO cursoDTO = new CursoDTO();

        cursoDTO.setId( curso.getId() );
        cursoDTO.setNombre( curso.getNombre() );
        cursoDTO.setPrecio( curso.getPrecio() );
        cursoDTO.setDuracionCantidad( curso.getDuracionCantidad() );
        cursoDTO.setDuracionUnidad( curso.getDuracionUnidad() );
        cursoDTO.setCursosRequeridos( toDTOList( curso.getCursosRequeridos() ) );

        return cursoDTO;
    }

    @Override
    public Curso fromCreateUpdateDTO(CursoCreateDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Curso curso = new Curso();

        curso.setNombre( dto.getNombre() );
        curso.setPrecio( dto.getPrecio() );
        curso.setDuracionCantidad( dto.getDuracionCantidad() );
        curso.setDuracionUnidad( dto.getDuracionUnidad() );

        return curso;
    }

    @Override
    public void updateEntityFromDTO(CursoCreateDTO dto, Curso curso) {
        if ( dto == null ) {
            return;
        }

        curso.setNombre( dto.getNombre() );
        curso.setPrecio( dto.getPrecio() );
        curso.setDuracionCantidad( dto.getDuracionCantidad() );
        curso.setDuracionUnidad( dto.getDuracionUnidad() );
    }

    @Override
    public List<CursoDTO> toDTOList(List<Curso> cursos) {
        if ( cursos == null ) {
            return null;
        }

        List<CursoDTO> list = new ArrayList<CursoDTO>( cursos.size() );
        for ( Curso curso : cursos ) {
            list.add( toDTO( curso ) );
        }

        return list;
    }
}
