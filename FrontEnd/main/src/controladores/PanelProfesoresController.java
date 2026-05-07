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

import service.PdfExportService;
import service.ProfesorService;
import service.SesionUsuarioService;
import DTOs.Profesor.ProfesorDTO;
import DTOs.Curso.CursoDTO;

/**
 * Controlador de JavaFX para la gestión visual de Profesores ({@code PanelProfesores.fxml}).
 * Muestra la información de los profesores incluyendo los cursos que pueden enseñar
 * y las clases que tienen activas actualmente. Integra la creación, modificación,
 * borrado y exportación a PDF.
 */
@Component
public class PanelProfesoresController implements Initializable {

    @Autowired
    private ConfigurableApplicationContext springContext;

    @Autowired
    private ProfesorService profesorService;

    @Autowired
    private SesionUsuarioService sesionUsuarioService;

    @Autowired
    private PdfExportService pdfExportService;

    private final int FILAS_POR_PAGINA = 5;
    private ObservableList<ProfesorDTO> datosTotales;
    private boolean puedeCrearProfesores;
    private boolean puedeEditarProfesores;
    private boolean puedeBorrarProfesores;

    @FXML
    private Button btnNuevoProfesor;

    @FXML
    private Button btnVolver;

    @FXML
    private ComboBox<String> cbFiltro;

    @FXML
    private TableColumn<ProfesorDTO, Void> colAcciones;

    @FXML
    private TableColumn<ProfesorDTO, String> colCorreo;

    @FXML
    private TableColumn<ProfesorDTO, Object> colCursos;

    @FXML
    private TableColumn<ProfesorDTO, Object> colClases;

    @FXML
    private TableColumn<ProfesorDTO, String> colDni;

    @FXML
    private TableColumn<ProfesorDTO, Long> colId;

    @FXML
    private TableColumn<ProfesorDTO, String> colNombre;

    @FXML
    private Label lblMostrando;

    @FXML
    private Pagination paginacion;

    @FXML
    private TableView<ProfesorDTO> tablaProfesores;

    @FXML
    private TextField txtBuscar;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (!sesionUsuarioService.tienePermiso(PermisoUsuario.VER_PROFESORES)) {
            Platform.runLater(this::volverInicioSinEvento);
            return;
        }

        puedeCrearProfesores = sesionUsuarioService.tienePermiso(PermisoUsuario.CREAR_PROFESORES);
        puedeEditarProfesores = sesionUsuarioService.tienePermiso(PermisoUsuario.EDITAR_PROFESORES);
        puedeBorrarProfesores = sesionUsuarioService.tienePermiso(PermisoUsuario.BORRAR_PROFESORES);
        cbFiltro.getItems().addAll("Todos", "Activos", "Inactivos");

        btnNuevoProfesor.setVisible(puedeCrearProfesores);
        btnNuevoProfesor.setManaged(puedeCrearProfesores);

