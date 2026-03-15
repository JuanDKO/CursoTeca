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

public class PanelProfesoresController implements Initializable {

    private final int FILAS_POR_PAGINA = 5;
    private ObservableList<ProfesorMock> datosTotales;

    @FXML
    private Button btnNuevoProfesor;

    @FXML
    private Button btnVolver;

    @FXML
    private ComboBox<String> cbFiltro;

    @FXML
    private TableColumn<ProfesorMock, Void> colAcciones;

    @FXML
    private TableColumn<ProfesorMock, String> colCorreo;

    @FXML
    private TableColumn<ProfesorMock, String> colCursos;

    @FXML
    private TableColumn<ProfesorMock, String> colDni;

    @FXML
    private TableColumn<ProfesorMock, String> colId;

    @FXML
    private TableColumn<ProfesorMock, String> colNombre;

    @FXML
    private Label lblMostrando;

    @FXML
    private Pagination paginacion;

    @FXML
    private TableView<ProfesorMock> tablaProfesores;

    @FXML
    private TextField txtBuscar;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Inicializar ComboBox
        cbFiltro.getItems().addAll("Todos", "Activos", "Inactivos");

        // Configurar botón Nuevo Profesor
        btnNuevoProfesor.setOnAction(event -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/ModalCrearProfesor.fxml"));
                Parent root = loader.load();
                Stage stage = new Stage();
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setTitle("Crear Nuevo Profesor");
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

        // Configurar Columna Cursos Cualificados con icono
        colCursos.setCellFactory(param -> new TableCell<ProfesorMock, String>() {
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
        colAcciones.setCellFactory(param -> new TableCell<ProfesorMock, Void>() {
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
                    ProfesorMock prof = getTableView().getItems().get(getIndex());
                    System.out.println("Editar profesor " + prof.getId());
                });

                btnEliminar.setOnAction(event -> {
                    ProfesorMock prof = getTableView().getItems().get(getIndex());
                    System.out.println("Eliminar profesor " + prof.getId());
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
                new ProfesorMock("301", "Juan Pérez García", "juan.perez@eduquest.es", "12345678A", "4"),
                new ProfesorMock("302", "Ana López Fernández", "ana.lopez@eduquest.es", "87654321B", "2"),
                new ProfesorMock("303", "Carlos Rodríguez Ruiz", "carlos.rodriguez@eduquest.es", "13579246C", "5"),
                new ProfesorMock("304", "Elena Martínez Sánchez", "elena.martinez@eduquest.es", "24680135D", "3"),
                new ProfesorMock("305", "Luis García Martín", "luis.garcia@eduquest.es", "98765432E", "4"),
                new ProfesorMock("306", "Sofía Robles", "sofia.r@eduquest.es", "45678901F", "2"),
                new ProfesorMock("307", "Andrés Iniesta", "andres.i@eduquest.es", "56789012G", "1"));

        configurarPaginacion();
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
    public static class ProfesorMock {
        private String id;
        private String nombre;
        private String correo;
        private String dni;
        private String cursos;

        public ProfesorMock(String id, String nombre, String correo, String dni, String cursos) {
            this.id = id;
            this.nombre = nombre;
            this.correo = correo;
            this.dni = dni;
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

        public String getCursos() {
            return cursos;
        }
    }
}
