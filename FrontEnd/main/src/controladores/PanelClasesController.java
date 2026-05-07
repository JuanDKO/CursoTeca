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

import service.ClaseService;
import service.PdfExportService;
import service.SesionUsuarioService;
import DTOs.Clase.ClaseDTO;
import DTOs.Alumno.AlumnoDTO;

/**
 * Controlador de JavaFX para la gestión visual de Clases ({@code PanelClases.fxml}).
 * Muestra el listado de clases con su profesor, curso y alumnos asignados.
 * Controla la creación, edición, borrado y exportación a PDF según los permisos.
 */
@Component
public class PanelClasesController implements Initializable {

    @Autowired
    private ConfigurableApplicationContext springContext;

    @Autowired
    private ClaseService claseService;

    @Autowired
    private SesionUsuarioService sesionUsuarioService;

    @Autowired
    private PdfExportService pdfExportService;

    private final int FILAS_POR_PAGINA = 5;
    private ObservableList<ClaseDTO> datosTotales;
    private boolean puedeCrearClases;
    private boolean puedeEditarClases;
    private boolean puedeBorrarClases;

    @FXML
    private Button btnNuevaClase;

    @FXML
    private Button btnVolver;

    @FXML
    private ComboBox<String> cbFiltro;

    @FXML
    private TableColumn<ClaseDTO, Void> colAcciones;

    @FXML
    private TableColumn<ClaseDTO, Object> colAlumnos;

    @FXML
    private TableColumn<ClaseDTO, Object> colCurso;

    @FXML
    private TableColumn<ClaseDTO, Object> colEstado;

    @FXML
    private TableColumn<ClaseDTO, Long> colId;

    @FXML
    private TableColumn<ClaseDTO, Object> colProfesor;

    @FXML
    private Label lblMostrando;

    @FXML
    private Pagination paginacion;

    @FXML
    private TableView<ClaseDTO> tablaClases;

    @FXML
    private TextField txtBuscar;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (!sesionUsuarioService.tienePermiso(PermisoUsuario.VER_CLASES)) {
            Platform.runLater(this::volverInicioSinEvento);
            return;
        }

        puedeCrearClases = sesionUsuarioService.tienePermiso(PermisoUsuario.CREAR_CLASES);
        puedeEditarClases = sesionUsuarioService.tienePermiso(PermisoUsuario.EDITAR_CLASES);
        puedeBorrarClases = sesionUsuarioService.tienePermiso(PermisoUsuario.BORRAR_CLASES);
        cbFiltro.getItems().addAll("Todas", "Activas", "Finalizadas");

        btnNuevaClase.setVisible(puedeCrearClases);
        btnNuevaClase.setManaged(puedeCrearClases);

