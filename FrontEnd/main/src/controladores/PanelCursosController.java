package controladores;
import clases.PermisoUsuario;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import service.CursoService;
import service.PdfExportService;
import DTOs.Curso.CursoDTO;
import java.util.List;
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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ConfigurableApplicationContext;

import service.SesionUsuarioService;

/**
 * Controlador de JavaFX para la gestión visual de Cursos ({@code PanelCursos.fxml}).
 * Presenta una tabla con todos los cursos y sus pre-requisitos. Permite ordenar,
 * buscar y aplicar filtros de precios. Además gestiona las operaciones de CRUD
 * y la exportación de la ficha de curso a PDF.
 */
@Component
public class PanelCursosController implements Initializable {

    @Autowired
    private ConfigurableApplicationContext springContext;

    @Autowired
    private CursoService cursoService;

    @Autowired
    private SesionUsuarioService sesionUsuarioService;

    @Autowired
    private PdfExportService pdfExportService;

    private final int FILAS_POR_PAGINA = 5;
    private List<CursoDTO> datosFuente;
    private ObservableList<CursoDTO> datosTotales;
    private boolean puedeCrearCursos;
    private boolean puedeEditarCursos;
    private boolean puedeBorrarCursos;

    @FXML
    private Button btnNuevoCurso;

    @FXML
    private Button btnVolver;

    @FXML
    private ComboBox<String> cbFiltro;

    @FXML
    private TableColumn<CursoDTO, Void> colAcciones;

    @FXML
    private TableColumn<CursoDTO, String> colDuracion;

    @FXML
    private TableColumn<CursoDTO, Long> colId;

    @FXML
    private TableColumn<CursoDTO, String> colNombre;

    @FXML
    private TableColumn<CursoDTO, Float> colPrecio;

    @FXML
    private TableColumn<CursoDTO, Object> colRequisitos;

    @FXML
    private Label lblMostrando;

    @FXML
    private Pagination paginacion;

    @FXML
    private TableView<CursoDTO> tablaCursos;

    @FXML
    private TextField txtBuscar;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (!sesionUsuarioService.tienePermiso(PermisoUsuario.VER_CURSOS)) {
            Platform.runLater(this::volverInicioSinEvento);
            return;
        }

        puedeCrearCursos = sesionUsuarioService.tienePermiso(PermisoUsuario.CREAR_CURSOS);
        puedeEditarCursos = sesionUsuarioService.tienePermiso(PermisoUsuario.EDITAR_CURSOS);
        puedeBorrarCursos = sesionUsuarioService.tienePermiso(PermisoUsuario.BORRAR_CURSOS);

        // Inicializar ComboBox
        cbFiltro.getItems().addAll("Todos", "Recientes", "Más caros", "Más baratos");

        btnNuevoCurso.setVisible(puedeCrearCursos);
        btnNuevoCurso.setManaged(puedeCrearCursos);

