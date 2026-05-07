package controladores;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import service.SesionUsuarioService;

import java.net.URL;
import java.util.ResourceBundle;

@Component
public class Modal2FAController implements Initializable {

    @Autowired
    private SesionUsuarioService sesionUsuarioService;

    @FXML private Label lblIntro;
    @FXML private Label lblDestino;
    @FXML private Label lblMensaje;
    @FXML private TextField txtCodigo;
    @FXML private Button btnVerificar;
    @FXML private Button btnReenviar;

    private boolean verificado = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        String correo = sesionUsuarioService.getCorreoPendiente2fa();
        if (correo != null && !correo.isBlank()) {
            lblDestino.setText("Correo: " + correo);
        } else {
            lblDestino.setText("");
        }
        lblMensaje.setStyle("-fx-text-fill: #d9534f;");

        txtCodigo.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null) return;
            String soloDigitos = newVal.replaceAll("\\D", "");
            if (soloDigitos.length() > 6) {
                soloDigitos = soloDigitos.substring(0, 6);
            }
            if (!soloDigitos.equals(newVal)) {
                txtCodigo.setText(soloDigitos);
            }
        });

        Platform.runLater(() -> txtCodigo.requestFocus());
    }

    @FXML
    void verificar(ActionEvent event) {
        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
        if (codigo.length() != 6) {
            mostrarError("El código debe tener 6 dígitos.");
            return;
        }

        boolean ok = sesionUsuarioService.verificarCodigo(codigo);
        if (!ok) {
            mostrarError("Código incorrecto o caducado. Inténtalo de nuevo o reenvía un nuevo código.");
            txtCodigo.clear();
            txtCodigo.requestFocus();
            return;
        }

        verificado = true;
        cerrarVentana(event);
    }

    @FXML
    void reenviar(ActionEvent event) {
        boolean ok = sesionUsuarioService.reenviarCodigo();
        if (ok) {
            lblMensaje.setStyle("-fx-text-fill: #2d7a4f;");
            lblMensaje.setText("Hemos reenviado un nuevo código a tu correo.");
            txtCodigo.clear();
            txtCodigo.requestFocus();
        } else {
            mostrarError("No se ha podido reenviar el código. Revisa la configuración SMTP o intenta iniciar sesión de nuevo.");
        }
    }

    @FXML
    void cancelar(ActionEvent event) {
        sesionUsuarioService.cancelarVerificacionPendiente();
        verificado = false;
        cerrarVentana(event);
    }

    public boolean isVerificado() {
        return verificado;
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #d9534f;");
        lblMensaje.setText(mensaje);
    }

    private void cerrarVentana(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
