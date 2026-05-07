package service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import DTOs.Alumno.AlumnoDTO;
import DTOs.Clase.ClaseDTO;
import DTOs.Cliente.ClienteDTO;
import DTOs.Curso.CursoDTO;
import DTOs.Profesor.ProfesorDTO;
import DTOs.Usuario.UsuarioDTO;
import clases.PermisoUsuario;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio responsable de generar informes PDF a partir de los listados
 * gestionados por la aplicación. Cada método produce un PDF apaisado con la
 * cabecera corporativa de CursoTeca, los datos de la sesión y una tabla con
 * los registros recibidos.
 */
@Service
public class PdfExportService {

    private static final Color COLOR_PRIMARIO = new Color(40, 84, 123);
    private static final Color COLOR_FILA_ALTERNA = new Color(240, 244, 248);
    private static final Color COLOR_TEXTO_GRIS = new Color(85, 85, 85);
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public void exportarCursos(File destino, List<CursoDTO> cursos, String usuario) throws Exception {
        String[] cabeceras = { "ID", "Nombre", "Precio", "Duración", "Pre-requisitos" };
        float[] anchos = { 1f, 4f, 1.5f, 2f, 4.5f };

        generar(destino, "Listado de Cursos", usuario, cabeceras, anchos, cursos.size(), tabla -> {
            for (CursoDTO c : cursos) {
                String requisitos = (c.getCursosRequeridos() == null || c.getCursosRequeridos().isEmpty())
                        ? "-"
                        : c.getCursosRequeridos().stream()
                                .map(CursoDTO::getNombre)
                                .collect(Collectors.joining(", "));
                añadirCelda(tabla, String.valueOf(c.getId()));
                añadirCelda(tabla, textoONulo(c.getNombre()));
                añadirCelda(tabla, String.format("%.2f €", c.getPrecio()));
                añadirCelda(tabla, c.getDuracion());
                añadirCelda(tabla, requisitos);
            }
        });
    }

    public void exportarProfesores(File destino, List<ProfesorDTO> profesores, String usuario) throws Exception {
        String[] cabeceras = { "ID", "Nombre completo", "DNI", "Correo", "Cursos enseñables", "Clases activas" };
        float[] anchos = { 1f, 3.5f, 2f, 3.5f, 4f, 3f };

        generar(destino, "Listado de Profesores", usuario, cabeceras, anchos, profesores.size(), tabla -> {
            for (ProfesorDTO p : profesores) {
                String cursos = (p.getCursosEnseñables() == null || p.getCursosEnseñables().isEmpty())
                        ? "-"
                        : p.getCursosEnseñables().stream()
                                .map(CursoDTO::getNombre)
                                .collect(Collectors.joining(", "));
                String clases = (p.getClasesActuales() == null || p.getClasesActuales().isEmpty())
                        ? "Sin clases"
                        : String.join(", ", p.getClasesActuales());
                añadirCelda(tabla, String.valueOf(p.getId()));
                añadirCelda(tabla, nombreCompletoPersona(p.getNombre(), p.getApellido1(), p.getApellido2()));
                añadirCelda(tabla, textoONulo(p.getDNI()));
                añadirCelda(tabla, textoONulo(p.getCorreoElectronico()));
                añadirCelda(tabla, cursos);
                añadirCelda(tabla, clases);
            }
        });
    }

