package cl.duoc.maquinaria.controller;

import cl.duoc.maquinaria.dao.ClienteMysqlDAO;
import cl.duoc.maquinaria.dao.PersistenciaException;
import cl.duoc.maquinaria.model.Cliente;
import cl.duoc.maquinaria.repository.ClienteRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ClientesController {
    private final ClienteRepository clienteRepository =
            new ClienteRepository(new ClienteMysqlDAO());

    @FXML private TextField txtBuscar;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private Label lblMensaje;
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, Integer> colId;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colCorreo;

    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private FilteredList<Cliente> clientesFiltrados;
    private Cliente seleccionado;

    @FXML
    private void initialize() {
        clientesFiltrados = new FilteredList<>(clientes, cliente -> true);
        tablaClientes.setItems(clientesFiltrados);
        colId.setCellValueFactory(c ->
                new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getId()));
        colNombre.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getNombre()));
        colTelefono.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getTelefono()));
        colCorreo.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getCorreo()));

        txtBuscar.textProperty().addListener((obs, anterior, valor) -> filtrar(valor));
        tablaClientes.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, valor) -> seleccionar(valor));
        cargarClientes();
    }

    @FXML
    private void onNuevo() {
        seleccionado = null;
        tablaClientes.getSelectionModel().clearSelection();
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtNombre.requestFocus();
        mostrar("Completa los datos y presiona Guardar.", "mensaje-info");
    }

    @FXML
    private void onGuardar() {
        try {
            boolean esNuevo = seleccionado == null;
            Cliente cliente = seleccionado == null
                    ? new Cliente(0, txtNombre.getText(), txtTelefono.getText(), txtCorreo.getText())
                    : new Cliente(seleccionado.getId(), txtNombre.getText(),
                            txtTelefono.getText(), txtCorreo.getText());

            if (esNuevo) {
                clienteRepository.insertar(cliente);
            } else {
                clienteRepository.actualizar(cliente);
            }
            cargarClientes();
            onNuevo();
            if (esNuevo) {
                mostrar("Cliente agregado correctamente.", "mensaje-exito");
            } else {
                mostrar("Cliente actualizado correctamente.", "mensaje-exito");
            }
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrar(e.getMessage(), "mensaje-error");
        }
    }

    @FXML
    private void onEliminar() {
        Cliente cliente = tablaClientes.getSelectionModel().getSelectedItem();
        if (cliente == null) {
            mostrar("Selecciona un cliente para eliminar.", "mensaje-error");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar a " + cliente.getNombre() + "?");
        confirmacion.setContentText(
                "Solo podrá eliminarse si no tiene reparaciones asociadas.");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            clienteRepository.eliminar(cliente.getId());
            cargarClientes();
            onNuevo();
            mostrar("Cliente eliminado correctamente.", "mensaje-exito");
        } catch (PersistenciaException e) {
            mostrar(e.getMessage(), "mensaje-error");
        }
    }

    @FXML
    private void onCerrar() {
        ((Stage) tablaClientes.getScene().getWindow()).close();
    }

    private void seleccionar(Cliente cliente) {
        seleccionado = cliente;
        if (cliente == null) return;
        txtNombre.setText(cliente.getNombre());
        txtTelefono.setText(cliente.getTelefono());
        txtCorreo.setText(cliente.getCorreo());
        mostrar("Cliente seleccionado. Modifica los datos y presiona Guardar.",
                "mensaje-info");
    }

    private void cargarClientes() {
        try {
            clientes.setAll(clienteRepository.obtenerTodos());
            filtrar(txtBuscar.getText());
        } catch (PersistenciaException e) {
            clientes.clear();
            mostrar(e.getMessage(), "mensaje-error");
        }
    }

    private void filtrar(String texto) {
        String criterio = texto == null ? "" : texto.trim().toLowerCase();
        clientesFiltrados.setPredicate(cliente ->
                criterio.isEmpty()
                        || cliente.getNombre().toLowerCase().contains(criterio)
                        || cliente.getTelefono().toLowerCase().contains(criterio)
                        || cliente.getCorreo().toLowerCase().contains(criterio));
    }

    private void mostrar(String texto, String estilo) {
        lblMensaje.getStyleClass().removeAll(
                "mensaje-exito", "mensaje-info", "mensaje-error");
        lblMensaje.getStyleClass().add(estilo);
        lblMensaje.setText(texto);
    }
}
