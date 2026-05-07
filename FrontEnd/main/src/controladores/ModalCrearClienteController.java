package controladores;

import DTOs.Alumno.AlumnoDTO;
import DTOs.Cliente.ClienteCreateDTO;
import DTOs.Cliente.ClienteDTO;
import DTOs.Curso.CursoDTO;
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
import service.AlumnoService;
import service.ClienteService;
import service.CursoService;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class ModalCrearClienteController implements Initializable {

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private CursoService cursoService;

    @Autowired
    private AlumnoService alumnoService;

    @FXML
    private ComboBox<AlumnoDTO> cbBuscadorAlumnos;

    @FXML
    private ComboBox<CursoDTO> cbCursoPedido;

    @FXML
    private Label lblTitulo;

    @FXML
    private ListView<AlumnoDTO> listAlumnosAsignados;

    @FXML
    private TextField txtNif;

    @FXML
    private TextField txtNombre;

    private List<AlumnoDTO> todosLosAlumnos;
    private List<CursoDTO> todosLosCursos;
    private ObservableList<AlumnoDTO> alumnosAsignados;
    private Long idEditando = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        idEditando = null;
        alumnosAsignados = FXCollections.observableArrayList();
        listAlumnosAsignados.setItems(alumnosAsignados);

        listAlumnosAsignados.setCellFactory(param -> new ListCell<AlumnoDTO>() {
            @Override
            protected void updateItem(AlumnoDTO item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(nombreCompletoAlumno(item));
                    setOnMouseClicked(event -> {
                        if (event.getClickCount() == 2) {
                            alumnosAsignados.remove(item);
                        }
                    });
                }
            }
        });

        todosLosAlumnos = alumnoService.listar();
        todosLosCursos = cursoService.listar();

        cbBuscadorAlumnos.setConverter(new StringConverter<AlumnoDTO>() {
            @Override
            public String toString(AlumnoDTO object) {
                return object != null ? nombreCompletoAlumno(object) : "";
            }

            @Override
            public AlumnoDTO fromString(String string) {
                return buscarAlumnoPorTexto(string);
            }
        });

        cbCursoPedido.setConverter(new StringConverter<CursoDTO>() {
            @Override
            public String toString(CursoDTO object) {
                return object != null ? object.getNombre() : "";
            }

            @Override
            public CursoDTO fromString(String string) {
                return buscarCursoPorTexto(string);
            }
        });

        cbBuscadorAlumnos.setItems(FXCollections.observableArrayList(todosLosAlumnos));
        cbCursoPedido.setItems(FXCollections.observableArrayList(todosLosCursos));

        cbBuscadorAlumnos.getEditor().setOnKeyReleased(event -> {
            String filtro = cbBuscadorAlumnos.getEditor().getText();
            List<AlumnoDTO> filtrados = todosLosAlumnos.stream()
                    .filter(alumno -> nombreCompletoAlumno(alumno).toLowerCase().contains(normalizar(filtro)))
                    .collect(Collectors.toList());
            cbBuscadorAlumnos.setItems(FXCollections.observableArrayList(filtrados));
            cbBuscadorAlumnos.show();
        });

        cbCursoPedido.getEditor().setOnKeyReleased(event -> {
            String filtro = cbCursoPedido.getEditor().getText();
            List<CursoDTO> filtrados = todosLosCursos.stream()
                    .filter(curso -> curso.getNombre().toLowerCase().contains(normalizar(filtro)))
                    .collect(Collectors.toList());
            cbCursoPedido.setItems(FXCollections.observableArrayList(filtrados));
            cbCursoPedido.show();
        });
    }

    public void preLoadData(ClienteDTO cliente) {
        idEditando = cliente.getId();
        lblTitulo.setText("Editar Cliente");
        txtNombre.setText(cliente.getNombre());
        txtNif.setText(cliente.getNIF());

        if (cliente.getCursoPedido() != null) {
            CursoDTO cursoSeleccionado = todosLosCursos.stream()
                    .filter(curso -> curso.getId() == cliente.getCursoPedido().getId())
                    .findFirst()
                    .orElse(cliente.getCursoPedido());
            cbCursoPedido.setValue(cursoSeleccionado);
        }

        if (cliente.getAlumnos() != null) {
            alumnosAsignados.setAll(cliente.getAlumnos());
        }
    }

    @FXML
    void agregarAlumno(ActionEvent event) {
        AlumnoDTO seleccionado = cbBuscadorAlumnos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            seleccionado = buscarAlumnoPorTexto(cbBuscadorAlumnos.getEditor().getText());
        }

        if (seleccionado != null) {
            long idSeleccionado = seleccionado.getId();
            boolean yaAsignado = alumnosAsignados.stream()
                    .anyMatch(alumno -> alumno.getId() == idSeleccionado);
            if (yaAsignado) {
                return;
            }

            alumnosAsignados.add(seleccionado);
            cbBuscadorAlumnos.getSelectionModel().clearSelection();
            cbBuscadorAlumnos.getEditor().clear();
        }
    }

    @FXML
    void cancelar(ActionEvent event) {
        cerrarVentana();
    }

    @FXML
    void guardar(ActionEvent event) {
        try {
            ClienteCreateDTO dto = new ClienteCreateDTO();
            dto.setNombre(txtNombre.getText());
            dto.setNIF(txtNif.getText());
            dto.setAlumnosID(alumnosAsignados.stream().map(AlumnoDTO::getId).collect(Collectors.toList()));

            CursoDTO cursoSeleccionado = cbCursoPedido.getSelectionModel().getSelectedItem();
            if (cursoSeleccionado == null) {
                cursoSeleccionado = buscarCursoPorTexto(cbCursoPedido.getEditor().getText());
            }
            dto.setCursoPedidoID(cursoSeleccionado != null ? cursoSeleccionado.getId() : 0L);

            if (idEditando != null) {
                clienteService.update(idEditando, dto);
            } else {
                clienteService.crear(dto);
            }

            cerrarVentana();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private AlumnoDTO buscarAlumnoPorTexto(String texto) {
        return todosLosAlumnos.stream()
                .filter(alumno -> nombreCompletoAlumno(alumno).equalsIgnoreCase(texto == null ? "" : texto.trim()))
                .findFirst()
                .orElse(null);
    }

    private CursoDTO buscarCursoPorTexto(String texto) {
        return todosLosCursos.stream()
                .filter(curso -> curso.getNombre().equalsIgnoreCase(texto == null ? "" : texto.trim()))
                .findFirst()
                .orElse(null);
    }

    private String nombreCompletoAlumno(AlumnoDTO alumno) {
        return Stream.of(alumno.getNombre(), alumno.getApellido1(), alumno.getApellido2())
                .filter(valor -> valor != null && !valor.isBlank())
                .collect(Collectors.joining(" "));
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.toLowerCase();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }
}
