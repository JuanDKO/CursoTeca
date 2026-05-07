package controladores;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.stage.Stage;
import org.springframework.stereotype.Component;

@Component
public class ModalSalirController {

    public enum AccionSalir {
        VOLVER_ESCRITORIO,
        CERRAR_SESION,
        CANCELAR
    }

    private AccionSalir accionSeleccionada = AccionSalir.CANCELAR;

    @FXML
    void volverEscritorio(javafx.event.ActionEvent event) {
        accionSeleccionada = AccionSalir.VOLVER_ESCRITORIO;
        cerrarVentana(event);
    }

    @FXML
    void cerrarSesion(javafx.event.ActionEvent event) {
        accionSeleccionada = AccionSalir.CERRAR_SESION;
        cerrarVentana(event);
    }

    @FXML
    void cancelar(javafx.event.ActionEvent event) {
        accionSeleccionada = AccionSalir.CANCELAR;
        cerrarVentana(event);
    }

    public AccionSalir getAccionSeleccionada() {
        return accionSeleccionada;
    }

    private void cerrarVentana(javafx.event.ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