    public void exportarAlumnos(File destino, List<AlumnoDTO> alumnos, String usuario) throws Exception {
        String[] cabeceras = { "ID", "Nombre completo", "DNI", "Correo", "Cliente", "Cursos realizados", "Cursos actuales" };
        float[] anchos = { 1f, 3.5f, 2f, 3.5f, 2.5f, 3.5f, 3f };

        generar(destino, "Listado de Alumnos", usuario, cabeceras, anchos, alumnos.size(), tabla -> {
            for (AlumnoDTO a : alumnos) {
                String cliente = a.getClientePadre() == null ? "-" : a.getClientePadre().getNombre();
                String realizados = (a.getCursosRealizados() == null || a.getCursosRealizados().isEmpty())
                        ? "-"
                        : a.getCursosRealizados().stream()
                                .map(CursoDTO::getNombre)
                                .collect(Collectors.joining(", "));
                String actuales = (a.getCursosActuales() == null || a.getCursosActuales().isEmpty())
                        ? "Sin cursos activos"
                        : String.join(", ", a.getCursosActuales());
                añadirCelda(tabla, String.valueOf(a.getId()));
                añadirCelda(tabla, nombreCompletoPersona(a.getNombre(), a.getApellido1(), a.getApellido2()));
                añadirCelda(tabla, textoONulo(a.getDNI()));
                añadirCelda(tabla, textoONulo(a.getCorreoElectronico()));
                añadirCelda(tabla, cliente);
                añadirCelda(tabla, realizados);
                añadirCelda(tabla, actuales);
            }
        });
    }

    public void exportarClases(File destino, List<ClaseDTO> clases, String usuario) throws Exception {
        String[] cabeceras = { "ID", "Curso", "Profesor", "Nº Alumnos", "Estado" };
        float[] anchos = { 1f, 4f, 4f, 1.5f, 2f };

        generar(destino, "Listado de Clases", usuario, cabeceras, anchos, clases.size(), tabla -> {
            for (ClaseDTO c : clases) {
                String curso = c.getCurso() == null ? "-" : c.getCurso().getNombre();
                String profesor = c.getProfesor() == null
                        ? "-"
                        : nombreCompletoPersona(c.getProfesor().getNombre(),
                                c.getProfesor().getApellido1(), c.getProfesor().getApellido2());
                int numAlumnos = c.getAlumnos() == null ? 0 : c.getAlumnos().size();
                String estado = c.isFinalizado() ? "Finalizada" : "Activa";
                añadirCelda(tabla, String.valueOf(c.getId()));
                añadirCelda(tabla, curso);
                añadirCelda(tabla, profesor);
                añadirCelda(tabla, String.valueOf(numAlumnos));
                añadirCelda(tabla, estado);
            }
        });
    }

    public void exportarClientes(File destino, List<ClienteDTO> clientes, String usuario) throws Exception {
        String[] cabeceras = { "ID", "Nombre", "NIF", "Curso pedido", "Alumnos asociados" };
        float[] anchos = { 1f, 3.5f, 2f, 3.5f, 5f };

        generar(destino, "Listado de Clientes", usuario, cabeceras, anchos, clientes.size(), tabla -> {
            for (ClienteDTO c : clientes) {
                String curso = c.getCursoPedido() == null ? "-" : c.getCursoPedido().getNombre();
                String alumnos = (c.getAlumnos() == null || c.getAlumnos().isEmpty())
                        ? "Sin alumnos"
                        : c.getAlumnos().stream()
                                .map(a -> nombreCompletoPersona(a.getNombre(), a.getApellido1(), a.getApellido2()))
                                .collect(Collectors.joining(", "));
                añadirCelda(tabla, String.valueOf(c.getId()));
                añadirCelda(tabla, textoONulo(c.getNombre()));
                añadirCelda(tabla, textoONulo(c.getNIF()));
                añadirCelda(tabla, curso);
                añadirCelda(tabla, alumnos);
            }
        });
    }

    // ============================================================
    //  Exportaciones INDIVIDUALES (una ficha detallada por registro)
    // ============================================================

    public void exportarCursoIndividual(File destino, CursoDTO curso, String usuario) throws Exception {
        generarFicha(destino, "Ficha de Curso", "Curso #" + curso.getId(), usuario, ficha -> {
            ficha.añadirCampo("ID", String.valueOf(curso.getId()));
            ficha.añadirCampo("Nombre", textoONulo(curso.getNombre()));
            ficha.añadirCampo("Precio", String.format("%.2f €", curso.getPrecio()));
            ficha.añadirCampo("Duración", curso.getDuracion());
            ficha.añadirSeparador();
            ficha.añadirSeccion("Cursos pre-requeridos");
            if (curso.getCursosRequeridos() == null || curso.getCursosRequeridos().isEmpty()) {
                ficha.añadirParrafo("Este curso no tiene pre-requisitos.");
            } else {
                for (CursoDTO c : curso.getCursosRequeridos()) {
                    ficha.añadirItemLista("• " + c.getNombre());
                }
            }
        });
    }

