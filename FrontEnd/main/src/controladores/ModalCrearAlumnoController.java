package controladores;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import service.AlumnoService;
import DTOs.Alumno.AlumnoDTO;
import DTOs.Alumno.AlumnoCreateDTO;
import DTOs.Curso.CursoDTO;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
public class ModalCrearAlumnoController implements Initializable {

    @Autowired
    private AlumnoService alumnoService;

    @FXML
    private Label lblTitulo;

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

    private Long idEditando = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        idEditando = null;
    }

    public void preLoadData(AlumnoDTO alumno) {
        this.idEditando = alumno.getId();
        lblTitulo.setText("Editar Alumno");
        txtNombre.setText(alumno.getNombre());
        txtApellido1.setText(alumno.getApellido1());
        txtApellido2.setText(alumno.getApellido2());
        txtCorreo.setText(alumno.getCorreoElectronico());
        if (alumno.getClientePadre() != null) {
            txtClientePadre.setText(String.valueOf(alumno.getClientePadre().getId()));
        }
        if (alumno.getCursosRealizados() != null) {
            String ids = alumno.getCursosRealizados().stream()
                    .map(c -> String.valueOf(c.getId()))
                    .collect(Collectors.joining(","));
            txtCursos.setText(ids);
        }
    }

    @FXML
    void cancelar(ActionEvent event) {
        cerrarVentana();
    }

    @FXML
    void guardar(ActionEvent event) {
        try {
            AlumnoCreateDTO dto = new AlumnoCreateDTO();
            dto.setNombre(txtNombre.getText());
            dto.setApellido1(txtApellido1.getText());
            dto.setApellido2(txtApellido2.getText());
            dto.setCorreoElectronico(txtCorreo.getText());

            if (txtClientePadre.getText() != null && !txtClientePadre.getText().isBlank()) {
                dto.setClientePadreID(Long.parseLong(txtClientePadre.getText().trim()));
            }

            if (txtCursos.getText() != null && !txtCursos.getText().isBlank()) {
                var ids = java.util.Arrays.stream(txtCursos.getText().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(Long::parseLong)
                        .collect(Collectors.toList());
                dto.setCursosRealizadosID(ids);
            }

            if (idEditando != null) {
                alumnoService.update(idEditando, dto);
            } else {
                alumnoService.crear(dto);
            }
            cerrarVentana();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }
}
