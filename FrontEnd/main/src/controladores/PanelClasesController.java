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

public class PanelClasesController implements Initializable {

    private final int FILAS_POR_PAGINA = 5;
    private ObservableList<ClaseMock> datosTotales;

    @FXML
    private Button btnNuevaClase;

    @FXML
    private Button btnVolver;

    @FXML
    private ComboBox<String> cbFiltro;

    @FXML
    private TableColumn<ClaseMock, Void> colAcciones;

    @FXML
    private TableColumn<ClaseMock, String> colAlumnos;

    @FXML
    private TableColumn<ClaseMock, String> colCurso;

    @FXML
    private TableColumn<ClaseMock, String> colEstado;

    @FXML
    private TableColumn<ClaseMock, String> colId;

    @FXML
    private TableColumn<ClaseMock, String> colProfesor;

    @FXML
    private Label lblMostrando;

    @FXML
    private Pagination paginacion;

    @FXML
    private TableView<ClaseMock> tablaClases;

    @FXML
    private TextField txtBuscar;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Inicializar ComboBox
        cbFiltro.getItems().addAll("Todas", "Activas", "Finalizadas");

        // Configurar botón Nueva Clase
        btnNuevaClase.setOnAction(event -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/ModalCrearClase.fxml"));
                Parent root = loader.load();
                Stage stage = new Stage();
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setTitle("Crear Nueva Clase");
                stage.setScene(new Scene(root));
                stage.showAndWait();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        // Configurar Columnas
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCurso.setCellValueFactory(new PropertyValueFactory<>("curso"));
        colProfesor.setCellValueFactory(new PropertyValueFactory<>("profesor"));

        // Configurar Columna Alumnos con icono
        colAlumnos.setCellFactory(param -> new TableCell<ClaseMock, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label lbl = new Label("👥 " + item);
                    lbl.setAlignment(Pos.CENTER);
                    lbl.setStyle("-fx-font-size: 14px; -fx-text-fill: #333;");
                    setGraphic(lbl);
                }
            }
        });
        colAlumnos.setCellValueFactory(new PropertyValueFactory<>("alumnos"));

        // Configurar Columna Estado con iconos de color
        colEstado.setCellFactory(param -> new TableCell<ClaseMock, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label lbl = new Label(item);
                    if ("Activa".equals(item)) {
                        lbl.setStyle("-fx-font-size: 14px; -fx-text-fill: #333;");
                        Label icon = new Label("●");
                        icon.setStyle("-fx-text-fill: #5cb85c; -fx-font-size: 16px;");
                        HBox box = new HBox(5, icon, lbl);
                        box.setAlignment(Pos.CENTER);
                        setGraphic(box);
                    } else if ("Finalizada".equals(item)) {
                        lbl.setStyle("-fx-font-size: 14px; -fx-text-fill: #333;");
                        Label icon = new Label("✔");
                        icon.setStyle("-fx-text-fill: #999999; -fx-font-size: 14px;");
                        // Simulating a circle background for the checkmark
                        HBox iconBox = new HBox(icon);
                        iconBox.setAlignment(Pos.CENTER);
                        iconBox.setStyle(
                                "-fx-background-color: #dcdcdc; -fx-background-radius: 10px; -fx-min-width: 18px; -fx-min-height: 18px; -fx-max-width: 18px; -fx-max-height: 18px;");
                        HBox box = new HBox(5, iconBox, lbl);
                        box.setAlignment(Pos.CENTER);
                        setGraphic(box);
                    } else {
                        setGraphic(new Label(item));
                    }
                }
            }
        });
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        // Configurar Columna de Acciones con Botones Editar/Eliminar/Alumnos
        colAcciones.setCellFactory(param -> new TableCell<ClaseMock, Void>() {
            private final Button btnEditar = new Button("✎");
            private final Button btnEliminar = new Button("🗑");
            private final Button btnAlumnos = new Button("👥");
            private final HBox pane = new HBox(15, btnEditar, btnEliminar, btnAlumnos);

            {
                btnEditar.setStyle(
                        "-fx-background-color: transparent; -fx-text-fill: #28547b; -fx-font-size: 16px; -fx-cursor: hand;");
                btnEliminar.setStyle(
                        "-fx-background-color: transparent; -fx-text-fill: #d9534f; -fx-font-size: 16px; -fx-cursor: hand;");
                btnAlumnos.setStyle(
                        "-fx-background-color: transparent; -fx-text-fill: #28547b; -fx-font-size: 16px; -fx-cursor: hand;");
                pane.setAlignment(Pos.CENTER);

                btnEditar.setOnAction(event -> {
                    ClaseMock clase = getTableView().getItems().get(getIndex());
                    System.out.println("Editar clase " + clase.getId());
                });

                btnEliminar.setOnAction(event -> {
                    ClaseMock clase = getTableView().getItems().get(getIndex());
                    System.out.println("Eliminar clase " + clase.getId());
                });

                btnAlumnos.setOnAction(event -> {
                    ClaseMock clase = getTableView().getItems().get(getIndex());
                    System.out.println("Gestionar alumnos clase " + clase.getId());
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
                new ClaseMock("201", "Introducción a Python", "Prof. Ana García", "25", "Activa"),
                new ClaseMock("202", "Desarrollo Web Avanzado", "Prof. Carlos Pérez", "18", "Finalizada"),
                new ClaseMock("203", "Machine Learning Basics", "Prof. Luis Gómez", "30", "Activa"),
                new ClaseMock("204", "Introducción a SQL", "Prof. Elena Ruiz", "22", "Activa"),
                new ClaseMock("205", "Big Data Analytics", "Prof. Javier Sanz", "15", "Finalizada"),
                new ClaseMock("206", "React para Principiantes", "Prof. Juan Pérez", "20", "Activa"),
                new ClaseMock("207", "Spring Boot Microservicios", "Prof. Ana López", "12", "Activa"),
                new ClaseMock("208", "Kotlin Android", "Prof. Diego Gómez", "10", "Finalizada"));

        configurarPaginacion();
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
    public static class ClaseMock {
        private String id;
        private String curso;
        private String profesor;
        private String alumnos;
        private String estado;

        public ClaseMock(String id, String curso, String profesor, String alumnos, String estado) {
            this.id = id;
            this.curso = curso;
            this.profesor = profesor;
            this.alumnos = alumnos;
            this.estado = estado;
        }

        public String getId() {
            return id;
        }

        public String getCurso() {
            return curso;
        }

        public String getProfesor() {
            return profesor;
        }

        public String getAlumnos() {
            return alumnos;
        }

        public String getEstado() {
            return estado;
        }
    }
}
