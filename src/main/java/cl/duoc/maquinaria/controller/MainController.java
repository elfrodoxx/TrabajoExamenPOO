package cl.duoc.maquinaria.controller;

import cl.duoc.maquinaria.dao.EquipoDAO;
import cl.duoc.maquinaria.dao.EquipoMysqlDAO;
import cl.duoc.maquinaria.dao.PersistenciaException;
import cl.duoc.maquinaria.model.Diagnosticable;
import cl.duoc.maquinaria.model.Equipo;
import cl.duoc.maquinaria.model.EstadoReparacion;
import cl.duoc.maquinaria.model.Notebook;
import cl.duoc.maquinaria.model.PCEscritorio;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

public class MainController {

    private final EquipoDAO dao = new EquipoMysqlDAO();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtDescripcionFalla;
    @FXML private ComboBox<EstadoReparacion> cbEstado;
    @FXML private TextField txtPulgadasPantalla;
    @FXML private ComboBox<String> cbEstadoBateria;
    @FXML private TextField txtPotenciaFuente;
    @FXML private TextField txtTipoGabinete;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Equipo> tablaReparaciones;
    @FXML private TableColumn<Equipo, Integer> colId;
    @FXML private TableColumn<Equipo, String> colCodigo;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colEstado;
    @FXML private TableColumn<Equipo, String> colCosto;
    @FXML private Label lblMensaje;

    private Equipo equipoEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Notebook.TIPO, PCEscritorio.TIPO));
        cbEstado.setItems(FXCollections.observableArrayList(EstadoReparacion.values()));
        cbEstadoBateria.setItems(FXCollections.observableArrayList("Buena", "Regular", "Mala"));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colEstado.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getEstado().toString()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCosto())));
        tablaReparaciones.setPlaceholder(new Label("No hay reparaciones para mostrar."));

        limpiarFormulario();
        cargarReparaciones();
    }

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Equipo equipo;
        try {
            equipo = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (equipoEnEdicion == null) {
                dao.insertar(equipo);
                cargarReparaciones();
                limpiarFormulario();
                mostrarExito(describir(equipo) + " registrada correctamente.");
            } else {
                equipo.setId(equipoEnEdicion.getId());
                equipo.setCodigo(equipoEnEdicion.getCodigo());
                dao.actualizar(equipo);
                cargarReparaciones();
                limpiarFormulario();
                mostrarExito(describir(equipo) + " actualizada correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Equipo seleccionada = tablaReparaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una reparación de la tabla para editar.");
            return;
        }
        equipoEnEdicion = seleccionada;
        cbTipo.setValue(seleccionada.getTipo());
        cbTipo.setDisable(true);
        txtMarca.setText(seleccionada.getMarca());
        txtModelo.setText(seleccionada.getModelo());
        txtDescripcionFalla.setText(seleccionada.getDescripcionFalla());
        cbEstado.setValue(seleccionada.getEstado());
        if (seleccionada instanceof Notebook notebook) {
            txtPulgadasPantalla.setText(String.valueOf(notebook.getPulgadasPantalla()));
            cbEstadoBateria.setValue(notebook.getEstadoBateria());
        } else if (seleccionada instanceof PCEscritorio pcEscritorio) {
            txtPotenciaFuente.setText(String.valueOf(pcEscritorio.getPotenciaFuente()));
            txtTipoGabinete.setText(pcEscritorio.getTipoGabinete());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtMarca.requestFocus();
        String diagnostico = seleccionada instanceof Diagnosticable diagnosticable
                ? " Diagnóstico: " + diagnosticable.generarDiagnostico()
                : "";
        mostrarInfo("Editando " + describir(seleccionada) + "." + diagnostico);
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        Equipo seleccionada = tablaReparaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una reparación de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionada.getId());
            if (equipoEnEdicion != null && equipoEnEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            cargarReparaciones();
            mostrarExito(describir(seleccionada) + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarReparaciones() {
        if (!hayDao()) {
            tablaReparaciones.getItems().clear();
            return;
        }
        try {
            tablaReparaciones.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tablaReparaciones.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de EquipoDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Equipo crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de equipo.");
        }
        if (cbEstado.getValue() == null) {
            throw new IllegalArgumentException("Selecciona el estado de la reparación.");
        }
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        String descripcionFalla = txtDescripcionFalla.getText();

        if (Notebook.TIPO.equals(tipo)) {
            if (cbEstadoBateria.getValue() == null) {
                throw new IllegalArgumentException("Selecciona el estado de la batería.");
            }
            return new Notebook(marca, modelo, descripcionFalla, cbEstado.getValue(),
                    leerDecimal(txtPulgadasPantalla.getText(), "Tamaño de pantalla: debe ser un número."),
                    cbEstadoBateria.getValue());
        }
        return new PCEscritorio(marca, modelo, descripcionFalla, cbEstado.getValue(),
                leerEntero(txtPotenciaFuente.getText(), "Potencia de fuente: debe ser un número entero."),
                txtTipoGabinete.getText());
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esNotebook = Notebook.TIPO.equals(cbTipo.getValue());
        boolean esPCEscritorio = PCEscritorio.TIPO.equals(cbTipo.getValue());
        txtPulgadasPantalla.setDisable(!esNotebook);
        cbEstadoBateria.setDisable(!esNotebook);
        txtPotenciaFuente.setDisable(!esPCEscritorio);
        txtTipoGabinete.setDisable(!esPCEscritorio);
    }

    private void limpiarFormulario() {
        equipoEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtMarca.clear();
        txtModelo.clear();
        txtDescripcionFalla.clear();
        cbEstado.setValue(EstadoReparacion.RECIBIDO);
        txtPulgadasPantalla.clear();
        cbEstadoBateria.setValue(null);
        txtPotenciaFuente.clear();
        txtTipoGabinete.clear();
        btnRegistrar.setText("Registrar reparación");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tablaReparaciones.getSelectionModel().clearSelection();
    }

    private String describir(Equipo equipo) {
        return equipo.getCodigo() + " (" + equipo.getTipo() + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
