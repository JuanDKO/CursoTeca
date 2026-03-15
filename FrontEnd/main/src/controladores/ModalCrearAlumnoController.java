package controladores;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ModalCrearAlumnoController {

    @FXML
    private TextField txtApellido1;

    @FXML
    private TextField txtApellido2;

    @FXML
    private TextField txtClientePadre;

    @FXML
    private TextField txtCorreo;

    @FXML
    private TextField txtCursos;

    @FXML
    private TextField txtNombre;

    @FXML
    void cancelar(ActionEvent event) {
        cerrarVentana();
    }

    @FXML
    void guardar(ActionEvent event) {
        System.out.println("Guardando nuevo Alumno...");
        System.out.println("Nombre: " + txtNombre.getText());
        System.out.println("Apellidos: " + txtApellido1.getText() + " " + txtApellido2.getText());
        System.out.println("Correo: " + txtCorreo.getText());
        System.out.println("Cursos: " + txtCursos.getText());
        System.out.println("Cliente Padre: " + txtClientePadre.getText());

        // TODO: Mapear a AlumnoCreateDTO y llamar al servicio REST

        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }
}
