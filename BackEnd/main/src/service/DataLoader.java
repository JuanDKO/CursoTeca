package service;

import clases.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import repositorios.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Componente que se ejecuta al iniciar la aplicación (implementa CommandLineRunner).
 * Su función principal es cargar datos iniciales de prueba (cursos, alumnos, profesores, etc.)
 * si la base de datos está vacía, y asegurar que existan los usuarios administrativos necesarios.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private final CursoRepository cursoRepository;
    private final AlumnoRepository alumnoRepository;
    private final ProfesorRepository profesorRepository;
    private final ClienteRepository clienteRepository;
    private final ClaseRepository claseRepository;
    private final UsuarioRepository usuarioRepository;

    public DataLoader(CursoRepository cursoRepository, AlumnoRepository alumnoRepository,
                      ProfesorRepository profesorRepository, ClienteRepository clienteRepository,
                      ClaseRepository claseRepository, UsuarioRepository usuarioRepository) {
        this.cursoRepository = cursoRepository;
        this.alumnoRepository = alumnoRepository;
        this.profesorRepository = profesorRepository;
        this.clienteRepository = clienteRepository;
        this.claseRepository = claseRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        crearUsuarioPorDefectoSiNoExiste();

        if (cursoRepository.count() > 0) return;

        // ── CURSOS ──
        System.out.println("Cargando Cursos...");
        String[] nombresCursos = {
            "Introducción a Java", "Java Intermedio", "Spring Boot Avanzado",
            "Bases de Datos relacionales", "Desarrollo API Rest",
            "Microservicios en Java", "Seguridad Informática",
            "Integración Continua", "Despliegue en Cloud", "Arquitectura Hexagonal"
        };

        List<Curso> cursos = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Curso c = new Curso();
            c.setNombre(nombresCursos[i]);
            c.setPrecio(50.0f + (i * 10));
            c.setDuracionCantidad(4 + (i % 3));
            c.setDuracionUnidad("Semanas");

            List<Curso> requeridos = new ArrayList<>();
            if (i > 0) requeridos.add(cursos.get(i - 1));
            if (i > 1) requeridos.add(cursos.get(i - 2));
            c.setCursosRequeridos(requeridos);

            cursos.add(cursoRepository.save(c));
        }

        // ── CLIENTES ──
        System.out.println("Cargando Clientes...");
        String[][] datosClientes = {
            {"Empresa XYZ", "B12345678"},
            {"Tech Solutions", "A87654321"},
            {"Colegio Sol", "B11223344"},
            {"StartUp Digital", "B55667788"},
            {"Formación Plus", "A99887766"}
        };

        List<Cliente> clientes = new ArrayList<>();
        for (String[] dc : datosClientes) {
            Cliente cl = new Cliente();
            cl.setNombre(dc[0]);
            cl.setNIF(dc[1]);
            cl.setCursoPedido(cursos.get(clientes.size() % cursos.size()));
            clientes.add(clienteRepository.save(cl));
        }

        // ── ALUMNOS ──
        System.out.println("Cargando Alumnos...");
        String[] nombresAlumnos = {"Juan", "Maria", "Pedro", "Ana", "Carlos", "Lucia", "Jorge", "Marta", "Luis", "Elena"};
        String[] apellidos1 = {"Perez", "Gomez", "Ruiz", "Diaz", "Sanchez", "Fernandez", "Lopez", "Martin", "Gonzalez", "Rodriguez"};
        String[] apellidos2 = {"Garcia", "Lopez", "Martinez", "Hernandez", "Torres", "Ramirez", "Flores", "Moreno", "Jimenez", "Alvarez"};

        List<Alumno> alumnos = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Alumno a = new Alumno();
            a.setNombre(nombresAlumnos[i]);
            a.setApellido1(apellidos1[i]);
            a.setApellido2(apellidos2[i]);
            a.setCorreoElectronico(nombresAlumnos[i].toLowerCase() + "." + apellidos1[i].toLowerCase() + "@correo.com");
            a.setDNI(String.format("%08d%s", 10000000 + i * 1111111, (char) ('A' + i)));
            a.setClientePadre(clientes.get(i % clientes.size()));

            List<Curso> realizados = new ArrayList<>();
            if (i >= 2) realizados.add(cursos.get(0));
            if (i >= 4) realizados.add(cursos.get(1));
            if (i >= 6) realizados.add(cursos.get(2));
            a.setCursosRealizados(realizados);

            alumnos.add(alumnoRepository.save(a));
        }

        // ── PROFESORES ──
        System.out.println("Cargando Profesores...");
        String[] nombresProfesores = {"Laura", "Antonio", "Carmen", "Javier", "Isabel", "Francisco", "Sofia", "Manuel", "Teresa", "Jose"};

        List<Profesor> profesores = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Profesor p = new Profesor();
            p.setNombre(nombresProfesores[i]);
            p.setApellido1(apellidos1[9 - i]);
            p.setApellido2(apellidos2[9 - i]);
            p.setCorreoElectronico("prof." + nombresProfesores[i].toLowerCase() + "@universidad.com");
            p.setDNI(String.format("%08d%s", 90000000 + i * 1111111, (char) ('Z' - i)));

            List<Curso> ensenables = new ArrayList<>();
            ensenables.add(cursos.get(i % 10));
            ensenables.add(cursos.get((i + 1) % 10));
            ensenables.add(cursos.get((i + 2) % 10));
            p.setCursosEnseñables(ensenables);

            profesores.add(profesorRepository.save(p));
        }

        // ── CLASES (activas y finalizadas) ──
        System.out.println("Cargando Clases...");

        crearClase(profesores.get(0), cursos.get(0), List.of(alumnos.get(0), alumnos.get(1), alumnos.get(2)), false);
        crearClase(profesores.get(1), cursos.get(1), List.of(alumnos.get(2), alumnos.get(3), alumnos.get(4)), false);
        crearClase(profesores.get(2), cursos.get(2), List.of(alumnos.get(4), alumnos.get(5)), false);
        crearClase(profesores.get(3), cursos.get(3), List.of(alumnos.get(5), alumnos.get(6), alumnos.get(7)), false);
        crearClase(profesores.get(4), cursos.get(4), List.of(alumnos.get(7), alumnos.get(8), alumnos.get(9)), false);
        crearClase(profesores.get(5), cursos.get(5), List.of(alumnos.get(0), alumnos.get(9)), false);
        crearClase(profesores.get(6), cursos.get(6), List.of(alumnos.get(1), alumnos.get(3), alumnos.get(6)), false);

        crearClase(profesores.get(7), cursos.get(0), List.of(alumnos.get(2), alumnos.get(4), alumnos.get(6)), true);
        crearClase(profesores.get(8), cursos.get(1), List.of(alumnos.get(4), alumnos.get(5), alumnos.get(8)), true);
        crearClase(profesores.get(9), cursos.get(2), List.of(alumnos.get(6), alumnos.get(7), alumnos.get(9)), true);

        System.out.println("¡Datos de ejemplo cargados con éxito! (10 cursos, 5 clientes, 10 alumnos, 10 profesores, 10 clases)");
    }

    private void crearUsuarioPorDefectoSiNoExiste() {
        // [PARCHE RÁPIDO PARA TU BBDD]
        // Como tu BBDD ya está creada, el usuario se quedó guardado como admin@cursoteca.com.
        // Las siguientes líneas fuerzan el cambio a tu correo de gmail cada vez que inicies:
        usuarioRepository.findByCorreoElectronicoIgnoreCase("admin@cursoteca.com").ifPresent(usuarioAntiguo -> {
            usuarioAntiguo.setCorreoElectronico("juandvidrodriguezlara2006@gmail.com");
            usuarioRepository.save(usuarioAntiguo);
        });

        if (usuarioRepository.count() == 0) {
            System.out.println("Cargando usuarios de prueba...");
            crearUsuariosDePrueba();
            return;
        }

        boolean existeGestorCuentas = usuarioRepository.findAll().stream()
                .anyMatch(usuario -> usuario.getPermisos() != null
                        && usuario.getPermisos().contains(PermisoUsuario.VER_CUENTAS));

        if (!existeGestorCuentas) {
            usuarioRepository.findFirstByOrderByIdAsc().ifPresent(usuario -> {
                usuario.setPermisos(PermisoUsuario.permisosAdministrador());
                if (usuario.getCorreoElectronico() == null || usuario.getCorreoElectronico().isBlank() || usuario.getCorreoElectronico().equals("admin@cursoteca.com")) {
                    usuario.setCorreoElectronico("juandvidrodriguezlara2006@gmail.com");
                }
                if (usuario.getContraseña() == null || usuario.getContraseña().isBlank()) {
                    usuario.setContraseña("admin123");
                }
                usuarioRepository.save(usuario);
                System.out.println("Se ha actualizado el primer usuario para conceder acceso administrativo.");
            });
        }

        asegurarUsuariosDePrueba();
    }

    private void crearUsuariosDePrueba() {
        crearUsuarioSiNoExiste(
                "juandvidrodriguezlara2006@gmail.com",
                "admin123",
                PermisoUsuario.permisosAdministrador()
        );

        crearUsuarioSiNoExiste(
                "lectura@cursoteca.com",
                "lectura123",
                PermisoUsuario.permisosSoloLecturaSinCuentas()
        );

        crearUsuarioSiNoExiste(
                "profesores@cursoteca.com",
                "profes123",
                PermisoUsuario.combinar(
                        PermisoUsuario.VER_PROFESORES,
                        PermisoUsuario.CREAR_PROFESORES,
                        PermisoUsuario.EDITAR_PROFESORES,
                        PermisoUsuario.BORRAR_PROFESORES,
                        PermisoUsuario.VER_CLASES
                )
        );

        crearUsuarioSiNoExiste(
                "clases@cursoteca.com",
                "clases123",
                PermisoUsuario.combinar(
                        PermisoUsuario.VER_CLASES,
                        PermisoUsuario.CREAR_CLASES,
                        PermisoUsuario.EDITAR_CLASES,
                        PermisoUsuario.BORRAR_CLASES,
                        PermisoUsuario.VER_CURSOS,
                        PermisoUsuario.VER_PROFESORES,
                        PermisoUsuario.VER_ALUMNOS
                )
        );

        crearUsuarioSiNoExiste(
                "academico@cursoteca.com",
                "academico123",
                PermisoUsuario.combinar(
                        PermisoUsuario.VER_CURSOS,
                        PermisoUsuario.VER_PROFESORES,
                        PermisoUsuario.VER_ALUMNOS,
                        PermisoUsuario.VER_CLASES,
                        PermisoUsuario.VER_CLIENTES,
                        PermisoUsuario.CREAR_PROFESORES,
                        PermisoUsuario.EDITAR_PROFESORES,
                        PermisoUsuario.CREAR_ALUMNOS,
                        PermisoUsuario.EDITAR_ALUMNOS
                )
        );

        System.out.println("Usuarios de prueba cargados correctamente.");
    }

    private void asegurarUsuariosDePrueba() {
        crearUsuarioSiNoExiste(
                "lectura@cursoteca.com",
                "lectura123",
                PermisoUsuario.permisosSoloLecturaSinCuentas()
        );

        crearUsuarioSiNoExiste(
                "profesores@cursoteca.com",
                "profes123",
                PermisoUsuario.combinar(
                        PermisoUsuario.VER_PROFESORES,
                        PermisoUsuario.CREAR_PROFESORES,
                        PermisoUsuario.EDITAR_PROFESORES,
                        PermisoUsuario.BORRAR_PROFESORES,
                        PermisoUsuario.VER_CLASES
                )
        );

        crearUsuarioSiNoExiste(
                "clases@cursoteca.com",
                "clases123",
                PermisoUsuario.combinar(
                        PermisoUsuario.VER_CLASES,
                        PermisoUsuario.CREAR_CLASES,
                        PermisoUsuario.EDITAR_CLASES,
                        PermisoUsuario.BORRAR_CLASES,
                        PermisoUsuario.VER_CURSOS,
                        PermisoUsuario.VER_PROFESORES,
                        PermisoUsuario.VER_ALUMNOS
                )
        );

        crearUsuarioSiNoExiste(
                "academico@cursoteca.com",
                "academico123",
                PermisoUsuario.combinar(
                        PermisoUsuario.VER_CURSOS,
                        PermisoUsuario.VER_PROFESORES,
                        PermisoUsuario.VER_ALUMNOS,
                        PermisoUsuario.VER_CLASES,
                        PermisoUsuario.VER_CLIENTES,
                        PermisoUsuario.CREAR_PROFESORES,
                        PermisoUsuario.EDITAR_PROFESORES,
                        PermisoUsuario.CREAR_ALUMNOS,
                        PermisoUsuario.EDITAR_ALUMNOS
                )
        );
    }

    private void crearUsuarioSiNoExiste(String correo, String contrasena, Set<PermisoUsuario> permisos) {
        boolean existe = usuarioRepository.findByCorreoElectronicoIgnoreCase(correo).isPresent();
        if (existe) {
            return;
        }

        Usuario usuario = new Usuario();
        usuario.setCorreoElectronico(correo);
        usuario.setContraseña(contrasena);
        usuario.setPermisos(permisos);
        usuarioRepository.save(usuario);
    }

    private void crearClase(Profesor profesor, Curso curso, List<Alumno> alumnos, boolean finalizado) {
        Clase clase = new Clase();
        clase.setProfesor(profesor);
        clase.setCurso(curso);
        clase.setAlumnos(new ArrayList<>(alumnos));
        clase.setFinalizado(finalizado);
        claseRepository.save(clase);
    }
}
