package controladores;

import DTOs.Alumno.AlumnoCreateDTO;
import DTOs.Alumno.AlumnoDTO;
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
public class ModalCrearAlumnoController implements Initializable {

    @Autowired
    private AlumnoService alumnoService;

    @Autowired
    private CursoService cursoService;

    @Autowired
    private ClienteService clienteService;

    @FXML
    private Label lblTitulo;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtApellido1;

    @FXML
    private TextField txtApellido2;

    @FXML
    private TextField txtCorreo;

    @FXML
    private ComboBox<CursoDTO> cbBuscadorCursos;

    @FXML
    private ListView<CursoDTO> listCursosAsignados;

    @FXML
    private ComboBox<ClienteDTO> cbClientePadre;

    private List<CursoDTO> todosLosCursos;
    private List<ClienteDTO> todosLosClientes;
    private ObservableList<CursoDTO> cursosAsignados;
    private Long idEditando = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        idEditando = null;
        cursosAsignados = FXCollections.observableArrayList();
        listCursosAsignados.setItems(cursosAsignados);

        listCursosAsignados.setCellFactory(param -> new ListCell<CursoDTO>() {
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
                            cursosAsignados.remove(item);
                        }
                    });
                }
            }
        });

        todosLosCursos = cursoService.listar();
        todosLosClientes = clienteService.listar();

        cbBuscadorCursos.setConverter(new StringConverter<CursoDTO>() {
            @Override
            public String toString(CursoDTO object) {
                return object != null ? object.getNombre() : "";
            }

            @Override
            public CursoDTO fromString(String string) {
                return buscarCursoPorTexto(string);
            }
        });

        cbClientePadre.setConverter(new StringConverter<ClienteDTO>() {
            @Override
            public String toString(ClienteDTO object) {
                return object != null ? object.getNombre() : "";
            }

            @Override
            public ClienteDTO fromString(String string) {
                return buscarClientePorTexto(string);
            }
        });

        cbBuscadorCursos.setItems(FXCollections.observableArrayList(todosLosCursos));
        cbClientePadre.setItems(FXCollections.observableArrayList(todosLosClientes));

        cbBuscadorCursos.getEditor().setOnKeyReleased(event -> {
            String filtro = cbBuscadorCursos.getEditor().getText();
            List<CursoDTO> filtrados = todosLosCursos.stream()
                    .filter(curso -> curso.getNombre().toLowerCase().contains(normalizar(filtro)))
                    .collect(Collectors.toList());
            cbBuscadorCursos.setItems(FXCollections.observableArrayList(filtrados));
            cbBuscadorCursos.show();
        });

        cbClientePadre.getEditor().setOnKeyReleased(event -> {
            String filtro = cbClientePadre.getEditor().getText();
            List<ClienteDTO> filtrados = todosLosClientes.stream()
                    .filter(cliente -> cliente.getNombre().toLowerCase().contains(normalizar(filtro)))
                    .collect(Collectors.toList());
            cbClientePadre.setItems(FXCollections.observableArrayList(filtrados));
            cbClientePadre.show();
        });
    }

    public void preLoadData(AlumnoDTO alumno) {
        this.idEditando = alumno.getId();
        lblTitulo.setText("Editar Alumno");
        txtNombre.setText(alumno.getNombre());
        txtApellido1.setText(alumno.getApellido1());
        txtApellido2.setText(alumno.getApellido2());
        txtCorreo.setText(alumno.getCorreoElectronico());

        if (alumno.getClientePadre() != null) {
            ClienteDTO clienteSeleccionado = todosLosClientes.stream()
                    .filter(c -> c.getId() == alumno.getClientePadre().getId())
                    .findFirst()
                    .orElse(alumno.getClientePadre());
            cbClientePadre.setValue(clienteSeleccionado);
        }

        if (alumno.getCursosRealizados() != null) {
            cursosAsignados.setAll(alumno.getCursosRealizados());
        }
    }

    @FXML
    void agregarCurso(ActionEvent event) {
        CursoDTO seleccionado = cbBuscadorCursos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            seleccionado = buscarCursoPorTexto(cbBuscadorCursos.getEditor().getText());
        }

        if (seleccionado != null) {
            long idSeleccionado = seleccionado.getId();
            boolean yaAsignado = cursosAsignados.stream()
                    .anyMatch(curso -> curso.getId() == idSeleccionado);
            if (yaAsignado) {
                return;
            }

            cursosAsignados.add(seleccionado);
            cbBuscadorCursos.getSelectionModel().clearSelection();
            cbBuscadorCursos.getEditor().clear();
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

            dto.setCursosRealizadosID(
                    cursosAsignados.stream().map(CursoDTO::getId).collect(Collectors.toList())
            );

            ClienteDTO clienteSeleccionado = cbClientePadre.getSelectionModel().getSelectedItem();
            if (clienteSeleccionado == null) {
                clienteSeleccionado = buscarClientePorTexto(cbClientePadre.getEditor().getText());
            }
            if (clienteSeleccionado != null) {
                dto.setClientePadreID(clienteSeleccionado.getId());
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

    private CursoDTO buscarCursoPorTexto(String texto) {
        return todosLosCursos.stream()
                .filter(curso -> curso.getNombre().equalsIgnoreCase(texto == null ? "" : texto.trim()))
                .findFirst()
                .orElse(null);
    }

    private ClienteDTO buscarClientePorTexto(String texto) {
        return todosLosClientes.stream()
                .filter(cliente -> cliente.getNombre().equalsIgnoreCase(texto == null ? "" : texto.trim()))
                .findFirst()
                .orElse(null);
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.toLowerCase();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }
}
