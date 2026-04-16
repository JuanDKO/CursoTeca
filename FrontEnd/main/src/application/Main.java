package application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

public class Main extends Application {

    // Variable que guardará el Contexto de Spring (el "cerebro" que gestiona todas
    // las dependencias e inyecciones)
    private ConfigurableApplicationContext springContext;

    @Override
    public void init() throws Exception {
        // --- EXPLICACIÓN DETALLADA DEL INIT() ---
        // 1. ¿Cuándo se ejecuta?
        // JavaFX tiene un ciclo de vida propio: primero llama a init() (inicialización), 
        // luego a start() (dibuja la UI) y al final a stop() (cierre).
        // init() se ejecuta en el hilo "JavaFX-Launcher-Thread", lo que significa que
        // mientras Spring Boot está arrancando e intentando conectar a la base de datos, 
        // la aplicación no se "congela", sigue cargando libremente sin afectar a la ventana (que aún no existe).
        
        // 2. ¿Qué hace SpringApplication.run?
        // Esta línea es el equivalente a darle al botón de arrancar tu Backend.
        // Levanta el servidor incrustado (Tomcat), conecta a PostgreSQL mediante Hibernate, 
        // y escanea y guarda en memoria todos tus @Component (Controladores) y @Service.
        
        // 3. ¿Por qué le pasamos getParameters()?
        // Si arrancas tu app JavaFX pasándole argumentos por consola (ej: --server.port=8080), 
        // getParameters().getRaw() se encarga de cogérselos a JavaFX y pasárselos a Spring Boot 
        // para que también haga caso de esos ajustes.
        springContext = SpringApplication.run(App.class, getParameters().getRaw().toArray(new String[0]));
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            // Cargar la vista inicial de login
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/Login.fxml"));

            // LA LÍNEA MÁS IMPORTANTE: Le decimos a JavaFX que no intente crear los
            // Controladores (como PanelInicioController) él mismo.
            // En su lugar, le pedimos a Spring (springContext) que nos dé el Controlador ya
            // creado.
            // Esto permite que el Controlador pueda recibir inyecciones (@Autowired) de
            // base de datos.
            loader.setControllerFactory(springContext::getBean);

            Parent root = loader.load();

            // Configurar la escena
            Scene scene = new Scene(root);

            // Configurar la ventana (Stage)
            primaryStage.setTitle("CursoTeca - Inicio de Sesión");
            primaryStage.setScene(scene);
            primaryStage.setResizable(true); // Permitir redimensionar si es necesario

            // Mostrar la ventana
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void stop() throws Exception {
        // stop() se ejecuta cuando el usuario cierra la ventana de la aplicación.
        // Aquí apagamos el contexto de Spring de forma segura para no dejar conexiones
        // abiertas a la base de datos.
        if (springContext != null) {
            springContext.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