        btnNuevaClase.setOnAction(event -> {
            if (!puedeCrearClases) {
                return;
            }
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/ModalCrearClase.fxml"));
                loader.setControllerFactory(springContext::getBean);
                Parent root = loader.load();
                Stage stage = new Stage();
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setTitle("Crear Nueva Clase");
                stage.setScene(new Scene(root));
                stage.showAndWait();
                cargarDatos();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        colCurso.setCellValueFactory(new PropertyValueFactory<>("curso"));
        colCurso.setCellFactory(param -> new TableCell<ClaseDTO, Object>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    var curso = (DTOs.Curso.CursoDTO) item;
                    setText(curso.getNombre());
                }
            }
        });

        colProfesor.setCellValueFactory(new PropertyValueFactory<>("profesor"));
        colProfesor.setCellFactory(param -> new TableCell<ClaseDTO, Object>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    var prof = (DTOs.Profesor.ProfesorDTO) item;
                    setText(prof.getNombre());
                }
            }
        });

        colAlumnos.setCellValueFactory(new PropertyValueFactory<>("alumnos"));
        colAlumnos.setCellFactory(param -> new TableCell<ClaseDTO, Object>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    List<AlumnoDTO> alumnos = (List<AlumnoDTO>) item;
                    Label lbl = new Label("\uD83D\uDC65 " + alumnos.size());
                    lbl.setAlignment(Pos.CENTER);
                    lbl.setStyle("-fx-font-size: 14px; -fx-text-fill: #333;");
                    setGraphic(lbl);
                }
            }
        });

        colEstado.setCellValueFactory(new PropertyValueFactory<>("finalizado"));
        colEstado.setCellFactory(param -> new TableCell<ClaseDTO, Object>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    boolean finalizado = (Boolean) item;
                    if (!finalizado) {
                        Label icon = new Label("\u25CF");
                        icon.setStyle("-fx-text-fill: #5cb85c; -fx-font-size: 16px;");
                        Label lbl = new Label("Activa");
                        lbl.setStyle("-fx-font-size: 14px; -fx-text-fill: #333;");
                        HBox box = new HBox(5, icon, lbl);
                        box.setAlignment(Pos.CENTER);
                        setGraphic(box);
                    } else {
                        Label icon = new Label("\u2714");
                        icon.setStyle("-fx-text-fill: #999999; -fx-font-size: 14px;");
                        HBox iconBox = new HBox(icon);
                        iconBox.setAlignment(Pos.CENTER);
                        iconBox.setStyle("-fx-background-color: #dcdcdc; -fx-background-radius: 10px; -fx-min-width: 18px; -fx-min-height: 18px; -fx-max-width: 18px; -fx-max-height: 18px;");
                        Label lbl = new Label("Finalizada");
                        lbl.setStyle("-fx-font-size: 14px; -fx-text-fill: #333;");
                        HBox box = new HBox(5, iconBox, lbl);
                        box.setAlignment(Pos.CENTER);
                        setGraphic(box);
                    }
                }
            }
        });

        colAcciones.setCellFactory(param -> new TableCell<ClaseDTO, Void>() {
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
                    ClaseDTO clase = getTableView().getItems().get(getIndex());
                    exportarPdfIndividual(clase);
                });

                btnEditar.setOnAction(event -> {
                    ClaseDTO clase = getTableView().getItems().get(getIndex());
                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/ModalCrearClase.fxml"));
                        loader.setControllerFactory(springContext::getBean);
                        Parent root = loader.load();

                        ModalCrearClaseController controller = loader.getController();
                        controller.preLoadData(clase);

                        Stage stage = new Stage();
                        stage.initModality(Modality.APPLICATION_MODAL);
                        stage.setTitle("Editar Clase");
                        stage.setScene(new Scene(root));
                        stage.showAndWait();
                        cargarDatos();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

                btnEliminar.setOnAction(event -> {
                    ClaseDTO clase = getTableView().getItems().get(getIndex());
                    try {
                        claseService.borrar(clase.getId());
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
                    btnEditar.setVisible(puedeEditarClases);
                    btnEditar.setManaged(puedeEditarClases);
                    btnEliminar.setVisible(puedeBorrarClases);
                    btnEliminar.setManaged(puedeBorrarClases);
                    setGraphic(pane);
                }
            }
        });

        cargarDatos();
    }

    private void exportarPdfIndividual(ClaseDTO clase) {
        if (clase == null) return;
        Button anyButton = btnNuevaClase != null ? btnNuevaClase : btnVolver;
        ExportadorPdfHelper.exportar(anyButton, "clase_" + clase.getId(), 1, destino -> {
            try {
                pdfExportService.exportarClaseIndividual(destino, clase,
                        sesionUsuarioService.getDescripcionUsuarioActual());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    public void cargarDatos() {
        try {
            List<ClaseDTO> lista = claseService.listar();
            datosTotales = FXCollections.observableArrayList(lista);
            configurarPaginacion();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void configurarPaginacion() {
        if (datosTotales.isEmpty()) {
            paginacion.setPageCount(1);
            lblMostrando.setText("Mostrando 0-0 de 0 clases");
            tablaClases.setItems(FXCollections.observableArrayList());
        } else {
            paginacion.setPageCount((int) Math.ceil((double) datosTotales.size() / FILAS_POR_PAGINA));
            paginacion.setPageFactory(this::crearPagina);
        }
    }

    private javafx.scene.Node crearPagina(int pageIndex) {
        int fromIndex = pageIndex * FILAS_POR_PAGINA;
        int toIndex = Math.min(fromIndex + FILAS_POR_PAGINA, datosTotales.size());

        tablaClases.setItems(FXCollections.observableArrayList(datosTotales.subList(fromIndex, toIndex)));
        lblMostrando.setText("Mostrando " + (fromIndex + 1) + "-" + toIndex + " de " + datosTotales.size() + " clases");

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
