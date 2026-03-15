package controladores;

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
import javafx.scene.input.MouseEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import java.io.IOException;

import java.net.URL;
import java.util.ResourceBundle;

public class PanelInicioController implements Initializable {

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

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Inicializar Gráfico de Cursos
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("UDV", 15));
        series.getData().add(new XYChart.Data<>("FEB", 23));
        series.getData().add(new XYChart.Data<>("MAR", 43));
        series.getData().add(new XYChart.Data<>("ABR", 31));
        series.getData().add(new XYChart.Data<>("MAY", 27));
        cursosChart.getData().add(series);

        // Inicializar Lista de Profesores
        ObservableList<String> profes = FXCollections.observableArrayList(
                "Name Names",
                "Names Simmonson",
                "Nama Jromes",
                "Nanas Iivenos",
                "Jama Parreta");
        profesoresList.setItems(profes);

        profesoresList.setCellFactory(param -> new ListCell<String>() {
            private ImageView imageView = new ImageView();
            private HBox hbox = new HBox(10);
            private Label label = new Label();

            {
                hbox.getChildren().addAll(imageView, label);
                try {
                    // Cargar imagen de recurso. Se usa el icono de profesores como placeholder
                    URL imageUrl = getClass().getResource("/imagenes/Profesores-Icono.png");
                    if (imageUrl != null) {
                        Image icon = new Image(imageUrl.toExternalForm());
                        imageView.setImage(icon);
                        imageView.setFitHeight(20);
                        imageView.setFitWidth(20);
                    }
                } catch (Exception e) {
                    // Ignorar si no carga la imagen
                }
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    label.setText(item);
                    label.setStyle("-fx-font-weight: bold; -fx-text-fill: #333333;");
                    setGraphic(hbox);
                }
            }
        });

        // Inicializar Gráfico de Alumnos
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
                new PieChart.Data("Pide", 35),
                new PieChart.Data("Prado", 25),
                new PieChart.Data("Familias", 20),
                new PieChart.Data("Total", 20));
        alumnosChart.setData(pieChartData);

        // Inicializar Tabla de Clases (Agenda)
        colHora.setCellValueFactory(new PropertyValueFactory<>("hora"));
        colAgenda.setCellValueFactory(new PropertyValueFactory<>("agenda"));

        ObservableList<ClaseMin> agenda = FXCollections.observableArrayList(
                new ClaseMin("18:00", "Marcor 6\n10:00"),
                new ClaseMin("18:00", "Miercoles 19\n18:00"),
                new ClaseMin("12:00", "Marcor 2\n15:00"));
        clasesTable.setItems(agenda);

        // Sincronizar cantidades con la pseudo-base de datos
        lblTotalCursos.setText("TOTAL CURSOS: 12");
        lblTotalProfesores.setText("PROFESORES ACTIVOS: 7");
        lblTotalAlumnos.setText("ALUMNOS INSCRITOS: 8");
        lblTotalClases.setText("CLASES TOTALES: 8");
    }

    @FXML
    void irACursos(MouseEvent event) {
        cambiarEscena(event, "/vistas/PanelCursos.fxml", "Gestión de Cursos");
    }

    @FXML
    void irAProfesores(MouseEvent event) {
        cambiarEscena(event, "/vistas/PanelProfesores.fxml", "Gestión de Profesores");
    }

    @FXML
    void irAAlumnos(MouseEvent event) {
        cambiarEscena(event, "/vistas/PanelAlumnos.fxml", "Gestión de Alumnos");
    }

    @FXML
    void irAClases(MouseEvent event) {
        cambiarEscena(event, "/vistas/PanelClases.fxml", "Gestión de Clases");
    }

    private void cambiarEscena(MouseEvent event, String fxmlPath, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle(titulo);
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
