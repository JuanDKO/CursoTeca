package controladores;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import service.AlumnoService;
import service.ClaseService;
import service.CursoService;
import service.ProfesorService;
import DTOs.Alumno.AlumnoDTO;
import DTOs.Clase.ClaseCreateDTO;
import DTOs.Clase.ClaseDTO;
import DTOs.Curso.CursoDTO;
import DTOs.Profesor.ProfesorDTO;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
public class ModalCrearClaseController implements Initializable {

    @Autowired
    private ClaseService claseService;

    @Autowired
    private CursoService cursoService;

    @Autowired
    private ProfesorService profesorService;

    @Autowired
    private AlumnoService alumnoService;

    @FXML
    private Label lblTitulo;

    @FXML
    private ComboBox<CursoDTO> cbCurso;

    @FXML
    private ComboBox<ProfesorDTO> cbProfesor;

    @FXML
    private ComboBox<String> cbFiltroEmpresa;

    @FXML
    private ComboBox<AlumnoDTO> cbBuscadorAlumnos;

    @FXML
    private ListView<AlumnoDTO> listAlumnosAgregados;

    @FXML
    private CheckBox chkFinalizado;

    private Long idEditando = null;
    private List<CursoDTO> todosLosCursos;
    private List<ProfesorDTO> todosLosProfesores;
    private List<AlumnoDTO> todosLosAlumnos;
    private ObservableList<AlumnoDTO> alumnosAgregados;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        idEditando = null;
        alumnosAgregados = FXCollections.observableArrayList();
        listAlumnosAgregados.setItems(alumnosAgregados);

