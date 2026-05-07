package controladores;

import DTOs.Alumno.AlumnoDTO;
import DTOs.Cliente.ClienteDTO;
import DTOs.Curso.CursoDTO;
import clases.PermisoUsuario;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;
import service.ClienteService;
import service.PdfExportService;
import service.SesionUsuarioService;

import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Controlador de JavaFX para la gestión visual de Clientes ({@code PanelClientes.fxml}).
 * Gestiona el listado de empresas clientes, permitiendo filtrar por diversos criterios
 * y visualizar los alumnos asociados a cada cliente desde la tabla.
 */
@Component
public class PanelClientesController implements Initializable {

    @Autowired
    private ConfigurableApplicationContext springContext;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private SesionUsuarioService sesionUsuarioService;

    @Autowired
    private PdfExportService pdfExportService;

    private final int FILAS_POR_PAGINA = 5;
    private List<ClienteDTO> datosFuente;
    private ObservableList<ClienteDTO> datosTotales;
    private boolean puedeCrearClientes;
    private boolean puedeEditarClientes;
    private boolean puedeBorrarClientes;

    @FXML
    private Button btnNuevoCliente;

    @FXML
    private Button btnVolver;

    @FXML
    private ComboBox<String> cbFiltro;

    @FXML
    private TableColumn<ClienteDTO, Void> colAcciones;

    @FXML
    private TableColumn<ClienteDTO, Object> colAlumnos;

    @FXML
    private TableColumn<ClienteDTO, Long> colId;

    @FXML
    private TableColumn<ClienteDTO, String> colNif;

    @FXML
    private TableColumn<ClienteDTO, String> colNombre;

    @FXML
    private TableColumn<ClienteDTO, Object> colCurso;

    @FXML
    private Label lblMostrando;

    @FXML
    private Pagination paginacion;

    @FXML
    private TableView<ClienteDTO> tablaClientes;

    @FXML
    private TextField txtBuscar;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (!sesionUsuarioService.tienePermiso(PermisoUsuario.VER_CLIENTES)) {
            Platform.runLater(this::volverInicioSinEvento);
            return;
        }

        puedeCrearClientes = sesionUsuarioService.tienePermiso(PermisoUsuario.CREAR_CLIENTES);
        puedeEditarClientes = sesionUsuarioService.tienePermiso(PermisoUsuario.EDITAR_CLIENTES);
        puedeBorrarClientes = sesionUsuarioService.tienePermiso(PermisoUsuario.BORRAR_CLIENTES);
        cbFiltro.getItems().addAll("Todos", "Con alumnos", "Sin alumnos", "Con curso pedido", "Sin curso pedido");

        btnNuevoCliente.setVisible(puedeCrearClientes);
        btnNuevoCliente.setManaged(puedeCrearClientes);
        btnNuevoCliente.setOnAction(event -> abrirModalCrear(null));

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNif.setCellValueFactory(new PropertyValueFactory<>("NIF"));
        colCurso.setCellValueFactory(new PropertyValueFactory<>("cursoPedido"));
        colAlumnos.setCellValueFactory(new PropertyValueFactory<>("alumnos"));

