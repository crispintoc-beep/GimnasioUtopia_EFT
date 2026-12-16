package cl.utopia.controller;

import cl.utopia.dao.InscripcionDAO;
import cl.utopia.dao.InterInscripcionDAO;
import cl.utopia.dao.InterSocioDAO;
import cl.utopia.dao.PersistenciaException;
import cl.utopia.dao.SocioDAO;
import cl.utopia.model.ClasePersonalizada;
import cl.utopia.model.Inscripcion;
import cl.utopia.model.PlanMensual;
import cl.utopia.model.Socio;
import cl.utopia.model.TallerGrupal;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class UtopiaController implements Initializable {


    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Socio> cmbSocio;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtFechaInicio;
    @FXML private TextField txtDuracionMeses;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TextField txtHorario;


    @FXML private TextField txtDiasSemana;
    @FXML private CheckBox chkAccesoPiscina;
    @FXML private TextField txtSesionesSemana;
    @FXML private ComboBox<String> cmbNivel;
    @FXML private TextField txtDisciplina;
    @FXML private TextField txtDuracionClaseMin;

    @FXML private Button btnGuardar;
    @FXML private Button btnBuscar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnCalcularCobro;

    @FXML private TableView<Inscripcion> tblInscripciones;
    @FXML private TableColumn<Inscripcion, String> colCodigo;
    @FXML private TableColumn<Inscripcion, String> colTipo;
    @FXML private TableColumn<Inscripcion, String> colSocio;
    @FXML private TableColumn<Inscripcion, String> colFechaInicio;
    @FXML private TableColumn<Inscripcion, Integer> colDuracion;
    @FXML private TableColumn<Inscripcion, String> colHorario;
    @FXML private TableColumn<Inscripcion, String> colEstado;
    @FXML private TableColumn<Inscripcion, String> colTotal;


    @FXML private TextField txtRutSocio;
    @FXML private TextField txtTelefonoSocio;
    @FXML private TextField txtNombreSocio;

    @FXML private Button btnGuardarSocio;
    @FXML private Button btnBuscarSocio;
    @FXML private Button btnActualizarSocio;
    @FXML private Button btnEliminarSocio;
    @FXML private Button btnLimpiarSocio;

    @FXML private TableView<Socio> tblSocios;
    @FXML private TableColumn<Socio, String> colRut;
    @FXML private TableColumn<Socio, String> colNombre;
    @FXML private TableColumn<Socio, String> colTelefono;


    private final InterSocioDAO socioDAO = new SocioDAO();
    private final InterInscripcionDAO inscripcionDAO = new InscripcionDAO();


    private final ObservableList<Socio> listaSocios = FXCollections.observableArrayList();
    private final ObservableList<Inscripcion> listaInscripciones = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurarCombos();
        configurarTablas();
        configurarSeleccionTablas();
        cargarSocios();
        cargarInscripciones();
        actualizarEstadoCamposEspecificos();
    }

    private void configurarCombos() {
        cmbTipo.setItems(FXCollections.observableArrayList(
                "1 - Plan Mensual",
                "2 - Clase Personalizada",
                "3 - Taller Grupal"
        ));

        cmbEstado.setItems(FXCollections.observableArrayList(
                "Activa",
                "Pendiente",
                "Vencida",
                "Cancelada"
        ));

        cmbNivel.setItems(FXCollections.observableArrayList(
                "Básico",
                "Intermedio",
                "Avanzado"
        ));

        cmbSocio.setItems(listaSocios);
        cmbSocio.setConverter(new StringConverter<Socio>() {
            @Override
            public String toString(Socio socio) {
                if (socio == null) {
                    return "";
                }
                return socio.getRut() + " - " + socio.getNombreCompleto();
            }

            @Override
            public Socio fromString(String string) {
                return null;
            }
        });
    }

    private void configurarTablas() {

        colRut.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getRut()));
        colNombre.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getTelefono()));
        tblSocios.setItems(listaSocios);


        colCodigo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getCodigo()));
        colTipo.setCellValueFactory(dato -> new SimpleStringProperty(obtenerNombreTipo(dato.getValue())));
        colSocio.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getSocio().getNombreCompleto()));
        colFechaInicio.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getFechaInicio()));
        colDuracion.setCellValueFactory(dato -> new SimpleObjectProperty<>(dato.getValue().getDuracionMeses()));
        colHorario.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getHorario()));
        colEstado.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getEstado()));
        colTotal.setCellValueFactory(dato -> new SimpleStringProperty(
                "$" + String.format("%,.0f", (double) dato.getValue().calcularValorTotal())
        ));
        tblInscripciones.setItems(listaInscripciones);
    }

    private void configurarSeleccionTablas() {
        tblSocios.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                cargarSocioEnFormulario(seleccionado);
            }
        });

        tblInscripciones.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                cargarInscripcionEnFormulario(seleccionada);
            }
        });
    }


    @FXML
    private void alCambiarTipo(ActionEvent event) {
        actualizarEstadoCamposEspecificos();
    }

    @FXML
    private void guardarInscripcion(ActionEvent event) {
        try {
            Inscripcion nueva = construirInscripcionDesdeFormulario();
            if (nueva == null) {
                return;
            }

            if (inscripcionDAO.buscarPorCodigo(nueva.getCodigo()) != null) {
                mostrarAlerta(Alert.AlertType.WARNING, "Código duplicado",
                        "Ya existe una inscripción registrada con el código " + nueva.getCodigo() + ".");
                return;
            }

            inscripcionDAO.insertar(nueva);
            cargarInscripciones();
            limpiarFormularioInscripcion();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Registro exitoso",
                    "Inscripción guardada correctamente en la base de datos.");

        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void buscarInscripcion(ActionEvent event) {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato requerido",
                    "Ingresa el código de la inscripción que deseas buscar.");
            return;
        }

        try {
            Inscripcion encontrada = inscripcionDAO.buscarPorCodigo(codigo);
            if (encontrada != null) {
                cargarInscripcionEnFormulario(encontrada);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Inscripción encontrada",
                        "Se cargaron los datos de la inscripción " + codigo + ".");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Sin resultados",
                        "No se encontró ninguna inscripción con el código " + codigo + ".");
            }
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void actualizarInscripcion(ActionEvent event) {
        try {
            Inscripcion actualizada = construirInscripcionDesdeFormulario();
            if (actualizada == null) {
                return;
            }

            if (inscripcionDAO.actualizar(actualizada)) {
                cargarInscripciones();
                limpiarFormularioInscripcion();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Actualización exitosa",
                        "La inscripción " + actualizada.getCodigo() + " fue actualizada.");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "No encontrada",
                        "No existe una inscripción con código " + actualizada.getCodigo() + " para actualizar.");
            }
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void eliminarInscripcion(ActionEvent event) {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato requerido",
                    "Selecciona una inscripción de la tabla o escribe su código para eliminar.");
            return;
        }

        if (!confirmarAccion("Confirmar eliminación", "¿Seguro que deseas eliminar la inscripción " + codigo + "?")) {
            return;
        }

        try {
            if (inscripcionDAO.eliminar(codigo)) {
                cargarInscripciones();
                limpiarFormularioInscripcion();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminación exitosa",
                        "La inscripción " + codigo + " fue eliminada.");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "No encontrada",
                        "No se encontró ninguna inscripción con el código " + codigo + ".");
            }
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void limpiarInscripcion(ActionEvent event) {
        limpiarFormularioInscripcion();
    }

    @FXML
    private void calcularFactura(ActionEvent event) {
        Inscripcion seleccionada = tblInscripciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            seleccionada = construirInscripcionDesdeFormulario();
        }
        if (seleccionada == null) {
            return;
        }

        double total = seleccionada.calcularValorTotal();
        String detalle = "Código: " + seleccionada.getCodigo() + "\n"
                + "Tipo: " + obtenerNombreTipo(seleccionada) + "\n"
                + "Socio: " + seleccionada.getSocio().getNombreCompleto() + "\n"
                + "Duración: " + seleccionada.getDuracionMeses() + " mes(es)\n\n"
                + "TOTAL A PAGAR: $" + String.format("%,.0f", total);

        mostrarAlerta(Alert.AlertType.INFORMATION, "Detalle de Cobro (Facturable)", detalle);
    }


    @FXML
    private void guardarSocio(ActionEvent event) {
        Socio socio = construirSocioDesdeFormulario();
        if (socio == null) {
            return;
        }

        try {
            if (socioDAO.buscarPorRut(socio.getRut()) != null) {
                mostrarAlerta(Alert.AlertType.WARNING, "RUT duplicado",
                        "Ya existe un socio registrado con el RUT " + socio.getRut() + ".");
                return;
            }

            socioDAO.insertar(socio);
            cargarSocios();
            limpiarFormularioSocio();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Socio registrado",
                    "El socio " + socio.getNombreCompleto() + " fue guardado correctamente.");
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void buscarSocio(ActionEvent event) {
        String rut = txtRutSocio.getText().trim();
        if (rut.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato requerido",
                    "Ingresa el RUT del socio que deseas buscar.");
            return;
        }

        try {
            Socio encontrado = socioDAO.buscarPorRut(rut);
            if (encontrado != null) {
                cargarSocioEnFormulario(encontrado);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Socio encontrado",
                        "Se cargaron los datos de " + encontrado.getNombreCompleto() + ".");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Sin resultados",
                        "No se encontró ningún socio con RUT " + rut + ".");
            }
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void actualizarSocio(ActionEvent event) {
        Socio socio = construirSocioDesdeFormulario();
        if (socio == null) {
            return;
        }

        try {
            if (socioDAO.actualizar(socio)) {
                cargarSocios();
                cargarInscripciones();
                limpiarFormularioSocio();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Actualización exitosa",
                        "Los datos del socio fueron actualizados.");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "No encontrado",
                        "No existe un socio con RUT " + socio.getRut() + " para actualizar.");
            }
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void eliminarSocio(ActionEvent event) {
        String rut = txtRutSocio.getText().trim();
        if (rut.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato requerido",
                    "Selecciona un socio de la tabla o escribe su RUT para eliminar.");
            return;
        }

        if (!confirmarAccion("Confirmar eliminación", "¿Seguro que deseas eliminar al socio con RUT " + rut + "?")) {
            return;
        }

        try {
            if (socioDAO.eliminar(rut)) {
                cargarSocios();
                limpiarFormularioSocio();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminación exitosa",
                        "El socio fue eliminado correctamente.");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "No encontrado",
                        "No se encontró ningún socio con RUT " + rut + ".");
            }
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se puede eliminar", e.getMessage());
        }
    }

    @FXML
    private void limpiarSocio(ActionEvent event) {
        limpiarFormularioSocio();
    }


    private void cargarSocios() {
        try {
            listaSocios.setAll(socioDAO.listarTodos());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar socios", e.getMessage());
        }
    }

    private void cargarInscripciones() {
        try {
            listaInscripciones.setAll(inscripcionDAO.listarTodas());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar inscripciones", e.getMessage());
        }
    }

    private Inscripcion construirInscripcionDesdeFormulario() {
        String codigo = txtCodigo.getText().trim();
        Socio socio = cmbSocio.getValue();
        String tipoSeleccionado = cmbTipo.getValue();
        String fechaInicio = txtFechaInicio.getText().trim();
        String duracionStr = txtDuracionMeses.getText().trim();
        String estado = cmbEstado.getValue();
        String horario = txtHorario.getText().trim();

        if (codigo.isEmpty() || socio == null || tipoSeleccionado == null
                || fechaInicio.isEmpty() || duracionStr.isEmpty() || estado == null || horario.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos",
                    "Completa todos los datos generales de la inscripción antes de continuar.");
            return null;
        }

        if (!fechaInicio.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            mostrarAlerta(Alert.AlertType.WARNING, "Fecha inválida",
                    "La fecha de inicio debe tener el formato AAAA-MM-DD (ejemplo: 2026-03-15).");
            return null;
        }

        int duracionMeses;
        try {
            duracionMeses = Integer.parseInt(duracionStr);
            if (duracionMeses <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Duración inválida",
                    "La duración en meses debe ser un número entero mayor a 0.");
            return null;
        }

        if (tipoSeleccionado.startsWith("1")) {
            int diasSemana;
            try {
                diasSemana = Integer.parseInt(txtDiasSemana.getText().trim());
                if (diasSemana <= 0 || diasSemana > 7) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Dato inválido",
                        "Ingresa los días por semana (entre 1 y 7) para el Plan Mensual.");
                return null;
            }
            boolean accesoPiscina = chkAccesoPiscina.isSelected();
            return new PlanMensual(codigo, socio, fechaInicio, duracionMeses, horario, estado, diasSemana, accesoPiscina);

        } else if (tipoSeleccionado.startsWith("2")) {
            int sesionesSemana;
            try {
                sesionesSemana = Integer.parseInt(txtSesionesSemana.getText().trim());
                if (sesionesSemana <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Dato inválido",
                        "Ingresa un número válido de sesiones por semana para la Clase Personalizada.");
                return null;
            }
            String nivel = cmbNivel.getValue();
            if (nivel == null || nivel.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Dato requerido",
                        "Selecciona el nivel para la Clase Personalizada.");
                return null;
            }
            return new ClasePersonalizada(codigo, socio, fechaInicio, duracionMeses, horario, estado, sesionesSemana, nivel);

        } else {
            String disciplina = txtDisciplina.getText().trim();
            if (disciplina.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Dato requerido",
                        "Ingresa la disciplina del Taller Grupal.");
                return null;
            }
            int duracionClaseMin;
            try {
                duracionClaseMin = Integer.parseInt(txtDuracionClaseMin.getText().trim());
                if (duracionClaseMin <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Dato inválido",
                        "Ingresa una duración en minutos válida para el Taller Grupal.");
                return null;
            }
            return new TallerGrupal(codigo, socio, fechaInicio, duracionMeses, horario, estado, disciplina, duracionClaseMin);
        }
    }

    private Socio construirSocioDesdeFormulario() {
        String rut = txtRutSocio.getText().trim();
        String nombre = txtNombreSocio.getText().trim();
        String telefono = txtTelefonoSocio.getText().trim();

        if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos",
                    "Debes completar RUT, nombre completo y teléfono del socio.");
            return null;
        }

        return new Socio(rut, nombre, telefono);
    }

    private void cargarInscripcionEnFormulario(Inscripcion ins) {
        txtCodigo.setText(ins.getCodigo());
        txtFechaInicio.setText(ins.getFechaInicio());
        txtDuracionMeses.setText(String.valueOf(ins.getDuracionMeses()));
        cmbEstado.setValue(ins.getEstado());
        txtHorario.setText(ins.getHorario());

        for (Socio s : listaSocios) {
            if (s.getRut().equalsIgnoreCase(ins.getSocio().getRut())) {
                cmbSocio.setValue(s);
                break;
            }
        }

        limpiarCamposEspecificos();

        if (ins instanceof PlanMensual) {
            PlanMensual pm = (PlanMensual) ins;
            cmbTipo.setValue("1 - Plan Mensual");
            txtDiasSemana.setText(String.valueOf(pm.getDiasSemana()));
            chkAccesoPiscina.setSelected(pm.isAccesoPiscina());
        } else if (ins instanceof ClasePersonalizada) {
            ClasePersonalizada cp = (ClasePersonalizada) ins;
            cmbTipo.setValue("2 - Clase Personalizada");
            txtSesionesSemana.setText(String.valueOf(cp.getSesionesSemana()));
            cmbNivel.setValue(cp.getNivel());
        } else if (ins instanceof TallerGrupal) {
            TallerGrupal tg = (TallerGrupal) ins;
            cmbTipo.setValue("3 - Taller Grupal");
            txtDisciplina.setText(tg.getDisciplina());
            txtDuracionClaseMin.setText(String.valueOf(tg.getDuracionClaseMin()));
        }

        actualizarEstadoCamposEspecificos();
    }

    private void cargarSocioEnFormulario(Socio socio) {
        txtRutSocio.setText(socio.getRut());
        txtNombreSocio.setText(socio.getNombreCompleto());
        txtTelefonoSocio.setText(socio.getTelefono());
    }

    private void actualizarEstadoCamposEspecificos() {
        String tipo = cmbTipo.getValue();
        boolean esPlan = tipo != null && tipo.startsWith("1");
        boolean esClase = tipo != null && tipo.startsWith("2");
        boolean esTaller = tipo != null && tipo.startsWith("3");

        txtDiasSemana.setDisable(!esPlan);
        chkAccesoPiscina.setDisable(!esPlan);

        txtSesionesSemana.setDisable(!esClase);
        cmbNivel.setDisable(!esClase);

        txtDisciplina.setDisable(!esTaller);
        txtDuracionClaseMin.setDisable(!esTaller);
    }

    private void limpiarFormularioInscripcion() {
        txtCodigo.clear();
        cmbSocio.setValue(null);
        cmbTipo.setValue(null);
        txtFechaInicio.clear();
        txtDuracionMeses.clear();
        cmbEstado.setValue(null);
        txtHorario.clear();
        limpiarCamposEspecificos();
        actualizarEstadoCamposEspecificos();
        tblInscripciones.getSelectionModel().clearSelection();
    }

    private void limpiarCamposEspecificos() {
        txtDiasSemana.clear();
        chkAccesoPiscina.setSelected(false);
        txtSesionesSemana.clear();
        cmbNivel.setValue(null);
        txtDisciplina.clear();
        txtDuracionClaseMin.clear();
    }

    private void limpiarFormularioSocio() {
        txtRutSocio.clear();
        txtNombreSocio.clear();
        txtTelefonoSocio.clear();
        tblSocios.getSelectionModel().clearSelection();
    }

    private String obtenerNombreTipo(Inscripcion ins) {
        if (ins instanceof PlanMensual) {
            return "Plan Mensual";
        } else if (ins instanceof ClasePersonalizada) {
            return "Clase Personalizada";
        } else {
            return "Taller Grupal";
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private boolean confirmarAccion(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        Optional<ButtonType> resultado = alert.showAndWait();
        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }
}