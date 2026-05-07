package controladores;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Utilidades comunes para exportar fichas individuales a PDF desde los paneles
 * de gestión. Centraliza el FileChooser, el manejo de errores y el aviso al
 * usuario para evitar duplicar lógica en cada controlador.
 */
public final class ExportadorPdfHelper {

    private static final DateTimeFormatter FORMATO_NOMBRE =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ExportadorPdfHelper() {
    }

    /**
     * Abre un FileChooser para que el usuario elija dónde guardar el PDF y
     * delega la generación en el {@link Consumer} recibido. Si la generación
     * tiene éxito, muestra un diálogo ofreciendo abrir el archivo.
     *
     * @param nodoEnEscena    Cualquier nodo del panel actual, para localizar la ventana.
     * @param baseNombre      Base del nombre sugerido (p.ej. "alumno_5").
     * @param totalRegistros  Cantidad de registros a exportar (0 muestra aviso).
     * @param generador       Consumer que recibe el archivo destino y escribe el PDF.
     */
    public static void exportar(Node nodoEnEscena, String baseNombre,
                                int totalRegistros, Consumer<File> generador) {
        Window ventana = nodoEnEscena.getScene() == null ? null : nodoEnEscena.getScene().getWindow();

        if (totalRegistros == 0) {
            mostrarAviso(AlertType.INFORMATION, "Sin datos",
                    "No hay datos que exportar.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Guardar ficha como PDF");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos PDF", "*.pdf"));
        chooser.setInitialFileName(baseNombre + "_" + LocalDateTime.now().format(FORMATO_NOMBRE) + ".pdf");

        File destino = chooser.showSaveDialog(ventana);
        if (destino == null) {
            return;
        }

        if (!destino.getName().toLowerCase().endsWith(".pdf")) {
            destino = new File(destino.getAbsolutePath() + ".pdf");
        }

        try {
            generador.accept(destino);
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            mostrarAviso(AlertType.ERROR, "Error al exportar",
                    "No se ha podido generar el PDF:\n" + (ex.getMessage() == null ? ex.toString() : ex.getMessage()));
            return;
        }

        ofrecerAbrirArchivo(destino);
    }

    private static void ofrecerAbrirArchivo(File archivo) {
        Alert alerta = new Alert(AlertType.CONFIRMATION);
        alerta.setTitle("PDF generado");
        alerta.setHeaderText("El PDF se ha generado correctamente.");
        alerta.setContentText("Ubicación:\n" + archivo.getAbsolutePath() + "\n\n¿Quieres abrirlo ahora?");
        ButtonType btnAbrir = new ButtonType("Abrir");
        ButtonType btnCerrar = new ButtonType("Cerrar", ButtonType.CANCEL.getButtonData());
        alerta.getButtonTypes().setAll(btnAbrir, btnCerrar);

        Optional<ButtonType> respuesta = alerta.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == btnAbrir) {
            try {
                if (java.awt.Desktop.isDesktopSupported()) {
                    java.awt.Desktop.getDesktop().open(archivo);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                mostrarAviso(AlertType.WARNING, "No se pudo abrir",
                        "El PDF se ha guardado pero no se ha podido abrir automáticamente.");
            }
        }
    }

    private static void mostrarAviso(AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
