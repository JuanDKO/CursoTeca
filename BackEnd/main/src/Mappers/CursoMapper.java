package Mappers;

import DTOs.Curso.CursoCreateDTO;
import DTOs.Curso.CursoDTO;
import clases.Curso;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CursoMapper {
    // Metodo de lectura[GET](Entidad a DTO)
    CursoDTO toDTO(Curso curso);

    // Mapeo de creación[POST](DTO a Entidad)
    Curso fromCreateUpdateDTO(CursoCreateDTO dto);

    // Mapeo de actualización[PUT] (DTO a Entidad existente)
    void updateEntityFromDTO(CursoCreateDTO dto, @MappingTarget Curso curso);

    // Mapeo de listas y arrays
    List<CursoDTO> toDTOList(List<Curso> cursos);

    List<CursoDTO> toDTOList(Curso[] cursos);
}
