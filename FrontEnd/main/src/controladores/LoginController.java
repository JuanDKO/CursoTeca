package controladores;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.concurrent.Task;
import javafx.application.Platform;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Cursor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;
import service.SesionUsuarioService;
import service.SesionUsuarioService.ResultadoLogin;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador de JavaFX para la pantalla de Login ({@code Login.fxml}).
 * Gestiona la captura de credenciales, invoca el servicio de sesión en un hilo
 * secundario (Task) para evitar bloqueos en la interfaz y abre el modal de
 * verificación en dos pasos (2FA) cuando es necesario.
 */
@Component
public class LoginController implements Initializable {

    @Autowired
    private ConfigurableApplicationContext springContext;

    @Autowired
    private SesionUsuarioService sesionUsuarioService;

    @FXML
    private Label lblError;

    @FXML
    private PasswordField txtContrasena;

    @FXML
    private TextField txtCorreo;

    @FXML
    private Button btnIniciarSesion;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        sesionUsuarioService.cerrarSesion();
    }

    @FXML
    void iniciarSesion() {
        lblError.setText("");
        String correo = txtCorreo.getText();
        String contrasena = txtContrasena.getText();
        
        btnIniciarSesion.setDisable(true);
        btnIniciarSesion.setText("Iniciando...");
        txtCorreo.setDisable(true);
        txtContrasena.setDisable(true);

        btnIniciarSesion.getScene().setCursor(Cursor.WAIT);
        
        Task<ResultadoLogin> loginTask = new Task<ResultadoLogin>() {
            @Override
            protected ResultadoLogin call() throws Exception {
                return sesionUsuarioService.iniciarSesion(correo, contrasena);
            }
        };

        loginTask.setOnSucceeded(e -> {
            btnIniciarSesion.getScene().setCursor(Cursor.DEFAULT);
            btnIniciarSesion.setDisable(false);
            btnIniciarSesion.setText("Iniciar sesión");
            txtCorreo.setDisable(false);
            txtContrasena.setDisable(false);
            
            ResultadoLogin resultado = loginTask.getValue();
            
            switch (resultado) {
                case CREDENCIALES_INVALIDAS:
                    lblError.setText("Correo o contraseña incorrectos.");
                    return;
                case ERROR_ENVIO_CODIGO:
                    lblError.setText("No se ha podido enviar el código de verificación. Revisa la configuración SMTP.");
                    return;
                case CODIGO_ENVIADO:
                default:
                    break;
            }

            try {
                boolean verificado = abrirModal2FA();
                if (!verificado) {
                    lblError.setText("Verificación cancelada o no completada.");
                    return;
                }

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/PanelInicio.fxml"));
                loader.setControllerFactory(springContext::getBean);
                Parent root = loader.load();

                Stage stage = (Stage) txtCorreo.getScene().getWindow();
                stage.setTitle("CursoTeca - Panel de Inicio");
                stage.setScene(new Scene(root));
                stage.show();
            } catch (Exception ex) {
                lblError.setText("No se pudo abrir el panel de inicio.");
                ex.printStackTrace();
            }
        });

        loginTask.setOnFailed(e -> {
            btnIniciarSesion.getScene().setCursor(Cursor.DEFAULT);
            btnIniciarSesion.setDisable(false);
            btnIniciarSesion.setText("Iniciar sesión");
            txtCorreo.setDisable(false);
            txtContrasena.setDisable(false);
            lblError.setText("No se pudo iniciar sesión.");
            loginTask.getException().printStackTrace();
        });

        Thread th = new Thread(loginTask);
        th.setDaemon(true);
        th.start();
    }

    private boolean abrirModal2FA() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/Modal2FA.fxml"));
        loader.setControllerFactory(springContext::getBean);
        Parent root = loader.load();

        Modal2FAController controller = loader.getController();

        Stage stage = new Stage();
        stage.initOwner(txtCorreo.getScene().getWindow());
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setResizable(false);
        stage.setTitle("Verificación en 2 pasos");
        stage.setScene(new Scene(root));
        stage.showAndWait();

        return controller.isVerificado();
    }
}
