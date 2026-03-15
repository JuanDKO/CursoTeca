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

public class PanelCursosController implements Initializable {

    private final int FILAS_POR_PAGINA = 5;
    private ObservableList<CursoMock> datosTotales;

    @FXML
    private Button btnNuevoCurso;

    @FXML
    private Button btnVolver;

    @FXML
    private ComboBox<String> cbFiltro;

    @FXML
    private TableColumn<CursoMock, Void> colAcciones;

    @FXML
    private TableColumn<CursoMock, String> colDuracion;

    @FXML
    private TableColumn<CursoMock, String> colId;

    @FXML
    private TableColumn<CursoMock, String> colNombre;

    @FXML
    private TableColumn<CursoMock, String> colPrecio;

    @FXML
    private TableColumn<CursoMock, String> colRequisitos;

    @FXML
    private Label lblMostrando;

    @FXML
    private Pagination paginacion;

    @FXML
    private TableView<CursoMock> tablaCursos;

    @FXML
    private TextField txtBuscar;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Inicializar ComboBox
        cbFiltro.getItems().addAll("Todos", "Recientes", "Más caros", "Más baratos");

        // Configurar botón Nuevo
        btnNuevoCurso.setOnAction(event -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/ModalCrearCurso.fxml"));
                Parent root = loader.load();
                Stage stage = new Stage();
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setTitle("Crear Nuevo Curso");
                stage.setScene(new Scene(root));
                stage.showAndWait();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        // Configurar Columnas
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colDuracion.setCellValueFactory(new PropertyValueFactory<>("duracion"));
        colRequisitos.setCellValueFactory(new PropertyValueFactory<>("requisitos"));

        // Configurar Columna de Acciones con Botones Editar/Eliminar
        colAcciones.setCellFactory(param -> new TableCell<CursoMock, Void>() {
            private final Button btnEditar = new Button("✎");
            private final Button btnEliminar = new Button("🗑");
            private final HBox pane = new HBox(10, btnEditar, btnEliminar);

            {
                btnEditar.setStyle(
                        "-fx-background-color: transparent; -fx-text-fill: #28547b; -fx-font-size: 16px; -fx-cursor: hand;");
                btnEliminar.setStyle(
                        "-fx-background-color: transparent; -fx-text-fill: #d9534f; -fx-font-size: 16px; -fx-cursor: hand;");
                pane.setAlignment(Pos.CENTER);

                btnEditar.setOnAction(event -> {
                    CursoMock curso = getTableView().getItems().get(getIndex());
                    System.out.println("Editar " + curso.getNombre());
                });

                btnEliminar.setOnAction(event -> {
                    CursoMock curso = getTableView().getItems().get(getIndex());
                    System.out.println("Eliminar " + curso.getNombre());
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
                new CursoMock("101", "Introducción a Python", "$150.00", "4 Semanas", "(ninguno)"),
                new CursoMock("102", "Desarrollo Web Avanzado", "$250.00", "6 Semanas", "101 (Intro Python)"),
                new CursoMock("103", "Machine Learning Basics", "$199.99", "5 Semanas",
                        "101 (Intro Python)\n102 (Desarrollo Web)"),
                new CursoMock("104", "Introducción a SQL", "$120.00", "3 Semanas", "(ninguno)"),
                new CursoMock("105", "Big Data Analytics", "$220.00", "5 Semanas", "104 (Intro SQL)"),
                new CursoMock("106", "Data Science Foundations", "$230.00", "4 Semanas", "101 (Intro Python)"),
                new CursoMock("107", "React & Redux Masterclass", "$200.00", "6 Semanas", "102 (Desarrollo Web)"),
                new CursoMock("108", "Ciberseguridad Básica", "$180.00", "4 Semanas", "(ninguno)"),
                new CursoMock("109", "Desarrollo de Apps Móviles", "$250.00", "8 Semanas", "101 (Intro Python)"),
                new CursoMock("110", "DevOps Fundamentals", "$210.00", "5 Semanas", "104 (Intro SQL)"),
                new CursoMock("111", "Cloud Computing con AWS", "$240.00", "6 Semanas", "110 (DevOps)"),
                new CursoMock("112", "Blockchain y Criptomonedas", "$300.00", "8 Semanas", "101 (Intro Python)"));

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
    public static class CursoMock {
        private String id;
        private String nombre;
        private String precio;
        private String duracion;
        private String requisitos;

        public CursoMock(String id, String nombre, String precio, String duracion, String requisitos) {
            this.id = id;
            this.nombre = nombre;
            this.precio = precio;
            this.duracion = duracion;
            this.requisitos = requisitos;
        }

        public String getId() {
            return id;
        }

        public String getNombre() {
            return nombre;
        }

        public String getPrecio() {
            return precio;
        }

        public String getDuracion() {
            return duracion;
        }

        public String getRequisitos() {
            return requisitos;
        }
    }
}
