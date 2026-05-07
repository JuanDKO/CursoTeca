package controladores;

import DTOs.Usuario.UsuarioDTO;
import clases.PermisoUsuario;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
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
import service.PdfExportService;
import service.SesionUsuarioService;
import service.UsuarioService;

import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

/**
 * Controlador de JavaFX para la gestión visual de Cuentas de Usuario ({@code PanelUsuarios.fxml}).
 * Permite visualizar los correos y permisos de cada usuario del sistema.
 * Dependiendo de los permisos del usuario activo, permite crear, editar y eliminar
 * otras cuentas de acceso a CursoTeca.
 */
@Component
public class PanelUsuariosController implements Initializable {

    @Autowired
    private ConfigurableApplicationContext springContext;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private SesionUsuarioService sesionUsuarioService;

    @Autowired
    private PdfExportService pdfExportService;

    private static final int FILAS_POR_PAGINA = 5;
    private List<UsuarioDTO> datosFuente;
    private ObservableList<UsuarioDTO> datosTotales;
    private boolean puedeCrearCuentas;
    private boolean puedeEditarCuentas;
    private boolean puedeBorrarCuentas;

    @FXML
    private Button btnNuevoUsuario;

    @FXML
    private Button btnVolver;

    @FXML
    private ComboBox<String> cbFiltro;

    @FXML
    private TableColumn<UsuarioDTO, Void> colAcciones;

    @FXML
    private TableColumn<UsuarioDTO, String> colCorreo;

    @FXML
    private TableColumn<UsuarioDTO, Long> colId;

    @FXML
    private TableColumn<UsuarioDTO, Object> colPermisos;

    @FXML
    private TableColumn<UsuarioDTO, String> colRol;

    @FXML
    private Label lblMostrando;

    @FXML
    private Label lblSesionActual;

    @FXML
    private Pagination paginacion;

    @FXML
    private TableView<UsuarioDTO> tablaUsuarios;

    @FXML
    private TextField txtBuscar;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (!sesionUsuarioService.tienePermiso(PermisoUsuario.VER_CUENTAS)) {
            Platform.runLater(this::volverInicioSinEvento);
            return;
        }

        actualizarPermisosPantalla();
        lblSesionActual.setText("Sesion actual: " + sesionUsuarioService.getDescripcionUsuarioActual());

        cbFiltro.getItems().addAll("Todos", "Solo lectura", "Con gestion", "Puede manejar cuentas", "Recientes");

        btnNuevoUsuario.setVisible(puedeCrearCuentas);
        btnNuevoUsuario.setManaged(puedeCrearCuentas);
        btnNuevoUsuario.setOnAction(event -> abrirModalCrear(null));

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correoElectronico"));
        colPermisos.setCellValueFactory(param -> new ReadOnlyObjectWrapper<>(param.getValue()));
        colRol.setCellValueFactory(param -> new ReadOnlyStringWrapper(obtenerPerfil(param.getValue())));

