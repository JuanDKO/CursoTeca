package controladores;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import javafx.stage.Stage;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import service.CursoService;
import DTOs.Curso.CursoDTO;
import DTOs.Curso.CursoCreateDTO;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ListCell;
import javafx.util.StringConverter;
import javafx.scene.input.KeyEvent;

@Component
public class ModalCrearCursoController implements Initializable {

    @Autowired
    private CursoService cursoService;

    @FXML
    private TextField txtDuracionCantidad;

    @FXML
    private ComboBox<String> cbDuracionUnidad;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtPrecio;

    @FXML
    private ComboBox<CursoDTO> cbBuscadorCursos;

    @FXML
    private Label lblTitulo;

    @FXML
    private ListView<CursoDTO> listCursosAgregados;

    private List<CursoDTO> todosLosCursos;
    private ObservableList<CursoDTO> cursosAgregados;
    private Long idEditando = null;

    public void preLoadData(CursoDTO curso) {
        this.idEditando = curso.getId();
        lblTitulo.setText("Editar Curso");
        txtNombre.setText(curso.getNombre());
        txtPrecio.setText(String.valueOf(curso.getPrecio()));
        txtDuracionCantidad.setText(String.valueOf(curso.getDuracionCantidad()));
        cbDuracionUnidad.setValue(curso.getDuracionUnidad());
        if (curso.getCursosRequeridos() != null) {
            cursosAgregados.addAll(curso.getCursosRequeridos());
        }
    }

    @FXML
    void cancelar(ActionEvent event) {
        cerrarVentana();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        idEditando = null;
        cbDuracionUnidad.getItems().addAll("Semanas", "Meses", "Horas", "Dias");
        cbDuracionUnidad.setValue("Semanas");
        cursosAgregados = FXCollections.observableArrayList();
        listCursosAgregados.setItems(cursosAgregados);

        // Validación para que el campo de precio solo acepte números y un punto decimal
        txtPrecio.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*(\\.\\d*)?")) {
                txtPrecio.setText(oldValue);
            }
        });

        // Configurar ListView para mostrar nombres y botón de eliminar
        listCursosAgregados.setCellFactory(param -> new ListCell<CursoDTO>() {
            @Override
            protected void updateItem(CursoDTO item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item.getNombre());
                    // To do it perfectly, we could add a button inside the cell to remove it,
                    // but for simplicity right now we can add an onMouseClicked event to remove
                    setOnMouseClicked(e -> {
                        if (e.getClickCount() == 2) { // Doble click para eliminar
                            cursosAgregados.remove(item);
                        }
                    });
                }
            }
        });

        // Obtener todos los cursos
        todosLosCursos = cursoService.listar();
        
        // Configurar un StringConverter para que el ComboBox muestre el nombre del objeto CursoDTO
        cbBuscadorCursos.setConverter(new StringConverter<CursoDTO>() {
            @Override
            public String toString(CursoDTO object) {
                return object != null ? object.getNombre() : "";
            }

            @Override
            public CursoDTO fromString(String string) {
                return todosLosCursos.stream().filter(c -> c.getNombre().equals(string)).findFirst().orElse(null);
            }
        });

        cbBuscadorCursos.setItems(FXCollections.observableArrayList(todosLosCursos));

        // Lógica simple de buscador en ComboBox Editable
        cbBuscadorCursos.getEditor().setOnKeyReleased(event -> {
            String filter = cbBuscadorCursos.getEditor().getText();
            if (filter == null || filter.isEmpty()) {
                cbBuscadorCursos.setItems(FXCollections.observableArrayList(todosLosCursos));
            } else {
                List<CursoDTO> filtrados = todosLosCursos.stream()
                        .filter(c -> c.getNombre().toLowerCase().contains(filter.toLowerCase()))
                        .collect(Collectors.toList());
                cbBuscadorCursos.setItems(FXCollections.observableArrayList(filtrados));
            }
            cbBuscadorCursos.show();
        });
    }

    @FXML
    void agregarCursoRequerido(ActionEvent event) {
        CursoDTO seleccionado = cbBuscadorCursos.getSelectionModel().getSelectedItem();
        // Si no se seleccionó el objeto pero el usuario escribió el nombre completo exacto
        if (seleccionado == null) {
            String texto = cbBuscadorCursos.getEditor().getText();
            seleccionado = todosLosCursos.stream().filter(c -> c.getNombre().equalsIgnoreCase(texto)).findFirst().orElse(null);
        }

        if (seleccionado != null && !cursosAgregados.contains(seleccionado)) {
            cursosAgregados.add(seleccionado);
            cbBuscadorCursos.getEditor().clear();
        }
    }

    @FXML
    void guardar(ActionEvent event) {
        try {
            CursoCreateDTO dto = new CursoCreateDTO();
            dto.setNombre(txtNombre.getText());
            dto.setPrecio(Float.parseFloat(txtPrecio.getText()));
            dto.setDuracionCantidad(Integer.parseInt(txtDuracionCantidad.getText()));
            dto.setDuracionUnidad(cbDuracionUnidad.getValue());
            
            // Recoger IDs de los cursos agregados
            List<Long> idsRequeridos = cursosAgregados.stream().map(CursoDTO::getId).collect(Collectors.toList());
            dto.setCursosRequeridosID(idsRequeridos);

            if (idEditando != null) {
                cursoService.update(idEditando, dto);
            } else {
                cursoService.crear(dto);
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