    public void exportarProfesorIndividual(File destino, ProfesorDTO p, String usuario) throws Exception {
        generarFicha(destino, "Ficha de Profesor", "Profesor #" + p.getId(), usuario, ficha -> {
            ficha.añadirCampo("ID", String.valueOf(p.getId()));
            ficha.añadirCampo("Nombre completo", nombreCompletoPersona(p.getNombre(), p.getApellido1(), p.getApellido2()));
            ficha.añadirCampo("DNI", textoONulo(p.getDNI()));
            ficha.añadirCampo("Correo electrónico", textoONulo(p.getCorreoElectronico()));
            ficha.añadirSeparador();
            ficha.añadirSeccion("Cursos que puede enseñar");
            if (p.getCursosEnseñables() == null || p.getCursosEnseñables().isEmpty()) {
                ficha.añadirParrafo("Sin cursos asignados.");
            } else {
                for (CursoDTO c : p.getCursosEnseñables()) {
                    ficha.añadirItemLista("• " + c.getNombre());
                }
            }
            ficha.añadirSeparador();
            ficha.añadirSeccion("Clases activas");
            if (p.getClasesActuales() == null || p.getClasesActuales().isEmpty()) {
                ficha.añadirParrafo("No tiene clases activas.");
            } else {
                for (String clase : p.getClasesActuales()) {
                    ficha.añadirItemLista("• " + clase);
                }
            }
        });
    }

    public void exportarAlumnoIndividual(File destino, AlumnoDTO a, String usuario) throws Exception {
        generarFicha(destino, "Ficha de Alumno", "Alumno #" + a.getId(), usuario, ficha -> {
            ficha.añadirCampo("ID", String.valueOf(a.getId()));
            ficha.añadirCampo("Nombre completo", nombreCompletoPersona(a.getNombre(), a.getApellido1(), a.getApellido2()));
            ficha.añadirCampo("DNI", textoONulo(a.getDNI()));
            ficha.añadirCampo("Correo electrónico", textoONulo(a.getCorreoElectronico()));
            ficha.añadirCampo("Cliente asociado", a.getClientePadre() == null ? "-" : a.getClientePadre().getNombre());
            ficha.añadirSeparador();
            ficha.añadirSeccion("Cursos realizados");
            if (a.getCursosRealizados() == null || a.getCursosRealizados().isEmpty()) {
                ficha.añadirParrafo("Sin cursos completados.");
            } else {
                for (CursoDTO c : a.getCursosRealizados()) {
                    ficha.añadirItemLista("• " + c.getNombre());
                }
            }
            ficha.añadirSeparador();
            ficha.añadirSeccion("Cursos en los que está matriculado");
            if (a.getCursosActuales() == null || a.getCursosActuales().isEmpty()) {
                ficha.añadirParrafo("No está matriculado en ningún curso actualmente.");
            } else {
                for (String c : a.getCursosActuales()) {
                    ficha.añadirItemLista("• " + c);
                }
            }
        });
    }

    public void exportarClaseIndividual(File destino, ClaseDTO c, String usuario) throws Exception {
        generarFicha(destino, "Ficha de Clase", "Clase #" + c.getId(), usuario, ficha -> {
            ficha.añadirCampo("ID", String.valueOf(c.getId()));
            ficha.añadirCampo("Curso", c.getCurso() == null ? "-" : c.getCurso().getNombre());
            String profesor = c.getProfesor() == null ? "-"
                    : nombreCompletoPersona(c.getProfesor().getNombre(),
                            c.getProfesor().getApellido1(), c.getProfesor().getApellido2());
            ficha.añadirCampo("Profesor", profesor);
            ficha.añadirCampo("Estado", c.isFinalizado() ? "Finalizada" : "Activa");
            ficha.añadirCampo("Nº de alumnos", String.valueOf(c.getAlumnos() == null ? 0 : c.getAlumnos().size()));
            ficha.añadirSeparador();
            ficha.añadirSeccion("Alumnos matriculados");
            if (c.getAlumnos() == null || c.getAlumnos().isEmpty()) {
                ficha.añadirParrafo("Esta clase no tiene alumnos matriculados.");
            } else {
                for (AlumnoDTO a : c.getAlumnos()) {
                    String nombre = nombreCompletoPersona(a.getNombre(), a.getApellido1(), a.getApellido2());
                    String dni = a.getDNI() == null || a.getDNI().isBlank() ? "" : " (" + a.getDNI() + ")";
                    ficha.añadirItemLista("• " + nombre + dni);
                }
            }
        });
    }