        btnNuevoProfesor.setOnAction(event -> {
            if (!puedeCrearProfesores) {
                return;
            }
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/ModalCrearProfesor.fxml"));
                loader.setControllerFactory(springContext::getBean);
                Parent root = loader.load();
                Stage stage = new Stage();
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setTitle("Crear Nuevo Profesor");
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
        colCursos.setCellValueFactory(new PropertyValueFactory<>("cursosEnseñables"));

        colCursos.setCellFactory(param -> new TableCell<ProfesorDTO, Object>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    List<CursoDTO> cursos = (List<CursoDTO>) item;
                    if (cursos.isEmpty()) {
                        setText("-");
                        setGraphic(null);
                    } else {
                        setText(null);
                        MenuButton btn = new MenuButton("Ver (" + cursos.size() + ")");
                        btn.setStyle("-fx-background-color: #28547b; -fx-text-fill: white; -fx-text-base-color: white; -fx-mark-color: white; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 12px; -fx-font-weight: bold;");
                        for (CursoDTO c : cursos) {
                            Label lbl = new Label(c.getNombre());
                            lbl.setStyle("-fx-padding: 4 10; -fx-font-size: 13px; -fx-text-fill: #333;");
                            CustomMenuItem mi = new CustomMenuItem(lbl, false);
                            btn.getItems().add(mi);
                        }
                        setGraphic(btn);
                    }
                }
            }
        });

        colClases.setCellValueFactory(new PropertyValueFactory<>("clasesActuales"));

        colClases.setCellFactory(param -> new TableCell<ProfesorDTO, Object>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    List<String> clases = (List<String>) item;
                    if (clases.isEmpty()) {
                        setText("Sin clases");
                        setGraphic(null);
                        setStyle("-fx-text-fill: #999;");
                    } else {
                        setText(null);
                        setStyle("");
                        MenuButton btn = new MenuButton("Ver (" + clases.size() + ")");
                        btn.setStyle("-fx-background-color: #5cb85c; -fx-text-fill: white; -fx-text-base-color: white; -fx-mark-color: white; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 12px; -fx-font-weight: bold;");
                        for (String nombre : clases) {
                            Label lbl = new Label(nombre);
                            lbl.setStyle("-fx-padding: 4 10; -fx-font-size: 13px; -fx-text-fill: #333;");
                            CustomMenuItem mi = new CustomMenuItem(lbl, false);
                            btn.getItems().add(mi);
                        }
                        setGraphic(btn);
                    }
                }
            }
        });

        colAcciones.setCellFactory(param -> new TableCell<ProfesorDTO, Void>() {
            private final Button btnEditar = new Button("✎");
            private final Button btnEliminar = new Button("🗑");
            private final Button btnImprimir = new Button("🖨");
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
                    ProfesorDTO p = getTableView().getItems().get(getIndex());
                    exportarPdfIndividual(p);
                });

                btnEditar.setOnAction(event -> {
                    ProfesorDTO prof = getTableView().getItems().get(getIndex());
                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/ModalCrearProfesor.fxml"));
                        loader.setControllerFactory(springContext::getBean);
                        Parent root = loader.load();

                        ModalCrearProfesorController controller = loader.getController();
                        controller.preLoadData(prof);

                        Stage stage = new Stage();
                        stage.initModality(Modality.APPLICATION_MODAL);
                        stage.setTitle("Editar Profesor");
                        stage.setScene(new Scene(root));
                        stage.showAndWait();
                        cargarDatos();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

                btnEliminar.setOnAction(event -> {
                    ProfesorDTO prof = getTableView().getItems().get(getIndex());
                    try {
                        profesorService.borrar(prof.getId());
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
                    btnEditar.setVisible(puedeEditarProfesores);
                    btnEditar.setManaged(puedeEditarProfesores);
                    btnEliminar.setVisible(puedeBorrarProfesores);
                    btnEliminar.setManaged(puedeBorrarProfesores);
                    setGraphic(pane);
                }
            }
        });

        cargarDatos();
    }

    private void exportarPdfIndividual(ProfesorDTO profesor) {
        if (profesor == null) return;
        Button anyButton = btnNuevoProfesor != null ? btnNuevoProfesor : btnVolver;
        ExportadorPdfHelper.exportar(anyButton, "profesor_" + profesor.getId(), 1, destino -> {
            try {
                pdfExportService.exportarProfesorIndividual(destino, profesor,
                        sesionUsuarioService.getDescripcionUsuarioActual());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    public void cargarDatos() {
        try {
            List<ProfesorDTO> lista = profesorService.listar();
            datosTotales = FXCollections.observableArrayList(lista);
            configurarPaginacion();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void configurarPaginacion() {
        if (datosTotales.isEmpty()) {
            paginacion.setPageCount(1);
            lblMostrando.setText("Mostrando 0-0 de 0 profesores");
            tablaProfesores.setItems(FXCollections.observableArrayList());
        } else {
            paginacion.setPageCount((int) Math.ceil((double) datosTotales.size() / FILAS_POR_PAGINA));
            paginacion.setPageFactory(this::crearPagina);
        }
    }

    private javafx.scene.Node crearPagina(int pageIndex) {
        int fromIndex = pageIndex * FILAS_POR_PAGINA;
        int toIndex = Math.min(fromIndex + FILAS_POR_PAGINA, datosTotales.size());

        tablaProfesores.setItems(FXCollections.observableArrayList(datosTotales.subList(fromIndex, toIndex)));
        lblMostrando
                .setText("Mostrando " + (fromIndex + 1) + "-" + toIndex + " de " + datosTotales.size() + " profesores");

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
