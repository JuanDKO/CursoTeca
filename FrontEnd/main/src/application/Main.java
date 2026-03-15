package application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Cargar la vista principal PanelInicio.fxml
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/PanelInicio.fxml"));
            Parent root = loader.load();

            // Configurar la escena
            Scene scene = new Scene(root);

            // Configurar la ventana (Stage)
            primaryStage.setTitle("CursoTeca - Panel de Inicio");
            primaryStage.setScene(scene);
            primaryStage.setResizable(true); // Permitir redimensionar si es necesario

            // Mostrar la ventana
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
