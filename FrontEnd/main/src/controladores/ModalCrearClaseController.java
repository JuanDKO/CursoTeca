package controladores;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ModalCrearClaseController {

    @FXML
    private CheckBox chkFinalizado;

    @FXML
    private TextField txtAlumnos;

    @FXML
    private TextField txtCurso;

    @FXML
    private TextField txtProfesor;

    @FXML
    void cancelar(ActionEvent event) {
        cerrarVentana();
    }

    @FXML
    void guardar(ActionEvent event) {
        System.out.println("Guardando nueva Clase...");
        System.out.println("Curso ID: " + txtCurso.getText());
        System.out.println("Profesor ID: " + txtProfesor.getText());
        System.out.println("Alumnos IDs: " + txtAlumnos.getText());
        System.out.println("Finalizado: " + chkFinalizado.isSelected());

        // TODO: Mapear a ClaseCreateDTO y llamar al servicio REST

        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCurso.getScene().getWindow();
        stage.close();
    }
}
