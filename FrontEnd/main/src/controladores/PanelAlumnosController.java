package controladores;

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
import java.util.ResourceBundle;

public class PanelAlumnosController implements Initializable {

    private final int FILAS_POR_PAGINA = 5;
    private ObservableList<AlumnoMock> datosTotales;

    @FXML
    private Button btnNuevoAlumno;

    @FXML
    private Button btnVolver;

    @FXML
    private ComboBox<String> cbFiltro;

    @FXML
    private TableColumn<AlumnoMock, Void> colAcciones;

    @FXML
    private TableColumn<AlumnoMock, String> colCliente;

    @FXML
    private TableColumn<AlumnoMock, String> colCorreo;

    @FXML
    private TableColumn<AlumnoMock, String> colCursos;

    @FXML
    private TableColumn<AlumnoMock, String> colDni;

    @FXML
    private TableColumn<AlumnoMock, String> colId;

    @FXML
    private TableColumn<AlumnoMock, String> colNombre;

    @FXML
    private Label lblMostrando;

    @FXML
    private Pagination paginacion;

    @FXML
    private TableView<AlumnoMock> tablaAlumnos;

    @FXML
    private TextField txtBuscar;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Inicializar ComboBox
        cbFiltro.getItems().addAll("Todos", "Nuevos", "Con cursos completos", "Sin cursos");

        // Configurar botón Nuevo Alumno
        btnNuevoAlumno.setOnAction(event -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/ModalCrearAlumno.fxml"));
                Parent root = loader.load();
                Stage stage = new Stage();
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setTitle("Crear Nuevo Alumno");
                stage.setScene(new Scene(root));
                stage.showAndWait();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        // Configurar Columnas
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colDni.setCellValueFactory(new PropertyValueFactory<>("dni"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("cliente"));

        // Configurar Columna Cursos Completados con icono
        colCursos.setCellFactory(param -> new TableCell<AlumnoMock, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label lbl = new Label("(" + item + ") Ver ");
                    lbl.setStyle("-fx-font-size: 14px; -fx-text-fill: #333;");
                    Label icon = new Label("👁");
                    icon.setStyle("-fx-text-fill: #28547b; -fx-font-size: 16px; -fx-cursor: hand;");

                    HBox box = new HBox(2, lbl, icon);
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box);
                }
            }
        });
        colCursos.setCellValueFactory(new PropertyValueFactory<>("cursos"));

        // Configurar Columna de Acciones con Botones Editar/Eliminar
        colAcciones.setCellFactory(param -> new TableCell<AlumnoMock, Void>() {
            private final Button btnEditar = new Button("✎");
            private final Button btnEliminar = new Button("🗑");
            private final HBox pane = new HBox(15, btnEditar, btnEliminar);

            {
                btnEditar.setStyle(
                        "-fx-background-color: transparent; -fx-text-fill: #28547b; -fx-font-size: 16px; -fx-cursor: hand;");
                btnEliminar.setStyle(
                        "-fx-background-color: transparent; -fx-text-fill: #d9534f; -fx-font-size: 16px; -fx-cursor: hand;");
                pane.setAlignment(Pos.CENTER);

                btnEditar.setOnAction(event -> {
                    AlumnoMock alumno = getTableView().getItems().get(getIndex());
                    System.out.println("Editar alumno " + alumno.getId());
                });

                btnEliminar.setOnAction(event -> {
                    AlumnoMock alumno = getTableView().getItems().get(getIndex());
                    System.out.println("Eliminar alumno " + alumno.getId());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(pane);
                }
            }
        });

        // Cargar Datos Totales Mock
        datosTotales = FXCollections.observableArrayList(
                new AlumnoMock("401", "Juan Pérez García", "juan.perez@email.com", "12345678A", "Empresa XYZ", "3"),
                new AlumnoMock("402", "Ana López Fernández", "ana.lopez@email.com", "87654321B", "Individual", "1"),
                new AlumnoMock("403", "Pedro Sánchez Ruiz", "pedro.sanchez@email.com", "56781234C", "Colegio Sol", "5"),
                new AlumnoMock("404", "María García Martín", "maria.garcia@email.com", "23456789D", "Tech Solutions",
                        "0"),
                new AlumnoMock("405", "Carlos Jiménez", "carlos.j@email.com", "34567890E", "Individual", "2"),
                new AlumnoMock("406", "Lucía Gómez", "lucia.g@email.com", "45678901F", "StartUp", "4"),
                new AlumnoMock("407", "Mario Conde", "mario.c@email.com", "56789012G", "Individual", "1"),
                new AlumnoMock("408", "Elena Ruiz", "elena.r@email.com", "67890123H", "Empresa XYZ", "0"));

        configurarPaginacion();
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
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/PanelInicio.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btnVolver.getScene().getWindow();
            stage.setTitle("CursoTeca - Panel de Inicio");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Clase interna para los datos mockeados
    public static class AlumnoMock {
        private String id;
        private String nombre;
        private String correo;
        private String dni;
        private String cliente;
        private String cursos;

        public AlumnoMock(String id, String nombre, String correo, String dni, String cliente, String cursos) {
            this.id = id;
            this.nombre = nombre;
            this.correo = correo;
            this.dni = dni;
            this.cliente = cliente;
            this.cursos = cursos;
        }

        public String getId() {
            return id;
        }

        public String getNombre() {
            return nombre;
        }

        public String getCorreo() {
            return correo;
        }

        public String getDni() {
            return dni;
        }

        public String getCliente() {
            return cliente;
        }

        public String getCursos() {
            return cursos;
        }
    }
}