    public void exportarClienteIndividual(File destino, ClienteDTO c, String usuario) throws Exception {
        generarFicha(destino, "Ficha de Cliente", "Cliente #" + c.getId(), usuario, ficha -> {
            ficha.añadirCampo("ID", String.valueOf(c.getId()));
            ficha.añadirCampo("Nombre", textoONulo(c.getNombre()));
            ficha.añadirCampo("NIF", textoONulo(c.getNIF()));
            ficha.añadirCampo("Curso pedido", c.getCursoPedido() == null ? "-" : c.getCursoPedido().getNombre());
            ficha.añadirSeparador();
            ficha.añadirSeccion("Alumnos asociados");
            if (c.getAlumnos() == null || c.getAlumnos().isEmpty()) {
                ficha.añadirParrafo("Este cliente no tiene alumnos asociados.");
            } else {
                for (AlumnoDTO a : c.getAlumnos()) {
                    String nombre = nombreCompletoPersona(a.getNombre(), a.getApellido1(), a.getApellido2());
                    String dni = a.getDNI() == null || a.getDNI().isBlank() ? "" : " (" + a.getDNI() + ")";
                    ficha.añadirItemLista("• " + nombre + dni);
                }
            }
        });
    }

    public void exportarUsuarioIndividual(File destino, UsuarioDTO u, String usuarioSesion) throws Exception {
        generarFicha(destino, "Ficha de Usuario", "Usuario #" + u.getId(), usuarioSesion, ficha -> {
            ficha.añadirCampo("ID", String.valueOf(u.getId()));
            ficha.añadirCampo("Correo electrónico", textoONulo(u.getCorreoElectronico()));
            ficha.añadirSeparador();
            ficha.añadirSeccion("Permisos por módulo");
            List<String> modulos = PermisoUsuario.modulosConPermisos(u.getPermisos());
            if (modulos.isEmpty()) {
                ficha.añadirParrafo("Sin permisos asignados.");
            } else {
                for (String modulo : modulos) {
                    String acciones = String.join(", ",
                            PermisoUsuario.accionesDeModulo(u.getPermisos(), modulo));
                    ficha.añadirItemLista("• " + modulo + ": " + acciones);
                }
            }
        });
    }

    // ============================================================
    //  Núcleo común de generación
    // ============================================================

    public void exportarUsuarios(File destino, List<UsuarioDTO> usuarios, String usuarioSesion) throws Exception {
        String[] cabeceras = { "ID", "Correo", "Permisos" };
        float[] anchos = { 1f, 4f, 9f };

        generar(destino, "Listado de Usuarios", usuarioSesion, cabeceras, anchos, usuarios.size(), tabla -> {
            for (UsuarioDTO u : usuarios) {
                añadirCelda(tabla, String.valueOf(u.getId()));
                añadirCelda(tabla, textoONulo(u.getCorreoElectronico()));
                añadirCelda(tabla, PermisoUsuario.resumen(u.getPermisos()));
            }
        });
    }

    @FunctionalInterface
    private interface RellenadorTabla {
        void rellenar(PdfPTable tabla);
    }

    @FunctionalInterface
    private interface RellenadorFicha {
        void rellenar(Ficha ficha);
    }