        colCurso.setCellFactory(param -> new TableCell<ClienteDTO, Object>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("-");
                    setGraphic(null);
                } else {
                    CursoDTO curso = (CursoDTO) item;
                    setText(curso.getNombre());
                    setGraphic(null);
                }
            }
        });

        colAlumnos.setCellFactory(param -> new TableCell<ClienteDTO, Object>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("-");
                    setGraphic(null);
                } else {
                    List<AlumnoDTO> alumnos = (List<AlumnoDTO>) item;
                    if (alumnos.isEmpty()) {
                        setText("Sin alumnos");
                        setGraphic(null);
                    } else {
                        setText(null);
                        MenuButton btn = new MenuButton("Ver (" + alumnos.size() + ")");
                        btn.setStyle("-fx-background-color: #28547b; -fx-text-fill: white; -fx-text-base-color: white; -fx-mark-color: white; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 12px; -fx-font-weight: bold;");
                        for (AlumnoDTO alumno : alumnos) {
                            Label lbl = new Label(nombreCompletoAlumno(alumno));
                            lbl.setStyle("-fx-padding: 4 10; -fx-font-size: 13px; -fx-text-fill: #333;");
                            btn.getItems().add(new CustomMenuItem(lbl, false));
                        }
                        setGraphic(btn);
                    }
                }
            }
        });

        colAcciones.setCellFactory(param -> new TableCell<ClienteDTO, Void>() {
            private final Button btnEditar = new Button("✎");
            private final Button btnEliminar = new Button("🗑");
            private final Button btnImprimir = new Button("🖨");
            private final HBox pane = new HBox(15, btnEditar, btnEliminar, btnImprimir);

            {
                btnEditar.setStyle("-fx-background-color: transparent; -fx-text-fill: #28547b; -fx-font-size: 16px; -fx-cursor: hand;");
                btnEliminar.setStyle("-fx-background-color: transparent; -fx-text-fill: #d9534f; -fx-font-size: 16px; -fx-cursor: hand;");
                btnImprimir.setStyle("-fx-background-color: transparent; -fx-text-fill: #6c757d; -fx-font-size: 16px; -fx-cursor: hand;");
                btnImprimir.setTooltip(new javafx.scene.control.Tooltip("Imprimir ficha en PDF"));
                pane.setAlignment(Pos.CENTER);

                btnEditar.setOnAction(event -> abrirModalCrear(getTableView().getItems().get(getIndex())));
                btnEliminar.setOnAction(event -> {
                    ClienteDTO cliente = getTableView().getItems().get(getIndex());
                    try {
                        clienteService.borrar(cliente.getId());
                        cargarDatos();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
                btnImprimir.setOnAction(event -> exportarPdfIndividual(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    btnEditar.setVisible(puedeEditarClientes);
                    btnEditar.setManaged(puedeEditarClientes);
                    btnEliminar.setVisible(puedeBorrarClientes);
                    btnEliminar.setManaged(puedeBorrarClientes);
                    setGraphic(pane);
                }
            }
        });

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cbFiltro.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        cargarDatos();
    }

    private void exportarPdfIndividual(ClienteDTO cliente) {
        if (cliente == null) return;
        Button anyButton = btnNuevoCliente != null ? btnNuevoCliente : btnVolver;
        ExportadorPdfHelper.exportar(anyButton, "cliente_" + cliente.getId(), 1, destino -> {
            try {
                pdfExportService.exportarClienteIndividual(destino, cliente,
                        sesionUsuarioService.getDescripcionUsuarioActual());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    public void cargarDatos() {
        try {
            datosFuente = new ArrayList<>(clienteService.listar());
            aplicarFiltros();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void aplicarFiltros() {
        if (datosFuente == null) {
            return;
        }

        String busqueda = normalizar(txtBuscar.getText());
        String filtro = cbFiltro.getValue();

        List<ClienteDTO> resultado = datosFuente.stream()
                .filter(cliente -> coincideBusqueda(cliente, busqueda))
                .collect(Collectors.toList());

        if (filtro != null) {
            switch (filtro) {
                case "Con alumnos":
                    resultado = resultado.stream()
                            .filter(cliente -> cliente.getAlumnos() != null && !cliente.getAlumnos().isEmpty())
                            .collect(Collectors.toList());
                    break;
                case "Sin alumnos":
                    resultado = resultado.stream()
                            .filter(cliente -> cliente.getAlumnos() == null || cliente.getAlumnos().isEmpty())
                            .collect(Collectors.toList());
                    break;
                case "Con curso pedido":
                    resultado = resultado.stream()
                            .filter(cliente -> cliente.getCursoPedido() != null)
                            .collect(Collectors.toList());
                    break;
                case "Sin curso pedido":
                    resultado = resultado.stream()
                            .filter(cliente -> cliente.getCursoPedido() == null)
                            .collect(Collectors.toList());
                    break;
                default:
                    resultado.sort(Comparator.comparingLong(ClienteDTO::getId));
                    break;
            }
        }

        datosTotales = FXCollections.observableArrayList(resultado);
        paginacion.setCurrentPageIndex(0);
        configurarPaginacion();
    }

    private boolean coincideBusqueda(ClienteDTO cliente, String busqueda) {
        if (busqueda == null || busqueda.isBlank()) {
            return true;
        }

        boolean coincideNombre = normalizar(cliente.getNombre()).contains(busqueda);
        boolean coincideNif = normalizar(cliente.getNIF()).contains(busqueda);
        boolean coincideCurso = cliente.getCursoPedido() != null
                && normalizar(cliente.getCursoPedido().getNombre()).contains(busqueda);
        boolean coincideAlumno = cliente.getAlumnos() != null && cliente.getAlumnos().stream()
                .map(this::nombreCompletoAlumno)
                .map(this::normalizar)
                .anyMatch(nombre -> nombre.contains(busqueda));

        return coincideNombre || coincideNif || coincideCurso || coincideAlumno;
    }

    private void configurarPaginacion() {
        if (datosTotales.isEmpty()) {
            paginacion.setPageCount(1);
            lblMostrando.setText("Mostrando 0-0 de 0 clientes");
            tablaClientes.setItems(FXCollections.observableArrayList());
        } else {
            paginacion.setPageCount((int) Math.ceil((double) datosTotales.size() / FILAS_POR_PAGINA));
            paginacion.setPageFactory(this::crearPagina);
        }
    }

    private javafx.scene.Node crearPagina(int pageIndex) {
        int fromIndex = pageIndex * FILAS_POR_PAGINA;
        int toIndex = Math.min(fromIndex + FILAS_POR_PAGINA, datosTotales.size());

        tablaClientes.setItems(FXCollections.observableArrayList(datosTotales.subList(fromIndex, toIndex)));
        lblMostrando.setText("Mostrando " + (fromIndex + 1) + "-" + toIndex + " de " + datosTotales.size() + " clientes");

        return new javafx.scene.layout.Region();
    }

    @FXML
    void volverInicio(ActionEvent event) {
        volverInicioSinEvento();
    }

    private void volverInicioSinEvento() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/PanelInicio.fxml"));
            loader.setControllerFactory(springContext::getBean);
            Parent root = loader.load();
            Stage stage = (Stage) btnVolver.getScene().getWindow();
            stage.setTitle("CursoTeca - Panel de Inicio");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void abrirModalCrear(ClienteDTO cliente) {
        if (!puedeCrearClientes && cliente == null) {
            return;
        }

        if (!puedeEditarClientes && cliente != null) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/ModalCrearCliente.fxml"));
            loader.setControllerFactory(springContext::getBean);
            Parent root = loader.load();

            if (cliente != null) {
                ModalCrearClienteController controller = loader.getController();
                controller.preLoadData(cliente);
            }

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(cliente == null ? "Crear Nuevo Cliente" : "Editar Cliente");
            stage.setScene(new Scene(root));
            stage.showAndWait();
            cargarDatos();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String nombreCompletoAlumno(AlumnoDTO alumno) {
        return Stream.of(alumno.getNombre(), alumno.getApellido1(), alumno.getApellido2())
                .filter(valor -> valor != null && !valor.isBlank())
                .collect(Collectors.joining(" "));
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.toLowerCase();
    }
}
