package service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CodigoVerificacionServiceTest {

    private CodigoVerificacionService codigoService;

    @BeforeEach
    void setUp() {
        // Configuramos el servicio con 5 minutos de expiración
        codigoService = new CodigoVerificacionService(5);
    }

    @Test
    void testGenerarParaUsuario() {
        long usuarioId = 1L;
        String codigo = codigoService.generarParaUsuario(usuarioId);

        assertNotNull(codigo, "El código generado no debe ser nulo");
        assertEquals(6, codigo.length(), "El código debe tener exactamente 6 dígitos");
        assertTrue(codigo.matches("\\d+"), "El código debe contener solo números");
    }

    @Test
    void testValidarCodigoCorrecto() {
        long usuarioId = 2L;
        String codigo = codigoService.generarParaUsuario(usuarioId);

        boolean valido = codigoService.validar(usuarioId, codigo);
        assertTrue(valido, "El código correcto debe ser validado con éxito");
    }

    @Test
    void testValidarCodigoIncorrecto() {
        long usuarioId = 3L;
        codigoService.generarParaUsuario(usuarioId);

        boolean valido = codigoService.validar(usuarioId, "999999"); // Asumiendo que 999999 casi nunca coincidirá
        assertFalse(valido, "Un código incorrecto no debe ser validado");
    }

    @Test
    void testCodigoUnSoloUso() {
        long usuarioId = 4L;
        String codigo = codigoService.generarParaUsuario(usuarioId);

        // Primer uso (debería funcionar)
        boolean valido1 = codigoService.validar(usuarioId, codigo);
        assertTrue(valido1, "El primer intento debe ser exitoso");

        // Segundo uso (debería fallar porque se elimina tras el primer uso)
        boolean valido2 = codigoService.validar(usuarioId, codigo);
        assertFalse(valido2, "El código no debe poder usarse dos veces");
    }

    @Test
    void testValidarCodigoDeOtroUsuario() {
        long usuarioId1 = 5L;
        long usuarioId2 = 6L;

        String codigo1 = codigoService.generarParaUsuario(usuarioId1);

        boolean valido = codigoService.validar(usuarioId2, codigo1);
        assertFalse(valido, "El código de un usuario no debe ser válido para otro");
    }
}