        colPermisos.setCellFactory(param -> new TableCell<UsuarioDTO, Object>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                UsuarioDTO usuario = (UsuarioDTO) item;
                java.util.Set<PermisoUsuario> permisos = usuario.getPermisos();
                java.util.List<String> modulos = PermisoUsuario.modulosConPermisos(permisos);

                if (modulos.isEmpty()) {
                    setText("Sin permisos");
                    setGraphic(null);
                    return;
                }

                setText(null);
                MenuButton btn = new MenuButton("Ver (" + modulos.size() + ")");
                btn.setStyle("-fx-background-color: #28547b; -fx-text-fill: white; -fx-text-base-color: white; -fx-mark-color: white; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 12px; -fx-font-weight: bold;");

                for (String modulo : modulos) {
                    Label lbl = new Label(modulo + ": " + String.join(", ", PermisoUsuario.accionesDeModulo(permisos, modulo)));
                    lbl.setStyle("-fx-padding: 4 10; -fx-font-size: 13px; -fx-text-fill: #333;");
                    btn.getItems().add(new CustomMenuItem(lbl, false));
                }

                setGraphic(btn);
            }
        });

        colAcciones.setCellFactory(param -> new TableCell<UsuarioDTO, Void>() {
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
                    UsuarioDTO usuario = getTableView().getItems().get(getIndex());
                    try {
                        usuarioService.borrar(usuario.getId());
                        refrescarContextoSesion();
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
                    btnEditar.setVisible(puedeEditarCuentas);
                    btnEditar.setManaged(puedeEditarCuentas);
                    btnEliminar.setVisible(puedeBorrarCuentas);
                    btnEliminar.setManaged(puedeBorrarCuentas);
                    setGraphic(pane);
                }
            }
        });

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cbFiltro.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        cargarDatos();
    }

    private void exportarPdfIndividual(UsuarioDTO usuario) {
        if (usuario == null) return;
        Button anyButton = btnNuevoUsuario != null ? btnNuevoUsuario : btnVolver;
        ExportadorPdfHelper.exportar(anyButton, "usuario_" + usuario.getId(), 1, destino -> {
            try {
                pdfExportService.exportarUsuarioIndividual(destino, usuario,
                        sesionUsuarioService.getDescripcionUsuarioActual());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    public void cargarDatos() {
        try {
            datosFuente = new ArrayList<>(usuarioService.listar());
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

        List<UsuarioDTO> resultado = datosFuente.stream()
                .filter(usuario -> coincideBusqueda(usuario, busqueda))
                .collect(Collectors.toList());

        if (filtro != null) {
            switch (filtro) {
                case "Solo lectura":
                    resultado = resultado.stream()
                            .filter(usuario -> !PermisoUsuario.tieneAlgunPermisoEdicion(usuario.getPermisos()))
                            .collect(Collectors.toList());
                    break;
                case "Con gestion":
                    resultado = resultado.stream()
                            .filter(usuario -> PermisoUsuario.tieneAlgunPermisoEdicion(usuario.getPermisos()))
                            .collect(Collectors.toList());
                    break;
                case "Puede manejar cuentas":
                    resultado = resultado.stream()
                            .filter(usuario -> PermisoUsuario.tiene(usuario.getPermisos(), PermisoUsuario.VER_CUENTAS))
                            .collect(Collectors.toList());
                    break;
                case "Recientes":
                    resultado.sort(Comparator.comparingLong(UsuarioDTO::getId).reversed());
                    break;
                default:
                    resultado.sort(Comparator.comparingLong(UsuarioDTO::getId));
                    break;
            }
        }

        datosTotales = FXCollections.observableArrayList(resultado);
        paginacion.setCurrentPageIndex(0);
        configurarPaginacion();
    }

    private boolean coincideBusqueda(UsuarioDTO usuario, String busqueda) {
        if (busqueda == null || busqueda.isBlank()) {
            return true;
        }

        return normalizar(usuario.getCorreoElectronico()).contains(busqueda)
                || String.valueOf(usuario.getId()).contains(busqueda)
                || normalizar(obtenerPerfil(usuario)).contains(busqueda)
                || normalizar(PermisoUsuario.resumen(usuario.getPermisos())).contains(busqueda);
    }

    private void configurarPaginacion() {
        if (datosTotales.isEmpty()) {
            paginacion.setPageCount(1);
            lblMostrando.setText("Mostrando 0-0 de 0 usuarios");
            tablaUsuarios.setItems(FXCollections.observableArrayList());
        } else {
            paginacion.setPageCount((int) Math.ceil((double) datosTotales.size() / FILAS_POR_PAGINA));
            paginacion.setPageFactory(this::crearPagina);
        }
    }

    private javafx.scene.Node crearPagina(int pageIndex) {
        int fromIndex = pageIndex * FILAS_POR_PAGINA;
        int toIndex = Math.min(fromIndex + FILAS_POR_PAGINA, datosTotales.size());

        tablaUsuarios.setItems(FXCollections.observableArrayList(datosTotales.subList(fromIndex, toIndex)));
        lblMostrando.setText("Mostrando " + (fromIndex + 1) + "-" + toIndex + " de " + datosTotales.size() + " usuarios");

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

    private void abrirModalCrear(UsuarioDTO usuario) {
        if (!puedeCrearCuentas && usuario == null) {
            return;
        }

        if (!puedeEditarCuentas && usuario != null) {
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/ModalCrearUsuario.fxml"));
            loader.setControllerFactory(springContext::getBean);
            Parent root = loader.load();

            if (usuario != null) {
                ModalCrearUsuarioController controller = loader.getController();
                controller.preLoadData(usuario);
            }

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(usuario == null ? "Crear Nuevo Usuario" : "Editar Usuario");
            stage.setScene(new Scene(root));
            stage.showAndWait();
            refrescarContextoSesion();
            cargarDatos();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void refrescarContextoSesion() {
        sesionUsuarioService.refrescarUsuarioActual();
        lblSesionActual.setText("Sesion actual: " + sesionUsuarioService.getDescripcionUsuarioActual());
        actualizarPermisosPantalla();
        btnNuevoUsuario.setVisible(puedeCrearCuentas);
        btnNuevoUsuario.setManaged(puedeCrearCuentas);

        if (!sesionUsuarioService.tienePermiso(PermisoUsuario.VER_CUENTAS)) {
            volverInicioSinEvento();
        }
    }

    private String obtenerPerfil(UsuarioDTO usuario) {
        java.util.Set<PermisoUsuario> permisos = usuario.getPermisos();
        if (PermisoUsuario.tiene(permisos, PermisoUsuario.CREAR_CUENTAS)
                && PermisoUsuario.tiene(permisos, PermisoUsuario.EDITAR_CUENTAS)
                && PermisoUsuario.tiene(permisos, PermisoUsuario.BORRAR_CUENTAS)) {
            return "Administrador";
        }
        if (!PermisoUsuario.tieneAlgunPermisoEdicion(permisos)) {
            return "Solo lectura";
        }
        return "Personalizado";
    }

    private void actualizarPermisosPantalla() {
        puedeCrearCuentas = sesionUsuarioService.tienePermiso(PermisoUsuario.CREAR_CUENTAS);
        puedeEditarCuentas = sesionUsuarioService.tienePermiso(PermisoUsuario.EDITAR_CUENTAS);
        puedeBorrarCuentas = sesionUsuarioService.tienePermiso(PermisoUsuario.BORRAR_CUENTAS);
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.toLowerCase();
    }
}
