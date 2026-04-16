package controladores;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import service.CursoService;
import service.ProfesorService;
import DTOs.Profesor.ProfesorDTO;
import DTOs.Profesor.ProfesorCreateDTO;
import DTOs.Curso.CursoDTO;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
public class ModalCrearProfesorController implements Initializable {

    @Autowired
    private ProfesorService profesorService;

    @Autowired
    private CursoService cursoService;

    @FXML
    private Label lblTitulo;

    @FXML
    private TextField txtApellido1;

    @FXML
    private TextField txtApellido2;

    @FXML
    private TextField txtCorreo;

    @FXML
    private ComboBox<CursoDTO> cbBuscadorCursos;

    @FXML
    private ListView<CursoDTO> listCursosCualificados;

    @FXML
    private TextField txtNombre;

    private List<CursoDTO> todosLosCursos;
    private ObservableList<CursoDTO> cursosCualificados;
    private Long idEditando = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        idEditando = null;
        cursosCualificados = FXCollections.observableArrayList();
        listCursosCualificados.setItems(cursosCualificados);

        listCursosCualificados.setCellFactory(param -> new ListCell<CursoDTO>() {
            @Override
            protected void updateItem(CursoDTO item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item.getNombre());
                    setOnMouseClicked(event -> {
                        if (event.getClickCount() == 2) {
                            cursosCualificados.remove(item);
                        }
                    });
                }
            }
        });

        todosLosCursos = cursoService.listar();
        cbBuscadorCursos.setConverter(new StringConverter<CursoDTO>() {
            @Override
            public String toString(CursoDTO object) {
                return object != null ? object.getNombre() : "";
            }

            @Override
            public CursoDTO fromString(String string) {
                return todosLosCursos.stream()
                        .filter(curso -> curso.getNombre().equals(string))
                        .findFirst()
                        .orElse(null);
            }
        });

        cbBuscadorCursos.setItems(FXCollections.observableArrayList(todosLosCursos));
        cbBuscadorCursos.getEditor().setOnKeyReleased(event -> {
            String filtro = cbBuscadorCursos.getEditor().getText();
            if (filtro == null || filtro.isEmpty()) {
                cbBuscadorCursos.setItems(FXCollections.observableArrayList(todosLosCursos));
            } else {
                List<CursoDTO> filtrados = todosLosCursos.stream()
                        .filter(curso -> curso.getNombre().toLowerCase().contains(filtro.toLowerCase()))
                        .collect(Collectors.toList());
                cbBuscadorCursos.setItems(FXCollections.observableArrayList(filtrados));
            }
            cbBuscadorCursos.show();
        });
    }

    public void preLoadData(ProfesorDTO profesor) {
        this.idEditando = profesor.getId();
        lblTitulo.setText("Editar Profesor");
        txtNombre.setText(profesor.getNombre());
        txtApellido1.setText(profesor.getApellido1());
        txtApellido2.setText(profesor.getApellido2());
        txtCorreo.setText(profesor.getCorreoElectronico());
        if (profesor.getCursosEnseñables() != null) {
            cursosCualificados.setAll(profesor.getCursosEnseñables());
        }
    }

    @FXML
    void cancelar(ActionEvent event) {
        cerrarVentana();
    }

    @FXML
    void agregarCursoCualificado(ActionEvent event) {
        CursoDTO seleccionado = cbBuscadorCursos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            String texto = cbBuscadorCursos.getEditor().getText();
            seleccionado = todosLosCursos.stream()
                    .filter(curso -> curso.getNombre().equalsIgnoreCase(texto))
                    .findFirst()
                    .orElse(null);
        }

        if (seleccionado != null && !cursosCualificados.contains(seleccionado)) {
            cursosCualificados.add(seleccionado);
            cbBuscadorCursos.getSelectionModel().clearSelection();
            cbBuscadorCursos.getEditor().clear();
        }
    }

    @FXML
    void guardar(ActionEvent event) {
        try {
            ProfesorCreateDTO dto = new ProfesorCreateDTO();
            dto.setNombre(txtNombre.getText());
            dto.setApellido1(txtApellido1.getText());
            dto.setApellido2(txtApellido2.getText());
            dto.setCorreoElectronico(txtCorreo.getText());
            dto.setCursosEnseñablesID(
                    cursosCualificados.stream()
                            .map(CursoDTO::getId)
                            .collect(Collectors.toList()));

            if (idEditando != null) {
                profesorService.update(idEditando, dto);
            } else {
                profesorService.crear(dto);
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
