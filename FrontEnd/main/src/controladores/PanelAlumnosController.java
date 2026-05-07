package controladores;
import clases.PermisoUsuario;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ConfigurableApplicationContext;

import service.AlumnoService;
import service.PdfExportService;
import service.SesionUsuarioService;
import DTOs.Alumno.AlumnoDTO;
import DTOs.Curso.CursoDTO;

/**
 * Controlador de JavaFX para la gestión visual de Alumnos ({@code PanelAlumnos.fxml}).
 * Maneja la tabla de alumnos, la paginación, los filtros de búsqueda,
 * y las acciones de crear, editar, eliminar y exportar a PDF, respetando los
 * permisos del usuario logueado.
 */
@Component
public class PanelAlumnosController implements Initializable {

    @Autowired
    private ConfigurableApplicationContext springContext;

    @Autowired
    private AlumnoService alumnoService;

    @Autowired
    private SesionUsuarioService sesionUsuarioService;

    @Autowired
    private PdfExportService pdfExportService;

    private final int FILAS_POR_PAGINA = 5;
    private ObservableList<AlumnoDTO> datosTotales;
    private boolean puedeCrearAlumnos;
    private boolean puedeEditarAlumnos;
    private boolean puedeBorrarAlumnos;

    @FXML
    private Button btnNuevoAlumno;

    @FXML
    private Button btnVolver;

    @FXML
    private ComboBox<String> cbFiltro;

    @FXML
    private TableColumn<AlumnoDTO, Void> colAcciones;

    @FXML
    private TableColumn<AlumnoDTO, Object> colCliente;

    @FXML
    private TableColumn<AlumnoDTO, String> colCorreo;

    @FXML
    private TableColumn<AlumnoDTO, Object> colCursos;

    @FXML
    private TableColumn<AlumnoDTO, Object> colCursando;

    @FXML
    private TableColumn<AlumnoDTO, String> colDni;

    @FXML
    private TableColumn<AlumnoDTO, Long> colId;

    @FXML
    private TableColumn<AlumnoDTO, String> colNombre;

    @FXML
    private Label lblMostrando;

    @FXML
    private Pagination paginacion;

    @FXML
    private TableView<AlumnoDTO> tablaAlumnos;

    @FXML
    private TextField txtBuscar;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (!sesionUsuarioService.tienePermiso(PermisoUsuario.VER_ALUMNOS)) {
            Platform.runLater(this::volverInicioSinEvento);
            return;
        }

        puedeCrearAlumnos = sesionUsuarioService.tienePermiso(PermisoUsuario.CREAR_ALUMNOS);
        puedeEditarAlumnos = sesionUsuarioService.tienePermiso(PermisoUsuario.EDITAR_ALUMNOS);
        puedeBorrarAlumnos = sesionUsuarioService.tienePermiso(PermisoUsuario.BORRAR_ALUMNOS);
        cbFiltro.getItems().addAll("Todos", "Nuevos", "Con cursos completos", "Sin cursos");

        btnNuevoAlumno.setVisible(puedeCrearAlumnos);
        btnNuevoAlumno.setManaged(puedeCrearAlumnos);