        configurarComboCursos();
        configurarComboProfesores();
        configurarListaAlumnos();
        configurarFiltroEmpresa();
        configurarComboAlumnos();
    }

    public void preLoadData(ClaseDTO clase) {
        this.idEditando = clase.getId();
        lblTitulo.setText("Editar Clase");

        if (clase.getCurso() != null) {
            cbCurso.setValue(todosLosCursos.stream()
                    .filter(c -> c.getId() == clase.getCurso().getId())
                    .findFirst().orElse(null));
        }
        if (clase.getProfesor() != null) {
            cbProfesor.setValue(todosLosProfesores.stream()
                    .filter(p -> p.getId() == clase.getProfesor().getId())
                    .findFirst().orElse(null));
        }
        if (clase.getAlumnos() != null) {
            for (AlumnoDTO alumnoClase : clase.getAlumnos()) {
                todosLosAlumnos.stream()
                        .filter(a -> a.getId() == alumnoClase.getId())
                        .findFirst()
                        .ifPresent(alumnosAgregados::add);
            }
        }
        chkFinalizado.setSelected(clase.isFinalizado());
    }

    @FXML
    void agregarAlumno(ActionEvent event) {
        AlumnoDTO seleccionado = cbBuscadorAlumnos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            String texto = cbBuscadorAlumnos.getEditor().getText();
            seleccionado = todosLosAlumnos.stream()
                    .filter(a -> formatoAlumno(a).equalsIgnoreCase(texto))
                    .findFirst().orElse(null);
        }

        if (seleccionado == null) {
            return;
        }

        final long idSeleccionado = seleccionado.getId();
        boolean yaExiste = alumnosAgregados.stream().anyMatch(a -> a.getId() == idSeleccionado);
        if (!yaExiste) {
            alumnosAgregados.add(seleccionado);
            cbBuscadorAlumnos.getSelectionModel().clearSelection();
            cbBuscadorAlumnos.getEditor().clear();
        }
    }

    @FXML
    void guardar(ActionEvent event) {
        try {
            ClaseCreateDTO dto = new ClaseCreateDTO();

            CursoDTO cursoSel = cbCurso.getValue();
            if (cursoSel != null) {
                dto.setCursoID(cursoSel.getId());
            }

            ProfesorDTO profSel = cbProfesor.getValue();
            if (profSel != null) {
                dto.setProfesorID(profSel.getId());
            }

            dto.setAlumnosID(alumnosAgregados.stream()
                    .map(AlumnoDTO::getId)
                    .collect(Collectors.toList()));
            dto.setFinalizado(chkFinalizado.isSelected());

            if (idEditando != null) {
                claseService.update(idEditando, dto);
            } else {
                claseService.crear(dto);
            }
            cerrarVentana();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void cancelar(ActionEvent event) {
        cerrarVentana();
    }

    private void configurarComboCursos() {
        todosLosCursos = cursoService.listar();
        cbCurso.setConverter(new StringConverter<CursoDTO>() {
            @Override
            public String toString(CursoDTO c) {
                return c != null ? c.getNombre() : "";
            }

            @Override
            public CursoDTO fromString(String s) {
                return todosLosCursos.stream()
                        .filter(c -> c.getNombre().equalsIgnoreCase(s))
                        .findFirst().orElse(null);
            }
        });
        cbCurso.setItems(FXCollections.observableArrayList(todosLosCursos));
        cbCurso.getEditor().setOnKeyReleased(e -> {
            String filtro = cbCurso.getEditor().getText();
            if (filtro == null || filtro.isEmpty()) {
                cbCurso.setItems(FXCollections.observableArrayList(todosLosCursos));
            } else {
                cbCurso.setItems(FXCollections.observableArrayList(
                        todosLosCursos.stream()
                                .filter(c -> c.getNombre().toLowerCase().contains(filtro.toLowerCase()))
                                .collect(Collectors.toList())));
            }
            cbCurso.show();
        });
    }

    private void configurarComboProfesores() {
        todosLosProfesores = profesorService.listar();
        cbProfesor.setConverter(new StringConverter<ProfesorDTO>() {
            @Override
            public String toString(ProfesorDTO p) {
                return p != null ? p.getNombre() + " " + p.getApellido1() : "";
            }

            @Override
            public ProfesorDTO fromString(String s) {
                return todosLosProfesores.stream()
                        .filter(p -> (p.getNombre() + " " + p.getApellido1()).equalsIgnoreCase(s))
                        .findFirst().orElse(null);
            }
        });
        cbProfesor.setItems(FXCollections.observableArrayList(todosLosProfesores));
        cbProfesor.getEditor().setOnKeyReleased(e -> {
            String filtro = cbProfesor.getEditor().getText();
            if (filtro == null || filtro.isEmpty()) {
                cbProfesor.setItems(FXCollections.observableArrayList(todosLosProfesores));
            } else {
                cbProfesor.setItems(FXCollections.observableArrayList(
                        todosLosProfesores.stream()
                                .filter(p -> (p.getNombre() + " " + p.getApellido1())
                                        .toLowerCase().contains(filtro.toLowerCase()))
                                .collect(Collectors.toList())));
            }
            cbProfesor.show();
        });
    }

    private void configurarFiltroEmpresa() {
        List<String> empresas = new ArrayList<>();
        empresas.add("Todas");
        todosLosAlumnos.stream()
                .map(this::nombreEmpresa)
                .distinct()
                .sorted()
                .forEach(empresas::add);

        cbFiltroEmpresa.setItems(FXCollections.observableArrayList(empresas));
        cbFiltroEmpresa.setValue("Todas");
        cbFiltroEmpresa.valueProperty().addListener((obs, oldVal, newVal) -> actualizarComboAlumnos());
    }

    private void configurarComboAlumnos() {
        cbBuscadorAlumnos.setConverter(new StringConverter<AlumnoDTO>() {
            @Override
            public String toString(AlumnoDTO a) {
                return a != null ? formatoAlumno(a) : "";
            }

            @Override
            public AlumnoDTO fromString(String s) {
                return todosLosAlumnos.stream()
                        .filter(a -> formatoAlumno(a).equalsIgnoreCase(s))
                        .findFirst().orElse(null);
            }
        });

        actualizarComboAlumnos();

        cbBuscadorAlumnos.getEditor().setOnKeyReleased(e -> {
            String texto = cbBuscadorAlumnos.getEditor().getText();
            List<AlumnoDTO> filtrados = alumnosFiltradosPorEmpresa();

            if (texto != null && !texto.isEmpty()) {
                String lower = texto.toLowerCase();
                filtrados = filtrados.stream()
                        .filter(a -> formatoAlumno(a).toLowerCase().contains(lower))
                        .collect(Collectors.toList());
            }
            cbBuscadorAlumnos.setItems(FXCollections.observableArrayList(filtrados));
            cbBuscadorAlumnos.show();
        });
    }

    private void configurarListaAlumnos() {
        todosLosAlumnos = alumnoService.listar();

        listAlumnosAgregados.setCellFactory(param -> new ListCell<AlumnoDTO>() {
            @Override
            protected void updateItem(AlumnoDTO item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(formatoAlumno(item));
                    setOnMouseClicked(event -> {
                        if (event.getClickCount() == 2) {
                            alumnosAgregados.remove(item);
                        }
                    });
                }
            }
        });
    }

    private void actualizarComboAlumnos() {
        cbBuscadorAlumnos.setItems(FXCollections.observableArrayList(alumnosFiltradosPorEmpresa()));
    }

    private List<AlumnoDTO> alumnosFiltradosPorEmpresa() {
        String empresa = cbFiltroEmpresa.getValue();
        if (empresa == null || empresa.equals("Todas")) {
            return todosLosAlumnos;
        }
        return todosLosAlumnos.stream()
                .filter(a -> nombreEmpresa(a).equals(empresa))
                .collect(Collectors.toList());
    }

    private String formatoAlumno(AlumnoDTO a) {
        String nombre = a.getNombre() + " " + a.getApellido1();
        String empresa = nombreEmpresa(a);
        return nombre + "  (" + empresa + ")";
    }

    private String nombreEmpresa(AlumnoDTO a) {
        return a.getClientePadre() != null ? a.getClientePadre().getNombre() : "Sin empresa";
    }

    private void cerrarVentana() {
        Stage stage = (Stage) cbCurso.getScene().getWindow();
        stage.close();
    }
}
