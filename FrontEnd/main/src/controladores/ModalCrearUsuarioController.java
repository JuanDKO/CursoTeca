package controladores;

import DTOs.Usuario.UsuarioCreateDTO;
import DTOs.Usuario.UsuarioDTO;
import clases.PermisoUsuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import service.UsuarioService;

import java.net.URL;
import java.util.EnumSet;
import java.util.ResourceBundle;
import java.util.Set;

@Component
public class ModalCrearUsuarioController implements Initializable {

    @Autowired
    private UsuarioService usuarioService;

    @FXML
    private CheckBox chkEditarAlumnos;

    @FXML
    private CheckBox chkBorrarAlumnos;

    @FXML
    private CheckBox chkEditarClases;

    @FXML
    private CheckBox chkBorrarClases;

    @FXML
    private CheckBox chkEditarClientes;

    @FXML
    private CheckBox chkBorrarClientes;

    @FXML
    private CheckBox chkEditarCuentas;

    @FXML
    private CheckBox chkBorrarCuentas;

    @FXML
    private CheckBox chkEditarCursos;

    @FXML
    private CheckBox chkBorrarCursos;

    @FXML
    private CheckBox chkEditarProfesores;

    @FXML
    private CheckBox chkBorrarProfesores;

    @FXML
    private CheckBox chkCrearAlumnos;

    @FXML
    private CheckBox chkCrearClases;

    @FXML
    private CheckBox chkCrearClientes;

    @FXML
    private CheckBox chkCrearCuentas;

    @FXML
    private CheckBox chkCrearCursos;

    @FXML
    private CheckBox chkCrearProfesores;

    @FXML
    private CheckBox chkVerAlumnos;

    @FXML
    private CheckBox chkVerClases;

    @FXML
    private CheckBox chkVerClientes;

    @FXML
    private CheckBox chkVerCuentas;

    @FXML
    private CheckBox chkVerCursos;

    @FXML
    private CheckBox chkVerProfesores;

    @FXML
    private Label lblTitulo;

    @FXML
    private TextField txtContrasena;

    @FXML
    private TextField txtCorreo;

