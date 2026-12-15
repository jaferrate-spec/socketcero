package cl.duoc.socketcero.controller;

import cl.duoc.socketcero.model.Componente;
import cl.duoc.socketcero.model.Proveedor;
import cl.duoc.socketcero.repository.ComponenteRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.io.IOException;
import java.util.List;

public class ProveedoresController extends NavegacionController {

    private final ComponenteRepository repo = new ComponenteRepository();

    @FXML
    private TableView<Proveedor> tableViewProveedor;
    @FXML
    private TableColumn<Proveedor, String> tableColumnRut;
    @FXML
    private TableColumn<Proveedor, String> tableColumnRazonSocial;
    @FXML
    private TableColumn<Proveedor, String> tableColumnTelefono;
    @FXML
    private Button buttonRegistrarProveedores;
    @FXML
    private Button buttonModificarProveedor;
    @FXML
    private Label labelStock;
    @FXML
    private Label labelValorTotal;

    @FXML
    public void initialize() {
        tableColumnRut.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getRut()));
        tableColumnRazonSocial.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getRazonSocial()));
        tableColumnTelefono.setCellValueFactory(fila -> new SimpleStringProperty(String.valueOf(fila.getValue().getTelefono())));

        cargarTabla();
    }

    private void cargarTabla() {
        try {
            tableViewProveedor.setItems(FXCollections.observableArrayList(repo.obtenerProveedores()));
        } catch (Exception e) {
            alerta(Alert.AlertType.ERROR, "No se pudieron cargar los proveedores: " + e.getMessage());
        }
        try {
            List<Componente> componentes = repo.obtenerComponentes("todos");
            actualizarIndicadores(componentes, labelStock, labelValorTotal);
        } catch (Exception e) {
            alerta(Alert.AlertType.ERROR, "No se pudieron cargar los indicadores: " + e.getMessage());
        }
    }

    @FXML
    private void registrarNuevo() {
        try {
            cambiarPantalla(buttonRegistrarProveedores, "proveedor-formView.fxml");
        } catch (IOException e) {
            alerta(Alert.AlertType.ERROR, "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void modificar() {
        Proveedor p = tableViewProveedor.getSelectionModel().getSelectedItem();
        if (p == null) {
            alerta(Alert.AlertType.WARNING, "Selecciona un proveedor de la tabla.");
            return;
        }
        try {
            FXMLLoader loader = cambiarPantalla(buttonModificarProveedor, "proveedor-formView.fxml");
            ProveedorController form = loader.getController();
            form.cargarParaEditar(p);
        } catch (IOException e) {
            alerta(Alert.AlertType.ERROR, "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        Proveedor p = tableViewProveedor.getSelectionModel().getSelectedItem();
        if (p == null) {
            alerta(Alert.AlertType.WARNING, "Selecciona un proveedor de la tabla.");
            return;
        }

        if (confirmar("¿Eliminar al proveedor " + p.getRazonSocial() + " (" + p.getRut() + ")?")) {
            try {
                if (repo.eliminarProveedor(p.getRut())) {
                    cargarTabla();
                } else {
                    alerta(Alert.AlertType.WARNING, "No se pudo eliminar el proveedor.");
                }
            } catch (Exception e) {
                alerta(Alert.AlertType.ERROR, e.getMessage());
            }
        }
    }
}
