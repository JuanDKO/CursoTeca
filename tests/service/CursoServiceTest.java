package service;

import DTOs.Curso.CursoCreateDTO;
import DTOs.Curso.CursoDTO;
import Mappers.CursoMapper;
import clases.Curso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import repositorios.CursoRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CursoServiceTest {

    @Mock
    private CursoRepository cursoRepository;

    @Mock
    private CursoMapper cursoMapper;

    @InjectMocks
    private CursoService cursoService;

    private Curso cursoEntidad;
    private CursoDTO cursoDTO;
    private CursoCreateDTO cursoCreateDTO;

    @BeforeEach
    void setUp() {
        cursoEntidad = new Curso();
        cursoEntidad.setId(1L);
        cursoEntidad.setNombre("Curso Test");
        cursoEntidad.setPrecio(100f);

        cursoDTO = new CursoDTO();
        cursoDTO.setId(1L);
        cursoDTO.setNombre("Curso Test");
        cursoDTO.setPrecio(100f);

        cursoCreateDTO = new CursoCreateDTO();
        cursoCreateDTO.setNombre("Curso Test Nuevo");
        cursoCreateDTO.setPrecio(150f);
    }

    @Test
    void testListarCursos() {
        // Arrange
        when(cursoRepository.findAll()).thenReturn(Arrays.asList(cursoEntidad));
        when(cursoMapper.toDTOList(any())).thenReturn(Arrays.asList(cursoDTO));

        // Act
        List<CursoDTO> resultado = cursoService.listar();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Curso Test", resultado.get(0).getNombre());
        verify(cursoRepository, times(1)).findAll();
    }

    @Test
    void testListarPorId_Existe() {
        // Arrange
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(cursoEntidad));
        when(cursoMapper.toDTO(cursoEntidad)).thenReturn(cursoDTO);

        // Act
        CursoDTO resultado = cursoService.listarPorId(1L);

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(cursoRepository, times(1)).findById(1L);
    }

    @Test
    void testListarPorId_NoExiste() {
        // Arrange
        when(cursoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> cursoService.listarPorId(99L));
        verify(cursoRepository, times(1)).findById(99L);
    }

    @Test
    void testCrearCurso() {
        // Arrange
        when(cursoMapper.fromCreateUpdateDTO(cursoCreateDTO)).thenReturn(cursoEntidad);
        when(cursoRepository.save(cursoEntidad)).thenReturn(cursoEntidad);
        when(cursoMapper.toDTO(cursoEntidad)).thenReturn(cursoDTO);

        // Act
        CursoDTO resultado = cursoService.crear(cursoCreateDTO);

        // Assert
        assertNotNull(resultado);
        verify(cursoRepository, times(1)).save(cursoEntidad);
    }

    @Test
    void testBorrarCurso_LimpiezaDependencias() {
        // Arrange
        when(cursoRepository.existsById(1L)).thenReturn(true);

        // Act
        cursoService.borrar(1L);

        // Assert
        // Verificamos que se llamaron a todas las queries de limpieza nativas antes de borrar
        verify(cursoRepository, times(1)).eliminarDependenciasPrerrequisitos(1L);
        verify(cursoRepository, times(1)).eliminarDependenciasProfesor(1L);
        verify(cursoRepository, times(1)).eliminarDependenciasAlumno(1L);
        verify(cursoRepository, times(1)).eliminarAlumnosDeClasesDelCurso(1L);
        verify(cursoRepository, times(1)).eliminarDependenciasClase(1L);
        verify(cursoRepository, times(1)).eliminarDependenciasCliente(1L);
        verify(cursoRepository, times(1)).deleteById(1L);
    }
}