    private Long idEditando;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        idEditando = null;
        configurarRelacion(chkVerCursos, chkCrearCursos, chkEditarCursos, chkBorrarCursos);
        configurarRelacion(chkVerProfesores, chkCrearProfesores, chkEditarProfesores, chkBorrarProfesores);
        configurarRelacion(chkVerAlumnos, chkCrearAlumnos, chkEditarAlumnos, chkBorrarAlumnos);
        configurarRelacion(chkVerClases, chkCrearClases, chkEditarClases, chkBorrarClases);
        configurarRelacion(chkVerClientes, chkCrearClientes, chkEditarClientes, chkBorrarClientes);
        configurarRelacion(chkVerCuentas, chkCrearCuentas, chkEditarCuentas, chkBorrarCuentas);
    }

    public void preLoadData(UsuarioDTO usuario) {
        idEditando = usuario.getId();
        lblTitulo.setText("Editar Usuario");
        txtCorreo.setText(usuario.getCorreoElectronico());
        txtContrasena.setText(usuario.getContraseña());
        cargarPermisos(usuario.getPermisos());
    }

    @FXML
    void aplicarAdministrador(ActionEvent event) {
        cargarPermisos(PermisoUsuario.permisosAdministrador());
    }

    @FXML
    void aplicarSoloLectura(ActionEvent event) {
        cargarPermisos(PermisoUsuario.permisosSoloLecturaSinCuentas());
    }

    @FXML
    void cancelar(ActionEvent event) {
        cerrarVentana();
    }

    @FXML
    void guardar(ActionEvent event) {
        try {
            UsuarioCreateDTO dto = new UsuarioCreateDTO();
            dto.setCorreoElectronico(txtCorreo.getText());
            dto.setContraseña(txtContrasena.getText());
            dto.setPermisos(construirPermisos());

            if (idEditando != null) {
                usuarioService.update(idEditando, dto);
            } else {
                usuarioService.crear(dto);
            }

            cerrarVentana();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Set<PermisoUsuario> construirPermisos() {
        Set<PermisoUsuario> permisos = EnumSet.noneOf(PermisoUsuario.class);
        agregarSiSeleccionado(permisos, chkVerCursos, PermisoUsuario.VER_CURSOS);
        agregarSiSeleccionado(permisos, chkCrearCursos, PermisoUsuario.CREAR_CURSOS);
        agregarSiSeleccionado(permisos, chkEditarCursos, PermisoUsuario.EDITAR_CURSOS);
        agregarSiSeleccionado(permisos, chkBorrarCursos, PermisoUsuario.BORRAR_CURSOS);
        agregarSiSeleccionado(permisos, chkVerProfesores, PermisoUsuario.VER_PROFESORES);
        agregarSiSeleccionado(permisos, chkCrearProfesores, PermisoUsuario.CREAR_PROFESORES);
        agregarSiSeleccionado(permisos, chkEditarProfesores, PermisoUsuario.EDITAR_PROFESORES);
        agregarSiSeleccionado(permisos, chkBorrarProfesores, PermisoUsuario.BORRAR_PROFESORES);
        agregarSiSeleccionado(permisos, chkVerAlumnos, PermisoUsuario.VER_ALUMNOS);
        agregarSiSeleccionado(permisos, chkCrearAlumnos, PermisoUsuario.CREAR_ALUMNOS);
        agregarSiSeleccionado(permisos, chkEditarAlumnos, PermisoUsuario.EDITAR_ALUMNOS);
        agregarSiSeleccionado(permisos, chkBorrarAlumnos, PermisoUsuario.BORRAR_ALUMNOS);
        agregarSiSeleccionado(permisos, chkVerClases, PermisoUsuario.VER_CLASES);
        agregarSiSeleccionado(permisos, chkCrearClases, PermisoUsuario.CREAR_CLASES);
        agregarSiSeleccionado(permisos, chkEditarClases, PermisoUsuario.EDITAR_CLASES);
        agregarSiSeleccionado(permisos, chkBorrarClases, PermisoUsuario.BORRAR_CLASES);
        agregarSiSeleccionado(permisos, chkVerClientes, PermisoUsuario.VER_CLIENTES);
        agregarSiSeleccionado(permisos, chkCrearClientes, PermisoUsuario.CREAR_CLIENTES);
        agregarSiSeleccionado(permisos, chkEditarClientes, PermisoUsuario.EDITAR_CLIENTES);
        agregarSiSeleccionado(permisos, chkBorrarClientes, PermisoUsuario.BORRAR_CLIENTES);
        agregarSiSeleccionado(permisos, chkVerCuentas, PermisoUsuario.VER_CUENTAS);
        agregarSiSeleccionado(permisos, chkCrearCuentas, PermisoUsuario.CREAR_CUENTAS);
        agregarSiSeleccionado(permisos, chkEditarCuentas, PermisoUsuario.EDITAR_CUENTAS);
        agregarSiSeleccionado(permisos, chkBorrarCuentas, PermisoUsuario.BORRAR_CUENTAS);
        return permisos;
    }

    private void agregarSiSeleccionado(Set<PermisoUsuario> permisos, CheckBox checkBox, PermisoUsuario permiso) {
        if (checkBox.isSelected()) {
            permisos.add(permiso);
        }
    }

    private void cargarPermisos(Set<PermisoUsuario> permisos) {
        if (permisos == null) permisos = EnumSet.noneOf(PermisoUsuario.class);
        chkVerCursos.setSelected(permisos.contains(PermisoUsuario.VER_CURSOS));
        chkCrearCursos.setSelected(permisos.contains(PermisoUsuario.CREAR_CURSOS));
        chkEditarCursos.setSelected(permisos.contains(PermisoUsuario.EDITAR_CURSOS));
        chkBorrarCursos.setSelected(permisos.contains(PermisoUsuario.BORRAR_CURSOS));
        chkVerProfesores.setSelected(permisos.contains(PermisoUsuario.VER_PROFESORES));
        chkCrearProfesores.setSelected(permisos.contains(PermisoUsuario.CREAR_PROFESORES));
        chkEditarProfesores.setSelected(permisos.contains(PermisoUsuario.EDITAR_PROFESORES));
        chkBorrarProfesores.setSelected(permisos.contains(PermisoUsuario.BORRAR_PROFESORES));
        chkVerAlumnos.setSelected(permisos.contains(PermisoUsuario.VER_ALUMNOS));
        chkCrearAlumnos.setSelected(permisos.contains(PermisoUsuario.CREAR_ALUMNOS));
        chkEditarAlumnos.setSelected(permisos.contains(PermisoUsuario.EDITAR_ALUMNOS));
        chkBorrarAlumnos.setSelected(permisos.contains(PermisoUsuario.BORRAR_ALUMNOS));
        chkVerClases.setSelected(permisos.contains(PermisoUsuario.VER_CLASES));
        chkCrearClases.setSelected(permisos.contains(PermisoUsuario.CREAR_CLASES));
        chkEditarClases.setSelected(permisos.contains(PermisoUsuario.EDITAR_CLASES));
        chkBorrarClases.setSelected(permisos.contains(PermisoUsuario.BORRAR_CLASES));
        chkVerClientes.setSelected(permisos.contains(PermisoUsuario.VER_CLIENTES));
        chkCrearClientes.setSelected(permisos.contains(PermisoUsuario.CREAR_CLIENTES));
        chkEditarClientes.setSelected(permisos.contains(PermisoUsuario.EDITAR_CLIENTES));
        chkBorrarClientes.setSelected(permisos.contains(PermisoUsuario.BORRAR_CLIENTES));
        chkVerCuentas.setSelected(permisos.contains(PermisoUsuario.VER_CUENTAS));
        chkCrearCuentas.setSelected(permisos.contains(PermisoUsuario.CREAR_CUENTAS));
        chkEditarCuentas.setSelected(permisos.contains(PermisoUsuario.EDITAR_CUENTAS));
        chkBorrarCuentas.setSelected(permisos.contains(PermisoUsuario.BORRAR_CUENTAS));
    }

    private void configurarRelacion(CheckBox ver, CheckBox crear, CheckBox editar, CheckBox borrar) {
        crear.selectedProperty().addListener((obs, oldVal, nuevoValor) -> {
            if (nuevoValor) {
                ver.setSelected(true);
            }
        });

        editar.selectedProperty().addListener((obs, oldVal, nuevoValor) -> {
            if (nuevoValor) {
                ver.setSelected(true);
            }
        });

        borrar.selectedProperty().addListener((obs, oldVal, nuevoValor) -> {
            if (nuevoValor) {
                ver.setSelected(true);
            }
        });

        ver.selectedProperty().addListener((obs, oldVal, nuevoValor) -> {
            if (!nuevoValor) {
                crear.setSelected(false);
                editar.setSelected(false);
                borrar.setSelected(false);
            }
        });
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCorreo.getScene().getWindow();
        stage.close();
    }
}
