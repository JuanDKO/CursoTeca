package controladores;
import clases.PermisoUsuario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.input.MouseEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.fxml.FXMLLoader;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ConfigurableApplicationContext;
import service.CursoService;
import service.ProfesorService;
import service.AlumnoService;
import service.ClaseService;
import service.SesionUsuarioService;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador de JavaFX para la pantalla principal (Dashboard / PanelInicio).
 * Gestiona la navegación hacia el resto de paneles (Alumnos, Clases, Cursos, etc.)
 * aplicando restricciones de acceso según los {@link clases.PermisoUsuario} del
 * usuario logueado. También maneja la lógica de cerrar sesión.
 */
// @Component convierte a este controlador en un "Bean" gestionado por Spring Boot.
// Al estar gestionado, podemos usar @Autowired para que Spring le inyecte los servicios que necesite de forma automática.
@Component
public class PanelInicioController implements Initializable {

    // Inyectamos el propio contexto de la aplicación, lo usaremos luego al cambiar de escena 
    // para que la nueva pantalla también esté conectada a Spring
    @Autowired
    private ConfigurableApplicationContext springContext;

    // Servicios de base de datos inyectados para poder usarlos en la UI sin instanciarlos manualmente
    @Autowired
    private CursoService cursoService;

    @Autowired
    private ProfesorService profesorService;

    @Autowired
    private AlumnoService alumnoService;

    @Autowired
    private ClaseService claseService;

    @Autowired
    private SesionUsuarioService sesionUsuarioService;

    @FXML
    private BarChart<String, Number> cursosChart;

    @FXML
    private ListView<String> profesoresList;

    @FXML
    private PieChart alumnosChart;

    @FXML
    private TableView<ClaseMin> clasesTable;

    @FXML
    private TableColumn<ClaseMin, String> colHora;

    @FXML
    private TableColumn<ClaseMin, String> colAgenda;

    @FXML
    private Label lblTotalCursos;

    @FXML
    private Label lblTotalProfesores;

    @FXML
    private Label lblTotalAlumnos;

    @FXML
    private Label lblTotalClases;

    @FXML
    private Label lblSesionActual;

    @FXML
    private VBox itemAlumnos;

    @FXML
    private VBox itemClases;

    @FXML
    private VBox itemClientes;

    @FXML
    private VBox itemCursos;

    @FXML
    private VBox itemProfesores;

    @FXML
    private VBox itemUsuarios;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (!sesionUsuarioService.haySesionActiva()) {
            javafx.application.Platform.runLater(this::irALogin);
            return;
        }
        actualizarAccesos();
    }

    @FXML
    void irACursos(MouseEvent event) {
        if (!sesionUsuarioService.tienePermiso(PermisoUsuario.VER_CURSOS)) {
            return;
        }
        cambiarEscena(event, "/vistas/PanelCursos.fxml", "Gestión de Cursos");
    }

    @FXML
    void irAProfesores(MouseEvent event) {
        if (!sesionUsuarioService.tienePermiso(PermisoUsuario.VER_PROFESORES)) {
            return;
        }
        cambiarEscena(event, "/vistas/PanelProfesores.fxml", "Gestión de Profesores");
    }

    @FXML
    void irAAlumnos(MouseEvent event) {
        if (!sesionUsuarioService.tienePermiso(PermisoUsuario.VER_ALUMNOS)) {
            return;
        }
        cambiarEscena(event, "/vistas/PanelAlumnos.fxml", "Gestión de Alumnos");
    }

    @FXML
    void irAClientes(MouseEvent event) {
        if (!sesionUsuarioService.tienePermiso(PermisoUsuario.VER_CLIENTES)) {
            return;
        }
        cambiarEscena(event, "/vistas/PanelClientes.fxml", "Gestión de Clientes");
    }

    @FXML
    void irAUsuarios(MouseEvent event) {
        if (!sesionUsuarioService.tienePermiso(PermisoUsuario.VER_CUENTAS)) {
            return;
        }
        cambiarEscena(event, "/vistas/PanelUsuarios.fxml", "Manejo de Cuentas");
    }

    @FXML
    void irAClases(MouseEvent event) {
        if (!sesionUsuarioService.tienePermiso(PermisoUsuario.VER_CLASES)) {
            return;
        }
        cambiarEscena(event, "/vistas/PanelClases.fxml", "Gestión de Clases");
    }

    @FXML
    void salirAplicacion(MouseEvent event) {
        try {
            Stage ownerStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            ModalSalirController.AccionSalir accion = abrirModalSalir(ownerStage);
            if (accion == null || accion == ModalSalirController.AccionSalir.CANCELAR) {
                return;
            }

            if (accion == ModalSalirController.AccionSalir.VOLVER_ESCRITORIO) {
                ownerStage.close();
                return;
            }

            sesionUsuarioService.cerrarSesion();
            irALogin();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cambiarEscena(MouseEvent event, String fxmlPath, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            // Al cambiar de escena, debemos asegurarnos de pasar el 'ControllerFactory' del contexto de Spring.
            // Si olvidamos esta línea, la ventana a la que vayamos no podrá inyectar (@Autowired) la base de datos y petará
            loader.setControllerFactory(springContext::getBean);
            
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle(titulo);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void actualizarAccesos() {
        if (lblSesionActual != null) {
            lblSesionActual.setText("Sesion actual: " + sesionUsuarioService.getDescripcionUsuarioActual());
        }

        aplicarVisibilidad(itemCursos, PermisoUsuario.VER_CURSOS);
        aplicarVisibilidad(itemProfesores, PermisoUsuario.VER_PROFESORES);
        aplicarVisibilidad(itemAlumnos, PermisoUsuario.VER_ALUMNOS);
        aplicarVisibilidad(itemClases, PermisoUsuario.VER_CLASES);
        aplicarVisibilidad(itemClientes, PermisoUsuario.VER_CLIENTES);
        aplicarVisibilidad(itemUsuarios, PermisoUsuario.VER_CUENTAS);
    }

    private void aplicarVisibilidad(VBox item, PermisoUsuario permiso) {
        if (item == null) {
            return;
        }

        boolean habilitado = sesionUsuarioService.tienePermiso(permiso);
        item.setVisible(true);
        item.setManaged(true);
        item.setDisable(!habilitado);
        item.setOpacity(habilitado ? 1.0 : 0.38);
        item.setStyle(habilitado ? "-fx-cursor: hand;" : "-fx-cursor: default;");
    }

    private ModalSalirController.AccionSalir abrirModalSalir(Stage ownerStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/ModalSalir.fxml"));
        loader.setControllerFactory(springContext::getBean);
        Parent root = loader.load();

        ModalSalirController controller = loader.getController();

        Stage stage = new Stage();
        stage.initOwner(ownerStage);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setResizable(false);
        stage.setTitle("Salir");
        stage.setScene(new Scene(root));
        stage.showAndWait();

        return controller.getAccionSeleccionada();
    }

    private void irALogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/Login.fxml"));
            loader.setControllerFactory(springContext::getBean);
            Parent root = loader.load();

            Stage stage = (Stage) lblSesionActual.getScene().getWindow();
            stage.setTitle("CursoTeca - Inicio de Sesión");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static class ClaseMin {
        private String hora;
        private String agenda;

        public ClaseMin(String hora, String agenda) {
            this.hora = hora;
            this.agenda = agenda;
        }

        public String getHora() {
            return hora;
        }

        public String getAgenda() {
            return agenda;
        }
    }
}