        btnNuevoAlumno.setOnAction(event -> {
            if (!puedeCrearAlumnos) {
                return;
            }
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/ModalCrearAlumno.fxml"));
                loader.setControllerFactory(springContext::getBean);
                Parent root = loader.load();
                Stage stage = new Stage();
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setTitle("Crear Nuevo Alumno");
                stage.setScene(new Scene(root));
                stage.showAndWait();
                cargarDatos();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correoElectronico"));
        colDni.setCellValueFactory(new PropertyValueFactory<>("DNI"));

        colCliente.setCellValueFactory(new PropertyValueFactory<>("clientePadre"));
        colCliente.setCellFactory(param -> new TableCell<AlumnoDTO, Object>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("-");
                } else {
                    var cliente = (DTOs.Cliente.ClienteDTO) item;
                    setText(cliente.getNombre());
                }
            }
        });

        colCursos.setCellValueFactory(new PropertyValueFactory<>("cursosRealizados"));
        colCursos.setCellFactory(param -> new TableCell<AlumnoDTO, Object>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    List<CursoDTO> cursos = (List<CursoDTO>) item;
                    String nombres = cursos.isEmpty()
                            ? "-"
                            : cursos.stream().map(CursoDTO::getNombre).collect(Collectors.joining(", "));
                    setText(nombres);
                }
            }
        });

        colCursando.setCellValueFactory(new PropertyValueFactory<>("cursosActuales"));
        colCursando.setCellFactory(param -> new TableCell<AlumnoDTO, Object>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    List<String> cursos = (List<String>) item;
                    if (cursos.isEmpty()) {
                        setText("Sin cursos activos");
                        setStyle("-fx-text-fill: #999;");
                    } else {
                        setText(cursos.stream().collect(Collectors.joining(", ")));
                        setStyle("-fx-text-fill: #333;");
                    }
                }
            }
        });

        colAcciones.setCellFactory(param -> new TableCell<AlumnoDTO, Void>() {
            private final Button btnEditar = new Button("\u270E");
            private final Button btnEliminar = new Button("\uD83D\uDDD1");
            private final Button btnImprimir = new Button("\uD83D\uDDA8");
            private final HBox pane = new HBox(15, btnEditar, btnEliminar, btnImprimir);

            {
                btnEditar.setStyle(
                        "-fx-background-color: transparent; -fx-text-fill: #28547b; -fx-font-size: 16px; -fx-cursor: hand;");
                btnEliminar.setStyle(
                        "-fx-background-color: transparent; -fx-text-fill: #d9534f; -fx-font-size: 16px; -fx-cursor: hand;");
                btnImprimir.setStyle(
                        "-fx-background-color: transparent; -fx-text-fill: #6c757d; -fx-font-size: 16px; -fx-cursor: hand;");
                btnImprimir.setTooltip(new javafx.scene.control.Tooltip("Imprimir ficha en PDF"));
                pane.setAlignment(Pos.CENTER);

                btnImprimir.setOnAction(event -> {
                    AlumnoDTO alumno = getTableView().getItems().get(getIndex());
                    exportarPdfIndividual(alumno);
                });

                btnEditar.setOnAction(event -> {
                    AlumnoDTO alumno = getTableView().getItems().get(getIndex());
                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/ModalCrearAlumno.fxml"));
                        loader.setControllerFactory(springContext::getBean);
                        Parent root = loader.load();

                        ModalCrearAlumnoController controller = loader.getController();
                        controller.preLoadData(alumno);

                        Stage stage = new Stage();
                        stage.initModality(Modality.APPLICATION_MODAL);
                        stage.setTitle("Editar Alumno");
                        stage.setScene(new Scene(root));
                        stage.showAndWait();
                        cargarDatos();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

                btnEliminar.setOnAction(event -> {
                    AlumnoDTO alumno = getTableView().getItems().get(getIndex());
                    try {
                        alumnoService.borrar(alumno.getId());
                        cargarDatos();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    btnEditar.setVisible(puedeEditarAlumnos);
                    btnEditar.setManaged(puedeEditarAlumnos);
                    btnEliminar.setVisible(puedeBorrarAlumnos);
                    btnEliminar.setManaged(puedeBorrarAlumnos);
                    setGraphic(pane);
                }
            }
        });

        cargarDatos();
    }

    private void exportarPdfIndividual(AlumnoDTO alumno) {
        if (alumno == null) return;
        Button anyButton = btnNuevoAlumno != null ? btnNuevoAlumno : btnVolver;
        ExportadorPdfHelper.exportar(anyButton, "alumno_" + alumno.getId(), 1, destino -> {
            try {
                pdfExportService.exportarAlumnoIndividual(destino, alumno,
                        sesionUsuarioService.getDescripcionUsuarioActual());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    public void cargarDatos() {
        try {
            List<AlumnoDTO> lista = alumnoService.listar();
            datosTotales = FXCollections.observableArrayList(lista);
            configurarPaginacion();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void configurarPaginacion() {
        if (datosTotales.isEmpty()) {
            paginacion.setPageCount(1);
            lblMostrando.setText("Mostrando 0-0 de 0 alumnos");
            tablaAlumnos.setItems(FXCollections.observableArrayList());
        } else {
            paginacion.setPageCount((int) Math.ceil((double) datosTotales.size() / FILAS_POR_PAGINA));
            paginacion.setPageFactory(this::crearPagina);
        }
    }

    private javafx.scene.Node crearPagina(int pageIndex) {
        int fromIndex = pageIndex * FILAS_POR_PAGINA;
        int toIndex = Math.min(fromIndex + FILAS_POR_PAGINA, datosTotales.size());

        tablaAlumnos.setItems(FXCollections.observableArrayList(datosTotales.subList(fromIndex, toIndex)));
        lblMostrando
                .setText("Mostrando " + (fromIndex + 1) + "-" + toIndex + " de " + datosTotales.size() + " alumnos");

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
}