    /** Genera una ficha individual (formato A4 vertical) para un único registro. */
    private void generarFicha(File destino, String tituloPrincipal, String subtitulo,
                              String usuario, RellenadorFicha rellenador) throws Exception {
        Document documento = new Document(PageSize.A4, 50, 50, 90, 60);
        try (FileOutputStream out = new FileOutputStream(destino)) {
            PdfWriter writer = PdfWriter.getInstance(documento, out);
            writer.setPageEvent(new PiePagina());
            documento.open();

            documento.add(crearCabecera(tituloPrincipal, usuario, 1));

            Font fontSubtitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, COLOR_PRIMARIO);
            Paragraph sub = new Paragraph(subtitulo, fontSubtitulo);
            sub.setSpacingBefore(8f);
            sub.setSpacingAfter(12f);
            documento.add(sub);

            Ficha ficha = new Ficha(documento);
            rellenador.rellenar(ficha);
            documento.close();
        }
    }

    /** Helper que encapsula la composición de la ficha individual. */
    private static class Ficha {
        private final Document doc;
        private static final Font FONT_LABEL =
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, COLOR_PRIMARIO);
        private static final Font FONT_VALOR =
                FontFactory.getFont(FontFactory.HELVETICA, 11, Color.DARK_GRAY);
        private static final Font FONT_SECCION =
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.WHITE);
        private static final Font FONT_PARRAFO =
                FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10, COLOR_TEXTO_GRIS);
        private static final Font FONT_ITEM =
                FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);

        Ficha(Document doc) {
            this.doc = doc;
        }

        void añadirCampo(String etiqueta, String valor) {
            try {
                PdfPTable fila = new PdfPTable(2);
                fila.setWidthPercentage(100);
                fila.setWidths(new float[] { 3f, 7f });
                PdfPCell cLbl = new PdfPCell(new Phrase(etiqueta, FONT_LABEL));
                cLbl.setBorder(Rectangle.NO_BORDER);
                cLbl.setPadding(5f);
                PdfPCell cVal = new PdfPCell(new Phrase(valor == null ? "-" : valor, FONT_VALOR));
                cVal.setBorder(Rectangle.NO_BORDER);
                cVal.setPadding(5f);
                fila.addCell(cLbl);
                fila.addCell(cVal);
                doc.add(fila);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        void añadirSeparador() {
            try {
                Paragraph p = new Paragraph(" ");
                p.setSpacingAfter(6f);
                doc.add(p);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        void añadirSeccion(String titulo) {
            try {
                PdfPTable banner = new PdfPTable(1);
                banner.setWidthPercentage(100);
                PdfPCell cell = new PdfPCell(new Phrase(titulo, FONT_SECCION));
                cell.setBackgroundColor(COLOR_PRIMARIO);
                cell.setPadding(7f);
                cell.setBorderColor(COLOR_PRIMARIO);
                banner.addCell(cell);
                banner.setSpacingBefore(8f);
                banner.setSpacingAfter(6f);
                doc.add(banner);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        void añadirParrafo(String texto) {
            try {
                Paragraph p = new Paragraph(texto, FONT_PARRAFO);
                p.setIndentationLeft(10f);
                doc.add(p);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        void añadirItemLista(String texto) {
            try {
                Paragraph p = new Paragraph(texto, FONT_ITEM);
                p.setIndentationLeft(15f);
                p.setSpacingAfter(2f);
                doc.add(p);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void generar(File destino, String titulo, String usuario,
                         String[] cabeceras, float[] anchos, int totalRegistros,
                         RellenadorTabla rellenador) throws Exception {
        Document documento = new Document(PageSize.A4.rotate(), 36, 36, 90, 50);

        try (FileOutputStream out = new FileOutputStream(destino)) {
            PdfWriter writer = PdfWriter.getInstance(documento, out);
            writer.setPageEvent(new PiePagina());
            documento.open();

            documento.add(crearCabecera(titulo, usuario, totalRegistros));
            documento.add(new Paragraph(" "));

            PdfPTable tabla = new PdfPTable(cabeceras.length);
            tabla.setWidthPercentage(100);
            tabla.setWidths(anchos);
            tabla.setHeaderRows(1);
            tabla.setSpacingBefore(10f);

            for (String cab : cabeceras) {
                tabla.addCell(crearCeldaCabecera(cab));
            }

            rellenador.rellenar(tabla);
            documento.add(tabla);
            documento.close();
        }
    }

    private Element crearCabecera(String titulo, String usuario, int total) {
        PdfPTable cabecera = new PdfPTable(2);
        cabecera.setWidthPercentage(100);
        try {
            cabecera.setWidths(new float[] { 6f, 4f });
        } catch (Exception ignored) {
        }

        Font fontMarca = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, COLOR_PRIMARIO);
        Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.DARK_GRAY);
        Font fontInfo = FontFactory.getFont(FontFactory.HELVETICA, 9, COLOR_TEXTO_GRIS);

        PdfPCell celdaIzq = new PdfPCell();
        celdaIzq.setBorder(Rectangle.NO_BORDER);
        celdaIzq.setPaddingBottom(8f);
        celdaIzq.addElement(new Paragraph("CursoTeca", fontMarca));
        celdaIzq.addElement(new Paragraph(titulo, fontTitulo));
        cabecera.addCell(celdaIzq);

        PdfPCell celdaDer = new PdfPCell();
        celdaDer.setBorder(Rectangle.NO_BORDER);
        celdaDer.setHorizontalAlignment(Element.ALIGN_RIGHT);
        Paragraph fecha = new Paragraph("Generado: " + LocalDateTime.now().format(FORMATO_FECHA), fontInfo);
        Paragraph user = new Paragraph("Usuario: " + (usuario == null ? "-" : usuario), fontInfo);
        Paragraph regs = new Paragraph("Total registros: " + total, fontInfo);
        fecha.setAlignment(Element.ALIGN_RIGHT);
        user.setAlignment(Element.ALIGN_RIGHT);
        regs.setAlignment(Element.ALIGN_RIGHT);
        celdaDer.addElement(fecha);
        celdaDer.addElement(user);
        celdaDer.addElement(regs);
        cabecera.addCell(celdaDer);

        return cabecera;
    }

    private PdfPCell crearCeldaCabecera(String texto) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE);
        PdfPCell celda = new PdfPCell(new Phrase(texto, font));
        celda.setBackgroundColor(COLOR_PRIMARIO);
        celda.setHorizontalAlignment(Element.ALIGN_CENTER);
        celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celda.setPadding(8f);
        celda.setBorderColor(COLOR_PRIMARIO);
        return celda;
    }

    private void añadirCelda(PdfPTable tabla, String texto) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
        PdfPCell celda = new PdfPCell(new Phrase(texto == null ? "-" : texto, font));
        celda.setPadding(6f);
        celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celda.setBorderColor(new Color(220, 220, 220));
        int filaActual = (tabla.size() - tabla.getHeaderRows()) / tabla.getNumberOfColumns();
        if (filaActual % 2 == 1) {
            celda.setBackgroundColor(COLOR_FILA_ALTERNA);
        }
        tabla.addCell(celda);
    }

    private String textoONulo(String valor) {
        return (valor == null || valor.isBlank()) ? "-" : valor;
    }

    private String nombreCompletoPersona(String nombre, String apellido1, String apellido2) {
        StringBuilder sb = new StringBuilder();
        if (nombre != null && !nombre.isBlank()) sb.append(nombre);
        if (apellido1 != null && !apellido1.isBlank()) sb.append(sb.length() > 0 ? " " : "").append(apellido1);
        if (apellido2 != null && !apellido2.isBlank()) sb.append(sb.length() > 0 ? " " : "").append(apellido2);
        return sb.length() == 0 ? "-" : sb.toString();
    }

    /** Pie de página con número de página y marca CursoTeca. */
    private static class PiePagina extends com.lowagie.text.pdf.PdfPageEventHelper {
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            Font font = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, COLOR_TEXTO_GRIS);
            Phrase pie = new Phrase("CursoTeca · Página " + writer.getPageNumber(), font);
            com.lowagie.text.pdf.ColumnText.showTextAligned(
                    writer.getDirectContent(),
                    Element.ALIGN_CENTER,
                    pie,
                    (document.right() + document.left()) / 2,
                    document.bottom() - 20,
                    0);
        }
    }
}
