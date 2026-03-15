package controladores;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ModalCrearCursoController {

    @FXML
    private TextField txtDuracion;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtPrecio;

    @FXML
    private TextField txtRequeridos;

    @FXML
    void cancelar(ActionEvent event) {
        cerrarVentana();
    }

    @FXML
    void guardar(ActionEvent event) {
        System.out.println("Guardando nuevo Curso...");
        System.out.println("Nombre: " + txtNombre.getText());
        System.out.println("Precio: " + txtPrecio.getText());
        System.out.println("Duración: " + txtDuracion.getText());
        System.out.println("Requeridos: " + txtRequeridos.getText());

        // TODO: Mapear a CursoCreateDTO y llamar al servicio REST

        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }
}