        // Configurar botón Nuevo
        btnNuevoCurso.setOnAction(event -> {
            if (!puedeCrearCursos) {
                return;
            }
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/ModalCrearCurso.fxml"));
                loader.setControllerFactory(springContext::getBean);
                Parent root = loader.load();
                Stage stage = new Stage();
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setTitle("Crear Nuevo Curso");
                stage.setScene(new Scene(root));
                stage.showAndWait();
                cargarDatos(); // Recargar datos tras cerrar el modal
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        // Configurar Columnas
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colDuracion.setCellValueFactory(new PropertyValueFactory<>("duracion"));
        colRequisitos.setCellValueFactory(new PropertyValueFactory<>("cursosRequeridos"));

        // Renderizado personalizado para Pre-requisitos
        colRequisitos.setCellFactory(param -> new TableCell<CursoDTO, Object>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    List<CursoDTO> reqs = (List<CursoDTO>) item;
                    if (reqs.isEmpty()) {
                        setText("-");
                    } else {
                        String names = reqs.stream().map(CursoDTO::getNombre).collect(Collectors.joining(", "));
                        setText(names);
                    }
                }
            }
        });

        // Configurar Columna de Acciones con Botones Editar/Eliminar/Imprimir
        colAcciones.setCellFactory(param -> new TableCell<CursoDTO, Void>() {
            private final Button btnEditar = new Button("✎");
            private final Button btnEliminar = new Button("🗑");
            private final Button btnImprimir = new Button("🖨");
            private final HBox pane = new HBox(10, btnEditar, btnEliminar, btnImprimir);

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
                    CursoDTO curso = getTableView().getItems().get(getIndex());
                    exportarPdfIndividual(curso);
                });

                btnEditar.setOnAction(event -> {
                    CursoDTO curso = getTableView().getItems().get(getIndex());
                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/ModalCrearCurso.fxml"));
                        loader.setControllerFactory(springContext::getBean);
                        Parent root = loader.load();

                        ModalCrearCursoController controller = loader.getController();
                        controller.preLoadData(curso); // Modo edicion

                        Stage stage = new Stage();
                        stage.initModality(Modality.APPLICATION_MODAL);
                        stage.setTitle("Editar Curso");
                        stage.setScene(new Scene(root));
                        stage.showAndWait();
                        cargarDatos(); // Recargar datos tras cerrar la ventana
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

                btnEliminar.setOnAction(event -> {
                    CursoDTO curso = getTableView().getItems().get(getIndex());
                    try {
                        cursoService.borrar(curso.getId());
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
                    btnEditar.setVisible(puedeEditarCursos);
                    btnEditar.setManaged(puedeEditarCursos);
                    btnEliminar.setVisible(puedeBorrarCursos);
                    btnEliminar.setManaged(puedeBorrarCursos);
                    setGraphic(pane);
                }
            }
        });

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        cbFiltro.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        cargarDatos();
    }

    private void exportarPdfIndividual(CursoDTO curso) {
        if (curso == null) return;
        Button anyButton = btnNuevoCurso != null ? btnNuevoCurso : btnVolver;
        ExportadorPdfHelper.exportar(anyButton, "curso_" + curso.getId(), 1, destino -> {
            try {
                pdfExportService.exportarCursoIndividual(destino, curso,
                        sesionUsuarioService.getDescripcionUsuarioActual());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    public void cargarDatos() {
        try {
            List<CursoDTO> lista = cursoService.listar();
            datosFuente = new ArrayList<>(lista);
            aplicarFiltros();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void aplicarFiltros() {
        if (datosFuente == null) return;

        String busqueda = txtBuscar.getText();
        String filtro = cbFiltro.getValue();

        List<CursoDTO> resultado = datosFuente.stream()
                .filter(c -> busqueda == null || busqueda.isBlank()
                        || c.getNombre().toLowerCase().contains(busqueda.toLowerCase()))
                .collect(Collectors.toList());

        if (filtro != null) {
            switch (filtro) {
                case "Recientes":
                    resultado.sort(Comparator.comparingLong(CursoDTO::getId).reversed());
                    break;
                case "Más caros":
                    resultado.sort(Comparator.comparingDouble(CursoDTO::getPrecio).reversed());
                    break;
                case "Más baratos":
                    resultado.sort(Comparator.comparingDouble(CursoDTO::getPrecio));
                    break;
                default:
                    break;
            }
        }

        datosTotales = FXCollections.observableArrayList(resultado);
        paginacion.setCurrentPageIndex(0);
        configurarPaginacion();
    }

    private void configurarPaginacion() {
        if (datosTotales.isEmpty()) {
            paginacion.setPageCount(1);
            lblMostrando.setText("Mostrando 0-0 de 0 cursos");
            tablaCursos.setItems(FXCollections.observableArrayList());
        } else {
            paginacion.setPageCount((int) Math.ceil((double) datosTotales.size() / FILAS_POR_PAGINA));
            paginacion.setPageFactory(this::crearPagina);
        }
    }

    private javafx.scene.Node crearPagina(int pageIndex) {
        int fromIndex = pageIndex * FILAS_POR_PAGINA;
        int toIndex = Math.min(fromIndex + FILAS_POR_PAGINA, datosTotales.size());

        tablaCursos.setItems(FXCollections.observableArrayList(datosTotales.subList(fromIndex, toIndex)));
        lblMostrando.setText("Mostrando " + (fromIndex + 1) + "-" + toIndex + " de " + datosTotales.size() + " cursos");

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
