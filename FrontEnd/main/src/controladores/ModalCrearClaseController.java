package controladores;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import service.ClaseService;
import DTOs.Clase.ClaseDTO;
import DTOs.Clase.ClaseCreateDTO;
import DTOs.Alumno.AlumnoDTO;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
public class ModalCrearClaseController implements Initializable {

    @Autowired
    private ClaseService claseService;

    @FXML
    private Label lblTitulo;

    @FXML
    private CheckBox chkFinalizado;

    @FXML
    private TextField txtAlumnos;

    @FXML
    private TextField txtCurso;

    @FXML
    private TextField txtProfesor;

    private Long idEditando = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        idEditando = null;
    }

    public void preLoadData(ClaseDTO clase) {
        this.idEditando = clase.getId();
        lblTitulo.setText("Editar Clase");
        if (clase.getCurso() != null) {
            txtCurso.setText(String.valueOf(clase.getCurso().getId()));
        }
        if (clase.getProfesor() != null) {
            txtProfesor.setText(String.valueOf(clase.getProfesor().getId()));
        }
        if (clase.getAlumnos() != null) {
            String ids = clase.getAlumnos().stream()
                    .map(a -> String.valueOf(a.getId()))
                    .collect(Collectors.joining(","));
            txtAlumnos.setText(ids);
        }
        chkFinalizado.setSelected(clase.isFinalizado());
    }

    @FXML
    void cancelar(ActionEvent event) {
        cerrarVentana();
    }

    @FXML
    void guardar(ActionEvent event) {
        try {
            ClaseCreateDTO dto = new ClaseCreateDTO();

            if (txtCurso.getText() != null && !txtCurso.getText().isBlank()) {
                dto.setCursoID(Long.parseLong(txtCurso.getText().trim()));
            }
            if (txtProfesor.getText() != null && !txtProfesor.getText().isBlank()) {
                dto.setProfesorID(Long.parseLong(txtProfesor.getText().trim()));
            }
            if (txtAlumnos.getText() != null && !txtAlumnos.getText().isBlank()) {
                var ids = java.util.Arrays.stream(txtAlumnos.getText().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(Long::parseLong)
                        .collect(Collectors.toList());
                dto.setAlumnosID(ids);
            }
            dto.setFinalizado(chkFinalizado.isSelected());

            if (idEditando != null) {
                claseService.update(idEditando, dto);
            } else {
                claseService.crear(dto);
            }
            cerrarVentana();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCurso.getScene().getWindow();
        stage.close();
    }
}
